/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.acl;

import com.wxcount.common.error.SystemErrorCode;
import com.wxcount.common.exception.NotFoundException;
import com.wxcount.common.exception.SystemException;
import com.wxcount.iam.core.repository.IamOauth2ClientRepository;
import com.wxcount.iam.core.repository.IamPositionRepository;
import com.wxcount.iam.core.repository.IamRoleRepository;
import com.wxcount.iam.core.repository.IamTeamRepository;
import com.wxcount.iam.core.repository.IamUserRepository;
import com.wxcount.iam.sdk.api.iam.AclChainBuilderApi;
import com.wxcount.iam.sdk.api.iam.IamTeamChainApi;
import com.wxcount.iam.sdk.enums.ChainNode;
import com.wxcount.iam.sdk.error.IamErrorCode;
import com.wxcount.iam.sdk.error.PositionErrorCode;
import com.wxcount.iam.sdk.error.TeamErrorCode;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j

@SuppressWarnings("PMD.CouplingBetweenObjects")
public class IamAclChainBuilder implements AclChainBuilderApi {

  private final IamUserRepository userRepository;
  private final IamTeamRepository teamRepository;
  private final IamPositionRepository positionRepository;
  private final IamRoleRepository roleRepository;
  private final IamOauth2ClientRepository oauth2ClientRepository;
  private final IamTeamChainApi teamChainApi;
  private final com.wxcount.framework.tenant.TenantContext tenantContext;

  public IamAclChainBuilder(
      IamUserRepository userRepository,
      IamTeamRepository teamRepository,
      IamPositionRepository positionRepository,
      IamRoleRepository roleRepository,
      IamOauth2ClientRepository oauth2ClientRepository,
      IamTeamChainApi teamChainApi,
      com.wxcount.framework.tenant.TenantContext tenantContext) {
    this.userRepository = userRepository;
    this.teamRepository = teamRepository;
    this.positionRepository = positionRepository;
    this.roleRepository = roleRepository;
    this.oauth2ClientRepository = oauth2ClientRepository;
    this.teamChainApi = teamChainApi;
    this.tenantContext = tenantContext;
  }

  @Override
  public Set<String> supports() {
    return Set.of(
        ResourceType.IAM_USER.name(),
        ResourceType.IAM_TEAM.name(),
        ResourceType.IAM_POSITION.name(),
        ResourceType.IAM_ROLE.name(),
        ResourceType.OAUTH2_CLIENT.name(),
        ResourceType.SYS_CONFIG.name());
  }

  @Override
  public List<ChainNode> buildChain(String resourceType, String resourceId) {
    return buildChain(ResourceType.fromString(resourceType), resourceId);
  }

  private List<ChainNode> buildChain(ResourceType resourceType, String resourceId) {
    return switch (resourceType) {
      case IAM_USER -> buildFlatChain(resourceType, resourceId, ownerTeamIdOfUser(resourceId));
      case IAM_POSITION ->
          buildFlatChain(resourceType, resourceId, ownerTeamIdOfPosition(resourceId));
      case IAM_ROLE -> buildFlatChain(resourceType, resourceId, ownerTeamIdOfRole(resourceId));
      case OAUTH2_CLIENT ->
          buildFlatChain(resourceType, resourceId, ownerTeamIdOfClient(resourceId));
      case IAM_TEAM -> buildTeamChain(resourceId);
      case SYS_CONFIG ->

          throw new SystemException(
              SystemErrorCode.INTERNAL_ERROR,
              "SYS_CONFIG has no instance-level ACL chain (config type uses anchor constant chain) resourceId="
                  + resourceId);
      default ->
          throw new SystemException(
              SystemErrorCode.INTERNAL_ERROR,
              "IamAclChainBuilder does not provide type " + resourceType);
    };
  }

