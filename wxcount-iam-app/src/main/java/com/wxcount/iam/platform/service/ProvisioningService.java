/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.service;

import com.wxcount.common.error.SystemErrorCode;
import com.wxcount.common.exception.BadRequestException;
import com.wxcount.common.exception.BusinessException;
import com.wxcount.common.exception.ConflictException;
import com.wxcount.common.exception.NotFoundException;
import com.wxcount.common.json.Jackson;
import com.wxcount.framework.event.hub.EventHub;
import com.wxcount.framework.tenant.TenantContext;
import com.wxcount.hatchet.sdk.HatchetClient;
import com.wxcount.iam.core.framework.iam.event.TenantPublishScope;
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
import java.time.OffsetDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ObjectNode;

@Slf4j
@Service
@SuppressWarnings({"PMD.GodClass", "PMD.TooManyMethods"})
public class ProvisioningService {

  public static final String IDENTITY_PROVISION_WORKFLOW_NAME = "provision-tenant-identity";

  private static final List<Status> OPEN_STATUSES =
      List.of(Status.PENDING, Status.APPROVED, Status.IN_PROGRESS);

  private static final List<Status> TRIGGERABLE_STATUSES =
      List.of(Status.APPROVED, Status.IN_PROGRESS);

  private final PltProvisioningRequestRepository requestRepository;
  private final PltTenantRepository tenantRepository;
  private final ObjectProvider<HatchetClient> hatchetClientProvider;
  private final Jackson jackson;
  private final EventHub eventHub;
  private final TenantContext tenantContext;

  public ProvisioningService(
      PltProvisioningRequestRepository requestRepository,
      PltTenantRepository tenantRepository,
      ObjectProvider<HatchetClient> hatchetClientProvider,
      Jackson jackson,
      EventHub eventHub,
      TenantContext tenantContext) {
    this.requestRepository = requestRepository;
    this.tenantRepository = tenantRepository;
    this.hatchetClientProvider = hatchetClientProvider;
    this.jackson = jackson;
    this.eventHub = eventHub;
    this.tenantContext = tenantContext;
  }

  public PltProvisioningRequest createProvisioningRequest(
      Long adminId,
      String tenantCode,
      String tenantName,
      RequestType requestType,
      JsonNode payload) {

    if (tenantRepository.existsByCode(tenantCode)) {
      throw new BusinessException(
          PlatformErrorCode.TENANT_CODE_ALREADY_EXISTS, "tenantCode already exists: " + tenantCode);
    }
    if (requestRepository.existsByTenantCodeAndStatusIn(tenantCode, OPEN_STATUSES)) {
      throw new BusinessException(
          PlatformErrorCode.PROVISIONING_REQUEST_OPEN_EXISTS,
          "an open provisioning request already exists for this tenant: " + tenantCode);
    }

    PltProvisioningRequest request = new PltProvisioningRequest();
    request.setRequestedByAdminId(adminId);
    request.setTenantCode(tenantCode);
    request.setTenantName(tenantName);
    request.setRequestType(requestType);
    request.setStatus(Status.PENDING);
    request.setPayload(payload);
    try {
      return requestRepository.save(request);
    } catch (DataIntegrityViolationException e) {

      throw new ConflictException(
          PlatformErrorCode.PROVISIONING_REQUEST_OPEN_EXISTS,
          "an open provisioning request already exists for this tenant: " + tenantCode,
          e);
    }
  }

