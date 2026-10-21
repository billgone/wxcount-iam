/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MIT
 */
package com.wxcount.iam.platform.workflow;

import com.wxcount.framework.event.hub.ExecMode;
import com.wxcount.framework.event.hub.Subscribe;
import com.wxcount.iam.core.framework.condition.ConditionalOnTenantRouting;
import com.wxcount.iam.platform.dto.BusinessProvisionInput;
import com.wxcount.iam.platform.event.TenantProvisionedEvent;
import com.wxcount.iam.platform.service.ProvisioningService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@ConditionalOnTenantRouting
public class TenantProvisionedHandler {

  private final ProvisioningService provisioningService;

  public TenantProvisionedHandler(ProvisioningService provisioningService) {
    this.provisioningService = provisioningService;
  }

  @Subscribe(exec = ExecMode.ASYNC)
  public void on(TenantProvisionedEvent event) {
    Long requestId = provisioningService.findOpenRequestIdByTenantCode(event.tenantCode());
    if (requestId == null) {
      log.info(
          "[tenant-provisioned] no open request (terminal-state replay or non-provisioning path), skipping business stage trigger: tenantCode={}",
          event.tenantCode());
      return;
    }
    BusinessProvisionInput input =
        new BusinessProvisionInput(event.tenantCode(), requestId, event.quotaDefaults());
    log.info(
        "[tenant-provisioned] triggering business stage workflow: tenantCode={}, requestId={}",
        event.tenantCode(),
        requestId);
    provisioningService.triggerBusinessWorkflow(input);
  }
}
