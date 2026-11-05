/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.error;

import com.wxcount.common.error.ErrorCodeRegistry;
import com.wxcount.iam.sdk.error.TeamErrorCode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TeamErrorCodeTest {

  @Test
  @DisplayName("10 个错误码全部注册 + 格式合法")
  void allCodesRegisteredAndFormatValid() {
    assertEquals(10, TeamErrorCode.values().length);
    for (TeamErrorCode c : TeamErrorCode.values()) {
      assertTrue(c.code().matches("^TEAM-\\d{4}$"), "格式非法: " + c.code());
      if (!ErrorCodeRegistry.isRegistered(c.code())) {
        ErrorCodeRegistry.register(c);
      }
      assertTrue(ErrorCodeRegistry.isRegistered(c.code()), "未注册: " + c.code());
    }
  }

  @Test
  @DisplayName("code 值正确（TEAM-2001 ~ TEAM-2010）")
  void codeValues() {
    assertEquals("TEAM-2001", TeamErrorCode.NOT_FOUND.code());
    assertEquals("TEAM-2002", TeamErrorCode.HAS_CHILDREN.code());
    assertEquals("TEAM-2003", TeamErrorCode.IS_BUILTIN.code());
    assertEquals("TEAM-2004", TeamErrorCode.CODE_CONFLICT.code());
    assertEquals("TEAM-2005", TeamErrorCode.CYCLE.code());
    assertEquals("TEAM-2006", TeamErrorCode.MEMBER_ALREADY_BOUND.code());
    assertEquals("TEAM-2007", TeamErrorCode.MEMBER_NOT_FOUND.code());
    assertEquals("TEAM-2008", TeamErrorCode.PRIMARY_TEAM_CONFLICT.code());
    assertEquals("TEAM-2009", TeamErrorCode.HAS_OWNED_RESOURCES.code());
    assertEquals("TEAM-2010", TeamErrorCode.NAME_CONFLICT.code());
  }

  @Test
  @DisplayName("httpStatus 正确（404/409/403/400）")
  void httpStatusCorrect() {
    assertEquals(404, TeamErrorCode.NOT_FOUND.httpStatus());
    assertEquals(409, TeamErrorCode.HAS_CHILDREN.httpStatus());
    assertEquals(403, TeamErrorCode.IS_BUILTIN.httpStatus());
    assertEquals(409, TeamErrorCode.CODE_CONFLICT.httpStatus());
    assertEquals(400, TeamErrorCode.CYCLE.httpStatus());
    assertEquals(409, TeamErrorCode.MEMBER_ALREADY_BOUND.httpStatus());
    assertEquals(404, TeamErrorCode.MEMBER_NOT_FOUND.httpStatus());
    assertEquals(409, TeamErrorCode.PRIMARY_TEAM_CONFLICT.httpStatus());
    assertEquals(409, TeamErrorCode.HAS_OWNED_RESOURCES.httpStatus());
    assertEquals(409, TeamErrorCode.NAME_CONFLICT.httpStatus());
  }

  @Test
  @DisplayName("modulePrefix + messageKey 正确")
  void prefixAndMessageKey() {
    for (TeamErrorCode c : TeamErrorCode.values()) {
      assertEquals("TEAM", c.modulePrefix(), "前缀应为 TEAM: " + c);
      assertTrue(c.messageKey().startsWith("team."), "messageKey 应以 team. 开头: " + c.messageKey());
    }
  }
}