  public PltProvisioningRequest approveProvisioningRequest(Long requestId, long adminId) {
    log.info(
        "[provisioning] approveProvisioningRequest called: requestId={}, adminId={}",
        requestId,
        adminId);
    PltProvisioningRequest request = requireRequest(requestId);
    if (request.getStatus() != Status.PENDING) {
      throw new BusinessException(
          PlatformErrorCode.PROVISIONING_REQUEST_INVALID_STATUS,
          "only PENDING status can be approved, current: " + request.getStatus());
    }

    Long requesterId = request.getRequestedByAdminId();
    if (requesterId != null && requesterId == adminId) {
      throw new BusinessException(
          PlatformErrorCode.APPROVER_SAME_AS_REQUESTER,
          "approver must differ from requester (four-eyes principle): requestId="
              + requestId
              + ", adminId="
              + adminId);
    }

    if (request.getRequestType() != RequestType.CREATE_TENANT) {
      throw new BusinessException(
          PlatformErrorCode.PROVISIONING_REQUEST_INVALID_STATUS,
          "only CREATE_TENANT type can be approved, current: " + request.getRequestType());
    }
    log.info(
        "[provisioning] Setting status to APPROVED: requestId={}, currentStatus={}",
        requestId,
        request.getStatus());
    request.setStatus(Status.APPROVED);
    request.setProcessedByAdminId(adminId);
    request.setProcessedAt(OffsetDateTime.now());
    try {
      log.info("[provisioning] About to save request: requestId={}", requestId);
      request = requestRepository.save(request);
      log.info(
          "[provisioning] Saved successfully: requestId={}, newStatus={}",
          requestId,
          request.getStatus());
    } catch (OptimisticLockingFailureException e) {

      PltProvisioningRequest latest = requestRepository.findById(requestId).orElseThrow();
      throw new ConflictException(
          SystemErrorCode.CONCURRENT_MODIFICATION,
          "provisioning request was concurrently modified by another request, current status: "
              + latest.getStatus(),
          e);
    }

    ProvisioningInput input =
        new ProvisioningInput(
            request.getTenantCode(), extractTenantName(request), request.getId(), adminId);
    log.info(
        "[provisioning] Registering afterCommit callback: tenantCode={}, requestId={}",
        input.tenantCode(),
        input.requestId());
    triggerWorkflowAfterCommit(input);
    return request;
  }

  public PltProvisioningRequest rejectProvisioningRequest(
      Long requestId, long adminId, String reason) {
    PltProvisioningRequest request = requireRequest(requestId);
    if (request.getStatus() != Status.PENDING) {
      throw new BusinessException(
          PlatformErrorCode.PROVISIONING_REQUEST_INVALID_STATUS,
          "only PENDING status can be rejected, current: " + request.getStatus());
    }

    Long requesterId = request.getRequestedByAdminId();
    if (requesterId != null && requesterId == adminId) {
      throw new BusinessException(
          PlatformErrorCode.APPROVER_SAME_AS_REQUESTER,
          "approver must differ from requester (four-eyes principle): requestId="
              + requestId
              + ", adminId="
              + adminId);
    }
    request.setStatus(Status.REJECTED);
    request.setProcessedByAdminId(adminId);
    request.setProcessedAt(OffsetDateTime.now());
    request.setErrorMessage(reason);
    return requestRepository.save(request);
  }

  public PltProvisioningRequest updateProvisioningRequestStatus(
      Long requestId, Status status, Integer currentStep, String errorMessage) {

    if (status == null) {
      throw new BadRequestException(SystemErrorCode.INVALID_ARGUMENT, "status is required");
    }
    PltProvisioningRequest request = requireRequest(requestId);

    if (request.getStatus() == Status.COMPLETED) {
      log.info(
          "[provisioning] request already in terminal state (COMPLETED), idempotent skip of re-entrant status update: requestId={}, targetStatus={}, step={}",
          requestId,
          status,
          currentStep);
      return request;
    }

    if (request.getStatus() == Status.FAILED && status == Status.FAILED) {
      log.info(
          "[provisioning] request already FAILED, idempotent skip of re-marking FAILED on step re-entry: requestId={}, step={}",
          requestId,
          currentStep);
      return request;
    }

    validateStateTransition(request.getStatus(), status);

    request.setStatus(status);
    if (errorMessage != null) {
      request.setErrorMessage(errorMessage);
    }
    if (status == Status.COMPLETED || status == Status.FAILED) {
      request.setProcessedAt(OffsetDateTime.now());
    }

    if (currentStep != null) {
      request.setPayload(buildPayloadWithStep(request, jackson, currentStep, errorMessage));
    }
    return requestRepository.save(request);
  }

