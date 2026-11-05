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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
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
  @DisplayName("findEntriesBySubjects：USER + TEAM 主体条目一把捞（单条 IN 查询）")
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

    when(aclEntryRepository.findByTenantIdAndSubjectTypesAndSubjectIds(any(), any(), any()))
        .thenReturn(List.of(userEntry, teamEntry1, teamEntry2));

    var result = service.findEntriesBySubjects("100", Set.of("10", "20"));

    assertThat(result).hasSize(3);

    @SuppressWarnings("unchecked")
    ArgumentCaptor<Collection<String>> idsCaptor = ArgumentCaptor.forClass(Collection.class);
    verify(aclEntryRepository)
        .findByTenantIdAndSubjectTypesAndSubjectIds(
            eq("t"), eq(List.of(SubjectType.USER, SubjectType.TEAM)), idsCaptor.capture());
    assertThat(idsCaptor.getValue()).containsExactlyInAnyOrder("100", "10", "20");
  }

  @Test
  @DisplayName("findEntriesBySubjects：无 teamIds 只查 USER")
  void findEntriesBySubjects_noTeams() {
    IamAclEntry userEntry = new IamAclEntry();
    userEntry.setSubjectType(SubjectType.USER);
    userEntry.setSubjectId("100");

    when(aclEntryRepository.findByTenantIdAndSubjectTypesAndSubjectIds(any(), any(), any()))
        .thenReturn(List.of(userEntry));

    var result = service.findEntriesBySubjects("100", Set.of());

    assertThat(result).hasSize(1);
    @SuppressWarnings("unchecked")
    ArgumentCaptor<Collection<String>> idsCaptor = ArgumentCaptor.forClass(Collection.class);
    verify(aclEntryRepository)
        .findByTenantIdAndSubjectTypesAndSubjectIds(
            eq("t"), eq(List.of(SubjectType.USER, SubjectType.TEAM)), idsCaptor.capture());
    assertThat(idsCaptor.getValue()).containsExactlyInAnyOrder("100");
  }

  @Test
  @DisplayName("findEntriesByUsersAndTeams：一批用户连同各自团队单条 IN 查询一把捞")
  void findEntriesByUsersAndTeams_singleBatchQuery() {
    IamAclEntry userEntry = new IamAclEntry();
    userEntry.setSubjectType(SubjectType.USER);
    userEntry.setSubjectId("100");

    IamAclEntry teamEntry = new IamAclEntry();
    teamEntry.setSubjectType(SubjectType.TEAM);
    teamEntry.setSubjectId("10");

    when(aclEntryRepository.findByTenantIdAndSubjectTypesAndSubjectIds(any(), any(), any()))
        .thenReturn(List.of(userEntry, teamEntry));

    var result = service.findEntriesByUsersAndTeams(List.of("100", "101"), Set.of("10", "20"));

    assertThat(result).hasSize(2);

    @SuppressWarnings("unchecked")
    ArgumentCaptor<Collection<String>> idsCaptor = ArgumentCaptor.forClass(Collection.class);
    verify(aclEntryRepository)
        .findByTenantIdAndSubjectTypesAndSubjectIds(
            eq("t"), eq(List.of(SubjectType.USER, SubjectType.TEAM)), idsCaptor.capture());
    assertThat(idsCaptor.getValue()).containsExactlyInAnyOrder("100", "101", "10", "20");
  }

  @Test
  @DisplayName("findEntriesByUsersAndTeams：空 userIds → 空结果且不查 DB")
  void findEntriesByUsersAndTeams_emptyUserIds_noQuery() {
    var result = service.findEntriesByUsersAndTeams(List.of(), Set.of("10"));

    assertThat(result).isEmpty();
    verifyNoInteractions(aclEntryRepository);
  }
}
