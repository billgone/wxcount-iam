/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MIT
 */
package com.wxcount.iam.platform.facade;

import com.wxcount.iam.core.acl.AclCallerResolver;
import com.wxcount.iam.core.acl.AclService;
import com.wxcount.iam.platform.entity.PltConfig;
import com.wxcount.iam.platform.entity.PltProvisioningRequest;
import com.wxcount.iam.platform.entity.PltProvisioningRequest.Status;
import com.wxcount.iam.platform.entity.PltTenant;
import com.wxcount.iam.platform.service.ProvisioningService;
import com.wxcount.iam.platform.service.TenantDirectoryService;
import java.util.List;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class BusinessSystemApiFacade {

  private final TenantDirectoryService tenantDirectoryService;
  private final ProvisioningService provisioningService;
  private final AclService aclService;
  private final AclCallerResolver aclCallerResolver;

  public BusinessSystemApiFacade(
      TenantDirectoryService tenantDirectoryService,
      ProvisioningService provisioningService,
      AclService aclService,
      AclCallerResolver aclCallerResolver) {
    this.tenantDirectoryService = tenantDirectoryService;
    this.provisioningService = provisioningService;
    this.aclService = aclService;
    this.aclCallerResolver = aclCallerResolver;
  }

  @Transactional(value = "sharedTxManager", readOnly = true)
  public PltTenant getTenant(String code) {
    requireSuperCaller();
    return tenantDirectoryService.getTenant(code);
  }

  @Transactional(value = "sharedTxManager", readOnly = true)
  public List<PltTenant> listTenants(String status) {
    requireSuperCaller();
    return tenantDirectoryService.listTenants(status);
  }

  @Transactional(value = "sharedTxManager", readOnly = true)
  public List<PltConfig> listPlatformConfigs() {
    requireSuperCaller();
    return tenantDirectoryService.listPlatformConfigs();
  }

  @Transactional(value = "sharedTxManager", readOnly = true)
  public List<PltProvisioningRequest> listProvisioningRequestsByTenant(
      String tenantCode, Status status) {
    requireSuperCaller();
    return provisioningService.listProvisioningRequestsByTenant(tenantCode, status);
  }

  @Transactional("sharedTxManager")
  public PltProvisioningRequest reportBusinessStatus(
      Long requestId, Status status, Integer currentStep, String detail) {
    requireSuperCaller();
    return provisioningService.reportBusinessStatus(requestId, status, currentStep, detail);
  }

  private void requireSuperCaller() {
    aclService.requireSuperCaller(aclCallerResolver.currentCaller());
  }
}
