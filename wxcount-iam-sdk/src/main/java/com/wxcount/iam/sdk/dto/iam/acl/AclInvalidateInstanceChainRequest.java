/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.sdk.dto.iam.acl;

import jakarta.validation.constraints.NotBlank;
import java.util.Set;

public record AclInvalidateInstanceChainRequest(
    @NotBlank(message = "tenantCode must not be blank") String tenantCode,
    @NotBlank(message = "resourceType must not be blank") String resourceType,
    Set<String> oldAncestorIds,
    Set<String> newAncestorIds) {}
