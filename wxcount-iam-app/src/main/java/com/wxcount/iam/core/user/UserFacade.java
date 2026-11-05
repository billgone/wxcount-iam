/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.user;

import com.wxcount.common.page.PageQuery;
import com.wxcount.common.page.PageResult;
import com.wxcount.framework.event.hub.EventHub;
import com.wxcount.iam.core.framework.iam.IamUserContext;
import com.wxcount.iam.core.framework.iam.event.UserRegisteredEvent;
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
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j

@SuppressWarnings("PMD.CouplingBetweenObjects")
public class UserFacade implements IamUserApi {

  private final IamUserService userService;
  private final UserDirectoryService directoryService;
  private final InviteService inviteService;
  private final com.wxcount.iam.core.acl.MyPermissionsService myPermissionsService;
  private final EventHub eventHub;
  private final com.wxcount.framework.tenant.TenantContext tenantContext;

  public UserFacade(
      IamUserService userService,
      UserDirectoryService directoryService,
      InviteService inviteService,
      com.wxcount.iam.core.acl.MyPermissionsService myPermissionsService,
      EventHub eventHub,
      com.wxcount.framework.tenant.TenantContext tenantContext) {
    this.userService = userService;
    this.directoryService = directoryService;
    this.inviteService = inviteService;
    this.myPermissionsService = myPermissionsService;
    this.eventHub = eventHub;
    this.tenantContext = tenantContext;
  }

  @Override
  @Transactional("iamTransactionManager")
  public RegisterResponse register(RegisterRequest request) {
    if (log.isDebugEnabled()) {
      log.debug("userFacade.register email={}", request.email());
    }
    RegisterResponse result = userService.register(request);

    com.wxcount.iam.core.framework.iam.event.TenantPublishScope.withTenant(
        tenantContext,
        request.tenantCode(),
        () ->
            eventHub.publish(
                new UserRegisteredEvent(
                    request.tenantCode(), result.userId(), result.email(), result.username())));
    log.info(
        "[user-register] published user.registered event: tenantCode={}, userId={}",
        request.tenantCode(),
        result.userId());
    return result;
  }

  @Override
  @Transactional(value = "iamTransactionManager", readOnly = true)
  public UserInfoResponse getUserInfo(String userId) {
    return userService.getUserInfo(userId);
  }

  @Override
  @Transactional(value = "iamTransactionManager", readOnly = true)
  public PageResult<UserDirectoryResponse> listUsers(
      String keyword, UserStatus status, PageQuery query) {
    Pageable pageable = toPageable(query);
    UserStatus serverStatus = toServerUserStatus(status);
    Page<UserDirectoryResponse> page = directoryService.list(keyword, serverStatus, pageable);
    return PageResult.fromSpringPage(
        page.getContent(), page.getNumber(), page.getSize(), page.getTotalElements());
  }

  @Override
  @Transactional(value = "iamTransactionManager", readOnly = true)
  public UserDirectoryResponse getUser(String id) {
    return directoryService.get(id);
  }

  @Override
  @Transactional("iamTransactionManager")
  public String invite(InviteRequest request, String inviterId) {
    if (log.isDebugEnabled()) {
      log.debug("userFacade.invite email={}", request.email());
    }
    return inviteService.invite(request.email(), request.teamId(), inviterId);
  }

  @Override
  @Transactional("iamTransactionManager")
  public RegisterResponse acceptInvite(InviteAcceptRequest request) {
    RegisterResponse result = inviteService.accept(request);

    com.wxcount.iam.core.framework.iam.event.TenantPublishScope.withTenant(
        tenantContext,
        request.tenantCode(),
        () ->
            eventHub.publish(
                new UserRegisteredEvent(
                    request.tenantCode(), result.userId(), result.email(), result.username())));
    log.info(
        "[user-register] published user.registered event (invite accept): tenantCode={}, userId={}",
        request.tenantCode(),
        result.userId());
    return result;
  }

  @Override
  @Transactional("iamTransactionManager")
  public void updateUserStatus(String id, UpdateUserStatusRequest request) {
    UserStatus target = toServerUserStatus(request.status());
    UserDirectoryService.StatusUpdate result = directoryService.updateStatus(id, target);

    if (result.becameInactive()) {
      com.wxcount.iam.core.framework.iam.event.TenantPublishScope.withTenant(
          tenantContext,
          result.tenantCode(),
          () ->
              eventHub.publish(
                  new com.wxcount.iam.core.framework.iam.event.UserDisabledEvent(
                      result.tenantCode(), id)));
      log.info(
          "[user-status] published user.disabled event: tenantCode={}, userId={}",
          result.tenantCode(),
          id);
    }
  }

  @Override
  @Transactional("iamTransactionManager")
  public void deleteUser(String id) {
    if (log.isDebugEnabled()) {
      log.debug("userFacade.deleteUser id={}", id);
    }
    String tenantCode = directoryService.softDeleteByUserId(id);

    com.wxcount.iam.core.framework.iam.event.TenantPublishScope.withTenant(
        tenantContext,
        tenantCode,
        () ->
            eventHub.publish(
                new com.wxcount.iam.core.framework.iam.event.UserDeletedEvent(tenantCode, id)));
    log.info(
        "[user-delete] published user.deleted event: tenantCode={}, userId={}", tenantCode, id);
  }

  @Override
  @Transactional(value = "iamTransactionManager", readOnly = true)
  public com.wxcount.iam.sdk.dto.iam.user.MyPermissionsResponse myPermissions(String userId) {
    com.wxcount.iam.core.acl.MyPermissionsService.MyPermissionsResult result =
        myPermissionsService.myPermissions(userId);
    java.util.List<String> codeStrings =
        result.codes().stream()
            .map(Enum::name)
            .sorted()
            .collect(java.util.stream.Collectors.toList());

    return new com.wxcount.iam.sdk.dto.iam.user.MyPermissionsResponse(
        codeStrings, result.rootTeamId());
  }

  @Override
  @Transactional("iamTransactionManager")
  public ResetPasswordResponse resetPassword(String id) {
    return directoryService.resetPassword(id);
  }

  public IamUserContext newUserContext(String userId, String tenantCode) {
    return userService.newUserContext(userId, tenantCode);
  }

  private static Pageable toPageable(PageQuery query) {
    int page = query.page() <= 0 ? 1 : query.page();
    int size = query.size() <= 0 ? 20 : query.size();
    return PageRequest.of(page - 1, size);
  }

  private static UserStatus toServerUserStatus(UserStatus sdk) {
    return sdk == null ? null : UserStatus.fromDbValue(sdk.wireValue());
  }
}
