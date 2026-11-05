/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.converter;

import com.wxcount.iam.core.acl.SubjectType;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class SubjectTypeConverter implements AttributeConverter<SubjectType, String> {
  @Override
  public String convertToDatabaseColumn(SubjectType attribute) {
    return attribute == null ? null : attribute.name();
  }

  @Override
  public SubjectType convertToEntityAttribute(String dbData) {
    return dbData == null ? null : SubjectType.fromString(dbData);
  }
}
