/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.oauth2.as;

import com.nimbusds.jose.Algorithm;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.KeySourceException;
import com.nimbusds.jose.jwk.Curve;
import com.nimbusds.jose.jwk.JWK;
import com.nimbusds.jose.jwk.JWKSelector;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.KeyUse;
import com.nimbusds.jose.jwk.OctetKeyPair;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import com.nimbusds.jose.util.Base64URL;
import com.wxcount.common.error.SystemErrorCode;
import com.wxcount.common.exception.SystemException;
import com.wxcount.iam.app.event.EventSigningService;
import com.wxcount.iam.core.entity.IdpSigningKey;
import com.wxcount.iam.core.repository.IdpSigningKeyRepository;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public final class IdpJwkSource implements JWKSource<SecurityContext> {

  private static final Algorithm EDDSA = JWSAlgorithm.EdDSA;

  private final IdpSigningKeyRepository repository;
  private final IdpProperties properties;

  private final OctetKeyPair currentKey;

  private final EventSigningService eventSigningService;

  public IdpJwkSource(
      IdpProperties properties,
      IdpSigningKeyRepository repository,
      @Nullable EventSigningService eventSigningService) {
    if (properties.getAlg() != IdpProperties.SigningAlg.EDDSA) {
      throw new SystemException(
          SystemErrorCode.CONFIGURATION_ERROR,
          "wxcount.iam.idp.alg only supports EDDSA (Ed25519, contract v1.1); configured "
              + properties.getAlg()
              + " — ES256 fallback not implemented, open a change first if needed");
    }
    this.properties = properties;
    this.repository = repository;
    this.eventSigningService = eventSigningService;
    this.currentKey = loadOrGenerate(Paths.get(properties.getJwkFile()));
    ensureKeyRow();
    retireStaleRows();
    log.info(
        "[idp-jwk] signing key ready kid={} file={}",
        currentKey.getKeyID(),
        properties.getJwkFile());
  }

  public String getKid() {
    return currentKey.getKeyID();
  }

  public OctetKeyPair signingKey() {
    return currentKey;
  }

  @Override
  public List<JWK> get(JWKSelector selector, SecurityContext context) throws KeySourceException {
    OffsetDateTime cutoff = OffsetDateTime.now().minus(properties.getRetention());
    List<JWK> keys =
        new ArrayList<>(
            repository.findByRetiredAtIsNullOrRetiredAtAfterOrderByCreatedAtAsc(cutoff).stream()
                .map(this::toJwk)
                .toList());
    if (eventSigningService != null) {
      keys.add(eventSigningService.publicJwk());
    }
    return selector.select(new JWKSet(keys));
  }

  private JWK toJwk(IdpSigningKey row) {
    if (row.getKid().equals(currentKey.getKeyID())) {
      return currentKey;
    }
    return new OctetKeyPair.Builder(Curve.Ed25519, new Base64URL(row.getPublicX()))
        .keyID(row.getKid())
        .keyUse(KeyUse.SIGNATURE)
        .algorithm(EDDSA)
        .build();
  }

  private void ensureKeyRow() {
    String kid = currentKey.getKeyID();
    if (repository.existsById(kid)) {
      return;
    }
    IdpSigningKey row = new IdpSigningKey();
    row.setKid(kid);
    row.setKty(currentKey.getKeyType().getValue());
    row.setCrv(currentKey.getCurve().getName());
    row.setPublicX(currentKey.getX().toString());
    row.setAlg(currentKey.getAlgorithm().getName());
    repository.save(row);
    log.info("[idp-jwk] signing key registered kid={}", kid);
  }

  private void retireStaleRows() {
    String currentKid = currentKey.getKeyID();
    List<IdpSigningKey> stale =
        repository.findByRetiredAtIsNull().stream()
            .filter(row -> !row.getKid().equals(currentKid))
            .toList();
    if (stale.isEmpty()) {
      return;
    }
    OffsetDateTime now = OffsetDateTime.now();
    stale.forEach(row -> row.setRetiredAt(now));
    repository.saveAll(stale);
    log.info(
        "[idp-jwk] startup reconcile: retired stale active key(s) {} (current kid={})",
        stale.stream().map(IdpSigningKey::getKid).toList(),
        currentKid);
  }

  private OctetKeyPair loadOrGenerate(Path file) {
    KeyPair keyPair;
    if (Files.exists(file)) {
      keyPair = IdpKeyFileStore.read(file);
    } else {
      keyPair = generate();
      IdpKeyFileStore.write(file, keyPair);
      log.info(
          "[idp-jwk] generated new Ed25519 keypair file={} (perms 0600)", file.toAbsolutePath());
    }
    return withThumbprintKid(toOkp(keyPair));
  }

  private KeyPair generate() {
    try {
      return KeyPairGenerator.getInstance(IdpKeyFileStore.ED25519).generateKeyPair();
    } catch (Exception e) {
      throw new SystemException(
          SystemErrorCode.INTERNAL_ERROR, "Ed25519 key pair generation failed", e);
    }
  }

  private OctetKeyPair withThumbprintKid(OctetKeyPair key) {
    try {
      OctetKeyPair.Builder builder = new OctetKeyPair.Builder(key);
      builder.keyIDFromThumbprint("SHA-256");
      return builder.build();
    } catch (JOSEException e) {
      throw new SystemException(
          SystemErrorCode.INTERNAL_ERROR, "JWK thumbprint (kid) computation failed", e);
    }
  }

  private OctetKeyPair toOkp(KeyPair keyPair) {
    java.security.interfaces.EdECPublicKey publicKey =
        (java.security.interfaces.EdECPublicKey) keyPair.getPublic();
    java.security.interfaces.EdECPrivateKey privateKey =
        (java.security.interfaces.EdECPrivateKey) keyPair.getPrivate();
    return new OctetKeyPair.Builder(Curve.Ed25519, IdpKeyFileStore.publicX(publicKey))
        .d(Base64URL.encode(IdpKeyFileStore.privateSeed(privateKey)))
        .keyUse(KeyUse.SIGNATURE)
        .algorithm(EDDSA)
        .build();
  }
}
