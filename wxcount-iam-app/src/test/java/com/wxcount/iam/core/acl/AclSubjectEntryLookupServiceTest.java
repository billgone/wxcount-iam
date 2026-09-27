package com.wxcount.iam.core.acl;

import com.wxcount.iam.core.entity.IamAclEntry;
import com.wxcount.iam.core.repository.IamAclEntryRepository;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AclSubjectEntryLookupServiceTest {

  @Mock IamAclEntryRepository aclEntryRepository;

  @Mock com.wxcount.framework.tenant.TenantContext tenantContext;

  private AclSubjectEntryLookupService service;

  @BeforeEach
  void setUp() {
    org.mockito.Mockito.lenient().when(tenantContext.getCurrentTenantCode()).thenReturn("t");
    service = new AclSubjectEntryLookupService(aclEntryRepository, tenantContext);
  }

  @Test
  @DisplayName("findEntriesBySubjects：查 USER + TEAM 主体条目")
  void findEntriesBySubjects() {
    IamAclEntry userEntry = new IamAclEntry();
    userEntry.setSubjectType(SubjectType.USER);
    userEntry.setSubjectId("100");

    IamAclEntry teamEntry1 = new IamAclEntry();
    teamEntry1.setSubjectType(SubjectType.TEAM);
    teamEntry1.setSubjectId("10");

    IamAclEntry teamEntry2 = new IamAclEntry();
    teamEntry2.setSubjectType(SubjectType.TEAM);
    teamEntry2.setSubjectId("20");

    when(aclEntryRepository.findByTenantIdAndSubjectTypeAndSubjectId("t", SubjectType.USER, "100"))
        .thenReturn(List.of(userEntry));
    when(aclEntryRepository.findByTenantIdAndSubjectTypeAndSubjectId("t", SubjectType.TEAM, "10"))
        .thenReturn(List.of(teamEntry1));
    when(aclEntryRepository.findByTenantIdAndSubjectTypeAndSubjectId("t", SubjectType.TEAM, "20"))
        .thenReturn(List.of(teamEntry2));

    var result = service.findEntriesBySubjects("100", Set.of("10", "20"));

    assertThat(result).hasSize(3);
    verify(aclEntryRepository)
        .findByTenantIdAndSubjectTypeAndSubjectId("t", SubjectType.USER, "100");
    verify(aclEntryRepository)
        .findByTenantIdAndSubjectTypeAndSubjectId("t", SubjectType.TEAM, "10");
    verify(aclEntryRepository)
        .findByTenantIdAndSubjectTypeAndSubjectId("t", SubjectType.TEAM, "20");
  }

  @Test
  @DisplayName("findEntriesBySubjects：无 teamIds 只查 USER")
  void findEntriesBySubjects_noTeams() {
    IamAclEntry userEntry = new IamAclEntry();
    userEntry.setSubjectType(SubjectType.USER);
    userEntry.setSubjectId("100");

    when(aclEntryRepository.findByTenantIdAndSubjectTypeAndSubjectId("t", SubjectType.USER, "100"))
        .thenReturn(List.of(userEntry));

    var result = service.findEntriesBySubjects("100", Set.of());

    assertThat(result).hasSize(1);
    verify(aclEntryRepository)
        .findByTenantIdAndSubjectTypeAndSubjectId("t", SubjectType.USER, "100");
  }

  @Test
  @DisplayName("findEntriesOnTeamInstance：查 team 作为 resource 的条目")
  void findEntriesOnTeamInstance() {
    IamAclEntry entry = new IamAclEntry();
    entry.setResourceType(ResourceType.IAM_TEAM);
    entry.setResourceId("10");

    when(aclEntryRepository.findByTenantIdAndResourceTypeAndResourceId(
            "t", ResourceType.IAM_TEAM, "10"))
        .thenReturn(List.of(entry));

    var result = service.findEntriesOnTeamInstance("10");

    assertThat(result).hasSize(1);
    verify(aclEntryRepository)
        .findByTenantIdAndResourceTypeAndResourceId("t", ResourceType.IAM_TEAM, "10");
  }
}
