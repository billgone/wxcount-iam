/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.config;

import com.wxcount.common.error.ErrorResponse;
import com.wxcount.common.exception.ForbiddenException;
import com.wxcount.common.json.Jackson;
import com.wxcount.iam.core.security.JwtAuthenticationEntryPoint;
import com.wxcount.iam.core.security.JwtKeyService;
import com.wxcount.iam.sdk.error.IamErrorCode;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;

@Configuration
@EnableWebSecurity
@ConditionalOnBean(JwtKeyService.class)
public class PlatformSecurityConfig {

  private final JwtDecoder jwtDecoder;
  private final Converter<Jwt, AbstractAuthenticationToken> jwtAuthenticationConverter;
  private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;
  private final Jackson jackson;

  public PlatformSecurityConfig(
      JwtDecoder jwtDecoder,
      Converter<Jwt, AbstractAuthenticationToken> jwtAuthenticationConverter,
      JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint,
      Jackson jackson) {
    this.jwtDecoder = jwtDecoder;
    this.jwtAuthenticationConverter = jwtAuthenticationConverter;
    this.jwtAuthenticationEntryPoint = jwtAuthenticationEntryPoint;
    this.jackson = jackson;
  }

  @SuppressWarnings("PMD.SignatureDeclareThrowsException")
  @SuppressFBWarnings("THROWS_METHOD_THROWS_CLAUSE_BASIC_EXCEPTION")
  @Bean
  @Order(1)
  public SecurityFilterChain platformSecurityFilterChain(HttpSecurity http) throws Exception {

    http.securityMatcher("/api/platform/**")
        .csrf(AbstractHttpConfigurer::disable)
        .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authorizeHttpRequests(auth -> auth.anyRequest().access(platformTokenGate()))
        .oauth2ResourceServer(
            oauth ->
                oauth
                    .jwt(
                        jwt ->
                            jwt.decoder(jwtDecoder)
                                .jwtAuthenticationConverter(jwtAuthenticationConverter))

                    .authenticationEntryPoint(jwtAuthenticationEntryPoint))

        .exceptionHandling(eh -> eh.accessDeniedHandler(accessDeniedHandler()));
    return http.build();
  }

  private static AuthorizationManager<RequestAuthorizationContext> platformTokenGate() {
    return (authenticationSupplier, context) -> {
      Authentication authentication = authenticationSupplier.get();
      boolean platformToken =
          authentication != null
              && authentication.isAuthenticated()
              && authentication.getPrincipal() instanceof Jwt jwt
              && "".equals(jwt.getClaimAsString("tenant"));
      return new AuthorizationDecision(platformToken);
    };
  }

  private org.springframework.security.web.access.AccessDeniedHandler accessDeniedHandler() {
    return (request, response, accessDeniedException) -> {
      ForbiddenException forbidden = new ForbiddenException(IamErrorCode.ACCESS_DENIED);
      ErrorResponse body = ErrorResponse.of(forbidden);
      response.setStatus(HttpServletResponse.SC_FORBIDDEN);
      response.setContentType("application/json;charset=UTF-8");
      response.getWriter().write(jackson.str(body));
    };
  }
}
