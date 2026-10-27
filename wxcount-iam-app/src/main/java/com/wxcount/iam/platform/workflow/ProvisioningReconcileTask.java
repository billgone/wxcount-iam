/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MIT
 */
package com.wxcount.iam.platform.workflow;

import com.wxcount.common.json.Jackson;
import com.wxcount.framework.event.hub.EventHub;
import com.wxcount.framework.tenant.TenantContext;
import com.wxcount.iam.core.framework.iam.event.TenantPublishScope;
import com.wxcount.iam.platform.entity.PltProvisioningRequest;
import com.wxcount.iam.platform.entity.PltProvisioningRequest.RequestType;
import com.wxcount.iam.platform.entity.PltProvisioningRequest.Status;
import com.wxcount.iam.platform.entity.PltTenant;
import com.wxcount.iam.platform.event.TenantProvisionedEvent;
import com.wxcount.iam.platform.repository.PltProvisioningRequestRepository;
import com.wxcount.iam.platform.repository.PltTenantRepository;
import com.wxcount.iam.platform.service.ProvisioningService;
import com.wxcount.iam.platform.service.TenantDeprovisionService;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ObjectNode;

@Slf4j
@Component
public class ProvisioningReconcileTask {

  private final TenantDeprovisionService deprovisionService;
  private final Duration deprovisionReportTimeout;
  private final PltProvisioningRequestRepository requestRepository;
  private final PltTenantRepository tenantRepository;
  private final EventHub eventHub;
  private final TenantContext tenantContext;
  private final Jackson jackson;
  private final Duration provisioningRepublishTimeout;

  public ProvisioningReconcileTask(
      TenantDeprovisionService deprovisionService,
      @Value("${plt.deprovision.report-timeout:PT30M}") Duration deprovisionReportTimeout,
      PltProvisioningRequestRepository requestRepository,
      PltTenantRepository tenantRepository,
      EventHub eventHub,
      TenantContext tenantContext,
      Jackson jackson,
      @Value("${plt.provisioning.republish-timeout:PT30M}") Duration provisioningRepublishTimeout) {
    this.deprovisionService = deprovisionService;
    this.deprovisionReportTimeout = deprovisionReportTimeout;
    this.requestRepository = requestRepository;
    this.tenantRepository = tenantRepository;
    this.eventHub = eventHub;
    this.tenantContext = tenantContext;
    this.jackson = jackson;
    this.provisioningRepublishTimeout = provisioningRepublishTimeout;
  }

  @Scheduled(
      fixedDelayString = "${plt.deprovision.reconcile.interval-ms:60000}",
      initialDelayString = "${plt.deprovision.reconcile.initial-delay-ms:60000}")
  public void reconcileStuckDeprovisioning() {
    try {
      int republished = deprovisionService.reconcileStuckDeprovisioning(deprovisionReportTimeout);
      if (republished > 0) {
        log.warn(
            "[deprovision-reconcile] re-published tenant.deleted for {} stuck deprovisioning tenant(s)",
            republished);
      }
    } catch (RuntimeException e) {

      log.warn(
          "[deprovision-reconcile] stuck deprovisioning scan failed (will retry next round): error={}",
          e.getMessage(),
          e);
    }
  }

  public int reconcileStuckProvisioning(Duration republishTimeout) {
    OffsetDateTime cutoff = OffsetDateTime.now().minus(republishTimeout);
    List<PltProvisioningRequest> stuck =
        requestRepository
            .findByStatusAndRequestType(Status.IN_PROGRESS, RequestType.CREATE_TENANT)
            .stream()
            .filter(ProvisioningReconcileTask::atIdentityComplete)
            .filter(request -> request.getUpdatedAt() != null)
            .filter(request -> request.getUpdatedAt().isBefore(cutoff))
            .toList();
    int republished = 0;
    for (PltProvisioningRequest request : stuck) {
      String tenantCode = request.getTenantCode();
      PltTenant tenant = tenantRepository.findByCode(tenantCode).orElse(null);
      if (tenant == null) {

        log.warn(
            "[provisioning-reconcile] stuck provisioning request without plt_tenant row"
                + " (data inconsistency), skipping republish: requestId={}, tenantCode={}",
            request.getId(),
            tenantCode);
        continue;
      }
      if (tenant.getDeletedAt() != null || !"active".equals(tenant.getStatus())) {

        log.info(
            "[provisioning-reconcile] skipping republish for non-active tenant: requestId={},"
                + " tenantCode={}, status={}",
            request.getId(),
            tenantCode,
            tenant.getStatus());
        continue;
      }
      try {
        int republishCount = republishCountOf(request) + 1;
        publishTenantProvisioned(tenantCode, request.getId(), tenant.getBrandConfig());

        request.setUpdatedAt(OffsetDateTime.now());
        request.setPayload(buildPayloadWithRepublishCount(request, jackson, republishCount));
        requestRepository.save(request);
        republished++;
        log.warn(
            "[provisioning-reconcile] provision event republish timeout, re-published"
                + " tenant.provisioned: requestId={}, tenantCode={}, republishTimeout={},"
                + " republishCount={}",
            request.getId(),
            tenantCode,
            republishTimeout,
            republishCount);
      } catch (RuntimeException e) {

        log.warn(
            "[provisioning-reconcile] stuck provisioning republish failed (will retry next"
                + " round): requestId={}, tenantCode={}, error={}",
            request.getId(),
            tenantCode,
            e.getMessage(),
            e);
      }
    }
    return republished;
  }

  @Scheduled(
      fixedDelayString = "${plt.provisioning.reconcile.interval-ms:60000}",
      initialDelayString = "${plt.provisioning.reconcile.initial-delay-ms:60000}")
  public void reconcileStuckProvisioning() {
    try {
      int republished = reconcileStuckProvisioning(provisioningRepublishTimeout);
      if (republished > 0) {
        log.warn(
            "[provisioning-reconcile] re-published tenant.provisioned for {} stuck provisioning"
                + " request(s)",
            republished);
      }
    } catch (RuntimeException e) {

      log.warn(
          "[provisioning-reconcile] stuck provisioning scan failed (will retry next round):"
              + " error={}",
          e.getMessage(),
          e);
    }
  }

  private static boolean atIdentityComplete(PltProvisioningRequest request) {
    Integer currentStep = ProvisioningService.currentStepOf(request);
    return currentStep != null && currentStep == 3;
  }

  private void publishTenantProvisioned(String tenantCode, Long requestId, JsonNode brandConfig) {
    TenantPublishScope.withTenant(
        tenantContext,
        tenantCode,
        () ->
            eventHub.publish(
                new TenantProvisionedEvent(
                    tenantCode,
                    requestId,
                    Map.copyOf(IdentityProvisionWorkflow.DEFAULT_QUOTA_DEFAULTS),
                    brandConfig)));
    log.info(
        "[provisioning-reconcile] published tenant.provisioned: tenantCode={}, requestId={}",
        tenantCode,
        requestId);
  }

  private static int republishCountOf(PltProvisioningRequest request) {
    JsonNode payload = request.getPayload();
    if (payload != null
        && payload.has("republishCount")
        && payload.get("republishCount").canConvertToInt()) {
      return payload.get("republishCount").asInt();
    }
    return 0;
  }

  private static JsonNode buildPayloadWithRepublishCount(
      PltProvisioningRequest request, Jackson jackson, int republishCount) {
    JsonNode base = request.getPayload();
    ObjectNode node =
        (base != null && base.isObject())
            ? (ObjectNode) base
            : jackson.objectMapper().createObjectNode();
    node.put("republishCount", republishCount);
    return node;
  }
}
