/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.provisioner;

import com.wxcount.hatchet.HatchetManagementClient;
import com.wxcount.iam.core.framework.condition.ConditionalOnTenantRouting;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@ConditionalOnTenantRouting
public class HatchetTenantProvisioner {

  public void compensateRollback(String tenantCode, String tenantKey) {
    log.warn(
        "[hatchet-provision] compensating rollback for tenant (no deletion API available): tenantCode={}, key={}. "
            + "See docs/18-未来版本积压.md for manual soft-delete SQL procedure.",
        tenantCode,
        tenantKey);
  }
}
