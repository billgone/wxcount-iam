/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.config;

import com.wxcount.common.json.JacksonHelper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.PrintWriter;
import java.io.StringWriter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SecurityConfigTest {

  private final SecurityConfig config = new SecurityConfig(JacksonHelper.DEFAULT);

  @Test
  @DisplayName("accessDeniedHandler: 设 403 + application/json + body 含 errorCode")
  void accessDeniedHandler_writesJson() throws Exception {
    var m = SecurityConfig.class.getDeclaredMethod("accessDeniedHandler");
    m.setAccessible(true);
    var handler = m.invoke(config);
    var req = mock(HttpServletRequest.class);
    var resp = mock(HttpServletResponse.class);
    var sw = new StringWriter();
    var pw = new PrintWriter(sw);
    when(resp.getWriter()).thenReturn(pw);

    ((org.springframework.security.web.access.AccessDeniedHandler) handler)
        .handle(req, resp, new AccessDeniedException("denied"));
    pw.flush();

    verify(resp).setStatus(HttpServletResponse.SC_FORBIDDEN);
    verify(resp).setContentType("application/json;charset=UTF-8");
    String body = sw.toString();
    assertEquals(true, body.contains("IAM-1022"), "body 应含错误码 IAM-1022(ACCESS_DENIED): " + body);
  }

  @Test
  @DisplayName("corsConfigurationSource: dev profile CORS 全放行 + 允许凭证")
  void corsConfigurationSource_allowsAllWithCredentials() {
    var source = config.corsConfigurationSource();
    var cors =
        ((org.springframework.web.cors.UrlBasedCorsConfigurationSource) source)
            .getCorsConfigurations()
            .get("/**");

    assertNotNull(cors);
    assertEquals(true, cors.getAllowedOriginPatterns().contains("*"));
    assertEquals(java.util.List.of("*"), cors.getAllowedMethods());
    assertEquals(true, Boolean.TRUE.equals(cors.getAllowCredentials()));
  }

  @Test
  @DisplayName("jwtDecoder: 无 JWKSource 装配（无租户路由 context）退化为纯 HS256 decoder")
  void jwtDecoder_withoutJwkSource_hs256Only() throws Exception {
    var keyService = new com.wxcount.iam.core.security.JwtKeyService(secretProps());
    var decoder = config.jwtDecoder(keyService, emptyProvider(), emptyProvider());

    String token = hs256Token(keyService, "u1");
    assertEquals(
        "u1", decoder.decode(token).getSubject(), "无 JWKSource 时 jwtDecoder 应为纯 HS256（负面用例通道）");
  }

  @Test
  @DisplayName("jwtDecoder: 有 JWKSource 装配 → 算法分发 decoder（EdDSA+HS256 双腿）")
  void jwtDecoder_withJwkSource_dispatchesByAlgorithm() throws Exception {
    var keyService = new com.wxcount.iam.core.security.JwtKeyService(secretProps());
    com.nimbusds.jose.jwk.source.JWKSource<com.nimbusds.jose.proc.SecurityContext> jwkSource =
        (selector, ctx) -> java.util.List.of();
    var idpProps = new com.wxcount.iam.core.oauth2.as.IdpProperties();
    var decoder =
        config.jwtDecoder(keyService, singleProvider(jwkSource), singleProvider(idpProps));
    assertTrue(
        decoder instanceof com.wxcount.iam.core.security.AlgDispatchJwtDecoder,
        "有 JWKSource 时 jwtDecoder 应为算法分发 decoder");

    assertEquals("u1", decoder.decode(hs256Token(keyService, "u1")).getSubject());
  }

  private static <T> org.springframework.beans.factory.ObjectProvider<T> emptyProvider() {
    return new org.springframework.beans.factory.ObjectProvider<>() {
      @Override
      public T getObject(Object... args) {
        throw new UnsupportedOperationException();
      }

      @Override
      public T getObject() {
        throw new UnsupportedOperationException();
      }

      @Override
      public T getIfAvailable() {
        return null;
      }

      @Override
      public T getIfUnique() {
        return null;
      }

      @Override
      public java.util.stream.Stream<T> stream() {
        return java.util.stream.Stream.empty();
      }
    };
  }

  private static <T> org.springframework.beans.factory.ObjectProvider<T> singleProvider(T bean) {
    return new org.springframework.beans.factory.ObjectProvider<>() {
      @Override
      public T getObject(Object... args) {
        return bean;
      }

      @Override
      public T getObject() {
        return bean;
      }

      @Override
      public T getIfAvailable() {
        return bean;
      }

      @Override
      public T getIfUnique() {
        return bean;
      }

      @Override
      public java.util.stream.Stream<T> stream() {
        return java.util.stream.Stream.of(bean);
      }
    };
  }

  private static com.wxcount.iam.core.security.JwtProperties secretProps() {
    var props = new com.wxcount.iam.core.security.JwtProperties();
    props.setSecretKey("ut-secret-key-0123456789-0123456789-abcdef");
    return props;
  }

  @Test
  @DisplayName("jwtDecoder: 有 JWKSource 但 IdpProperties 缺席 → issuer null（不挂 iss 校验）")
  void jwtDecoder_withJwkSource_withoutIdpProperties_issuerNull() throws Exception {
    var keyService = new com.wxcount.iam.core.security.JwtKeyService(secretProps());
    com.nimbusds.jose.jwk.source.JWKSource<com.nimbusds.jose.proc.SecurityContext> jwkSource =
        (selector, ctx) -> java.util.List.of();

    var decoder = config.jwtDecoder(keyService, singleProvider(jwkSource), emptyProvider());
    assertTrue(
        decoder instanceof com.wxcount.iam.core.security.AlgDispatchJwtDecoder,
        "有 JWKSource、无 IdpProperties 时仍应为算法分发 decoder");
    assertEquals("u1", decoder.decode(hs256Token(keyService, "u1")).getSubject());
  }

  private static String hs256Token(
      com.wxcount.iam.core.security.JwtKeyService keyService, String subject) throws Exception {
    java.time.Instant now = java.time.Instant.now();
    var claims =
        new com.nimbusds.jwt.JWTClaimsSet.Builder()
            .subject(subject)
            .issueTime(java.util.Date.from(now))
            .expirationTime(java.util.Date.from(now.plusSeconds(900)))
            .build();
    var signed =
        new com.nimbusds.jwt.SignedJWT(
            new com.nimbusds.jose.JWSHeader(com.nimbusds.jose.JWSAlgorithm.HS256), claims);
    signed.sign(new com.nimbusds.jose.crypto.MACSigner(keyService.getSecretKey()));
    return signed.serialize();
  }
}
