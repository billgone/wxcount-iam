/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.sdk.error;

import com.wxcount.common.error.ErrorCodeRegistry;
import com.wxcount.common.error.StandardErrorCode;

public enum TeamErrorCode implements StandardErrorCode {
  NOT_FOUND("TEAM", 2001, "team.not_found", 404),
  HAS_CHILDREN("TEAM", 2002, "team.has_children", 409),
  IS_BUILTIN("TEAM", 2003, "team.is_builtin", 403),
  CODE_CONFLICT("TEAM", 2004, "team.code_conflict", 409),
  CYCLE("TEAM", 2005, "team.cycle", 400),
  MEMBER_ALREADY_BOUND("TEAM", 2006, "team.member_already_bound", 409),
  MEMBER_NOT_FOUND("TEAM", 2007, "team.member_not_found", 404),
  PRIMARY_TEAM_CONFLICT("TEAM", 2008, "team.primary_team_conflict", 409),

  HAS_OWNED_RESOURCES("TEAM", 2009, "team.has_owned_resources", 409),

  NAME_CONFLICT("TEAM", 2010, "team.name_conflict", 409);

  private final String modulePrefix;

  private final int sequence;

  private final String messageKey;

  private final int httpStatus;

  TeamErrorCode(String modulePrefix, int sequence, String messageKey, int httpStatus) {
    this.modulePrefix = modulePrefix;
    this.sequence = sequence;
    this.messageKey = messageKey;
    this.httpStatus = httpStatus;
  }

  @Override
  public String modulePrefix() {
    return modulePrefix;
  }

  @Override
  public int sequence() {
    return sequence;
  }

  @Override
  public String messageKey() {
    return messageKey;
  }

  @Override
  public int httpStatus() {
    return httpStatus;
  }

  static {
    for (TeamErrorCode c : values()) {
      ErrorCodeRegistry.register(c);
    }
  }
}
