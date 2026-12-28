package shop.user;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
class AuthController {

  private final AccountService accounts;
  private final SessionTokens tokens;

  AuthController(AccountService accounts, SessionTokens tokens) {
    this.accounts = accounts;
    this.tokens = tokens;
  }

  record Credentials(@NotNull String email, @NotNull String password) {}

  record Registration(
      // @Email alone accepts addresses without a dot in the domain.
      @NotNull @Email @Pattern(regexp = "\\s*\\S+@\\S+\\.\\S+\\s*") @Size(max = 254) String email,
      @NotNull String password) {
    Registration {
      email = email == null ? null : email.strip();
    }
  }

  record Who(String email, Role role) {}

  @PostMapping("/register")
  ResponseEntity<Who> register(@Valid @RequestBody Registration body) {
    var account = accounts.register(body.email(), body.password(), Role.CUSTOMER);
    return signedIn(HttpStatus.CREATED, account);
  }

  @PostMapping("/login")
  ResponseEntity<Who> login(@Valid @RequestBody Credentials body) {
    return signedIn(HttpStatus.OK, accounts.signIn(body.email(), body.password()));
  }

  @PostMapping("/logout")
  ResponseEntity<Void> logout() {
    return ResponseEntity.noContent()
        .header(HttpHeaders.SET_COOKIE, tokens.expired().toString())
        .build();
  }

  @GetMapping("/me")
  Who me(@AuthenticationPrincipal Caller caller) {
    return new Who(caller.email(), caller.role());
  }

  private ResponseEntity<Who> signedIn(HttpStatus status, Account account) {
    return ResponseEntity.status(status)
        .header(HttpHeaders.SET_COOKIE, tokens.issue(account).toString())
        .body(new Who(account.getEmail(), account.getRole()));
  }
}
