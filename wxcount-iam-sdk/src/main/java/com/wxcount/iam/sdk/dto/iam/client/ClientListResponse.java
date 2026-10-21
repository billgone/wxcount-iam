/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MIT
 */
package com.wxcount.iam.sdk.dto.iam.client;

import com.wxcount.iam.sdk.enums.AccountStatus;

public record ClientListResponse(String id, String clientId, String name, AccountStatus status) {}
