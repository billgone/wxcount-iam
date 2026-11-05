/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.user;

import com.wxcount.common.page.PageQuery;
import com.wxcount.common.page.PageResult;
import com.wxcount.framework.tenant.TenantContext;
import com.wxcount.iam.core.framework.iam.IamUserContext;
import com.wxcount.iam.core.framework.web.CurrentUser;
import com.wxcount.iam.sdk.api.iam.IamUserApi;
import com.wxcount.iam.sdk.dto.iam.user.InviteAcceptRequest;
import com.wxcount.iam.sdk.dto.iam.user.InviteRequest;
import com.wxcount.iam.sdk.dto.iam.user.RegisterRequest;
import com.wxcount.iam.sdk.dto.iam.user.RegisterResponse;
import com.wxcount.iam.sdk.dto.iam.user.ResetPasswordResponse;
import com.wxcount.iam.sdk.dto.iam.user.UpdateUserStatusRequest;
import com.wxcount.iam.sdk.dto.iam.user.UserDirectoryResponse;
import com.wxcount.iam.sdk.dto.iam.user.UserInfoResponse;
import com.wxcount.iam.sdk.enums.UserStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController

@SuppressWarnings("PMD.TooManyMethods")
public class UserController implements IamUserApi {

  private final IamUserApi userApi;
  private final TenantContext tenantContext;

  public UserController(IamUserApi userApi, TenantContext tenantContext) {
    this.userApi = userApi;
    this.tenantContext = tenantContext;
  }

  @Override
  public RegisterResponse register(RegisterRequest request) {
    return userApi.register(request);
  }

  @Override
  public UserInfoResponse getUserInfo(String userId) {
    return userApi.getUserInfo(userId);
  }

  @Override
  public com.wxcount.iam.sdk.dto.iam.user.MyPermissionsResponse myPermissions(String userId) {
    return userApi.myPermissions(userId);
  }

  @Override
  public PageResult<UserDirectoryResponse> listUsers(
      String keyword, UserStatus status, PageQuery query) {
    return userApi.listUsers(keyword, status, query);
  }

  @Override
  public UserDirectoryResponse getUser(String id) {
    return userApi.getUser(id);
  }

  @Override
  public String invite(InviteRequest request, String inviterId) {
    return userApi.invite(request, inviterId);
  }

  @Override
  public RegisterResponse acceptInvite(InviteAcceptRequest request) {
    return userApi.acceptInvite(request);
  }

  @Override
  public void updateUserStatus(String id, UpdateUserStatusRequest request) {
    userApi.updateUserStatus(id, request);
  }

  @Override
  public ResetPasswordResponse resetPassword(String id) {
    return userApi.resetPassword(id);
  }

  @Override
  public void deleteUser(String id) {
    userApi.deleteUser(id);
  }

  @Operation(operationId = "registerEndpoint")
  @PostMapping(
      value = "/api/iam/register",
      consumes = MediaType.APPLICATION_JSON_VALUE,
      produces = MediaType.APPLICATION_JSON_VALUE)
  @ResponseStatus(HttpStatus.CREATED)
  public RegisterResponse registerEndpoint(@Valid @RequestBody RegisterRequest request) {
    tenantContext.setCurrentTenantCode(request.tenantCode());
    try {
      return register(request);
    } finally {
      tenantContext.clear();
    }
  }

  @Operation(operationId = "userinfo")
  @GetMapping(value = "/api/iam/userinfo", produces = MediaType.APPLICATION_JSON_VALUE)
  public UserInfoResponse userinfo(@Parameter(hidden = true) @CurrentUser IamUserContext ctx) {
    return getUserInfo(ctx.getUserId());
  }

  @Operation(operationId = "myPermissions")
  @GetMapping(value = "/api/iam/users/me/permissions", produces = MediaType.APPLICATION_JSON_VALUE)
  public com.wxcount.iam.sdk.dto.iam.user.MyPermissionsResponse myPermissions(
      @Parameter(hidden = true) @CurrentUser IamUserContext ctx) {
    return userApi.myPermissions(ctx.getUserId());
  }

  @Operation(operationId = "list2")
  @GetMapping(value = "/api/iam/users", produces = MediaType.APPLICATION_JSON_VALUE)
  @PreAuthorize(
      "@aclAuthz.hasOnRoot('IAM_USER_VIEW', T(com.wxcount.iam.core.acl.ResourceType).IAM_USER)")
  public PageResult<UserDirectoryResponse> list(
      @RequestParam(required = false) String keyword,
      @RequestParam(required = false) UserStatus status,
      @RequestParam(required = false, defaultValue = "1") int page,
      @RequestParam(required = false, defaultValue = "20") int size) {
    return listUsers(keyword, status, new PageQuery(page, size));
  }

  @Operation(operationId = "get2")
  @GetMapping(value = "/api/iam/users/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
  @PreAuthorize("@aclAuthz.hasOnUser('IAM_USER_VIEW', #id)")
  public UserDirectoryResponse get(@PathVariable String id) {
    return getUser(id);
  }

  @Operation(operationId = "inviteEndpoint")
  @PostMapping(value = "/api/iam/users/invite", produces = MediaType.APPLICATION_JSON_VALUE)
  @PreAuthorize(
      "@aclAuthz.hasOnTeamScope('IAM_USER_INVITE', T(com.wxcount.iam.core.acl.ResourceType).IAM_USER,"
          + " #request.teamId)")
  public Map<String, String> inviteEndpoint(
      @Parameter(hidden = true) @CurrentUser IamUserContext ctx,
      @Valid @RequestBody InviteRequest request) {
    String token = invite(request, ctx.getUserId());
    return Map.of("token", token);
  }

  @Operation(operationId = "inviteAccept")
  @PostMapping(
      value = "/api/iam/users/invite/accept",
      consumes = MediaType.APPLICATION_JSON_VALUE,
      produces = MediaType.APPLICATION_JSON_VALUE)
  @ResponseStatus(HttpStatus.CREATED)
  public RegisterResponse inviteAccept(@Valid @RequestBody InviteAcceptRequest request) {

    tenantContext.setCurrentTenantCode(request.tenantCode());
    try {
      return acceptInvite(request);
    } finally {
      tenantContext.clear();
    }
  }

  @Operation(operationId = "updateStatus")
  @PutMapping(value = "/api/iam/users/{id}/status", consumes = MediaType.APPLICATION_JSON_VALUE)
  @PreAuthorize("@aclAuthz.hasOnUser('IAM_USER_MANAGE', #id)")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void updateStatus(
      @PathVariable String id, @Valid @RequestBody UpdateUserStatusRequest request) {
    updateUserStatus(id, request);
  }

  @Operation(operationId = "resetPasswordEndpoint")
  @PostMapping(
      value = "/api/iam/users/{id}/reset-password",
      produces = MediaType.APPLICATION_JSON_VALUE)
  @PreAuthorize("@aclAuthz.hasOnUser('IAM_USER_RESET_PASSWORD', #id)")
  public ResetPasswordResponse resetPasswordEndpoint(@PathVariable String id) {
    return resetPassword(id);
  }

  @Operation(operationId = "deleteUser")
  @DeleteMapping("/api/iam/users/{id}")
  @PreAuthorize("@aclAuthz.hasOnUser('IAM_USER_MANAGE', #id)")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void deleteUserEndpoint(@PathVariable String id) {
    deleteUser(id);
  }
}
