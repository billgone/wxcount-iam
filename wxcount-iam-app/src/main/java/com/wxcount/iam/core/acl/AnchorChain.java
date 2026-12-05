/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.acl;

import com.wxcount.common.exception.NotFoundException;
import com.wxcount.iam.sdk.api.iam.IamTeamChainApi;
import com.wxcount.iam.sdk.enums.ChainNode;
import com.wxcount.iam.sdk.error.TeamErrorCode;
import java.util.ArrayList;
import java.util.List;
import lombok.extern.slf4j.Slf4j;

@Slf4j
final class AnchorChain {

  private AnchorChain() {}

  static List<String> requireAncestorTeamIds(IamTeamChainApi teamChainApi, String scopeTeamId) {
    return requireAncestorTeamIds(teamChainApi, scopeTeamId, null);
  }

  static List<String> requireAncestorTeamIds(
      IamTeamChainApi teamChainApi, String scopeTeamId, String warnContext) {
    List<String> ancestorTeamIds = teamChainApi.getAncestorTeamIds(scopeTeamId);
    if (ancestorTeamIds.isEmpty()) {
      if (warnContext != null) {
        log.warn("scope 团队查不到祖先链（团队不存在或属他租户）→ 404：{}", warnContext);
      }
      throw new NotFoundException(TeamErrorCode.NOT_FOUND, "Scope team not found: " + scopeTeamId);
    }
    return ancestorTeamIds;
  }

  static List<ChainNode> of(List<String> ancestorTeamIds, String rootTeamId, String resourceType) {
    List<ChainNode> chain = new ArrayList<>(ancestorTeamIds.size() + 1);
    for (String teamId : ancestorTeamIds) {
      chain.add(ChainNode.scoped(teamId, resourceType));
    }
    chain.add(ChainNode.instance(ResourceType.IAM_TEAM.name(), rootTeamId));
    return chain;
  }

  static List<ChainNode> resolve(
      IamTeamChainApi teamChainApi, String scopeTeamId, String resourceType) {
    return of(
        requireAncestorTeamIds(teamChainApi, scopeTeamId),
        teamChainApi.getRootTeamId(),
        resourceType);
  }
}
