/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.converter;

import com.wxcount.iam.core.acl.SubjectType;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SubjectTypeConverterTest {

  @Test
  void convertToDatabaseColumn_null_returnsNull() {
    assertThat(new SubjectTypeConverter().convertToDatabaseColumn(null)).isNull();
  }

  @Test
  void convertToDatabaseColumn_user_returnsUppercase() {
    assertThat(new SubjectTypeConverter().convertToDatabaseColumn(SubjectType.USER))
        .isEqualTo("USER");
  }

  @Test
  void convertToDatabaseColumn_team_returnsUppercase() {
    assertThat(new SubjectTypeConverter().convertToDatabaseColumn(SubjectType.TEAM))
        .isEqualTo("TEAM");
  }

  @Test
  void convertToDatabaseColumn_client_returnsUppercase() {
    assertThat(new SubjectTypeConverter().convertToDatabaseColumn(SubjectType.CLIENT))
        .isEqualTo("CLIENT");
  }

  @Test
  void convertToEntityAttribute_null_returnsNull() {
    assertThat(new SubjectTypeConverter().convertToEntityAttribute(null)).isNull();
  }

  @Test
  void convertToEntityAttribute_user_returnsEnum() {
    assertThat(new SubjectTypeConverter().convertToEntityAttribute("USER"))
        .isEqualTo(SubjectType.USER);
  }

  @Test
  void convertToEntityAttribute_team_returnsEnum() {
    assertThat(new SubjectTypeConverter().convertToEntityAttribute("TEAM"))
        .isEqualTo(SubjectType.TEAM);
  }

  @Test
  void convertToEntityAttribute_client_returnsEnum() {
    assertThat(new SubjectTypeConverter().convertToEntityAttribute("CLIENT"))
        .isEqualTo(SubjectType.CLIENT);
  }
}
