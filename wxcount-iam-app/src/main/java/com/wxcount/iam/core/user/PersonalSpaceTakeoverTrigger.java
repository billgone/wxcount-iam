/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.user;

import com.wxcount.framework.tenant.TenantContext;
import com.wxcount.hatchet.sdk.HatchetClient;
import com.wxcount.hatchet.sdk.HatchetRpcException;
import com.wxcount.iam.sdk.dto.kb.KbPersonalSpaceTakeoverInput;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Component
@Slf4j
public class PersonalSpaceTakeoverTrigger {

  static final String WORKFLOW_NAME = "kb-personal-space-takeover";

  private final ObjectProvider<HatchetClient> hatchetClientProvider;
  private final TenantContext tenantContext;

  public PersonalSpaceTakeoverTrigger(
      ObjectProvider<HatchetClient> hatchetClientProvider, TenantContext tenantContext) {
    this.hatchetClientProvider = hatchetClientProvider;
    this.tenantContext = tenantContext;
  }

  public void triggerAfterCommit(String userId, KbPersonalSpaceTakeoverInput.Direction direction) {

    String tenantCode = tenantContext.getCurrentTenantCode();
    Runnable trigger = () -> doTrigger(tenantCode, userId, direction);
    if (TransactionSynchronizationManager.isSynchronizationActive()) {
      TransactionSynchronizationManager.registerSynchronization(
          new TransactionSynchronization() {
            @Override
            public void afterCommit() {
              trigger.run();
            }
          });
    } else {

      trigger.run();
    }
  }

  private void doTrigger(
      String tenantCode, String userId, KbPersonalSpaceTakeoverInput.Direction direction) {
    HatchetClient hatchetClient = hatchetClientProvider.getIfAvailable();
    if (hatchetClient == null) {
      if (log.isDebugEnabled()) {
        log.debug(
            "HatchetClient unavailable, skipping {} workflow trigger: tenantCode={} userId={} direction={}",
            WORKFLOW_NAME,
            tenantCode,
            userId,
            direction);
      }
      return;
    }
    try {
      hatchetClient
          .trigger(WORKFLOW_NAME)
          .withInput(new KbPersonalSpaceTakeoverInput(tenantCode, userId, direction))
          .run();
      log.info(
          "Triggered {} workflow: tenantCode={} userId={} direction={}",
          WORKFLOW_NAME,
          tenantCode,
          userId,
          direction);
    } catch (HatchetRpcException e) {

      log.warn(
          "Failed to trigger {} workflow: tenantCode={} userId={} direction={} error={}",
          WORKFLOW_NAME,
          tenantCode,
          userId,
          direction,
          e.getMessage());
    }
  }
}
