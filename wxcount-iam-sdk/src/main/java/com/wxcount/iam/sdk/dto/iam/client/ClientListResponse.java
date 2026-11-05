/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.sdk.dto.iam.client;

import com.wxcount.iam.sdk.enums.AccountStatus;

public record ClientListResponse(String id, String clientId, String name, AccountStatus status) {}
