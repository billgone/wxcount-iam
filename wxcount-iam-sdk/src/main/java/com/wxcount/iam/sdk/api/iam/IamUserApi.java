/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.sdk.api.iam;

import com.wxcount.common.page.PageQuery;
import com.wxcount.common.page.PageResult;
import com.wxcount.iam.sdk.dto.iam.user.InviteAcceptRequest;
import com.wxcount.iam.sdk.dto.iam.user.InviteRequest;
import com.wxcount.iam.sdk.dto.iam.user.MyPermissionsResponse;
import com.wxcount.iam.sdk.dto.iam.user.RegisterRequest;
import com.wxcount.iam.sdk.dto.iam.user.RegisterResponse;
import com.wxcount.iam.sdk.dto.iam.user.ResetPasswordResponse;
import com.wxcount.iam.sdk.dto.iam.user.UpdateUserStatusRequest;
import com.wxcount.iam.sdk.dto.iam.user.UserDirectoryResponse;
import com.wxcount.iam.sdk.dto.iam.user.UserInfoResponse;
import com.wxcount.iam.sdk.enums.UserStatus;

public interface IamUserApi {

  RegisterResponse register(RegisterRequest request);

  UserInfoResponse getUserInfo(String userId);

  PageResult<UserDirectoryResponse> listUsers(String keyword, UserStatus status, PageQuery query);

  UserDirectoryResponse getUser(String id);

  String invite(InviteRequest request, String inviterId);

  RegisterResponse acceptInvite(InviteAcceptRequest request);

  void updateUserStatus(String id, UpdateUserStatusRequest request);

  void deleteUser(String id);

  MyPermissionsResponse myPermissions(String userId);

  ResetPasswordResponse resetPassword(String id);
}
