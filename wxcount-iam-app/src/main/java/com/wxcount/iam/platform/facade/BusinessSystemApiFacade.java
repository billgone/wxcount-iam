/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.facade;

import com.wxcount.common.error.SystemErrorCode;
import com.wxcount.common.exception.BusinessException;
import com.wxcount.common.exception.SystemException;
import com.wxcount.iam.core.acl.AclCallerResolver;
import com.wxcount.iam.core.acl.AclService;
import com.wxcount.iam.platform.entity.PltConfig;
import com.wxcount.iam.platform.entity.PltProvisioningRequest;
import com.wxcount.iam.platform.entity.PltProvisioningRequest.Status;
import com.wxcount.iam.platform.entity.PltTenant;
import com.wxcount.iam.platform.error.PlatformErrorCode;
import com.wxcount.iam.platform.service.ProvisioningService;
import com.wxcount.iam.platform.service.TenantDeprovisionService;
import com.wxcount.iam.platform.service.TenantDirectoryService;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@Slf4j
@Component
public class BusinessSystemApiFacade {

  private final TenantDirectoryService tenantDirectoryService;
  private final ProvisioningService provisioningService;
  private final TenantDeprovisionService tenantDeprovisionService;
  private final AclService aclService;
  private final AclCallerResolver aclCallerResolver;
  private final TransactionTemplate sharedTxTemplate;
  private final TransactionTemplate sharedReadOnlyTxTemplate;

  public BusinessSystemApiFacade(
      TenantDirectoryService tenantDirectoryService,
      ProvisioningService provisioningService,
      TenantDeprovisionService tenantDeprovisionService,
      AclService aclService,
      AclCallerResolver aclCallerResolver,
      @Qualifier("sharedTxManager") PlatformTransactionManager sharedTxManager) {
    this.tenantDirectoryService = tenantDirectoryService;
    this.provisioningService = provisioningService;
    this.tenantDeprovisionService = tenantDeprovisionService;
    this.aclService = aclService;
    this.aclCallerResolver = aclCallerResolver;
    this.sharedTxTemplate = new TransactionTemplate(sharedTxManager);
    this.sharedReadOnlyTxTemplate = new TransactionTemplate(sharedTxManager);
    this.sharedReadOnlyTxTemplate.setReadOnly(true);
  }

  public PltTenant getTenant(String code) {
    requireSuperCaller();
    return sharedReadOnlyTxTemplate.execute(status -> tenantDirectoryService.getTenant(code));
  }

  public List<PltTenant> listTenants(String status) {
    requireSuperCaller();
    return sharedReadOnlyTxTemplate.execute(tx -> tenantDirectoryService.listTenants(status));
  }

  public List<PltConfig> listPlatformConfigs() {
    requireSuperCaller();
    return sharedReadOnlyTxTemplate.execute(tx -> tenantDirectoryService.listPlatformConfigs());
  }

  public List<PltProvisioningRequest> listProvisioningRequestsByTenant(
      String tenantCode, Status status) {
    requireSuperCaller();
    return sharedReadOnlyTxTemplate.execute(
        tx -> provisioningService.listProvisioningRequestsByTenant(tenantCode, status));
  }

  public PltProvisioningRequest reportBusinessStatus(
      Long requestId, Status status, Integer currentStep, String detail) {
    requireSuperCaller();
    return sharedTxTemplate.execute(
        tx -> {

          Status before = provisioningService.getProvisioningRequest(requestId).getStatus();
          PltProvisioningRequest saved =
              provisioningService.reportBusinessStatus(requestId, status, currentStep, detail);
          if (status == Status.FAILED
              && (before == Status.IN_PROGRESS || before == Status.TRIGGERED)) {
            triggerDeprovisionAfterBusinessFailure(saved);
          }
          return saved;
        });
  }

  public PltProvisioningRequest reopenForReconcile(Long requestId) {
    requireSuperCaller();
    return sharedTxTemplate.execute(status -> provisioningService.reopenForReconcile(requestId));
  }

  public PltProvisioningRequest triggerBusinessProvisioning(Long requestId) {
    requireSuperCaller();
    return sharedTxTemplate.execute(
        tx -> provisioningService.triggerBusinessProvisioning(requestId));
  }

  public PltProvisioningRequest retryBusinessProvisioning(Long requestId) {
    requireSuperCaller();
    return sharedTxTemplate.execute(tx -> provisioningService.retryBusinessProvisioning(requestId));
  }

  private void triggerDeprovisionAfterBusinessFailure(PltProvisioningRequest saved) {
    String tenantCode = saved.getTenantCode();
    Long requesterId = saved.getRequestedByAdminId();
    if (requesterId == null) {

      throw new SystemException(
          SystemErrorCode.INTERNAL_ERROR,
          "provisioning request has no requester signature, cannot trigger deprovision: id="
              + saved.getId()
              + ", tenantCode="
              + tenantCode);
    }
    try {
      PltProvisioningRequest deprovisionRequest =
          tenantDeprovisionService.deprovision(tenantCode, requesterId);
      log.info(
          "[business-system-api] business failure triggered deprovision: requestId={},"
              + " tenantCode={}, deprovisionRequestId={}, actingAdminId={}",
          saved.getId(),
          tenantCode,
          deprovisionRequest.getId(),
          requesterId);
    } catch (BusinessException e) {
      if (e.getErrorCode() == PlatformErrorCode.TENANT_STATUS_INVALID) {

        log.info(
            "[business-system-api] deprovision skipped, tenant already in deprovision chain:"
                + " requestId={}, tenantCode={}, currentTenantStatusMessage={}",
            saved.getId(),
            tenantCode,
            e.getMessage());
        return;
      }
      log.error(
          "[business-system-api] deprovision trigger failed, rolling back the whole report"
              + " (FAILED marking included) — reporter may retry: requestId={}, tenantCode={}",
          saved.getId(),
          tenantCode,
          e);
      throw e;
    }
  }

  private void requireSuperCaller() {
    aclService.requireSuperCaller(aclCallerResolver.currentCaller());
  }
}
