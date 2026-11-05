/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.sdk.dto.iam.user;

import java.util.List;

public record RegisterResponse(
    String userId, String tenantCode, String username, String email, List<String> roles) {}
