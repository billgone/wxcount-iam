/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.service;

import com.wxcount.common.error.SystemErrorCode;
import com.wxcount.common.exception.BusinessException;
import com.wxcount.common.exception.ConflictException;
import com.wxcount.common.json.JacksonHelper;
import com.wxcount.framework.event.hub.EventHub;
import com.wxcount.framework.tenant.TenantContext;
import com.wxcount.hatchet.sdk.HatchetClient;
import com.wxcount.hatchet.sdk.TriggerBuilder;
import com.wxcount.iam.platform.dto.ProvisioningInput;
import com.wxcount.iam.platform.entity.PltProvisioningRequest;
import com.wxcount.iam.platform.entity.PltProvisioningRequest.RequestType;
import com.wxcount.iam.platform.entity.PltProvisioningRequest.Status;
import com.wxcount.iam.platform.entity.PltTenant;
import com.wxcount.iam.platform.error.PlatformErrorCode;
import com.wxcount.iam.platform.event.TenantProvisionedEvent;
import com.wxcount.iam.platform.repository.PltProvisioningRequestRepository;
import com.wxcount.iam.platform.repository.PltTenantRepository;
import com.wxcount.iam.platform.workflow.IdentityProvisionWorkflow;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

class ProvisioningServiceTest {

  private static final ObjectMapper MAPPER = JacksonHelper.DEFAULT.objectMapper();

  private PltProvisioningRequestRepository requestRepository;
  private PltTenantRepository tenantRepository;
  private EventHub eventHub;
  private TenantContext tenantContext;

  @SuppressWarnings("unchecked")
  private final ObjectProvider<HatchetClient> hatchetClientProvider = mock(ObjectProvider.class);

  private HatchetClient hatchetClient;
  private TriggerBuilder triggerBuilder;

  private ProvisioningService service;

  @BeforeEach
  @SuppressWarnings({"PMD.SignatureDeclareThrowsException", "PMD.AvoidCatchingGenericException"})
  void setUp() throws Exception {
    requestRepository = mock(PltProvisioningRequestRepository.class);
    tenantRepository = mock(PltTenantRepository.class);
    eventHub = mock(EventHub.class);
    tenantContext = mock(TenantContext.class);
    hatchetClient = mock(HatchetClient.class);
    triggerBuilder = mock(TriggerBuilder.class);
    when(hatchetClientProvider.getIfAvailable()).thenReturn(hatchetClient);
    when(hatchetClient.trigger(anyString())).thenReturn(triggerBuilder);
    when(triggerBuilder.withInput(any())).thenReturn(triggerBuilder);
    when(triggerBuilder.run()).thenReturn("run-1");
    service =
        new ProvisioningService(
            requestRepository,
            tenantRepository,
            hatchetClientProvider,
            JacksonHelper.DEFAULT,
            eventHub,
            tenantContext);

    TransactionSynchronizationManager.initSynchronization();
  }

  @AfterEach
  void tearDown() {
    if (TransactionSynchronizationManager.isSynchronizationActive()) {
      TransactionSynchronizationManager.clearSynchronization();
    }
  }

