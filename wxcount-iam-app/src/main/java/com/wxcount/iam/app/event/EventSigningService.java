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
import com.nimbusds.jose.Payload;
import com.nimbusds.jose.crypto.Ed25519Signer;
import com.nimbusds.jose.jwk.Curve;
import com.nimbusds.jose.jwk.KeyUse;
import com.nimbusds.jose.jwk.OctetKeyPair;
import com.nimbusds.jose.jwk.ThumbprintUtils;
import com.nimbusds.jose.util.Base64URL;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.interfaces.EdECPrivateKey;
import java.security.interfaces.EdECPublicKey;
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

  private final OctetKeyPair signingKey;

  public EventSigningService(EventSigningKeyRepository repository) {
    this.signingKey = loadOrGenerate(repository);
    log.info("[event-signing] 事件签名密钥就绪 kid={}", signingKey.getKeyID());
  }

  public String getKid() {
    return signingKey.getKeyID();
  }

  public OctetKeyPair publicJwk() {
    return signingKey.toPublicJWK();
  }

  public String sign(byte[] body) {
    Objects.requireNonNull(body, "body");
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
      throw new IllegalStateException("事件 JWS 签名失败（kid=" + signingKey.getKeyID() + "）", e);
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
      throw new IllegalStateException(
          "event_signing_key 存在 "
              + active.size()
              + " 条 enabled 行（kid="
              + Arrays.toString(kids)
              + "）——本服务只会持有一把活跃键，多行属数据被手工改动，拒绝启动（no fallback）");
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
      throw new IllegalStateException("event_signing_key 行指纹校验失败（kid=" + row.getKid() + "）", e);
    }
    if (!thumbprint.equals(row.getKid())) {
      throw new IllegalStateException(
          "event_signing_key 行 kid="
              + row.getKid()
              + " 与其公钥材料指纹 "
              + thumbprint
              + " 不一致——库数据被手工改动，拒绝启动（no fallback）");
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
    log.info("[event-signing] 生成新 Ed25519 事件签名密钥并入库 kid={}", key.getKeyID());
    return key;
  }

  private KeyPair generate() {
    try {
      return KeyPairGenerator.getInstance(ED25519).generateKeyPair();
    } catch (NoSuchAlgorithmException e) {
      throw new IllegalStateException("Ed25519 密钥对生成失败（JDK 15+ 内置算法不可用）", e);
    }
  }

  private OctetKeyPair withThumbprintKid(OctetKeyPair key) {
    try {
      OctetKeyPair.Builder builder = new OctetKeyPair.Builder(key);
      builder.keyIDFromThumbprint("SHA-256");
      return builder.build();
    } catch (JOSEException e) {
      throw new IllegalStateException("JWK 指纹（kid）计算失败", e);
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
    System.arraycopy(littleEndian, 0, encoded, 32 - littleEndian.length, littleEndian.length);
    if (publicKey.getPoint().isXOdd()) {
      encoded[31] |= (byte) 0x80;
    }
    return Base64URL.encode(encoded);
  }

  private static byte[] privateSeed(EdECPrivateKey privateKey) {
    return privateKey
        .getBytes()
        .orElseThrow(() -> new IllegalStateException("Ed25519 私钥标量不可得（provider 不支持）"));
  }
}
