/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.acl;

import com.wxcount.iam.core.entity.IamAclEntry;
import com.wxcount.iam.core.repository.IamAclEntryRepository;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class AclSubjectEntryLookupService implements AclSubjectEntryLookup {

  private final IamAclEntryRepository aclEntryRepository;
  private final com.wxcount.framework.tenant.TenantContext tenantContext;

  public AclSubjectEntryLookupService(
      IamAclEntryRepository aclEntryRepository,
      com.wxcount.framework.tenant.TenantContext tenantContext) {
    this.aclEntryRepository = aclEntryRepository;
    this.tenantContext = tenantContext;
  }

  @Override
  public List<IamAclEntry> findEntriesBySubjects(String userId, Set<String> teamIds) {
    List<IamAclEntry> result = findEntriesByUsersAndTeams(List.of(userId), teamIds);
    if (log.isDebugEnabled()) {
      log.debug(
          "[acl-subject-lookup] findEntriesBySubjects userId={} teamIds={} → entries={}",
          userId,
          teamIds.size(),
          result.size());
    }
    return result;
  }

  @Override
  public List<IamAclEntry> findEntriesByUsersAndTeams(
      Collection<String> userIds, Set<String> teamIds) {
    if (userIds == null || userIds.isEmpty()) {
      return List.of();
    }

    List<IamAclEntry> result =
        aclEntryRepository.findByTenantIdAndSubjectTypesAndSubjectIds(
            tenantContext.getCurrentTenantCode(),
            List.of(SubjectType.USER, SubjectType.TEAM),
            Stream.concat(userIds.stream(), teamIds.stream()).toList());
    if (log.isDebugEnabled()) {
      log.debug(
          "[acl-subject-lookup] findEntriesByUsersAndTeams userIds={} teamIds={} → entries={}",
          userIds.size(),
          teamIds.size(),
          result.size());
    }
    return result;
  }
}