  @Test
  @DisplayName("createProvisioningRequest 成功：PENDING + 字段填充 + save")
  void createProvisioningRequest_success() {
    when(tenantRepository.existsByCode("t1")).thenReturn(false);
    when(requestRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
    JsonNode payload = MAPPER.valueToTree(Map.of());

    PltProvisioningRequest request =
        service.createProvisioningRequest(
            7L, "t1", "Tenant One", RequestType.CREATE_TENANT, payload);

    assertEquals(Status.PENDING, request.getStatus());
    assertEquals("t1", request.getTenantCode());
    assertEquals(RequestType.CREATE_TENANT, request.getRequestType());
    assertEquals(7L, request.getRequestedByAdminId());

    assertEquals("Tenant One", request.getTenantName());
    assertEquals(payload, request.getPayload());

    ArgumentCaptor<PltProvisioningRequest> savedCaptor =
        ArgumentCaptor.forClass(PltProvisioningRequest.class);
    verify(requestRepository, times(1)).save(savedCaptor.capture());
    assertEquals(Status.PENDING, savedCaptor.getValue().getStatus());
    assertEquals("t1", savedCaptor.getValue().getTenantCode());
  }

  @Test
  @DisplayName("createProvisioningRequest tenantCode 已存在 → PLT-5002 409")
  void createProvisioningRequest_duplicateTenantCode() {
    when(tenantRepository.existsByCode("t1")).thenReturn(true);

    BusinessException ex =
        assertThrows(
            BusinessException.class,
            () ->
                service.createProvisioningRequest(
                    7L, "t1", "Name", RequestType.CREATE_TENANT, null));
    assertEquals(PlatformErrorCode.TENANT_CODE_ALREADY_EXISTS, ex.getErrorCode());

    verifyNoInteractions(requestRepository);
  }

  @Test
  @DisplayName("createProvisioningRequest 同租户已有开放单 → PLT-5008 409（M1-P7 review I5）")
  void createProvisioningRequest_openRequestExists() {
    when(tenantRepository.existsByCode("t1")).thenReturn(false);
    when(requestRepository.existsByTenantCodeAndStatusIn(
            "t1", List.of(Status.PENDING, Status.APPROVED, Status.IN_PROGRESS)))
        .thenReturn(true);

    BusinessException ex =
        assertThrows(
            BusinessException.class,
            () ->
                service.createProvisioningRequest(
                    7L, "t1", "Name", RequestType.CREATE_TENANT, null));
    assertEquals(PlatformErrorCode.PROVISIONING_REQUEST_OPEN_EXISTS, ex.getErrorCode());

    verify(requestRepository)
        .existsByTenantCodeAndStatusIn(
            "t1", List.of(Status.PENDING, Status.APPROVED, Status.IN_PROGRESS));
    verifyNoMoreInteractions(requestRepository);
  }

  @Test
  @DisplayName(
      "createProvisioningRequest 并发撞 DB partial unique → ConflictException PLT-5008（M1-P7 review I5）")
  void createProvisioningRequest_duplicateKey_mapsToConflict() {
    when(tenantRepository.existsByCode("t1")).thenReturn(false);
    when(requestRepository.save(any()))
        .thenThrow(
            new DataIntegrityViolationException("duplicate key uk_plt_prov_req_open_tenant"));

    ConflictException ex =
        assertThrows(
            ConflictException.class,
            () ->
                service.createProvisioningRequest(
                    7L, "t1", "Name", RequestType.CREATE_TENANT, null));
    assertEquals(PlatformErrorCode.PROVISIONING_REQUEST_OPEN_EXISTS, ex.getErrorCode());
  }

  @Test
  @DisplayName("approveProvisioningRequest 成功：PENDING→APPROVED + 触发 workflow（afterCommit）")
  void approveProvisioningRequest_success() {
    PltProvisioningRequest pending = buildPendingRequest();
    when(requestRepository.findById(101L)).thenReturn(Optional.of(pending));
    when(requestRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

    PltProvisioningRequest approved = service.approveProvisioningRequest(101L, 9L);

    assertEquals(Status.APPROVED, approved.getStatus());
    assertEquals(9L, approved.getProcessedByAdminId());
    assertNotNull(approved.getProcessedAt());

    verify(hatchetClient, never()).trigger(anyString());

    for (TransactionSynchronization sync :
        TransactionSynchronizationManager.getSynchronizations()) {
      sync.afterCommit();
    }
    verify(hatchetClient, times(1)).trigger(ProvisioningService.IDENTITY_PROVISION_WORKFLOW_NAME);
    ArgumentCaptor<ProvisioningInput> inputCaptor =
        ArgumentCaptor.forClass(ProvisioningInput.class);
    verify(triggerBuilder, times(1)).withInput(inputCaptor.capture());

    assertEquals("t1", inputCaptor.getValue().tenantCode());
    assertEquals("Test Tenant", inputCaptor.getValue().tenantName());
    assertEquals(101L, inputCaptor.getValue().requestId());
    verify(triggerBuilder, times(1)).run();
  }

  @Test
  @DisplayName("approveProvisioningRequest 不存在 → PLT-5003 404")
  void approveProvisioningRequest_notFound() {
    when(requestRepository.findById(404L)).thenReturn(Optional.empty());

    BusinessException ex =
        assertThrows(BusinessException.class, () -> service.approveProvisioningRequest(404L, 9L));
    assertEquals(PlatformErrorCode.PROVISIONING_REQUEST_NOT_FOUND, ex.getErrorCode());
    verifyNoInteractions(hatchetClient);
  }

  @Test
  @DisplayName("approveProvisioningRequest 非 PENDING → PLT-5004 400")
  void approveProvisioningRequest_notPending() {
    PltProvisioningRequest approved = buildPendingRequest();
    approved.setStatus(Status.APPROVED);
    when(requestRepository.findById(101L)).thenReturn(Optional.of(approved));

    BusinessException ex =
        assertThrows(BusinessException.class, () -> service.approveProvisioningRequest(101L, 9L));
    assertEquals(PlatformErrorCode.PROVISIONING_REQUEST_INVALID_STATUS, ex.getErrorCode());
    verifyNoInteractions(hatchetClient);
  }

  @Test
  @DisplayName("approveProvisioningRequest 四眼原则：审批人=申请人 → PLT-5035 403（账号体系统一 Task 5）")
  void approve_sameRequester_forbidden() {

    PltProvisioningRequest pending = buildPendingRequest();
    when(requestRepository.findById(101L)).thenReturn(Optional.of(pending));

    BusinessException ex =
        assertThrows(BusinessException.class, () -> service.approveProvisioningRequest(101L, 7L));
    assertEquals(PlatformErrorCode.APPROVER_SAME_AS_REQUESTER, ex.getErrorCode());

    verify(requestRepository).findById(101L);
    verifyNoMoreInteractions(requestRepository);
    verifyNoInteractions(hatchetClient);
  }

  @Test
  @DisplayName("approveProvisioningRequest 四眼原则：审批人≠申请人 → 放行并 APPROVED（账号体系统一 Task 5）")
  void approve_differentRequester_ok() {

    PltProvisioningRequest pending = buildPendingRequest();
    when(requestRepository.findById(101L)).thenReturn(Optional.of(pending));
    when(requestRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

    PltProvisioningRequest approved = service.approveProvisioningRequest(101L, 9L);

    assertEquals(Status.APPROVED, approved.getStatus());
    assertEquals(9L, approved.getProcessedByAdminId());
    ArgumentCaptor<PltProvisioningRequest> savedCaptor =
        ArgumentCaptor.forClass(PltProvisioningRequest.class);
    verify(requestRepository, times(1)).save(savedCaptor.capture());
    assertEquals(Status.APPROVED, savedCaptor.getValue().getStatus());
    assertEquals(9L, savedCaptor.getValue().getProcessedByAdminId());
  }

  @Test
  @DisplayName(
      "approveProvisioningRequest 四眼原则：requestedByAdminId 为 null（外部坏行）→ 判空旁路放行，不误伤 PLT-5035")
  void approve_nullRequester_ok() {

    PltProvisioningRequest pending = buildPendingRequest();
    pending.setRequestedByAdminId(null);
    when(requestRepository.findById(101L)).thenReturn(Optional.of(pending));
    when(requestRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

    PltProvisioningRequest approved = service.approveProvisioningRequest(101L, 9L);

    assertEquals(Status.APPROVED, approved.getStatus());
    assertEquals(9L, approved.getProcessedByAdminId());
    ArgumentCaptor<PltProvisioningRequest> savedCaptor =
        ArgumentCaptor.forClass(PltProvisioningRequest.class);
    verify(requestRepository, times(1)).save(savedCaptor.capture());
    assertEquals(Status.APPROVED, savedCaptor.getValue().getStatus());
    assertEquals(9L, savedCaptor.getValue().getProcessedByAdminId());

    verify(hatchetClient, never()).trigger(anyString());
    for (TransactionSynchronization sync :
        TransactionSynchronizationManager.getSynchronizations()) {
      sync.afterCommit();
    }
    verify(hatchetClient, times(1)).trigger(ProvisioningService.IDENTITY_PROVISION_WORKFLOW_NAME);
    ArgumentCaptor<ProvisioningInput> inputCaptor =
        ArgumentCaptor.forClass(ProvisioningInput.class);
    verify(triggerBuilder, times(1)).withInput(inputCaptor.capture());
    assertEquals("t1", inputCaptor.getValue().tenantCode());
    assertEquals("Test Tenant", inputCaptor.getValue().tenantName());
    assertEquals(101L, inputCaptor.getValue().requestId());
    verify(triggerBuilder, times(1)).run();
  }

  @Test
  @DisplayName(
      "approveProvisioningRequest 并发竞态：OptimisticLockingFailureException → ConflictException")
  void approveProvisioningRequest_concurrentConflict_throws() {

    PltProvisioningRequest pending = buildPendingRequest();
    PltProvisioningRequest latest = buildPendingRequest();
    latest.setStatus(Status.APPROVED);
    latest.setProcessedByAdminId(9L);

    java.util.concurrent.atomic.AtomicInteger callCount =
        new java.util.concurrent.atomic.AtomicInteger(0);
    when(requestRepository.findById(101L))
        .thenAnswer(
            inv -> {
              return callCount.incrementAndGet() == 1 ? Optional.of(pending) : Optional.of(latest);
            });
    when(requestRepository.save(any()))
        .thenThrow(new OptimisticLockingFailureException("version mismatch"));

    ConflictException ex =
        assertThrows(ConflictException.class, () -> service.approveProvisioningRequest(101L, 9L));
    assertEquals(SystemErrorCode.CONCURRENT_MODIFICATION, ex.getErrorCode());

    verifyNoInteractions(hatchetClient);
  }

  @Test
  @DisplayName("approveProvisioningRequest 非 CREATE_TENANT 类型 → PLT-5004（C4 修复验证）")
  void approveProvisioningRequest_nonCreateTenantType_throws() {
    PltProvisioningRequest resizeRequest = buildPendingRequest();
    resizeRequest.setRequestType(RequestType.RESIZE_STORAGE);
    when(requestRepository.findById(101L)).thenReturn(Optional.of(resizeRequest));

    BusinessException ex =
        assertThrows(BusinessException.class, () -> service.approveProvisioningRequest(101L, 9L));
    assertEquals(PlatformErrorCode.PROVISIONING_REQUEST_INVALID_STATUS, ex.getErrorCode());

    verifyNoInteractions(hatchetClient);
  }

  @Test
  @DisplayName(
      "approveProvisioningRequest 实体含 tenantName → ProvisioningInput.tenantName 取实体字段（M1 修复验证）")
  void approveProvisioningRequest_entityTenantNameUsed() {

    PltProvisioningRequest pending = buildPendingRequest();
    when(requestRepository.findById(101L)).thenReturn(Optional.of(pending));
    when(requestRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

    service.approveProvisioningRequest(101L, 9L);

    for (TransactionSynchronization sync :
        TransactionSynchronizationManager.getSynchronizations()) {
      sync.afterCommit();
    }

    ArgumentCaptor<ProvisioningInput> captor = ArgumentCaptor.forClass(ProvisioningInput.class);
    verify(triggerBuilder, times(1)).withInput(captor.capture());
    assertEquals("Test Tenant", captor.getValue().tenantName());
  }

  @Test
  @DisplayName("approveProvisioningRequest 实体 tenantName 为空 → fallback 到 tenantCode（M1 修复验证）")
  void approveProvisioningRequest_entityTenantNameBlank_fallbackToTenantCode() {

    PltProvisioningRequest pending = buildPendingRequest();
    pending.setTenantName(null);
    when(requestRepository.findById(101L)).thenReturn(Optional.of(pending));
    when(requestRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

    service.approveProvisioningRequest(101L, 9L);

    for (TransactionSynchronization sync :
        TransactionSynchronizationManager.getSynchronizations()) {
      sync.afterCommit();
    }

    ArgumentCaptor<ProvisioningInput> captor = ArgumentCaptor.forClass(ProvisioningInput.class);
    verify(triggerBuilder, times(1)).withInput(captor.capture());
    assertEquals("t1", captor.getValue().tenantName());
  }

  @Test
  @DisplayName("rejectProvisioningRequest 成功：PENDING→REJECTED + 写 error_message")
  void rejectProvisioningRequest_success() {
    PltProvisioningRequest pending = buildPendingRequest();
    when(requestRepository.findById(101L)).thenReturn(Optional.of(pending));
    when(requestRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

    PltProvisioningRequest rejected = service.rejectProvisioningRequest(101L, 9L, "duplicate");

    assertEquals(Status.REJECTED, rejected.getStatus());
    assertEquals("duplicate", rejected.getErrorMessage());
    assertEquals(9L, rejected.getProcessedByAdminId());
  }

  @Test
  @DisplayName("rejectProvisioningRequest 非 PENDING → PLT-5004")
  void rejectProvisioningRequest_notPending() {
    PltProvisioningRequest notPending = buildPendingRequest();
    notPending.setStatus(Status.COMPLETED);
    when(requestRepository.findById(101L)).thenReturn(Optional.of(notPending));

    BusinessException ex =
        assertThrows(
            BusinessException.class, () -> service.rejectProvisioningRequest(101L, 9L, "x"));
    assertEquals(PlatformErrorCode.PROVISIONING_REQUEST_INVALID_STATUS, ex.getErrorCode());
  }

  @Test
  @DisplayName(
      "rejectProvisioningRequest 四眼原则：审批人=申请人 → PLT-5035 403（开通触发防重提案 Task 5：与 approve 同规则）")
  void reject_sameRequester_forbidden() {

    PltProvisioningRequest pending = buildPendingRequest();
    when(requestRepository.findById(101L)).thenReturn(Optional.of(pending));

    BusinessException ex =
        assertThrows(
            BusinessException.class, () -> service.rejectProvisioningRequest(101L, 7L, "reason"));
    assertEquals(PlatformErrorCode.APPROVER_SAME_AS_REQUESTER, ex.getErrorCode());

    assertEquals(403, ex.getErrorCode().httpStatus());

    verify(requestRepository).findById(101L);
    verifyNoMoreInteractions(requestRepository);
  }

  @Test
  @DisplayName(
      "rejectProvisioningRequest 四眼原则：审批人≠申请人 → 放行并 REJECTED（开通触发防重提案 Task 5：与 approve 同规则）")
  void reject_differentRequester_ok() {

    PltProvisioningRequest pending = buildPendingRequest();
    when(requestRepository.findById(101L)).thenReturn(Optional.of(pending));
    when(requestRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

    PltProvisioningRequest rejected = service.rejectProvisioningRequest(101L, 9L, "duplicate");

    assertEquals(Status.REJECTED, rejected.getStatus());
    assertEquals("duplicate", rejected.getErrorMessage());
    assertEquals(9L, rejected.getProcessedByAdminId());
    ArgumentCaptor<PltProvisioningRequest> savedCaptor =
        ArgumentCaptor.forClass(PltProvisioningRequest.class);
    verify(requestRepository, times(1)).save(savedCaptor.capture());
    assertEquals(Status.REJECTED, savedCaptor.getValue().getStatus());
    assertEquals("duplicate", savedCaptor.getValue().getErrorMessage());
    assertEquals(9L, savedCaptor.getValue().getProcessedByAdminId());
  }

  @Test
  @DisplayName(
      "rejectProvisioningRequest 四眼原则：requestedByAdminId 为 null（外部坏行）→ 判空旁路放行，不误伤 PLT-5035")
  void reject_nullRequester_ok() {

    PltProvisioningRequest pending = buildPendingRequest();
    pending.setRequestedByAdminId(null);
    when(requestRepository.findById(101L)).thenReturn(Optional.of(pending));
    when(requestRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

    PltProvisioningRequest rejected = service.rejectProvisioningRequest(101L, 9L, "duplicate");

    assertEquals(Status.REJECTED, rejected.getStatus());
    assertEquals("duplicate", rejected.getErrorMessage());
    assertEquals(9L, rejected.getProcessedByAdminId());
    ArgumentCaptor<PltProvisioningRequest> savedCaptor =
        ArgumentCaptor.forClass(PltProvisioningRequest.class);
    verify(requestRepository, times(1)).save(savedCaptor.capture());
    assertEquals(Status.REJECTED, savedCaptor.getValue().getStatus());
    assertEquals("duplicate", savedCaptor.getValue().getErrorMessage());
  }

  @Test
  @DisplayName("updateProvisioningRequestStatus IN_PROGRESS：status + save")
  void updateStatus_inProgress() {
    PltProvisioningRequest req = buildPendingRequest();
    req.setStatus(Status.APPROVED);
    when(requestRepository.findById(101L)).thenReturn(Optional.of(req));
    when(requestRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

    PltProvisioningRequest updated =
        service.updateProvisioningRequestStatus(101L, Status.IN_PROGRESS, 1, null);

    assertEquals(Status.IN_PROGRESS, updated.getStatus());
    ArgumentCaptor<PltProvisioningRequest> savedCaptor =
        ArgumentCaptor.forClass(PltProvisioningRequest.class);
    verify(requestRepository, times(1)).save(savedCaptor.capture());
    assertEquals(Status.IN_PROGRESS, savedCaptor.getValue().getStatus());
    assertEquals(1, savedCaptor.getValue().getPayload().path("currentStep").asInt());
  }

  @Test
  @DisplayName("updateProvisioningRequestStatus 终态重入：幂等跳过不炸状态机（引擎重复派发 step 安全）")
  void updateStatus_invalidTransition_throws() {
    PltProvisioningRequest req = buildPendingRequest();
    req.setStatus(Status.COMPLETED);
    when(requestRepository.findById(101L)).thenReturn(Optional.of(req));

    PltProvisioningRequest result =
        service.updateProvisioningRequestStatus(101L, Status.IN_PROGRESS, 1, null);
    assertEquals(Status.COMPLETED, result.getStatus());

    verify(requestRepository).findById(101L);
    verifyNoMoreInteractions(requestRepository);
  }

  @Test
  @DisplayName("updateProvisioningRequestStatus 状态机校验：PENDING → IN_PROGRESS 非法（M7 修复验证）")
  void updateStatus_pendingToInProgress_throws() {
    PltProvisioningRequest req = buildPendingRequest();
    req.setStatus(Status.PENDING);
    when(requestRepository.findById(101L)).thenReturn(Optional.of(req));

    BusinessException ex =
        assertThrows(
            BusinessException.class,
            () -> service.updateProvisioningRequestStatus(101L, Status.IN_PROGRESS, 1, null));
    assertEquals(PlatformErrorCode.PROVISIONING_REQUEST_INVALID_STATUS, ex.getErrorCode());
    verify(requestRepository).findById(101L);
    verifyNoMoreInteractions(requestRepository);
  }

  @Test
  @DisplayName("updateProvisioningRequestStatus FAILED：error_message 写入")
  void updateStatus_failed_withErrorMessage() {
    PltProvisioningRequest req = buildPendingRequest();
    req.setStatus(Status.APPROVED);
    when(requestRepository.findById(101L)).thenReturn(Optional.of(req));
    when(requestRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

    PltProvisioningRequest updated =
        service.updateProvisioningRequestStatus(101L, Status.FAILED, 3, "ES create failed");

    assertEquals(Status.FAILED, updated.getStatus());
    assertEquals("ES create failed", updated.getErrorMessage());
    assertNotNull(updated.getProcessedAt());
  }

  @Test
  @DisplayName("updateProvisioningRequestStatus currentStep 写入 payload（C3 修复验证）")
  void updateStatus_currentStepWrittenToPayload() {
    PltProvisioningRequest req = buildPendingRequest();
    req.setStatus(Status.APPROVED);
    when(requestRepository.findById(101L)).thenReturn(Optional.of(req));
    when(requestRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

    PltProvisioningRequest updated =
        service.updateProvisioningRequestStatus(101L, Status.IN_PROGRESS, 5, null);

    assertEquals(Status.IN_PROGRESS, updated.getStatus());
    assertEquals(5, updated.getPayload().path("currentStep").asInt());
  }

  @Test
  @DisplayName("updateProvisioningRequestStatus：既有 payload 非 object（外部写坏）→ 新建 object 承载状态")
  void updateStatus_nonObjectPayload_createsFreshObject() {
    PltProvisioningRequest req = buildPendingRequest();
    req.setStatus(Status.APPROVED);
    req.setPayload(MAPPER.valueToTree("corrupted-string-payload"));
    when(requestRepository.findById(101L)).thenReturn(Optional.of(req));
    when(requestRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

    PltProvisioningRequest updated =
        service.updateProvisioningRequestStatus(101L, Status.IN_PROGRESS, 3, null);

    assertEquals(Status.IN_PROGRESS, updated.getStatus());
    assertEquals(3, updated.getPayload().path("currentStep").asInt());
  }

  @Test
  @DisplayName("updateProvisioningRequestStatus 保留既有 payload 业务参数（M1-P7：合并而非替换）")
  void updateStatus_preservesExistingBusinessPayload() {
    PltProvisioningRequest req = buildPendingRequest();
    req.setStatus(Status.APPROVED);
    JsonNode businessPayload = MAPPER.valueToTree(Map.of("brandConfig", Map.of("theme", "dark")));
    req.setPayload(businessPayload);
    when(requestRepository.findById(101L)).thenReturn(Optional.of(req));
    when(requestRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

    PltProvisioningRequest updated =
        service.updateProvisioningRequestStatus(101L, Status.IN_PROGRESS, 2, null);

    assertEquals("dark", updated.getPayload().path("brandConfig").path("theme").asText());
    assertEquals(2, updated.getPayload().path("currentStep").asInt());
  }

  @Test
  @DisplayName("updateProvisioningRequestStatus currentStep + errorMessage 写入 payload（C3 修复验证）")
  void updateStatus_currentStepAndErrorMessageWrittenToPayload() {
    PltProvisioningRequest req = buildPendingRequest();
    req.setStatus(Status.APPROVED);
    when(requestRepository.findById(101L)).thenReturn(Optional.of(req));
    when(requestRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

    PltProvisioningRequest updated =
        service.updateProvisioningRequestStatus(101L, Status.FAILED, 3, "ES create failed");

    assertEquals(Status.FAILED, updated.getStatus());
    assertEquals("ES create failed", updated.getErrorMessage());

    assertTrue(updated.getPayload().has("currentStep"));
    assertEquals(3, updated.getPayload().path("currentStep").asInt());
    assertTrue(updated.getPayload().has("errorMessage"));
    assertEquals("ES create failed", updated.getPayload().path("errorMessage").asText());
  }

  @Test
  @DisplayName("updateProvisioningRequestStatus 不存在 → PLT-5003")
  void updateStatus_notFound() {
    when(requestRepository.findById(404L)).thenReturn(Optional.empty());

    BusinessException ex =
        assertThrows(
            BusinessException.class,
            () -> service.updateProvisioningRequestStatus(404L, Status.COMPLETED, 8, null));
    assertEquals(PlatformErrorCode.PROVISIONING_REQUEST_NOT_FOUND, ex.getErrorCode());
  }

  @Test
  @DisplayName("getProvisioningRequest 找到")
  void getProvisioningRequest_found() {
    PltProvisioningRequest req = buildPendingRequest();
    when(requestRepository.findById(101L)).thenReturn(Optional.of(req));

    assertEquals(req, service.getProvisioningRequest(101L));
  }

  @Test
  @DisplayName("getProvisioningRequest 不存在 → PLT-5003")
  void getProvisioningRequest_notFound() {
    when(requestRepository.findById(404L)).thenReturn(Optional.empty());

    BusinessException ex =
        assertThrows(BusinessException.class, () -> service.getProvisioningRequest(404L));
    assertEquals(PlatformErrorCode.PROVISIONING_REQUEST_NOT_FOUND, ex.getErrorCode());
  }

  @Test
  @DisplayName("listProvisioningRequests status=null → findAll")
  void listProvisioningRequests_all() {
    when(requestRepository.findAll()).thenReturn(List.of(buildPendingRequest()));

    assertEquals(1, service.listProvisioningRequests(null, null).size());
    verify(requestRepository, times(1)).findAll();
  }

  @Test
  @DisplayName("listProvisioningRequests status=PENDING → findByStatus")
  void listProvisioningRequests_byStatus() {
    when(requestRepository.findByStatus(Status.PENDING)).thenReturn(List.of(buildPendingRequest()));

    assertEquals(1, service.listProvisioningRequests(Status.PENDING, null).size());
    verify(requestRepository, times(1)).findByStatus(Status.PENDING);
  }

  @Test
  @DisplayName("listProvisioningRequests requestType=CREATE_TENANT → findByRequestType")
  void listProvisioningRequests_byRequestType() {
    when(requestRepository.findByRequestType(RequestType.CREATE_TENANT))
        .thenReturn(List.of(buildPendingRequest()));

    assertEquals(1, service.listProvisioningRequests(null, RequestType.CREATE_TENANT).size());
    verify(requestRepository, times(1)).findByRequestType(RequestType.CREATE_TENANT);
  }

  @Test
  @DisplayName("listProvisioningRequests status + requestType → findByStatusAndRequestType")
  void listProvisioningRequests_byStatusAndRequestType() {
    when(requestRepository.findByStatusAndRequestType(Status.PENDING, RequestType.CREATE_TENANT))
        .thenReturn(List.of(buildPendingRequest()));

    assertEquals(
        1, service.listProvisioningRequests(Status.PENDING, RequestType.CREATE_TENANT).size());
    verify(requestRepository, times(1))
        .findByStatusAndRequestType(Status.PENDING, RequestType.CREATE_TENANT);
  }

  @Test
  @DisplayName("listProvisioningRequestsByTenant 按租户查 → id 降序（repository 无序返回也在 service 层排好）")
  void listProvisioningRequestsByTenant_sortedByIdDesc() {
    PltProvisioningRequest older = buildPendingRequest();
    older.setId(101L);
    PltProvisioningRequest newer = buildPendingRequest();
    newer.setId(202L);

    when(requestRepository.findByTenantCode("t1")).thenReturn(List.of(older, newer));

    List<PltProvisioningRequest> result = service.listProvisioningRequestsByTenant("t1", null);

    assertEquals(List.of(202L, 101L), result.stream().map(PltProvisioningRequest::getId).toList());
    verify(requestRepository, times(1)).findByTenantCode("t1");
  }

  @Test
  @DisplayName(
      "listProvisioningRequestsByTenant status 过滤 → 只回该状态单（大小写由 controller 收敛，service 收枚举）")
  void listProvisioningRequestsByTenant_statusFilter() {
    PltProvisioningRequest pending = buildPendingRequest();
    PltProvisioningRequest completed = buildPendingRequest();
    completed.setId(202L);
    completed.setStatus(Status.COMPLETED);
    when(requestRepository.findByTenantCode("t1")).thenReturn(List.of(pending, completed));

    List<PltProvisioningRequest> result =
        service.listProvisioningRequestsByTenant("t1", Status.COMPLETED);

    assertEquals(List.of(202L), result.stream().map(PltProvisioningRequest::getId).toList());
  }

  @Test
  @DisplayName("listProvisioningRequestsByTenant 无单 → 空列表（tangka「无锚点 warn 跳过」语义，非异常）")
  void listProvisioningRequestsByTenant_noRows_returnsEmptyList() {
    when(requestRepository.findByTenantCode("absent")).thenReturn(List.of());

    assertTrue(service.listProvisioningRequestsByTenant("absent", null).isEmpty());
  }

  @Test
  @DisplayName("currentStepOf：payload 有键取值 / 无键或非数值 → null（可空三态）")
  void currentStepOf_extractsOrNull() {
    PltProvisioningRequest withStep = buildPendingRequest();
    withStep.setPayload(MAPPER.valueToTree(Map.of("currentStep", 3)));
    assertEquals(3, ProvisioningService.currentStepOf(withStep));

    PltProvisioningRequest withoutStep = buildPendingRequest();
    withoutStep.setPayload(MAPPER.valueToTree(Map.of("brandConfig", "x")));
    assertNull(ProvisioningService.currentStepOf(withoutStep));

    PltProvisioningRequest nullPayload = buildPendingRequest();
    nullPayload.setPayload(null);
    assertNull(ProvisioningService.currentStepOf(nullPayload));

    PltProvisioningRequest badStep = buildPendingRequest();
    badStep.setPayload(MAPPER.valueToTree(Map.of("currentStep", "not-a-number")));
    assertNull(ProvisioningService.currentStepOf(badStep));
  }

  @Test
  @DisplayName(
      "reportBusinessStatus 非 CREATE_TENANT 类型 → PLT-5043 400（Task 8 review 修复轮：注销单状态机归注销编排独占）")
  void reportBusinessStatus_nonCreateTenantType_throws() {
    PltProvisioningRequest deleteRequest = buildPendingRequest();
    deleteRequest.setRequestType(RequestType.DELETE_TENANT);
    deleteRequest.setStatus(Status.IN_PROGRESS);
    when(requestRepository.findById(101L)).thenReturn(Optional.of(deleteRequest));

    BusinessException ex =
        assertThrows(
            BusinessException.class,
            () -> service.reportBusinessStatus(101L, Status.COMPLETED, 12, "业务段收口"));
    assertEquals(PlatformErrorCode.PROVISIONING_BUSINESS_REQUEST_TYPE_INVALID, ex.getErrorCode());

    assertEquals(Status.IN_PROGRESS, deleteRequest.getStatus());
    verify(requestRepository).findById(101L);
    verifyNoMoreInteractions(requestRepository);
  }

  @Test
  @DisplayName("reportBusinessStatus 撞乐观锁 → 重读重试成功（#24 s1：version 冲突消化在服务层，不泄 409 断开通链）")
  void reportBusinessStatus_optimisticLockRetried_success() {
    PltProvisioningRequest stale = buildPendingRequest();
    stale.setStatus(Status.IN_PROGRESS);
    stale.setVersion(5);
    PltProvisioningRequest fresh = buildPendingRequest();
    fresh.setStatus(Status.IN_PROGRESS);
    fresh.setVersion(6);

    when(requestRepository.findById(101L)).thenReturn(Optional.of(stale), Optional.of(fresh));
    when(requestRepository.saveAndFlush(any(PltProvisioningRequest.class)))
        .thenThrow(new OptimisticLockingFailureException("stale"))
        .thenReturn(fresh);

    PltProvisioningRequest saved =
        service.reportBusinessStatus(101L, Status.COMPLETED, 12, "业务段收口");

    assertNotNull(saved);
    assertEquals(Status.COMPLETED, saved.getStatus());
    ArgumentCaptor<PltProvisioningRequest> flushCaptor =
        ArgumentCaptor.forClass(PltProvisioningRequest.class);
    verify(requestRepository, times(2)).saveAndFlush(flushCaptor.capture());

    assertEquals(Status.COMPLETED, flushCaptor.getAllValues().get(0).getStatus());
    assertEquals(Status.COMPLETED, flushCaptor.getAllValues().get(1).getStatus());
    assertEquals(5, flushCaptor.getAllValues().get(0).getVersion());
    assertEquals(6, flushCaptor.getAllValues().get(1).getVersion());
  }

  @Test
  @DisplayName("reportBusinessStatus 乐观锁重试耗尽（3 次）→ ConflictException CONCURRENT_MODIFICATION")
  void reportBusinessStatus_optimisticLockExhausted_throwsConflict() {

    PltProvisioningRequest r1 = buildPendingRequest();
    r1.setStatus(Status.IN_PROGRESS);
    PltProvisioningRequest r2 = buildPendingRequest();
    r2.setStatus(Status.IN_PROGRESS);
    PltProvisioningRequest r3 = buildPendingRequest();
    r3.setStatus(Status.IN_PROGRESS);
    when(requestRepository.findById(101L))
        .thenReturn(Optional.of(r1), Optional.of(r2), Optional.of(r3));
    when(requestRepository.saveAndFlush(any(PltProvisioningRequest.class)))
        .thenThrow(new OptimisticLockingFailureException("stale"));

    ConflictException ex =
        assertThrows(
            ConflictException.class,
            () -> service.reportBusinessStatus(101L, Status.COMPLETED, 12, "业务段收口"));
    assertEquals(SystemErrorCode.CONCURRENT_MODIFICATION, ex.getErrorCode());
    ArgumentCaptor<PltProvisioningRequest> flushCaptor =
        ArgumentCaptor.forClass(PltProvisioningRequest.class);
    verify(requestRepository, times(3)).saveAndFlush(flushCaptor.capture());

    for (PltProvisioningRequest attempt : flushCaptor.getAllValues()) {
      assertEquals(Status.COMPLETED, attempt.getStatus());
    }
  }

  @Test
  @DisplayName("reportBusinessStatus 重读后已 COMPLETED 再报 COMPLETED → 幂等短路（重读后判定以最新状态为准）")
  void reportBusinessStatus_rereadCompleted_idempotentShortCircuit() {
    PltProvisioningRequest stale = buildPendingRequest();
    stale.setStatus(Status.IN_PROGRESS);
    PltProvisioningRequest completed = buildPendingRequest();
    completed.setStatus(Status.COMPLETED);
    when(requestRepository.findById(101L)).thenReturn(Optional.of(stale), Optional.of(completed));
    when(requestRepository.saveAndFlush(any(PltProvisioningRequest.class)))
        .thenThrow(new OptimisticLockingFailureException("stale"));

    PltProvisioningRequest saved =
        service.reportBusinessStatus(101L, Status.COMPLETED, 12, "业务段收口");

    assertEquals(Status.COMPLETED, saved.getStatus());

    ArgumentCaptor<PltProvisioningRequest> flushCaptor =
        ArgumentCaptor.forClass(PltProvisioningRequest.class);
    verify(requestRepository, times(1)).saveAndFlush(flushCaptor.capture());
    assertEquals(Status.COMPLETED, flushCaptor.getValue().getStatus());
    assertEquals("业务段收口", flushCaptor.getValue().getErrorMessage());
  }

  @Test
  @DisplayName(
      "reportBusinessStatus TRIGGERED + IN_PROGRESS：仅推进 currentStep、状态保持 triggered（Task 2 review 修正轮，spec D1/3.1）")
  void reportBusinessStatus_triggeredToInProgress_progressOnly() {

    PltProvisioningRequest triggered = buildPendingRequest();
    triggered.setStatus(Status.TRIGGERED);
    when(requestRepository.findById(101L)).thenReturn(Optional.of(triggered));
    when(requestRepository.saveAndFlush(any(PltProvisioningRequest.class)))
        .thenAnswer(inv -> inv.getArgument(0));

    PltProvisioningRequest saved = service.reportBusinessStatus(101L, Status.IN_PROGRESS, 4, null);

    assertEquals(Status.TRIGGERED, saved.getStatus());
    assertEquals(4, saved.getPayload().path("currentStep").asInt());

    assertNull(saved.getProcessedAt());
    ArgumentCaptor<PltProvisioningRequest> flushCaptor =
        ArgumentCaptor.forClass(PltProvisioningRequest.class);
    verify(requestRepository, times(1)).saveAndFlush(flushCaptor.capture());
    assertEquals(Status.TRIGGERED, flushCaptor.getValue().getStatus());
    assertEquals(4, flushCaptor.getValue().getPayload().path("currentStep").asInt());
    assertNull(flushCaptor.getValue().getProcessedAt());
  }

  @Test
  @DisplayName(
      "reportBusinessStatus TRIGGERED + IN_PROGRESS 无 currentStep/detail：仅推进分支照常受理，payload 不写、状态不变")
  void reportBusinessStatus_triggeredToInProgress_progressOnlyWithoutStepOrDetail() {

    PltProvisioningRequest triggered = buildPendingRequest();
    triggered.setStatus(Status.TRIGGERED);
    JsonNode originalPayload = triggered.getPayload();
    when(requestRepository.findById(101L)).thenReturn(Optional.of(triggered));
    when(requestRepository.saveAndFlush(any(PltProvisioningRequest.class)))
        .thenAnswer(inv -> inv.getArgument(0));

    PltProvisioningRequest saved =
        service.reportBusinessStatus(101L, Status.IN_PROGRESS, null, null);

    assertEquals(Status.TRIGGERED, saved.getStatus());

    assertSame(originalPayload, saved.getPayload());
    assertFalse(saved.getPayload().has("currentStep"));

    assertNull(saved.getErrorMessage());
    assertNull(saved.getProcessedAt());
    ArgumentCaptor<PltProvisioningRequest> flushCaptor =
        ArgumentCaptor.forClass(PltProvisioningRequest.class);
    verify(requestRepository, times(1)).saveAndFlush(flushCaptor.capture());
    assertEquals(Status.TRIGGERED, flushCaptor.getValue().getStatus());
    assertSame(originalPayload, flushCaptor.getValue().getPayload());
    assertNull(flushCaptor.getValue().getProcessedAt());
  }

  @Test
  @DisplayName("reportBusinessStatus TRIGGERED + COMPLETED：业务段收口合法")
  void reportBusinessStatus_triggeredToCompleted_ok() {
    PltProvisioningRequest triggered = buildPendingRequest();
    triggered.setStatus(Status.TRIGGERED);
    when(requestRepository.findById(101L)).thenReturn(Optional.of(triggered));
    when(requestRepository.saveAndFlush(any(PltProvisioningRequest.class)))
        .thenAnswer(inv -> inv.getArgument(0));

    PltProvisioningRequest saved =
        service.reportBusinessStatus(101L, Status.COMPLETED, 12, "业务段收口");

    assertEquals(Status.COMPLETED, saved.getStatus());
    assertEquals("业务段收口", saved.getErrorMessage());
    assertNotNull(saved.getProcessedAt());
    ArgumentCaptor<PltProvisioningRequest> flushCaptor =
        ArgumentCaptor.forClass(PltProvisioningRequest.class);
    verify(requestRepository, times(1)).saveAndFlush(flushCaptor.capture());
    assertEquals(Status.COMPLETED, flushCaptor.getValue().getStatus());
    assertEquals("业务段收口", flushCaptor.getValue().getErrorMessage());
  }

  @Test
  @DisplayName("reportBusinessStatus TRIGGERED + FAILED：业务段失败合法")
  void reportBusinessStatus_triggeredToFailed_ok() {
    PltProvisioningRequest triggered = buildPendingRequest();
    triggered.setStatus(Status.TRIGGERED);
    when(requestRepository.findById(101L)).thenReturn(Optional.of(triggered));
    when(requestRepository.saveAndFlush(any(PltProvisioningRequest.class)))
        .thenAnswer(inv -> inv.getArgument(0));

    PltProvisioningRequest saved =
        service.reportBusinessStatus(101L, Status.FAILED, 6, "ES index create failed");

    assertEquals(Status.FAILED, saved.getStatus());
    assertEquals("ES index create failed", saved.getErrorMessage());
    assertNotNull(saved.getProcessedAt());
    ArgumentCaptor<PltProvisioningRequest> flushCaptor =
        ArgumentCaptor.forClass(PltProvisioningRequest.class);
    verify(requestRepository, times(1)).saveAndFlush(flushCaptor.capture());
    assertEquals(Status.FAILED, flushCaptor.getValue().getStatus());
    assertEquals("ES index create failed", flushCaptor.getValue().getErrorMessage());
  }

  @Test
  @DisplayName("reportBusinessStatus TRIGGERED + APPROVED：业务段回报不得翻回审批面状态 → 409 PLT-5039")
  void reportBusinessStatus_triggeredToApproved_rejected() {
    PltProvisioningRequest triggered = buildPendingRequest();
    triggered.setStatus(Status.TRIGGERED);
    when(requestRepository.findById(101L)).thenReturn(Optional.of(triggered));

    BusinessException ex =
        assertThrows(
            BusinessException.class,
            () -> service.reportBusinessStatus(101L, Status.APPROVED, 4, null));
    assertEquals(PlatformErrorCode.TENANT_STATUS_INVALID, ex.getErrorCode());

    assertEquals(Status.TRIGGERED, triggered.getStatus());
    verify(requestRepository).findById(101L);
    verifyNoMoreInteractions(requestRepository);
  }

  @Test
  @DisplayName("reportBusinessStatus TRIGGERED + REJECTED：回退已拒态同样非法 → 409 PLT-5039")
  void reportBusinessStatus_triggeredToRejected_rejected() {
    PltProvisioningRequest triggered = buildPendingRequest();
    triggered.setStatus(Status.TRIGGERED);
    when(requestRepository.findById(101L)).thenReturn(Optional.of(triggered));

    BusinessException ex =
        assertThrows(
            BusinessException.class,
            () -> service.reportBusinessStatus(101L, Status.REJECTED, 4, null));
    assertEquals(PlatformErrorCode.TENANT_STATUS_INVALID, ex.getErrorCode());
    assertEquals(Status.TRIGGERED, triggered.getStatus());
    verify(requestRepository).findById(101L);
    verifyNoMoreInteractions(requestRepository);
  }

  @Test
  @DisplayName("reportBusinessStatus 目标态 TRIGGERED：没有任何合法转换以 TRIGGERED 为目标态 → 409 PLT-5039")
  void reportBusinessStatus_targetTriggered_rejected() {

    PltProvisioningRequest inProgress = buildPendingRequest();
    inProgress.setStatus(Status.IN_PROGRESS);
    when(requestRepository.findById(101L)).thenReturn(Optional.of(inProgress));

    BusinessException ex =
        assertThrows(
            BusinessException.class,
            () -> service.reportBusinessStatus(101L, Status.TRIGGERED, 4, null));
    assertEquals(PlatformErrorCode.TENANT_STATUS_INVALID, ex.getErrorCode());

    assertEquals(Status.IN_PROGRESS, inProgress.getStatus());
    verify(requestRepository).findById(101L);
    verifyNoMoreInteractions(requestRepository);
  }

  @Test
  @DisplayName("updateProvisioningRequestStatus 目标态 TRIGGERED：引擎面不写 triggered 档 → PLT-5004 400")
  void updateStatus_targetTriggered_throws() {

    PltProvisioningRequest req = buildPendingRequest();
    req.setStatus(Status.APPROVED);
    when(requestRepository.findById(101L)).thenReturn(Optional.of(req));

    BusinessException ex =
        assertThrows(
            BusinessException.class,
            () -> service.updateProvisioningRequestStatus(101L, Status.TRIGGERED, 4, null));
    assertEquals(PlatformErrorCode.PROVISIONING_REQUEST_INVALID_STATUS, ex.getErrorCode());

    assertEquals(400, ex.getErrorCode().httpStatus());
    verify(requestRepository).findById(101L);
    verifyNoMoreInteractions(requestRepository);
  }

  @Test
  @DisplayName("triggerBusinessProvisioning：approved 单 → 认领 UPDATE 影响 1 行 → 读回 triggered（认领成功）")
  void triggerFromApprovedSetsTriggered() {

    PltProvisioningRequest claimedRow = buildPendingRequest();
    claimedRow.setStatus(Status.TRIGGERED);
    when(requestRepository.findById(101L)).thenReturn(Optional.of(claimedRow));
    when(requestRepository.claimTriggered(
            eq(101L), eq(Status.TRIGGERED), eq(RequestType.CREATE_TENANT), any(), any()))
        .thenReturn(1);

    PltProvisioningRequest claimed = service.triggerBusinessProvisioning(101L);

    assertEquals(Status.TRIGGERED, claimed.getStatus());

    @SuppressWarnings("unchecked")
    ArgumentCaptor<Collection<Status>> triggerable = ArgumentCaptor.forClass(Collection.class);
    verify(requestRepository)
        .claimTriggered(
            eq(101L),
            eq(Status.TRIGGERED),
            eq(RequestType.CREATE_TENANT),
            triggerable.capture(),
            any());
    assertEquals(List.of(Status.APPROVED, Status.IN_PROGRESS), List.copyOf(triggerable.getValue()));

    verify(requestRepository).findById(101L);
    verifyNoMoreInteractions(requestRepository);
  }

  @Test
  @DisplayName(
      "triggerBusinessProvisioning：in_progress 单 → 认领 UPDATE 影响 1 行 → 读回 triggered（可触发态白名单第二条）")
  void triggerFromInProgressSetsTriggered() {
    PltProvisioningRequest claimedRow = buildPendingRequest();
    claimedRow.setStatus(Status.TRIGGERED);
    when(requestRepository.findById(101L)).thenReturn(Optional.of(claimedRow));
    when(requestRepository.claimTriggered(
            eq(101L), eq(Status.TRIGGERED), eq(RequestType.CREATE_TENANT), any(), any()))
        .thenReturn(1);

    PltProvisioningRequest claimed = service.triggerBusinessProvisioning(101L);

    assertEquals(Status.TRIGGERED, claimed.getStatus());
    verify(requestRepository, times(1))
        .claimTriggered(
            eq(101L), eq(Status.TRIGGERED), eq(RequestType.CREATE_TENANT), any(), any());

    verify(requestRepository).findById(101L);
    verifyNoMoreInteractions(requestRepository);
  }

  @Test
  @DisplayName(
      "triggerBusinessProvisioning：已 triggered 单 → 认领 UPDATE 影响 0 行 → 409 PLT-5039（认领失败——已被触发过）")
  void triggerFromTriggeredRejected() {

    PltProvisioningRequest triggered = buildPendingRequest();
    triggered.setStatus(Status.TRIGGERED);
    when(requestRepository.claimTriggered(
            eq(101L), eq(Status.TRIGGERED), eq(RequestType.CREATE_TENANT), any(), any()))
        .thenReturn(0);
    when(requestRepository.findById(101L)).thenReturn(Optional.of(triggered));

    BusinessException ex =
        assertThrows(BusinessException.class, () -> service.triggerBusinessProvisioning(101L));
    assertEquals(PlatformErrorCode.TENANT_STATUS_INVALID, ex.getErrorCode());

    assertEquals(409, ex.getErrorCode().httpStatus());

    verify(requestRepository, times(1))
        .claimTriggered(
            eq(101L), eq(Status.TRIGGERED), eq(RequestType.CREATE_TENANT), any(), any());
    assertEquals(Status.TRIGGERED, triggered.getStatus());

    verify(requestRepository).findById(101L);
    verifyNoMoreInteractions(requestRepository);
  }

  @Test
  @DisplayName(
      "triggerBusinessProvisioning 非 CREATE_TENANT 单 → 认领 0 行 → PLT-5004 400（类型门，spec 3.2 step 2）")
  void trigger_nonCreateTenantType_throws() {

    PltProvisioningRequest deleteRequest = buildPendingRequest();
    deleteRequest.setRequestType(RequestType.DELETE_TENANT);
    deleteRequest.setStatus(Status.IN_PROGRESS);
    when(requestRepository.claimTriggered(
            eq(101L), eq(Status.TRIGGERED), eq(RequestType.CREATE_TENANT), any(), any()))
        .thenReturn(0);
    when(requestRepository.findById(101L)).thenReturn(Optional.of(deleteRequest));

    BusinessException ex =
        assertThrows(BusinessException.class, () -> service.triggerBusinessProvisioning(101L));
    assertEquals(PlatformErrorCode.PROVISIONING_REQUEST_INVALID_STATUS, ex.getErrorCode());
    assertEquals(400, ex.getErrorCode().httpStatus());

    verify(requestRepository)
        .claimTriggered(
            eq(101L), eq(Status.TRIGGERED), eq(RequestType.CREATE_TENANT), any(), any());
    verify(requestRepository).findById(101L);
    verifyNoMoreInteractions(requestRepository);
  }

  @Test
  @DisplayName("triggerBusinessProvisioning PENDING 未审批单 → 认领 0 行 → PLT-5004 400（状态门）")
  void trigger_pending_throws() {

    PltProvisioningRequest pending = buildPendingRequest();
    when(requestRepository.claimTriggered(
            eq(101L), eq(Status.TRIGGERED), eq(RequestType.CREATE_TENANT), any(), any()))
        .thenReturn(0);
    when(requestRepository.findById(101L)).thenReturn(Optional.of(pending));

    BusinessException ex =
        assertThrows(BusinessException.class, () -> service.triggerBusinessProvisioning(101L));
    assertEquals(PlatformErrorCode.PROVISIONING_REQUEST_INVALID_STATUS, ex.getErrorCode());
    assertEquals(400, ex.getErrorCode().httpStatus());

    verify(requestRepository)
        .claimTriggered(
            eq(101L), eq(Status.TRIGGERED), eq(RequestType.CREATE_TENANT), any(), any());
    verify(requestRepository).findById(101L);
    verifyNoMoreInteractions(requestRepository);
  }

  @Test
  @DisplayName("triggerBusinessProvisioning COMPLETED 终态单 → 认领 0 行 → PLT-5004 400（状态门）")
  void trigger_completed_throws() {
    PltProvisioningRequest completed = buildPendingRequest();
    completed.setStatus(Status.COMPLETED);
    when(requestRepository.claimTriggered(
            eq(101L), eq(Status.TRIGGERED), eq(RequestType.CREATE_TENANT), any(), any()))
        .thenReturn(0);
    when(requestRepository.findById(101L)).thenReturn(Optional.of(completed));

    BusinessException ex =
        assertThrows(BusinessException.class, () -> service.triggerBusinessProvisioning(101L));
    assertEquals(PlatformErrorCode.PROVISIONING_REQUEST_INVALID_STATUS, ex.getErrorCode());
    assertEquals(400, ex.getErrorCode().httpStatus());

    verify(requestRepository)
        .claimTriggered(
            eq(101L), eq(Status.TRIGGERED), eq(RequestType.CREATE_TENANT), any(), any());
    verify(requestRepository).findById(101L);
    verifyNoMoreInteractions(requestRepository);
  }

  @Test
  @DisplayName("triggerBusinessProvisioning FAILED 终态单 → 认领 0 行 → PLT-5004 400（状态门）")
  void trigger_failed_throws() {
    PltProvisioningRequest failed = buildPendingRequest();
    failed.setStatus(Status.FAILED);
    when(requestRepository.claimTriggered(
            eq(101L), eq(Status.TRIGGERED), eq(RequestType.CREATE_TENANT), any(), any()))
        .thenReturn(0);
    when(requestRepository.findById(101L)).thenReturn(Optional.of(failed));

    BusinessException ex =
        assertThrows(BusinessException.class, () -> service.triggerBusinessProvisioning(101L));
    assertEquals(PlatformErrorCode.PROVISIONING_REQUEST_INVALID_STATUS, ex.getErrorCode());
    assertEquals(400, ex.getErrorCode().httpStatus());

    verify(requestRepository)
        .claimTriggered(
            eq(101L), eq(Status.TRIGGERED), eq(RequestType.CREATE_TENANT), any(), any());
    verify(requestRepository).findById(101L);
    verifyNoMoreInteractions(requestRepository);
  }

  @Test
  @DisplayName("triggerBusinessProvisioning REJECTED 已拒单 → 认领 0 行 → PLT-5004 400（状态门）")
  void trigger_rejected_throws() {
    PltProvisioningRequest rejected = buildPendingRequest();
    rejected.setStatus(Status.REJECTED);
    when(requestRepository.claimTriggered(
            eq(101L), eq(Status.TRIGGERED), eq(RequestType.CREATE_TENANT), any(), any()))
        .thenReturn(0);
    when(requestRepository.findById(101L)).thenReturn(Optional.of(rejected));

    BusinessException ex =
        assertThrows(BusinessException.class, () -> service.triggerBusinessProvisioning(101L));
    assertEquals(PlatformErrorCode.PROVISIONING_REQUEST_INVALID_STATUS, ex.getErrorCode());
    assertEquals(400, ex.getErrorCode().httpStatus());

    verify(requestRepository)
        .claimTriggered(
            eq(101L), eq(Status.TRIGGERED), eq(RequestType.CREATE_TENANT), any(), any());
    verify(requestRepository).findById(101L);
    verifyNoMoreInteractions(requestRepository);
  }

  @Test
  @DisplayName("triggerBusinessProvisioning 不存在 → 认领 0 行 → 重读无行 → PLT-5003 404")
  void trigger_notFound() {
    when(requestRepository.claimTriggered(
            eq(404L), eq(Status.TRIGGERED), eq(RequestType.CREATE_TENANT), any(), any()))
        .thenReturn(0);
    when(requestRepository.findById(404L)).thenReturn(Optional.empty());

    BusinessException ex =
        assertThrows(BusinessException.class, () -> service.triggerBusinessProvisioning(404L));
    assertEquals(PlatformErrorCode.PROVISIONING_REQUEST_NOT_FOUND, ex.getErrorCode());
    assertEquals(404, ex.getErrorCode().httpStatus());

    verify(requestRepository)
        .claimTriggered(
            eq(404L), eq(Status.TRIGGERED), eq(RequestType.CREATE_TENANT), any(), any());
    verify(requestRepository).findById(404L);
    verifyNoMoreInteractions(requestRepository);
  }

  @Test
  @DisplayName(
      "retryBusinessProvisioning：triggered 单 → 条件 UPDATE 翻回 in_progress + 同事务重发 tenant.provisioned")
  void retryFromTriggeredResetsAndRepublishes() {

    PltProvisioningRequest resetRow = buildPendingRequest();
    resetRow.setStatus(Status.IN_PROGRESS);
    when(requestRepository.resetTriggeredToInProgress(
            eq(101L), eq(Status.TRIGGERED), eq(Status.IN_PROGRESS), any()))
        .thenReturn(1);
    when(requestRepository.findById(101L)).thenReturn(Optional.of(resetRow));
    when(tenantRepository.findForUpdate("t1")).thenReturn(Optional.of(activeTenant("t1")));

    PltProvisioningRequest result = service.retryBusinessProvisioning(101L);

    assertEquals(Status.IN_PROGRESS, result.getStatus());
    verify(eventHub).publish(argThat(ev -> ev instanceof TenantProvisionedEvent));

    verify(requestRepository)
        .resetTriggeredToInProgress(eq(101L), eq(Status.TRIGGERED), eq(Status.IN_PROGRESS), any());
    verify(requestRepository).findById(101L);
    verifyNoMoreInteractions(requestRepository);
  }

  @Test
  @DisplayName(
      "retryBusinessProvisioning：重发事件载荷四字段（tenantCode/requestId/quotaDefaults/brandConfig）+ 租户发布窗口")
  void retryFromTriggered_publishesEventPayloadAndTenantWindow() {
    PltProvisioningRequest resetRow = buildPendingRequest();
    resetRow.setStatus(Status.IN_PROGRESS);
    when(requestRepository.resetTriggeredToInProgress(
            eq(101L), eq(Status.TRIGGERED), eq(Status.IN_PROGRESS), any()))
        .thenReturn(1);
    when(requestRepository.findById(101L)).thenReturn(Optional.of(resetRow));
    PltTenant tenant = activeTenant("t1");
    tenant.setBrandConfig(
        MAPPER.createObjectNode().put("logoUrl", "https://example.invalid/logo.png"));
    when(tenantRepository.findForUpdate("t1")).thenReturn(Optional.of(tenant));

    service.retryBusinessProvisioning(101L);

    ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
    verify(eventHub).publish(captor.capture());
    TenantProvisionedEvent event = (TenantProvisionedEvent) captor.getValue();
    assertEquals("t1", event.tenantCode());
    assertEquals(101L, event.requestId());
    assertEquals(IdentityProvisionWorkflow.DEFAULT_QUOTA_DEFAULTS, event.quotaDefaults());
    assertEquals(
        "https://example.invalid/logo.png",
        event.brandConfig().path("logoUrl").asText(),
        "brandConfig 应取 plt_tenant.brand_config（重试腿无申请单 payload 之外的品牌来源）");

    verify(tenantContext).setCurrentTenantCode("t1");
    verify(tenantContext).clear();
  }

  @Test
  @DisplayName(
      "retryBusinessProvisioning：非 triggered 单 → 条件 UPDATE 0 行 → 400 PLT-5004（只救卡死的 triggered 单）")
  void retryFromNonTriggeredRejected() {
    PltProvisioningRequest inProgress = buildPendingRequest();
    inProgress.setStatus(Status.IN_PROGRESS);
    when(requestRepository.resetTriggeredToInProgress(
            eq(101L), eq(Status.TRIGGERED), eq(Status.IN_PROGRESS), any()))
        .thenReturn(0);
    when(requestRepository.findById(101L)).thenReturn(Optional.of(inProgress));

    BusinessException ex =
        assertThrows(BusinessException.class, () -> service.retryBusinessProvisioning(101L));
    assertEquals(PlatformErrorCode.PROVISIONING_REQUEST_INVALID_STATUS, ex.getErrorCode());
    assertEquals(400, ex.getErrorCode().httpStatus());

    verifyNoInteractions(tenantRepository, eventHub);
    verify(requestRepository)
        .resetTriggeredToInProgress(eq(101L), eq(Status.TRIGGERED), eq(Status.IN_PROGRESS), any());
    verify(requestRepository).findById(101L);
    verifyNoMoreInteractions(requestRepository);
  }

  @Test
  @DisplayName(
      "retryBusinessProvisioning：FAILED 单 → 条件 UPDATE 0 行 → 400 PLT-5004（失败单归对账重开腿，不借本端点复活）")
  void retryFromFailedRejected() {

    PltProvisioningRequest failed = buildPendingRequest();
    failed.setStatus(Status.FAILED);
    when(requestRepository.resetTriggeredToInProgress(
            eq(101L), eq(Status.TRIGGERED), eq(Status.IN_PROGRESS), any()))
        .thenReturn(0);
    when(requestRepository.findById(101L)).thenReturn(Optional.of(failed));

    BusinessException ex =
        assertThrows(BusinessException.class, () -> service.retryBusinessProvisioning(101L));
    assertEquals(PlatformErrorCode.PROVISIONING_REQUEST_INVALID_STATUS, ex.getErrorCode());
    assertEquals(400, ex.getErrorCode().httpStatus());

    verifyNoInteractions(tenantRepository, eventHub);
    verify(requestRepository)
        .resetTriggeredToInProgress(eq(101L), eq(Status.TRIGGERED), eq(Status.IN_PROGRESS), any());
    verify(requestRepository).findById(101L);
    verifyNoMoreInteractions(requestRepository);
  }

  @Test
  @DisplayName(
      "retryBusinessProvisioning：并发双管理员重试 → 第二个 UPDATE 0 行、重读已 in_progress → 400 PLT-5004（只救一次）")
  void retry_concurrentDoubleRetry_secondRejected() {

    PltProvisioningRequest alreadyReset = buildPendingRequest();
    alreadyReset.setStatus(Status.IN_PROGRESS);
    when(requestRepository.resetTriggeredToInProgress(
            eq(101L), eq(Status.TRIGGERED), eq(Status.IN_PROGRESS), any()))
        .thenReturn(0);
    when(requestRepository.findById(101L)).thenReturn(Optional.of(alreadyReset));

    BusinessException ex =
        assertThrows(BusinessException.class, () -> service.retryBusinessProvisioning(101L));
    assertEquals(PlatformErrorCode.PROVISIONING_REQUEST_INVALID_STATUS, ex.getErrorCode());
    assertEquals(400, ex.getErrorCode().httpStatus());
    verifyNoInteractions(eventHub);
  }

  @Test
  @DisplayName("retryBusinessProvisioning 不存在 → 条件 UPDATE 0 行 → 重读无行 → PLT-5003 404")
  void retry_notFound() {
    when(requestRepository.resetTriggeredToInProgress(
            eq(404L), eq(Status.TRIGGERED), eq(Status.IN_PROGRESS), any()))
        .thenReturn(0);
    when(requestRepository.findById(404L)).thenReturn(Optional.empty());

    BusinessException ex =
        assertThrows(BusinessException.class, () -> service.retryBusinessProvisioning(404L));
    assertEquals(PlatformErrorCode.PROVISIONING_REQUEST_NOT_FOUND, ex.getErrorCode());
    assertEquals(404, ex.getErrorCode().httpStatus());
    verifyNoInteractions(eventHub);
  }

  @Test
  @DisplayName("retryBusinessProvisioning：租户行缺失 → 404 TENANT_NOT_FOUND（PLT-5038），reset 随整个事务回滚不留半态")
  void retry_tenantRowMissing_404() {
    PltProvisioningRequest resetRow = buildPendingRequest();
    resetRow.setStatus(Status.IN_PROGRESS);
    when(requestRepository.resetTriggeredToInProgress(
            eq(101L), eq(Status.TRIGGERED), eq(Status.IN_PROGRESS), any()))
        .thenReturn(1);
    when(requestRepository.findById(101L)).thenReturn(Optional.of(resetRow));
    when(tenantRepository.findForUpdate("t1")).thenReturn(Optional.empty());

    BusinessException ex =
        assertThrows(BusinessException.class, () -> service.retryBusinessProvisioning(101L));
    assertEquals(PlatformErrorCode.TENANT_NOT_FOUND, ex.getErrorCode());
    assertEquals(404, ex.getErrorCode().httpStatus());

    verifyNoInteractions(eventHub);
  }

  @Test
  @DisplayName(
      "retryBusinessProvisioning：租户非 active（注销在飞/已终态）→ 409 PLT-5039，不重发 tenant.provisioned 防反向复活资源")
  void retry_tenantNotActive_409() {

    PltProvisioningRequest resetRow = buildPendingRequest();
    resetRow.setStatus(Status.IN_PROGRESS);
    when(requestRepository.resetTriggeredToInProgress(
            eq(101L), eq(Status.TRIGGERED), eq(Status.IN_PROGRESS), any()))
        .thenReturn(1);
    when(requestRepository.findById(101L)).thenReturn(Optional.of(resetRow));
    PltTenant deprovisioning = activeTenant("t1");
    deprovisioning.setStatus("DEPROVISIONING");
    when(tenantRepository.findForUpdate("t1")).thenReturn(Optional.of(deprovisioning));

    BusinessException ex =
        assertThrows(BusinessException.class, () -> service.retryBusinessProvisioning(101L));
    assertEquals(PlatformErrorCode.TENANT_STATUS_INVALID, ex.getErrorCode());
    assertEquals(409, ex.getErrorCode().httpStatus());
    verifyNoInteractions(eventHub);
  }

  @Test
  @DisplayName(
      "retryBusinessProvisioning：重置撞开放单唯一索引 uk_plt_prov_req_open_tenant → ConflictException 409"
          + " PLT-5008（注销在飞的 delete_tenant IN_PROGRESS 单已占开放位）")
  void retry_resetHitsOpenRequestUniqueIndex_mapsToConflict() {

    when(requestRepository.resetTriggeredToInProgress(
            eq(101L), eq(Status.TRIGGERED), eq(Status.IN_PROGRESS), any()))
        .thenThrow(
            new DataIntegrityViolationException("duplicate key uk_plt_prov_req_open_tenant"));

    ConflictException ex =
        assertThrows(ConflictException.class, () -> service.retryBusinessProvisioning(101L));
    assertEquals(PlatformErrorCode.PROVISIONING_REQUEST_OPEN_EXISTS, ex.getErrorCode());
    assertEquals(409, ex.getErrorCode().httpStatus());

    verify(requestRepository)
        .resetTriggeredToInProgress(eq(101L), eq(Status.TRIGGERED), eq(Status.IN_PROGRESS), any());
    verifyNoMoreInteractions(requestRepository);
    verifyNoInteractions(tenantRepository, eventHub);
  }

  @Test
  @DisplayName(
      "retryBusinessProvisioning：重置撞其他约束名 → DataIntegrityViolationException 原样上抛（不重映射成 409）")
  void retry_resetHitsOtherConstraint_propagatesUnchanged() {

    DataIntegrityViolationException cause =
        new DataIntegrityViolationException("duplicate key uk_plt_prov_req_other_constraint");
    when(requestRepository.resetTriggeredToInProgress(
            eq(101L), eq(Status.TRIGGERED), eq(Status.IN_PROGRESS), any()))
        .thenThrow(cause);

    DataIntegrityViolationException ex =
        assertThrows(
            DataIntegrityViolationException.class, () -> service.retryBusinessProvisioning(101L));
    assertSame(cause, ex);
    verifyNoInteractions(tenantRepository, eventHub);
  }

  private PltProvisioningRequest buildPendingRequest() {
    PltProvisioningRequest req = new PltProvisioningRequest();
    req.setId(101L);
    req.setTenantCode("t1");

    req.setTenantName("Test Tenant");
    req.setRequestType(RequestType.CREATE_TENANT);
    req.setStatus(Status.PENDING);
    req.setRequestedByAdminId(7L);
    req.setPayload(MAPPER.valueToTree(Map.of()));
    return req;
  }

  private static PltTenant activeTenant(String code) {
    PltTenant tenant = new PltTenant();
    tenant.setId(7L);
    tenant.setCode(code);
    tenant.setName("Tenant " + code);
    tenant.setStatus("active");
    return tenant;
  }
}
