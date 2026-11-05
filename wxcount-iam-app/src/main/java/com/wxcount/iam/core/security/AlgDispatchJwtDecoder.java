/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.security;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.crypto.Ed25519Verifier;
import com.nimbusds.jose.jwk.JWK;
import com.nimbusds.jose.jwk.JWKMatcher;
import com.nimbusds.jose.jwk.JWKSelector;
import com.nimbusds.jose.jwk.KeyType;
import com.nimbusds.jose.jwk.KeyUse;
import com.nimbusds.jose.jwk.OctetKeyPair;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import com.nimbusds.jwt.SignedJWT;
import java.text.ParseException;
import java.time.Instant;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.JwtTimestampValidator;
import org.springframework.security.oauth2.jwt.JwtValidationException;
import org.springframework.security.oauth2.jwt.JwtValidators;

public final class AlgDispatchJwtDecoder implements JwtDecoder {

  private static final JWSAlgorithm EDDSA = JWSAlgorithm.EdDSA;

  private static final JWSAlgorithm HS256 = JWSAlgorithm.HS256;

  private static final JWKSelector ALL_KEYS = new JWKSelector(new JWKMatcher.Builder().build());

  private static final java.time.Duration DEFAULT_JWK_CACHE_TTL = java.time.Duration.ofSeconds(30);

  private final JwtDecoder eddsaDecoder;

  private final JwtDecoder hs256Decoder;

  private AlgDispatchJwtDecoder(JwtDecoder eddsaDecoder, JwtDecoder hs256Decoder) {
    this.eddsaDecoder = eddsaDecoder;
    this.hs256Decoder = hs256Decoder;
  }

  public static AlgDispatchJwtDecoder of(JwtDecoder eddsaDecoder, JwtDecoder hs256Decoder) {
    return new AlgDispatchJwtDecoder(eddsaDecoder, hs256Decoder);
  }

  public static JwtDecoder ed25519Decoder(JWKSource<SecurityContext> jwkSource, String issuer) {
    return ed25519Decoder(jwkSource, issuer, DEFAULT_JWK_CACHE_TTL);
  }

  public static JwtDecoder ed25519Decoder(
      JWKSource<SecurityContext> jwkSource, String issuer, java.time.Duration jwkCacheTtl) {
    OAuth2TokenValidator<Jwt> validator =
        (issuer == null || issuer.isBlank())
            ? new JwtTimestampValidator()
            : JwtValidators.createDefaultWithIssuer(issuer);
    return new Ed25519JwkDecoder(jwkSource, validator, jwkCacheTtl);
  }

  @Override
  public Jwt decode(String token) throws JwtException {
    JWSAlgorithm alg = headerAlgorithm(token);
    if (EDDSA.equals(alg)) {
      return eddsaDecoder.decode(token);
    }
    if (HS256.equals(alg)) {
      return hs256Decoder.decode(token);
    }
    throw new BadJwtException("Unsupported JWS algorithm: " + alg);
  }

  private static JWSAlgorithm headerAlgorithm(String token) {
    try {
      return SignedJWT.parse(token).getHeader().getAlgorithm();
    } catch (ParseException e) {
      throw new BadJwtException("Malformed JWT", e);
    }
  }

  private static final class Ed25519JwkDecoder implements JwtDecoder {

    private static final String JWK_SET_CACHE_KEY = "all";

    private final JWKSource<SecurityContext> jwkSource;

    private final OAuth2TokenValidator<Jwt> validator;

    private final com.github.benmanes.caffeine.cache.Cache<String, List<JWK>> jwkSetCache;

    Ed25519JwkDecoder(
        JWKSource<SecurityContext> jwkSource,
        OAuth2TokenValidator<Jwt> validator,
        java.time.Duration jwkCacheTtl) {
      this.jwkSource = jwkSource;
      this.validator = validator;
      this.jwkSetCache =
          com.github.benmanes.caffeine.cache.Caffeine.newBuilder()
              .expireAfterWrite(jwkCacheTtl)
              .build();
    }

    @Override
    public Jwt decode(String token) throws JwtException {
      SignedJWT parsed;
      try {
        parsed = SignedJWT.parse(token);
      } catch (ParseException e) {
        throw new BadJwtException("Malformed JWT", e);
      }
      verifySignature(parsed);
      Jwt jwt = toSpringJwt(token, parsed);
      org.springframework.security.oauth2.core.OAuth2TokenValidatorResult result =
          validator.validate(jwt);
      if (result.hasErrors()) {
        throw new JwtValidationException("Ed25519 token validation failed", result.getErrors());
      }
      return jwt;
    }

    private void verifySignature(SignedJWT parsed) {
      List<JWK> candidates =
          jwkSetCache.get(
              JWK_SET_CACHE_KEY,
              key -> {
                try {
                  return jwkSource.get(ALL_KEYS, null);
                } catch (com.nimbusds.jose.KeySourceException e) {

                  throw new BadJwtException("JWK source failure", e);
                }
              });
      String kid = parsed.getHeader().getKeyID();
      List<OctetKeyPair> okpKeys =
          candidates.stream()
              .filter(k -> k.getKeyType() == KeyType.OKP)
              .filter(k -> k.getKeyUse() == null || k.getKeyUse() == KeyUse.SIGNATURE)
              .filter(k -> kid == null || kid.equals(k.getKeyID()))
              .map(OctetKeyPair.class::cast)

              .map(OctetKeyPair::toPublicJWK)
              .map(OctetKeyPair.class::cast)
              .toList();
      try {
        for (OctetKeyPair key : okpKeys) {
          if (parsed.verify(new Ed25519Verifier(key))) {
            return;
          }
        }
      } catch (JOSEException e) {
        throw new BadJwtException(
            failureMessage("Ed25519 verification failure", kid, candidates), e);
      }
      throw new BadJwtException(
          failureMessage("Ed25519 signature verification failed", kid, candidates));
    }

    private static String failureMessage(String prefix, String kid, List<JWK> candidates) {
      List<String> keysetKids =
          candidates.stream()
              .filter(k -> k.getKeyType() == KeyType.OKP)
              .map(JWK::getKeyID)
              .toList();
      return prefix + ": token kid=" + kid + ", keyset kids=" + keysetKids;
    }

    private static Jwt toSpringJwt(String token, SignedJWT parsed) {
      try {
        com.nimbusds.jwt.JWTClaimsSet claims = parsed.getJWTClaimsSet();
        Instant issuedAt = claims.getIssueTime() == null ? null : claims.getIssueTime().toInstant();
        Instant expiresAt =
            claims.getExpirationTime() == null ? null : claims.getExpirationTime().toInstant();
        Map<String, Object> headers = parsed.getHeader().toJSONObject();

        @SuppressWarnings("PMD.UseConcurrentHashMap")
        Map<String, Object> claimsMap = new LinkedHashMap<>();
        claims
            .getClaims()
            .forEach(
                (name, value) ->
                    claimsMap.put(name, value instanceof Date d ? d.toInstant() : value));
        return new Jwt(token, issuedAt, expiresAt, headers, claimsMap);
      } catch (ParseException e) {
        throw new BadJwtException("Malformed JWT claims", e);
      }
    }
  }
}
