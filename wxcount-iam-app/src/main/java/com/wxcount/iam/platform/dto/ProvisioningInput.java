/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MIT
 */
package com.wxcount.iam.platform.dto;

public record ProvisioningInput(
    String tenantCode, String tenantName, Long requestId, Long adminId) {}
