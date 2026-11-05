/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.converter;

import com.wxcount.iam.core.acl.ResourceType;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ResourceTypeConverterTest {

  @Test
  void convertToDatabaseColumn_null_returnsNull() {
    assertThat(new ResourceTypeConverter().convertToDatabaseColumn(null)).isNull();
  }

  @Test
  void convertToDatabaseColumn_kbCategory_returnsUppercase() {
    assertThat(new ResourceTypeConverter().convertToDatabaseColumn(ResourceType.KB_CATEGORY))
        .isEqualTo("KB_CATEGORY");
  }

  @Test
  void convertToDatabaseColumn_iamUser_returnsUppercase() {
    assertThat(new ResourceTypeConverter().convertToDatabaseColumn(ResourceType.IAM_USER))
        .isEqualTo("IAM_USER");
  }

  @Test
  void convertToEntityAttribute_null_returnsNull() {
    assertThat(new ResourceTypeConverter().convertToEntityAttribute(null)).isNull();
  }

  @Test
  void convertToEntityAttribute_kbCategory_returnsEnum() {
    assertThat(new ResourceTypeConverter().convertToEntityAttribute("KB_CATEGORY"))
        .isEqualTo(ResourceType.KB_CATEGORY);
  }

  @Test
  void convertToEntityAttribute_iamUser_returnsEnum() {
    assertThat(new ResourceTypeConverter().convertToEntityAttribute("IAM_USER"))
        .isEqualTo(ResourceType.IAM_USER);
  }
}
