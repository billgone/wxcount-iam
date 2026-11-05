/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.app.event;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JOSEObjectType;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JWSObject;
import com.nimbusds.jose.crypto.Ed25519Verifier;
import com.nimbusds.jose.jwk.Curve;
import com.nimbusds.jose.jwk.JWK;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.OctetKeyPair;
import java.security.MessageDigest;
import java.text.ParseException;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

public final class EventSignatureVerifier {

  private static final Duration CLOCK_SKEW = Duration.ofSeconds(60);

  private static final JOSEObjectType TYPE_JWS = new JOSEObjectType("JWS");

  private EventSignatureVerifier() {}

  public record Verification(boolean valid, String reason, long iat, long exp) {}

  public static boolean verify(byte[] body, String compactJws, String jwksJson)
      throws ParseException {
    return verify(body, compactJws, jwksJson, Instant.now());
  }

  public static boolean verify(byte[] body, String compactJws, String jwksJson, Instant now)
      throws ParseException {
    return verifyDetailed(body, compactJws, jwksJson, now).valid();
  }

  public static Verification verifyDetailed(
      byte[] body, String compactJws, String jwksJson, Instant now) throws ParseException {
    Objects.requireNonNull(body, "body");
    Objects.requireNonNull(compactJws, "compactJws");
    Objects.requireNonNull(jwksJson, "jwksJson");
    Objects.requireNonNull(now, "now");

    JWKSet jwkSet = JWKSet.parse(jwksJson);

    JWSObject jws;
    try {
      jws = JWSObject.parse(compactJws);
    } catch (ParseException e) {
      return new Verification(
          false,
          "malformed-compact-jws: " + e.getMessage(),
          -1,
          -1);
    }
    JWSHeader header = jws.getHeader();
    if (!JWSAlgorithm.EdDSA.equals(header.getAlgorithm())) {
      return new Verification(false, "alg-not-eddsa: " + header.getAlgorithm(), -1, -1);
    }
    if (header.getType() == null || !TYPE_JWS.equals(header.getType())) {
      return new Verification(false, "typ-missing-or-not-jws: " + header.getType(), -1, -1);
    }
    String kid = header.getKeyID();
    if (kid == null) {
      return new Verification(false, "kid-missing", -1, -1);
    }
    JWK matched = jwkSet.getKeyByKeyId(kid);
    if (!(matched instanceof OctetKeyPair okp) || !Curve.Ed25519.equals(okp.getCurve())) {
      return new Verification(false, "kid-not-okp-ed25519-in-jwks: kid=" + kid, -1, -1);
    }

    boolean signatureValid;
    try {
      signatureValid = jws.verify(new Ed25519Verifier(okp));
    } catch (JOSEException e) {
      return new Verification(false, "ed25519-verify-error: " + e.getMessage(), -1, -1);
    }
    if (!signatureValid) {
      return new Verification(
          false, "ed25519-verify-failed (sig over header+payload mismatches)", -1, -1);
    }
    if (!MessageDigest.isEqual(body, jws.getPayload().toBytes())) {

      return new Verification(
          false,
          "body-payload-mismatch: bodyLen="
              + body.length
              + " payloadLen="
              + jws.getPayload().toBytes().length,
          -1,
          -1);
    }

    Object iat = header.getCustomParam("iat");
    Object exp = header.getCustomParam("exp");
    if (!(iat instanceof Number iatSeconds) || !(exp instanceof Number expSeconds)) {
      return new Verification(false, "iat-exp-missing-or-not-number", -1, -1);
    }
    long nowSeconds = now.getEpochSecond();
    long skewSeconds = CLOCK_SKEW.toSeconds();

    if (nowSeconds + skewSeconds < iatSeconds.longValue()) {
      return new Verification(
          false,
          "not-yet-valid: now="
              + nowSeconds
              + " < iat-60="
              + (iatSeconds.longValue() - skewSeconds),
          iatSeconds.longValue(),
          expSeconds.longValue());
    }
    if (nowSeconds - skewSeconds > expSeconds.longValue()) {
      return new Verification(
          false,
          "expired: now=" + nowSeconds + " > exp+60=" + (expSeconds.longValue() + skewSeconds),
          iatSeconds.longValue(),
          expSeconds.longValue());
    }
    return new Verification(true, null, iatSeconds.longValue(), expSeconds.longValue());
  }
}
