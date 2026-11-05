/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.sdk.dto.iam.acl;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record ResolveRequest(
    @NotBlank String tenantCode,
    @NotBlank
        @Pattern(regexp = "[A-Za-z0-9_-]{21}", message = "subjectUserId must be a 21-char nanoID")
        String subjectUserId,
    @NotBlank
        @Pattern(
            regexp = "[A-Z][A-Z0-9_]*",
            message = "permission must be uppercase alphanumeric with underscore")
        String permission,
    @NotNull
        @Pattern(
            regexp = "IAM_USER|IAM_TEAM|IAM_POSITION|IAM_ROLE|KB_CATEGORY|SYS_CONFIG|OAUTH2_CLIENT",
            message = "resourceType must be a valid resource type code (uppercase)")
        String resourceType,
    @NotNull
        @Pattern(regexp = "[A-Za-z0-9_-]{1,21}", message = "resourceId must be 1-21 url-safe chars")
        String resourceId,
    @Pattern(regexp = "IAM_TEAM", message = "scopeResourceType must be IAM_TEAM when present")
        String scopeResourceType,
    @Pattern(
            regexp = "[A-Za-z0-9_-]{21}",
            message = "scopeResourceId must be a 21-char nanoID when present")
        String scopeResourceId) {}
