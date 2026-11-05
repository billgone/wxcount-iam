/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.oauth2.as;

import com.nimbusds.jose.jwk.JWK;
import com.nimbusds.jose.jwk.JWKMatcher;
import com.nimbusds.jose.jwk.JWKSelector;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.OctetKeyPair;
import com.wxcount.iam.app.event.EventSigningKeyRepository;
import com.wxcount.iam.app.event.EventSigningService;
import com.wxcount.iam.core.entity.IdpSigningKey;
import com.wxcount.iam.core.repository.IdpSigningKeyRepository;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("IdpJwkSource：事件公钥并入 JWKS 输出（M2-P6 汇合）")
class IdpJwkSourceTest {

  private static final JWKSelector ALL_KEYS = new JWKSelector(new JWKMatcher.Builder().build());

  @TempDir Path tempDir;

  private IdpSigningKeyRepository idpRepository;

  private EventSigningService eventSigningService;

  @BeforeEach
  void setUp() {
    idpRepository = Mockito.mock(IdpSigningKeyRepository.class);

    EventSigningKeyRepository eventRepository = Mockito.mock(EventSigningKeyRepository.class);
    Mockito.when(eventRepository.findByEnabledTrue()).thenReturn(List.of());
    eventSigningService = new EventSigningService(eventRepository);
  }

  private IdpJwkSource newSource() {
    IdpProperties props = new IdpProperties();
    props.setJwkFile(tempDir.resolve("it-idp-ed25519.pem").toString());
    props.setRetention(Duration.ofDays(7));
    Mockito.when(idpRepository.existsById(Mockito.anyString())).thenReturn(true);
    Mockito.when(
            idpRepository.findByRetiredAtIsNullOrRetiredAtAfterOrderByCreatedAtAsc(Mockito.any()))
        .thenReturn(List.of());
    return new IdpJwkSource(props, idpRepository, eventSigningService);
  }

  @Test
  @DisplayName("空登录键集：get() 恒含事件公钥（唯一键 = 事件键，public-only）")
  void emptyLoginKeys_eventKeyAlwaysPresent() throws Exception {
    IdpJwkSource source = newSource();

    List<JWK> keys = source.get(ALL_KEYS, null);

    assertEquals(1, keys.size(), "登录键集为空时 JWKS 输出仍含事件公钥");
    OctetKeyPair eventKey = (OctetKeyPair) keys.get(0);
    assertEquals(eventSigningService.getKid(), eventKey.getKeyID(), "输出键即事件签名公钥");
    assertFalse(eventKey.isPrivate(), "事件键输出必须 public-only（无私钥 d）");
  }

  @Test
  @DisplayName("有登录键集：登录 kid 与事件 kid 并存（两 kid 不撞，顺序登录在前）")
  void loginKeysPresent_dualKidsMerged() throws Exception {
    IdpSigningKey loginRow = new IdpSigningKey();
    loginRow.setKid("login-kid-fake-thumbprint-00000000000000");
    loginRow.setKty("OKP");
    loginRow.setCrv("Ed25519");
    loginRow.setPublicX("AA");
    loginRow.setAlg("EdDSA");
    Mockito.when(
            idpRepository.findByRetiredAtIsNullOrRetiredAtAfterOrderByCreatedAtAsc(Mockito.any()))
        .thenReturn(List.of(loginRow));
    IdpProperties props = new IdpProperties();
    props.setJwkFile(tempDir.resolve("it-idp-ed25519.pem").toString());
    IdpJwkSource source = new IdpJwkSource(props, idpRepository, eventSigningService);

    List<JWK> keys = source.get(ALL_KEYS, null);

    assertEquals(2, keys.size(), "登录键 + 事件键两把");
    assertEquals("login-kid-fake-thumbprint-00000000000000", keys.get(0).getKeyID());
    assertEquals(eventSigningService.getKid(), keys.get(1).getKeyID());
    assertFalse(keys.get(1).isPrivate(), "事件键输出必须 public-only（无私钥 d）");
    assertTrue(
        new JWKSet(keys).getKeyByKeyId(eventSigningService.getKid()) != null,
        "接收方按事件 kid 应能从输出键集查到键");
  }

  @Test
  @DisplayName("事件服务缺席（core 最小宿主形态，null 注入）：仅登录键集，不并事件键")
  void eventServiceAbsent_loginKeysOnly() throws Exception {
    IdpSigningKey loginRow = new IdpSigningKey();
    loginRow.setKid("login-kid-fake-thumbprint-00000000000000");
    loginRow.setKty("OKP");
    loginRow.setCrv("Ed25519");
    loginRow.setPublicX("AA");
    loginRow.setAlg("EdDSA");
    Mockito.when(
            idpRepository.findByRetiredAtIsNullOrRetiredAtAfterOrderByCreatedAtAsc(Mockito.any()))
        .thenReturn(List.of(loginRow));
    IdpProperties props = new IdpProperties();
    props.setJwkFile(tempDir.resolve("it-idp-ed25519.pem").toString());
    IdpJwkSource source = new IdpJwkSource(props, idpRepository, null);

    List<JWK> keys = source.get(ALL_KEYS, null);

    assertEquals(1, keys.size(), "无事件服务时只输出登录键集（无键可并，非降级）");
    assertEquals("login-kid-fake-thumbprint-00000000000000", keys.get(0).getKeyID());
  }
}
