/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.entity;

public enum PltAdminRole {
  SUPER_ADMIN,
  ADMIN,
  OPERATOR;

  public static PltAdminRole parse(String value) {
    if (value == null) {
      return ADMIN;
    }
    for (PltAdminRole r : values()) {
      if (r.name().equals(value)) {
        return r;
      }
    }
    return ADMIN;
  }
}
