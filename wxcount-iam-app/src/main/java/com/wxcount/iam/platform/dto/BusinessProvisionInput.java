/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MIT
 */
package com.wxcount.iam.platform.dto;

import java.util.Map;

public record BusinessProvisionInput(
    String tenantCode, Long requestId, Map<String, String> quotaDefaults) {}
