/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.user;

import com.wxcount.common.page.PageQuery;
import com.wxcount.common.page.PageResult;
import com.wxcount.framework.event.hub.EventHub;
import com.wxcount.iam.core.framework.iam.event.UserRegisteredEvent;
import com.wxcount.iam.sdk.dto.iam.user.InviteAcceptRequest;
import com.wxcount.iam.sdk.dto.iam.user.RegisterRequest;
import com.wxcount.iam.sdk.dto.iam.user.RegisterResponse;
import com.wxcount.iam.sdk.dto.iam.user.UpdateUserStatusRequest;
import com.wxcount.iam.sdk.dto.iam.user.UserInfoResponse;
import com.wxcount.iam.sdk.enums.UserStatus;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserFacade 单元测试")
class UserFacadeTest {

  @Mock private IamUserService userService;
  @Mock private UserDirectoryService directoryService;
  @Mock private InviteService inviteService;
  @Mock private EventHub eventHub;
  @Mock private com.wxcount.framework.tenant.TenantContext tenantContext;

  private UserFacade userFacade;

  @BeforeEach
  void setUp() {

    userFacade =
        new UserFacade(
            userService,
            directoryService,
            inviteService,
            mock(com.wxcount.iam.core.acl.MyPermissionsService.class),
            eventHub,
            tenantContext);
  }

  @Test
  @DisplayName("register - 成功注册后应经 EventHub 发布 UserRegisteredEvent")
  void register_publishesUserRegisteredEvent() {

    RegisterRequest request = new RegisterRequest("guolian", "test@x.com", "Pass1234", "testuser");
    RegisterResponse response =
        new RegisterResponse(
            "1", "guolian", "testuser", "test@x.com", java.util.List.of("regular_user"));
    when(userService.register(any())).thenReturn(response);

    RegisterResponse result = userFacade.register(request);

    assertEquals("1", result.userId());
    verify(userService).register(request);

    ArgumentCaptor<UserRegisteredEvent> eventCaptor =
        ArgumentCaptor.forClass(UserRegisteredEvent.class);
    verify(eventHub, times(1)).publish(eventCaptor.capture());
    UserRegisteredEvent event = eventCaptor.getValue();
    assertEquals("guolian", event.tenantCode());
    assertEquals("1", event.userId());
    assertEquals("test@x.com", event.email());
    assertEquals("testuser", event.username());
  }

  @Test
  @DisplayName("acceptInvite - 接受邀请后应经 EventHub 发布 UserRegisteredEvent")
  void acceptInvite_publishesUserRegisteredEvent() {

    InviteAcceptRequest request =
        new com.wxcount.iam.sdk.dto.iam.user.InviteAcceptRequest("t1", "tok", "pw", "bob");
    RegisterResponse response =
        new RegisterResponse("9", "t1", "bob", "b@x.com", java.util.List.of("regular_user"));
    when(inviteService.accept(any(InviteAcceptRequest.class))).thenReturn(response);

    RegisterResponse result = userFacade.acceptInvite(request);

    assertEquals("9", result.userId());

    ArgumentCaptor<UserRegisteredEvent> eventCaptor =
        ArgumentCaptor.forClass(UserRegisteredEvent.class);
    verify(eventHub, times(1)).publish(eventCaptor.capture());
    UserRegisteredEvent event = eventCaptor.getValue();
    assertEquals("t1", event.tenantCode());
    assertEquals("9", event.userId());
    assertEquals("b@x.com", event.email());
    assertEquals("bob", event.username());
  }

  @Test
  @DisplayName("getUserInfo - 应委托 userService 并返回结果")
  void getUserInfo_shouldDelegateToUserService() {

    String userId = "1";
    UserInfoResponse response =
        new UserInfoResponse(
            "1",
            "testuser",
            "Test User",
            null,
            "test@x.com",
            UserStatus.ACTIVE,
            "1",
            java.util.List.of("regular_user"));
    when(userService.getUserInfo(userId)).thenReturn(response);

    UserInfoResponse result = userFacade.getUserInfo(userId);

    assertEquals("1", result.userId());
    assertEquals("testuser", result.username());
    verify(userService).getUserInfo(userId);

    verifyNoInteractions(eventHub);
  }

