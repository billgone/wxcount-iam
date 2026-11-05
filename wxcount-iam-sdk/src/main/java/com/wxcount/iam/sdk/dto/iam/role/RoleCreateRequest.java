/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.sdk.dto.iam.role;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.Set;

public record RoleCreateRequest(
    @NotBlank @Size(max = 64) String code,
    @NotBlank @Size(max = 255) String name,
    @NotNull
        @Pattern(regexp = "[A-Za-z0-9_-]{21}", message = "ownerTeamId must be a 21-char nanoID")
        String ownerTeamId,
    Set<
            @Pattern(
                regexp = "[A-Z][A-Z0-9_]*",
                message = "permissionCode must be uppercase alphanumeric with underscore")
            String>
        permissionCodes,
    @Size(max = 2000) String description,
    Boolean isSuper) {}
