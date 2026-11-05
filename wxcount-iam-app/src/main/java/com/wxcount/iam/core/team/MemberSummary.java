/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.team;

@SuppressWarnings("PMD.BooleanGetMethodName")
public interface MemberSummary {

  String getUserId();

  String getUsername();

  String getDisplayName();

  String getTeamId();

  String getTeamCode();

  String getPositionId();

  String getPositionCode();

  Boolean getIsPrimary();
}
