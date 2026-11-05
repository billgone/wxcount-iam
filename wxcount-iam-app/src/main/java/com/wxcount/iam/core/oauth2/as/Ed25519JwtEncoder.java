/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.oauth2.as;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.Ed25519Signer;
import com.nimbusds.jose.jwk.OctetKeyPair;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import com.wxcount.common.error.SystemErrorCode;
import com.wxcount.common.exception.SystemException;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Map;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtEncodingException;

public final class Ed25519JwtEncoder implements JwtEncoder {

  private static final String ALG_HEADER = "alg";

  private static final String KID_HEADER = "kid";

  private final OctetKeyPair signingKey;

  public Ed25519JwtEncoder(OctetKeyPair signingKey) {
    if (!signingKey.isPrivate()) {
      throw new SystemException(
          SystemErrorCode.CONFIGURATION_ERROR,
          "Ed25519 signing key must contain private key d (kid=" + signingKey.getKeyID() + ")");
    }
    this.signingKey = signingKey;
  }

  @Override
  public Jwt encode(JwtEncoderParameters parameters) throws JwtEncodingException {
    if (parameters.getJwsHeader().getAlgorithm() != null
        && !"EdDSA".equals(parameters.getJwsHeader().getAlgorithm().getName())) {
      throw new JwtEncodingException(
          "An error occurred while attempting to encode the Jwt: Ed25519JwtEncoder only supports EdDSA, got "
              + parameters.getJwsHeader().getAlgorithm().getName());
    }
    try {
      JWSHeader header =
          new JWSHeader.Builder(JWSAlgorithm.EdDSA).keyID(signingKey.getKeyID()).build();
      Map<String, Object> claims = parameters.getClaims().getClaims();
      SignedJWT signed = new SignedJWT(header, toNimbusClaims(claims));
      signed.sign(new Ed25519Signer(signingKey));
      Map<String, Object> headers =
          Map.of(ALG_HEADER, JWSAlgorithm.EdDSA.getName(), KID_HEADER, signingKey.getKeyID());
      Object expiresAt = claims.get("exp");
      Object issuedAt = claims.get("iat");

      return new Jwt(
          signed.serialize(),
          issuedAt instanceof Instant instant ? instant : null,
          expiresAt instanceof Instant instant ? instant : null,
          headers,
          claims);
    } catch (JOSEException e) {
      throw new JwtEncodingException("An error occurred while attempting to encode the Jwt", e);
    }
  }

  private JWTClaimsSet toNimbusClaims(Map<String, Object> claims) {
    JWTClaimsSet.Builder builder = new JWTClaimsSet.Builder();
    claims.forEach(
        (name, value) -> {
          if (value instanceof Instant instant) {
            builder.claim(name, Date.from(instant));
          } else if (value instanceof List<?> list) {
            builder.claim(name, List.copyOf(list));
          } else {
            builder.claim(name, value);
          }
        });
    return builder.build();
  }
}
