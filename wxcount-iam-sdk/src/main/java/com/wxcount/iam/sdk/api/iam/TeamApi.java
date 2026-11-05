/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.sdk.api.iam;

import com.wxcount.iam.sdk.dto.iam.team.MemberBindRequest;
import com.wxcount.iam.sdk.dto.iam.team.MemberResponse;
import com.wxcount.iam.sdk.dto.iam.team.TeamCreateRequest;
import com.wxcount.iam.sdk.dto.iam.team.TeamMoveRequest;
import com.wxcount.iam.sdk.dto.iam.team.TeamResponse;
import com.wxcount.iam.sdk.dto.iam.team.TeamTreeNodeResponse;
import com.wxcount.iam.sdk.dto.iam.team.TeamUpdateRequest;
import java.util.List;

public interface TeamApi {

  TeamResponse createTeam(TeamCreateRequest request);

  List<TeamTreeNodeResponse> getTree();

  TeamResponse getTeam(String id);

  List<TeamResponse> getChildren(String id);

  List<TeamResponse> getDescendants(String id);

  TeamResponse updateTeam(String id, TeamUpdateRequest request);

  void moveTeam(String id, TeamMoveRequest request);

  void deleteTeam(String id);

  MemberResponse addMember(String teamId, MemberBindRequest request);

  List<MemberResponse> getMembers(String teamId);

  void setPrimary(String teamId, String userId);

  void removeMember(String teamId, String userId);
}
