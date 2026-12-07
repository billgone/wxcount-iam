/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.service;

import com.wxcount.common.exception.BusinessException;
import com.wxcount.common.exception.ConflictException;
import com.wxcount.common.exception.NotFoundException;
import com.wxcount.common.json.Jackson;
import com.wxcount.framework.event.hub.EventHub;
import com.wxcount.framework.tenant.TenantContext;
import com.wxcount.iam.core.framework.iam.event.TenantPublishScope;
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
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ObjectNode;

@Slf4j
@Service
public class TenantDeprovisionService {

  private static final String STATUS_ACTIVE = "active";

  private static final String STATUS_SUSPENDED = "suspended";

  private static final String STATUS_DEPROVISIONING = "DEPROVISIONING";

  private static final String STATUS_DEPROVISIONED = "DEPROVISIONED";

  private static final List<Status> OPEN_STATUSES =
      List.of(Status.PENDING, Status.APPROVED, Status.IN_PROGRESS);

  private static final String OPEN_REQUEST_UNIQUE_INDEX = "uk_plt_prov_req_open_tenant";

  private final PltTenantRepository tenantRepository;
  private final PltProvisioningRequestRepository requestRepository;
  private final IamBuiltinDataSeeder iamBuiltinDataSeeder;
  private final EventHub eventHub;
  private final TenantContext tenantContext;
  private final Jackson jackson;

  public TenantDeprovisionService(
      PltTenantRepository tenantRepository,
      PltProvisioningRequestRepository requestRepository,
      IamBuiltinDataSeeder iamBuiltinDataSeeder,
      EventHub eventHub,
      TenantContext tenantContext,
      Jackson jackson) {
    this.tenantRepository = tenantRepository;
    this.requestRepository = requestRepository;
    this.iamBuiltinDataSeeder = iamBuiltinDataSeeder;
    this.eventHub = eventHub;
    this.tenantContext = tenantContext;
    this.jackson = jackson;
  }

  public PltProvisioningRequest deprovision(String tenantCode, long actingAdminId) {
    PltTenant tenant = requireTenant(tenantCode);
    if (!STATUS_ACTIVE.equals(tenant.getStatus())) {
      log.info(
          "[tenant-deprovision] deprovision rejected, tenant not active: tenantCode={}, status={}",
          tenantCode,
          tenant.getStatus());
      throw new BusinessException(
          PlatformErrorCode.TENANT_STATUS_INVALID,
          "only active tenant can be deprovisioned, current: " + tenant.getStatus());
    }
    if (requestRepository.existsByTenantCodeAndStatusIn(tenantCode, OPEN_STATUSES)) {
      throw new BusinessException(
          PlatformErrorCode.PROVISIONING_REQUEST_OPEN_EXISTS,
          "an open provisioning request already exists for this tenant: " + tenantCode);
    }

    PltProvisioningRequest request = new PltProvisioningRequest();
    request.setRequestedByAdminId(actingAdminId);
    request.setProcessedByAdminId(actingAdminId);
    request.setProcessedAt(OffsetDateTime.now());
    request.setTenantCode(tenantCode);
    request.setTenantName(tenant.getName());
    request.setRequestType(RequestType.DELETE_TENANT);
    request.setStatus(Status.PENDING);
    PltProvisioningRequest saved;
    try {
      saved = requestRepository.save(request);
      saved.setStatus(Status.APPROVED);
      saved = requestRepository.save(saved);
      saved.setStatus(Status.IN_PROGRESS);
      saved = requestRepository.save(saved);
    } catch (DataIntegrityViolationException e) {

      if (e.getMessage() != null && e.getMessage().contains(OPEN_REQUEST_UNIQUE_INDEX)) {
        throw new ConflictException(
            PlatformErrorCode.PROVISIONING_REQUEST_OPEN_EXISTS,
            "an open provisioning request already exists for this tenant: " + tenantCode,
            e);
      }
      throw e;
    }

    tenant.setStatus(STATUS_DEPROVISIONING);
    tenantRepository.save(tenant);
    log.info(
        "[tenant-deprovision] deprovision started: tenantCode={}, requestId={}, actingAdminId={}",
        tenantCode,
        saved.getId(),
        actingAdminId);

    publishTenantDeleted(tenantCode, saved.getId());
    return saved;
  }

