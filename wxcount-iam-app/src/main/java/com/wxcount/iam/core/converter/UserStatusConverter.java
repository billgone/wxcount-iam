/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.converter;

import com.wxcount.iam.sdk.enums.UserStatus;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class UserStatusConverter implements AttributeConverter<UserStatus, String> {
  @Override
  public String convertToDatabaseColumn(UserStatus attribute) {
    return attribute == null ? null : attribute.wireValue();
  }

  @Override
  public UserStatus convertToEntityAttribute(String dbData) {
    return UserStatus.fromDbValue(dbData);
  }
}
