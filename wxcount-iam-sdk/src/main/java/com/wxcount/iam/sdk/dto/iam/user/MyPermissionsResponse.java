/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MIT
 */
package com.wxcount.iam.sdk.dto.iam.user;

import java.util.List;

public record MyPermissionsResponse(List<String> permissions, String rootTeamId) {}
