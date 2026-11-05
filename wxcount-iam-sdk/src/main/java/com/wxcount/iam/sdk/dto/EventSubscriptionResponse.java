/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.sdk.dto;

import java.util.List;

public record EventSubscriptionResponse(
    String id, String callbackUrl, List<String> eventTypes, String status) {}
