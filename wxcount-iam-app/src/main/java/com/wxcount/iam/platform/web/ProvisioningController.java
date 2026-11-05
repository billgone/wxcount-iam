/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.web;

import com.wxcount.common.exception.ForbiddenException;
import com.wxcount.common.exception.UnauthorizedException;
import com.wxcount.iam.platform.auth.PltAdminJwtSupport;
import com.wxcount.iam.platform.entity.PltAdminRole;
import com.wxcount.iam.platform.entity.PltProvisioningRequest;
import com.wxcount.iam.platform.entity.PltProvisioningRequest.RequestType;
import com.wxcount.iam.platform.entity.PltProvisioningRequest.Status;
import com.wxcount.iam.platform.error.PlatformErrorCode;
import com.wxcount.iam.platform.service.ProvisioningFacade;
import com.wxcount.iam.platform.service.ProvisioningService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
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
@RequestMapping(
    value = "/api/platform/provisioning/requests",
    produces = MediaType.APPLICATION_JSON_VALUE)
public class ProvisioningController {

  static final int TOTAL_STEPS = 3;

  private final ProvisioningFacade provisioningFacade;
  private final PltAdminJwtSupport jwtSupport;

  public ProvisioningController(
      ProvisioningFacade provisioningFacade, PltAdminJwtSupport jwtSupport) {
    this.provisioningFacade = provisioningFacade;
    this.jwtSupport = jwtSupport;
  }

  @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
  @ResponseStatus(HttpStatus.CREATED)
  public ProvisioningResponse create(
      @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CreateProvisioningRequest dto) {

    long adminId = requireAdminId(jwt);
    PltProvisioningRequest request =
        provisioningFacade.createProvisioningRequest(
            adminId, dto.tenantCode(), dto.tenantName(), dto.requestType(), dto.payload());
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
  public ProvisioningResponse approve(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
    requireNotOperator(jwt);
    long adminId = requireAdminId(jwt);
    return ProvisioningResponse.from(provisioningFacade.approveProvisioningRequest(id, adminId));
  }

  @PutMapping("/{id}/reject")
  public ProvisioningResponse reject(
      @AuthenticationPrincipal Jwt jwt,
      @PathVariable Long id,
      @RequestBody(required = false) RejectRequest dto) {
    requireNotOperator(jwt);
    long adminId = requireAdminId(jwt);
    String reason = dto == null ? null : dto.reason();
    return ProvisioningResponse.from(
        provisioningFacade.rejectProvisioningRequest(id, adminId, reason));
  }

  private long requireAdminId(Jwt jwt) {
    Long adminId = jwtSupport.adminIdOf(jwt);
    if (adminId == null) {
      throw new UnauthorizedException(PlatformErrorCode.ADMIN_ID_CLAIM_MISSING);
    }
    return adminId;
  }

  private void requireNotOperator(Jwt jwt) {
    if (jwtSupport.roleOf(jwt) == PltAdminRole.OPERATOR) {
      throw new ForbiddenException(PlatformErrorCode.ROLE_REQUIRED_ADMIN);
    }
  }

  public record CreateProvisioningRequest(
      @NotBlank
          @Pattern(regexp = "^[a-z][a-z0-9_]{0,63}$", message = "{plt.prov.tenant_code.pattern}")
          String tenantCode,
      @NotBlank String tenantName,
      @NotNull RequestType requestType,
      JsonNode payload) {}

  public record RejectRequest(String reason) {}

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
