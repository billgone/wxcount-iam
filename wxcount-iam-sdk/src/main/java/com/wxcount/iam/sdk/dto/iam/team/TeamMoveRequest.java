/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MIT
 */
package com.wxcount.iam.sdk.dto.iam.team;

import jakarta.validation.constraints.NotNull;

public record TeamMoveRequest(@NotNull String targetParentId) {}
