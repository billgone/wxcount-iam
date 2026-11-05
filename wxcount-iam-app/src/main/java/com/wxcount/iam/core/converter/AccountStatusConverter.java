/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.converter;

import com.wxcount.iam.sdk.enums.AccountStatus;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class AccountStatusConverter implements AttributeConverter<AccountStatus, String> {
  @Override
  public String convertToDatabaseColumn(AccountStatus attribute) {
    return attribute == null ? null : attribute.getDbValue();
  }

  @Override
  public AccountStatus convertToEntityAttribute(String dbData) {
    return AccountStatus.fromDbValue(dbData);
  }
}
