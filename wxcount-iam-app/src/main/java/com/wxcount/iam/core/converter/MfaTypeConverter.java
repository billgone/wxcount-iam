/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.converter;

import com.wxcount.iam.sdk.enums.MfaType;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class MfaTypeConverter implements AttributeConverter<MfaType, String> {
  @Override
  public String convertToDatabaseColumn(MfaType attribute) {
    return attribute == null ? null : attribute.getDbValue();
  }

  @Override
  public MfaType convertToEntityAttribute(String dbData) {
    return MfaType.fromDbValue(dbData);
  }
}
