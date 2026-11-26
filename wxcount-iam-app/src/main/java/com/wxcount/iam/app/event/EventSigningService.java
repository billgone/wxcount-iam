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
import com.nimbusds.jose.Payload;
import com.nimbusds.jose.crypto.Ed25519Signer;
import com.nimbusds.jose.jwk.Curve;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.KeyUse;
import com.nimbusds.jose.jwk.OctetKeyPair;
import com.nimbusds.jose.jwk.ThumbprintUtils;
import com.nimbusds.jose.util.Base64URL;
import com.wxcount.common.error.SystemErrorCode;
import com.wxcount.common.exception.InternalErrorException;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.interfaces.EdECPrivateKey;
import java.security.interfaces.EdECPublicKey;
import java.text.ParseException;
import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class EventSigningService {

  static final Duration SIGNING_WINDOW = Duration.ofMinutes(5);

  static final JOSEObjectType TYPE_JWS = new JOSEObjectType("JWS");

  @SuppressWarnings("PMD.FieldNamingConventions")
  private static final Logger log = LoggerFactory.getLogger(EventSigningService.class);

  private static final String ED25519 = "Ed25519";

  private static final String SELF_CHECK_PROBE = "wxcount-iam event signing key self-check probe";

  private final OctetKeyPair signingKey;

  public EventSigningService(EventSigningKeyRepository repository) {
    this.signingKey = loadOrGenerate(repository);
    assertKeySelfConsistent();
    log.info("[event-signing] event signing key ready kid={}", signingKey.getKeyID());
  }

  public String getKid() {
    return signingKey.getKeyID();
  }

  private void assertKeySelfConsistent() {
    byte[] probe = SELF_CHECK_PROBE.getBytes(StandardCharsets.UTF_8);
    String jws = signInternal(probe);
    String jwks = new JWKSet(publicJwkInternal()).toString();
    try {
      if (!EventSignatureVerifier.verify(probe, jws, jwks)) {
        throw new InternalErrorException(
            SystemErrorCode.ILLEGAL_STATE,
            "event signing key kid="
                + signingKey.getKeyID()
                + " self-check failed: a signature made by the persisted private key does not verify"
                + " against the public key exposed via publicJwk()/JWKS - the stored public_x does not"
                + " pair with the stored private seed (data manually modified, or a regression in the"
                + " y-to-x encoding); delete the event_signing_key row and restart to regenerate");
      }
    } catch (ParseException e) {
      throw new InternalErrorException(
          SystemErrorCode.ILLEGAL_STATE,
          "event signing key kid="
              + signingKey.getKeyID()
              + " self-check failed: JWKS produced from publicJwk() is unparseable",
          e);
    }
  }

  public OctetKeyPair publicJwk() {
    return publicJwkInternal();
  }

  private OctetKeyPair publicJwkInternal() {
    return signingKey.toPublicJWK();
  }

  public String sign(byte[] body) {
    Objects.requireNonNull(body, "body");
    return signInternal(body);
  }

  private String signInternal(byte[] body) {
    long iat = Instant.now().getEpochSecond();
    JWSHeader header =
        new JWSHeader.Builder(JWSAlgorithm.EdDSA)
            .keyID(signingKey.getKeyID())
            .type(TYPE_JWS)
            .customParam("iat", iat)
            .customParam("exp", iat + SIGNING_WINDOW.toSeconds())
            .build();
    JWSObject jwsObject = new JWSObject(header, new Payload(body));
    try {
      jwsObject.sign(new Ed25519Signer(signingKey));
    } catch (JOSEException e) {
      throw new InternalErrorException(
          SystemErrorCode.ILLEGAL_STATE,
          "event JWS signing failed (kid=" + signingKey.getKeyID() + ")",
          e);
    }
    return jwsObject.serialize();
  }

  private OctetKeyPair loadOrGenerate(EventSigningKeyRepository repository) {
    List<EventSigningKey> active = repository.findByEnabledTrue();
    if (active.isEmpty()) {
      return generateAndPersist(repository);
    }
    if (active.size() > 1) {
      String[] kids = active.stream().map(EventSigningKey::getKid).toArray(String[]::new);
      throw new InternalErrorException(
          SystemErrorCode.ILLEGAL_STATE,
          "event_signing_key has "
              + active.size()
              + " enabled rows (kid="
              + Arrays.toString(kids)
              + ") - this service holds exactly one active key; multiple rows mean the data was manually modified, fail-fast on startup (no fallback)");
    }
    return load(active.get(0));
  }

  private OctetKeyPair load(EventSigningKey row) {
    OctetKeyPair key =
        new OctetKeyPair.Builder(Curve.Ed25519, new Base64URL(row.getPublicX()))
            .d(new Base64URL(row.getPrivateKey()))
            .keyID(row.getKid())
            .keyUse(KeyUse.SIGNATURE)
            .algorithm(JWSAlgorithm.EdDSA)
            .build();
    String thumbprint;
    try {
      thumbprint = ThumbprintUtils.compute("SHA-256", key).toString();
    } catch (JOSEException e) {
      throw new InternalErrorException(
          SystemErrorCode.ILLEGAL_STATE,
          "event_signing_key row fingerprint verification failed (kid=" + row.getKid() + ")",
          e);
    }
    if (!thumbprint.equals(row.getKid())) {
      throw new InternalErrorException(
          SystemErrorCode.ILLEGAL_STATE,
          "event_signing_key row kid="
              + row.getKid()
              + " does not match its public key material fingerprint "
              + thumbprint
              + " - data was manually modified, fail-fast on startup (no fallback)");
    }
    return key;
  }

  private OctetKeyPair generateAndPersist(EventSigningKeyRepository repository) {
    OctetKeyPair key = withThumbprintKid(toOkp(generate()));
    EventSigningKey row = new EventSigningKey();
    row.setKid(key.getKeyID());
    row.setKty(key.getKeyType().getValue());
    row.setCrv(key.getCurve().getName());
    row.setPublicX(key.getX().toString());
    row.setPrivateKey(key.getD().toString());
    row.setAlg(key.getAlgorithm().getName());
    row.setEnabled(true);
    repository.save(row);
    log.info(
        "[event-signing] generated new Ed25519 event signing key and persisted kid={}",
        key.getKeyID());
    return key;
  }

  private KeyPair generate() {
    try {
      return KeyPairGenerator.getInstance(ED25519).generateKeyPair();
    } catch (NoSuchAlgorithmException e) {
      throw new InternalErrorException(
          SystemErrorCode.ILLEGAL_STATE,
          "Ed25519 key pair generation failed (JDK 15+ built-in algorithm unavailable)",
          e);
    }
  }

  private OctetKeyPair withThumbprintKid(OctetKeyPair key) {
    try {
      OctetKeyPair.Builder builder = new OctetKeyPair.Builder(key);
      builder.keyIDFromThumbprint("SHA-256");
      return builder.build();
    } catch (JOSEException e) {
      throw new InternalErrorException(
          SystemErrorCode.ILLEGAL_STATE, "JWK fingerprint (kid) computation failed", e);
    }
  }

  private OctetKeyPair toOkp(KeyPair keyPair) {
    EdECPublicKey publicKey = (EdECPublicKey) keyPair.getPublic();
    EdECPrivateKey privateKey = (EdECPrivateKey) keyPair.getPrivate();
    return new OctetKeyPair.Builder(Curve.Ed25519, publicX(publicKey))
        .d(Base64URL.encode(privateSeed(privateKey)))
        .keyUse(KeyUse.SIGNATURE)
        .algorithm(JWSAlgorithm.EdDSA)
        .build();
  }

  @SuppressWarnings("PMD.AvoidArrayLoops")
  private static Base64URL publicX(EdECPublicKey publicKey) {
    byte[] bigEndian = publicKey.getPoint().getY().toByteArray();
    int leadingZero = (bigEndian.length > 1 && bigEndian[0] == 0) ? 1 : 0;
    byte[] magnitude = Arrays.copyOfRange(bigEndian, leadingZero, bigEndian.length);
    byte[] littleEndian = new byte[magnitude.length];
    for (int i = 0; i < magnitude.length; i++) {
      littleEndian[i] = magnitude[magnitude.length - 1 - i];
    }
    byte[] encoded = new byte[32];
    System.arraycopy(littleEndian, 0, encoded, 0, littleEndian.length);
    if (publicKey.getPoint().isXOdd()) {
      encoded[31] |= (byte) 0x80;
    }
    return Base64URL.encode(encoded);
  }

  private static byte[] privateSeed(EdECPrivateKey privateKey) {
    return privateKey
        .getBytes()
        .orElseThrow(
            () ->
                new InternalErrorException(
                    SystemErrorCode.ILLEGAL_STATE,
                    "Ed25519 private key scalar not available (provider does not support it)"));
  }
}
