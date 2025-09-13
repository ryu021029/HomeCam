package com.hometek.homecamserver.common.security;

import com.hometek.homecamserver.common.exception.CustomException;
import com.hometek.homecamserver.user.entity.MemberRole;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.*;
import java.util.stream.Collectors;

@Component
public class JwtTokenProvider {

  @Value("${security.jwt.token.secret-key:secret-key}")
  private String secret;

  @Value("${security.jwt.token.expire-length:3600000}") // 1h
  private long validityInMs;

  private Key key;

  private final MyUserDetails myUserDetails;

  public JwtTokenProvider(MyUserDetails myUserDetails) {
    this.myUserDetails = myUserDetails;
  }

  @PostConstruct
  protected void init() {
    // JJWT 0.12.x: HMAC 키는 Key 객체로 직접 생성
    this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
  }

  public String createToken(String username, List<MemberRole> roles) {
    Map<String, Object> claims = new HashMap<>();
    // 권한을 문자열 배열로 저장 (예: ["ROLE_ADMIN", "ROLE_USER"])
    claims.put("auth", roles.stream()
            .map(MemberRole::getAuthority)
            .filter(Objects::nonNull)
            .collect(Collectors.toList()));

    Date now = new Date();
    Date exp = new Date(now.getTime() + validityInMs);

    return Jwts.builder()
            .subject(username)
            .claims(claims)
            .issuedAt(now)
            .expiration(exp)
            .signWith(key) // 0.12.x 방식
            .compact();
  }

  public Authentication getAuthentication(String token) {
    String username = getUsername(token);
    UserDetails userDetails = myUserDetails.loadUserByUsername(username);
    return new UsernamePasswordAuthenticationToken(userDetails, "", userDetails.getAuthorities());
  }

  public String getUsername(String token) {
    Claims claims = Jwts.parser()
            .verifyWith((SecretKey) key)
            .build()
            .parseSignedClaims(token)
            .getPayload();
    return claims.getSubject();
  }

  public String resolveToken(HttpServletRequest req) {
    // (기존 로직 유지) 로그인 페이지 GET 접근 시 세션 토큰 초기화
    if ("GET".equalsIgnoreCase(req.getMethod()) &&
            "/v1/user/login".equalsIgnoreCase(req.getRequestURI())) {
      req.getSession().setAttribute("token", "");
      return null;
    }

    String bearer = req.getHeader("Authorization");
    if (bearer != null && bearer.startsWith("Bearer ")) {
      return bearer.substring(7);
    }

    Object sToken = req.getSession().getAttribute("token");
    if (sToken instanceof String st && !st.isEmpty()) {
      return st;
    }
    return null;
  }

  public boolean validateToken(String token) {
    try {
      Jwts.parser().verifyWith((SecretKey) key).build().parseSignedClaims(token);
      return true;
    } catch (JwtException | IllegalArgumentException e) {
      throw new CustomException("Expired or invalid JWT token", HttpStatus.UNAUTHORIZED);
    }
  }
}
