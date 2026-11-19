/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.service;

import com.wxcount.common.exception.BusinessException;
import com.wxcount.common.exception.ConflictException;
import com.wxcount.common.exception.NotFoundException;
import com.wxcount.common.json.JacksonHelper;
import com.wxcount.framework.event.hub.EventHub;
import com.wxcount.framework.tenant.TenantContext;
import com.wxcount.iam.platform.entity.PltProvisioningRequest;
import com.wxcount.iam.platform.entity.PltProvisioningRequest.RequestType;
import com.wxcount.iam.platform.entity.PltProvisioningRequest.Status;
import com.wxcount.iam.platform.entity.PltTenant;
import com.wxcount.iam.platform.error.PlatformErrorCode;
import com.wxcount.iam.platform.event.TenantDeletedEvent;
import com.wxcount.iam.platform.event.TenantDisabledEvent;
import com.wxcount.iam.platform.repository.PltProvisioningRequestRepository;
import com.wxcount.iam.platform.repository.PltTenantRepository;
import com.wxcount.iam.platform.seed.IamBuiltinDataSeeder;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.dao.DataIntegrityViolationException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

class TenantDeprovisionServiceTest {

  private PltTenantRepository tenantRepository;
  private PltProvisioningRequestRepository requestRepository;
  private IamBuiltinDataSeeder iamBuiltinDataSeeder;
  private EventHub eventHub;
  private TenantContext tenantContext;

  private TenantDeprovisionService service;

  @BeforeEach
  void setUp() {
    tenantRepository = mock(PltTenantRepository.class);
    requestRepository = mock(PltProvisioningRequestRepository.class);
    iamBuiltinDataSeeder = mock(IamBuiltinDataSeeder.class);
    eventHub = mock(EventHub.class);
    tenantContext = mock(TenantContext.class);
    service =
        new TenantDeprovisionService(
            tenantRepository,
            requestRepository,
            iamBuiltinDataSeeder,
            eventHub,
            tenantContext,
            JacksonHelper.DEFAULT);
  }

  private static PltTenant tenant(String code, String status) {
    PltTenant tenant = new PltTenant();
    tenant.setId(7L);
    tenant.setCode(code);
    tenant.setName("租户" + code);
    tenant.setStatus(status);
    return tenant;
  }

  private static PltProvisioningRequest deleteRequest(Long id, String tenantCode, Status status) {
    PltProvisioningRequest request = new PltProvisioningRequest();
    request.setId(id);
    request.setTenantCode(tenantCode);
    request.setTenantName("租户" + tenantCode);
    request.setRequestType(RequestType.DELETE_TENANT);
    request.setStatus(status);
    return request;
  }

  private void stubSaveAssignsId(long id) {
    when(requestRepository.save(any()))
        .thenAnswer(
            inv -> {
              PltProvisioningRequest request = inv.getArgument(0);
              if (request.getId() == null) {
                request.setId(id);
              }
              return request;
            });
  }

  private static Object capturedEvent(EventHub eventHub) {
    ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
    verify(eventHub).publish(captor.capture());
    return captor.getValue();
  }

  @Test
  @DisplayName("deprovision 活跃租户：状态翻 DEPROVISIONING + 建 DELETE_TENANT 申请单 + 发布 tenant.deleted")
  void deprovision_activeTenant_publishesEventAndMarksStatus() {
    PltTenant active = tenant("t1", "active");
    when(tenantRepository.findByCode("t1")).thenReturn(Optional.of(active));
    when(requestRepository.existsByTenantCodeAndStatusIn(anyString(), any())).thenReturn(false);
    stubSaveAssignsId(42L);

    PltProvisioningRequest request = service.deprovision("t1", 9L);

    assertEquals(RequestType.DELETE_TENANT, request.getRequestType());
    assertEquals(Status.IN_PROGRESS, request.getStatus());
    assertEquals("t1", request.getTenantCode());
    assertEquals(9L, request.getRequestedByAdminId());

    assertEquals("DEPROVISIONING", active.getStatus());
    verify(tenantRepository).save(active);

    Object event = capturedEvent(eventHub);
    assertEquals(TenantDeletedEvent.class, event.getClass());
    TenantDeletedEvent deleted = (TenantDeletedEvent) event;
    assertEquals("t1", deleted.tenantCode());
    assertEquals(42L, deleted.deprovisionRequestId());

    verify(tenantContext).setCurrentTenantCode("t1");
  }

