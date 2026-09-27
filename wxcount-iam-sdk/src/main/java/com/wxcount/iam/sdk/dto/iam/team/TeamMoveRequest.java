package com.wxcount.iam.sdk.dto.iam.team;

import jakarta.validation.constraints.NotNull;

public record TeamMoveRequest(@NotNull String targetParentId) {}
