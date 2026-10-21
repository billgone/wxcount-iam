/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MIT
 */
package com.wxcount.iam.sdk.dto.kb;

public record KbPersonalSpaceTakeoverInput(
    String tenantCode, String ownerUserId, Direction direction) {

  public enum Direction {

    TAKEOVER,

    RETURN
  }
}