  public void reportDone(Long requestId, String source, String detail) {
    PltProvisioningRequest request = requireReportableRequest(requestId);
    if (request.getStatus() == Status.COMPLETED) {
      log.info(
          "[tenant-deprovision] report DONE ignored, request already COMPLETED (idempotent replay):"
              + " requestId={}, source={}",
          requestId,
          source);
      return;
    }
    String tenantCode = request.getTenantCode();
    PltTenant tenant = requireTenant(tenantCode);

    iamBuiltinDataSeeder.delete(tenantCode);
    tenant.setStatus(STATUS_DEPROVISIONED);
    tenantRepository.save(tenant);

    request.setStatus(Status.COMPLETED);
    request.setProcessedAt(OffsetDateTime.now());
    request.setResult(buildReportResult(source, detail));
    requestRepository.save(request);
    log.info(
        "[tenant-deprovision] report DONE processed: requestId={}, tenantCode={}, source={} —"
            + " identity data deleted, tenant terminal DEPROVISIONED",
        requestId,
        tenantCode,
        source);
  }

  public void reportFailed(Long requestId, String source, String detail) {
    PltProvisioningRequest request = requireReportableRequest(requestId);
    String tenantCode = request.getTenantCode();
    request.setErrorMessage(detail);
    requestRepository.save(request);
    log.error(
        "[tenant-deprovision] report FAILED: requestId={}, tenantCode={}, source={}, detail={} —"
            + " tenant stays DEPROVISIONING, reconcile task will re-publish after report timeout",
        requestId,
        tenantCode,
        source,
        detail);
  }

  public PltTenant disable(String tenantCode, long actingAdminId) {
    PltTenant tenant = requireTenant(tenantCode);
    if (STATUS_SUSPENDED.equals(tenant.getStatus())) {
      if (log.isDebugEnabled()) {
        log.debug("[tenant-deprovision] disable no-op, tenant already suspended: {}", tenantCode);
      }
      return tenant;
    }
    if (!STATUS_ACTIVE.equals(tenant.getStatus())) {
      log.info(
          "[tenant-deprovision] disable rejected, tenant not active: tenantCode={}, status={}",
          tenantCode,
          tenant.getStatus());
      throw new BusinessException(
          PlatformErrorCode.TENANT_STATUS_INVALID,
          "only active tenant can be disabled, current: " + tenant.getStatus());
    }
    tenant.setStatus(STATUS_SUSPENDED);
    PltTenant saved = tenantRepository.save(tenant);
    log.info(
        "[tenant-deprovision] tenant disabled: tenantCode={}, actingAdminId={}",
        tenantCode,
        actingAdminId);
    TenantPublishScope.withTenant(
        tenantContext, tenantCode, () -> eventHub.publish(new TenantDisabledEvent(tenantCode)));
    return saved;
  }

  public PltTenant enable(String tenantCode) {
    PltTenant tenant = requireTenant(tenantCode);
    if (STATUS_ACTIVE.equals(tenant.getStatus())) {
      if (log.isDebugEnabled()) {
        log.debug("[tenant-deprovision] enable no-op, tenant already active: {}", tenantCode);
      }
      return tenant;
    }
    if (!STATUS_SUSPENDED.equals(tenant.getStatus())) {
      log.info(
          "[tenant-deprovision] enable rejected, tenant not suspended: tenantCode={}, status={}",
          tenantCode,
          tenant.getStatus());
      throw new BusinessException(
          PlatformErrorCode.TENANT_STATUS_INVALID,
          "only suspended tenant can be enabled, current: " + tenant.getStatus());
    }
    tenant.setStatus(STATUS_ACTIVE);
    PltTenant saved = tenantRepository.save(tenant);
    log.info("[tenant-deprovision] tenant enabled: tenantCode={}", tenantCode);
    return saved;
  }

