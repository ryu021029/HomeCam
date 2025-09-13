package com.hometek.homecamserver.common.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
@RequiredArgsConstructor
public class SecurityConfig {

  private final JwtAuthenticationFilter jwtAuthenticationFilter;

  @Bean
  public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    http
            // JWT 기반이므로 CSRF 비활성
            .csrf(csrf -> csrf.disable())

            // 세션 미사용
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            // 인가 정책
            .authorizeHttpRequests(auth -> auth
                    .requestMatchers(
                            "/v1/user/plogin**", "/v1/user/login**",
                            "/v1/logInfo/challenge", "/v1/logInfo/register",
                            "/api/health","v1/user/register",
                            "/swagger-ui/**", "/v3/api-docs/**"
                    ).permitAll()
                    .anyRequest().authenticated()
            )

            // 필요 시 폼 로그인 유지 (JWT만 쓰면 제거 가능)
            .formLogin(form -> form
                    .loginPage("/v1/user/login")
                    .loginProcessingUrl("/v1/user/login")
                    .defaultSuccessUrl("/v1/web/list", true)
                    .permitAll()
            )

            .logout(logout -> logout.permitAll());

    // JWT 필터 추가 (기존 apply(Configurer) 대신)
    http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

    return http.build();
  }

  /**
   * 보안 필터 완전 무시할 경로 (정적 리소스/문서/H2 등)
   */
  @Bean
  public WebSecurityCustomizer webSecurityCustomizer() {
    return web -> web.ignoring().requestMatchers(
            "/v3/api-docs",
            "/swagger-resources/**",
            "/swagger-ui/index.html",
            "/configuration/**",
            "/webjars/**",
            "/static/**",
            "/h2-console/**/**"
    );
  }

  @Bean
  public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder(12);
  }

  /**
   * AuthenticationManager 주입 (Adapter 제거 이후)
   */
  @Bean
  public AuthenticationManager authenticationManager(AuthenticationConfiguration conf) throws Exception {
    return conf.getAuthenticationManager();
  }
}
