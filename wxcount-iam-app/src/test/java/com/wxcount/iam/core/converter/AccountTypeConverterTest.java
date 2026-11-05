/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.converter;

import com.wxcount.iam.sdk.enums.AccountType;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AccountTypeConverterTest {

  private final AccountTypeConverter converter = new AccountTypeConverter();

  @Test
  void convertToDatabaseColumn_null_returnsNull() {
    assertThat(converter.convertToDatabaseColumn(null)).isNull();
  }

  @Test
  void convertToDatabaseColumn_email_returnsDbValue() {
    assertThat(converter.convertToDatabaseColumn(AccountType.EMAIL)).isEqualTo("email");
  }

  @Test
  void convertToDatabaseColumn_phone_returnsDbValue() {
    assertThat(converter.convertToDatabaseColumn(AccountType.PHONE)).isEqualTo("phone");
  }

  @Test
  void convertToDatabaseColumn_oidc_returnsDbValue() {
    assertThat(converter.convertToDatabaseColumn(AccountType.OIDC)).isEqualTo("oidc");
  }

  @Test
  void convertToEntityAttribute_null_returnsNull() {
    assertThat(converter.convertToEntityAttribute(null)).isNull();
  }

  @Test
  void convertToEntityAttribute_email_returnsEnum() {
    assertThat(converter.convertToEntityAttribute("email")).isEqualTo(AccountType.EMAIL);
  }

  @Test
  void convertToEntityAttribute_phone_returnsEnum() {
    assertThat(converter.convertToEntityAttribute("phone")).isEqualTo(AccountType.PHONE);
  }

  @Test
  void convertToEntityAttribute_oidc_returnsEnum() {
    assertThat(converter.convertToEntityAttribute("oidc")).isEqualTo(AccountType.OIDC);
  }
}
