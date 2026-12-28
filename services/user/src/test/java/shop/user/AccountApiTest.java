package shop.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.servlet.http.Cookie;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest(
    properties = {
      "spring.cloud.consul.enabled=false",
      "shop.key-file=target/test-keys/jwt.json",
      "shop.admin.email=admin@test.local",
      "shop.admin.password=admin-test-password"
    })
@AutoConfigureMockMvc
@Import(AccountApiTest.Infrastructure.class)
class AccountApiTest {

  static class MutableClock extends Clock {
    Instant now = Instant.now();

    @Override
    public ZoneId getZone() {
      return ZoneOffset.UTC;
    }

    @Override
    public Clock withZone(ZoneId zone) {
      return this;
    }

    @Override
    public Instant instant() {
      return now;
    }
  }

  @TestConfiguration(proxyBeanMethods = false)
  static class Infrastructure {
    @Bean
    @ServiceConnection
    PostgreSQLContainer postgres() {
      return new PostgreSQLContainer("postgres:18-alpine");
    }

    @Bean
    @Primary
    MutableClock testClock() {
      return new MutableClock();
    }
  }

  @Autowired MockMvc mvc;
  @Autowired JdbcTemplate jdbc;
  @Autowired MutableClock clock;

  @BeforeEach
  void onlyTheAdmin() {
    jdbc.update("delete from account where role = 'CUSTOMER'");
    clock.now = Instant.now();
  }