  public PltProvisioningRequest reportBusinessStatus(
      Long requestId, Status status, Integer currentStep, String detail) {

    OptimisticLockingFailureException lastConflict = null;
    for (int attempt = 1; attempt <= 3; attempt++) {
      try {
        return doReportBusinessStatus(requestId, status, currentStep, detail);
      } catch (OptimisticLockingFailureException e) {
        lastConflict = e;
        log.info(
            "[provisioning] business-status concurrent modification, retrying ({}/3): requestId={}",
            attempt,
            requestId);
      }
    }
    PltProvisioningRequest latest = requireRequest(requestId);
    throw new ConflictException(
        SystemErrorCode.CONCURRENT_MODIFICATION,
        "provisioning request was concurrently modified by another request, current status: "
            + latest.getStatus(),
        lastConflict);
  }

  private PltProvisioningRequest doReportBusinessStatus(
      Long requestId, Status status, Integer currentStep, String detail) {
    PltProvisioningRequest request = requireRequest(requestId);

    if (request.getRequestType() != RequestType.CREATE_TENANT) {
      log.info(
          "[provisioning] business-status rejected, request is not a CREATE_TENANT provisioning"
              + " request: requestId={}, requestType={}",
          requestId,
          request.getRequestType());
      throw new BusinessException(
          PlatformErrorCode.PROVISIONING_BUSINESS_REQUEST_TYPE_INVALID,
          "business status report only serves CREATE_TENANT requests: id="
              + requestId
              + ", type="
              + request.getRequestType());
    }

    if (request.getStatus() == Status.COMPLETED && status == Status.COMPLETED) {
      log.info(
          "[provisioning] business-status COMPLETED ignored, request already COMPLETED"
              + " (idempotent replay): requestId={}",
          requestId);
      return request;
    }

    if (request.getStatus() == Status.TRIGGERED && status == Status.IN_PROGRESS) {
      if (currentStep != null) {
        request.setPayload(buildPayloadWithStep(request, jackson, currentStep, null));
      }
      if (detail != null) {
        request.setErrorMessage(detail);
      }

      PltProvisioningRequest saved = requestRepository.saveAndFlush(request);
      log.info(
          "[provisioning] business-status progress-only report while TRIGGERED (status"
              + " unchanged): requestId={}, tenantCode={}, step={}",
          requestId,
          request.getTenantCode(),
          currentStep);
      return saved;
    }

    if (!isLegalTransition(request.getStatus(), status)) {
      log.info(
          "[provisioning] business-status rejected, illegal transition: requestId={}, from={}, to={}",
          requestId,
          request.getStatus(),
          status);
      throw new BusinessException(
          PlatformErrorCode.TENANT_STATUS_INVALID,
          String.format(
              "illegal business status transition: %s → %s (requestId=%d)",
              request.getStatus(), status, requestId));
    }

    request.setStatus(status);
    if (detail != null) {
      request.setErrorMessage(detail);
    }
    if (status == Status.COMPLETED || status == Status.FAILED) {
      request.setProcessedAt(OffsetDateTime.now());
    }
    if (currentStep != null) {
      request.setPayload(buildPayloadWithStep(request, jackson, currentStep, null));
    }

    PltProvisioningRequest saved = requestRepository.saveAndFlush(request);
    log.info(
        "[provisioning] business-status reported: requestId={}, tenantCode={}, status={}, step={}",
        requestId,
        request.getTenantCode(),
        status,
        currentStep);
    return saved;
  }

