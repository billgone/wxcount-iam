/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.converter;

import com.wxcount.iam.sdk.enums.AccountStatus;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AccountStatusConverterTest {

  private final AccountStatusConverter converter = new AccountStatusConverter();

  @Test
  void convertToDatabaseColumn_null_returnsNull() {
    assertThat(converter.convertToDatabaseColumn(null)).isNull();
  }

  @Test
  void convertToDatabaseColumn_active_returnsDbValue() {
    assertThat(converter.convertToDatabaseColumn(AccountStatus.ACTIVE)).isEqualTo("active");
  }

  @Test
  void convertToDatabaseColumn_inactive_returnsDbValue() {
    assertThat(converter.convertToDatabaseColumn(AccountStatus.INACTIVE)).isEqualTo("inactive");
  }

  @Test
  void convertToEntityAttribute_null_returnsNull() {
    assertThat(converter.convertToEntityAttribute(null)).isNull();
  }

  @Test
  void convertToEntityAttribute_active_returnsEnum() {
    assertThat(converter.convertToEntityAttribute("active")).isEqualTo(AccountStatus.ACTIVE);
  }

  @Test
  void convertToEntityAttribute_inactive_returnsEnum() {
    assertThat(converter.convertToEntityAttribute("inactive")).isEqualTo(AccountStatus.INACTIVE);
  }
}
