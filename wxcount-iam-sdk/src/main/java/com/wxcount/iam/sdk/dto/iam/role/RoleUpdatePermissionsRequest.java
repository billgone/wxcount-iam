/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.sdk.dto.iam.role;

import jakarta.validation.constraints.Pattern;
import java.util.Set;

public record RoleUpdatePermissionsRequest(
    Set<
            @Pattern(
                regexp = "[A-Z][A-Z0-9_]*",
                message = "permissionCode must be uppercase alphanumeric with underscore")
            String>
        permissionCodes) {}
