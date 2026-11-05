/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.dto;

public record ProvisioningInput(
    String tenantCode, String tenantName, Long requestId, Long adminId) {}
