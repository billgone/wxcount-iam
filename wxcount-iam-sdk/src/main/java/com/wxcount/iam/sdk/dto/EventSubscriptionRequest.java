/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.sdk.dto;

import java.util.List;

public record EventSubscriptionRequest(String callbackUrl, List<String> eventTypes) {}
