/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.facade;

import com.wxcount.common.exception.BusinessException;
import com.wxcount.common.exception.SystemException;
import com.wxcount.iam.core.acl.AclCallerResolver;
import com.wxcount.iam.core.acl.AclService;
import com.wxcount.iam.platform.entity.PltProvisioningRequest;
import com.wxcount.iam.platform.entity.PltProvisioningRequest.Status;
import com.wxcount.iam.platform.error.PlatformErrorCode;
import com.wxcount.iam.platform.service.ProvisioningService;
import com.wxcount.iam.platform.service.TenantDeprovisionService;
import com.wxcount.iam.platform.service.TenantDirectoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.transaction.PlatformTransactionManager;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BusinessSystemApiFacadeTest {

  @Mock private TenantDirectoryService tenantDirectoryService;

  @Mock private ProvisioningService provisioningService;

  @Mock private TenantDeprovisionService tenantDeprovisionService;

  @Mock private AclService aclService;

  @Mock private AclCallerResolver aclCallerResolver;

  @Mock private PlatformTransactionManager sharedTxManager;

  private BusinessSystemApiFacade facade;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
    facade =
        new BusinessSystemApiFacade(
            tenantDirectoryService,
            provisioningService,
            tenantDeprovisionService,
            aclService,
            aclCallerResolver,
            sharedTxManager);
  }

  private static PltProvisioningRequest request(Long id, String tenantCode, Status status) {
    PltProvisioningRequest request = new PltProvisioningRequest();
    request.setId(id);
    request.setTenantCode(tenantCode);
    request.setRequestType(PltProvisioningRequest.RequestType.CREATE_TENANT);
    request.setStatus(status);
    request.setRequestedByAdminId(9L);
    return request;
  }

  @Test
  @DisplayName("IN_PROGRESS → FAILED 本次落成：先落 FAILED 再触发 deprovision（署名=原提单人）")
  void failedReport_fromInProgress_triggersDeprovisionWithRequesterSignature() {
    PltProvisioningRequest inFlight = request(1L, "guolian", Status.IN_PROGRESS);
    PltProvisioningRequest failed = request(1L, "guolian", Status.FAILED);
    when(provisioningService.getProvisioningRequest(1L)).thenReturn(inFlight);
    when(provisioningService.reportBusinessStatus(1L, Status.FAILED, 4, "bucket 失败"))
        .thenReturn(failed);
    PltProvisioningRequest deprovisionRequest = new PltProvisioningRequest();
    deprovisionRequest.setId(2L);
    when(tenantDeprovisionService.deprovision("guolian", 9L)).thenReturn(deprovisionRequest);

    PltProvisioningRequest result = facade.reportBusinessStatus(1L, Status.FAILED, 4, "bucket 失败");

    assertSame(failed, result);
    verify(tenantDeprovisionService).deprovision("guolian", 9L);
  }

  @Test
  @DisplayName(
      "TRIGGERED → FAILED 本次落成：触发点后业务段首败同样触发 deprovision（Task 2 review 修正轮——进度回报仅推进不翻回"
          + " IN_PROGRESS，业务段首败的 before 常为 triggered）")
  void failedReport_fromTriggered_triggersDeprovisionWithRequesterSignature() {
    PltProvisioningRequest triggered = request(1L, "guolian", Status.TRIGGERED);
    PltProvisioningRequest failed = request(1L, "guolian", Status.FAILED);
    when(provisioningService.getProvisioningRequest(1L)).thenReturn(triggered);
    when(provisioningService.reportBusinessStatus(1L, Status.FAILED, 4, "bucket 失败"))
        .thenReturn(failed);
    PltProvisioningRequest deprovisionRequest = new PltProvisioningRequest();
    deprovisionRequest.setId(2L);
    when(tenantDeprovisionService.deprovision("guolian", 9L)).thenReturn(deprovisionRequest);

    PltProvisioningRequest result = facade.reportBusinessStatus(1L, Status.FAILED, 4, "bucket 失败");

    assertSame(failed, result);
    verify(tenantDeprovisionService).deprovision("guolian", 9L);
  }

  @Test
  @DisplayName("已在注销链（deprovision 抛 409 TENANT_STATUS_INVALID）→ info 跳过不上抛，回报照常返回")
  void failedReport_tenantAlreadyDeprovisioning_skipsGracefully() {
    when(provisioningService.getProvisioningRequest(1L))
        .thenReturn(request(1L, "guolian", Status.IN_PROGRESS));
    when(provisioningService.reportBusinessStatus(1L, Status.FAILED, null, null))
        .thenReturn(request(1L, "guolian", Status.FAILED));
    when(tenantDeprovisionService.deprovision(anyString(), anyLong()))
        .thenThrow(
            new BusinessException(
                PlatformErrorCode.TENANT_STATUS_INVALID,
                "only active tenant can be deprovisioned"));

    PltProvisioningRequest result = facade.reportBusinessStatus(1L, Status.FAILED, null, null);

    assertEquals(Status.FAILED, result.getStatus());
    verify(tenantDeprovisionService).deprovision("guolian", 9L);
  }

  @Test
  @DisplayName("deprovision 其他 BusinessException（如 404 租户行缺失）→ 原样上抛，不吞错")
  void failedReport_otherDeprovisionFailure_rethrows() {
    when(provisioningService.getProvisioningRequest(1L))
        .thenReturn(request(1L, "guolian", Status.IN_PROGRESS));
    when(provisioningService.reportBusinessStatus(1L, Status.FAILED, null, null))
        .thenReturn(request(1L, "guolian", Status.FAILED));
    BusinessException tenantMissing =
        new BusinessException(PlatformErrorCode.TENANT_NOT_FOUND, "tenant not found: code=guolian");
    when(tenantDeprovisionService.deprovision(anyString(), anyLong())).thenThrow(tenantMissing);

    BusinessException thrown =
        assertThrows(
            BusinessException.class,
            () -> facade.reportBusinessStatus(1L, Status.FAILED, null, null));

    assertSame(tenantMissing, thrown);
  }

  @Test
  @DisplayName("非 FAILED 回报 / before 非 IN_PROGRESS（幂等重放、终态）→ 不触发 deprovision")
  void nonFailureTransitions_doNotTriggerDeprovision() {

    when(provisioningService.getProvisioningRequest(1L))
        .thenReturn(request(1L, "guolian", Status.IN_PROGRESS));
    when(provisioningService.reportBusinessStatus(1L, Status.IN_PROGRESS, 5, null))
        .thenReturn(request(1L, "guolian", Status.IN_PROGRESS));
    facade.reportBusinessStatus(1L, Status.IN_PROGRESS, 5, null);

    when(provisioningService.getProvisioningRequest(1L))
        .thenReturn(request(1L, "guolian", Status.IN_PROGRESS));
    when(provisioningService.reportBusinessStatus(1L, Status.COMPLETED, 12, null))
        .thenReturn(request(1L, "guolian", Status.COMPLETED));
    facade.reportBusinessStatus(1L, Status.COMPLETED, 12, null);

    verify(tenantDeprovisionService, never()).deprovision(anyString(), anyLong());
  }

  @Test
  @DisplayName("FAILED 回报但 before 非 IN_PROGRESS（APPROVED → FAILED 非在飞失败面）→ 不触发 deprovision")
  void failedReport_beforeApproved_doesNotTrigger() {
    when(provisioningService.getProvisioningRequest(1L))
        .thenReturn(request(1L, "guolian", Status.APPROVED));
    when(provisioningService.reportBusinessStatus(eq(1L), eq(Status.FAILED), eq(null), eq(null)))
        .thenReturn(request(1L, "guolian", Status.FAILED));

    facade.reportBusinessStatus(1L, Status.FAILED, null, null);

    verify(tenantDeprovisionService, never()).deprovision(anyString(), anyLong());
  }

  @Test
  @DisplayName("申请单缺 requestedByAdminId 署名（坏行）→ SystemException 500，不猜身份、不触发注销")
  void failedReport_missingRequesterSignature_500() {
    PltProvisioningRequest unsignedInFlight = request(1L, "guolian", Status.IN_PROGRESS);
    unsignedInFlight.setRequestedByAdminId(null);
    PltProvisioningRequest unsignedFailed = request(1L, "guolian", Status.FAILED);
    unsignedFailed.setRequestedByAdminId(null);
    when(provisioningService.getProvisioningRequest(1L)).thenReturn(unsignedInFlight);
    when(provisioningService.reportBusinessStatus(1L, Status.FAILED, null, null))
        .thenReturn(unsignedFailed);

    assertThrows(
        SystemException.class, () -> facade.reportBusinessStatus(1L, Status.FAILED, null, null));
    verify(tenantDeprovisionService, never()).deprovision(anyString(), anyLong());
  }
}
