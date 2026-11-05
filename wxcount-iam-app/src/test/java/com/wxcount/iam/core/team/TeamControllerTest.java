/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.team;

import com.wxcount.iam.sdk.api.iam.TeamApi;
import com.wxcount.iam.sdk.dto.iam.team.MemberBindRequest;
import com.wxcount.iam.sdk.dto.iam.team.MemberResponse;
import com.wxcount.iam.sdk.dto.iam.team.TeamCreateRequest;
import com.wxcount.iam.sdk.dto.iam.team.TeamMoveRequest;
import com.wxcount.iam.sdk.dto.iam.team.TeamResponse;
import com.wxcount.iam.sdk.dto.iam.team.TeamTreeNodeResponse;
import com.wxcount.iam.sdk.dto.iam.team.TeamUpdateRequest;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TeamControllerTest {

  @Mock TeamApi teamApi;

  @InjectMocks TeamController controller;

  @Test
  @DisplayName("createTeam：委托给 TeamApi")
  void createTeam_delegates() {
    TeamCreateRequest request = new TeamCreateRequest("team1", "Team 1", "30");
    TeamResponse expected = new TeamResponse("10", "team1", "Team 1", "30", "/root", false);
    when(teamApi.createTeam(request)).thenReturn(expected);

    TeamResponse result = controller.createTeam(request);

    assertThat(result.id()).isEqualTo("10");
    verify(teamApi).createTeam(request);
  }

  @Test
  @DisplayName("getTree：委托给 TeamApi")
  void getTree_delegates() {
    TeamTreeNodeResponse node =
        TeamTreeNodeResponse.leaf("10", "team1", "Team 1", "30", "/root", false);
    when(teamApi.getTree()).thenReturn(List.of(node));

    List<TeamTreeNodeResponse> result = controller.getTree();

    assertThat(result).hasSize(1);
    verify(teamApi).getTree();
  }

  @Test
  @DisplayName("getTeam：委托给 TeamApi")
  void getTeam_delegates() {
    TeamResponse expected = new TeamResponse("10", "team1", "Team 1", "30", "/root", false);
    when(teamApi.getTeam(eq("10"))).thenReturn(expected);

    TeamResponse result = controller.getTeam("10");

    assertThat(result.id()).isEqualTo("10");
    verify(teamApi).getTeam(eq("10"));
  }

  @Test
  @DisplayName("getChildren：委托给 TeamApi")
  void getChildren_delegates() {
    TeamResponse child = new TeamResponse("20", "child", "Child", "10", "/root/child", false);
    when(teamApi.getChildren(eq("10"))).thenReturn(List.of(child));

    List<TeamResponse> result = controller.getChildren("10");

    assertThat(result).hasSize(1);
    assertThat(result.get(0).id()).isEqualTo("20");
    verify(teamApi).getChildren(eq("10"));
  }

  @Test
  @DisplayName("getDescendants：委托给 TeamApi")
  void getDescendants_delegates() {
    TeamResponse descendant =
        new TeamResponse("30", "desc", "Descendant", "10", "/root/desc", false);
    when(teamApi.getDescendants(eq("10"))).thenReturn(List.of(descendant));

    List<TeamResponse> result = controller.getDescendants("10");

    assertThat(result).hasSize(1);
    verify(teamApi).getDescendants(eq("10"));
  }

  @Test
  @DisplayName("updateTeam：委托给 TeamApi")
  void updateTeam_delegates() {
    TeamUpdateRequest request = new TeamUpdateRequest("team1", "Updated Name");
    TeamResponse expected = new TeamResponse("10", "team1", "Updated Name", "30", "/root", false);
    when(teamApi.updateTeam(eq("10"), any(TeamUpdateRequest.class))).thenReturn(expected);

    TeamResponse result = controller.updateTeam("10", request);

    assertThat(result.name()).isEqualTo("Updated Name");
    verify(teamApi).updateTeam(eq("10"), any(TeamUpdateRequest.class));
  }

  @Test
  @DisplayName("moveTeam：委托给 TeamApi")
  void moveTeam_delegates() {
    TeamMoveRequest request = new TeamMoveRequest("40");
    controller.moveTeam("10", request);

    verify(teamApi).moveTeam(eq("10"), any(TeamMoveRequest.class));
  }

  @Test
  @DisplayName("deleteTeam：委托给 TeamApi")
  void deleteTeam_delegates() {
    controller.deleteTeam("10");

    verify(teamApi).deleteTeam(eq("10"));
  }

  @Test
  @DisplayName("addMember：委托给 TeamApi")
  void addMember_delegates() {
    MemberBindRequest request = new MemberBindRequest("20", null, false);
    MemberResponse expected =
        new MemberResponse("20", "john", "John Doe", "10", "team1", null, null, false);
    when(teamApi.addMember(eq("10"), any(MemberBindRequest.class))).thenReturn(expected);

    MemberResponse result = controller.addMember("10", request);

    assertThat(result.userId()).isEqualTo("20");
    verify(teamApi).addMember(eq("10"), any(MemberBindRequest.class));
  }

  @Test
  @DisplayName("getMembers：委托给 TeamApi")
  void getMembers_delegates() {
    MemberResponse member =
        new MemberResponse("20", "john", "John Doe", "10", "team1", null, null, false);
    when(teamApi.getMembers(eq("10"))).thenReturn(List.of(member));

    List<MemberResponse> result = controller.getMembers("10");

    assertThat(result).hasSize(1);
    verify(teamApi).getMembers(eq("10"));
  }

  @Test
  @DisplayName("setPrimary：委托给 TeamApi")
  void setPrimary_delegates() {
    controller.setPrimary("10", "20");

    verify(teamApi).setPrimary(eq("10"), eq("20"));
  }

  @Test
  @DisplayName("removeMember：委托给 TeamApi")
  void removeMember_delegates() {
    controller.removeMember("10", "20");

    verify(teamApi).removeMember(eq("10"), eq("20"));
  }
}
