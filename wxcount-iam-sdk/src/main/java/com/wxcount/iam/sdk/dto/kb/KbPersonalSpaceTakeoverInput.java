/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.sdk.dto.kb;

public record KbPersonalSpaceTakeoverInput(
    String tenantCode, String ownerUserId, Direction direction) {

  public enum Direction {

    TAKEOVER,

    RETURN
  }
}
