/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MIT
 */
package com.wxcount.iam.sdk.dto.iam.user;

import com.wxcount.iam.sdk.enums.UserStatus;
import java.util.List;

public record UserDirectoryResponse(
    String id,
    String username,
    String displayName,
    String primaryEmail,
    UserStatus status,
    List<String> roles,
    List<TeamBrief> teams) {

  public record TeamBrief(String teamId, String teamCode, Boolean isPrimary, String positionCode) {}
}
