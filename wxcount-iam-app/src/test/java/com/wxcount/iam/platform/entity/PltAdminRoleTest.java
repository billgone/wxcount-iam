/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.entity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("PltAdminRole 枚举解析")
class PltAdminRoleTest {

  @Test
  void parse_knownValues() {
    assertThat(PltAdminRole.parse("SUPER_ADMIN")).isEqualTo(PltAdminRole.SUPER_ADMIN);
    assertThat(PltAdminRole.parse("ADMIN")).isEqualTo(PltAdminRole.ADMIN);
    assertThat(PltAdminRole.parse("OPERATOR")).isEqualTo(PltAdminRole.OPERATOR);
  }

  @Test
  void parse_unknownOrNullFallsBackToAdmin() {
    assertThat(PltAdminRole.parse("WHATEVER")).isEqualTo(PltAdminRole.ADMIN);
    assertThat(PltAdminRole.parse(null)).isEqualTo(PltAdminRole.ADMIN);
  }
}
