/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.oauth2.as;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.oauth2.server.authorization.OAuth2AuthorizationServerConfigurer;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.AuthorizationServerSettings;
import org.springframework.security.oauth2.server.authorization.token.DelegatingOAuth2TokenGenerator;
import org.springframework.security.oauth2.server.authorization.token.JwtEncodingContext;
import org.springframework.security.oauth2.server.authorization.token.JwtGenerator;
import org.springframework.security.oauth2.server.authorization.token.OAuth2AccessTokenGenerator;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenCustomizer;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenGenerator;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.MediaTypeRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatchers;
import org.springframework.web.accept.HeaderContentNegotiationStrategy;

@Configuration
@EnableConfigurationProperties(IdpProperties.class)
public class AuthorizationServerSecurityConfig {

  static final String TOKEN_ENDPOINT = "/oauth2/token";

  private static final String EDDSA_SIGNING_ALG = "EdDSA";

  @SuppressFBWarnings("THROWS_METHOD_THROWS_CLAUSE_BASIC_EXCEPTION")
  @SuppressWarnings("PMD.SignatureDeclareThrowsException")
  @Bean
  @Order(0)
  public SecurityFilterChain authorizationServerSecurityFilterChain(
      HttpSecurity http,
      RegisteredClientRepository registeredClientRepository,
      IdpProperties idpProperties)
      throws Exception {

    OAuth2AuthorizationServerConfigurer asConfigurer = new OAuth2AuthorizationServerConfigurer();

    MediaTypeRequestMatcher textHtmlRequestMatcher =
        new MediaTypeRequestMatcher(new HeaderContentNegotiationStrategy(), MediaType.TEXT_HTML);
    textHtmlRequestMatcher.setUseEquals(true);
    http.securityMatcher(
            RequestMatchers.anyOf(
                asConfigurer.getEndpointsMatcher(),
                PathPatternRequestMatcher.pathPattern(HttpMethod.GET, "/idp/login"),
                PathPatternRequestMatcher.pathPattern(HttpMethod.POST, "/idp/api/login"),
                PathPatternRequestMatcher.pathPattern(HttpMethod.POST, "/idp/api/login/totp"),
                PathPatternRequestMatcher.pathPattern(HttpMethod.GET, "/idp/api/branding")))
        .authorizeHttpRequests(
            auth ->
                auth.requestMatchers(
                        PathPatternRequestMatcher.pathPattern(HttpMethod.GET, "/idp/login"),
                        PathPatternRequestMatcher.pathPattern(HttpMethod.POST, "/idp/api/login"),
                        PathPatternRequestMatcher.pathPattern(
                            HttpMethod.POST, "/idp/api/login/totp"),
                        PathPatternRequestMatcher.pathPattern(HttpMethod.GET, "/idp/api/branding"))
                    .permitAll()
                    .anyRequest()
                    .authenticated())
        .csrf(
            csrf ->
                csrf.csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                    .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler()))
        .exceptionHandling(
            eh ->

                eh.defaultAuthenticationEntryPointFor(
                        new ContinueAwareLoginUrlAuthenticationEntryPoint("/idp/login"),
                        PathPatternRequestMatcher.pathPattern(HttpMethod.GET, "/oauth2/authorize"))
                    .defaultAuthenticationEntryPointFor(
                        new ContinueAwareLoginUrlAuthenticationEntryPoint("/idp/login"),
                        textHtmlRequestMatcher))

        .cors(Customizer.withDefaults())
        .with(
            asConfigurer,
            as ->
                as.registeredClientRepository(registeredClientRepository)

                    .clientAuthentication(
                        clientAuthentication -> {
                          clientAuthentication.authenticationConverter(
                              new IdpPublicClientAuthenticationConverter());
                          clientAuthentication.authenticationProvider(
                              new IdpPublicClientAuthenticationProvider(
                                  registeredClientRepository));
                        })
                    .oidc(
                        oidc ->

                            oidc.providerConfigurationEndpoint(
                                endpoint ->
                                    endpoint.providerConfigurationCustomizer(
                                        metadata ->
                                            metadata.idTokenSigningAlgorithms(
                                                algs -> {
                                                  algs.clear();
                                                  algs.add(EDDSA_SIGNING_ALG);
                                                }))))
                    .authorizationServerSettings(buildSettings(idpProperties)))
        .oauth2ResourceServer(rs -> rs.jwt(Customizer.withDefaults()));
    return http.build();
  }

  static final class ContinueAwareLoginUrlAuthenticationEntryPoint
      extends LoginUrlAuthenticationEntryPoint {

    ContinueAwareLoginUrlAuthenticationEntryPoint(String loginFormUrl) {
      super(loginFormUrl);
    }

    @Override
    protected String determineUrlToUseForThisRequest(
        HttpServletRequest request,
        HttpServletResponse response,
        AuthenticationException exception) {
      String query = request.getQueryString();
      String current = request.getRequestURI() + (query == null ? "" : "?" + query);
      return "/idp/login?continue=" + URLEncoder.encode(current, StandardCharsets.UTF_8);
    }
  }

  private AuthorizationServerSettings buildSettings(IdpProperties props) {
    AuthorizationServerSettings.Builder builder =
        AuthorizationServerSettings.builder().tokenEndpoint(TOKEN_ENDPOINT);
    String issuer = props.getIssuer();
    if (issuer != null && !issuer.isBlank()) {
      builder.issuer(issuer);
    }
    return builder.build();
  }

  @Bean
  public JwtEncoder idpJwtEncoder(IdpJwkSource jwkSource) {
    return new Ed25519JwtEncoder(jwkSource.signingKey());
  }

  @Bean
  public OAuth2TokenGenerator<?> idpTokenGenerator(
      JwtEncoder jwtEncoder, OAuth2TokenCustomizer<JwtEncodingContext> jwtCustomizer) {
    JwtGenerator jwtGenerator = new JwtGenerator(jwtEncoder);
    jwtGenerator.setJwtCustomizer(jwtCustomizer);
    OAuth2AccessTokenGenerator accessTokenGenerator = new OAuth2AccessTokenGenerator();
    return new DelegatingOAuth2TokenGenerator(
        jwtGenerator, accessTokenGenerator, new IdpRefreshTokenGenerator());
  }
}
