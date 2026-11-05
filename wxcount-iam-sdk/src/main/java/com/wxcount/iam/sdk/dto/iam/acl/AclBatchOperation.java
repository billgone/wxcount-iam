/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.sdk.dto.iam.acl;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record AclBatchOperation(
    @NotNull @Pattern(regexp = "grant|deny|clear", message = "{acl.operation.pattern}")
        String operation,
    @NotNull @Pattern(regexp = "NONE|IAM_TEAM", message = "{acl.scope_resource_type.pattern}")
        String scopeResourceType,
    @NotNull
        @Pattern(
            regexp = "0|[A-Za-z0-9_-]{21}",
            message = "scopeResourceId must be '0' or a 21-char nanoID")
        String scopeResourceId,
    @NotNull
        @Pattern(
            regexp = "IAM_USER|IAM_TEAM|IAM_POSITION|IAM_ROLE|KB_CATEGORY|SYS_CONFIG|OAUTH2_CLIENT",
            message = "resourceType must be a valid resource type code (uppercase)")
        String resourceType,
    @NotNull
        @Pattern(regexp = "[A-Za-z0-9_-]{1,21}", message = "resourceId must be 1-21 url-safe chars")
        String resourceId,
    @NotNull
        @Pattern(regexp = "USER|TEAM|CLIENT", message = "subjectType must be USER, TEAM or CLIENT")
        String subjectType,
    @NotNull @Pattern(regexp = "[A-Za-z0-9_-]{21}", message = "subjectId must be a 21-char nanoID")
        String subjectId,
    @Pattern(regexp = "[A-Za-z0-9_-]{21}", message = "roleId must be a 21-char nanoID")
        String roleId) {}