  public PltProvisioningRequest triggerBusinessProvisioning(Long requestId) {

    int claimed =
        requestRepository.claimTriggered(
            requestId,
            Status.TRIGGERED,
            RequestType.CREATE_TENANT,
            TRIGGERABLE_STATUSES,
            OffsetDateTime.now());
    if (claimed == 0) {

      PltProvisioningRequest latest = requireRequest(requestId);
      if (latest.getStatus() == Status.TRIGGERED) {
        log.info(
            "[provisioning] trigger claim lost, request already triggered: requestId={},"
                + " tenantCode={}",
            requestId,
            latest.getTenantCode());
        throw new BusinessException(
            PlatformErrorCode.TENANT_STATUS_INVALID,
            "already triggered (claimed by another trigger): id=" + requestId);
      }
      log.info(
          "[provisioning] trigger rejected, request not triggerable: requestId={}, requestType={},"
              + " status={}",
          requestId,
          latest.getRequestType(),
          latest.getStatus());
      throw new BusinessException(
          PlatformErrorCode.PROVISIONING_REQUEST_INVALID_STATUS,
          "only approved/in_progress create_tenant requests can be triggered, current: type="
              + latest.getRequestType()
              + ", status="
              + latest.getStatus());
    }

    PltProvisioningRequest saved = requireRequest(requestId);
    log.info(
        "[provisioning] business provisioning triggered (claimed): requestId={}, tenantCode={}",
        requestId,
        saved.getTenantCode());
    return saved;
  }

  public PltProvisioningRequest retryBusinessProvisioning(Long requestId) {

    int reset;
    try {
      reset =
          requestRepository.resetTriggeredToInProgress(
              requestId, Status.TRIGGERED, Status.IN_PROGRESS, OffsetDateTime.now());
    } catch (DataIntegrityViolationException e) {

      if (e.getMessage() != null && e.getMessage().contains("uk_plt_prov_req_open_tenant")) {
        throw new ConflictException(
            PlatformErrorCode.PROVISIONING_REQUEST_OPEN_EXISTS,
            "another open provisioning request blocks provisioning retry: id=" + requestId,
            e);
      }
      throw e;
    }
    if (reset == 0) {

      PltProvisioningRequest latest = requireRequest(requestId);
      log.info(
          "[provisioning] retry rejected, request not triggered: requestId={}, status={}",
          requestId,
          latest.getStatus());
      throw new BusinessException(
          PlatformErrorCode.PROVISIONING_REQUEST_INVALID_STATUS,
          "only triggered can be retried, current: " + latest.getStatus());
    }

    PltProvisioningRequest saved = requireRequest(requestId);

    PltTenant tenant =
        tenantRepository
            .findForUpdate(saved.getTenantCode())
            .orElseThrow(
                () ->
                    new NotFoundException(
                        PlatformErrorCode.TENANT_NOT_FOUND,
                        "tenant not found for provisioning retry: " + saved.getTenantCode()));
    if (tenant.getDeletedAt() != null || !"active".equals(tenant.getStatus())) {
      throw new BusinessException(
          PlatformErrorCode.TENANT_STATUS_INVALID,
          "tenant must be active for provisioning retry: code="
              + saved.getTenantCode()
              + ", status="
              + tenant.getStatus());
    }

    publishTenantProvisioned(saved.getTenantCode(), saved.getId(), tenant.getBrandConfig());
    log.info(
        "[provisioning] business provisioning retry: requestId={}, tenantCode={}",
        requestId,
        saved.getTenantCode());
    return saved;
  }

