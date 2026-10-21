/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MIT
 */
package com.wxcount.iam.platform.workflow;

import com.wxcount.iam.core.framework.condition.ConditionalOnTenantRouting;
import com.wxcount.iam.platform.dto.BusinessProvisionInput;
import com.wxcount.iam.platform.entity.PltProvisioningRequest;
import com.wxcount.iam.platform.service.ProvisioningService;
import com.wxcount.iam.platform.service.ProvisioningTriggerGuardService;
import java.time.Duration;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@ConditionalOnTenantRouting
public class ProvisioningReconcileTask {

  private final ProvisioningService provisioningService;
  private final ProvisioningTriggerGuardService triggerGuardService;
  private final Duration stuckThreshold;

  public ProvisioningReconcileTask(
      ProvisioningService provisioningService,
      ProvisioningTriggerGuardService triggerGuardService,
      @Value("${platform.provisioning.reconcile.stuck-threshold:PT2M}") Duration stuckThreshold) {
    this.provisioningService = provisioningService;
    this.triggerGuardService = triggerGuardService;
    this.stuckThreshold = stuckThreshold;
  }

  @Scheduled(
      fixedDelayString = "${platform.provisioning.reconcile.interval-ms:60000}",
      initialDelayString = "${platform.provisioning.reconcile.initial-delay-ms:60000}")
  public void reconcileStuckProvisioningRequests() {
    List<PltProvisioningRequest> stuck =
        triggerGuardService.findStuckAtIdentityComplete(stuckThreshold.getSeconds());
    if (stuck.isEmpty()) {
      return;
    }
    log.info(
        "[provision-reconcile] found {} provisioning requests stuck at step 3, re-triggering business stage one by one",
        stuck.size());
    for (PltProvisioningRequest request : stuck) {
      try {
        provisioningService.triggerBusinessWorkflow(
            new BusinessProvisionInput(
                request.getTenantCode(),
                request.getId(),
                IdentityProvisionWorkflow.DEFAULT_QUOTA_DEFAULTS));
        log.info(
            "[provision-reconcile] stuck request business stage re-trigger completed: requestId={}, tenantCode={}",
            request.getId(),
            request.getTenantCode());
      } catch (RuntimeException e) {

        log.warn(
            "[provision-reconcile] stuck request business stage re-trigger failed (will retry next round): requestId={}, tenantCode={}, error={}",
            request.getId(),
            request.getTenantCode(),
            e.getMessage(),
            e);
      }
    }
  }
}
