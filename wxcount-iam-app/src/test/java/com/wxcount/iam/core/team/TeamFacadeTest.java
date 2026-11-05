/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.team;

import com.wxcount.iam.sdk.dto.iam.team.MemberBindRequest;
import com.wxcount.iam.sdk.dto.iam.team.MemberResponse;
import com.wxcount.iam.sdk.dto.iam.team.TeamCreateRequest;
import com.wxcount.iam.sdk.dto.iam.team.TeamMoveRequest;
import com.wxcount.iam.sdk.dto.iam.team.TeamResponse;
import com.wxcount.iam.sdk.dto.iam.team.TeamTreeNodeResponse;
import com.wxcount.iam.sdk.dto.iam.team.TeamUpdateRequest;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TeamFacadeTest {

  private TeamTreeService teamTreeService;
  private TeamMemberService memberService;
  private com.wxcount.iam.core.acl.AclChangedPublisher aclChangedPublisher;
  private com.wxcount.framework.tenant.TenantContext tenantContext;
  private TeamFacade facade;

  @BeforeEach
  void setUp() {
    teamTreeService = mock(TeamTreeService.class);
    memberService = mock(TeamMemberService.class);
    aclChangedPublisher = mock(com.wxcount.iam.core.acl.AclChangedPublisher.class);
    tenantContext = mock(com.wxcount.framework.tenant.TenantContext.class);
    when(tenantContext.getCurrentTenantCode()).thenReturn("t");
    facade = new TeamFacade(teamTreeService, memberService, aclChangedPublisher, tenantContext);
  }

  @Test
  @DisplayName("createTeam：委托 code/name/parentId 给 service 并映射 SDK 响应")
  void createTeam_delegatesAndMaps() {
    TeamCreateRequest req = new TeamCreateRequest("team-a", "Team A", "10");
    TeamResponse serverResp = new TeamResponse("1", "team-a", "Team A", "10", "10.1", false);
    when(teamTreeService.createNode("team-a", "Team A", "10")).thenReturn(serverResp);

    com.wxcount.iam.sdk.dto.iam.team.TeamResponse r = facade.createTeam(req);

    verify(teamTreeService).createNode("team-a", "Team A", "10");
    assertEquals("1", r.id());
    assertEquals("team-a", r.code());
    assertEquals("Team A", r.name());
    assertEquals("10", r.parentId());
    assertEquals("10.1", r.path());
    assertFalse(r.isBuiltin());
  }

  @Test
  @DisplayName("getTree：递归映射树节点，children 非空时递归转换")
  void getTree_mapsTreeRecursively() {
    TeamTreeNodeResponse childLeaf =
        new TeamTreeNodeResponse("2", "c", "C", "1", "1.2", false, List.of());
    TeamTreeNodeResponse root =
        new TeamTreeNodeResponse("1", "root", "Root", null, "1", true, List.of(childLeaf));
    when(teamTreeService.getTree()).thenReturn(List.of(root));

    List<com.wxcount.iam.sdk.dto.iam.team.TeamTreeNodeResponse> tree = facade.getTree();

    assertEquals(1, tree.size());
    com.wxcount.iam.sdk.dto.iam.team.TeamTreeNodeResponse sdkRoot = tree.get(0);
    assertEquals("1", sdkRoot.id());
    assertTrue(sdkRoot.isBuiltin());
    assertEquals(1, sdkRoot.children().size());
    assertEquals("2", sdkRoot.children().get(0).id());
  }

  @Test
  @DisplayName("getTeam：委托 id 并映射单响应")
  void getTeam_delegatesAndMaps() {
    TeamResponse serverResp = new TeamResponse("5", "t5", "T5", "1", "1.5", false);
    when(teamTreeService.getNode("5")).thenReturn(serverResp);

    com.wxcount.iam.sdk.dto.iam.team.TeamResponse r = facade.getTeam("5");

    verify(teamTreeService).getNode("5");
    assertEquals("5", r.id());
  }

  @Test
  @DisplayName("getChildren：委托 id 并映射列表")
  void getChildren_delegatesAndMaps() {
    when(teamTreeService.getChildren("1"))
        .thenReturn(
            List.of(
                new TeamResponse("2", "c2", "C2", "1", "1.2", false),
                new TeamResponse("3", "c3", "C3", "1", "1.3", true)));

    List<com.wxcount.iam.sdk.dto.iam.team.TeamResponse> r = facade.getChildren("1");

    verify(teamTreeService).getChildren("1");
    assertEquals(2, r.size());
    assertEquals("2", r.get(0).id());
    assertTrue(r.get(1).isBuiltin());
  }

  @Test
  @DisplayName("getDescendants：委托 id 并映射列表")
  void getDescendants_delegatesAndMaps() {
    when(teamTreeService.getDescendants("1"))
        .thenReturn(List.of(new TeamResponse("4", "d4", "D4", "1", "1.4", false)));

    List<com.wxcount.iam.sdk.dto.iam.team.TeamResponse> r = facade.getDescendants("1");

    verify(teamTreeService).getDescendants("1");
    assertEquals(1, r.size());
    assertEquals("4", r.get(0).id());
  }

  @Test
  @DisplayName("updateTeam：委托 id+code+name 并映射响应")
  void updateTeam_delegatesAndMaps() {
    TeamUpdateRequest req = new TeamUpdateRequest("new-code", "New Name");
    when(teamTreeService.updateNode("7", "new-code", "New Name"))
        .thenReturn(new TeamResponse("7", "new-code", "New Name", "1", "1.7", false));

    com.wxcount.iam.sdk.dto.iam.team.TeamResponse r = facade.updateTeam("7", req);

    verify(teamTreeService).updateNode("7", "new-code", "New Name");
    assertEquals("7", r.id());
  }

  @Test
  @DisplayName("moveTeam：委托 id+targetParentId")
  void moveTeam_delegatesTargetParentId() {
    TeamMoveRequest req = new TeamMoveRequest("20");
    facade.moveTeam("7", req);

    verify(teamTreeService).moveNode("7", "20");
  }

  @Test
  @DisplayName("deleteTeam：委托 id")
  void deleteTeam_delegatesId() {
    facade.deleteTeam("9");
    verify(teamTreeService).deleteNode("9");
  }

  @Test
  @DisplayName("addMember：isPrimary=null 转成 false 委托，并映射响应")
  void addMember_nullIsPrimaryBecomesFalse() {
    MemberBindRequest req = new MemberBindRequest("100", "5", null);
    when(memberService.bindMember("100", "7", "5", false))
        .thenReturn(new MemberResponse("100", "u100", "User 100", "7", "t7", "5", "pos5", false));

    com.wxcount.iam.sdk.dto.iam.team.MemberResponse r = facade.addMember("7", req);

    verify(memberService).bindMember("100", "7", "5", false);
    assertEquals("100", r.userId());
    assertEquals("7", r.teamId());
    assertEquals("pos5", r.positionCode());
    assertFalse(r.isPrimary());

    verify(aclChangedPublisher).publishMembershipChanged("t", "100");
  }

  @Test
  @DisplayName("addMember：isPrimary=true 委托 true 并映射")
  void addMember_trueIsPrimaryDelegated() {
    MemberBindRequest req = new MemberBindRequest("101", "6", true);
    when(memberService.bindMember("101", "7", "6", true))
        .thenReturn(new MemberResponse("101", "u101", "User 101", "7", "t7", "6", "pos6", true));

    com.wxcount.iam.sdk.dto.iam.team.MemberResponse r = facade.addMember("7", req);

    verify(memberService).bindMember("101", "7", "6", true);
    assertTrue(r.isPrimary());
  }

  @Test
  @DisplayName("getMembers：委托 teamId 并映射成员列表")
  void getMembers_delegatesAndMaps() {
    when(memberService.findByTeamSubtree("7"))
        .thenReturn(
            List.of(new MemberResponse("100", "u100", "U100", "7", "t7", "5", "pos5", true)));

    List<com.wxcount.iam.sdk.dto.iam.team.MemberResponse> r = facade.getMembers("7");

    verify(memberService).findByTeamSubtree("7");
    assertEquals(1, r.size());
    assertEquals("100", r.get(0).userId());
    assertEquals("t7", r.get(0).teamCode());
  }

  @Test
  @DisplayName("setPrimary：委托 teamId+userId")
  void setPrimary_delegates() {
    facade.setPrimary("7", "200");
    verify(memberService).setPrimary("200", "7");
  }

  @Test
  @DisplayName("removeMember：委托 teamId+userId")
  void removeMember_delegates() {
    facade.removeMember("7", "200");
    verify(memberService).unbindMember("200", "7");

    verify(aclChangedPublisher).publishMembershipChanged("t", "200");
  }
}