  private List<ChainNode> buildFlatChain(
      ResourceType resourceType, String resourceId, String ownerTeamId) {
    List<ChainNode> chain = new ArrayList<>();

    chain.add(ChainNode.instance(resourceType.name(), resourceId));

    appendScopeSegment(chain, ownerTeamId, resourceType);

    chain.add(ChainNode.instance(ResourceType.IAM_TEAM.name(), teamChainApi.getRootTeamId()));
    if (log.isDebugEnabled()) {
      log.debug(
          "[iam-acl-chain] buildFlatChain type={} id={} ownerTeamId={} → chainSize={}",
          resourceType,
          resourceId,
          ownerTeamId,
          chain.size());
    }
    return chain;
  }

  private List<ChainNode> buildTeamChain(String teamId) {

    List<String> ancestorIds = teamChainApi.getAncestorTeamIds(teamId);
    if (ancestorIds.isEmpty()) {
      throw new NotFoundException(TeamErrorCode.NOT_FOUND, "team not found: " + teamId);
    }
    List<ChainNode> chain = new ArrayList<>();

    for (String id : ancestorIds) {
      chain.add(ChainNode.instance(ResourceType.IAM_TEAM.name(), id));
    }

    for (int i = 1; i < ancestorIds.size(); i++) {
      chain.add(ChainNode.scoped(ancestorIds.get(i), ResourceType.IAM_TEAM.name()));
    }

    chain.add(ChainNode.instance(ResourceType.IAM_TEAM.name(), teamChainApi.getRootTeamId()));
    if (log.isDebugEnabled()) {
      log.debug(
          "[iam-acl-chain] buildTeamChain teamId={} ancestors={} → chainSize={}",
          teamId,
          ancestorIds.size(),
          chain.size());
    }
    return chain;
  }

  private void appendScopeSegment(
      List<ChainNode> chain, String ownerTeamId, ResourceType resourceType) {
    List<String> teamAncestorIds = teamChainApi.getAncestorTeamIds(ownerTeamId);
    if (teamAncestorIds.isEmpty()) {

      throw new SystemException(
          SystemErrorCode.INTERNAL_ERROR,
          "owner_team_id dangling (team not found) ownerTeamId="
              + ownerTeamId
              + " resourceType="
              + resourceType);
    }
    for (String teamId : teamAncestorIds) {
      chain.add(ChainNode.scoped(teamId, resourceType.name()));
    }
  }

  private String ownerTeamIdOfUser(String userId) {
    return userRepository
        .findById(userId)
        .filter(u -> tenantContext.getCurrentTenantCode().equals(u.getTenantId()))
        .orElseThrow(
            () -> new NotFoundException(IamErrorCode.USER_NOT_FOUND, "user not found: " + userId))
        .getOwnerTeamId();
  }

  private String ownerTeamIdOfPosition(String positionId) {
    return positionRepository
        .findById(positionId)
        .filter(p -> tenantContext.getCurrentTenantCode().equals(p.getTenantId()))
        .orElseThrow(
            () ->
                new NotFoundException(
                    PositionErrorCode.NOT_FOUND, "position not found: " + positionId))
        .getOwnerTeamId();
  }

  private String ownerTeamIdOfRole(String roleId) {
    return roleRepository
        .findById(roleId)
        .filter(r -> tenantContext.getCurrentTenantCode().equals(r.getTenantId()))
        .orElseThrow(
            () -> new NotFoundException(IamErrorCode.ROLE_NOT_FOUND, "role not found: " + roleId))
        .getOwnerTeamId();
  }

  private String ownerTeamIdOfClient(String clientId) {
    return oauth2ClientRepository
        .findById(clientId)
        .filter(c -> tenantContext.getCurrentTenantCode().equals(c.getTenantId()))
        .orElseThrow(
            () ->
                new NotFoundException(
                    IamErrorCode.OAUTH2_CLIENT_NOT_FOUND, "client not found: " + clientId))
        .getOwnerTeamId();
  }
}
