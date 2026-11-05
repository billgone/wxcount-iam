/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.sdk.dto.iam.acl;

public record AclEntryResponse(
    String scopeResourceType,
    String scopeResourceId,
    String resourceType,
    String resourceId,
    String subjectType,
    String subjectId,
    String roleId,
    String roleCode,
    String roleName,
    Boolean isDenied,
    AclEntrySource source,
    String sourceTeamId) {}