  @Test
  @DisplayName("listUsers(SDK) - page/size<=0 回落 1/20，status null 透传，映射 teams")
  void listUsers_sdk_defaultsAndMaps() {
    Page<com.wxcount.iam.sdk.dto.iam.user.UserDirectoryResponse> springPage =
        mockPage(
            java.util.List.of(
                new com.wxcount.iam.sdk.dto.iam.user.UserDirectoryResponse(
                    "1",
                    "u1",
                    "U1",
                    "u1@x.com",
                    com.wxcount.iam.sdk.enums.UserStatus.ACTIVE,
                    java.util.List.of("regular_user"),
                    java.util.List.of(
                        new com.wxcount.iam.sdk.dto.iam.user.UserDirectoryResponse.TeamBrief(
                            "10", "t10", true, "pos")),
                    false)),
            0,
            20,
            1L);
    when(directoryService.list(eq("kw"), eq(null), any(Pageable.class))).thenReturn(springPage);

    PageResult<com.wxcount.iam.sdk.dto.iam.user.UserDirectoryResponse> r =
        userFacade.listUsers("kw", null, new PageQuery(0, 0, null, null));

    ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
    verify(directoryService).list(eq("kw"), eq(null), captor.capture());
    assertEquals(0, captor.getValue().getPageNumber());
    assertEquals(20, captor.getValue().getPageSize());

    assertEquals(1, r.content().size());
    com.wxcount.iam.sdk.dto.iam.user.UserDirectoryResponse dto = r.content().get(0);
    assertEquals("1", dto.id());
    assertEquals(1, dto.teams().size());
    assertEquals("10", dto.teams().get(0).teamId());
    assertEquals(1, r.page());
    verifyNoInteractions(eventHub);
  }

  @Test
  @DisplayName("listUsers(SDK) - status=ACTIVE 映射成 server UserStatus.ACTIVE，page=2→of(1,10)")
  void listUsers_sdk_statusMapping() {
    Page<com.wxcount.iam.sdk.dto.iam.user.UserDirectoryResponse> springPage =
        mockPage(java.util.List.of(), 0, 10, 0L);
    when(directoryService.list(
            any(), eq(com.wxcount.iam.sdk.enums.UserStatus.ACTIVE), any(Pageable.class)))
        .thenReturn(springPage);

    userFacade.listUsers(
        null, com.wxcount.iam.sdk.enums.UserStatus.ACTIVE, new PageQuery(2, 10, null, null));

    ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
    verify(directoryService)
        .list(eq(null), eq(com.wxcount.iam.sdk.enums.UserStatus.ACTIVE), captor.capture());
    assertEquals(1, captor.getValue().getPageNumber());
    verifyNoInteractions(eventHub);
  }

  @Test
  @DisplayName("listUsers(server) - 委托 keyword/status/pageable")
  void listUsers_server_delegates() {
    PageQuery pageQuery = new PageQuery(1, 10, null, null);
    Page<com.wxcount.iam.sdk.dto.iam.user.UserDirectoryResponse> emptyPage = Page.empty();
    when(directoryService.list(
            eq("kw"), eq(com.wxcount.iam.sdk.enums.UserStatus.INACTIVE), any(Pageable.class)))
        .thenReturn(emptyPage);

    PageResult<com.wxcount.iam.sdk.dto.iam.user.UserDirectoryResponse> r =
        userFacade.listUsers("kw", com.wxcount.iam.sdk.enums.UserStatus.INACTIVE, pageQuery);

    verify(directoryService)
        .list(eq("kw"), eq(com.wxcount.iam.sdk.enums.UserStatus.INACTIVE), any(Pageable.class));
    assertTrue(r.content().isEmpty());
    verifyNoInteractions(eventHub);
  }

