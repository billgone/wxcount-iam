/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MIT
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

  public static boolean verify(byte[] body, String compactJws, String jwksJson)
      throws ParseException {
    return verify(body, compactJws, jwksJson, Instant.now());
  }

  public static boolean verify(byte[] body, String compactJws, String jwksJson, Instant now)
      throws ParseException {
    Objects.requireNonNull(body, "body");
    Objects.requireNonNull(compactJws, "compactJws");
    Objects.requireNonNull(jwksJson, "jwksJson");
    Objects.requireNonNull(now, "now");

    JWKSet jwkSet = JWKSet.parse(jwksJson);

    JWSObject jws;
    try {
      jws = JWSObject.parse(compactJws);
    } catch (ParseException e) {
      return false;
    }
    JWSHeader header = jws.getHeader();
    if (!JWSAlgorithm.EdDSA.equals(header.getAlgorithm())) {
      return false;
    }
    if (header.getType() == null || !TYPE_JWS.equals(header.getType())) {
      return false;
    }
    String kid = header.getKeyID();
    if (kid == null) {
      return false;
    }
    JWK matched = jwkSet.getKeyByKeyId(kid);
    if (!(matched instanceof OctetKeyPair okp) || !Curve.Ed25519.equals(okp.getCurve())) {
      return false;
    }

    boolean signatureValid;
    try {
      signatureValid = jws.verify(new Ed25519Verifier(okp));
    } catch (JOSEException e) {
      return false;
    }
    if (!signatureValid) {
      return false;
    }
    if (!MessageDigest.isEqual(body, jws.getPayload().toBytes())) {
      return false;
    }

    Object iat = header.getCustomParam("iat");
    Object exp = header.getCustomParam("exp");
    if (!(iat instanceof Number iatSeconds) || !(exp instanceof Number expSeconds)) {
      return false;
    }
    long nowSeconds = now.getEpochSecond();
    long skewSeconds = CLOCK_SKEW.toSeconds();

    return nowSeconds + skewSeconds >= iatSeconds.longValue()
        && nowSeconds - skewSeconds <= expSeconds.longValue();
  }
}
