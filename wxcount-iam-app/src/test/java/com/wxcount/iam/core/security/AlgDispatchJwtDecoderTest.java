/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.security;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.Ed25519Signer;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.jwk.Curve;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.KeyUse;
import com.nimbusds.jose.jwk.OctetKeyPair;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AlgDispatchJwtDecoderTest {

  @Test
  @DisplayName("EdDSA token → JWKSource 验签腿（真实 Ed25519 签发 + 解码）")
  void eddsaToken_verifiesViaJwkSource() throws Exception {
    OctetKeyPair key = generateEd25519();
    JWKSource<SecurityContext> jwkSource =
        new ImmutableJWKSet<>(new JWKSet(List.of(key.toPublicJWK())));
    JwtDecoder eddsaLeg = AlgDispatchJwtDecoder.ed25519Decoder(jwkSource, null);

    String token = signEd25519(key, "user-1");
    Jwt jwt = eddsaLeg.decode(token);
    assertEquals("user-1", jwt.getSubject());
    assertNotNull(jwt.getExpiresAt(), "默认时间戳校验生效（exp 在场）");
  }

  @Test
  @DisplayName("EdDSA token + issuer 配置 → iss 不符拒绝（JwtValidators.createDefaultWithIssuer）")
  void eddsaToken_issuerMismatchRejected() throws Exception {
    OctetKeyPair key = generateEd25519();
    JWKSource<SecurityContext> jwkSource =
        new ImmutableJWKSet<>(new JWKSet(List.of(key.toPublicJWK())));
    JwtDecoder eddsaLeg = AlgDispatchJwtDecoder.ed25519Decoder(jwkSource, "https://idp.example");

    String token = signEd25519(key, "user-1");
    assertThrows(
        org.springframework.security.oauth2.jwt.JwtValidationException.class,
        () -> eddsaLeg.decode(token),
        "iss 与配置不符必须拒绝");
  }

  @Test
  @DisplayName("分发：EdDSA token → EdDSA 腿；HS256 token → HS256 腿；RS256 → BadJwtException")
  void dispatch_byAlgorithm() throws Exception {
    OctetKeyPair key = generateEd25519();
    JwtDecoder eddsaLeg =
        AlgDispatchJwtDecoder.ed25519Decoder(
            new ImmutableJWKSet<>(new JWKSet(List.of(key.toPublicJWK()))), null);
    String hs256Secret = "ut-secret-key-0123456789-0123456789-abcdef";
    JwtDecoder hs256Leg =
        NimbusJwtDecoder.withSecretKey(
                new javax.crypto.spec.SecretKeySpec(
                    hs256Secret.getBytes(java.nio.charset.StandardCharsets.UTF_8), "HmacSHA256"))
            .build();
    AlgDispatchJwtDecoder decoder = AlgDispatchJwtDecoder.of(eddsaLeg, hs256Leg);

    Jwt eddsa = decoder.decode(signEd25519(key, "user-ed"));
    assertEquals("user-ed", eddsa.getSubject(), "EdDSA token 走 EdDSA 验签腿");

    Jwt hs256 = decoder.decode(signHs256(hs256Secret, "admin-1"));
    assertEquals("admin-1", hs256.getSubject(), "HS256 token 走对称密钥腿");

    String rs256Token = signWithUnsupportedAlg(hs256Secret);
    assertThrows(BadJwtException.class, () -> decoder.decode(rs256Token), "未知 alg 必须直接拒绝");
  }

  @Test
  @DisplayName("畸形 token → BadJwtException（401 IAM-1005 语义，而非 500）")
  void malformedToken_badJwt() {
    JwtDecoder hs256Leg =
        NimbusJwtDecoder.withSecretKey(
                new javax.crypto.spec.SecretKeySpec(
                    "ut-secret-key-0123456789-0123456789-abcdef"
                        .getBytes(java.nio.charset.StandardCharsets.UTF_8),
                    "HmacSHA256"))
            .build();
    AlgDispatchJwtDecoder decoder =
        AlgDispatchJwtDecoder.of(
            AlgDispatchJwtDecoder.ed25519Decoder(new ImmutableJWKSet<>(new JWKSet()), null),
            hs256Leg);
    assertThrows(BadJwtException.class, () -> decoder.decode("not-a-jwt"));
  }

  @Test
  @DisplayName("EdDSA 验签键集缓存：TTL 内连续解码只查一次 JWKSource（缓存命中）")
  void eddsaDecoder_jwkSetCachedWithinTtl() throws Exception {
    OctetKeyPair key = generateEd25519();
    java.util.concurrent.atomic.AtomicInteger loads =
        new java.util.concurrent.atomic.AtomicInteger();
    JWKSource<SecurityContext> counting =
        (selector, context) -> {
          loads.incrementAndGet();
          return new ImmutableJWKSet<>(new JWKSet(List.of(key.toPublicJWK())))
              .get(selector, context);
        };
    JwtDecoder decoder =
        AlgDispatchJwtDecoder.ed25519Decoder(counting, null, java.time.Duration.ofSeconds(30));

    decoder.decode(signEd25519(key, "user-1"));
    decoder.decode(signEd25519(key, "user-2"));
    assertEquals(1, loads.get(), "TTL 内重复解码必须命中缓存（JWKSource 只查一次）");
  }

  @Test
  @DisplayName("EdDSA 验签键集缓存：TTL 过期后再次解码重新查 JWKSource（过期刷新）")
  void eddsaDecoder_cacheExpiresAndRefreshes() throws Exception {
    OctetKeyPair key = generateEd25519();
    java.util.concurrent.atomic.AtomicInteger loads =
        new java.util.concurrent.atomic.AtomicInteger();
    JWKSource<SecurityContext> counting =
        (selector, context) -> {
          loads.incrementAndGet();
          return new ImmutableJWKSet<>(new JWKSet(List.of(key.toPublicJWK())))
              .get(selector, context);
        };
    JwtDecoder decoder =
        AlgDispatchJwtDecoder.ed25519Decoder(counting, null, java.time.Duration.ofMillis(100));

    decoder.decode(signEd25519(key, "user-1"));
    Thread.sleep(250);
    decoder.decode(signEd25519(key, "user-2"));
    assertEquals(2, loads.get(), "TTL 过期后必须重新查 JWKSource（缓存刷新）");
  }

  @Test
  @DisplayName("EdDSA 验签失败：异常消息带 token kid 与键集 kids（kid 轮换判读证据）")
  void eddsaVerifyFailure_messageCarriesTokenKidAndKeysetKids() throws Exception {
    OctetKeyPair signer = generateEd25519("ut-token-kid");
    OctetKeyPair keysetKey = generateEd25519("ut-keyset-kid");
    JwtDecoder decoder =
        AlgDispatchJwtDecoder.ed25519Decoder(
            new ImmutableJWKSet<>(new JWKSet(List.of(keysetKey.toPublicJWK()))), null);

    BadJwtException ex =
        assertThrows(BadJwtException.class, () -> decoder.decode(signEd25519(signer, "user-1")));
    String message = ex.getMessage();
    assertTrue(message.contains("token kid=ut-token-kid"), "消息须带 token kid: " + message);
    assertTrue(message.contains("keyset kids=[ut-keyset-kid]"), "消息须带键集 kids: " + message);
  }

  @Test
  @DisplayName("EdDSA 验签失败 + token 无 kid：消息显式记 kid=null、键集 kids 照实")
  void eddsaVerifyFailure_nullKidRecordedExplicitly() throws Exception {
    OctetKeyPair signer = generateEd25519("ut-no-kid-signer");
    OctetKeyPair keysetKey = generateEd25519("ut-only-key");
    JwtDecoder decoder =
        AlgDispatchJwtDecoder.ed25519Decoder(
            new ImmutableJWKSet<>(new JWKSet(List.of(keysetKey.toPublicJWK()))), null);

    BadJwtException ex =
        assertThrows(
            BadJwtException.class, () -> decoder.decode(signEd25519(signer, "user-1", null)));
    String message = ex.getMessage();
    assertTrue(message.contains("token kid=null"), "kid 缺失须显式记 kid=null: " + message);
    assertTrue(message.contains("keyset kids=[ut-only-key]"), "消息须带键集 kids: " + message);
  }

  private static OctetKeyPair generateEd25519() {
    return generateEd25519("ut-ed-key");
  }

  private static OctetKeyPair generateEd25519(String kid) {
    try {
      return new com.nimbusds.jose.jwk.gen.OctetKeyPairGenerator(Curve.Ed25519)
          .keyID(kid)
          .keyUse(KeyUse.SIGNATURE)
          .generate();
    } catch (com.nimbusds.jose.JOSEException e) {
      throw new IllegalStateException("UT Ed25519 keygen failed", e);
    }
  }

  private static String signEd25519(OctetKeyPair key, String subject) throws Exception {
    return signEd25519(key, subject, key.getKeyID());
  }

  private static String signEd25519(OctetKeyPair key, String subject, String kid) throws Exception {
    Instant now = Instant.now();
    JWTClaimsSet claims =
        new JWTClaimsSet.Builder()
            .subject(subject)
            .claim("tenant", "guolian")
            .issueTime(Date.from(now))
            .expirationTime(Date.from(now.plusSeconds(900)))
            .build();
    SignedJWT jwt =
        new SignedJWT(new JWSHeader.Builder(JWSAlgorithm.EdDSA).keyID(kid).build(), claims);
    jwt.sign(new Ed25519Signer(key));
    return jwt.serialize();
  }

  private static String signHs256(String secret, String subject) throws Exception {
    Instant now = Instant.now();
    JWTClaimsSet claims =
        new JWTClaimsSet.Builder()
            .subject(subject)
            .claim("tenant_code", "guolian")
            .claim("user_id", subject)
            .issueTime(Date.from(now))
            .expirationTime(Date.from(now.plusSeconds(900)))
            .build();
    SignedJWT jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claims);
    jwt.sign(new MACSigner(secret.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
    return jwt.serialize();
  }

  private static String signWithUnsupportedAlg(String secret) throws Exception {
    SignedJWT hs256 = SignedJWT.parse(signHs256(secret, "x"));
    SignedJWT fake =
        new SignedJWT(
            new JWSHeader.Builder(JWSAlgorithm.RS256).keyID("k1").build(), hs256.getJWTClaimsSet());
    String compact =
        fake.getHeader().toBase64URL()
            + "."
            + hs256.getPayload().toBase64URL()
            + "."
            + hs256.getSignature();
    assertTrue(
        SignedJWT.parse(compact).getHeader().getAlgorithm().getName().equals("RS256"),
        "伪 token 的 header alg 应为 RS256");
    return compact;
  }
}
