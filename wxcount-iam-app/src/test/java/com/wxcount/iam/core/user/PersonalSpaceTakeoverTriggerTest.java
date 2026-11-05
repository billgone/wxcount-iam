/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.user;

import com.wxcount.framework.tenant.TenantContext;
import com.wxcount.hatchet.sdk.HatchetClient;
import com.wxcount.hatchet.sdk.HatchetRpcException;
import com.wxcount.hatchet.sdk.TriggerBuilder;
import com.wxcount.iam.sdk.dto.kb.KbPersonalSpaceTakeoverInput;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.ObjectProvider;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PersonalSpaceTakeoverTriggerTest {

  @Mock ObjectProvider<HatchetClient> hatchetClientProvider;
  @Mock TenantContext tenantContext;
  @Mock HatchetClient hatchetClient;
  @Mock TriggerBuilder triggerBuilder;

  private PersonalSpaceTakeoverTrigger trigger;

  @BeforeEach
  void setUp() {
    trigger = new PersonalSpaceTakeoverTrigger(hatchetClientProvider, tenantContext);

    ((ch.qos.logback.classic.Logger)
            org.slf4j.LoggerFactory.getLogger(PersonalSpaceTakeoverTrigger.class))
        .setLevel(ch.qos.logback.classic.Level.DEBUG);
  }

  @AfterEach
  void restoreLogLevel() {
    ((ch.qos.logback.classic.Logger)
            org.slf4j.LoggerFactory.getLogger(PersonalSpaceTakeoverTrigger.class))
        .setLevel(null);
  }

  @Test
  @DisplayName("triggerAfterCommit：有活动事务 → 注册 afterCommit 回调")
  void triggerAfterCommit_withTransaction() {
    when(tenantContext.getCurrentTenantCode()).thenReturn("tenant-a");
    when(hatchetClientProvider.getIfAvailable()).thenReturn(hatchetClient);
    when(hatchetClient.trigger("kb-personal-space-takeover")).thenReturn(triggerBuilder);
    when(triggerBuilder.withInput(any())).thenReturn(triggerBuilder);

    org.springframework.transaction.support.TransactionSynchronizationManager.initSynchronization();
    try {
      trigger.triggerAfterCommit("42", KbPersonalSpaceTakeoverInput.Direction.TAKEOVER);

      org.springframework.transaction.support.TransactionSynchronizationManager
          .getSynchronizations()
          .forEach(sync -> sync.afterCommit());

      verify(hatchetClient).trigger("kb-personal-space-takeover");
    } finally {
      org.springframework.transaction.support.TransactionSynchronizationManager
          .clearSynchronization();
    }
  }

  @Test
  @DisplayName("triggerAfterCommit：无活动事务 → 直接触发")
  void triggerAfterCommit_withoutTransaction() {
    when(tenantContext.getCurrentTenantCode()).thenReturn("tenant-a");
    when(hatchetClientProvider.getIfAvailable()).thenReturn(hatchetClient);
    when(hatchetClient.trigger("kb-personal-space-takeover")).thenReturn(triggerBuilder);
    when(triggerBuilder.withInput(any())).thenReturn(triggerBuilder);

    trigger.triggerAfterCommit("42", KbPersonalSpaceTakeoverInput.Direction.RETURN);

    verify(hatchetClient).trigger("kb-personal-space-takeover");
  }

  @Test
  @DisplayName("triggerAfterCommit：HatchetClient 不可用 → 跳过不抛异常")
  void triggerAfterCommit_noHatchetClient() {
    when(tenantContext.getCurrentTenantCode()).thenReturn("tenant-a");
    when(hatchetClientProvider.getIfAvailable()).thenReturn(null);

    trigger.triggerAfterCommit("42", KbPersonalSpaceTakeoverInput.Direction.TAKEOVER);

    verify(hatchetClientProvider).getIfAvailable();
  }

  @Test
  @DisplayName("triggerAfterCommit：HatchetRpcException → 吞掉记 warn")
  void triggerAfterCommit_hatchetRpcException() {
    when(tenantContext.getCurrentTenantCode()).thenReturn("tenant-a");
    when(hatchetClientProvider.getIfAvailable()).thenReturn(hatchetClient);
    when(hatchetClient.trigger("kb-personal-space-takeover")).thenReturn(triggerBuilder);
    when(triggerBuilder.withInput(any())).thenReturn(triggerBuilder);
    when(triggerBuilder.run())
        .thenThrow(
            new HatchetRpcException("connection refused", new RuntimeException("rpc failed")));

    trigger.triggerAfterCommit("42", KbPersonalSpaceTakeoverInput.Direction.TAKEOVER);

    verify(triggerBuilder).run();
  }
}
