/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.sdk.dto.iam.acl;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record KbRootBootstrapGrantRequest(
    @NotBlank String tenantCode,
    @NotBlank
        @Pattern(regexp = "[A-Za-z0-9_-]{21}", message = "creatorUserId must be a 21-char nanoID")
        String creatorUserId,
    @NotBlank @Pattern(regexp = "\\d+", message = "kbRootCategoryId must be numeric")
        String kbRootCategoryId) {}