  @Test
  @DisplayName("deprovision 非活跃租户：409 TENANT_STATUS_INVALID，零写入零发布")
  void deprovision_nonActive_409() {
    when(tenantRepository.findByCode("t1")).thenReturn(Optional.of(tenant("t1", "suspended")));

    BusinessException ex =
        assertThrows(BusinessException.class, () -> service.deprovision("t1", 9L));
    assertEquals(PlatformErrorCode.TENANT_STATUS_INVALID, ex.getErrorCode());

    verify(tenantRepository).findByCode("t1");
    verifyNoMoreInteractions(tenantRepository);
    verifyNoInteractions(requestRepository, eventHub);
  }

  @Test
  @DisplayName("deprovision 租户不存在：404 TENANT_NOT_FOUND")
  void deprovision_tenantNotFound_404() {
    when(tenantRepository.findByCode("nope")).thenReturn(Optional.empty());

    NotFoundException ex =
        assertThrows(NotFoundException.class, () -> service.deprovision("nope", 9L));
    assertEquals(PlatformErrorCode.TENANT_NOT_FOUND, ex.getErrorCode());

    verifyNoInteractions(requestRepository, eventHub);
  }

  @Test
  @DisplayName("deprovision 有开放申请单：409 PROVISIONING_REQUEST_OPEN_EXISTS（含并发撞唯一索引兜底）")
  void deprovision_openRequest_409() {
    when(tenantRepository.findByCode("t1")).thenReturn(Optional.of(tenant("t1", "active")));
    when(requestRepository.existsByTenantCodeAndStatusIn(anyString(), any())).thenReturn(true);

    BusinessException ex =
        assertThrows(BusinessException.class, () -> service.deprovision("t1", 9L));
    assertEquals(PlatformErrorCode.PROVISIONING_REQUEST_OPEN_EXISTS, ex.getErrorCode());

    verify(requestRepository).existsByTenantCodeAndStatusIn(eq("t1"), any());

    when(requestRepository.existsByTenantCodeAndStatusIn(anyString(), any())).thenReturn(false);
    when(requestRepository.save(any()))
        .thenThrow(new DataIntegrityViolationException("uk_plt_prov_req_open_tenant"));
    assertThrows(ConflictException.class, () -> service.deprovision("t1", 9L));

    verify(requestRepository, times(2)).existsByTenantCodeAndStatusIn(eq("t1"), any());
    ArgumentCaptor<PltProvisioningRequest> toctouCaptor =
        ArgumentCaptor.forClass(PltProvisioningRequest.class);
    verify(requestRepository).save(toctouCaptor.capture());
    assertEquals("t1", toctouCaptor.getValue().getTenantCode());
    verifyNoMoreInteractions(requestRepository);
    verifyNoInteractions(eventHub);
  }

  @Test
  @DisplayName("deprovision 建单撞其他约束名 DIV：原样上抛不吞（no fallback，仅 uk_plt_prov_req_open_tenant 映射 409）")
  void deprovision_otherConstraintDiv_rethrown() {
    when(tenantRepository.findByCode("t1")).thenReturn(Optional.of(tenant("t1", "active")));
    when(requestRepository.existsByTenantCodeAndStatusIn(anyString(), any())).thenReturn(false);
    DataIntegrityViolationException div =
        new DataIntegrityViolationException(
            "duplicate key value violates unique constraint uk_some_other_constraint");
    when(requestRepository.save(any())).thenThrow(div);

    DataIntegrityViolationException ex =
        assertThrows(DataIntegrityViolationException.class, () -> service.deprovision("t1", 9L));
    assertSame(div, ex);

    verify(tenantRepository).findByCode("t1");
    verifyNoMoreInteractions(tenantRepository);
    verifyNoInteractions(eventHub);
  }

