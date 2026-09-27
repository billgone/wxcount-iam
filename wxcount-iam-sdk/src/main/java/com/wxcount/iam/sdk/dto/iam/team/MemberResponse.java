package com.wxcount.iam.sdk.dto.iam.team;

public record MemberResponse(
    String userId,
    String username,
    String displayName,
    String teamId,
    String teamCode,
    String positionId,
    String positionCode,
    Boolean isPrimary) {}
