/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MIT
 */
package com.wxcount.iam.platform.workflow;

import com.wxcount.framework.event.hub.EventHub;
import com.wxcount.hatchet.sdk.Action;
import com.wxcount.hatchet.sdk.PojoStructMapper;
import com.wxcount.hatchet.sdk.StepContext;
import com.wxcount.iam.platform.dto.ProvisionStepOutput;
import com.wxcount.iam.platform.dto.ProvisioningInput;
import com.wxcount.iam.platform.entity.PltProvisioningRequest;
import com.wxcount.iam.platform.entity.PltProvisioningRequest.Status;
import com.wxcount.iam.platform.entity.PltTenant;
import com.wxcount.iam.platform.event.TenantProvisionedEvent;
import com.wxcount.iam.platform.repository.PltProvisioningRequestRepository;
import com.wxcount.iam.platform.repository.PltTenantRepository;
import com.wxcount.iam.platform.seed.IamBuiltinDataSeeder;
import com.wxcount.iam.platform.service.ProvisioningService;
import java.util.HashMap;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mockito;
import tools.jackson.databind.node.ObjectNode;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class IdentityProvisionWorkflowTest {

  private static final String TENANT_CODE = "guolian";
  private static final String TENANT_NAME = "国联";
  private static final Long REQUEST_ID = 42L;

  private final PojoStructMapper mapper = new PojoStructMapper();

  private ProvisioningService provisioningService;
  private PltProvisioningRequestRepository requestRepository;
  private PltTenantRepository pltTenantRepository;
  private IamBuiltinDataSeeder iamBuiltinDataSeeder;
  private EventHub eventHub;
  private com.wxcount.framework.tenant.TenantContext tenantContext;

  private IdentityProvisionWorkflow workflow;

  @BeforeEach
  void setUp() {
    provisioningService = mock(ProvisioningService.class);
    requestRepository = mock(PltProvisioningRequestRepository.class);
    pltTenantRepository = mock(PltTenantRepository.class);
    iamBuiltinDataSeeder = mock(IamBuiltinDataSeeder.class);
    eventHub = mock(EventHub.class);
    tenantContext = mock(com.wxcount.framework.tenant.TenantContext.class);
    workflow =
        new IdentityProvisionWorkflow(
            provisioningService,
            requestRepository,
            pltTenantRepository,
            iamBuiltinDataSeeder,
            eventHub,
            tenantContext);
  }

  private ProvisioningInput input() {
    return new ProvisioningInput(TENANT_CODE, TENANT_NAME, REQUEST_ID, 7L);
  }

  private PltProvisioningRequest requestWithPayload() {
    PltProvisioningRequest request = new PltProvisioningRequest();
    request.setTenantCode(TENANT_CODE);
    request.setTenantName(TENANT_NAME);
    ObjectNode payload =
        com.wxcount.common.json.JacksonHelper.DEFAULT.objectMapper().createObjectNode();
    payload.putObject("brandConfig").put("theme", "dark");
    request.setPayload(payload);
    return request;
  }

  private StepContext ctxForStep1() {
    String payload = mapper.toJson(input());
    Action action =
        new Action("provision-identity:createProvisioningRecord", "run-1", "task-1", payload);
    return new StepContext(action, mapper, new HashMap<>(), new HashMap<>());
  }

  private StepContext ctxForStep2(ProvisionStepOutput parentOutput) {
    String inputJson = mapper.toJson(input());
    HashMap<String, String> parents = new HashMap<>();
    parents.put("createProvisioningRecord", mapper.toJson(parentOutput));
    Action action =
        new Action("provision-identity:createTenantRecord", "run-1", "task-1", inputJson);
    return new StepContext(action, mapper, new HashMap<>(), parents);
  }

  private StepContext ctxForStep3(ProvisionStepOutput parentOutput) {
    String inputJson = mapper.toJson(input());
    HashMap<String, String> parents = new HashMap<>();
    parents.put("createTenantRecord", mapper.toJson(parentOutput));
    Action action =
        new Action("provision-identity:publishProvisionedEvent", "run-1", "task-1", inputJson);
    return new StepContext(action, mapper, new HashMap<>(), parents);
  }

  @Test
  @DisplayName("Step 1 createProvisioningRecord: status IN_PROGRESS + currentStep=1")
  void step1_marksInProgress() {
    ProvisionStepOutput out = workflow.createProvisioningRecord(ctxForStep1());

    assertThat(out.currentStep()).isEqualTo(1);
    verify(provisioningService)
        .updateProvisioningRequestStatus(eq(REQUEST_ID), eq(Status.IN_PROGRESS), eq(1), eq(null));
  }

  @Test
  @DisplayName("Step 2 createTenantRecord: 新建 plt_tenant（code/name/status/brandConfig）+ 种子，顺序先建后种")
  void step2_createsRecord_thenSeeds() {
    when(requestRepository.findById(REQUEST_ID)).thenReturn(Optional.of(requestWithPayload()));
    when(pltTenantRepository.findByCode(TENANT_CODE)).thenReturn(Optional.empty());

    ProvisionStepOutput out =
        workflow.createTenantRecord(
            ctxForStep2(
                new ProvisionStepOutput(TENANT_CODE, TENANT_NAME, 1, null, null, null, null)));

    assertThat(out.currentStep()).isEqualTo(2);
    ArgumentCaptor<PltTenant> captor = ArgumentCaptor.forClass(PltTenant.class);
    verify(pltTenantRepository).save(captor.capture());
    PltTenant saved = captor.getValue();
    assertThat(saved.getCode()).isEqualTo(TENANT_CODE);
    assertThat(saved.getName()).isEqualTo(TENANT_NAME);
    assertThat(saved.getStatus()).isEqualTo("active");
    assertThat(saved.getBrandConfig()).isNotNull();
    InOrder inOrder = inOrder(pltTenantRepository, iamBuiltinDataSeeder);
    inOrder.verify(pltTenantRepository).save(any(PltTenant.class));
    inOrder.verify(iamBuiltinDataSeeder).seed(TENANT_CODE);
  }

  @Test
  @DisplayName("Step 2 幂等：已有活跃行走 update（不重复 INSERT）")
  void step2_updatesExistingRecord() {
    when(requestRepository.findById(REQUEST_ID)).thenReturn(Optional.of(requestWithPayload()));
    PltTenant existing = new PltTenant();
    existing.setCode(TENANT_CODE);
    existing.setName("旧名");
    when(pltTenantRepository.findByCode(TENANT_CODE)).thenReturn(Optional.of(existing));

    workflow.createTenantRecord(
        ctxForStep2(new ProvisionStepOutput(TENANT_CODE, TENANT_NAME, 1, null, null, null, null)));

    verify(pltTenantRepository).save(existing);
    assertThat(existing.getName()).isEqualTo(TENANT_NAME);
  }

  @Test
  @DisplayName("Step 2 种子失败: 标 FAILED + 身份段回滚（plt_tenant 删 + seeder.delete）")
  void step2_seedFailure_rollsBackIdentityArtifacts() {
    when(requestRepository.findById(REQUEST_ID)).thenReturn(Optional.of(requestWithPayload()));
    PltTenant saved = new PltTenant();
    saved.setCode(TENANT_CODE);
    when(pltTenantRepository.findByCode(TENANT_CODE)).thenReturn(Optional.of(saved));
    doThrow(new RuntimeException("iam seed failed")).when(iamBuiltinDataSeeder).seed(anyString());

    StepContext ctx =
        ctxForStep2(new ProvisionStepOutput(TENANT_CODE, TENANT_NAME, 1, null, null, null, null));

    assertThatThrownBy(() -> workflow.createTenantRecord(ctx))
        .isInstanceOf(RuntimeException.class)
        .hasMessageContaining("iam seed failed");

    verify(iamBuiltinDataSeeder).delete(TENANT_CODE);
    verify(pltTenantRepository).delete(saved);
    verify(provisioningService)
        .updateProvisioningRequestStatus(eq(REQUEST_ID), eq(Status.FAILED), eq(2), anyString());
  }

  @Test
  @DisplayName("Step 2 回滚自身失败不阻断：seeder.delete 抛异常仍删 plt_tenant + 标 FAILED")
  void step2_rollbackCleanupError_doesNotBlock() {
    when(requestRepository.findById(REQUEST_ID)).thenReturn(Optional.of(requestWithPayload()));
    PltTenant saved = new PltTenant();
    saved.setCode(TENANT_CODE);
    when(pltTenantRepository.findByCode(TENANT_CODE)).thenReturn(Optional.of(saved));
    doThrow(new RuntimeException("iam seed failed")).when(iamBuiltinDataSeeder).seed(anyString());
    doThrow(new RuntimeException("shared db down")).when(iamBuiltinDataSeeder).delete(anyString());

    StepContext ctx =
        ctxForStep2(new ProvisionStepOutput(TENANT_CODE, TENANT_NAME, 1, null, null, null, null));

    assertThatThrownBy(() -> workflow.createTenantRecord(ctx))
        .hasMessageContaining("iam seed failed");

    verify(iamBuiltinDataSeeder).delete(TENANT_CODE);
    verify(pltTenantRepository).delete(saved);
    verify(provisioningService)
        .updateProvisioningRequestStatus(eq(REQUEST_ID), eq(Status.FAILED), eq(2), anyString());
  }

  @Test
  @DisplayName(
      "Step 3 publishProvisionedEvent: 事件四字段齐（tenantCode/requestId/quotaDefaults/brandConfig）+ 进度推到 3 + 不标 COMPLETED")
  void step3_publishesEventWithContractPayload() {
    PltTenant tenant = new PltTenant();
    tenant.setCode(TENANT_CODE);
    ObjectNode brand =
        com.wxcount.common.json.JacksonHelper.DEFAULT.objectMapper().createObjectNode();
    brand.put("theme", "dark");
    tenant.setBrandConfig(brand);
    when(pltTenantRepository.findByCode(TENANT_CODE)).thenReturn(Optional.of(tenant));

    ProvisionStepOutput out =
        workflow.publishProvisionedEvent(
            ctxForStep3(
                new ProvisionStepOutput(TENANT_CODE, TENANT_NAME, 2, null, null, null, null)));

    assertThat(out.currentStep()).isEqualTo(3);
    ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
    verify(eventHub).publish(captor.capture());
    assertThat(captor.getValue()).isInstanceOf(TenantProvisionedEvent.class);
    TenantProvisionedEvent event = (TenantProvisionedEvent) captor.getValue();
    assertThat(event.tenantCode()).isEqualTo(TENANT_CODE);

    assertThat(event.requestId()).isEqualTo(REQUEST_ID);
    assertThat(event.quotaDefaults())
        .containsEntry("max_users", "50")
        .containsEntry("api_rate_limit", "100")
        .containsEntry("max_agents", "10")
        .containsEntry("storage_limit", "10737418240");
    assertThat(event.brandConfig()).isEqualTo(brand);

    verify(provisioningService)
        .updateProvisioningRequestStatus(eq(REQUEST_ID), eq(Status.IN_PROGRESS), eq(3), eq(null));
    verify(provisioningService, never())
        .updateProvisioningRequestStatus(
            eq(REQUEST_ID), eq(Status.COMPLETED), Mockito.anyInt(), anyString());

    InOrder stepOrder = inOrder(provisioningService, eventHub);
    stepOrder
        .verify(provisioningService)
        .updateProvisioningRequestStatus(eq(REQUEST_ID), eq(Status.IN_PROGRESS), eq(3), eq(null));
    stepOrder.verify(eventHub).publish(any());
  }

  @Test
  @DisplayName("Step 3 状态推进失败: 事件未发布（先推后发）+ 标 FAILED + 补偿回滚")
  void step3_statusUpdateFails_eventNotPublished() {
    PltTenant tenant = new PltTenant();
    tenant.setCode(TENANT_CODE);
    when(pltTenantRepository.findByCode(TENANT_CODE)).thenReturn(Optional.of(tenant));
    Mockito.doThrow(new RuntimeException("db down"))
        .when(provisioningService)
        .updateProvisioningRequestStatus(eq(REQUEST_ID), eq(Status.IN_PROGRESS), eq(3), eq(null));

    StepContext ctx =
        ctxForStep3(new ProvisionStepOutput(TENANT_CODE, TENANT_NAME, 2, null, null, null, null));

    assertThatThrownBy(() -> workflow.publishProvisionedEvent(ctx))
        .isInstanceOf(RuntimeException.class)
        .hasMessageContaining("db down");

    verify(eventHub, never()).publish(any());
    verify(provisioningService)
        .updateProvisioningRequestStatus(eq(REQUEST_ID), eq(Status.FAILED), eq(3), anyString());
  }

  @Test
  @DisplayName("Step 3 plt_tenant 行缺失: SystemException + 标 FAILED")
  void step3_missingTenantRow_marksFailed() {
    when(pltTenantRepository.findByCode(TENANT_CODE)).thenReturn(Optional.empty());

    StepContext ctx =
        ctxForStep3(new ProvisionStepOutput(TENANT_CODE, TENANT_NAME, 2, null, null, null, null));

    assertThatThrownBy(() -> workflow.publishProvisionedEvent(ctx))
        .isInstanceOf(com.wxcount.common.exception.SystemException.class);

    verify(provisioningService)
        .updateProvisioningRequestStatus(eq(REQUEST_ID), eq(Status.FAILED), eq(3), anyString());
  }
}
