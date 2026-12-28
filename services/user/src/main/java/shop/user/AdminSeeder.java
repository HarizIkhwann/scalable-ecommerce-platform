package shop.user;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

/** Creates the one Admin on first start. Later changes to the settings have no effect. */
@Component
class AdminSeeder implements ApplicationRunner {

  private final AccountRepository accounts;
  private final AccountService service;
  private final String email;
  private final String password;

  AdminSeeder(
      AccountRepository accounts,
      AccountService service,
      @Value("${shop.admin.email}") String email,
      @Value("${shop.admin.password}") String password) {
    this.accounts = accounts;
    this.service = service;
    this.email = email;
    this.password = password;
  }

  @Override
  public void run(ApplicationArguments args) {
    if (accounts.existsByRole(Role.ADMIN)) {
      return;
    }
    try {
      service.register(email, password, Role.ADMIN);
    } catch (ResponseStatusException e) {
      // Another copy of this service may have seeded it a moment ago.
      if (!accounts.existsByRole(Role.ADMIN)) {
        throw e;
      }
    }
  }
}
