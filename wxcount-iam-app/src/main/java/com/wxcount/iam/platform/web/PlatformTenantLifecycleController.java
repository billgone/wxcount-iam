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
import com.wxcount.iam.platform.error.PlatformErrorCode;
import com.wxcount.iam.platform.facade.TenantLifecycleFacade;
import com.wxcount.iam.sdk.error.IamErrorCode;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/api/platform/tenants", produces = MediaType.APPLICATION_JSON_VALUE)
public class PlatformTenantLifecycleController {

  private final TenantLifecycleFacade tenantLifecycleFacade;
  private final PltAdminJwtSupport jwtSupport;

  public PlatformTenantLifecycleController(
      TenantLifecycleFacade tenantLifecycleFacade, PltAdminJwtSupport jwtSupport) {
    this.tenantLifecycleFacade = tenantLifecycleFacade;
    this.jwtSupport = jwtSupport;
  }

  @DeleteMapping("/{code}")
  public TenantLifecycleResponse deprovision(
      @AuthenticationPrincipal Jwt jwt, @PathVariable String code) {
    requireNotOperator(jwt);
    long adminId = requireAdminId(jwt);
    PltProvisioningRequest request = tenantLifecycleFacade.deprovision(code, adminId);
    return new TenantLifecycleResponse(request.getTenantCode(), "DEPROVISIONING", request.getId());
  }

  @PutMapping("/{code}/disable")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void disable(@AuthenticationPrincipal Jwt jwt, @PathVariable String code) {
    requireNotOperator(jwt);
    long adminId = requireAdminId(jwt);
    tenantLifecycleFacade.disable(code, adminId);
  }

  @PutMapping("/{code}/enable")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void enable(@AuthenticationPrincipal Jwt jwt, @PathVariable String code) {
    requireNotOperator(jwt);
    tenantLifecycleFacade.enable(code);
  }

  private void requireNotOperator(Jwt jwt) {
    if (jwtSupport.roleOf(jwt) == PltAdminRole.OPERATOR) {
      throw new ForbiddenException(PlatformErrorCode.ROLE_REQUIRED_ADMIN);
    }
  }

  private long requireAdminId(Jwt jwt) {
    Long adminId = jwtSupport.adminIdOf(jwt);
    if (adminId == null) {
      throw new UnauthorizedException(IamErrorCode.TOKEN_INVALID);
    }
    return adminId;
  }

  public record TenantLifecycleResponse(
      String tenantCode, String status, Long deprovisionRequestId) {}
}
