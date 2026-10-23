/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MIT
 */
package com.wxcount.iam.platform.workflow;

import com.wxcount.common.error.SystemErrorCode;
import com.wxcount.common.exception.SystemException;
import com.wxcount.framework.event.hub.EventHub;
import com.wxcount.hatchet.sdk.Step;
import com.wxcount.hatchet.sdk.StepContext;
import com.wxcount.hatchet.sdk.Workflow;
import com.wxcount.iam.platform.dto.ProvisionStepOutput;
import com.wxcount.iam.platform.dto.ProvisioningInput;
import com.wxcount.iam.platform.entity.PltProvisioningRequest.Status;
import com.wxcount.iam.platform.entity.PltTenant;
import com.wxcount.iam.platform.event.TenantProvisionedEvent;
import com.wxcount.iam.platform.repository.PltProvisioningRequestRepository;
import com.wxcount.iam.platform.repository.PltTenantRepository;
import com.wxcount.iam.platform.seed.IamBuiltinDataSeeder;
import com.wxcount.iam.platform.service.ProvisioningService;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;

@Slf4j
@Component
@Workflow(name = ProvisioningService.IDENTITY_PROVISION_WORKFLOW_NAME, version = "v1")
@SuppressWarnings({"PMD.TooManyMethods", "PMD.CognitiveComplexity"})
public class IdentityProvisionWorkflow {

  private static final int LAST_STEP = 3;

  public static final Map<String, String> DEFAULT_QUOTA_DEFAULTS =
      Map.of(
          "storage_limit", "10737418240",
          "api_rate_limit", "100",
          "max_users", "50",
          "max_agents", "10");

  private final ProvisioningService provisioningService;
  private final PltProvisioningRequestRepository requestRepository;
  private final PltTenantRepository pltTenantRepository;
  private final IamBuiltinDataSeeder iamBuiltinDataSeeder;
  private final EventHub eventHub;
  private final com.wxcount.framework.tenant.TenantContext tenantContext;

  public IdentityProvisionWorkflow(
      ProvisioningService provisioningService,
      PltProvisioningRequestRepository requestRepository,
      PltTenantRepository pltTenantRepository,
      IamBuiltinDataSeeder iamBuiltinDataSeeder,
      EventHub eventHub,
      com.wxcount.framework.tenant.TenantContext tenantContext) {
    this.provisioningService = provisioningService;
    this.requestRepository = requestRepository;
    this.pltTenantRepository = pltTenantRepository;
    this.iamBuiltinDataSeeder = iamBuiltinDataSeeder;
    this.eventHub = eventHub;
    this.tenantContext = tenantContext;
  }

  @Step(
      actionId = "provision-identity:createProvisioningRecord",
      order = 1,
      readableId = "createProvisioningRecord")
  public ProvisionStepOutput createProvisioningRecord(StepContext ctx) {
    ProvisioningInput input = ctx.input(ProvisioningInput.class);
    return runStep(
        1,
        input.requestId(),
        null,
        () -> {
          provisioningService.updateProvisioningRequestStatus(
              input.requestId(), Status.IN_PROGRESS, 1, null);
          return new ProvisionStepOutput(
              input.tenantCode(), input.tenantName(), 1, null, null, null, null);
        });
  }

  @Step(
      actionId = "provision-identity:createTenantRecord",
      order = 2,
      readableId = "createTenantRecord",
      parents = {"createProvisioningRecord"})
  public ProvisionStepOutput createTenantRecord(StepContext ctx) {
    ProvisioningInput input = ctx.input(ProvisioningInput.class);
    ProvisionStepOutput prev =
        ctx.taskOutput("createProvisioningRecord", ProvisionStepOutput.class);
    return runStep(
        2,
        input.requestId(),
        prev,
        () -> {
          JsonNode brandConfig = extractBrandConfig(input.requestId());
          upsertTenantRecord(input.tenantCode(), input.tenantName(), brandConfig);
          iamBuiltinDataSeeder.seed(input.tenantCode());
          log.info(
              "identity Step 2 createTenantRecord OK: tenantCode={}, brandConfig={}",
              input.tenantCode(),
              brandConfig != null ? "present" : "absent");
          return new ProvisionStepOutput(
              input.tenantCode(), input.tenantName(), 2, null, null, null, null);
        });
  }

