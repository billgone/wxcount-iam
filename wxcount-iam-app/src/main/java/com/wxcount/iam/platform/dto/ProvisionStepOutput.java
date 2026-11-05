/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.dto;

public record ProvisionStepOutput(String tenantCode, String tenantName, int currentStep) {}
