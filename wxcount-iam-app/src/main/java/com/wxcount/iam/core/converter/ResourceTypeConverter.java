/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.converter;

import com.wxcount.iam.core.acl.ResourceType;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class ResourceTypeConverter implements AttributeConverter<ResourceType, String> {
  @Override
  public String convertToDatabaseColumn(ResourceType attribute) {
    return attribute == null ? null : attribute.name();
  }

  @Override
  public ResourceType convertToEntityAttribute(String dbData) {
    return dbData == null ? null : ResourceType.fromString(dbData);
  }
}
