/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.acl;

import com.wxcount.iam.core.entity.IamUserTeam;
import com.wxcount.iam.core.repository.IamUserTeamRepository;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class UserTeamLookup {

  private final IamUserTeamRepository userTeamRepository;
  private final AclCacheService cacheService;
  private final com.wxcount.framework.tenant.TenantContext tenantContext;

  public UserTeamLookup(
      IamUserTeamRepository userTeamRepository,
      AclCacheService cacheService,
      com.wxcount.framework.tenant.TenantContext tenantContext) {
    this.userTeamRepository = userTeamRepository;
    this.cacheService = cacheService;
    this.tenantContext = tenantContext;
  }

  public Set<String> findTeamIdsOfUser(String userId) {
    return cacheService.getUserTeams(userId, () -> loadTeamIdsOfUser(userId));
  }

  private Set<String> loadTeamIdsOfUser(String userId) {
    List<IamUserTeam> bindings =
        userTeamRepository.findByTenantIdAndUserId(tenantContext.getCurrentTenantCode(), userId);
    Set<String> teamIds = new HashSet<>();
    for (IamUserTeam binding : bindings) {
      teamIds.add(binding.getTeam().getId());
    }
    if (log.isDebugEnabled()) {
      log.debug(
          "[acl-lookup] findTeamIdsOfUser cache miss userId={} → teamIds={}",
          userId,
          teamIds.size());
    }
    return teamIds;
  }
}
