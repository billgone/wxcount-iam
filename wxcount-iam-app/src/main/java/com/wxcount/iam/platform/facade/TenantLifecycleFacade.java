/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.facade;

import com.wxcount.iam.core.acl.AclCallerResolver;
import com.wxcount.iam.core.acl.AclService;
import com.wxcount.iam.platform.entity.PltProvisioningRequest;
import com.wxcount.iam.platform.entity.PltTenant;
import com.wxcount.iam.platform.service.TenantDeprovisionService;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class TenantLifecycleFacade {

  private final TenantDeprovisionService deprovisionService;
  private final AclService aclService;
  private final AclCallerResolver aclCallerResolver;

  public TenantLifecycleFacade(
      TenantDeprovisionService deprovisionService,
      AclService aclService,
      AclCallerResolver aclCallerResolver) {
    this.deprovisionService = deprovisionService;
    this.aclService = aclService;
    this.aclCallerResolver = aclCallerResolver;
  }

  @Transactional("sharedTxManager")
  public PltProvisioningRequest deprovision(String tenantCode, long actingAdminId) {
    return deprovisionService.deprovision(tenantCode, actingAdminId);
  }

  @Transactional("sharedTxManager")
  public PltTenant disable(String tenantCode, long actingAdminId) {
    return deprovisionService.disable(tenantCode, actingAdminId);
  }

  @Transactional("sharedTxManager")
  public PltTenant enable(String tenantCode) {
    return deprovisionService.enable(tenantCode);
  }

  @Transactional("sharedTxManager")
  public void reportDone(Long requestId, String source, String detail) {
    requireSuperCaller();
    deprovisionService.reportDone(requestId, source, detail);
  }

  @Transactional("sharedTxManager")
  public void reportFailed(Long requestId, String source, String detail) {
    requireSuperCaller();
    deprovisionService.reportFailed(requestId, source, detail);
  }

  private void requireSuperCaller() {
    aclService.requireSuperCaller(aclCallerResolver.currentCaller());
  }
}