  @Test
  @DisplayName("invite(SDK) - 委托 email/teamId/inviterId")
  void invite_sdk_delegates() {
    when(inviteService.invite("i@x.com", "10", "2")).thenReturn("token-abc");
    String token =
        userFacade.invite(new com.wxcount.iam.sdk.dto.iam.user.InviteRequest("i@x.com", "10"), "2");
    assertEquals("token-abc", token);
    verify(inviteService).invite("i@x.com", "10", "2");

    verifyNoInteractions(eventHub);
  }

  @Test
  @DisplayName("updateUserStatus(SDK) - status=INACTIVE 非转换沿：委托且不发事件")
  void updateUserStatus_sdk_mapsAndDelegates() {
    when(directoryService.updateStatus("3", UserStatus.INACTIVE))
        .thenReturn(new UserDirectoryService.StatusUpdate("t1", false));
    userFacade.updateUserStatus("3", new UpdateUserStatusRequest(UserStatus.INACTIVE));
    verify(directoryService).updateStatus("3", UserStatus.INACTIVE);
    verifyNoInteractions(eventHub);
  }

  @Test
  @DisplayName("updateUserStatus - active→inactive 转换沿发布 UserDisabledEvent")
  void updateUserStatus_becameInactive_publishesUserDisabledEvent() {
    when(directoryService.updateStatus("3", UserStatus.INACTIVE))
        .thenReturn(new UserDirectoryService.StatusUpdate("t1", true));

    userFacade.updateUserStatus("3", new UpdateUserStatusRequest(UserStatus.INACTIVE));

    ArgumentCaptor<com.wxcount.iam.core.framework.iam.event.UserDisabledEvent> captor =
        ArgumentCaptor.forClass(com.wxcount.iam.core.framework.iam.event.UserDisabledEvent.class);
    verify(eventHub, times(1)).publish(captor.capture());
    com.wxcount.iam.core.framework.iam.event.UserDisabledEvent event = captor.getValue();
    assertEquals("t1", event.tenantCode());
    assertEquals("3", event.userId());
  }

  @Test
  @DisplayName("updateUserStatus - status=ACTIVE（恢复）不发事件（v1 无 restore 事件）")
  void updateUserStatus_active_noEvent() {
    when(directoryService.updateStatus("3", UserStatus.ACTIVE))
        .thenReturn(new UserDirectoryService.StatusUpdate("t1", false));
    userFacade.updateUserStatus("3", new UpdateUserStatusRequest(UserStatus.ACTIVE));
    verifyNoInteractions(eventHub);
  }

  @Test
  @DisplayName("deleteUser - 发布 UserDeletedEvent")
  void deleteUser_publishesUserDeletedEvent() {
    when(directoryService.softDeleteByUserId("7")).thenReturn("t9");

    userFacade.deleteUser("7");

    verify(directoryService).softDeleteByUserId("7");
    ArgumentCaptor<com.wxcount.iam.core.framework.iam.event.UserDeletedEvent> captor =
        ArgumentCaptor.forClass(com.wxcount.iam.core.framework.iam.event.UserDeletedEvent.class);
    verify(eventHub, times(1)).publish(captor.capture());
    com.wxcount.iam.core.framework.iam.event.UserDeletedEvent event = captor.getValue();
    assertEquals("t9", event.tenantCode());
    assertEquals("7", event.userId());
  }

  @Test
  @DisplayName("resetPassword(SDK) - 委托并映射 tempPassword")
  void resetPassword_sdk_mapsTempPassword() {
    when(directoryService.resetPassword("5"))
        .thenReturn(new com.wxcount.iam.sdk.dto.iam.user.ResetPasswordResponse("tmp-pw"));
    com.wxcount.iam.sdk.dto.iam.user.ResetPasswordResponse r = userFacade.resetPassword("5");
    assertEquals("tmp-pw", r.tempPassword());
    verifyNoInteractions(eventHub);
  }

