/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.acl;

import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PermissionCodeTest {

  @Test
  @DisplayName("sortedNames：按字符串自然序升序输出，与入参集合的迭代顺序无关")
  void sortedNames_sortsRegardlessOfIterationOrder() {

    Set<PermissionCode> unsorted =
        new LinkedHashSet<>(
            List.of(
                PermissionCode.KB_CATEGORY_READ,
                PermissionCode.IAM_USER_MANAGE,
                PermissionCode.IAM_TEAM_VIEW));

    assertThat(PermissionCode.sortedNames(unsorted))
        .containsExactly("IAM_TEAM_VIEW", "IAM_USER_MANAGE", "KB_CATEGORY_READ");
  }

  @Test
  @DisplayName("sortedNames：空集 → 空列表；is_super 全量 → 23 个码")
  void sortedNames_emptyAndFull() {
    assertThat(PermissionCode.sortedNames(EnumSet.noneOf(PermissionCode.class))).isEmpty();
    assertThat(PermissionCode.sortedNames(EnumSet.allOf(PermissionCode.class)))
        .hasSize(PermissionCode.values().length)
        .doesNotHaveDuplicates();
  }
}