  @Test
  @DisplayName("reportDone：删身份数据 + 租户终态 DEPROVISIONED + 申请单 COMPLETED")
  void reportDone_clearsIdentityAndMarksDeprovisioned() {
    PltTenant deprovisioning = tenant("t1", "DEPROVISIONING");
    when(requestRepository.findById(42L))
        .thenReturn(Optional.of(deleteRequest(42L, "t1", Status.IN_PROGRESS)));
    when(tenantRepository.findByCode("t1")).thenReturn(Optional.of(deprovisioning));

    service.reportDone(42L, "tangka", "cleanup finished");

    verify(iamBuiltinDataSeeder).delete("t1");

    assertEquals("DEPROVISIONED", deprovisioning.getStatus());
    verify(tenantRepository).save(deprovisioning);

    ArgumentCaptor<PltProvisioningRequest> captor =
        ArgumentCaptor.forClass(PltProvisioningRequest.class);
    verify(requestRepository).save(captor.capture());
    assertEquals(Status.COMPLETED, captor.getValue().getStatus());
    assertNotNull(captor.getValue().getProcessedAt());

    verifyNoInteractions(eventHub);
  }

  @Test
  @DisplayName("reportFailed：保持 DEPROVISIONING + 失败详情落 error_message，不删身份数据")
  void reportFailed_keepsDeprovisioning() {
    PltTenant deprovisioning = tenant("t1", "DEPROVISIONING");
    when(requestRepository.findById(42L))
        .thenReturn(Optional.of(deleteRequest(42L, "t1", Status.IN_PROGRESS)));

    service.reportFailed(42L, "tangka", "pg schema drop failed");

    verifyNoInteractions(iamBuiltinDataSeeder);

    assertEquals("DEPROVISIONING", deprovisioning.getStatus());
    verifyNoInteractions(tenantRepository);

    ArgumentCaptor<PltProvisioningRequest> captor =
        ArgumentCaptor.forClass(PltProvisioningRequest.class);
    verify(requestRepository).save(captor.capture());
    assertEquals(Status.IN_PROGRESS, captor.getValue().getStatus());
    assertEquals("pg schema drop failed", captor.getValue().getErrorMessage());
  }

  @Test
  @DisplayName("reportDone 申请单不存在：404 DEPROVISION_REQUEST_NOT_FOUND")
  void report_unknownRequest_404() {
    when(requestRepository.findById(99L)).thenReturn(Optional.empty());

    NotFoundException ex =
        assertThrows(NotFoundException.class, () -> service.reportDone(99L, "tangka", null));
    assertEquals(PlatformErrorCode.DEPROVISION_REQUEST_NOT_FOUND, ex.getErrorCode());

    verifyNoInteractions(iamBuiltinDataSeeder);
  }

  @Test
  @DisplayName("reportDone 非注销申请单（CREATE_TENANT）：400 DEPROVISION_REPORT_INVALID")
  void report_wrongRequestType_400() {
    PltProvisioningRequest create = deleteRequest(42L, "t1", Status.IN_PROGRESS);
    create.setRequestType(RequestType.CREATE_TENANT);
    when(requestRepository.findById(42L)).thenReturn(Optional.of(create));

    BusinessException ex =
        assertThrows(BusinessException.class, () -> service.reportDone(42L, "tangka", null));
    assertEquals(PlatformErrorCode.DEPROVISION_REPORT_INVALID, ex.getErrorCode());

    verifyNoInteractions(iamBuiltinDataSeeder);
  }

  @Test
  @DisplayName("reportDone 终态申请单重复回报：幂等跳过（at-least-once 投递语义），不重复删身份数据")
  void reportDone_alreadyCompleted_idempotentSkip() {
    when(requestRepository.findById(42L))
        .thenReturn(Optional.of(deleteRequest(42L, "t1", Status.COMPLETED)));

    service.reportDone(42L, "tangka", null);

    verifyNoInteractions(iamBuiltinDataSeeder, tenantRepository);
    verify(requestRepository).findById(42L);
    verifyNoMoreInteractions(requestRepository);
  }