  @Test
  @DisplayName("newUserContext - 委托 userService")
  void newUserContext_delegates() {

    userFacade.newUserContext("6", "tenant-x");
    verify(userService).newUserContext("6", "tenant-x");
    verifyNoInteractions(eventHub);
  }

  @SuppressWarnings("unchecked")
  private static <T> Page<T> mockPage(List<T> content, int number, int size, long total) {
    Page<T> page = mock(Page.class);
    when(page.getContent()).thenReturn(content);
    when(page.getNumber()).thenReturn(number);
    when(page.getSize()).thenReturn(size);
    when(page.getTotalElements()).thenReturn(total);
    return page;
  }

  @Test
  @DisplayName("register 发布窗口接线：withTenant 的 set 与延迟 clear（事务同步）都在位——防裸发布删除/naive 退化回归")
  void register_publishWindow_setAndDeferredClearWired() {
    RegisterRequest request = new RegisterRequest("guolian", "wired@x.com", "Pass1234", "wired");
    RegisterResponse response =
        new RegisterResponse(
            "1", "guolian", "wired", "wired@x.com", java.util.List.of("regular_user"));
    when(userService.register(any())).thenReturn(response);

    org.springframework.transaction.support.TransactionSynchronizationManager
        .setActualTransactionActive(true);
    org.springframework.transaction.support.TransactionSynchronizationManager.initSynchronization();
    try {
      userFacade.register(request);

      verify(tenantContext).setCurrentTenantCode("guolian");

      assertTrue(
          !org.springframework.transaction.support.TransactionSynchronizationManager
              .getSynchronizations()
              .isEmpty(),
          "发布窗口应注册延迟 clear 的事务同步");

      org.springframework.transaction.support.TransactionSynchronizationManager
          .getSynchronizations()
          .forEach(
              sync ->
                  sync.afterCompletion(
                      org.springframework.transaction.support.TransactionSynchronization
                          .STATUS_COMMITTED));
      verify(tenantContext).clear();
    } finally {
      org.springframework.transaction.support.TransactionSynchronizationManager
          .clearSynchronization();
      org.springframework.transaction.support.TransactionSynchronizationManager
          .setActualTransactionActive(false);
    }
  }

  @Test
  @DisplayName("acceptInvite 发布窗口接线：withTenant 的 set 与延迟 clear（事务同步）都在位——防裸发布删除回归")
  void acceptInvite_publishWindow_setAndDeferredClearWired() {
    InviteAcceptRequest request =
        new com.wxcount.iam.sdk.dto.iam.user.InviteAcceptRequest("t1", "tok", "pw", "bob");
    RegisterResponse response =
        new RegisterResponse("9", "t1", "bob", "b@x.com", java.util.List.of("regular_user"));
    when(inviteService.accept(any(InviteAcceptRequest.class))).thenReturn(response);

    org.springframework.transaction.support.TransactionSynchronizationManager
        .setActualTransactionActive(true);
    org.springframework.transaction.support.TransactionSynchronizationManager.initSynchronization();
    try {
      userFacade.acceptInvite(request);

      verify(tenantContext).setCurrentTenantCode("t1");

      assertTrue(
          !org.springframework.transaction.support.TransactionSynchronizationManager
              .getSynchronizations()
              .isEmpty(),
          "发布窗口应注册延迟 clear 的事务同步");

      org.springframework.transaction.support.TransactionSynchronizationManager
          .getSynchronizations()
          .forEach(
              sync ->
                  sync.afterCompletion(
                      org.springframework.transaction.support.TransactionSynchronization
                          .STATUS_COMMITTED));
      verify(tenantContext).clear();
    } finally {
      org.springframework.transaction.support.TransactionSynchronizationManager
          .clearSynchronization();
      org.springframework.transaction.support.TransactionSynchronizationManager
          .setActualTransactionActive(false);
    }
  }
}
