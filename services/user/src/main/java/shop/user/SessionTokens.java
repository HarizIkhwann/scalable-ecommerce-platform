package shop.user;

import java.time.Clock;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;

@Component
class SessionTokens {

  static final String COOKIE = "session";

  private final JwtEncoder encoder;
  private final Clock clock;
  private final Duration lifetime;
  private final boolean secure;

  SessionTokens(
      JwtEncoder encoder,
      Clock clock,
      @Value("${shop.session-lifetime}") Duration lifetime,
      @Value("${shop.cookie-secure}") boolean secure) {
    this.encoder = encoder;
    this.clock = clock;
    this.lifetime = lifetime;
    this.secure = secure;
  }

  ResponseCookie issue(Account account) {
    var now = clock.instant();
    var claims =
        JwtClaimsSet.builder()
            .subject(String.valueOf(account.getId()))
            .claim("email", account.getEmail())
            .claim("role", account.getRole().name())
            .issuedAt(now)
            .expiresAt(now.plus(lifetime))
            .build();
    var header = JwsHeader.with(SignatureAlgorithm.RS256).build();
    var token = encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    return cookie(token, lifetime);
  }

  ResponseCookie expired() {
    return cookie("", Duration.ZERO);
  }

  private ResponseCookie cookie(String value, Duration maxAge) {
    return ResponseCookie.from(COOKIE, value)
        .httpOnly(true)
        .secure(secure)
        .sameSite("Lax")
        .path("/")
        .maxAge(maxAge)
        .build();
  }
}
