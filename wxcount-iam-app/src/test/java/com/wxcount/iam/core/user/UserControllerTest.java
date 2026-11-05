/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.user;

import com.wxcount.common.json.JacksonHelper;
import com.wxcount.common.page.PageQuery;
import com.wxcount.common.page.PageResult;
import com.wxcount.framework.tenant.TenantContext;
import com.wxcount.framework.web.FrameworkExceptionProperties;
import com.wxcount.framework.web.GlobalExceptionHandler;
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
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserController 单元测试")
class UserControllerTest {

  private MockMvc mockMvc;

  @Mock private IamUserApi userApi;
  @Mock private TenantContext tenantContext;

  @InjectMocks private UserController controller;

  @BeforeEach
  void setUp() {

    FrameworkExceptionProperties props = new FrameworkExceptionProperties();
    mockMvc =
        MockMvcBuilders.standaloneSetup(controller)
            .setControllerAdvice(
                new GlobalExceptionHandler(JacksonHelper.DEFAULT, props, tenantContext, null))
            .build();
  }

  @Test
  @DisplayName("POST /api/iam/register → 201 创建用户")
  void register_201() throws Exception {
    when(userApi.register(any(RegisterRequest.class)))
        .thenReturn(
            new RegisterResponse("1", "guolian", "testuser", "test@x.com", java.util.List.of()));

    mockMvc
        .perform(
            post("/api/iam/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"email":"test@x.com","password":"Pass1234","tenantCode":"guolian"}
                    """))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.userId").value(1));
  }

  @Test
  @DisplayName("POST /api/iam/users/invite/accept - tenantCode 为空 → 400 (Bean Validation)")
  void inviteAccept_emptyTenantCode_returns400() throws Exception {

    mockMvc
        .perform(
            post("/api/iam/users/invite/accept")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"token":"abc123","password":"password123","username":"u1"}
                    """))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("WXCOUNT-4000"));
  }

  @Test
  @DisplayName("POST /api/iam/users/invite/accept - token 为空 → 400 (Bean Validation)")
  void inviteAccept_emptyToken_returns400() throws Exception {
    mockMvc
        .perform(
            post("/api/iam/users/invite/accept")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"tenantCode":"guolian","password":"password123","username":"u1"}
                    """))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("WXCOUNT-4000"));
  }

  @Test
  @DisplayName("POST /api/iam/users/invite/accept - password 过短 → 400 (Bean Validation)")
  void inviteAccept_shortPassword_returns400() throws Exception {
    mockMvc
        .perform(
            post("/api/iam/users/invite/accept")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"tenantCode":"guolian","token":"abc123","password":"short"}
                    """))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("WXCOUNT-4000"));
  }

  @Test
  @DisplayName("register：委托给 IamUserApi")
  void register_delegates() {
    RegisterRequest request =
        new RegisterRequest("tenant1", "john@example.com", "password", "john");
    RegisterResponse expected =
        new RegisterResponse("100", "tenant1", "john", "john@example.com", List.of());
    when(userApi.register(request)).thenReturn(expected);

    RegisterResponse result = controller.register(request);

    org.assertj.core.api.Assertions.assertThat(result.userId()).isEqualTo("100");
    verify(userApi).register(request);
  }

  @Test
  @DisplayName("getUserInfo：委托给 IamUserApi")
  void getUserInfo_delegates() {
    UserInfoResponse expected =
        new UserInfoResponse(
            "1", "john", "John Doe", null, "john@example.com", UserStatus.ACTIVE, "10", List.of());
    when(userApi.getUserInfo(eq("1"))).thenReturn(expected);

    UserInfoResponse result = controller.getUserInfo("1");

    org.assertj.core.api.Assertions.assertThat(result.userId()).isEqualTo("1");
    verify(userApi).getUserInfo(eq("1"));
  }

  @Test
  @DisplayName("myPermissions：委托给 IamUserApi")
  void myPermissions_delegates() {
    com.wxcount.iam.sdk.dto.iam.user.MyPermissionsResponse expected =
        new com.wxcount.iam.sdk.dto.iam.user.MyPermissionsResponse(
            List.of("KB_CATEGORY_READ"), "root-1");
    when(userApi.myPermissions(eq("1"))).thenReturn(expected);

    com.wxcount.iam.sdk.dto.iam.user.MyPermissionsResponse result = controller.myPermissions("1");

    org.assertj.core.api.Assertions.assertThat(result.permissions()).contains("KB_CATEGORY_READ");
    org.assertj.core.api.Assertions.assertThat(result.rootTeamId()).isEqualTo("root-1");
    verify(userApi).myPermissions(eq("1"));
  }

  @Test
  @DisplayName("listUsers：委托给 IamUserApi")
  void listUsers_delegates() {
    PageQuery query = new PageQuery(1, 10);
    UserDirectoryResponse user =
        new UserDirectoryResponse(
            "1",
            "john",
            "John Doe",
            "john@example.com",
            UserStatus.ACTIVE,
            List.of(),
            List.of(),
            false);
    PageResult<UserDirectoryResponse> expected = new PageResult<>(List.of(user), 1, 10, 1);
    when(userApi.listUsers(null, null, query)).thenReturn(expected);

    PageResult<UserDirectoryResponse> result = controller.listUsers(null, null, query);

    org.assertj.core.api.Assertions.assertThat(result.content()).hasSize(1);
    verify(userApi).listUsers(null, null, query);
  }

  @Test
  @DisplayName("getUser：委托给 IamUserApi")
  void getUser_delegates() {
    UserDirectoryResponse expected =
        new UserDirectoryResponse(
            "1",
            "john",
            "John Doe",
            "john@example.com",
            UserStatus.ACTIVE,
            List.of(),
            List.of(),
            false);
    when(userApi.getUser(eq("1"))).thenReturn(expected);

    UserDirectoryResponse result = controller.getUser("1");

    org.assertj.core.api.Assertions.assertThat(result.id()).isEqualTo("1");
    verify(userApi).getUser(eq("1"));
  }

  @Test
  @DisplayName("invite：委托给 IamUserApi")
  void invite_delegates() {
    InviteRequest request = new InviteRequest("john@example.com", "30");
    when(userApi.invite(any(InviteRequest.class), eq("10"))).thenReturn("token123");

    String result = controller.invite(request, "10");

    org.assertj.core.api.Assertions.assertThat(result).isEqualTo("token123");
    verify(userApi).invite(any(InviteRequest.class), eq("10"));
  }

  @Test
  @DisplayName("acceptInvite：委托给 IamUserApi")
  void acceptInvite_delegates() {
    InviteAcceptRequest request =
        new InviteAcceptRequest("tenant1", "token123", "newpassword", "john");
    RegisterResponse expected =
        new RegisterResponse("100", "tenant1", "john", "john@example.com", List.of());
    when(userApi.acceptInvite(any(InviteAcceptRequest.class))).thenReturn(expected);

    RegisterResponse result = controller.acceptInvite(request);

    org.assertj.core.api.Assertions.assertThat(result.userId()).isEqualTo("100");
    verify(userApi).acceptInvite(any(InviteAcceptRequest.class));
  }

  @Test
  @DisplayName("updateUserStatus：委托给 IamUserApi")
  void updateUserStatus_delegates() {
    UpdateUserStatusRequest request = new UpdateUserStatusRequest(UserStatus.INACTIVE);
    controller.updateUserStatus("1", request);

    verify(userApi).updateUserStatus(eq("1"), any(UpdateUserStatusRequest.class));
  }

  @Test
  @DisplayName("resetPassword：委托给 IamUserApi")
  void resetPassword_delegates() {
    ResetPasswordResponse expected = new ResetPasswordResponse("reset-token");
    when(userApi.resetPassword(eq("1"))).thenReturn(expected);

    ResetPasswordResponse result = controller.resetPassword("1");

    org.assertj.core.api.Assertions.assertThat(result.tempPassword()).isEqualTo("reset-token");
    verify(userApi).resetPassword(eq("1"));
  }

  @Test
  @DisplayName("deleteUser：委托给 IamUserApi")
  void deleteUser_delegates() {
    controller.deleteUser("1");

    verify(userApi).deleteUser(eq("1"));
  }
}
