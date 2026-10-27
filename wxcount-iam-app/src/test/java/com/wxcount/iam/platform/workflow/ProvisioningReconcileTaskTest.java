/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MIT
 */
package com.wxcount.iam.platform.workflow;

import com.wxcount.common.json.JacksonHelper;
import com.wxcount.framework.event.hub.EventHub;
import com.wxcount.framework.tenant.TenantContext;
import com.wxcount.iam.platform.entity.PltProvisioningRequest;
import com.wxcount.iam.platform.entity.PltProvisioningRequest.RequestType;
import com.wxcount.iam.platform.entity.PltProvisioningRequest.Status;
import com.wxcount.iam.platform.entity.PltTenant;
import com.wxcount.iam.platform.event.TenantProvisionedEvent;
import com.wxcount.iam.platform.repository.PltProvisioningRequestRepository;
import com.wxcount.iam.platform.repository.PltTenantRepository;
import com.wxcount.iam.platform.service.TenantDeprovisionService;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ProvisioningReconcileTaskTest {

  private static final ObjectMapper MAPPER = JacksonHelper.DEFAULT.objectMapper();

  private static final Duration REPUBLISH_TIMEOUT = Duration.ofMinutes(30);

  private TenantDeprovisionService deprovisionService;
  private PltProvisioningRequestRepository requestRepository;
  private PltTenantRepository tenantRepository;
  private EventHub eventHub;
  private TenantContext tenantContext;

  private ProvisioningReconcileTask task;

  @BeforeEach
  void setUp() {
    deprovisionService = mock(TenantDeprovisionService.class);
    requestRepository = mock(PltProvisioningRequestRepository.class);
    tenantRepository = mock(PltTenantRepository.class);
    eventHub = mock(EventHub.class);
    tenantContext = mock(TenantContext.class);
    task =
        new ProvisioningReconcileTask(
            deprovisionService,
            Duration.ofMinutes(30),
            requestRepository,
            tenantRepository,
            eventHub,
            tenantContext,
            JacksonHelper.DEFAULT,
            REPUBLISH_TIMEOUT);
  }

  @Test
  @DisplayName(
      "卡死单（IN_PROGRESS + currentStep=3 + updated_at 超时）→ 重发 tenant.provisioned：载荷同 Step 3 发布点 + 节流 setUpdatedAt + republishCount=1")
  void reconcileStuckProvisioning_stuckRequest_republishesEventAndThrottles() {
    PltProvisioningRequest request = stuckRequest(42L, "t1", 3, 0);
    PltTenant tenant = tenant("t1");
    tenant.setBrandConfig(
        MAPPER.createObjectNode().put("logoUrl", "https://example.invalid/logo.png"));
    stubStuckScan(List.of(request));
    when(tenantRepository.findByCode("t1")).thenReturn(Optional.of(tenant));

    int republished = task.reconcileStuckProvisioning(REPUBLISH_TIMEOUT);

    assertEquals(1, republished);

    verify(requestRepository)
        .findByStatusAndRequestType(Status.IN_PROGRESS, RequestType.CREATE_TENANT);

    ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
    verify(eventHub).publish(captor.capture());
    TenantProvisionedEvent event = (TenantProvisionedEvent) captor.getValue();
    assertEquals("t1", event.tenantCode());
    assertEquals(42L, event.requestId());
    assertEquals(IdentityProvisionWorkflow.DEFAULT_QUOTA_DEFAULTS, event.quotaDefaults());
    assertEquals(
        "https://example.invalid/logo.png",
        event.brandConfig().path("logoUrl").asText(),
        "brandConfig 应取 plt_tenant.brand_config（重发腿无申请单 payload 之外的品牌来源）");

    verify(tenantContext).setCurrentTenantCode("t1");
    verify(tenantContext).clear();

    ArgumentCaptor<PltProvisioningRequest> saved =
        ArgumentCaptor.forClass(PltProvisioningRequest.class);
    verify(requestRepository).save(saved.capture());
    assertEquals(
        1,
        saved.getValue().getPayload().path("republishCount").asInt(),
        "payload 应记 republishCount（持续失败可观测——第几次重发）");
    assertEquals(
        OffsetDateTime.now().getMinute(),
        saved.getValue().getUpdatedAt().getMinute(),
        "updated_at 应被刷新为当前时刻（节流下一轮）");
  }

  @Test
  @DisplayName("节流实证：同一实体第二轮扫描（updated_at 已刷新）→ 不再重发（每个超时窗最多一次）")
  void reconcileStuckProvisioning_secondScan_doesNotRepublishAgain() {
    PltProvisioningRequest request = stuckRequest(42L, "t1", 3, 0);
    PltTenant tenant = tenant("t1");
    stubStuckScan(List.of(request));
    when(tenantRepository.findByCode("t1")).thenReturn(Optional.of(tenant));

    assertEquals(1, task.reconcileStuckProvisioning(REPUBLISH_TIMEOUT));

    assertEquals(0, task.reconcileStuckProvisioning(REPUBLISH_TIMEOUT));
    verify(eventHub, times(1)).publish(any());
    verify(requestRepository, times(1)).save(any());
  }

  @Test
  @DisplayName("既有 republishCount 递增：payload 已记 3 次 → 重发后记 4（不清零、不替换 payload 其余键）")
  void reconcileStuckProvisioning_existingRepublishCount_increments() {
    PltProvisioningRequest request = stuckRequest(42L, "t1", 3, 3);
    ((ObjectNode) request.getPayload())
        .set("brandConfig", MAPPER.createObjectNode().put("logoUrl", "keep-me"));
    PltTenant tenant = tenant("t1");
    stubStuckScan(List.of(request));
    when(tenantRepository.findByCode("t1")).thenReturn(Optional.of(tenant));

    assertEquals(1, task.reconcileStuckProvisioning(REPUBLISH_TIMEOUT));

    ArgumentCaptor<PltProvisioningRequest> saved =
        ArgumentCaptor.forClass(PltProvisioningRequest.class);
    verify(requestRepository).save(saved.capture());
    assertEquals(4, saved.getValue().getPayload().path("republishCount").asInt());
    assertEquals(
        "keep-me",
        saved.getValue().getPayload().path("brandConfig").path("logoUrl").asText(),
        "republishCount 写入不得冲掉 payload 既有键（brandConfig/currentStep）");
  }

  @Test
  @DisplayName("非卡死步（currentStep≠3 / payload 无步）→ 不重发（身份段未完成的单归 workflow 引擎，不归对账腿）")
  void reconcileStuckProvisioning_notAtStep3_doesNotRepublish() {
    PltProvisioningRequest step2 = stuckRequest(42L, "t1", 2, 0);
    PltProvisioningRequest noStep = stuckRequest(43L, "t1", null, 0);
    stubStuckScan(List.of(step2, noStep));

    assertEquals(0, task.reconcileStuckProvisioning(REPUBLISH_TIMEOUT));
    verify(eventHub, never()).publish(any());
    verify(requestRepository, never()).save(any());
  }

  @Test
  @DisplayName("未超时（updated_at 新鲜）→ 不重发（业务段在正常回报推进中的单不是卡死单）")
  void reconcileStuckProvisioning_notTimedOut_doesNotRepublish() {
    PltProvisioningRequest fresh = stuckRequest(42L, "t1", 3, 0);
    fresh.setUpdatedAt(OffsetDateTime.now().minusMinutes(5));
    stubStuckScan(List.of(fresh));

    assertEquals(0, task.reconcileStuckProvisioning(REPUBLISH_TIMEOUT));
    verify(eventHub, never()).publish(any());
    verify(requestRepository, never()).save(any());
  }

  @Test
  @DisplayName("租户行缺失（数据不一致）→ warn 跳过不重发（无 plt_tenant 取不到 brandConfig，载荷不完整）")
  void reconcileStuckProvisioning_tenantRowMissing_skipsWithWarn() {
    PltProvisioningRequest request = stuckRequest(42L, "t1", 3, 0);
    stubStuckScan(List.of(request));
    when(tenantRepository.findByCode("t1")).thenReturn(Optional.empty());

    assertEquals(0, task.reconcileStuckProvisioning(REPUBLISH_TIMEOUT));
    verify(eventHub, never()).publish(any());
    verify(requestRepository, never()).save(any());
  }

  @Test
  @DisplayName("租户已注销（非 active）→ 历史开通卡死单不重发，防反向复活业务资源")
  void reconcileStuckProvisioning_nonActiveTenant_skipsRepublish() {
    PltProvisioningRequest request = stuckRequest(42L, "t1", 3, 0);
    PltTenant tenant = tenant("t1");
    tenant.setStatus("DEPROVISIONED");
    stubStuckScan(List.of(request));
    when(tenantRepository.findByCode("t1")).thenReturn(Optional.of(tenant));

    assertEquals(0, task.reconcileStuckProvisioning(REPUBLISH_TIMEOUT));
    verify(eventHub, never()).publish(any());
    verify(requestRepository, never()).save(any());
  }

  @Test
  @DisplayName("单行失败不阻断其余行：第一行租户缺失跳过、第二行照常重发")
  void reconcileStuckProvisioning_rowFailure_doesNotBlockOtherRows() {
    PltProvisioningRequest missingTenant = stuckRequest(42L, "t1", 3, 0);
    PltProvisioningRequest healthy = stuckRequest(43L, "t2", 3, 0);
    PltTenant tenant = tenant("t2");
    stubStuckScan(List.of(missingTenant, healthy));
    when(tenantRepository.findByCode("t1")).thenReturn(Optional.empty());
    when(tenantRepository.findByCode("t2")).thenReturn(Optional.of(tenant));

    assertEquals(1, task.reconcileStuckProvisioning(REPUBLISH_TIMEOUT));
    verify(eventHub, times(1)).publish(any());
  }

  @Test
  @DisplayName("调度壳兜底：单轮扫描抛 RuntimeException → 不上抛（下轮自然重试），留痕由 warn 日志承担")
  void reconcileStuckProvisioning_scheduledShell_swallowsScanFailure() {
    when(requestRepository.findByStatusAndRequestType(
            Status.IN_PROGRESS, RequestType.CREATE_TENANT))
        .thenThrow(new IllegalStateException("db down"));

    task.reconcileStuckProvisioning();

    verify(eventHub, never()).publish(any());
  }

  private void stubStuckScan(List<PltProvisioningRequest> stuck) {
    when(requestRepository.findByStatusAndRequestType(
            Status.IN_PROGRESS, RequestType.CREATE_TENANT))
        .thenReturn(stuck);
  }

  private static PltProvisioningRequest stuckRequest(
      long id, String tenantCode, Integer currentStep, int republishCount) {
    PltProvisioningRequest request = new PltProvisioningRequest();
    request.setId(id);
    request.setTenantCode(tenantCode);
    request.setTenantName("租户" + tenantCode);
    request.setRequestType(RequestType.CREATE_TENANT);
    request.setStatus(Status.IN_PROGRESS);
    ObjectNode payload = MAPPER.createObjectNode();
    if (currentStep != null) {
      payload.put("currentStep", currentStep);
    }
    if (republishCount > 0) {
      payload.put("republishCount", republishCount);
    }
    request.setPayload(payload);
    request.setUpdatedAt(OffsetDateTime.now().minusMinutes(45));
    return request;
  }

  private static PltTenant tenant(String code) {
    PltTenant tenant = new PltTenant();
    tenant.setId(7L);
    tenant.setCode(code);
    tenant.setName("租户" + code);
    tenant.setStatus("active");
    return tenant;
  }
}
