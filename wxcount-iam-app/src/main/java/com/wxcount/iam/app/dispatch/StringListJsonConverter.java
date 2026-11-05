/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.app.dispatch;

import com.wxcount.common.json.JacksonHelper;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.util.List;
import tools.jackson.core.type.TypeReference;

@Converter
public class StringListJsonConverter implements AttributeConverter<List<String>, String> {

  private static final TypeReference<List<String>> STRING_LIST = new TypeReference<>() {};

  @Override
  public String convertToDatabaseColumn(List<String> attribute) {
    return JacksonHelper.str(attribute == null ? List.of() : attribute);
  }

  @Override
  public List<String> convertToEntityAttribute(String dbData) {
    return dbData == null ? List.of() : JacksonHelper.from(dbData, STRING_LIST);
  }
}