  @Test
  @DisplayName("disable：状态翻 suspended + 发布 tenant.disabled")
  void disable_publishesDisabledEvent() {
    PltTenant active = tenant("t1", "active");
    when(tenantRepository.findByCode("t1")).thenReturn(Optional.of(active));

    service.disable("t1", 9L);

    assertEquals("suspended", active.getStatus());
    verify(tenantRepository).save(active);
    Object event = capturedEvent(eventHub);
    assertEquals(TenantDisabledEvent.class, event.getClass());
    assertEquals("t1", ((TenantDisabledEvent) event).tenantCode());
  }

  @Test
  @DisplayName("disable 已停用租户：幂等跳过，不重复发布 tenant.disabled")
  void disable_alreadySuspended_idempotentNoEvent() {
    when(tenantRepository.findByCode("t1")).thenReturn(Optional.of(tenant("t1", "suspended")));

    service.disable("t1", 9L);

    verify(tenantRepository).findByCode("t1");
    verifyNoMoreInteractions(tenantRepository);
    verifyNoInteractions(eventHub);
  }

  @Test
  @DisplayName("disable 注销中租户：409 TENANT_STATUS_INVALID（生命周期单向，不停用半注销租户）")
  void disable_deprovisioning_409() {
    when(tenantRepository.findByCode("t1")).thenReturn(Optional.of(tenant("t1", "DEPROVISIONING")));

    BusinessException ex = assertThrows(BusinessException.class, () -> service.disable("t1", 9L));
    assertEquals(PlatformErrorCode.TENANT_STATUS_INVALID, ex.getErrorCode());

    verifyNoInteractions(eventHub);
  }

  @Test
  @DisplayName("enable：状态翻 active，不发事件（恢复由路由 reload/缓存回源自然生效）")
  void enable_noEvent() {
    PltTenant suspended = tenant("t1", "suspended");
    when(tenantRepository.findByCode("t1")).thenReturn(Optional.of(suspended));

    service.enable("t1");

    assertEquals("active", suspended.getStatus());
    verify(tenantRepository).save(suspended);

    verifyNoInteractions(eventHub);
  }

  @Test
  @DisplayName("enable 已终态注销租户：409 TENANT_STATUS_INVALID（身份数据已删，重新开通走新申请单）")
  void enable_deprovisioned_409() {
    when(tenantRepository.findByCode("t1")).thenReturn(Optional.of(tenant("t1", "DEPROVISIONED")));

    BusinessException ex = assertThrows(BusinessException.class, () -> service.enable("t1"));
    assertEquals(PlatformErrorCode.TENANT_STATUS_INVALID, ex.getErrorCode());
  }

  @Test
  @DisplayName("enable/disable 租户不存在：404 TENANT_NOT_FOUND")
  void enableDisable_tenantNotFound_404() {
    when(tenantRepository.findByCode("nope")).thenReturn(Optional.empty());
    assertEquals(
        PlatformErrorCode.TENANT_NOT_FOUND,
        assertThrows(NotFoundException.class, () -> service.enable("nope")).getErrorCode());
    assertEquals(
        PlatformErrorCode.TENANT_NOT_FOUND,
        assertThrows(NotFoundException.class, () -> service.disable("nope", 9L)).getErrorCode());
  }

  @Test
  @DisplayName("对账：DEPROVISIONING 超时报未收齐 → 重发 tenant.deleted + warn（updated_at 刷新防每轮重发）")
  void reconcile_stuckDeprovisioning_republishesEvent() {
    PltTenant stuck = tenant("t1", "DEPROVISIONING");
    stuck.setUpdatedAt(OffsetDateTime.now().minus(Duration.ofMinutes(45)));
    when(tenantRepository.findByStatus("DEPROVISIONING")).thenReturn(List.of(stuck));
    when(requestRepository.findByTenantCode("t1"))
        .thenReturn(List.of(deleteRequest(42L, "t1", Status.IN_PROGRESS)));

    int republished = service.reconcileStuckDeprovisioning(Duration.ofMinutes(30));

    assertEquals(1, republished);
    Object event = capturedEvent(eventHub);
    TenantDeletedEvent deleted = (TenantDeletedEvent) event;
    assertEquals("t1", deleted.tenantCode());
    assertEquals(42L, deleted.deprovisionRequestId());

    verify(tenantRepository).save(stuck);
  }

