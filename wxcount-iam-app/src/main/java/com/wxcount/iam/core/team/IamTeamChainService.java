/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.team;

import com.wxcount.common.error.SystemErrorCode;
import com.wxcount.common.exception.SystemException;
import com.wxcount.iam.core.acl.AclCacheService;
import com.wxcount.iam.core.entity.IamTeam;
import com.wxcount.iam.core.repository.IamTeamRepository;
import com.wxcount.iam.sdk.api.iam.IamTeamChainApi;
import java.util.ArrayList;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class IamTeamChainService implements IamTeamChainApi {

  private final IamTeamRepository teamRepository;
  private final AclCacheService cacheService;
  private final com.wxcount.framework.tenant.TenantContext tenantContext;

  public IamTeamChainService(
      IamTeamRepository teamRepository,
      AclCacheService cacheService,
      com.wxcount.framework.tenant.TenantContext tenantContext) {
    this.teamRepository = teamRepository;
    this.cacheService = cacheService;
    this.tenantContext = tenantContext;
  }

  @Override
  public List<String> getAncestorTeamIds(String teamId) {
    return cacheService.getTeamAncestors(teamId, () -> loadAncestorTeamIds(teamId));
  }

  private List<String> loadAncestorTeamIds(String teamId) {
    IamTeam team = teamRepository.findById(teamId).orElse(null);

    if (team == null || !tenantContext.getCurrentTenantCode().equals(team.getTenantId())) {
      log.warn(
          "[iam-team-chain] getAncestorTeamIds teamId={} not found (or cross-tenant) → empty chain",
          teamId);
      return List.of();
    }
    String path = team.getPath();
    if (path == null || path.isBlank()) {

      throw new SystemException(
          SystemErrorCode.INTERNAL_ERROR,
          "iam_team.path is empty (teamId=" + teamId + ", data anomaly)");
    }

    String[] labels = path.split("\\.");

    List<String> ancestorIds = new ArrayList<>(labels.length);
    for (int i = labels.length - 1; i >= 0; i--) {
      ancestorIds.add(labels[i]);
    }
    if (log.isDebugEnabled()) {
      log.debug(
          "[iam-team-chain] getAncestorTeamIds cache miss teamId={} path={} → {}",
          teamId,
          path,
          ancestorIds);
    }
    return ancestorIds;
  }

  @Override
  public String getRootTeamId() {
    return cacheService.getRootTeamId(this::loadRootTeamId);
  }

  private String loadRootTeamId() {
    IamTeam rootTeam =
        teamRepository
            .findByTenantIdAndCode(tenantContext.getCurrentTenantCode(), ROOT_TEAM_CODE)
            .orElseThrow(
                () ->
                    new SystemException(
                        SystemErrorCode.INTERNAL_ERROR,
                        "Root team "
                            + ROOT_TEAM_CODE
                            + " not found (built-in seed; original V001.011 seed error)"));
    if (log.isDebugEnabled()) {
      log.debug("[iam-team-chain] getRootTeamId → {}", rootTeam.getId());
    }
    return rootTeam.getId();
  }
}
