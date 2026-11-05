/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.sdk.dto.iam.user;

import com.wxcount.iam.sdk.enums.UserStatus;

public record UpdateUserStatusRequest(UserStatus status) {}
