/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.workflow;

import com.wxcount.iam.platform.service.TenantDeprovisionService;
import java.time.Duration;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class ProvisioningReconcileTask {

  private final TenantDeprovisionService deprovisionService;
  private final Duration deprovisionReportTimeout;

  public ProvisioningReconcileTask(
      TenantDeprovisionService deprovisionService,
      @Value("${plt.deprovision.report-timeout:PT30M}") Duration deprovisionReportTimeout) {
    this.deprovisionService = deprovisionService;
    this.deprovisionReportTimeout = deprovisionReportTimeout;
  }

  @Scheduled(
      fixedDelayString = "${plt.deprovision.reconcile.interval-ms:60000}",
      initialDelayString = "${plt.deprovision.reconcile.initial-delay-ms:60000}")
  public void reconcileStuckDeprovisioning() {
    try {
      int republished = deprovisionService.reconcileStuckDeprovisioning(deprovisionReportTimeout);
      if (republished > 0) {
        log.warn(
            "[deprovision-reconcile] re-published tenant.deleted for {} stuck deprovisioning tenant(s)",
            republished);
      }
    } catch (RuntimeException e) {

      log.warn(
          "[deprovision-reconcile] stuck deprovisioning scan failed (will retry next round): error={}",
          e.getMessage(),
          e);
    }
  }
}
