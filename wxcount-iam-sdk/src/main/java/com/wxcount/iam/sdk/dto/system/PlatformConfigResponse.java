/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.sdk.dto.system;

import tools.jackson.databind.JsonNode;

public record PlatformConfigResponse(
    Long id, String configKey, JsonNode configValue, String description, String updatedAt) {}
