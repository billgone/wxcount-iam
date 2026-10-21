/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MIT
 */
package com.wxcount.iam.sdk.dto.iam.acl;

import java.util.List;
import java.util.Set;

public record ResolveViewsResponse(List<Set<String>> codesPerView) {

  public static ResolveViewsResponse of(List<Set<String>> codesPerView) {
    return new ResolveViewsResponse(List.copyOf(codesPerView));
  }
}
