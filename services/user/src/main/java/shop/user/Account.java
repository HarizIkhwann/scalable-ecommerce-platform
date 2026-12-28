package shop.user;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.Duration;
import java.time.Instant;

@Entity
class Account {
  private static final int MAX_FAILURES = 5;
  private static final Duration FAILURE_WINDOW = Duration.ofMinutes(15);

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String email;
  private String passwordHash;

  @Enumerated(EnumType.STRING)
  private Role role;

  private int failedAttempts;
  private Instant firstFailedAt;
  private Instant lockedUntil;

  protected Account() {}

  Account(String email, String passwordHash, Role role) {
    this.email = email;
    this.passwordHash = passwordHash;
    this.role = role;
  }

  Long getId() {
    return id;
  }

  String getEmail() {
    return email;
  }

  String getPasswordHash() {
    return passwordHash;
  }

  Role getRole() {
    return role;
  }

  boolean isLocked(Instant now) {
    return lockedUntil != null && now.isBefore(lockedUntil);
  }

  void recordFailure(Instant now) {
    if (firstFailedAt == null || now.isAfter(firstFailedAt.plus(FAILURE_WINDOW))) {
      firstFailedAt = now;
      failedAttempts = 0;
    }
    if (++failedAttempts >= MAX_FAILURES) {
      lockedUntil = now.plus(FAILURE_WINDOW);
      firstFailedAt = null;
    }
  }

  void recordSuccess() {
    failedAttempts = 0;
    firstFailedAt = null;
    lockedUntil = null;
  }
}
