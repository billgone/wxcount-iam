/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.sdk.dto.system;

import jakarta.validation.constraints.NotBlank;

public record PlatformConfigUpdateRequest(
    @NotBlank(message = "{syscfg.config_value.not_blank}") String configValue,
    String description) {}
