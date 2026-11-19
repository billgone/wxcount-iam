/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.acl;

import com.wxcount.common.error.SystemErrorCode;
import com.wxcount.common.exception.BusinessException;
import com.wxcount.common.exception.ConflictException;
import com.wxcount.common.exception.ForbiddenException;
import com.wxcount.common.exception.NotFoundException;
import com.wxcount.common.exception.SystemException;
import com.wxcount.iam.core.entity.IamAclEntry;
import com.wxcount.iam.core.entity.IamRole;
import com.wxcount.iam.core.entity.IamRolePermission;
import com.wxcount.iam.core.entity.IamRolePermissionId;
import com.wxcount.iam.core.entity.IamTeam;
import com.wxcount.iam.core.entity.IamUser;
import com.wxcount.iam.core.entity.IamUserTeam;
import com.wxcount.iam.core.repository.IamAclEntryRepository;
import com.wxcount.iam.core.repository.IamOauth2ClientRepository;
import com.wxcount.iam.core.repository.IamRolePermissionRepository;
import com.wxcount.iam.core.repository.IamRoleRepository;
import com.wxcount.iam.core.repository.IamTeamRepository;
import com.wxcount.iam.core.repository.IamUserRepository;
import com.wxcount.iam.core.repository.IamUserTeamRepository;
import com.wxcount.iam.sdk.api.iam.AclChainBuilderApi;
import com.wxcount.iam.sdk.api.iam.AclResolver;
import com.wxcount.iam.sdk.api.iam.AclSubject;
import com.wxcount.iam.sdk.api.iam.IamTeamChainApi;
import com.wxcount.iam.sdk.enums.ChainNode;
import com.wxcount.iam.sdk.error.IamErrorCode;
import com.wxcount.iam.sdk.error.kb.AclErrorCode;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AclServiceTest {

  @Mock IamAclEntryRepository aclEntryRepository;
  @Mock IamRoleRepository roleRepository;
  @Mock IamRolePermissionRepository rolePermissionRepository;
  @Mock IamUserRepository userRepository;
  @Mock IamTeamRepository teamRepository;
  @Mock IamOauth2ClientRepository oauth2ClientRepository;
  @Mock IamUserTeamRepository userTeamRepository;
  @Mock AclResolver aclResolver;
  @Mock AclEntryLookup entryLookup;
  @Mock AclCacheService cacheService;
  @Mock IamTeamChainApi teamChainApi;
  @Mock AclChainBuilderApi chainBuilder;
  @Mock com.wxcount.framework.tenant.TenantContext tenantContext;

  private AclService aclService;

  @BeforeEach
  void setUp() {

    when(chainBuilder.supports()).thenReturn(Set.of(ResourceType.IAM_USER.name()));
    lenient().when(tenantContext.getCurrentTenantCode()).thenReturn("t");
    aclService =
        new AclService(
            aclEntryRepository,
            roleRepository,
            rolePermissionRepository,
            userRepository,
            teamRepository,
            oauth2ClientRepository,
            userTeamRepository,
            aclResolver,
            entryLookup,
            cacheService,
            teamChainApi,
            List.of(chainBuilder),
            tenantContext);
  }

  @Test
  @DisplayName("grant：admin 校验通过 + subject 存在 + role 有效 → upsert + 缓存失效")
  void grant_success() {
    AclSubject caller = AclSubject.user("1", Set.of());
    ChainNode target = ChainNode.instance(ResourceType.IAM_USER.name(), "10");

    when(chainBuilder.buildChain(ResourceType.IAM_USER.name(), "10"))
        .thenReturn(List.of(target, ChainNode.instance(ResourceType.IAM_TEAM.name(), "1")));
    when(aclResolver.resolve(eq(caller), any(), eq(null)))
        .thenReturn(Set.of(PermissionCode.IAM_USER_MANAGE.name()));

    when(chainBuilder.ownerUserIdOf(ResourceType.IAM_USER.name(), "10")).thenReturn(null);

    when(userRepository.findById("20")).thenReturn(Optional.of(stubUser()));

    IamRole role = new IamRole();
    role.setId("100");
    role.setTenantId("t");
    role.setIsSuper(Boolean.FALSE);
    when(roleRepository.findById("100")).thenReturn(Optional.of(role));
    IamRolePermission relation = new IamRolePermission();
    relation.setId(new IamRolePermissionId("100", "IAM_USER_MANAGE"));
    when(rolePermissionRepository.findByRoleId("t", "100")).thenReturn(List.of(relation));

    aclService.grant(caller, target, SubjectType.USER, "20", "100");

    verify(aclEntryRepository)
        .upsert(
            anyString(),
            eq("t"),
            eq("NONE"),
            eq("0"),
            eq("IAM_USER"),
            eq("10"),
            eq("USER"),
            eq("20"),
            eq("100"),
            eq(false));
    verify(cacheService).invalidateNodeEntries(target);
    verify(cacheService).invalidateAllowedCategories("20");
  }

  @Test
  @DisplayName("grant：无 admin 权限 → ForbiddenException")
  void grant_noAdmin_throws403() {
    AclSubject caller = AclSubject.user("1", Set.of());
    ChainNode target = ChainNode.instance(ResourceType.IAM_USER.name(), "10");

    when(chainBuilder.buildChain(ResourceType.IAM_USER.name(), "10"))
        .thenReturn(List.of(target, ChainNode.instance(ResourceType.IAM_TEAM.name(), "1")));
    when(chainBuilder.ownerUserIdOf(ResourceType.IAM_USER.name(), "10")).thenReturn(null);
    when(aclResolver.resolve(eq(caller), any(), eq(null)))
        .thenReturn(Set.of(PermissionCode.IAM_USER_VIEW.name()));

    ForbiddenException ex =
        assertThrows(
            ForbiddenException.class,
            () -> aclService.grant(caller, target, SubjectType.USER, "20", "100"));
    assertThat(ex.getErrorCode()).isEqualTo(AclErrorCode.ACL_FORBIDDEN);

    verifyNoInteractions(aclEntryRepository);
  }

  @Test
  @DisplayName("grant：subject 不存在 → BusinessException(ACL_SUBJECT_NOT_FOUND)")
  void grant_subjectNotFound_throws() {
    AclSubject caller = AclSubject.user("1", Set.of());
    ChainNode target = ChainNode.instance(ResourceType.IAM_USER.name(), "10");

    when(chainBuilder.buildChain(ResourceType.IAM_USER.name(), "10"))
        .thenReturn(List.of(target, ChainNode.instance(ResourceType.IAM_TEAM.name(), "1")));
    when(chainBuilder.ownerUserIdOf(ResourceType.IAM_USER.name(), "10")).thenReturn(null);
    when(aclResolver.resolve(eq(caller), any(), eq(null)))
        .thenReturn(Set.of(PermissionCode.IAM_USER_MANAGE.name()));
    when(userRepository.findById("20")).thenReturn(Optional.empty());

    BusinessException ex =
        assertThrows(
            BusinessException.class,
            () -> aclService.grant(caller, target, SubjectType.USER, "20", "100"));
    assertThat(ex.getErrorCode()).isEqualTo(AclErrorCode.ACL_SUBJECT_NOT_FOUND);
  }

  @Test
  @DisplayName("grant：TEAM subject 不存在 → BusinessException(ACL_SUBJECT_NOT_FOUND)")
  void grant_teamSubjectNotFound_throws() {
    AclSubject caller = AclSubject.user("1", Set.of());
    ChainNode target = ChainNode.instance(ResourceType.IAM_USER.name(), "10");

    when(chainBuilder.buildChain(ResourceType.IAM_USER.name(), "10"))
        .thenReturn(List.of(target, ChainNode.instance(ResourceType.IAM_TEAM.name(), "1")));
    when(chainBuilder.ownerUserIdOf(ResourceType.IAM_USER.name(), "10")).thenReturn(null);
    when(aclResolver.resolve(eq(caller), any(), eq(null)))
        .thenReturn(Set.of(PermissionCode.IAM_USER_MANAGE.name()));
    when(teamRepository.findById("30")).thenReturn(Optional.empty());

    BusinessException ex =
        assertThrows(
            BusinessException.class,
            () -> aclService.grant(caller, target, SubjectType.TEAM, "30", "100"));
    assertThat(ex.getErrorCode()).isEqualTo(AclErrorCode.ACL_SUBJECT_NOT_FOUND);
  }

  @Test
  @DisplayName("grant：CLIENT subject 不存在 → BusinessException(ACL_SUBJECT_NOT_FOUND)")
  void grant_clientSubjectNotFound_throws() {
    AclSubject caller = AclSubject.user("1", Set.of());
    ChainNode target = ChainNode.instance(ResourceType.IAM_USER.name(), "10");

    when(chainBuilder.buildChain(ResourceType.IAM_USER.name(), "10"))
        .thenReturn(List.of(target, ChainNode.instance(ResourceType.IAM_TEAM.name(), "1")));
    when(chainBuilder.ownerUserIdOf(ResourceType.IAM_USER.name(), "10")).thenReturn(null);
    when(aclResolver.resolve(eq(caller), any(), eq(null)))
        .thenReturn(Set.of(PermissionCode.IAM_USER_MANAGE.name()));
    when(oauth2ClientRepository.findById("40")).thenReturn(Optional.empty());

    BusinessException ex =
        assertThrows(
            BusinessException.class,
            () -> aclService.grant(caller, target, SubjectType.CLIENT, "40", "100"));
    assertThat(ex.getErrorCode()).isEqualTo(AclErrorCode.ACL_SUBJECT_NOT_FOUND);
  }

  @Test
  @DisplayName("grant：role 不存在 → BusinessException(ACL_ROLE_INVALID)")
  void grant_roleNotFound_throws() {
    AclSubject caller = AclSubject.user("1", Set.of());
    ChainNode target = ChainNode.instance(ResourceType.IAM_USER.name(), "10");

    when(chainBuilder.buildChain(ResourceType.IAM_USER.name(), "10"))
        .thenReturn(List.of(target, ChainNode.instance(ResourceType.IAM_TEAM.name(), "1")));
    when(chainBuilder.ownerUserIdOf(ResourceType.IAM_USER.name(), "10")).thenReturn(null);
    when(aclResolver.resolve(eq(caller), any(), eq(null)))
        .thenReturn(Set.of(PermissionCode.IAM_USER_MANAGE.name()));
    when(userRepository.findById("20")).thenReturn(Optional.of(stubUser()));
    when(roleRepository.findById("100")).thenReturn(Optional.empty());

    BusinessException ex =
        assertThrows(
            BusinessException.class,
            () -> aclService.grant(caller, target, SubjectType.USER, "20", "100"));
    assertThat(ex.getErrorCode()).isEqualTo(AclErrorCode.ACL_ROLE_INVALID);
  }

  @Test
  @DisplayName("grant：非 is_super role 权限集空 → BusinessException(ACL_ROLE_INVALID)")
  void grant_roleEmptyPerms_throws() {
    AclSubject caller = AclSubject.user("1", Set.of());
    ChainNode target = ChainNode.instance(ResourceType.IAM_USER.name(), "10");

    when(chainBuilder.buildChain(ResourceType.IAM_USER.name(), "10"))
        .thenReturn(List.of(target, ChainNode.instance(ResourceType.IAM_TEAM.name(), "1")));
    when(chainBuilder.ownerUserIdOf(ResourceType.IAM_USER.name(), "10")).thenReturn(null);
    when(aclResolver.resolve(eq(caller), any(), eq(null)))
        .thenReturn(Set.of(PermissionCode.IAM_USER_MANAGE.name()));
    when(userRepository.findById("20")).thenReturn(Optional.of(stubUser()));

    IamRole role = new IamRole();
    role.setId("100");
    role.setTenantId("t");
    role.setIsSuper(Boolean.FALSE);
    when(roleRepository.findById("100")).thenReturn(Optional.of(role));
    when(rolePermissionRepository.findByRoleId("t", "100")).thenReturn(List.of());

    BusinessException ex =
        assertThrows(
            BusinessException.class,
            () -> aclService.grant(caller, target, SubjectType.USER, "20", "100"));
    assertThat(ex.getErrorCode()).isEqualTo(AclErrorCode.ACL_ROLE_INVALID);
  }

  @Test
  @DisplayName("grant：非 is_super role 类型不匹配 → BusinessException(ACL_ROLE_INVALID)")
  void grant_roleTypeMismatch_throws() {
    AclSubject caller = AclSubject.user("1", Set.of());
    ChainNode target = ChainNode.instance(ResourceType.IAM_USER.name(), "10");

    when(chainBuilder.buildChain(ResourceType.IAM_USER.name(), "10"))
        .thenReturn(List.of(target, ChainNode.instance(ResourceType.IAM_TEAM.name(), "1")));
    when(chainBuilder.ownerUserIdOf(ResourceType.IAM_USER.name(), "10")).thenReturn(null);
    when(aclResolver.resolve(eq(caller), any(), eq(null)))
        .thenReturn(Set.of(PermissionCode.IAM_USER_MANAGE.name()));
    when(userRepository.findById("20")).thenReturn(Optional.of(stubUser()));

    IamRole role = new IamRole();
    role.setId("100");
    role.setTenantId("t");
    role.setIsSuper(Boolean.FALSE);
    when(roleRepository.findById("100")).thenReturn(Optional.of(role));

    IamRolePermission relation = new IamRolePermission();
    relation.setId(new IamRolePermissionId("100", "KB_CATEGORY_READ"));
    when(rolePermissionRepository.findByRoleId("t", "100")).thenReturn(List.of(relation));

    BusinessException ex =
        assertThrows(
            BusinessException.class,
            () -> aclService.grant(caller, target, SubjectType.USER, "20", "100"));
    assertThat(ex.getErrorCode()).isEqualTo(AclErrorCode.ACL_ROLE_INVALID);
  }

  @Test
  @DisplayName("grant：is_super role 跳过权限集校验 + requireSuperToGrantSuper")
  void grant_isSuperRole_requiresSuper() {
    AclSubject caller = AclSubject.user("1", Set.of());
    ChainNode target = ChainNode.instance(ResourceType.IAM_USER.name(), "10");

    when(chainBuilder.buildChain(ResourceType.IAM_USER.name(), "10"))
        .thenReturn(List.of(target, ChainNode.instance(ResourceType.IAM_TEAM.name(), "1")));
    when(chainBuilder.ownerUserIdOf(ResourceType.IAM_USER.name(), "10")).thenReturn(null);
    when(aclResolver.resolve(eq(caller), any(), eq(null)))
        .thenReturn(Set.of(PermissionCode.IAM_USER_MANAGE.name()));
    when(userRepository.findById("20")).thenReturn(Optional.of(stubUser()));

    IamRole role = new IamRole();
    role.setId("100");
    role.setTenantId("t");
    role.setIsSuper(Boolean.TRUE);
    when(roleRepository.findById("100")).thenReturn(Optional.of(role));

    when(entryLookup.findEntriesByNodes(any())).thenReturn(List.of());

    ForbiddenException ex =
        assertThrows(
            ForbiddenException.class,
            () -> aclService.grant(caller, target, SubjectType.USER, "20", "100"));
    assertThat(ex.getErrorCode()).isEqualTo(AclErrorCode.ACL_FORBIDDEN);
  }

  @Test
  @DisplayName("grant：is_super role + 调用者本人命中 is_super → 允许")
  void grant_isSuperRole_callerHasSuper_allows() {
    AclSubject caller = AclSubject.user("1", Set.of());
    ChainNode target = ChainNode.instance(ResourceType.IAM_USER.name(), "10");

    when(chainBuilder.buildChain(ResourceType.IAM_USER.name(), "10"))
        .thenReturn(List.of(target, ChainNode.instance(ResourceType.IAM_TEAM.name(), "1")));
    when(chainBuilder.ownerUserIdOf(ResourceType.IAM_USER.name(), "10")).thenReturn(null);
    when(aclResolver.resolve(eq(caller), any(), eq(null)))
        .thenReturn(Set.of(PermissionCode.IAM_USER_MANAGE.name()));
    when(userRepository.findById("20")).thenReturn(Optional.of(stubUser()));

    IamRole role = new IamRole();
    role.setId("100");
    role.setTenantId("t");
    role.setIsSuper(Boolean.TRUE);
    when(roleRepository.findById("100")).thenReturn(Optional.of(role));

    IamAclEntry grantEntry = new IamAclEntry();
    grantEntry.setSubjectType(SubjectType.USER);
    grantEntry.setSubjectId("1");
    grantEntry.setRoleId("200");
    grantEntry.setIsDenied(Boolean.FALSE);
    when(entryLookup.findEntriesByNodes(any())).thenReturn(List.of(grantEntry));
    when(entryLookup.findSuperRoleIds(Set.of("200"))).thenReturn(Set.of("200"));

    aclService.grant(caller, target, SubjectType.USER, "20", "100");
    verify(aclEntryRepository)
        .upsert(
            anyString(),
            eq("t"),
            eq("NONE"),
            eq("0"),
            eq("IAM_USER"),
            eq("10"),
            eq("USER"),
            eq("20"),
            eq("100"),
            eq(false));
  }

  @Test
  @DisplayName("grantSystemInternal：正常 → upsert + 缓存失效")
  void grantSystemInternal_success() {
    ChainNode target = ChainNode.instance(ResourceType.IAM_USER.name(), "10");

    when(userRepository.findById("20")).thenReturn(Optional.of(stubUser()));
    IamRole role = new IamRole();
    role.setId("100");
    role.setTenantId("t");
    role.setIsSuper(Boolean.FALSE);
    when(roleRepository.findByTenantIdAndCode("t", "manager")).thenReturn(Optional.of(role));
    when(roleRepository.findById("100")).thenReturn(Optional.of(role));
    IamRolePermission relation = new IamRolePermission();
    relation.setId(new IamRolePermissionId("100", "IAM_USER_MANAGE"));
    when(rolePermissionRepository.findByRoleId("t", "100")).thenReturn(List.of(relation));

    aclService.grantSystemInternal(target, SubjectType.USER, "20", "manager");

    verify(aclEntryRepository)
        .upsert(
            anyString(),
            eq("t"),
            eq("NONE"),
            eq("0"),
            eq("IAM_USER"),
            eq("10"),
            eq("USER"),
            eq("20"),
            eq("100"),
            eq(false));
    verify(cacheService).invalidateNodeEntries(target);
    verify(cacheService).invalidateAllowedCategories("20");
  }

  @Test
  @DisplayName("grantSystemInternal：subject 不存在 → BusinessException(ACL_SUBJECT_NOT_FOUND)")
  void grantSystemInternal_subjectNotFound_throws() {
    ChainNode target = ChainNode.instance(ResourceType.IAM_USER.name(), "10");
    when(userRepository.findById("20")).thenReturn(Optional.empty());

    BusinessException ex =
        assertThrows(
            BusinessException.class,
            () -> aclService.grantSystemInternal(target, SubjectType.USER, "20", "manager"));
    assertThat(ex.getErrorCode()).isEqualTo(AclErrorCode.ACL_SUBJECT_NOT_FOUND);
  }

  @Test
  @DisplayName("grantSystemInternal：roleCode 查无此 role → BusinessException(ACL_ROLE_INVALID)")
  void grantSystemInternal_roleCodeNotFound_throws() {
    ChainNode target = ChainNode.instance(ResourceType.IAM_USER.name(), "10");
    when(userRepository.findById("20")).thenReturn(Optional.of(stubUser()));
    when(roleRepository.findByTenantIdAndCode("t", "nonexistent")).thenReturn(Optional.empty());

    BusinessException ex =
        assertThrows(
            BusinessException.class,
            () -> aclService.grantSystemInternal(target, SubjectType.USER, "20", "nonexistent"));
    assertThat(ex.getErrorCode()).isEqualTo(AclErrorCode.ACL_ROLE_INVALID);
  }

  @Test
  @DisplayName("grantSystemInternal：roleCode 解析到 is_super → SystemException（内部通道误用）")
  void grantSystemInternal_isSuperRole_throws() {
    ChainNode target = ChainNode.instance(ResourceType.IAM_USER.name(), "10");
    when(userRepository.findById("20")).thenReturn(Optional.of(stubUser()));
    IamRole role = new IamRole();
    role.setId("100");
    role.setTenantId("t");
    role.setIsSuper(Boolean.TRUE);
    when(roleRepository.findByTenantIdAndCode("t", "super")).thenReturn(Optional.of(role));

    SystemException ex =
        assertThrows(
            SystemException.class,
            () -> aclService.grantSystemInternal(target, SubjectType.USER, "20", "super"));
    assertThat(ex.getErrorCode()).isEqualTo(SystemErrorCode.INTERNAL_ERROR);
  }

  @Test
  @DisplayName("deny：正常 → upsert(roleId=null, isDenied=true) + 缓存失效")
  void deny_success() {
    AclSubject caller = AclSubject.user("1", Set.of());
    ChainNode target = ChainNode.instance(ResourceType.IAM_USER.name(), "10");

    when(chainBuilder.buildChain(ResourceType.IAM_USER.name(), "10"))
        .thenReturn(List.of(target, ChainNode.instance(ResourceType.IAM_TEAM.name(), "1")));
    when(chainBuilder.ownerUserIdOf(ResourceType.IAM_USER.name(), "10")).thenReturn(null);
    when(aclResolver.resolve(eq(caller), any(), eq(null)))
        .thenReturn(Set.of(PermissionCode.IAM_USER_MANAGE.name()));
    when(userRepository.findById("20")).thenReturn(Optional.of(stubUser()));

    when(aclEntryRepository.findByTenantIdAndSubjectTypeAndSubjectId("t", SubjectType.USER, "20"))
        .thenReturn(List.of());

    aclService.deny(caller, target, SubjectType.USER, "20");

    verify(aclEntryRepository)
        .upsert(
            anyString(),
            eq("t"),
            eq("NONE"),
            eq("0"),
            eq("IAM_USER"),
            eq("10"),
            eq("USER"),
            eq("20"),
            eq(null),
            eq(true));
    verify(cacheService).invalidateNodeEntries(target);
    verify(cacheService).invalidateAllowedCategories("20");
  }

  @Test
  @DisplayName("deny：对 is_super 持有者打 deny USER → ForbiddenException")
  void deny_superHolder_throws() {
    AclSubject caller = AclSubject.user("1", Set.of());
    ChainNode target = ChainNode.instance(ResourceType.IAM_USER.name(), "10");

    when(chainBuilder.buildChain(ResourceType.IAM_USER.name(), "10"))
        .thenReturn(List.of(target, ChainNode.instance(ResourceType.IAM_TEAM.name(), "1")));
    when(chainBuilder.ownerUserIdOf(ResourceType.IAM_USER.name(), "10")).thenReturn(null);
    when(aclResolver.resolve(eq(caller), any(), eq(null)))
        .thenReturn(Set.of(PermissionCode.IAM_USER_MANAGE.name()));
    when(userRepository.findById("20")).thenReturn(Optional.of(stubUser()));

    IamAclEntry grantEntry = new IamAclEntry();
    grantEntry.setSubjectType(SubjectType.USER);
    grantEntry.setSubjectId("20");
    grantEntry.setRoleId("200");
    grantEntry.setIsDenied(Boolean.FALSE);
    when(aclEntryRepository.findByTenantIdAndSubjectTypeAndSubjectId("t", SubjectType.USER, "20"))
        .thenReturn(List.of(grantEntry));
    when(roleRepository.findSuperRoleIds("t", Set.of("200"))).thenReturn(Set.of("200"));

    ForbiddenException ex =
        assertThrows(
            ForbiddenException.class,
            () -> aclService.deny(caller, target, SubjectType.USER, "20"));
    assertThat(ex.getErrorCode()).isEqualTo(AclErrorCode.ACL_FORBIDDEN);

    verify(aclEntryRepository)
        .findByTenantIdAndSubjectTypeAndSubjectId("t", SubjectType.USER, "20");
    verifyNoMoreInteractions(aclEntryRepository);
  }

  @Test
  @DisplayName("deny：TEAM subject 不触发 is_super holder 检查")
  void deny_teamSubject_noSuperCheck() {
    AclSubject caller = AclSubject.user("1", Set.of());
    ChainNode target = ChainNode.instance(ResourceType.IAM_USER.name(), "10");

    when(chainBuilder.buildChain(ResourceType.IAM_USER.name(), "10"))
        .thenReturn(List.of(target, ChainNode.instance(ResourceType.IAM_TEAM.name(), "1")));
    when(chainBuilder.ownerUserIdOf(ResourceType.IAM_USER.name(), "10")).thenReturn(null);
    when(aclResolver.resolve(eq(caller), any(), eq(null)))
        .thenReturn(Set.of(PermissionCode.IAM_USER_MANAGE.name()));
    when(teamRepository.findById("30")).thenReturn(Optional.of(stubTeam()));

    aclService.deny(caller, target, SubjectType.TEAM, "30");

    verify(aclEntryRepository)
        .upsert(
            anyString(),
            eq("t"),
            eq("NONE"),
            eq("0"),
            eq("IAM_USER"),
            eq("10"),
            eq("TEAM"),
            eq("30"),
            eq(null),
            eq(true));

    verify(cacheService).invalidateNodeEntries(target);
    verifyNoMoreInteractions(cacheService);
  }

  @Test
  @DisplayName("clear：正常 → softDelete + 缓存失效")
  void clear_success() {
    AclSubject caller = AclSubject.user("1", Set.of());
    ChainNode target = ChainNode.instance(ResourceType.IAM_USER.name(), "10");

    when(chainBuilder.buildChain(ResourceType.IAM_USER.name(), "10"))
        .thenReturn(List.of(target, ChainNode.instance(ResourceType.IAM_TEAM.name(), "1")));
    when(chainBuilder.ownerUserIdOf(ResourceType.IAM_USER.name(), "10")).thenReturn(null);
    when(aclResolver.resolve(eq(caller), any(), eq(null)))
        .thenReturn(Set.of(PermissionCode.IAM_USER_MANAGE.name()));

    aclService.clear(caller, target, SubjectType.USER, "20");

    verify(aclEntryRepository)
        .softDeleteByKey(
            eq("t"),
            eq("NONE"),
            eq("0"),
            eq(ResourceType.IAM_USER),
            eq("10"),
            eq(SubjectType.USER),
            eq("20"),
            any());
    verify(cacheService).invalidateNodeEntries(target);
    verify(cacheService).invalidateAllowedCategories("20");
  }

  @Test
  @DisplayName("createRole：正常 → is_super 强制 false + 保存 + saveRolePerms")
  void createRole_success() {
    AclSubject caller = AclSubject.user("1", Set.of());

    when(teamChainApi.getAncestorTeamIds("1")).thenReturn(List.of("1"));
    when(teamChainApi.getRootTeamId()).thenReturn("1");
    when(aclResolver.resolve(eq(caller), any(), eq(null)))
        .thenReturn(Set.of(PermissionCode.IAM_ROLE_MANAGE.name()));
    when(roleRepository.existsByTenantIdAndCodeAndOwnerTeamId("t", "admin", "1")).thenReturn(false);
    when(roleRepository.existsByTenantIdAndNameAndOwnerTeamId("t", "Admin", "1")).thenReturn(false);

    IamRole savedRole = new IamRole();
    savedRole.setId("500");
    savedRole.setTenantId("t");
    when(roleRepository.save(any(IamRole.class)))
        .thenAnswer(
            inv -> {
              IamRole r = inv.getArgument(0);
              r.setId("500");
              return r;
            });

    IamRole result =
        aclService.createRole(
            caller, "admin", "Admin", "1", Set.of(PermissionCode.IAM_USER_MANAGE), "desc", false);

    assertThat(result.getId()).isEqualTo("500");
    assertThat(result.getIsSuper()).isEqualTo(Boolean.FALSE);

    @SuppressWarnings("unchecked")
    ArgumentCaptor<List<IamRolePermission>> permsCaptor = ArgumentCaptor.forClass(List.class);
    verify(rolePermissionRepository).saveAll(permsCaptor.capture());
    List<IamRolePermission> relations = permsCaptor.getValue();
    org.assertj.core.api.Assertions.assertThat(relations).hasSize(1);
    assertThat(relations.get(0).getId().getRoleId()).isEqualTo("500");
    assertThat(relations.get(0).getId().getPermissionCode())
        .isEqualTo(PermissionCode.IAM_USER_MANAGE.name());
    assertThat(relations.get(0).getTenantId()).isEqualTo("t");
  }

  @Test
  @DisplayName("createRole：isSuperRequested=true 仍强制 false")
  void createRole_isSuperRequestedTrue_stillFalse() {
    AclSubject caller = AclSubject.user("1", Set.of());

    when(teamChainApi.getAncestorTeamIds("1")).thenReturn(List.of("1"));
    when(teamChainApi.getRootTeamId()).thenReturn("1");
    when(aclResolver.resolve(eq(caller), any(), eq(null)))
        .thenReturn(Set.of(PermissionCode.IAM_ROLE_MANAGE.name()));
    when(roleRepository.existsByTenantIdAndCodeAndOwnerTeamId("t", "super", "1")).thenReturn(false);
    when(roleRepository.existsByTenantIdAndNameAndOwnerTeamId("t", "Super", "1")).thenReturn(false);

    IamRole savedRole = new IamRole();
    savedRole.setId("501");
    when(roleRepository.save(any(IamRole.class)))
        .thenAnswer(
            inv -> {
              IamRole r = inv.getArgument(0);
              r.setId("501");
              return r;
            });

    IamRole result =
        aclService.createRole(
            caller,
            "super",
            "Super",
            "1",
            Set.of(PermissionCode.IAM_USER_MANAGE),
            null,
            true);

    assertThat(result.getIsSuper()).isEqualTo(Boolean.FALSE);
  }

  @Test
  @DisplayName("createRole：code 冲突 → ConflictException(ACL_ROLE_CODE_CONFLICT)")
  void createRole_codeConflict_throws() {
    AclSubject caller = AclSubject.user("1", Set.of());

    when(teamChainApi.getAncestorTeamIds("1")).thenReturn(List.of("1"));
    when(teamChainApi.getRootTeamId()).thenReturn("1");
    when(aclResolver.resolve(eq(caller), any(), eq(null)))
        .thenReturn(Set.of(PermissionCode.IAM_ROLE_MANAGE.name()));
    when(roleRepository.existsByTenantIdAndCodeAndOwnerTeamId("t", "admin", "1")).thenReturn(true);

    ConflictException ex =
        assertThrows(
            ConflictException.class,
            () ->
                aclService.createRole(
                    caller,
                    "admin",
                    "Admin",
                    "1",
                    Set.of(PermissionCode.IAM_USER_MANAGE),
                    "desc",
                    false));
    assertThat(ex.getErrorCode()).isEqualTo(AclErrorCode.ACL_ROLE_CODE_CONFLICT);
  }

  @Test
  @DisplayName("createRole：name 冲突 → ConflictException(ACL_ROLE_NAME_CONFLICT)")
  void createRole_nameConflict_throws() {
    AclSubject caller = AclSubject.user("1", Set.of());

    when(teamChainApi.getAncestorTeamIds("1")).thenReturn(List.of("1"));
    when(teamChainApi.getRootTeamId()).thenReturn("1");
    when(aclResolver.resolve(eq(caller), any(), eq(null)))
        .thenReturn(Set.of(PermissionCode.IAM_ROLE_MANAGE.name()));
    when(roleRepository.existsByTenantIdAndCodeAndOwnerTeamId("t", "admin2", "1"))
        .thenReturn(false);
    when(roleRepository.existsByTenantIdAndNameAndOwnerTeamId("t", "Admin", "1")).thenReturn(true);

    ConflictException ex =
        assertThrows(
            ConflictException.class,
            () ->
                aclService.createRole(
                    caller,
                    "admin2",
                    "Admin",
                    "1",
                    Set.of(PermissionCode.IAM_USER_MANAGE),
                    "desc",
                    false));
    assertThat(ex.getErrorCode()).isEqualTo(AclErrorCode.ACL_ROLE_NAME_CONFLICT);
  }

  @Test
  @DisplayName("createRole：无 IAM_ROLE_MANAGE → ForbiddenException")
  void createRole_noRoleManage_throws() {
    AclSubject caller = AclSubject.user("1", Set.of());

    when(teamChainApi.getAncestorTeamIds("1")).thenReturn(List.of("1"));
    when(teamChainApi.getRootTeamId()).thenReturn("1");
    when(aclResolver.resolve(eq(caller), any(), eq(null)))
        .thenReturn(Set.of(PermissionCode.IAM_USER_VIEW.name()));

    ForbiddenException ex =
        assertThrows(
            ForbiddenException.class,
            () ->
                aclService.createRole(
                    caller,
                    "admin",
                    "Admin",
                    "1",
                    Set.of(PermissionCode.IAM_USER_MANAGE),
                    "desc",
                    false));
    assertThat(ex.getErrorCode()).isEqualTo(AclErrorCode.ACL_FORBIDDEN);
  }

  @Test
  @DisplayName("createRole：ownerTeamId 团队不存在 → NotFoundException(TeamErrorCode.NOT_FOUND)")
  void createRole_ownerTeamNotFound_throws() {
    AclSubject caller = AclSubject.user("1", Set.of());
    when(teamChainApi.getAncestorTeamIds("99")).thenReturn(List.of());

    NotFoundException ex =
        assertThrows(
            NotFoundException.class,
            () ->
                aclService.createRole(
                    caller,
                    "admin",
                    "Admin",
                    "99",
                    Set.of(PermissionCode.IAM_USER_MANAGE),
                    "desc",
                    false));
    assertThat(ex.getErrorCode()).isEqualTo(com.wxcount.iam.sdk.error.TeamErrorCode.NOT_FOUND);
  }

  @Test
  @DisplayName("updateRolePerms：正常 → 删旧码 + 插新码 + 缓存失效")
  void updateRolePerms_success() {
    AclSubject caller = AclSubject.user("1", Set.of());
    IamRole role = new IamRole();
    role.setId("500");
    role.setTenantId("t");
    role.setCode("admin");
    role.setOwnerTeamId("1");

    when(roleRepository.findById("500")).thenReturn(Optional.of(role));
    when(teamChainApi.getAncestorTeamIds("1")).thenReturn(List.of("1"));
    when(teamChainApi.getRootTeamId()).thenReturn("1");
    when(aclResolver.resolve(eq(caller), any(), eq(null)))
        .thenReturn(Set.of(PermissionCode.IAM_ROLE_MANAGE.name()));

    aclService.updateRolePerms(
        caller, "500", Set.of(PermissionCode.IAM_USER_MANAGE, PermissionCode.IAM_USER_VIEW));

    verify(rolePermissionRepository).deleteByRoleId("t", "500");

    @SuppressWarnings("unchecked")
    ArgumentCaptor<List<IamRolePermission>> permsCaptor = ArgumentCaptor.forClass(List.class);
    verify(rolePermissionRepository).saveAll(permsCaptor.capture());
    List<String> permCodes =
        permsCaptor.getValue().stream()
            .map(r -> r.getId().getPermissionCode())
            .sorted()
            .collect(java.util.stream.Collectors.toList());
    org.assertj.core.api.Assertions.assertThat(permCodes)
        .containsExactly(
            PermissionCode.IAM_USER_MANAGE.name(), PermissionCode.IAM_USER_VIEW.name());
    verify(cacheService).invalidateRolePerms("500");
  }

  @Test
  @DisplayName("updateRolePerms：role 不存在 → NotFoundException(ROLE_NOT_FOUND)")
  void updateRolePerms_roleNotFound_throws() {
    AclSubject caller = AclSubject.user("1", Set.of());
    when(roleRepository.findById("500")).thenReturn(Optional.empty());

    NotFoundException ex =
        assertThrows(
            NotFoundException.class,
            () ->
                aclService.updateRolePerms(caller, "500", Set.of(PermissionCode.IAM_USER_MANAGE)));
    assertThat(ex.getErrorCode()).isEqualTo(IamErrorCode.ROLE_NOT_FOUND);
  }

  @Test
  @DisplayName("requireAdmin：admin 校验通过")
  void requireAdmin_success() {
    AclSubject caller = AclSubject.user("1", Set.of());
    ChainNode target = ChainNode.instance(ResourceType.IAM_USER.name(), "10");

    when(chainBuilder.buildChain(ResourceType.IAM_USER.name(), "10"))
        .thenReturn(List.of(target, ChainNode.instance(ResourceType.IAM_TEAM.name(), "1")));
    when(chainBuilder.ownerUserIdOf(ResourceType.IAM_USER.name(), "10")).thenReturn(null);
    when(aclResolver.resolve(eq(caller), any(), eq(null)))
        .thenReturn(Set.of(PermissionCode.IAM_USER_MANAGE.name()));

    aclService.requireAdmin(caller, target);

    verify(aclResolver).resolve(eq(caller), any(), eq(null));
  }

  @Test
  @DisplayName("requireRoleManage：正常")
  void requireRoleManage_success() {
    AclSubject caller = AclSubject.user("1", Set.of());
    IamRole role = new IamRole();
    role.setId("500");
    role.setTenantId("t");
    role.setCode("admin");
    role.setOwnerTeamId("1");

    when(roleRepository.findById("500")).thenReturn(Optional.of(role));
    when(teamChainApi.getAncestorTeamIds("1")).thenReturn(List.of("1"));
    when(teamChainApi.getRootTeamId()).thenReturn("1");
    when(aclResolver.resolve(eq(caller), any(), eq(null)))
        .thenReturn(Set.of(PermissionCode.IAM_ROLE_MANAGE.name()));

    aclService.requireRoleManage(caller, "500");

    verify(roleRepository).findById("500");
    verify(aclResolver).resolve(eq(caller), any(), eq(null));
  }

  @Test
  @DisplayName("requireRoleManage：role 不存在 → NotFoundException(ROLE_NOT_FOUND)")
  void requireRoleManage_roleNotFound_throws() {
    AclSubject caller = AclSubject.user("1", Set.of());
    when(roleRepository.findById("500")).thenReturn(Optional.empty());

    NotFoundException ex =
        assertThrows(NotFoundException.class, () -> aclService.requireRoleManage(caller, "500"));
    assertThat(ex.getErrorCode()).isEqualTo(IamErrorCode.ROLE_NOT_FOUND);
  }

  @Test
  @DisplayName("buildChain：范围级锚点链构造")
  void buildChain_scoped() {
    ChainNode target = ChainNode.scoped("1", ResourceType.IAM_USER.name());

    when(teamChainApi.getAncestorTeamIds("1")).thenReturn(List.of("1"));
    when(teamChainApi.getRootTeamId()).thenReturn("1");

    List<ChainNode> chain = aclService.buildChain(target);

    assertThat(chain).isNotEmpty();
    assertThat(chain.get(chain.size() - 1))
        .isEqualTo(ChainNode.instance(ResourceType.IAM_TEAM.name(), "1"));
  }

  @Test
  @DisplayName("buildChain：范围级 scope 团队不存在 → NotFoundException")
  void buildChain_scopeTeamNotFound_throws() {
    ChainNode target = ChainNode.scoped("99", ResourceType.IAM_USER.name());
    when(teamChainApi.getAncestorTeamIds("99")).thenReturn(List.of());

    NotFoundException ex =
        assertThrows(NotFoundException.class, () -> aclService.buildChain(target));
    assertThat(ex.getErrorCode()).isEqualTo(com.wxcount.iam.sdk.error.TeamErrorCode.NOT_FOUND);
  }

  @Test
  @DisplayName("buildChain：实例级经 builder 构造")
  void buildChain_instance() {
    ChainNode target = ChainNode.instance(ResourceType.IAM_USER.name(), "10");
    when(chainBuilder.buildChain(ResourceType.IAM_USER.name(), "10"))
        .thenReturn(List.of(target, ChainNode.instance(ResourceType.IAM_TEAM.name(), "1")));

    List<ChainNode> chain = aclService.buildChain(target);
    assertThat(chain).hasSize(2);
  }

  @Test
  @DisplayName("buildChain：实例级无 builder → SystemException")
  void buildChain_noBuilder_throws() {
    ChainNode target = ChainNode.instance(ResourceType.SYS_CONFIG.name(), "10");
    SystemException ex = assertThrows(SystemException.class, () -> aclService.buildChain(target));
    assertThat(ex.getErrorCode()).isEqualTo(SystemErrorCode.INTERNAL_ERROR);
  }

  @Test
  @DisplayName("ownerUserIdOf：范围级锚点 → null")
  void ownerUserIdOf_scoped_returnsNull() {
    ChainNode target = ChainNode.scoped("1", ResourceType.IAM_USER.name());
    assertThat(aclService.ownerUserIdOf(ResourceType.IAM_USER.name(), "0")).isNull();
  }

  @Test
  @DisplayName("ownerUserIdOf：实例级经 builder")
  void ownerUserIdOf_instance() {
    when(chainBuilder.ownerUserIdOf(ResourceType.IAM_USER.name(), "10")).thenReturn("5");
    assertThat(aclService.ownerUserIdOf(ResourceType.IAM_USER.name(), "10")).isEqualTo("5");
  }

  @Test
  @DisplayName("ownerUserIdOf：实例级无 builder → SystemException")
  void ownerUserIdOf_noBuilder_throws() {
    SystemException ex =
        assertThrows(
            SystemException.class,
            () -> aclService.ownerUserIdOf(ResourceType.SYS_CONFIG.name(), "10"));
    assertThat(ex.getErrorCode()).isEqualTo(SystemErrorCode.INTERNAL_ERROR);
  }

  @Test
  @DisplayName("getRootTeamId：返回根团队 id")
  void getRootTeamId_returnsId() {
    when(teamChainApi.getRootTeamId()).thenReturn("1");
    assertThat(aclService.getRootTeamId()).isEqualTo("1");
  }

  @Test
  @DisplayName("deny：TEAM subject → 展开成员可见集失效")
  void deny_teamSubject_cacheInvalidateMembers() {
    AclSubject caller = AclSubject.user("1", Set.of());
    ChainNode target = ChainNode.instance(ResourceType.IAM_USER.name(), "10");

    when(chainBuilder.buildChain(ResourceType.IAM_USER.name(), "10"))
        .thenReturn(List.of(target, ChainNode.instance(ResourceType.IAM_TEAM.name(), "1")));
    when(chainBuilder.ownerUserIdOf(ResourceType.IAM_USER.name(), "10")).thenReturn(null);
    when(aclResolver.resolve(eq(caller), any(), eq(null)))
        .thenReturn(Set.of(PermissionCode.IAM_USER_MANAGE.name()));
    when(teamRepository.findById("30")).thenReturn(Optional.of(stubTeam()));

    IamUserTeam member = new IamUserTeam();
    IamUser memberUser = new IamUser();
    memberUser.setId("100");
    member.setUser(memberUser);
    when(userTeamRepository.findByTenantIdAndTeamId("t", "30")).thenReturn(List.of(member));

    aclService.deny(caller, target, SubjectType.TEAM, "30");

    verify(cacheService).invalidateNodeEntries(target);
    verify(cacheService).invalidateAllowedCategories("100");
  }

  @Test
  @DisplayName("updateRolePerms：TEAM subject 条目反查展开成员可见集失效")
  void updateRolePerms_teamSubject_invalidateMembers() {
    AclSubject caller = AclSubject.user("1", Set.of());
    IamRole role = new IamRole();
    role.setId("500");
    role.setTenantId("t");
    role.setCode("admin");
    role.setOwnerTeamId("1");

    when(roleRepository.findById("500")).thenReturn(Optional.of(role));
    when(teamChainApi.getAncestorTeamIds("1")).thenReturn(List.of("1"));
    when(teamChainApi.getRootTeamId()).thenReturn("1");
    when(aclResolver.resolve(eq(caller), any(), eq(null)))
        .thenReturn(Set.of(PermissionCode.IAM_ROLE_MANAGE.name()));

    IamAclEntry teamEntry = new IamAclEntry();
    teamEntry.setSubjectType(SubjectType.TEAM);
    teamEntry.setSubjectId("30");
    teamEntry.setRoleId("500");
    teamEntry.setIsDenied(Boolean.FALSE);
    when(aclEntryRepository.findByTenantIdAndRoleId("t", "500")).thenReturn(List.of(teamEntry));

    IamUserTeam member = new IamUserTeam();
    IamUser memberUser = new IamUser();
    memberUser.setId("100");
    member.setUser(memberUser);
    when(userTeamRepository.findByTenantIdAndTeamId("t", "30")).thenReturn(List.of(member));

    aclService.updateRolePerms(caller, "500", Set.of(PermissionCode.IAM_USER_MANAGE));

    verify(cacheService).invalidateRolePerms("500");
    verify(cacheService).invalidateAllowedCategories("100");
  }

  @Test
  @DisplayName("createRole：perms=null → saveRolePerms 跳过（不调 saveAll）")
  void createRole_nullPerms_skipsSaveAll() {
    AclSubject caller = AclSubject.user("1", Set.of());

    when(teamChainApi.getAncestorTeamIds("1")).thenReturn(List.of("1"));
    when(teamChainApi.getRootTeamId()).thenReturn("1");
    when(aclResolver.resolve(eq(caller), any(), eq(null)))
        .thenReturn(Set.of(PermissionCode.IAM_ROLE_MANAGE.name()));
    when(roleRepository.existsByTenantIdAndCodeAndOwnerTeamId("t", "empty", "1")).thenReturn(false);
    when(roleRepository.existsByTenantIdAndNameAndOwnerTeamId("t", "Empty", "1")).thenReturn(false);

    IamRole savedRole = new IamRole();
    savedRole.setId("502");
    when(roleRepository.save(any(IamRole.class)))
        .thenAnswer(
            inv -> {
              IamRole r = inv.getArgument(0);
              r.setId("502");
              return r;
            });

    IamRole result = aclService.createRole(caller, "empty", "Empty", "1", null, "desc", false);
    assertThat(result.getId()).isEqualTo("502");

    verifyNoInteractions(rolePermissionRepository);
  }

  @Test
  @DisplayName("createRole：DB 并发撞 unique → ConflictException(ACL_ROLE_CODE_CONFLICT)")
  void createRole_dbConcurrentConflict_throws() {
    AclSubject caller = AclSubject.user("1", Set.of());

    when(teamChainApi.getAncestorTeamIds("1")).thenReturn(List.of("1"));
    when(teamChainApi.getRootTeamId()).thenReturn("1");
    when(aclResolver.resolve(eq(caller), any(), eq(null)))
        .thenReturn(Set.of(PermissionCode.IAM_ROLE_MANAGE.name()));
    when(roleRepository.existsByTenantIdAndCodeAndOwnerTeamId("t", "admin", "1")).thenReturn(false);
    when(roleRepository.existsByTenantIdAndNameAndOwnerTeamId("t", "Admin", "1")).thenReturn(false);
    when(roleRepository.save(any(IamRole.class)))
        .thenThrow(new org.springframework.dao.DataIntegrityViolationException("duplicate key"));

    ConflictException ex =
        assertThrows(
            ConflictException.class,
            () ->
                aclService.createRole(
                    caller,
                    "admin",
                    "Admin",
                    "1",
                    Set.of(PermissionCode.IAM_USER_MANAGE),
                    "desc",
                    false));
    assertThat(ex.getErrorCode()).isEqualTo(AclErrorCode.ACL_ROLE_CODE_CONFLICT);
  }

  @Test
  @DisplayName("grant is_super：TEAM subject 命中调用者 teamIds")
  void grant_isSuperRole_teamMemberHitsSuper() {
    AclSubject caller = AclSubject.user("1", Set.of("200"));
    ChainNode target = ChainNode.instance(ResourceType.IAM_USER.name(), "10");

    when(chainBuilder.buildChain(ResourceType.IAM_USER.name(), "10"))
        .thenReturn(List.of(target, ChainNode.instance(ResourceType.IAM_TEAM.name(), "1")));
    when(chainBuilder.ownerUserIdOf(ResourceType.IAM_USER.name(), "10")).thenReturn(null);
    when(aclResolver.resolve(eq(caller), any(), eq(null)))
        .thenReturn(Set.of(PermissionCode.IAM_USER_MANAGE.name()));
    when(userRepository.findById("20")).thenReturn(Optional.of(stubUser()));

    IamRole role = new IamRole();
    role.setId("100");
    role.setTenantId("t");
    role.setIsSuper(Boolean.TRUE);
    when(roleRepository.findById("100")).thenReturn(Optional.of(role));

    IamAclEntry grantEntry = new IamAclEntry();
    grantEntry.setSubjectType(SubjectType.TEAM);
    grantEntry.setSubjectId("200");
    grantEntry.setRoleId("200");
    grantEntry.setIsDenied(Boolean.FALSE);
    when(entryLookup.findEntriesByNodes(any())).thenReturn(List.of(grantEntry));
    when(entryLookup.findSuperRoleIds(Set.of("200"))).thenReturn(Set.of("200"));

    aclService.grant(caller, target, SubjectType.USER, "20", "100");
    verify(aclEntryRepository)
        .upsert(
            anyString(),
            eq("t"),
            eq("NONE"),
            eq("0"),
            eq("IAM_USER"),
            eq("10"),
            eq("USER"),
            eq("20"),
            eq("100"),
            eq(false));
  }

  @Test
  @DisplayName("updateRolePerms：CLIENT subject 无可见集 → 跳过 invalidateAllowedCategories")
  void updateRolePerms_clientSubject_skipsUserInvalidate() {
    AclSubject caller = AclSubject.user("1", Set.of());
    IamRole role = new IamRole();
    role.setId("500");
    role.setTenantId("t");
    role.setCode("admin");
    role.setOwnerTeamId("1");

    when(roleRepository.findById("500")).thenReturn(Optional.of(role));
    when(teamChainApi.getAncestorTeamIds("1")).thenReturn(List.of("1"));
    when(teamChainApi.getRootTeamId()).thenReturn("1");
    when(aclResolver.resolve(eq(caller), any(), eq(null)))
        .thenReturn(Set.of(PermissionCode.IAM_ROLE_MANAGE.name()));

    IamAclEntry clientEntry = new IamAclEntry();
    clientEntry.setSubjectType(SubjectType.CLIENT);
    clientEntry.setSubjectId("99");
    clientEntry.setRoleId("500");
    clientEntry.setIsDenied(Boolean.FALSE);
    when(aclEntryRepository.findByTenantIdAndRoleId("t", "500")).thenReturn(List.of(clientEntry));

    aclService.updateRolePerms(caller, "500", Set.of(PermissionCode.IAM_USER_MANAGE));

    verify(cacheService).invalidateRolePerms("500");
    verifyNoMoreInteractions(cacheService);
  }

  @Test
  @DisplayName("updateRolePerms：USER + TEAM 混合条目 → 全部用户可见集失效")
  void updateRolePerms_mixedSubjects_invalidateAll() {
    AclSubject caller = AclSubject.user("1", Set.of());
    IamRole role = new IamRole();
    role.setId("500");
    role.setTenantId("t");
    role.setCode("admin");
    role.setOwnerTeamId("1");

    when(roleRepository.findById("500")).thenReturn(Optional.of(role));
    when(teamChainApi.getAncestorTeamIds("1")).thenReturn(List.of("1"));
    when(teamChainApi.getRootTeamId()).thenReturn("1");
    when(aclResolver.resolve(eq(caller), any(), eq(null)))
        .thenReturn(Set.of(PermissionCode.IAM_ROLE_MANAGE.name()));

    IamAclEntry userEntry = new IamAclEntry();
    userEntry.setSubjectType(SubjectType.USER);
    userEntry.setSubjectId("10");
    userEntry.setRoleId("500");
    userEntry.setIsDenied(Boolean.FALSE);

    IamAclEntry teamEntry = new IamAclEntry();
    teamEntry.setSubjectType(SubjectType.TEAM);
    teamEntry.setSubjectId("30");
    teamEntry.setRoleId("500");
    teamEntry.setIsDenied(Boolean.FALSE);

    when(aclEntryRepository.findByTenantIdAndRoleId("t", "500"))
        .thenReturn(List.of(userEntry, teamEntry));

    IamUserTeam member = new IamUserTeam();
    IamUser memberUser = new IamUser();
    memberUser.setId("100");
    member.setUser(memberUser);
    when(userTeamRepository.findByTenantIdAndTeamId("t", "30")).thenReturn(List.of(member));

    aclService.updateRolePerms(caller, "500", Set.of(PermissionCode.IAM_USER_MANAGE));

    verify(cacheService).invalidateAllowedCategories("10");
    verify(cacheService).invalidateAllowedCategories("100");
  }

  @Test
  @DisplayName("grant is_super：CLIENT caller 不匹配 TEAM 条目")
  void grant_isSuperRole_clientCaller_noTeamMatch() {
    AclSubject caller = AclSubject.client("99");
    ChainNode target = ChainNode.instance(ResourceType.IAM_USER.name(), "10");

    when(chainBuilder.buildChain(ResourceType.IAM_USER.name(), "10"))
        .thenReturn(List.of(target, ChainNode.instance(ResourceType.IAM_TEAM.name(), "1")));
    when(chainBuilder.ownerUserIdOf(ResourceType.IAM_USER.name(), "10")).thenReturn(null);
    when(aclResolver.resolve(eq(caller), any(), eq(null)))
        .thenReturn(Set.of(PermissionCode.IAM_USER_MANAGE.name()));
    when(userRepository.findById("20")).thenReturn(Optional.of(stubUser()));

    IamRole role = new IamRole();
    role.setId("100");
    role.setTenantId("t");
    role.setIsSuper(Boolean.TRUE);
    when(roleRepository.findById("100")).thenReturn(Optional.of(role));

    IamAclEntry teamEntry = new IamAclEntry();
    teamEntry.setSubjectType(SubjectType.TEAM);
    teamEntry.setSubjectId("200");
    teamEntry.setRoleId("200");
    teamEntry.setIsDenied(Boolean.FALSE);
    when(entryLookup.findEntriesByNodes(any())).thenReturn(List.of(teamEntry));

    ForbiddenException ex =
        assertThrows(
            ForbiddenException.class,
            () -> aclService.grant(caller, target, SubjectType.USER, "20", "100"));
    assertThat(ex.getErrorCode()).isEqualTo(AclErrorCode.ACL_FORBIDDEN);
  }

  @Test
  @DisplayName("deny：用户无 grant → 不查 is_super")
  void deny_noGrants_skipsSuperCheck() {
    AclSubject caller = AclSubject.user("1", Set.of());
    ChainNode target = ChainNode.instance(ResourceType.IAM_USER.name(), "10");

    when(chainBuilder.buildChain(ResourceType.IAM_USER.name(), "10"))
        .thenReturn(List.of(target, ChainNode.instance(ResourceType.IAM_TEAM.name(), "1")));
    when(chainBuilder.ownerUserIdOf(ResourceType.IAM_USER.name(), "10")).thenReturn(null);
    when(aclResolver.resolve(eq(caller), any(), eq(null)))
        .thenReturn(Set.of(PermissionCode.IAM_USER_MANAGE.name()));
    when(userRepository.findById("20")).thenReturn(Optional.of(stubUser()));

    IamAclEntry denyEntry = new IamAclEntry();
    denyEntry.setSubjectType(SubjectType.USER);
    denyEntry.setSubjectId("20");
    denyEntry.setRoleId(null);
    denyEntry.setIsDenied(Boolean.TRUE);
    when(aclEntryRepository.findByTenantIdAndSubjectTypeAndSubjectId("t", SubjectType.USER, "20"))
        .thenReturn(List.of(denyEntry));

    aclService.deny(caller, target, SubjectType.USER, "20");

    verifyNoInteractions(roleRepository);
    verify(aclEntryRepository)
        .upsert(
            anyString(),
            eq("t"),
            eq("NONE"),
            eq("0"),
            eq("IAM_USER"),
            eq("10"),
            eq("USER"),
            eq("20"),
            eq(null),
            eq(true));
  }

  @Test
  @DisplayName("deny：用户有 grant 但无 is_super → 允许 deny")
  void deny_hasGrantButNoSuper_allows() {
    AclSubject caller = AclSubject.user("1", Set.of());
    ChainNode target = ChainNode.instance(ResourceType.IAM_USER.name(), "10");

    when(chainBuilder.buildChain(ResourceType.IAM_USER.name(), "10"))
        .thenReturn(List.of(target, ChainNode.instance(ResourceType.IAM_TEAM.name(), "1")));
    when(chainBuilder.ownerUserIdOf(ResourceType.IAM_USER.name(), "10")).thenReturn(null);
    when(aclResolver.resolve(eq(caller), any(), eq(null)))
        .thenReturn(Set.of(PermissionCode.IAM_USER_MANAGE.name()));
    when(userRepository.findById("20")).thenReturn(Optional.of(stubUser()));

    IamAclEntry grantEntry = new IamAclEntry();
    grantEntry.setSubjectType(SubjectType.USER);
    grantEntry.setSubjectId("20");
    grantEntry.setRoleId("200");
    grantEntry.setIsDenied(Boolean.FALSE);
    when(aclEntryRepository.findByTenantIdAndSubjectTypeAndSubjectId("t", SubjectType.USER, "20"))
        .thenReturn(List.of(grantEntry));
    when(roleRepository.findSuperRoleIds("t", Set.of("200"))).thenReturn(Set.of());

    aclService.deny(caller, target, SubjectType.USER, "20");
    verify(aclEntryRepository)
        .upsert(
            anyString(),
            eq("t"),
            eq("NONE"),
            eq("0"),
            eq("IAM_USER"),
            eq("10"),
            eq("USER"),
            eq("20"),
            eq(null),
            eq(true));
  }

  @Test
  @DisplayName("grant is_super：空链 → 不命中 is_super")
  void grant_isSuperRole_emptyChain_noSuper() {
    AclSubject caller = AclSubject.user("1", Set.of());
    ChainNode target = ChainNode.instance(ResourceType.IAM_USER.name(), "10");

    when(chainBuilder.buildChain(ResourceType.IAM_USER.name(), "10")).thenReturn(List.of());
    when(chainBuilder.ownerUserIdOf(ResourceType.IAM_USER.name(), "10")).thenReturn(null);
    when(aclResolver.resolve(eq(caller), any(), eq(null)))
        .thenReturn(Set.of(PermissionCode.IAM_USER_MANAGE.name()));
    when(userRepository.findById("20")).thenReturn(Optional.of(stubUser()));

    IamRole role = new IamRole();
    role.setId("100");
    role.setTenantId("t");
    role.setIsSuper(Boolean.TRUE);
    when(roleRepository.findById("100")).thenReturn(Optional.of(role));

    ForbiddenException ex =
        assertThrows(
            ForbiddenException.class,
            () -> aclService.grant(caller, target, SubjectType.USER, "20", "100"));
    assertThat(ex.getErrorCode()).isEqualTo(AclErrorCode.ACL_FORBIDDEN);
  }

  @Test
  @DisplayName("grant is_super：USER caller 匹配 TEAM entry（teamIds 含该 team）")
  void grant_isSuperRole_userCallerMatchesTeamEntry() {
    AclSubject caller = AclSubject.user("1", Set.of("300"));
    ChainNode target = ChainNode.instance(ResourceType.IAM_USER.name(), "10");

    when(chainBuilder.buildChain(ResourceType.IAM_USER.name(), "10"))
        .thenReturn(List.of(target, ChainNode.instance(ResourceType.IAM_TEAM.name(), "1")));
    when(chainBuilder.ownerUserIdOf(ResourceType.IAM_USER.name(), "10")).thenReturn(null);
    when(aclResolver.resolve(eq(caller), any(), eq(null)))
        .thenReturn(Set.of(PermissionCode.IAM_USER_MANAGE.name()));
    when(userRepository.findById("20")).thenReturn(Optional.of(stubUser()));

    IamRole role = new IamRole();
    role.setId("100");
    role.setTenantId("t");
    role.setIsSuper(Boolean.TRUE);
    when(roleRepository.findById("100")).thenReturn(Optional.of(role));

    IamAclEntry teamEntry = new IamAclEntry();
    teamEntry.setSubjectType(SubjectType.TEAM);
    teamEntry.setSubjectId("300");
    teamEntry.setRoleId("200");
    teamEntry.setIsDenied(Boolean.FALSE);
    when(entryLookup.findEntriesByNodes(any())).thenReturn(List.of(teamEntry));
    when(entryLookup.findSuperRoleIds(Set.of("200"))).thenReturn(Set.of("200"));

    aclService.grant(caller, target, SubjectType.USER, "20", "100");
    verify(aclEntryRepository)
        .upsert(
            anyString(),
            eq("t"),
            eq("NONE"),
            eq("0"),
            eq("IAM_USER"),
            eq("10"),
            eq("USER"),
            eq("20"),
            eq("100"),
            eq(false));
  }

  @Test
  @DisplayName("deny：TEAM deny 不触发 requireNotDenySuperHolder")
  void deny_teamSubject_skipsSuperHolderCheck() {
    AclSubject caller = AclSubject.user("1", Set.of());
    ChainNode target = ChainNode.instance(ResourceType.IAM_USER.name(), "10");

    when(chainBuilder.buildChain(ResourceType.IAM_USER.name(), "10"))
        .thenReturn(List.of(target, ChainNode.instance(ResourceType.IAM_TEAM.name(), "1")));
    when(chainBuilder.ownerUserIdOf(ResourceType.IAM_USER.name(), "10")).thenReturn(null);
    when(aclResolver.resolve(eq(caller), any(), eq(null)))
        .thenReturn(Set.of(PermissionCode.IAM_USER_MANAGE.name()));
    when(teamRepository.findById("30")).thenReturn(Optional.of(stubTeam()));

    aclService.deny(caller, target, SubjectType.TEAM, "30");

    verify(aclEntryRepository)
        .upsert(
            anyString(),
            eq("t"),
            eq("NONE"),
            eq("0"),
            eq("IAM_USER"),
            eq("10"),
            eq("TEAM"),
            eq("30"),
            eq(null),
            eq(true));
    verifyNoMoreInteractions(aclEntryRepository);
  }

  @Test
  @DisplayName("updateRolePerms：perms=null → deleteByRoleId + 不调 saveAll")
  void updateRolePerms_nullPerms_skipsSaveAll() {
    AclSubject caller = AclSubject.user("1", Set.of());
    IamRole role = new IamRole();
    role.setId("500");
    role.setTenantId("t");
    role.setCode("admin");
    role.setOwnerTeamId("1");

    when(roleRepository.findById("500")).thenReturn(Optional.of(role));
    when(teamChainApi.getAncestorTeamIds("1")).thenReturn(List.of("1"));
    when(teamChainApi.getRootTeamId()).thenReturn("1");
    when(aclResolver.resolve(eq(caller), any(), eq(null)))
        .thenReturn(Set.of(PermissionCode.IAM_ROLE_MANAGE.name()));
    when(aclEntryRepository.findByTenantIdAndRoleId("t", "500")).thenReturn(List.of());

    aclService.updateRolePerms(caller, "500", null);

    verify(rolePermissionRepository).deleteByRoleId("t", "500");
    verifyNoMoreInteractions(rolePermissionRepository);
  }

  @Test
  @DisplayName("updateRolePerms：perms=empty → deleteByRoleId + 不调 saveAll")
  void updateRolePerms_emptyPerms_skipsSaveAll() {
    AclSubject caller = AclSubject.user("1", Set.of());
    IamRole role = new IamRole();
    role.setId("500");
    role.setTenantId("t");
    role.setCode("admin");
    role.setOwnerTeamId("1");

    when(roleRepository.findById("500")).thenReturn(Optional.of(role));
    when(teamChainApi.getAncestorTeamIds("1")).thenReturn(List.of("1"));
    when(teamChainApi.getRootTeamId()).thenReturn("1");
    when(aclResolver.resolve(eq(caller), any(), eq(null)))
        .thenReturn(Set.of(PermissionCode.IAM_ROLE_MANAGE.name()));
    when(aclEntryRepository.findByTenantIdAndRoleId("t", "500")).thenReturn(List.of());

    aclService.updateRolePerms(caller, "500", Set.of());

    verify(rolePermissionRepository).deleteByRoleId("t", "500");
    verifyNoMoreInteractions(rolePermissionRepository);
  }

  @Test
  @DisplayName("grant SYS_CONFIG 资源：admin 校验对任一细分 MANAGE 码放行（SYS_CONFIG arm 覆盖）")
  void grant_sysConfig_adminCodePasses() {
    AclSubject caller = AclSubject.user("1", java.util.Set.of());
    ChainNode target = ChainNode.instance(ResourceType.SYS_CONFIG.name(), "10");

    when(chainBuilder.supports()).thenReturn(java.util.Set.of(ResourceType.SYS_CONFIG.name()));
    var localService =
        new AclService(
            aclEntryRepository,
            roleRepository,
            rolePermissionRepository,
            userRepository,
            teamRepository,
            oauth2ClientRepository,
            userTeamRepository,
            aclResolver,
            entryLookup,
            cacheService,
            teamChainApi,
            List.of(chainBuilder),
            tenantContext);
    when(chainBuilder.buildChain(ResourceType.SYS_CONFIG.name(), "10")).thenReturn(List.of(target));

    when(aclResolver.resolve(eq(caller), any(), eq(null)))
        .thenReturn(java.util.Set.of(PermissionCode.SYS_CONFIG_LLM_MANAGE.name()));
    when(chainBuilder.ownerUserIdOf(ResourceType.SYS_CONFIG.name(), "10")).thenReturn(null);
    when(userRepository.findById("20")).thenReturn(Optional.of(stubUser()));

    IamRole role = new IamRole();
    role.setId("100");
    role.setTenantId("t");
    role.setIsSuper(Boolean.FALSE);
    when(roleRepository.findById("100")).thenReturn(Optional.of(role));
    IamRolePermission relation = new IamRolePermission();
    relation.setId(new IamRolePermissionId("100", "SYS_CONFIG_LLM_MANAGE"));
    when(rolePermissionRepository.findByRoleId("t", "100")).thenReturn(List.of(relation));

    localService.grant(caller, target, SubjectType.USER, "20", "100");

    verify(aclEntryRepository)
        .upsert(
            anyString(),
            eq("t"),
            eq("NONE"),
            eq("0"),
            eq("SYS_CONFIG"),
            eq("10"),
            eq("USER"),
            eq("20"),
            eq("100"),
            eq(false));
  }

  @Test
  @DisplayName(
      "grant is_super role：resolveHitsSuper 跳过 denied / roleId=null 条目（continue 腿），命中有效 grant 通过")
  void grant_superRole_deniedAndNullRoleEntriesSkipped() {
    AclSubject caller = AclSubject.user("1", java.util.Set.of());
    ChainNode target = ChainNode.instance(ResourceType.IAM_USER.name(), "10");
    when(chainBuilder.buildChain(ResourceType.IAM_USER.name(), "10"))
        .thenReturn(List.of(target, ChainNode.instance(ResourceType.IAM_TEAM.name(), "1")));
    when(aclResolver.resolve(eq(caller), any(), eq(null)))
        .thenReturn(java.util.Set.of(PermissionCode.IAM_USER_MANAGE.name()));
    when(chainBuilder.ownerUserIdOf(ResourceType.IAM_USER.name(), "10")).thenReturn(null);
    when(userRepository.findById("20")).thenReturn(Optional.of(stubUser()));

    IamRole superRole = new IamRole();
    superRole.setId("200");
    superRole.setTenantId("t");
    superRole.setIsSuper(Boolean.TRUE);
    when(roleRepository.findById("200")).thenReturn(Optional.of(superRole));

    IamAclEntry denied = new IamAclEntry();
    denied.setSubjectType(SubjectType.USER);
    denied.setSubjectId("1");
    denied.setRoleId("5");
    denied.setIsDenied(Boolean.TRUE);
    IamAclEntry nullRole = new IamAclEntry();
    nullRole.setSubjectType(SubjectType.USER);
    nullRole.setSubjectId("1");
    nullRole.setRoleId(null);
    IamAclEntry hit = new IamAclEntry();
    hit.setSubjectType(SubjectType.USER);
    hit.setSubjectId("1");
    hit.setRoleId("9");
    hit.setIsDenied(Boolean.FALSE);
    when(entryLookup.findEntriesByNodes(any())).thenReturn(List.of(denied, nullRole, hit));
    when(entryLookup.findSuperRoleIds(java.util.Set.of("9"))).thenReturn(java.util.Set.of("9"));

    aclService.grant(caller, target, SubjectType.USER, "20", "200");

    verify(aclEntryRepository)
        .upsert(
            anyString(),
            eq("t"),
            eq("NONE"),
            eq("0"),
            eq("IAM_USER"),
            eq("10"),
            eq("USER"),
            eq("20"),
            eq("200"),
            eq(false));
  }

  private static IamUser stubUser() {
    IamUser user = new IamUser();
    user.setTenantId("t");
    return user;
  }

  private static IamTeam stubTeam() {
    IamTeam team = new IamTeam();
    team.setTenantId("t");
    return team;
  }
}
