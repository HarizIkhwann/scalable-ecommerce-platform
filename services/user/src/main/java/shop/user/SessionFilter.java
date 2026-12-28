package shop.user;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.WebUtils;

/**
 * Signs the caller in from the session cookie. Written by hand on purpose: Spring's resource server
 * support switches CSRF protection off for requests it recognises a token on.
 */
class SessionFilter extends OncePerRequestFilter {

  private final JwtDecoder decoder;

  SessionFilter(JwtDecoder decoder) {
    this.decoder = decoder;
  }

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain chain)
      throws ServletException, IOException {
    var cookie = WebUtils.getCookie(request, SessionTokens.COOKIE);
    if (cookie != null) {
      try {
        var token = decoder.decode(cookie.getValue());
        var caller =
            new Caller(
                Long.parseLong(token.getSubject()),
                token.getClaimAsString("email"),
                Role.valueOf(token.getClaimAsString("role")));
        var context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(
            UsernamePasswordAuthenticationToken.authenticated(
                caller, null, List.of(new SimpleGrantedAuthority("ROLE_" + caller.role()))));
        SecurityContextHolder.setContext(context);
      } catch (JwtException e) {
        // An expired or altered token is the same as not being signed in.
      }
    }
    chain.doFilter(request, response);
  }
}
