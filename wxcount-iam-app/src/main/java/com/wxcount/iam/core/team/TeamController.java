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
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController

@SuppressWarnings("PMD.TooManyMethods")
public class TeamController implements TeamApi {

  private final TeamApi teamApi;

  public TeamController(TeamApi teamApi) {
    this.teamApi = teamApi;
  }

  @Override
  public TeamResponse createTeam(TeamCreateRequest request) {
    return teamApi.createTeam(request);
  }

  @Override
  public List<TeamTreeNodeResponse> getTree() {
    return teamApi.getTree();
  }

  @Override
  public TeamResponse getTeam(String id) {
    return teamApi.getTeam(id);
  }

  @Override
  public List<TeamResponse> getChildren(String id) {
    return teamApi.getChildren(id);
  }

  @Override
  public List<TeamResponse> getDescendants(String id) {
    return teamApi.getDescendants(id);
  }

  @Override
  public TeamResponse updateTeam(String id, TeamUpdateRequest request) {
    return teamApi.updateTeam(id, request);
  }

  @Override
  public void moveTeam(String id, TeamMoveRequest request) {
    teamApi.moveTeam(id, request);
  }

  @Override
  public void deleteTeam(String id) {
    teamApi.deleteTeam(id);
  }

  @Override
  public MemberResponse addMember(String teamId, MemberBindRequest request) {
    return teamApi.addMember(teamId, request);
  }

  @Override
  public List<MemberResponse> getMembers(String teamId) {
    return teamApi.getMembers(teamId);
  }

  @Override
  public void setPrimary(String teamId, String userId) {
    teamApi.setPrimary(teamId, userId);
  }

  @Override
  public void removeMember(String teamId, String userId) {
    teamApi.removeMember(teamId, userId);
  }

  private static final String TEAM_VIEW = "@aclAuthz.hasOnTeam('IAM_TEAM_VIEW', #id)";
  private static final String TEAM_MANAGE = "@aclAuthz.hasOnTeam('IAM_TEAM_MANAGE', #id)";
  private static final String TEAM_MEMBER_MANAGE =
      "@aclAuthz.hasOnTeamScope('IAM_TEAM_MEMBER_MANAGE',"
          + " T(com.wxcount.iam.core.acl.ResourceType).IAM_TEAM, #id)";
  private static final String ROOT_TEAM_VIEW =
      "@aclAuthz.hasOnRoot('IAM_TEAM_VIEW', T(com.wxcount.iam.core.acl.ResourceType).IAM_TEAM)";
  private static final String ROOT_TEAM_MANAGE =
      "@aclAuthz.hasOnRoot('IAM_TEAM_MANAGE', T(com.wxcount.iam.core.acl.ResourceType).IAM_TEAM)";

  @PostMapping(value = "/api/iam/teams", produces = MediaType.APPLICATION_JSON_VALUE)
  @ResponseStatus(HttpStatus.CREATED)
  @Operation(operationId = "create1")
  @PreAuthorize(ROOT_TEAM_MANAGE)
  public TeamResponse create(@Valid @RequestBody TeamCreateRequest request) {
    return createTeam(request);
  }

  @GetMapping(value = "/api/iam/teams/tree", produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(operationId = "tree")
  @PreAuthorize(ROOT_TEAM_VIEW)
  public List<TeamTreeNodeResponse> tree() {
    return getTree();
  }

  @GetMapping(value = "/api/iam/teams/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(operationId = "get")
  @PreAuthorize(TEAM_VIEW)
  public TeamResponse get(@PathVariable String id) {
    return getTeam(id);
  }

  @GetMapping(value = "/api/iam/teams/{id}/children", produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(operationId = "children")
  @PreAuthorize(TEAM_VIEW)
  public List<TeamResponse> children(@PathVariable String id) {
    return getChildren(id);
  }

  @GetMapping(
      value = "/api/iam/teams/{id}/descendants",
      produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(operationId = "descendants")
  @PreAuthorize(TEAM_VIEW)
  public List<TeamResponse> descendants(@PathVariable String id) {
    return getDescendants(id);
  }

  @PutMapping(value = "/api/iam/teams/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(operationId = "update")
  @PreAuthorize(TEAM_MANAGE)
  public TeamResponse update(
      @PathVariable String id, @Valid @RequestBody TeamUpdateRequest request) {
    return updateTeam(id, request);
  }

  @PutMapping("/api/iam/teams/{id}/move")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  @Operation(operationId = "move")
  @PreAuthorize(TEAM_MANAGE)
  public void move(@PathVariable String id, @Valid @RequestBody TeamMoveRequest request) {
    moveTeam(id, request);
  }

  @DeleteMapping("/api/iam/teams/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  @Operation(operationId = "delete")
  @PreAuthorize(TEAM_MANAGE)
  public void delete(@PathVariable String id) {
    deleteTeam(id);
  }

  @PostMapping(value = "/api/iam/teams/{id}/members", produces = MediaType.APPLICATION_JSON_VALUE)
  @ResponseStatus(HttpStatus.CREATED)
  @Operation(operationId = "addMemberEndpoint")
  @PreAuthorize(TEAM_MEMBER_MANAGE)
  public MemberResponse addMemberEndpoint(
      @PathVariable String id, @Valid @RequestBody MemberBindRequest request) {
    return addMember(id, request);
  }

  @GetMapping(value = "/api/iam/teams/{id}/members", produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(operationId = "members")
  @PreAuthorize(TEAM_MEMBER_MANAGE)
  public List<MemberResponse> members(@PathVariable String id) {
    return getMembers(id);
  }

  @PutMapping("/api/iam/teams/{id}/members/{userId}/primary")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  @Operation(operationId = "setPrimaryEndpoint")
  @PreAuthorize(TEAM_MEMBER_MANAGE)
  public void setPrimaryEndpoint(@PathVariable String id, @PathVariable String userId) {
    setPrimary(id, userId);
  }

  @DeleteMapping("/api/iam/teams/{id}/members/{userId}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  @Operation(operationId = "removeMemberEndpoint")
  @PreAuthorize(TEAM_MEMBER_MANAGE)
  public void removeMemberEndpoint(@PathVariable String id, @PathVariable String userId) {
    removeMember(id, userId);
  }
}
