/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.converter;

import com.wxcount.iam.sdk.enums.UserStatus;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class UserStatusConverterTest {

  private final UserStatusConverter converter = new UserStatusConverter();

  @Test
  void convertToDatabaseColumn_null_returnsNull() {
    assertThat(converter.convertToDatabaseColumn(null)).isNull();
  }

  @Test
  void convertToDatabaseColumn_active_returnsWireValue() {
    assertThat(converter.convertToDatabaseColumn(UserStatus.ACTIVE)).isEqualTo("active");
  }

  @Test
  void convertToDatabaseColumn_inactive_returnsWireValue() {
    assertThat(converter.convertToDatabaseColumn(UserStatus.INACTIVE)).isEqualTo("inactive");
  }

  @Test
  void convertToEntityAttribute_null_returnsNull() {
    assertThat(converter.convertToEntityAttribute(null)).isNull();
  }

  @Test
  void convertToEntityAttribute_active_returnsEnum() {
    assertThat(converter.convertToEntityAttribute("active")).isEqualTo(UserStatus.ACTIVE);
  }

  @Test
  void convertToEntityAttribute_inactive_returnsEnum() {
    assertThat(converter.convertToEntityAttribute("inactive")).isEqualTo(UserStatus.INACTIVE);
  }
}
