/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MIT
 */
package com.wxcount.iam.platform.web;

import com.wxcount.iam.platform.entity.PltProvisioningRequest;
import com.wxcount.iam.platform.entity.PltProvisioningRequest.RequestType;
import com.wxcount.iam.platform.entity.PltProvisioningRequest.Status;
import com.wxcount.iam.platform.service.ProvisioningFacade;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.time.OffsetDateTime;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.databind.JsonNode;

@RestController
@Slf4j
@RequestMapping(
    value = "/api/platform/provisioning/requests",
    produces = MediaType.APPLICATION_JSON_VALUE)
public class ProvisioningController {

  static final int TOTAL_STEPS = 12;

  private final ProvisioningFacade provisioningFacade;

  public ProvisioningController(ProvisioningFacade provisioningFacade) {
    this.provisioningFacade = provisioningFacade;
  }

  @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
  @ResponseStatus(HttpStatus.CREATED)
  public ProvisioningResponse create(@Valid @RequestBody CreateProvisioningRequest dto) {

    PltProvisioningRequest request =
        provisioningFacade.createProvisioningRequest(
            dto.requestedByAdminId(),
            dto.tenantCode(),
            dto.tenantName(),
            dto.requestType(),
            dto.payload());
    return ProvisioningResponse.from(request);
  }

  @GetMapping("/{id}")
  public ProvisioningResponse get(@PathVariable Long id) {
    return ProvisioningResponse.from(provisioningFacade.getProvisioningRequest(id));
  }

  @GetMapping
  public List<ProvisioningResponse> list(
      @RequestParam(required = false) Status status,
      @RequestParam(required = false) RequestType requestType) {
    return provisioningFacade.listProvisioningRequests(status, requestType).stream()
        .map(ProvisioningResponse::from)
        .toList();
  }

  @PutMapping("/{id}/approve")
  public ProvisioningResponse approve(
      @PathVariable Long id, @RequestBody(required = false) ApproveRequest dto) {

    long adminId = dto == null || dto.processedByAdminId() == null ? 0L : dto.processedByAdminId();
    if (adminId == 0L) {

      log.warn("approveProvisioningRequest: adminId=0 (unauthenticated access), id={}", id);
    }
    return ProvisioningResponse.from(provisioningFacade.approveProvisioningRequest(id, adminId));
  }

  @PutMapping("/{id}/reject")
  public ProvisioningResponse reject(
      @PathVariable Long id, @RequestBody(required = false) RejectRequest dto) {

    long adminId = dto == null || dto.processedByAdminId() == null ? 0L : dto.processedByAdminId();
    if (adminId == 0L) {

      log.warn("rejectProvisioningRequest: adminId=0 (unauthenticated access), id={}", id);
    }
    String reason = dto == null ? null : dto.reason();
    return ProvisioningResponse.from(
        provisioningFacade.rejectProvisioningRequest(id, adminId, reason));
  }

  public record CreateProvisioningRequest(
      @NotNull Long requestedByAdminId,
      @NotBlank
          @Pattern(regexp = "^[a-z][a-z0-9_]{0,63}$", message = "{plt.prov.tenant_code.pattern}")
          String tenantCode,
      @NotBlank String tenantName,
      @NotNull RequestType requestType,
      JsonNode payload) {}

  public record ApproveRequest(Long processedByAdminId) {}

  public record RejectRequest(Long processedByAdminId, String reason) {}

  public record ProvisioningResponse(
      Long id,
      String tenantCode,
      String tenantName,
      RequestType requestType,
      Status status,
      JsonNode payload,
      Integer currentStep,
      Integer totalSteps,
      Long requestedByAdminId,
      Long processedByAdminId,
      OffsetDateTime processedAt,
      String errorMessage) {
    public static ProvisioningResponse from(PltProvisioningRequest request) {
      Integer currentStep = null;
      JsonNode payload = request.getPayload();
      if (payload != null
          && payload.has("currentStep")
          && payload.get("currentStep").canConvertToInt()) {
        currentStep = payload.get("currentStep").asInt();
      }
      return new ProvisioningResponse(
          request.getId(),
          request.getTenantCode(),
          request.getTenantName(),
          request.getRequestType(),
          request.getStatus(),
          request.getPayload(),
          currentStep,
          TOTAL_STEPS,
          request.getRequestedByAdminId(),
          request.getProcessedByAdminId(),
          request.getProcessedAt(),
          request.getErrorMessage());
    }
  }
}
