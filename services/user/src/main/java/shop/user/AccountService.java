package shop.user;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.util.Locale;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;

@Service
class AccountService {

  private final AccountRepository accounts;
  private final PasswordEncoder passwords;
  private final TransactionTemplate transaction;
  private final Clock clock;
  private final String unknownAccountHash;

  AccountService(
      AccountRepository accounts,
      PasswordEncoder passwords,
      TransactionTemplate transaction,
      Clock clock) {
    this.accounts = accounts;
    this.passwords = passwords;
    this.transaction = transaction;
    this.clock = clock;
    this.unknownAccountHash = passwords.encode("no such account");
  }

  static String normaliseEmail(String email) {
    return email.strip().toLowerCase(Locale.ROOT);
  }

  Account register(String email, String password, Role role) {
    // BCrypt reads at most 72 bytes, which can be fewer than 72 characters.
    int bytes = password.getBytes(StandardCharsets.UTF_8).length;
    if (bytes < 8 || bytes > 72) {
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST, "Password must be 8 to 72 bytes long");
    }
    var normalised = normaliseEmail(email);
    if (accounts.existsByEmail(normalised)) {
      throw alreadyRegistered();
    }
    try {
      return accounts.saveAndFlush(new Account(normalised, passwords.encode(password), role));
    } catch (DataIntegrityViolationException e) {
      throw alreadyRegistered();
    }
  }

  private static ResponseStatusException alreadyRegistered() {
    return new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
  }

  private record SignIn(Account account, HttpStatus failure) {}

  Account signIn(String email, String password) {
    // The failure is thrown after the transaction, so that counting it is not rolled back.
    var result =
        transaction.execute(status -> {
          var found = accounts.findForSignIn(normaliseEmail(email));
          if (found.isEmpty()) {
            matches(password, unknownAccountHash);
            return new SignIn(null, HttpStatus.UNAUTHORIZED);
          }
          var account = found.get();
          var now = clock.instant();
          if (account.isLocked(now)) {
            return new SignIn(null, HttpStatus.TOO_MANY_REQUESTS);
          }
          if (!matches(password, account.getPasswordHash())) {
            account.recordFailure(now);
            return new SignIn(null, HttpStatus.UNAUTHORIZED);
          }
          account.recordSuccess();
          return new SignIn(account, null);
        });
    if (result.failure() == HttpStatus.TOO_MANY_REQUESTS) {
      throw new ResponseStatusException(
          result.failure(), "Too many failed attempts. Try again in 15 minutes.");
    }
    if (result.failure() != null) {
      throw new ResponseStatusException(result.failure(), "Wrong email or password");
    }
    return result.account();
  }

  private boolean matches(String password, String hash) {
    return password.getBytes(StandardCharsets.UTF_8).length <= 72
        && passwords.matches(password, hash);
  }
}
