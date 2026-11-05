/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.config;

import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import com.wxcount.common.error.ErrorResponse;
import com.wxcount.common.exception.ForbiddenException;
import com.wxcount.common.json.Jackson;
import com.wxcount.iam.core.oauth2.as.IdpProperties;
import com.wxcount.iam.core.security.AlgDispatchJwtDecoder;
import com.wxcount.iam.core.security.JwtAuthenticationEntryPoint;
import com.wxcount.iam.core.security.JwtKeyService;
import com.wxcount.iam.core.security.JwtProperties;
import com.wxcount.iam.sdk.error.IamErrorCode;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@EnableConfigurationProperties(JwtProperties.class)
@ConditionalOnBean(JwtKeyService.class)
@SuppressWarnings({
  "PMD.CouplingBetweenObjects"
})

public class SecurityConfig {

  private final Jackson jackson;

  public SecurityConfig(Jackson jackson) {
    this.jackson = jackson;
  }

  @SuppressFBWarnings("THROWS_METHOD_THROWS_CLAUSE_BASIC_EXCEPTION")
  @SuppressWarnings("PMD.SignatureDeclareThrowsException")
  @Bean
  public SecurityFilterChain securityFilterChain(
      HttpSecurity http,
      JwtDecoder jwtDecoder,
      Converter<Jwt, AbstractAuthenticationToken> jwtAuthenticationConverter,
      JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint)
      throws Exception {
    http.csrf(AbstractHttpConfigurer::disable)

        .cors(Customizer.withDefaults())
        .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authorizeHttpRequests(
            auth ->
                auth.requestMatchers(
                        "/api/iam/register",
                        "/api/iam/users/invite/accept",

                        "/api/ping",

                        "/api/event-subscriptions",
                        "/api/admin/events/sync",
                        "/actuator",
                        "/actuator/health",
                        "/actuator/health/**",
                        "/actuator/beans",
                        "/actuator/beans/**",
                        "/actuator/metrics",
                        "/actuator/metrics/**",
                        "/devtools/**",
                        "/v3/api-docs/**",
                        "/swagger-ui/**",
                        "/swagger-ui.html")
                    .permitAll()
                    .anyRequest()
                    .authenticated())
        .oauth2ResourceServer(
            oauth -> {
              oauth.jwt(
                  jwt ->

                      jwt.decoder(jwtDecoder)
                          .jwtAuthenticationConverter(jwtAuthenticationConverter));

              oauth.authenticationEntryPoint(jwtAuthenticationEntryPoint);
            })

        .exceptionHandling(eh -> eh.accessDeniedHandler(accessDeniedHandler()));
    return http.build();
  }

  private org.springframework.security.web.access.AccessDeniedHandler accessDeniedHandler() {
    return (request, response, accessDeniedException) -> {
      ForbiddenException ex = new ForbiddenException(IamErrorCode.ACCESS_DENIED);
      ErrorResponse body = ErrorResponse.of(ex);
      response.setStatus(HttpServletResponse.SC_FORBIDDEN);
      response.setContentType("application/json;charset=UTF-8");
      response.getWriter().write(jackson.str(body));
    };
  }

  @Bean
  @Profile({"dev", "e2e"})
  public CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration config = new CorsConfiguration();
    config.setAllowedOriginPatterns(List.of("*"));
    config.setAllowedMethods(List.of("*"));
    config.setAllowedHeaders(List.of("*"));
    config.setAllowCredentials(true);
    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", config);
    return source;
  }

  @Bean
  public JwtDecoder jwtDecoder(
      JwtKeyService keyService,
      ObjectProvider<JWKSource<SecurityContext>> idpJwkSource,
      ObjectProvider<IdpProperties> idpProperties) {
    JwtDecoder hs256 = NimbusJwtDecoder.withSecretKey(keyService.getSecretKey()).build();
    JWKSource<SecurityContext> jwkSource = idpJwkSource.getIfAvailable();
    if (jwkSource == null) {
      return hs256;
    }
    IdpProperties props = idpProperties.getIfAvailable();
    String issuer = props == null ? null : props.getIssuer();
    return AlgDispatchJwtDecoder.of(AlgDispatchJwtDecoder.ed25519Decoder(jwkSource, issuer), hs256);
  }

  @Bean
  public Converter<Jwt, AbstractAuthenticationToken> jwtAuthenticationConverter() {
    return new JwtAuthenticationConverter();
  }
}
