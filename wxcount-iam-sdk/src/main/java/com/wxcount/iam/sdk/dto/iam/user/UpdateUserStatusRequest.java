package com.wxcount.iam.sdk.dto.iam.user;

import com.wxcount.iam.sdk.enums.UserStatus;

public record UpdateUserStatusRequest(UserStatus status) {}
