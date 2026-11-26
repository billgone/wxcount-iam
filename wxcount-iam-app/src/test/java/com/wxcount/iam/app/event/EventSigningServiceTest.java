/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.app.event;

import com.nimbusds.jose.jwk.Curve;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.OctetKeyPair;
import com.nimbusds.jose.jwk.ThumbprintUtils;
import com.nimbusds.jose.util.Base64URL;
import com.wxcount.common.exception.InternalErrorException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("EventSigningService：生成的密钥必须满足「私钥签的名能按对外公钥验过」")
class EventSigningServiceTest {

  private static final int SAMPLES = 800;

  private static final byte[] BODY =
      "{\"type\":\"iam.user.created\",\"tenantCode\":\"t-1\"}".getBytes(StandardCharsets.UTF_8);

  private static EventSigningKeyRepository emptyRepository() {
    EventSigningKeyRepository repository = Mockito.mock(EventSigningKeyRepository.class);
    Mockito.when(repository.findByEnabledTrue()).thenReturn(List.of());
    return repository;
  }

  private static EventSigningKey generateAndCaptureRow() {
    EventSigningKeyRepository repository = emptyRepository();
    new EventSigningService(repository);
    ArgumentCaptor<EventSigningKey> captor = ArgumentCaptor.forClass(EventSigningKey.class);
    Mockito.verify(repository, Mockito.atLeastOnce()).save(captor.capture());
    return captor.getValue();
  }

  @Test
  @DisplayName("800 次真实生成：每次 sign→verifyDetailed(publicJwk) 均 valid（右对齐 bug 的回归钉子）")
  void generatedKey_signVerifiesAgainstPublicJwk_800Samples() throws Exception {
    AtomicInteger bad = new AtomicInteger();
    StringBuilder firstBad = new StringBuilder();
    for (int i = 0; i < SAMPLES; i++) {
      EventSigningService service = new EventSigningService(emptyRepository());
      String jws = service.sign(BODY);
      String jwks = new JWKSet(service.publicJwk()).toString();
      EventSignatureVerifier.Verification verification =
          EventSignatureVerifier.verifyDetailed(BODY, jws, jwks, Instant.now());
      if (!verification.valid()) {
        bad.incrementAndGet();
        if (firstBad.isEmpty()) {
          firstBad
              .append("sample=")
              .append(i)
              .append(" kid=")
              .append(service.getKid())
              .append(" reason=")
              .append(verification.reason());
        }
      }
    }
    assertThat(bad.get())
        .as(
            "每次启动/每个 IT 运行都会生成一把全新随机键；右对齐编码在 y<2^248 的键上产出错误 x，" + "该键签的名按 JWKS 验签恒 false。失败样本: %s",
            firstBad)
        .isZero();
  }

  @Test
  @DisplayName("重启式装载：从库行重建的服务 kid 不变且同样 sign→verify 通过（持久化往返不变量）")
  void reloadedFromPersistedRow_signVerifiesAgainstPublicJwk() throws Exception {
    EventSigningKey persisted = generateAndCaptureRow();

    EventSigningKeyRepository repository = emptyRepository();
    Mockito.when(repository.findByEnabledTrue()).thenReturn(List.of(persisted));
    EventSigningService reloaded = new EventSigningService(repository);

    assertThat(reloaded.getKid()).isEqualTo(persisted.getKid());
    String jws = reloaded.sign(BODY);
    String jwks = new JWKSet(reloaded.publicJwk()).toString();
    assertThat(EventSignatureVerifier.verifyDetailed(BODY, jws, jwks, Instant.now()).valid())
        .as("从库行装载的密钥同样必须满足配对不变量（库行 x 与种子不对应时此处必红）")
        .isTrue();
  }

  @Test
  @DisplayName("坏 x 库行（手改/修复前遗留）：构造期自检拒启动并给出处置指引（fail-fast，不静默放行）")
  void tamperedPublicXRow_failFastOnSelfCheck() {
    EventSigningKey row = generateAndCaptureRow();

    String foreignX = new EventSigningService(emptyRepository()).publicJwk().getX().toString();
    row.setPublicX(foreignX);
    row.setKid(thumbprintOf(foreignX));

    EventSigningKeyRepository repository = emptyRepository();
    Mockito.when(repository.findByEnabledTrue()).thenReturn(List.of(row));

    assertThatThrownBy(() -> new EventSigningService(repository))
        .isInstanceOf(InternalErrorException.class)
        .hasMessageContaining("self-check failed");
  }

  private static String thumbprintOf(String publicX) {
    try {
      OctetKeyPair okp = new OctetKeyPair.Builder(Curve.Ed25519, Base64URL.from(publicX)).build();
      return ThumbprintUtils.compute("SHA-256", okp).toString();
    } catch (Exception e) {
      throw new IllegalStateException(e);
    }
  }
}