  @Test
  @DisplayName("对账：未超时（updated_at 新鲜）→ 不重发，给 tangka 正常清理留窗口")
  void reconcile_freshDeprovisioning_skipped() {
    PltTenant fresh = tenant("t1", "DEPROVISIONING");
    fresh.setUpdatedAt(OffsetDateTime.now().minus(Duration.ofMinutes(5)));
    when(tenantRepository.findByStatus("DEPROVISIONING")).thenReturn(List.of(fresh));

    int republished = service.reconcileStuckDeprovisioning(Duration.ofMinutes(30));

    assertEquals(0, republished);

    verifyNoInteractions(eventHub);
    verify(tenantRepository).findByStatus("DEPROVISIONING");
    verifyNoMoreInteractions(tenantRepository);
  }

  @Test
  @DisplayName("对账：DEPROVISIONING 租户无开放注销申请单（数据不一致）→ warn 跳过，不重发")
  void reconcile_missingOpenRequest_warnAndSkip() {
    PltTenant stuck = tenant("t1", "DEPROVISIONING");
    stuck.setUpdatedAt(OffsetDateTime.now().minus(Duration.ofMinutes(45)));
    when(tenantRepository.findByStatus("DEPROVISIONING")).thenReturn(List.of(stuck));
    when(requestRepository.findByTenantCode("t1")).thenReturn(List.of());

    int republished = service.reconcileStuckDeprovisioning(Duration.ofMinutes(30));

    assertEquals(0, republished);

    verifyNoInteractions(eventHub);
    verify(tenantRepository).findByStatus("DEPROVISIONING");
    verifyNoMoreInteractions(tenantRepository);
  }

  @Test
  @DisplayName("对账逐租户隔离：首行 publish 抛错不阻断次行——次行仍重发+刷新 updated_at，失败行不刷新（下轮重试）")
  void reconcile_publishFailureOnOneTenant_doesNotBlockOthers() {
    PltTenant failing = tenant("t1", "DEPROVISIONING");
    failing.setUpdatedAt(OffsetDateTime.now().minus(Duration.ofMinutes(45)));
    PltTenant healthy = tenant("t2", "DEPROVISIONING");
    healthy.setUpdatedAt(OffsetDateTime.now().minus(Duration.ofMinutes(45)));
    when(tenantRepository.findByStatus("DEPROVISIONING")).thenReturn(List.of(failing, healthy));
    when(requestRepository.findByTenantCode("t1"))
        .thenReturn(List.of(deleteRequest(41L, "t1", Status.IN_PROGRESS)));
    when(requestRepository.findByTenantCode("t2"))
        .thenReturn(List.of(deleteRequest(42L, "t2", Status.IN_PROGRESS)));

    doThrow(new IllegalStateException("mq broker down")).doNothing().when(eventHub).publish(any());

    int republished = service.reconcileStuckDeprovisioning(Duration.ofMinutes(30));

    assertEquals(1, republished);
    ArgumentCaptor<Object> events = ArgumentCaptor.forClass(Object.class);
    verify(eventHub, times(2)).publish(events.capture());
    TenantDeletedEvent healthyEvent = (TenantDeletedEvent) events.getAllValues().get(1);
    assertEquals("t2", healthyEvent.tenantCode());
    assertEquals(42L, healthyEvent.deprovisionRequestId());

    verify(tenantRepository, never()).save(failing);
    verify(tenantRepository).save(healthy);
  }

  @Test
  @DisplayName("reportDone 后租户行缺失（不一致）：404 TENANT_NOT_FOUND，身份数据不删")
  void reportDone_tenantRowMissing_404() {
    when(requestRepository.findById(42L))
        .thenReturn(Optional.of(deleteRequest(42L, "t1", Status.IN_PROGRESS)));
    when(tenantRepository.findByCode("t1")).thenReturn(Optional.empty());

    NotFoundException ex =
        assertThrows(NotFoundException.class, () -> service.reportDone(42L, "tangka", null));
    assertEquals(PlatformErrorCode.TENANT_NOT_FOUND, ex.getErrorCode());

    verifyNoInteractions(iamBuiltinDataSeeder);
  }
}
