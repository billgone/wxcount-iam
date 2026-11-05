/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.sdk.dto.iam.acl;

import java.util.List;

public record VisibleCategoriesResponse(boolean unfiltered, List<Long> visibleCategoryIds) {

  public static VisibleCategoriesResponse notFiltered() {
    return new VisibleCategoriesResponse(true, List.of());
  }

  public static VisibleCategoriesResponse of(List<Long> visibleCategoryIds) {
    return new VisibleCategoriesResponse(false, List.copyOf(visibleCategoryIds));
  }
}
