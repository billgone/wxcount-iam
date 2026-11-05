/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.sdk.api.iam;

import java.util.List;

public interface IamTeamChainApi {

  String ROOT_TEAM_CODE = "root";

  List<String> getAncestorTeamIds(String teamId);

  String getRootTeamId();
}