  public int reconcileStuckDeprovisioning(Duration reportTimeout) {
    OffsetDateTime cutoff = OffsetDateTime.now().minus(reportTimeout);
    List<PltTenant> stuck =
        tenantRepository.findByStatus(STATUS_DEPROVISIONING).stream()
            .filter(tenant -> tenant.getUpdatedAt() != null)
            .filter(tenant -> tenant.getUpdatedAt().isBefore(cutoff))
            .toList();
    int republished = 0;
    for (PltTenant tenant : stuck) {
      String tenantCode = tenant.getCode();

      try {
        PltProvisioningRequest request = findOpenDeprovisionRequest(tenantCode).orElse(null);
        if (request == null) {
          log.warn(
              "[tenant-deprovision] tenant stuck in DEPROVISIONING without an open delete request"
                  + " (data inconsistency), skipping republish: tenantCode={}",
              tenantCode);
          continue;
        }
        publishTenantDeleted(tenantCode, request.getId());

        tenant.setUpdatedAt(OffsetDateTime.now());
        tenantRepository.save(tenant);
        republished++;
        log.warn(
            "[tenant-deprovision] deprovision report timeout, re-published tenant.deleted:"
                + " tenantCode={}, requestId={}, reportTimeout={}",
            tenantCode,
            request.getId(),
            reportTimeout);
      } catch (RuntimeException e) {
        log.error(
            "[tenant-deprovision] reconcile republish failed, tenant stays DEPROVISIONING and will"
                + " be retried next scan (updated_at not refreshed): tenantCode={}, error={}",
            tenantCode,
            e.getMessage(),
            e);
      }
    }
    return republished;
  }

  private void publishTenantDeleted(String tenantCode, Long requestId) {
    TenantPublishScope.withTenant(
        tenantContext,
        tenantCode,
        () -> eventHub.publish(new TenantDeletedEvent(tenantCode, requestId)));
    log.info(
        "[tenant-deprovision] published tenant.deleted: tenantCode={}, requestId={}",
        tenantCode,
        requestId);
  }

  private PltProvisioningRequest requireReportableRequest(Long requestId) {
    PltProvisioningRequest request =
        requestRepository
            .findById(requestId)
            .orElseThrow(
                () ->
                    new NotFoundException(
                        PlatformErrorCode.DEPROVISION_REQUEST_NOT_FOUND,
                        "deprovision request not found: id=" + requestId));
    if (request.getRequestType() != RequestType.DELETE_TENANT) {
      throw new BusinessException(
          PlatformErrorCode.DEPROVISION_REPORT_INVALID,
          "request is not a delete_tenant request: id="
              + requestId
              + ", type="
              + request.getRequestType());
    }
    if (request.getStatus() != Status.IN_PROGRESS && request.getStatus() != Status.COMPLETED) {
      throw new BusinessException(
          PlatformErrorCode.DEPROVISION_REPORT_INVALID,
          "deprovision request is not reportable, current status: " + request.getStatus());
    }
    return request;
  }

  private PltTenant requireTenant(String tenantCode) {
    return tenantRepository
        .findByCode(tenantCode)
        .orElseThrow(
            () ->
                new NotFoundException(
                    PlatformErrorCode.TENANT_NOT_FOUND, "tenant not found: code=" + tenantCode));
  }

  private Optional<PltProvisioningRequest> findOpenDeprovisionRequest(String tenantCode) {
    return requestRepository.findByTenantCode(tenantCode).stream()
        .filter(request -> request.getRequestType() == RequestType.DELETE_TENANT)
        .filter(request -> OPEN_STATUSES.contains(request.getStatus()))
        .max(Comparator.comparing(PltProvisioningRequest::getId));
  }

  private JsonNode buildReportResult(String source, String detail) {
    ObjectNode node = jackson.objectMapper().createObjectNode();
    node.put("source", source);
    if (detail != null && !detail.isBlank()) {
      node.put("detail", detail);
    }
    node.put("reportedAt", OffsetDateTime.now().toString());
    return node;
  }
}
