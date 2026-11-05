/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.web;

import com.wxcount.common.exception.ForbiddenException;
import com.wxcount.common.exception.UnauthorizedException;
import com.wxcount.iam.platform.auth.PltAdminJwtSupport;
import com.wxcount.iam.platform.entity.PltAdmin;
import com.wxcount.iam.platform.entity.PltAdminRole;
import com.wxcount.iam.platform.error.PlatformErrorCode;
import com.wxcount.iam.platform.facade.PlatformAdminManagementFacade;
import com.wxcount.iam.sdk.error.IamErrorCode;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/api/platform/admins", produces = MediaType.APPLICATION_JSON_VALUE)
public class PlatformAdminController {

  private final PlatformAdminManagementFacade adminManagementFacade;
  private final PltAdminJwtSupport jwtSupport;

  public PlatformAdminController(
      PlatformAdminManagementFacade adminManagementFacade, PltAdminJwtSupport jwtSupport) {
    this.adminManagementFacade = adminManagementFacade;
    this.jwtSupport = jwtSupport;
  }

  @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
  @ResponseStatus(HttpStatus.CREATED)
  public AdminResponse create(
      @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CreateAdminRequest request) {
    requireSuperAdmin(jwt);
    PltAdmin created =
        adminManagementFacade.create(
            request.username(),
            request.email(),
            request.password(),
            PltAdminRole.parse(request.role()));
    return AdminResponse.from(created);
  }

  @GetMapping
  public List<AdminResponse> list(@AuthenticationPrincipal Jwt jwt) {
    requireSuperAdmin(jwt);
    return adminManagementFacade.list().stream().map(AdminResponse::from).toList();
  }

  @PostMapping("/{id}/disable")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void disable(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
    requireSuperAdmin(jwt);
    adminManagementFacade.disable(id, requireAdminId(jwt));
  }

  @PostMapping("/{id}/enable")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void enable(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
    requireSuperAdmin(jwt);
    adminManagementFacade.enable(id);
  }

  @PostMapping("/{id}/password/reset")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void resetPassword(
      @AuthenticationPrincipal Jwt jwt,
      @PathVariable Long id,
      @Valid @RequestBody ResetPasswordRequest request) {
    requireSuperAdmin(jwt);
    adminManagementFacade.resetPassword(id, request.newPassword());
  }

  private void requireSuperAdmin(Jwt jwt) {
    if (!jwtSupport.isSuperAdmin(jwt)) {
      throw new ForbiddenException(PlatformErrorCode.ROLE_REQUIRED_SUPER);
    }
  }

  private long requireAdminId(Jwt jwt) {
    Long adminId = jwtSupport.adminIdOf(jwt);
    if (adminId == null) {
      throw new UnauthorizedException(IamErrorCode.TOKEN_INVALID);
    }
    return adminId;
  }

  public record CreateAdminRequest(
      @NotBlank @Size(max = 64) String username,
      @NotBlank @Email @Size(max = 255) String email,
      @NotBlank @Size(min = 8, max = 128) String password,
      @NotNull @Pattern(regexp = "SUPER_ADMIN|ADMIN|OPERATOR", message = "{plt.admin.role_invalid}")
          String role) {}

  public record ResetPasswordRequest(@NotBlank @Size(min = 8, max = 128) String newPassword) {}

  public record AdminResponse(
      Long id,
      String username,
      String email,
      String role,
      String status,
      boolean mfaEnabled,
      OffsetDateTime lastLoginAt) {
    public static AdminResponse from(PltAdmin a) {
      return new AdminResponse(
          a.getId(),
          a.getUsername(),
          a.getEmail(),
          a.getPltAdminRole().name(),
          a.getStatus(),
          Boolean.TRUE.equals(a.getMfaEnabled()),
          a.getLastLoginAt());
    }
  }
}
