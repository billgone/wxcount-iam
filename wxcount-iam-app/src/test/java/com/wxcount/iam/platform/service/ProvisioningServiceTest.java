/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MIT
 */
package com.wxcount.iam.platform.service;

import com.wxcount.common.error.SystemErrorCode;
import com.wxcount.common.exception.BusinessException;
import com.wxcount.common.exception.ConflictException;
import com.wxcount.common.json.JacksonHelper;
import com.wxcount.hatchet.sdk.HatchetClient;
import com.wxcount.hatchet.sdk.TriggerBuilder;
import com.wxcount.iam.platform.dto.ProvisioningInput;
import com.wxcount.iam.platform.entity.PltProvisioningRequest;
import com.wxcount.iam.platform.entity.PltProvisioningRequest.RequestType;
import com.wxcount.iam.platform.entity.PltProvisioningRequest.Status;
import com.wxcount.iam.platform.error.PlatformErrorCode;
import com.wxcount.iam.platform.repository.PltProvisioningRequestRepository;
import com.wxcount.iam.platform.repository.PltTenantRepository;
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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ProvisioningServiceTest {

  private static final ObjectMapper MAPPER = JacksonHelper.DEFAULT.objectMapper();

  private PltProvisioningRequestRepository requestRepository;
  private PltTenantRepository tenantRepository;
  private ProvisioningTriggerGuardService triggerGuardService;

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
    triggerGuardService = mock(ProvisioningTriggerGuardService.class);

    when(triggerGuardService.claimBusinessTrigger(any())).thenReturn(true);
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
            triggerGuardService);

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
    verify(requestRepository, times(1)).save(any());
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
    verify(requestRepository, never()).save(any());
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
    verify(requestRepository, never()).save(any());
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
    verify(triggerBuilder, times(1)).withInput(any(ProvisioningInput.class));
    verify(triggerBuilder, times(1)).run();
  }

  @Test
  @DisplayName("approveProvisioningRequest 不存在 → PLT-5003 404")
  void approveProvisioningRequest_notFound() {
    when(requestRepository.findById(404L)).thenReturn(Optional.empty());

    BusinessException ex =
        assertThrows(BusinessException.class, () -> service.approveProvisioningRequest(404L, 9L));
    assertEquals(PlatformErrorCode.PROVISIONING_REQUEST_NOT_FOUND, ex.getErrorCode());
    verify(hatchetClient, never()).trigger(anyString());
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
    verify(hatchetClient, never()).trigger(anyString());
  }

  @Test
  @DisplayName("approveProvisioningRequest 四眼原则：审批人=申请人 → PLT-5035 403（账号体系统一 Task 5）")
  void approve_sameRequester_forbidden() {

    PltProvisioningRequest pending = buildPendingRequest();
    when(requestRepository.findById(101L)).thenReturn(Optional.of(pending));

    BusinessException ex =
        assertThrows(BusinessException.class, () -> service.approveProvisioningRequest(101L, 7L));
    assertEquals(PlatformErrorCode.APPROVER_SAME_AS_REQUESTER, ex.getErrorCode());

    verify(requestRepository, never()).save(any());
    verify(hatchetClient, never()).trigger(anyString());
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
    verify(requestRepository, times(1)).save(any());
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

    verify(hatchetClient, never()).trigger(anyString());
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

    verify(hatchetClient, never()).trigger(anyString());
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
  @DisplayName("updateProvisioningRequestStatus IN_PROGRESS：status + save")
  void updateStatus_inProgress() {
    PltProvisioningRequest req = buildPendingRequest();
    req.setStatus(Status.APPROVED);
    when(requestRepository.findById(101L)).thenReturn(Optional.of(req));
    when(requestRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

    PltProvisioningRequest updated =
        service.updateProvisioningRequestStatus(101L, Status.IN_PROGRESS, 1, null);

    assertEquals(Status.IN_PROGRESS, updated.getStatus());
    verify(requestRepository, times(1)).save(any());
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
    verify(requestRepository, never()).save(any());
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
    verify(requestRepository, never()).save(any());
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
  @DisplayName("findOpenRequestIdByTenantCode：有 open request（IN_PROGRESS）→ 返回 id")
  void findOpenRequestId_found() {
    PltProvisioningRequest open = new PltProvisioningRequest();
    open.setId(7L);
    open.setTenantCode("t1");
    open.setStatus(Status.IN_PROGRESS);
    when(requestRepository.findTopByTenantCodeAndStatusInOrderByIdDesc(
            "t1", List.of(Status.APPROVED, Status.IN_PROGRESS)))
        .thenReturn(Optional.of(open));

    Long id = service.findOpenRequestIdByTenantCode("t1");

    assertNotNull(id);
  }

  @Test
  @DisplayName("findOpenRequestIdByTenantCode：无 open request（终态重放）→ null")
  void findOpenRequestId_absent_returnsNull() {
    when(requestRepository.findTopByTenantCodeAndStatusInOrderByIdDesc(
            "ghost", List.of(Status.APPROVED, Status.IN_PROGRESS)))
        .thenReturn(Optional.empty());

    assertEquals(null, service.findOpenRequestIdByTenantCode("ghost"));
    verify(hatchetClient, never()).trigger(anyString());
  }

  @Test
  @DisplayName("triggerBusinessWorkflow：client 可用 → 认领后触发业务段 workflow 并返回 runId")
  void triggerBusinessWorkflow_triggers() {
    service.triggerBusinessWorkflow(
        new com.wxcount.iam.platform.dto.BusinessProvisionInput(
            "t1", 7L, Map.of("max_users", "50")));

    verify(triggerGuardService).claimBusinessTrigger(7L);
    verify(hatchetClient).trigger(ProvisioningService.BUSINESS_PROVISION_WORKFLOW_NAME);
    verify(triggerBuilder).withInput(any());
    verify(triggerBuilder).run();

    verify(triggerGuardService, never()).releaseBusinessTriggerClaim(any());
  }

  @Test
  @DisplayName("triggerBusinessWorkflow：认领失败（已认领/进度已推进）→ 跳过触发（M1-P7 review I4 防双触发）")
  void triggerBusinessWorkflow_claimDenied_skips() {
    when(triggerGuardService.claimBusinessTrigger(7L)).thenReturn(false);

    service.triggerBusinessWorkflow(
        new com.wxcount.iam.platform.dto.BusinessProvisionInput("t1", 7L, Map.of()));

    verify(hatchetClient, never()).trigger(anyString());
    verify(triggerGuardService, never()).releaseBusinessTriggerClaim(any());
  }

  @Test
  @SuppressWarnings("unchecked")
  @DisplayName("triggerBusinessWorkflow：client 缺失 → 释放认领 + warn 跳过（不炸 handler）")
  void triggerBusinessWorkflow_clientMissing_skips() {
    ObjectProvider<HatchetClient> emptyProvider = mock(ObjectProvider.class);
    when(emptyProvider.getIfAvailable()).thenReturn(null);
    ProvisioningService noClientService =
        new ProvisioningService(
            requestRepository,
            tenantRepository,
            emptyProvider,
            JacksonHelper.DEFAULT,
            triggerGuardService);

    noClientService.triggerBusinessWorkflow(
        new com.wxcount.iam.platform.dto.BusinessProvisionInput("t1", 7L, Map.of()));

    verify(hatchetClient, never()).trigger(anyString());
    verify(triggerGuardService).releaseBusinessTriggerClaim(7L);
  }

  @Test
  @DisplayName("triggerBusinessWorkflow：engine 触发失败 → 释放认领 + 异常上抛（对账任务下轮重试）")
  void triggerBusinessWorkflow_triggerFails_rethrows() {
    when(hatchetClient.trigger(anyString())).thenThrow(new RuntimeException("engine unreachable"));

    assertThrows(
        RuntimeException.class,
        () ->
            service.triggerBusinessWorkflow(
                new com.wxcount.iam.platform.dto.BusinessProvisionInput("t1", 7L, Map.of())));
    verify(triggerGuardService).releaseBusinessTriggerClaim(7L);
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
}
