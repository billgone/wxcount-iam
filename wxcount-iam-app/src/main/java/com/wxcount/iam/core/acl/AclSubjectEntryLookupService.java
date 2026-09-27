package com.wxcount.iam.core.acl;

import com.wxcount.iam.core.entity.IamAclEntry;
import com.wxcount.iam.core.repository.IamAclEntryRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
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
    String tenantId = tenantContext.getCurrentTenantCode();
    List<IamAclEntry> result = new ArrayList<>();
    result.addAll(
        aclEntryRepository.findByTenantIdAndSubjectTypeAndSubjectId(
            tenantId, SubjectType.USER, userId));
    for (String teamId : teamIds) {
      result.addAll(
          aclEntryRepository.findByTenantIdAndSubjectTypeAndSubjectId(
              tenantId, SubjectType.TEAM, teamId));
    }
    log.debug(
        "[acl-subject-lookup] findEntriesBySubjects userId={} teamIds={} → entries={}",
        userId,
        teamIds.size(),
        result.size());
    return result;
  }

  @Override
  public List<IamAclEntry> findEntriesOnTeamInstance(String teamId) {
    return aclEntryRepository.findByTenantIdAndResourceTypeAndResourceId(
        tenantContext.getCurrentTenantCode(), ResourceType.IAM_TEAM, teamId);
  }
}
