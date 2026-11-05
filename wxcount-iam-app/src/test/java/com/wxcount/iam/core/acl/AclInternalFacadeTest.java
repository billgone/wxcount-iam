/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.acl;

import com.wxcount.framework.tenant.TenantContext;
import com.wxcount.iam.core.entity.IamAclEntry;
import com.wxcount.iam.sdk.api.iam.AclSubject;
import com.wxcount.iam.sdk.dto.iam.acl.AclCascadeResponse;
import com.wxcount.iam.sdk.dto.iam.acl.AclInternalResourceRequest;
import com.wxcount.iam.sdk.dto.iam.acl.AclInvalidateInstanceChainRequest;
import com.wxcount.iam.sdk.dto.iam.acl.AclInvalidateOwnerChainRequest;
import com.wxcount.iam.sdk.dto.iam.acl.AclInvalidateViewRequest;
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
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("AclInternalFacade 单元测试（可选项 D 挂点矩阵）")
class AclInternalFacadeTest {

  private static final String TENANT = "t1";

  @Mock private AclCascadeService cascadeService;
  @Mock private AclCacheInvalidateService invalidateService;
  @Mock private SysAdminDirectoryService sysAdminDirectoryService;
  @Mock private AclChangedPublisher aclChangedPublisher;
  @Mock private AclService aclService;
  @Mock private AclCallerResolver callerResolver;
  @Mock private TenantContext tenantContext;

  private AclInternalFacade facade;

  @BeforeEach
  void setUp() {
    facade =
        new AclInternalFacade(
            cascadeService,
            invalidateService,
            sysAdminDirectoryService,
            aclChangedPublisher,
            aclService,
            callerResolver,
            tenantContext);
    org.mockito.Mockito.lenient().when(tenantContext.getCurrentTenantCode()).thenReturn(TENANT);
    org.mockito.Mockito.lenient()
        .when(callerResolver.currentCaller())
        .thenReturn(new AclSubject("USER", "u-admin", Set.of()));
  }

  @Test
  @DisplayName("D 腿发布：cascade soft-delete → 逐条目主体 publishSubjectAffected（USER + TEAM 各一条）")
  void softDeleteCascade_publishesPerEntrySubject() {
    when(cascadeService.softDeleteByResourceReturningEntries("KB_CATEGORY", "10"))
        .thenReturn(
            new AclCascadeService.CascadedAclEntries(
                2, List.of(entry(SubjectType.USER, "u1"), entry(SubjectType.TEAM, "team1"))));

    AclCascadeResponse resp =
        facade.softDeleteCascade(new AclInternalResourceRequest(TENANT, "KB_CATEGORY", "10"));

    assertThat(resp.count()).isEqualTo(2);
    verify(aclChangedPublisher).publishSubjectAffected(TENANT, SubjectType.USER, "u1");
    verify(aclChangedPublisher).publishSubjectAffected(TENANT, SubjectType.TEAM, "team1");
  }

  @Test
  @DisplayName("D 腿发布：cascade restore → 逐条目主体 publishSubjectAffected")
  void restoreCascade_publishesPerEntrySubject() {
    when(cascadeService.restoreByResourceReturningEntries("KB_CATEGORY", "10"))
        .thenReturn(
            new AclCascadeService.CascadedAclEntries(1, List.of(entry(SubjectType.USER, "u1"))));

    AclCascadeResponse resp =
        facade.restoreCascade(new AclInternalResourceRequest(TENANT, "KB_CATEGORY", "10"));

    assertThat(resp.count()).isEqualTo(1);
    verify(aclChangedPublisher).publishSubjectAffected(TENANT, SubjectType.USER, "u1");
  }

  @Test
  @DisplayName("D 腿发布：invalidate owner-chain → 反查集合 publishAffectedUsers（move 路径唯一事件源）")
  void invalidateOwnerChain_publishesAffectedUsers() {
    Set<String> affected = Set.of("u1", "u2");
    when(invalidateService.onResourceOwnerChainChangedReturningAffected(
            "KB_CATEGORY", "10", "team-old", "team-new"))
        .thenReturn(affected);

    facade.invalidateOwnerChain(
        new AclInvalidateOwnerChainRequest(TENANT, "KB_CATEGORY", "10", "team-old", "team-new"));

    verify(aclChangedPublisher).publishAffectedUsers(TENANT, affected);
  }

  @Test
  @DisplayName("D 腿发布：invalidate instance-chain → 反查集合 publishAffectedUsers（move 路径唯一事件源）")
  void invalidateInstanceChain_publishesAffectedUsers() {
    Set<String> affected = Set.of("u3");
    when(invalidateService.onResourceInstanceChainChangedReturningAffected(
            "KB_CATEGORY", Set.of("anc-old"), Set.of("anc-new")))
        .thenReturn(affected);

    facade.invalidateInstanceChain(
        new AclInvalidateInstanceChainRequest(
            TENANT, "KB_CATEGORY", Set.of("anc-old"), Set.of("anc-new")));

    verify(aclChangedPublisher).publishAffectedUsers(TENANT, affected);
  }

  @Test
  @DisplayName("D 腿跳过：invalidate resource-deleted → 不发布（delete 序列恒有 cascade 前置已发布同一主体集）")
  void invalidateResourceDeleted_skipsPublishing() {
    facade.invalidateResourceDeleted(new AclInternalResourceRequest(TENANT, "KB_CATEGORY", "10"));

    verify(invalidateService).onResourceDeleted("KB_CATEGORY", "10");
    verifyNoInteractions(aclChangedPublisher);
  }

  @Test
  @DisplayName("D 腿跳过：invalidate resource-restored → 不发布（restore 序列恒有 cascade 前置）")
  void invalidateResourceRestored_skipsPublishing() {
    facade.invalidateResourceRestored(new AclInternalResourceRequest(TENANT, "KB_CATEGORY", "10"));

    verify(invalidateService).onResourceRestored("KB_CATEGORY", "10");
    verifyNoInteractions(aclChangedPublisher);
  }

  @Test
  @DisplayName("D 腿跳过：invalidate category-acl-view → 不发布（全租户单键无主体维度，30s TTL 兜底）")
  void invalidateCategoryAclView_skipsPublishing() {
    facade.invalidateCategoryAclView(new AclInvalidateViewRequest(TENANT));

    verify(invalidateService).onCategoryAclViewChanged();
    verifyNoInteractions(aclChangedPublisher);
  }

  @Test
  @DisplayName("无 D 腿：resolveSysAdmin 纯读面 → 不发布 + userId 透传")
  void resolveSysAdmin_noPublishing() {
    when(sysAdminDirectoryService.resolveSysAdminUserId()).thenReturn("sys-1");

    assertThat(facade.resolveSysAdmin().userId()).isEqualTo("sys-1");

    verifyNoInteractions(aclChangedPublisher);
  }

  private static IamAclEntry entry(SubjectType subjectType, String subjectId) {
    IamAclEntry entry = new IamAclEntry();
    entry.setSubjectType(subjectType);
    entry.setSubjectId(subjectId);
    return entry;
  }
}
