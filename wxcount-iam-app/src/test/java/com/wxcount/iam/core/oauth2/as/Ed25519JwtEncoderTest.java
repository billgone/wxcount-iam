/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.oauth2.as;

import com.nimbusds.jose.Algorithm;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.crypto.Ed25519Verifier;
import com.nimbusds.jose.jwk.Curve;
import com.nimbusds.jose.jwk.KeyUse;
import com.nimbusds.jose.jwk.OctetKeyPair;
import com.nimbusds.jose.util.Base64URL;
import com.nimbusds.jwt.SignedJWT;
import com.wxcount.common.error.SystemErrorCode;
import com.wxcount.common.exception.SystemException;
import java.security.GeneralSecurityException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.EdECPrivateKey;
import java.security.interfaces.EdECPublicKey;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jose.jws.JwsAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtEncodingException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Ed25519JwtEncoder：构造守卫 + alg 白名单守卫 + 签名快验（Task 8 补覆盖）")
class Ed25519JwtEncoderTest {

  @Test
  @DisplayName("构造守卫：公钥（无私钥 d）→ SystemException CONFIGURATION_ERROR fail-fast")
  void constructor_publicOnlyKey_rejected() {
    OctetKeyPair pair = generate("ut-k");
    SystemException ex =
        assertThrows(SystemException.class, () -> new Ed25519JwtEncoder(pair.toPublicJWK()));

    assertEquals(SystemErrorCode.CONFIGURATION_ERROR, ex.getErrorCode());
    assertTrue(ex.getMessage().contains("ut-k"), "错误信息携带 kid 便于定位: " + ex.getMessage());
  }

  @Test
  @DisplayName("alg 守卫：RS256 header → JwtEncodingException（仅支持 EdDSA）")
  void encode_rs256Header_rejected() {
    Ed25519JwtEncoder encoder = new Ed25519JwtEncoder(generate("ut-k"));
    JwsAlgorithm rs256 = () -> "RS256";

    JwtEncodingException ex =
        assertThrows(
            JwtEncodingException.class,
            () ->
                encoder.encode(
                    JwtEncoderParameters.from(
                        JwsHeader.with(rs256).build(),
                        JwtClaimsSet.builder().subject("ut").build())));

    assertTrue(ex.getMessage().contains("RS256"), "错误信息指明收到的 alg: " + ex.getMessage());
  }

  @Test
  @DisplayName("签名主路径：EdDSA header → kid/alg 头正确 + 签名可验（快验版，端到端归 AS IT）")
  void encode_eddsaHeader_signsAndVerifies() throws Exception {
    OctetKeyPair pair = generate("ut-k");
    Ed25519JwtEncoder encoder = new Ed25519JwtEncoder(pair);

    Jwt jwt =
        encoder.encode(
            JwtEncoderParameters.from(
                JwsHeader.with(() -> "EdDSA").build(),
                JwtClaimsSet.builder().subject("ut").build()));

    assertEquals("ut-k", jwt.getHeaders().get("kid"));
    SignedJWT signed = SignedJWT.parse(jwt.getTokenValue());
    assertEquals(JWSAlgorithm.EdDSA, signed.getHeader().getAlgorithm());
    assertTrue(signed.verify(new Ed25519Verifier(pair.toPublicJWK())));
  }

  private static OctetKeyPair generate(String kid) {
    KeyPair keyPair;
    try {
      keyPair = KeyPairGenerator.getInstance("Ed25519").generateKeyPair();
    } catch (GeneralSecurityException e) {
      throw new IllegalStateException("test Ed25519 key generation failed", e);
    }
    return new OctetKeyPair.Builder(
            Curve.Ed25519, IdpKeyFileStore.publicX((EdECPublicKey) keyPair.getPublic()))
        .d(Base64URL.encode(IdpKeyFileStore.privateSeed((EdECPrivateKey) keyPair.getPrivate())))
        .keyID(kid)
        .keyUse(KeyUse.SIGNATURE)
        .algorithm(new Algorithm("EdDSA"))
        .build();
  }
}
