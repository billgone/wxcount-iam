/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MIT
 */
package com.wxcount.iam.sdk.dto;

import java.util.List;

public record EventSubscriptionRequest(String callbackUrl, List<String> eventTypes) {}
