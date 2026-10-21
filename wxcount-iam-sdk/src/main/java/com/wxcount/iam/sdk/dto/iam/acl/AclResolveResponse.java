/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MIT
 */
package com.wxcount.iam.sdk.dto.iam.acl;

import java.util.Set;

public record AclResolveResponse(
    String subjectType,
    String subjectId,
    String resourceType,
    String resourceId,
    Set<String> permissions) {}
