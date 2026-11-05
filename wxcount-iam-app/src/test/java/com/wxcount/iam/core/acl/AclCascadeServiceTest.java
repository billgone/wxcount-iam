/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.acl;

import com.wxcount.framework.tenant.TenantContext;
import com.wxcount.iam.core.entity.IamAclEntry;
import com.wxcount.iam.core.repository.IamAclEntryRepository;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AclCascadeServiceTest {

  @Mock IamAclEntryRepository aclEntryRepository;
  @Mock TenantContext tenantContext;

  private AclCascadeService service;

  @BeforeEach
  void setUp() {
    org.mockito.Mockito.lenient().when(tenantContext.getCurrentTenantCode()).thenReturn("t");
    service = new AclCascadeService(aclEntryRepository, tenantContext);
  }

  @Test
  @DisplayName("softDeleteByResource：软删 resource 身份的 ACL 条目")
  void softDeleteByResource() {
    when(aclEntryRepository.softDeleteByResource(
            org.mockito.ArgumentMatchers.eq("t"),
            org.mockito.ArgumentMatchers.eq(ResourceType.KB_CATEGORY),
            org.mockito.ArgumentMatchers.eq("10"),
            org.mockito.ArgumentMatchers.any(OffsetDateTime.class)))
        .thenReturn(5);

    var result = service.softDeleteByResource(ResourceType.KB_CATEGORY.name(), "10");

    assertThat(result).isEqualTo(5);
    verify(aclEntryRepository)
        .softDeleteByResource(
            org.mockito.ArgumentMatchers.eq("t"),
            org.mockito.ArgumentMatchers.eq(ResourceType.KB_CATEGORY),
            org.mockito.ArgumentMatchers.eq("10"),
            org.mockito.ArgumentMatchers.any(OffsetDateTime.class));
  }

  @Test
  @DisplayName("restoreByResource：还原 resource 身份的 ACL 条目")
  void restoreByResource() {
    when(aclEntryRepository.restoreByResource("t", "KB_CATEGORY", "10")).thenReturn(3);

    var result = service.restoreByResource(ResourceType.KB_CATEGORY.name(), "10");

    assertThat(result).isEqualTo(3);
    verify(aclEntryRepository).restoreByResource("t", "KB_CATEGORY", "10");
  }

  @Test
  @DisplayName("softDeleteByResourceReturningEntries：反查在软删前（@SQLRestriction 使软删后读必空）——D 腿时序")
  void softDeleteReturningEntries_queriesBeforeSoftDelete() {

    AtomicBoolean softDeleted = new AtomicBoolean(false);
    List<IamAclEntry> entries =
        List.of(entry(SubjectType.USER, "u1"), entry(SubjectType.TEAM, "team1"));
    when(aclEntryRepository.softDeleteByResource(
            eq("t"), eq(ResourceType.KB_CATEGORY), eq("10"), any(OffsetDateTime.class)))
        .thenAnswer(
            inv -> {
              softDeleted.set(true);
              return 2;
            });
    when(aclEntryRepository.findByTenantIdAndResourceTypeAndResourceId(
            "t", ResourceType.KB_CATEGORY, "10"))
        .thenAnswer(inv -> softDeleted.get() ? List.<IamAclEntry>of() : entries);

    var result =
        service.softDeleteByResourceReturningEntries(ResourceType.KB_CATEGORY.name(), "10");

    assertThat(result.count()).isEqualTo(2);

    assertThat(result.entries())
        .extracting(IamAclEntry::getSubjectType, IamAclEntry::getSubjectId)
        .containsExactly(
            org.assertj.core.groups.Tuple.tuple(SubjectType.USER, "u1"),
            org.assertj.core.groups.Tuple.tuple(SubjectType.TEAM, "team1"));
  }

  @Test
  @DisplayName("restoreByResourceReturningEntries：反查在恢复后（恢复前条目对 @SQLRestriction 不可见）——D 腿时序")
  void restoreReturningEntries_queriesAfterRestore() {

    AtomicBoolean restored = new AtomicBoolean(false);
    List<IamAclEntry> entries =
        List.of(entry(SubjectType.USER, "u1"), entry(SubjectType.TEAM, "team1"));
    when(aclEntryRepository.restoreByResource("t", "KB_CATEGORY", "10"))
        .thenAnswer(
            inv -> {
              restored.set(true);
              return 2;
            });
    when(aclEntryRepository.findByTenantIdAndResourceTypeAndResourceId(
            "t", ResourceType.KB_CATEGORY, "10"))
        .thenAnswer(inv -> restored.get() ? entries : List.<IamAclEntry>of());

    var result = service.restoreByResourceReturningEntries(ResourceType.KB_CATEGORY.name(), "10");

    assertThat(result.count()).isEqualTo(2);

    assertThat(result.entries())
        .extracting(IamAclEntry::getSubjectType, IamAclEntry::getSubjectId)
        .containsExactly(
            org.assertj.core.groups.Tuple.tuple(SubjectType.USER, "u1"),
            org.assertj.core.groups.Tuple.tuple(SubjectType.TEAM, "team1"));
  }

  private static IamAclEntry entry(SubjectType subjectType, String subjectId) {
    IamAclEntry entry = new IamAclEntry();
    entry.setSubjectType(subjectType);
    entry.setSubjectId(subjectId);
    return entry;
  }
}
