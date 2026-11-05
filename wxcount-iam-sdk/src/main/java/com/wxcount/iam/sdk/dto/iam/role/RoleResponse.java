/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.sdk.dto.iam.role;

import java.util.Set;

public record RoleResponse(
    String id,
    String code,
    String name,
    String ownerTeamId,
    Boolean isSuper,
    Boolean isBuiltin,
    String description,
    Set<String> permissionCodes) {}