  private ResultActions send(String path, String email, String password) throws Exception {
    return mvc.perform(
        post(path)
            .with(csrf())
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"email\":\"%s\",\"password\":\"%s\"}".formatted(email, password)));
  }

  private Cookie register(String email) throws Exception {
    return send("/api/auth/register", email, "correct-horse")
        .andExpect(status().isCreated())
        .andReturn()
        .getResponse()
        .getCookie("session");
  }

  private static String profile(String name, String phone, String state, String postcode) {
    return """
    {"name":"%s","phone":"%s","addressLine1":" 1 Jalan Mawar ","addressLine2":"",
     "city":"Shah Alam","state":"%s","postcode":"%s"}
    """
        .formatted(name, phone, state, postcode);
  }

  private ResultActions saveProfile(Cookie session, String body) throws Exception {
    return mvc.perform(
        put("/api/profile")
            .with(csrf())
            .cookie(session)
            .contentType(MediaType.APPLICATION_JSON)
            .content(body));
  }

  @Test
  void registeringSignsInWithACookieScriptsCannotRead() throws Exception {
    send("/api/auth/register", "  Aina@Example.com ", "correct-horse")
        .andExpect(status().isCreated())
        .andExpect(cookie().httpOnly("session", true))
        .andExpect(cookie().sameSite("session", "Lax"))
        .andExpect(cookie().maxAge("session", 7200))
        .andExpect(jsonPath("$.email").value("aina@example.com"))
        .andExpect(jsonPath("$.role").value("CUSTOMER"));
  }

  @Test
  void storesOnlyASaltedHash() throws Exception {
    register("aina@example.com");
    register("ben@example.com");
    var hashes =
        jdbc.queryForList(
            "select password_hash from account where role = 'CUSTOMER'", String.class);
    assertThat(hashes).doesNotContain("correct-horse").doesNotHaveDuplicates();
  }

  @Test
  void refusesASecondAccountForTheSameEmail() throws Exception {
    register("aina@example.com");
    send("/api/auth/register", "AINA@example.com", "another-password")
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.detail").value("Email already registered"));
  }

  @Test
  void refusesBadEmailsAndPasswords() throws Exception {
    send("/api/auth/register", "not-an-email", "correct-horse").andExpect(status().isBadRequest());
    send("/api/auth/register", "a@example.com", "short12").andExpect(status().isBadRequest());
    send("/api/auth/register", "a@example.com", "é".repeat(37)).andExpect(status().isBadRequest());
  }

  @Test
  void signsInAndShowsWhoIsSignedIn() throws Exception {
    register("aina@example.com");
    var session =
        send("/api/auth/login", "Aina@example.com", "correct-horse")
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getCookie("session");
    mvc.perform(get("/api/auth/me").cookie(session))
        .andExpect(jsonPath("$.email").value("aina@example.com"));
    mvc.perform(get("/api/auth/me")).andExpect(status().isUnauthorized());
  }

  @Test
  void refusesWrongPasswordsAndUnknownEmailsAlike() throws Exception {
    register("aina@example.com");
    send("/api/auth/login", "aina@example.com", "wrong-password")
        .andExpect(status().isUnauthorized());
    send("/api/auth/login", "nobody@example.com", "wrong-password")
        .andExpect(status().isUnauthorized());
  }

  @Test
  void locksTheAccountForFifteenMinutesAfterFiveFailures() throws Exception {
    register("aina@example.com");
    for (int i = 0; i < 5; i++) {
      send("/api/auth/login", "aina@example.com", "wrong-password")
          .andExpect(status().isUnauthorized());
    }
    send("/api/auth/login", "aina@example.com", "correct-horse")
        .andExpect(status().isTooManyRequests());
    clock.now = clock.now.plus(Duration.ofMinutes(16));
    send("/api/auth/login", "aina@example.com", "correct-horse").andExpect(status().isOk());
  }

  @Test
  void forgetsFailuresOlderThanFifteenMinutes() throws Exception {
    register("aina@example.com");
    for (int i = 0; i < 4; i++) {
      send("/api/auth/login", "aina@example.com", "wrong-password");
    }
    clock.now = clock.now.plus(Duration.ofMinutes(16));
    send("/api/auth/login", "aina@example.com", "wrong-password");
    send("/api/auth/login", "aina@example.com", "correct-horse").andExpect(status().isOk());
  }

  @Test
  void signingOutClearsTheCookie() throws Exception {
    mvc.perform(post("/api/auth/logout").with(csrf()).cookie(register("aina@example.com")))
        .andExpect(status().isNoContent())
        .andExpect(cookie().maxAge("session", 0));
  }

  @Test
  void refusesAnExpiredOrTamperedToken() throws Exception {
    var session = register("aina@example.com");
    mvc.perform(get("/api/auth/me").cookie(new Cookie("session", session.getValue() + "x")))
        .andExpect(status().isUnauthorized());
    clock.now = clock.now.plus(Duration.ofHours(2).plusMinutes(1));
    mvc.perform(get("/api/auth/me").cookie(session)).andExpect(status().isUnauthorized());
  }

  @Test
  void refusesAStateChangeWithoutTheCsrfToken() throws Exception {
    var session = register("aina@example.com");
    mvc.perform(
            put("/api/profile")
                .cookie(session)
                .contentType(MediaType.APPLICATION_JSON)
                .content(profile("Aina", "", "Selangor", "40000")))
        .andExpect(status().isForbidden());
  }

  @Test
  void savesAndShowsOnlyTheCallersProfile() throws Exception {
    var aina = register("aina@example.com");
    var ben = register("ben@example.com");
    saveProfile(aina, profile(" Aina ", "012-345 6789", "Selangor", "40000"))
        .andExpect(status().isOk());
    mvc.perform(get("/api/profile").cookie(aina))
        .andExpect(jsonPath("$.name").value("Aina"))
        .andExpect(jsonPath("$.phone").value("+60123456789"))
        .andExpect(jsonPath("$.addressLine1").value("1 Jalan Mawar"));
    mvc.perform(get("/api/profile").cookie(ben)).andExpect(jsonPath("$.name").value(""));
  }

  @Test
  void refusesAnAddressOutsideTheRules() throws Exception {
    var session = register("aina@example.com");
    saveProfile(session, profile("Aina", "", "Selangor", "4000"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.errors.postcode").exists());
    saveProfile(session, profile("Aina", "", "Bangkok", "40000"))
        .andExpect(status().isBadRequest());
    saveProfile(session, profile("Aina", "12345", "Selangor", "40000"))
        .andExpect(status().isBadRequest());
    saveProfile(session, profile("a".repeat(101), "", "Selangor", "40000"))
        .andExpect(status().isBadRequest());
  }

  @Test
  void theSeededAdminCanSignInButHasNoCustomerProfile() throws Exception {
    var session =
        send("/api/auth/login", "admin@test.local", "admin-test-password")
            .andExpect(jsonPath("$.role").value("ADMIN"))
            .andReturn()
            .getResponse()
            .getCookie("session");
    mvc.perform(get("/api/profile").cookie(session)).andExpect(status().isForbidden());
    mvc.perform(get("/api/profile")).andExpect(status().isUnauthorized());
  }
}