  @Step(
      actionId = "provision-identity:publishProvisionedEvent",
      order = 3,
      readableId = "publishProvisionedEvent",
      parents = {"createTenantRecord"})
  public ProvisionStepOutput publishProvisionedEvent(StepContext ctx) {
    ProvisioningInput input = ctx.input(ProvisioningInput.class);
    ProvisionStepOutput prev = ctx.taskOutput("createTenantRecord", ProvisionStepOutput.class);
    return runStep(
        3,
        input.requestId(),
        prev,
        () -> {
          PltTenant tenant =
              pltTenantRepository
                  .findByCode(input.tenantCode())
                  .orElseThrow(
                      () ->
                          new SystemException(
                              SystemErrorCode.INTERNAL_ERROR,
                              "identity Step 3: plt_tenant row missing (Step 2 should have"
                                  + " created it): code="
                                  + input.tenantCode()));
          TenantProvisionedEvent event =
              new TenantProvisionedEvent(
                  input.tenantCode(),
                  input.requestId(),
                  Map.copyOf(DEFAULT_QUOTA_DEFAULTS),
                  tenant.getBrandConfig());

          provisioningService.updateProvisioningRequestStatus(
              input.requestId(), Status.IN_PROGRESS, 3, null);

          com.wxcount.iam.core.framework.iam.event.TenantPublishScope.withTenant(
              tenantContext, input.tenantCode(), () -> eventHub.publish(event));
          log.info(
              "identity Step 3 publishProvisionedEvent OK: tenantCode={}, requestId={},"
                  + " event=tenant.provisioned",
              input.tenantCode(),
              input.requestId());
          return new ProvisionStepOutput(
              input.tenantCode(), input.tenantName(), 3, null, null, null, null);
        });
  }

  private JsonNode extractBrandConfig(Long requestId) {
    com.wxcount.iam.platform.entity.PltProvisioningRequest request =
        requestRepository.findById(requestId).orElse(null);
    if (request == null || request.getPayload() == null) {
      return null;
    }
    return request.getPayload().get("brandConfig");
  }

  private void upsertTenantRecord(String tenantCode, String tenantName, JsonNode brandConfig) {
    PltTenant existing = pltTenantRepository.findByCode(tenantCode).orElse(null);
    if (existing != null) {
      existing.setName(tenantName);
      existing.setStatus("active");
      existing.setBrandConfig(brandConfig);
      pltTenantRepository.save(existing);
      log.info("identity upsert plt_tenant OK (updated existing): tenantCode={}", tenantCode);
      return;
    }
    PltTenant tenant = new PltTenant();
    tenant.setCode(tenantCode);
    tenant.setName(tenantName);
    tenant.setStatus("active");
    tenant.setBrandConfig(brandConfig);
    pltTenantRepository.save(tenant);
    log.info("identity upsert plt_tenant OK (created new): tenantCode={}", tenantCode);
  }

  @SuppressWarnings("PMD.AvoidCatchingGenericException")
  @SuppressFBWarnings("THROWS_METHOD_THROWS_RUNTIMEEXCEPTION")
  private ProvisionStepOutput runStep(
      int stepNo, Long requestId, ProvisionStepOutput cumulativeOutput, StepAction action) {
    try {
      ProvisionStepOutput out = action.run();
      if (stepNo != 1 && stepNo != LAST_STEP && requestId != null) {
        provisioningService.updateProvisioningRequestStatus(
            requestId, Status.IN_PROGRESS, stepNo, null);
      }
      return out;
    } catch (RuntimeException e) {
      log.error(
          "identity Step {} FAILED: requestId={}, error={}", stepNo, requestId, e.getMessage(), e);
      if (requestId != null) {
        if (cumulativeOutput != null) {
          rollbackStep(cumulativeOutput.tenantCode());
        }
        try {
          provisioningService.updateProvisioningRequestStatus(
              requestId, Status.FAILED, stepNo, e.getMessage());
        } catch (RuntimeException sup) {
          log.warn(
              "Failed to mark request FAILED: requestId={}, cause={}", requestId, sup.getMessage());
        }
      }
      throw e;
    }
  }

  @SuppressWarnings("PMD.AvoidCatchingGenericException")
  private void rollbackStep(String tenantCode) {
    log.warn("identity rollback started: tenantCode={}", tenantCode);
    try {
      iamBuiltinDataSeeder.delete(tenantCode);
      log.info("identity rollback: deleted iam builtin seed rows for tenantCode={}", tenantCode);
    } catch (Exception e) {
      log.warn(
          "identity rollback (iam seed rows) FAILED: tenantCode={}, error={}",
          tenantCode,
          e.getMessage());
    }
    try {
      pltTenantRepository
          .findByCode(tenantCode)
          .ifPresent(
              tenant -> {
                pltTenantRepository.delete(tenant);
                log.info("identity rollback: deleted plt_tenant for tenantCode={}", tenantCode);
              });
    } catch (Exception e) {
      log.warn(
          "identity rollback (plt_tenant) FAILED: tenantCode={}, error={}",
          tenantCode,
          e.getMessage());
    }
  }

  @FunctionalInterface
  interface StepAction {
    ProvisionStepOutput run();
  }
}