  public void publishTenantProvisioned(String tenantCode, Long requestId, JsonNode brandConfig) {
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
        "[provisioning] published tenant.provisioned: tenantCode={}, requestId={}",
        tenantCode,
        requestId);
  }

  public PltProvisioningRequest reopenForReconcile(Long requestId) {
    PltProvisioningRequest request =
        requestRepository
            .findForUpdate(requestId)
            .orElseThrow(
                () ->
                    new BusinessException(
                        PlatformErrorCode.PROVISIONING_REQUEST_NOT_FOUND,
                        "provisioning request not found: id=" + requestId));
    if (request.getRequestType() != RequestType.CREATE_TENANT) {
      throw new BusinessException(
          PlatformErrorCode.PROVISIONING_BUSINESS_REQUEST_TYPE_INVALID,
          "reconcile reopen only serves CREATE_TENANT requests: id=" + requestId);
    }
    PltTenant tenant =
        tenantRepository
            .findForUpdate(request.getTenantCode())
            .orElseThrow(
                () ->
                    new NotFoundException(
                        PlatformErrorCode.TENANT_NOT_FOUND,
                        "tenant not found for reconcile reopen: " + request.getTenantCode()));
    if (tenant.getDeletedAt() != null || !"active".equals(tenant.getStatus())) {
      throw new BusinessException(
          PlatformErrorCode.TENANT_STATUS_INVALID,
          "tenant must be active for reconcile reopen: code="
              + request.getTenantCode()
              + ", status="
              + tenant.getStatus());
    }
    Status current = request.getStatus();
    if (current == Status.IN_PROGRESS || current == Status.APPROVED) {
      return request;
    }
    if (current != Status.COMPLETED && current != Status.FAILED) {
      throw new BusinessException(
          PlatformErrorCode.TENANT_STATUS_INVALID,
          "reconcile reopen requires a completed/failed/open create request: id=" + requestId);
    }
    if (requestRepository.existsByTenantCodeAndStatusIn(request.getTenantCode(), OPEN_STATUSES)) {
      throw new BusinessException(
          PlatformErrorCode.PROVISIONING_REQUEST_OPEN_EXISTS,
          "another open provisioning request blocks reconcile reopen: id=" + requestId);
    }
    request.setStatus(Status.IN_PROGRESS);
    request.setPayload(buildPayloadWithStep(request, jackson, 3, null));
    try {
      PltProvisioningRequest saved = requestRepository.saveAndFlush(request);
      log.info(
          "[provisioning] reconcile reopen accepted: requestId={}, from={}, to=in_progress",
          requestId,
          current);
      return saved;
    } catch (DataIntegrityViolationException e) {
      if (e.getMessage() != null && e.getMessage().contains("uk_plt_prov_req_open_tenant")) {
        throw new ConflictException(
            PlatformErrorCode.PROVISIONING_REQUEST_OPEN_EXISTS,
            "another open provisioning request blocks reconcile reopen: id=" + requestId,
            e);
      }
      throw e;
    }
  }

  private static void validateStateTransition(Status from, Status to) {
    if (!isLegalTransition(from, to)) {
      throw new BusinessException(
          PlatformErrorCode.PROVISIONING_REQUEST_INVALID_STATUS,
          String.format("invalid state transition: %s → %s", from, to));
    }
  }

  private static boolean isLegalTransition(Status from, Status to) {
    return switch (from) {
      case PENDING -> to == Status.APPROVED || to == Status.REJECTED;
      case APPROVED -> to == Status.IN_PROGRESS || to == Status.FAILED;
      case IN_PROGRESS -> to == Status.IN_PROGRESS || to == Status.COMPLETED || to == Status.FAILED;

      case TRIGGERED -> to == Status.COMPLETED || to == Status.FAILED;
      case FAILED -> to == Status.IN_PROGRESS;
      case COMPLETED, REJECTED -> false;
    };
  }

  private static JsonNode buildPayloadWithStep(
      PltProvisioningRequest request, Jackson jackson, int currentStep, String errorMessage) {
    JsonNode base = request.getPayload();
    ObjectNode node =
        (base != null && base.isObject())
            ? (ObjectNode) base
            : jackson.objectMapper().createObjectNode();
    node.put("currentStep", currentStep);
    if (errorMessage != null && !errorMessage.isBlank()) {
      node.put("errorMessage", errorMessage);
    }
    return node;
  }

  public PltProvisioningRequest getProvisioningRequest(Long requestId) {
    return requireRequest(requestId);
  }

  public List<PltProvisioningRequest> listProvisioningRequests(
      Status status, RequestType requestType) {
    if (status == null && requestType == null) {
      return requestRepository.findAll();
    }
    if (status != null && requestType != null) {
      return requestRepository.findByStatusAndRequestType(status, requestType);
    }
    if (status != null) {
      return requestRepository.findByStatus(status);
    }
    return requestRepository.findByRequestType(requestType);
  }

  public List<PltProvisioningRequest> listProvisioningRequestsByTenant(
      String tenantCode, Status status) {
    return requestRepository.findByTenantCode(tenantCode).stream()
        .filter(request -> status == null || request.getStatus() == status)
        .sorted(Comparator.comparing(PltProvisioningRequest::getId).reversed())
        .toList();
  }

  public static Integer currentStepOf(PltProvisioningRequest request) {
    JsonNode payload = request.getPayload();
    if (payload != null
        && payload.has("currentStep")
        && payload.get("currentStep").canConvertToInt()) {
      return payload.get("currentStep").asInt();
    }
    return null;
  }

  private PltProvisioningRequest requireRequest(Long requestId) {
    return requestRepository
        .findById(requestId)
        .orElseThrow(
            () ->
                new BusinessException(
                    PlatformErrorCode.PROVISIONING_REQUEST_NOT_FOUND,
                    "provisioning request not found: id=" + requestId));
  }

  @SuppressWarnings("PMD.GuardLogStatement")
  private String extractTenantName(PltProvisioningRequest request) {
    String name = request.getTenantName();
    if (name != null && !name.isBlank()) {
      return name;
    }

    log.warn(
        "[provisioning] tenantName not persisted, falling back to tenantCode, requestId={}, tenantCode={}",
        request.getId(),
        request.getTenantCode());
    return request.getTenantCode();
  }

  private void triggerWorkflowAfterCommit(ProvisioningInput input) {
    log.info(
        "[provisioning] Registering afterCommit callback for workflow trigger: tenantCode={}, requestId={}",
        input.tenantCode(),
        input.requestId());
    TransactionSynchronizationManager.registerSynchronization(
        new TransactionSynchronization() {
          @Override
          public void afterCommit() {
            log.info(
                "[provisioning] afterCommit fired, triggering workflow: tenantCode={}, requestId={}",
                input.tenantCode(),
                input.requestId());
            triggerWorkflow(input);
          }
        });
  }

  private void triggerWorkflow(ProvisioningInput input) {
    log.info(
        "[provisioning] triggerWorkflow called: tenantCode={}, requestId={}",
        input.tenantCode(),
        input.requestId());
    HatchetClient client = hatchetClientProvider.getIfAvailable();
    log.info("[provisioning] triggerWorkflow: client={}", client != null ? "available" : "null");
    if (client == null) {
      log.warn(
          "[provisioning] HatchetClient not available, skipping workflow trigger: tenantCode={}, requestId={}",
          input.tenantCode(),
          input.requestId());
      return;
    }
    log.info(
        "[provisioning] Triggering workflow: name={}, tenantCode={}, requestId={}",
        IDENTITY_PROVISION_WORKFLOW_NAME,
        input.tenantCode(),
        input.requestId());
    try {
      client.trigger(IDENTITY_PROVISION_WORKFLOW_NAME).withInput(input).run();
      log.info(
          "[provisioning] Workflow triggered successfully: tenantCode={}, requestId={}",
          input.tenantCode(),
          input.requestId());
    } catch (RuntimeException e) {
      log.error(
          "[provisioning] Workflow trigger failed: tenantCode={}, requestId={}, error={}",
          input.tenantCode(),
          input.requestId(),
          e.getMessage(),
          e);
      throw e;
    }
  }
}
