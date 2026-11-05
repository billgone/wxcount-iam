/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.converter;

import com.wxcount.iam.sdk.enums.AccountType;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class AccountTypeConverter implements AttributeConverter<AccountType, String> {
  @Override
  public String convertToDatabaseColumn(AccountType attribute) {
    return attribute == null ? null : attribute.getDbValue();
  }

  @Override
  public AccountType convertToEntityAttribute(String dbData) {
    return AccountType.fromDbValue(dbData);
  }
}
