/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.web.internal;

import com.wxcount.common.error.SystemErrorCode;
import com.wxcount.common.exception.BadRequestException;
import com.wxcount.common.exception.BusinessException;
import com.wxcount.iam.platform.entity.PltConfig;
import com.wxcount.iam.platform.entity.PltProvisioningRequest;
import com.wxcount.iam.platform.entity.PltProvisioningRequest.Status;
import com.wxcount.iam.platform.entity.PltTenant;
import com.wxcount.iam.platform.error.PlatformErrorCode;
import com.wxcount.iam.platform.facade.BusinessSystemApiFacade;
import com.wxcount.iam.platform.service.ProvisioningService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.databind.JsonNode;

@RestController
@RequestMapping(value = "/internal", produces = MediaType.APPLICATION_JSON_VALUE)
public class BusinessSystemApiController {

  private static final Set<Status> BUSINESS_STATUSES =
      Set.of(Status.IN_PROGRESS, Status.COMPLETED, Status.FAILED);

  private final BusinessSystemApiFacade businessSystemApiFacade;

  public BusinessSystemApiController(BusinessSystemApiFacade businessSystemApiFacade) {
    this.businessSystemApiFacade = businessSystemApiFacade;
  }

  @GetMapping("/tenants/{code}")
  @Operation(operationId = "internalFindTenant")
  public TenantDto getTenant(@PathVariable String code) {
    return TenantDto.from(businessSystemApiFacade.getTenant(code));
  }

  @GetMapping("/tenants")
  @Operation(operationId = "internalListTenants")
  public List<TenantDto> listTenants(@RequestParam(required = false) String status) {
    return businessSystemApiFacade.listTenants(status).stream().map(TenantDto::from).toList();
  }

  @GetMapping("/platform-config")
  @Operation(operationId = "internalListPlatformConfig")
  public List<PlatformConfigDto> listPlatformConfigs() {
    return businessSystemApiFacade.listPlatformConfigs().stream()
        .map(PlatformConfigDto::from)
        .toList();
  }

  @GetMapping("/provisioning/requests")
  @Operation(operationId = "internalListProvisioningRequests")
  public List<ProvisioningRequestDto> listProvisioningRequests(
      @ParameterObject @Valid ProvisioningRequestsQuery query) {
    return businessSystemApiFacade
        .listProvisioningRequestsByTenant(query.tenantCode(), parseStatusFilter(query.status()))
        .stream()
        .map(ProvisioningRequestDto::from)
        .toList();
  }

  private static Status parseStatusFilter(String raw) {
    if (raw == null || raw.isBlank()) {
      return null;
    }
    String normalized = raw.trim().toLowerCase(Locale.ROOT);
    for (Status status : Status.values()) {
      if (status.getDbValue().equals(normalized)) {
        return status;
      }
    }
    throw new BadRequestException(
        SystemErrorCode.INVALID_ARGUMENT,
        "unknown provisioning request status filter: "
            + raw
            + " (expected one of pending/approved/rejected/in_progress/triggered/completed/failed)");
  }

  @PostMapping(
      path = "/provisioning/{requestId}/business-status",
      consumes = MediaType.APPLICATION_JSON_VALUE)
  @ResponseStatus(HttpStatus.NO_CONTENT)
  @Operation(operationId = "internalReportBusinessStatus")
  public void reportBusinessStatus(
      @PathVariable Long requestId, @Valid @RequestBody BusinessStatusRequest request) {
    businessSystemApiFacade.reportBusinessStatus(
        requestId, parseBusinessStatus(request.status()), request.currentStep(), request.detail());
  }

  @PostMapping("/provisioning/{requestId}/reconcile-reopen")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  @Operation(operationId = "internalReopenProvisioningForReconcile")
  public void reopenForReconcile(@PathVariable Long requestId) {
    businessSystemApiFacade.reopenForReconcile(requestId);
  }

  @PostMapping("/provisioning/requests/{requestId}/trigger")
  @Operation(operationId = "internalTriggerBusinessProvisioning")
  public ResponseEntity<Map<String, Object>> triggerBusinessProvisioning(
      @PathVariable Long requestId) {
    PltProvisioningRequest request = businessSystemApiFacade.triggerBusinessProvisioning(requestId);

    return ResponseEntity.ok(
        Map.of("requestId", request.getId(), "status", Status.TRIGGERED.getDbValue()));
  }

  @PostMapping("/provisioning/requests/{requestId}/retry")
  @Operation(operationId = "internalRetryBusinessProvisioning")
  public ResponseEntity<Map<String, Object>> retryBusinessProvisioning(
      @PathVariable Long requestId) {
    PltProvisioningRequest request = businessSystemApiFacade.retryBusinessProvisioning(requestId);

    return ResponseEntity.ok(
        Map.of("requestId", request.getId(), "status", Status.IN_PROGRESS.getDbValue()));
  }

  private static Status parseBusinessStatus(String raw) {
    String normalized = raw.trim().toLowerCase(Locale.ROOT);
    for (Status status : BUSINESS_STATUSES) {
      if (status.getDbValue().equals(normalized)) {
        return status;
      }
    }
    throw new BusinessException(
        PlatformErrorCode.PROVISIONING_BUSINESS_STATUS_INVALID,
        "unknown business status: " + raw + " (only IN_PROGRESS/COMPLETED/FAILED)");
  }

  public record TenantDto(
      String code, String name, String status, JsonNode brandConfig, String billingPlan) {
    public static TenantDto from(PltTenant tenant) {
      return new TenantDto(
          tenant.getCode(),
          tenant.getName(),
          tenant.getStatus(),
          tenant.getBrandConfig(),
          tenant.getBillingPlan());
    }
  }

  public record PlatformConfigDto(String key, JsonNode value, String description) {
    public static PlatformConfigDto from(PltConfig config) {
      return new PlatformConfigDto(
          config.getConfigKey(), config.getConfigValue(), config.getDescription());
    }
  }

  public record ProvisioningRequestsQuery(@NotBlank String tenantCode, String status) {}

  public record ProvisioningRequestDto(
      Long requestId,
      String tenantCode,
      String status,
      String requestType,
      Integer currentStep,
      OffsetDateTime updatedAt) {
    public static ProvisioningRequestDto from(PltProvisioningRequest request) {
      return new ProvisioningRequestDto(
          request.getId(),
          request.getTenantCode(),
          request.getStatus().getDbValue(),
          request.getRequestType().getDbValue(),
          ProvisioningService.currentStepOf(request),
          request.getUpdatedAt());
    }
  }

  public record BusinessStatusRequest(
      @NotBlank String status, Integer currentStep, String detail) {}
}
