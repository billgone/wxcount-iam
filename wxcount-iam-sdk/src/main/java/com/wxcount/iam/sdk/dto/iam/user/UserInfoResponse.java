package com.wxcount.iam.sdk.dto.iam.user;

import com.wxcount.iam.sdk.enums.UserStatus;
import java.util.List;

public record UserInfoResponse(
    String userId,
    String username,
    String displayName,
    String avatarUrl,
    String primaryEmail,
    UserStatus status,
    String ownerTeamId,
    List<String> roles) {}
