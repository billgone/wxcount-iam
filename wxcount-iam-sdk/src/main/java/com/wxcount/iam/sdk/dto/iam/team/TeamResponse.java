package com.wxcount.iam.sdk.dto.iam.team;

public record TeamResponse(
    String id, String code, String name, String parentId, String path, Boolean isBuiltin) {}
