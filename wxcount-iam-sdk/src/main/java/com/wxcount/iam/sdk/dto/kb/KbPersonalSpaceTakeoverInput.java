package com.wxcount.iam.sdk.dto.kb;

public record KbPersonalSpaceTakeoverInput(
    String tenantCode, String ownerUserId, Direction direction) {

  public enum Direction {

    TAKEOVER,

    RETURN
  }
}
