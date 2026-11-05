/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.converter;

import com.wxcount.iam.sdk.enums.MfaType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ConverterTest {

  @Test
  @DisplayName("MfaTypeConverter：convertToDatabaseColumn null → null")
  void mfaTypeConverter_nullToNull() {
    MfaTypeConverter converter = new MfaTypeConverter();
    assertThat(converter.convertToDatabaseColumn(null)).isNull();
  }

  @Test
  @DisplayName("MfaTypeConverter：convertToDatabaseColumn TOTP → 'totp'")
  void mfaTypeConverter_totpToDb() {
    MfaTypeConverter converter = new MfaTypeConverter();
    assertThat(converter.convertToDatabaseColumn(MfaType.TOTP)).isEqualTo("totp");
  }

  @Test
  @DisplayName("MfaTypeConverter：convertToDatabaseColumn NONE → 'none'")
  void mfaTypeConverter_noneToDb() {
    MfaTypeConverter converter = new MfaTypeConverter();
    assertThat(converter.convertToDatabaseColumn(MfaType.NONE)).isEqualTo("none");
  }

  @Test
  @DisplayName("MfaTypeConverter：convertToEntityAttribute null → null")
  void mfaTypeConverter_nullFromDb() {
    MfaTypeConverter converter = new MfaTypeConverter();
    assertThat(converter.convertToEntityAttribute(null)).isNull();
  }

  @Test
  @DisplayName("MfaTypeConverter：convertToEntityAttribute 'totp' → TOTP")
  void mfaTypeConverter_totpFromDb() {
    MfaTypeConverter converter = new MfaTypeConverter();
    assertThat(converter.convertToEntityAttribute("totp")).isEqualTo(MfaType.TOTP);
  }

  @Test
  @DisplayName("MfaTypeConverter：convertToEntityAttribute 'none' → NONE")
  void mfaTypeConverter_noneFromDb() {
    MfaTypeConverter converter = new MfaTypeConverter();
    assertThat(converter.convertToEntityAttribute("none")).isEqualTo(MfaType.NONE);
  }
}
