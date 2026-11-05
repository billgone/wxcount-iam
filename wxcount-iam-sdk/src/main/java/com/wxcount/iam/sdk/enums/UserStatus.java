/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.sdk.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.wxcount.common.exception.SystemException;
import com.wxcount.iam.sdk.error.IamErrorCode;

public enum UserStatus {
  ACTIVE("active"),
  INACTIVE("inactive");

  private final String wireValue;

  UserStatus(String wireValue) {
    this.wireValue = wireValue;
  }

  @JsonValue
  public String wireValue() {
    return wireValue;
  }

  public static UserStatus fromWireValue(String s) {
    if (s == null) {
      return null;
    }
    for (UserStatus status : values()) {
      if (status.wireValue.equalsIgnoreCase(s)) {
        return status;
      }
    }
    return null;
  }

  @JsonCreator
  public static UserStatus fromJson(String value) {
    UserStatus status = fromWireValue(value);
    if (status == null) {
      throw new SystemException(
          IamErrorCode.FIELD_DRIFT_DETECTED, "Unknown iam_user.status value: " + value);
    }
    return status;
  }

  public static UserStatus fromDbValue(String dbValue) {
    if (dbValue == null) {
      return null;
    }
    for (UserStatus status : values()) {
      if (status.wireValue.equals(dbValue)) {
        return status;
      }
    }
    return null;
  }
}
