/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.team;

import com.wxcount.framework.tenant.TenantContext;
import com.wxcount.iam.core.acl.AclChangedPublisher;
import com.wxcount.iam.sdk.api.iam.TeamApi;
import com.wxcount.iam.sdk.dto.iam.team.MemberBindRequest;
import com.wxcount.iam.sdk.dto.iam.team.TeamCreateRequest;
import com.wxcount.iam.sdk.dto.iam.team.TeamMoveRequest;
import com.wxcount.iam.sdk.dto.iam.team.TeamUpdateRequest;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TeamFacade implements TeamApi {

  private final TeamTreeService teamTreeService;
  private final TeamMemberService memberService;
  private final AclChangedPublisher aclChangedPublisher;
  private final TenantContext tenantContext;

  public TeamFacade(
      TeamTreeService teamTreeService,
      TeamMemberService memberService,
      AclChangedPublisher aclChangedPublisher,
      TenantContext tenantContext) {
    this.teamTreeService = teamTreeService;
    this.memberService = memberService;
    this.aclChangedPublisher = aclChangedPublisher;
    this.tenantContext = tenantContext;
  }

  @Override
  @Transactional("iamTransactionManager")
  public com.wxcount.iam.sdk.dto.iam.team.TeamResponse createTeam(TeamCreateRequest request) {
    return teamTreeService.createNode(request.code(), request.name(), request.parentId());
  }

  @Override
  @Transactional(value = "iamTransactionManager", readOnly = true)
  public List<com.wxcount.iam.sdk.dto.iam.team.TeamTreeNodeResponse> getTree() {
    return teamTreeService.getTree();
  }

  @Override
  @Transactional(value = "iamTransactionManager", readOnly = true)
  public com.wxcount.iam.sdk.dto.iam.team.TeamResponse getTeam(String id) {
    return teamTreeService.getNode(id);
  }

  @Override
  @Transactional(value = "iamTransactionManager", readOnly = true)
  public List<com.wxcount.iam.sdk.dto.iam.team.TeamResponse> getChildren(String id) {
    return teamTreeService.getChildren(id);
  }

  @Override
  @Transactional(value = "iamTransactionManager", readOnly = true)
  public List<com.wxcount.iam.sdk.dto.iam.team.TeamResponse> getDescendants(String id) {
    return teamTreeService.getDescendants(id);
  }

  @Override
  @Transactional("iamTransactionManager")
  public com.wxcount.iam.sdk.dto.iam.team.TeamResponse updateTeam(
      String id, TeamUpdateRequest request) {
    return teamTreeService.updateNode(id, request.code(), request.name());
  }

  @Override
  @Transactional("iamTransactionManager")
  public void moveTeam(String id, TeamMoveRequest request) {
    teamTreeService.moveNode(id, request.targetParentId());
  }

  @Override
  @Transactional("iamTransactionManager")
  public void deleteTeam(String id) {
    teamTreeService.deleteNode(id);
  }

  @Override
  @Transactional("iamTransactionManager")
  public com.wxcount.iam.sdk.dto.iam.team.MemberResponse addMember(
      String teamId, MemberBindRequest request) {
    com.wxcount.iam.sdk.dto.iam.team.MemberResponse member =
        memberService.bindMember(
            request.userId(),
            teamId,
            request.positionId(),
            Boolean.TRUE.equals(request.isPrimary()));

    aclChangedPublisher.publishMembershipChanged(
        tenantContext.getCurrentTenantCode(), request.userId());
    return member;
  }

  @Override
  @Transactional(value = "iamTransactionManager", readOnly = true)
  public List<com.wxcount.iam.sdk.dto.iam.team.MemberResponse> getMembers(String teamId) {
    return memberService.findByTeamSubtree(teamId);
  }

  @Override
  @Transactional("iamTransactionManager")
  public void setPrimary(String teamId, String userId) {
    memberService.setPrimary(userId, teamId);
  }

  @Override
  @Transactional("iamTransactionManager")
  public void removeMember(String teamId, String userId) {
    memberService.unbindMember(userId, teamId);

    aclChangedPublisher.publishMembershipChanged(tenantContext.getCurrentTenantCode(), userId);
  }
}
