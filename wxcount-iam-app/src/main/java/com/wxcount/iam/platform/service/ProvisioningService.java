/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MIT
 */
package com.wxcount.iam.platform.service;

import com.wxcount.common.error.SystemErrorCode;
import com.wxcount.common.exception.BadRequestException;
import com.wxcount.common.exception.BusinessException;
import com.wxcount.common.exception.ConflictException;
import com.wxcount.common.json.Jackson;
import com.wxcount.hatchet.sdk.HatchetClient;
import com.wxcount.iam.platform.dto.BusinessProvisionInput;
import com.wxcount.iam.platform.dto.ProvisioningInput;
import com.wxcount.iam.platform.entity.PltProvisioningRequest;
import com.wxcount.iam.platform.entity.PltProvisioningRequest.RequestType;
import com.wxcount.iam.platform.entity.PltProvisioningRequest.Status;
import com.wxcount.iam.platform.error.PlatformErrorCode;
import com.wxcount.iam.platform.repository.PltProvisioningRequestRepository;
import com.wxcount.iam.platform.repository.PltTenantRepository;
import java.time.OffsetDateTime;
import java.util.List;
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

  public static final String BUSINESS_PROVISION_WORKFLOW_NAME = "provision-tenant-business";

  private static final List<Status> OPEN_STATUSES =
      List.of(Status.PENDING, Status.APPROVED, Status.IN_PROGRESS);

  private final PltProvisioningRequestRepository requestRepository;
  private final PltTenantRepository tenantRepository;
  private final ObjectProvider<HatchetClient> hatchetClientProvider;
  private final Jackson jackson;
  private final ProvisioningTriggerGuardService triggerGuardService;

  public ProvisioningService(
      PltProvisioningRequestRepository requestRepository,
      PltTenantRepository tenantRepository,
      ObjectProvider<HatchetClient> hatchetClientProvider,
      Jackson jackson,
      ProvisioningTriggerGuardService triggerGuardService) {
    this.requestRepository = requestRepository;
    this.tenantRepository = tenantRepository;
    this.hatchetClientProvider = hatchetClientProvider;
    this.jackson = jackson;
    this.triggerGuardService = triggerGuardService;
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

  public Long findOpenRequestIdByTenantCode(String tenantCode) {
    return requestRepository
        .findTopByTenantCodeAndStatusInOrderByIdDesc(
            tenantCode, List.of(Status.APPROVED, Status.IN_PROGRESS))
        .map(PltProvisioningRequest::getId)
        .orElse(null);
  }

  public PltProvisioningRequest rejectProvisioningRequest(
      Long requestId, long adminId, String reason) {
    PltProvisioningRequest request = requireRequest(requestId);
    if (request.getStatus() != Status.PENDING) {
      throw new BusinessException(
          PlatformErrorCode.PROVISIONING_REQUEST_INVALID_STATUS,
          "only PENDING status can be rejected, current: " + request.getStatus());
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
    PltProvisioningRequest request = requireRequest(requestId);

    if (request.getStatus() == Status.COMPLETED && status == Status.COMPLETED) {
      log.info(
          "[provisioning] business-status COMPLETED ignored, request already COMPLETED"
              + " (idempotent replay): requestId={}",
          requestId);
      return request;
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
    PltProvisioningRequest saved = requestRepository.save(request);
    log.info(
        "[provisioning] business-status reported: requestId={}, tenantCode={}, status={}, step={}",
        requestId,
        request.getTenantCode(),
        status,
        currentStep);
    return saved;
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

  public void triggerBusinessWorkflow(BusinessProvisionInput input) {
    if (!triggerGuardService.claimBusinessTrigger(input.requestId())) {
      log.info(
          "[provisioning] business trigger already claimed or progress advanced, skipping: tenantCode={}, requestId={}",
          input.tenantCode(),
          input.requestId());
      return;
    }
    HatchetClient client = hatchetClientProvider.getIfAvailable();
    if (client == null) {
      triggerGuardService.releaseBusinessTriggerClaim(input.requestId());
      log.warn(
          "[provisioning] HatchetClient not available, skipping business workflow trigger: tenantCode={}, requestId={}",
          input.tenantCode(),
          input.requestId());
      return;
    }
    log.info(
        "[provisioning] Triggering business workflow: name={}, tenantCode={}, requestId={}",
        BUSINESS_PROVISION_WORKFLOW_NAME,
        input.tenantCode(),
        input.requestId());
    try {
      client.trigger(BUSINESS_PROVISION_WORKFLOW_NAME).withInput(input).run();
      log.info(
          "[provisioning] Business workflow triggered successfully: tenantCode={}, requestId={}",
          input.tenantCode(),
          input.requestId());
    } catch (RuntimeException e) {
      triggerGuardService.releaseBusinessTriggerClaim(input.requestId());
      log.error(
          "[provisioning] Business workflow trigger failed (claim released, reconcile will retry):"
              + " tenantCode={}, requestId={}, error={}",
          input.tenantCode(),
          input.requestId(),
          e.getMessage(),
          e);
      throw e;
    }
  }
}
