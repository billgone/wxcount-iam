/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.acl;

import com.wxcount.iam.core.entity.IamAclEntry;
import com.wxcount.iam.sdk.api.iam.AclSubject;
import com.wxcount.iam.sdk.enums.ChainNode;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AclResolverServiceTest {

  private static final String USER_ZHANGSAN = "101";
  private static final String USER_LISI = "102";
  private static final String USER_SYSADMIN = "103";
  private static final String USER_ZHAOLIU = "104";
  private static final String TEAM_HEGUIGUI = "201";
  private static final String TEAM_YANFA = "202";
  private static final String TEAM_ROOT = "200";
  private static final String CLIENT_M2M = "301";

  private static final String ROLE_READER = "401";
  private static final String ROLE_EDITOR = "402";
  private static final String ROLE_MANAGER = "403";
  private static final String ROLE_SUPER = "404";
  private static final String ROLE_MIXED = "405";

  private static final String KB_ROOT_ID = "11";
  private static final String SUB_FOLDER_ID = "12";

  private StubLookup lookup;

  private AclResolverService resolver;

  @BeforeEach
  void setUp() {
    lookup = new StubLookup();
    resolver = new AclResolverService(lookup);

    lookup.roleCodes(ROLE_READER, Set.of(PermissionCode.KB_CATEGORY_READ));
    lookup.roleCodes(
        ROLE_EDITOR, Set.of(PermissionCode.KB_CATEGORY_READ, PermissionCode.KB_CATEGORY_WRITE));
    lookup.roleCodes(
        ROLE_MANAGER,
        Set.of(
            PermissionCode.KB_CATEGORY_READ,
            PermissionCode.KB_CATEGORY_WRITE,
            PermissionCode.KB_CATEGORY_ADMIN,
            PermissionCode.KB_CATEGORY_DELETE));

    lookup.roleCodes(
        ROLE_MIXED, Set.of(PermissionCode.KB_CATEGORY_READ, PermissionCode.IAM_USER_VIEW));
    lookup.markSuper(ROLE_SUPER);
  }

  @Test
  @DisplayName("个人空间 owner 短路：被全租户拉黑仍全权（owner 短路先于黑名单）")
  void resolve_personalSpaceOwner_shortCircuitBeforeBlacklist() {

    ChainNode personalNode = ChainNode.instance(ResourceType.KB_CATEGORY.name(), "50");
    ChainNode rootNode = ChainNode.instance(ResourceType.IAM_TEAM.name(), TEAM_ROOT);
    lookup.deny(rootNode, SubjectType.USER, USER_ZHANGSAN);

    Set<String> result =
        resolver.resolve(
            AclSubject.user(USER_ZHANGSAN, Set.of()),
            List.of(personalNode, rootNode),
            USER_ZHANGSAN);

    assertThat(result)
        .as("owner 短路先于黑名单：自己的东西永远能进")
        .isEqualTo(
            PermissionCode.codesOf(ResourceType.KB_CATEGORY).stream()
                .map(Enum::name)
                .collect(java.util.stream.Collectors.toSet()));
  }

  @Test
  @DisplayName("个人空间短路仅 USER 适用：CLIENT 即使 subjectId 巧合等于 ownerUserId 也不短路")
  void resolve_personalSpaceShortcut_onlyAppliesToUser() {
    ChainNode personalNode = ChainNode.instance(ResourceType.KB_CATEGORY.name(), "50");
    ChainNode rootNode = ChainNode.instance(ResourceType.IAM_TEAM.name(), TEAM_ROOT);

    Set<String> result =
        resolver.resolve(
            AclSubject.client(CLIENT_M2M), List.of(personalNode, rootNode), CLIENT_M2M);

    assertThat(result).as("CLIENT 不适用个人空间 owner 短路").isEmpty();
  }

  @Test
  @DisplayName("is_super 全权且免疫 deny：链上任一 grant 的 role.is_super → 全部 code")
  void resolve_isSuperGrant_allCodesAndImmuneToDeny() {
    ChainNode node = ChainNode.instance(ResourceType.KB_CATEGORY.name(), "60");
    ChainNode rootNode = ChainNode.instance(ResourceType.IAM_TEAM.name(), TEAM_ROOT);

    lookup.grant(rootNode, SubjectType.USER, USER_SYSADMIN, ROLE_SUPER);
    lookup.deny(node, SubjectType.USER, USER_SYSADMIN);

    Set<String> result =
        resolver.resolve(AclSubject.user(USER_SYSADMIN, Set.of()), List.of(node, rootNode), null);

    assertThat(result)
        .as("is_super 特判 + 跳过黑名单短路")
        .isEqualTo(
            PermissionCode.codesOf(ResourceType.KB_CATEGORY).stream()
                .map(Enum::name)
                .collect(java.util.stream.Collectors.toSet()));
  }

  @Test
  @DisplayName("is_super 经 TEAM grant 命中：团队成员也全权（subjects 含所属 TEAM）")
  void resolve_isSuperViaTeamGrant_allCodes() {
    ChainNode rootNode = ChainNode.instance(ResourceType.IAM_TEAM.name(), TEAM_ROOT);
    lookup.grant(rootNode, SubjectType.TEAM, TEAM_HEGUIGUI, ROLE_SUPER);

    Set<String> result =
        resolver.resolve(
            AclSubject.user(USER_LISI, Set.of(TEAM_HEGUIGUI)),
            List.of(ChainNode.instance(ResourceType.KB_CATEGORY.name(), "61"), rootNode),
            null);

    assertThat(result)
        .isEqualTo(
            PermissionCode.codesOf(ResourceType.KB_CATEGORY).stream()
                .map(Enum::name)
                .collect(java.util.stream.Collectors.toSet()));
  }

  @Test
  @DisplayName("黑名单 TEAM 成员全拒：deny TEAM → 成员全拒，USER 直配救不回")
  void resolve_denyTeam_memberRejectedDespiteUserGrant() {
    ChainNode node = ChainNode.instance(ResourceType.KB_CATEGORY.name(), "70");

    lookup.deny(node, SubjectType.TEAM, TEAM_HEGUIGUI);
    lookup.grant(node, SubjectType.USER, USER_ZHANGSAN, ROLE_MANAGER);

    Set<String> result =
        resolver.resolve(
            AclSubject.user(USER_ZHANGSAN, Set.of(TEAM_HEGUIGUI)), List.of(node), null);

    assertThat(result).as("成员全拒，个人直配救不回（信息隔离）").isEmpty();
  }

  @Test
  @DisplayName("黑名单 USER 拒人：deny USER → 拒该 user（覆盖所有白名单路径）")
  void resolve_denyUser_rejected() {
    ChainNode node = ChainNode.instance(ResourceType.KB_CATEGORY.name(), "71");
    lookup.deny(node, SubjectType.USER, USER_ZHANGSAN);
    lookup.grant(node, SubjectType.TEAM, TEAM_HEGUIGUI, ROLE_MANAGER);

    Set<String> result =
        resolver.resolve(
            AclSubject.user(USER_ZHANGSAN, Set.of(TEAM_HEGUIGUI)), List.of(node), null);

    assertThat(result).isEmpty();
  }

  @Test
  @DisplayName("黑名单 CLIENT 拒 client：deny CLIENT → 拒该 client")
  void resolve_denyClient_rejected() {
    ChainNode node = ChainNode.instance(ResourceType.KB_CATEGORY.name(), "72");
    lookup.deny(node, SubjectType.CLIENT, CLIENT_M2M);
    lookup.grant(node, SubjectType.CLIENT, CLIENT_M2M, ROLE_MANAGER);

    Set<String> result = resolver.resolve(AclSubject.client(CLIENT_M2M), List.of(node), null);

    assertThat(result).isEmpty();
  }

  @Test
  @DisplayName("黑名单沿链传播不可解开：上级 deny，下级 grant 救不回")
  void resolve_denyPropagatesDownChain() {
    ChainNode parent = ChainNode.instance(ResourceType.KB_CATEGORY.name(), KB_ROOT_ID);
    ChainNode child = ChainNode.instance(ResourceType.KB_CATEGORY.name(), SUB_FOLDER_ID);

    lookup.deny(parent, SubjectType.USER, USER_ZHANGSAN);
    lookup.grant(child, SubjectType.USER, USER_ZHANGSAN, ROLE_MANAGER);

    Set<String> result =
        resolver.resolve(AclSubject.user(USER_ZHANGSAN, Set.of()), List.of(child, parent), null);

    assertThat(result).as("上级黑名单下级不可解开").isEmpty();
  }

  @Test
  @DisplayName("白名单沿链收紧：KB_ROOT{read}+子{read,write} → {read}（write 被收紧掉）")
  void resolve_whitelistTightensAlongChain() {
    ChainNode kbRoot = ChainNode.instance(ResourceType.KB_CATEGORY.name(), KB_ROOT_ID);
    ChainNode subFolder = ChainNode.instance(ResourceType.KB_CATEGORY.name(), SUB_FOLDER_ID);

    lookup.grant(kbRoot, SubjectType.TEAM, TEAM_HEGUIGUI, ROLE_READER);
    lookup.grant(subFolder, SubjectType.TEAM, TEAM_HEGUIGUI, ROLE_EDITOR);

    Set<String> result =
        resolver.resolve(
            AclSubject.user(USER_LISI, Set.of(TEAM_HEGUIGUI)), List.of(subFolder, kbRoot), null);

    assertThat(result)
        .as("交集：write 超出上级边界被收紧")
        .containsExactly(PermissionCode.KB_CATEGORY_READ.name());
  }

  @Test
  @DisplayName("白名单收紧捷径：某码只在部分 grant 出现 → 被收紧（交集为空）")
  void resolve_whitelistIntersection_emptyWhenNotInAllGrants() {
    ChainNode kbRoot = ChainNode.instance(ResourceType.KB_CATEGORY.name(), KB_ROOT_ID);
    ChainNode subFolder = ChainNode.instance(ResourceType.KB_CATEGORY.name(), SUB_FOLDER_ID);

    lookup.grant(kbRoot, SubjectType.TEAM, TEAM_HEGUIGUI, ROLE_EDITOR);
    lookup.grant(subFolder, SubjectType.TEAM, TEAM_HEGUIGUI, ROLE_READER);

    Set<String> result =
        resolver.resolve(
            AclSubject.user(USER_LISI, Set.of(TEAM_HEGUIGUI)), List.of(subFolder, kbRoot), null);

    assertThat(result).containsExactly(PermissionCode.KB_CATEGORY_READ.name());
  }

  @Test
  @DisplayName("USER 直配优先：直配{write}+团队{read} → {write}（团队 read 不参与）")
  void resolve_userDirectGrantTakesPrecedence() {
    ChainNode folder = ChainNode.instance(ResourceType.KB_CATEGORY.name(), "80");
    ChainNode scopedNode = ChainNode.scoped(TEAM_HEGUIGUI, ResourceType.KB_CATEGORY.name());

    lookup.grant(folder, SubjectType.USER, USER_ZHANGSAN, ROLE_EDITOR);
    lookup.grant(scopedNode, SubjectType.TEAM, TEAM_HEGUIGUI, ROLE_READER);

    Set<String> result =
        resolver.resolve(
            AclSubject.user(USER_ZHANGSAN, Set.of(TEAM_HEGUIGUI)),
            List.of(folder, scopedNode),
            null);

    assertThat(result)
        .as("USER 直配优先，团队的 read 不参与")
        .containsExactlyInAnyOrder(
            PermissionCode.KB_CATEGORY_READ.name(), PermissionCode.KB_CATEGORY_WRITE.name());
  }

  @Test
  @DisplayName("USER 直配优先空不回落：直配收紧为空也不回落 TEAM 继承")
  void resolve_userDirectGrantEmpty_noFallbackToTeam() {
    ChainNode kbRoot = ChainNode.instance(ResourceType.KB_CATEGORY.name(), KB_ROOT_ID);
    ChainNode subFolder = ChainNode.instance(ResourceType.KB_CATEGORY.name(), SUB_FOLDER_ID);

    lookup.grant(kbRoot, SubjectType.USER, USER_ZHANGSAN, ROLE_READER);
    lookup.grant(subFolder, SubjectType.USER, USER_ZHANGSAN, ROLE_MIXED);

    lookup.grant(kbRoot, SubjectType.TEAM, TEAM_HEGUIGUI, ROLE_MANAGER);

    Set<String> result =
        resolver.resolve(
            AclSubject.user(USER_ZHANGSAN, Set.of(TEAM_HEGUIGUI)),
            List.of(subFolder, kbRoot),
            null);

    assertThat(result)
        .as("USER 直配优先，不回落 TEAM（即使团队结果更大）")
        .containsExactly(PermissionCode.KB_CATEGORY_READ.name());
  }

  @Test
  @DisplayName("USER 直配存在但本类型交集为空 → 返回空（不回落 TEAM）")
  void resolve_userDirectGrantEmptyIntersection_returnsEmpty() {
    ChainNode kbRoot = ChainNode.instance(ResourceType.KB_CATEGORY.name(), KB_ROOT_ID);
    ChainNode subFolder = ChainNode.instance(ResourceType.KB_CATEGORY.name(), SUB_FOLDER_ID);

    lookup.roleCodes(ROLE_MIXED, Set.of(PermissionCode.IAM_USER_VIEW));
    lookup.grant(kbRoot, SubjectType.USER, USER_ZHANGSAN, ROLE_MIXED);

    lookup.grant(kbRoot, SubjectType.TEAM, TEAM_HEGUIGUI, ROLE_MANAGER);

    Set<String> result =
        resolver.resolve(
            AclSubject.user(USER_ZHANGSAN, Set.of(TEAM_HEGUIGUI)),
            List.of(subFolder, kbRoot),
            null);

    assertThat(result).as("USER 直配存在，本类型交集为空也不回落 TEAM").isEmpty();
  }

  @Test
  @DisplayName("默认封闭：链上无任何 grant → ∅（最小权限）")
  void resolve_noGrant_empty() {
    ChainNode node = ChainNode.instance(ResourceType.KB_CATEGORY.name(), "90");
    Set<String> result =
        resolver.resolve(
            AclSubject.user(USER_ZHANGSAN, Set.of(TEAM_HEGUIGUI)), List.of(node), null);
    assertThat(result).isEmpty();
  }

  @Test
  @DisplayName("全租户拉黑：deny（根团队实例, USER:赵六）→ 任意链 ∅（链末端命中）")
  void resolve_denyAtRootTeamInstance_blacklist() {
    ChainNode node = ChainNode.instance(ResourceType.KB_CATEGORY.name(), "95");
    ChainNode scoped = ChainNode.scoped(TEAM_HEGUIGUI, ResourceType.KB_CATEGORY.name());
    ChainNode rootNode = ChainNode.instance(ResourceType.IAM_TEAM.name(), TEAM_ROOT);
    lookup.deny(rootNode, SubjectType.USER, USER_ZHAOLIU);
    lookup.grant(node, SubjectType.TEAM, TEAM_HEGUIGUI, ROLE_MANAGER);

    Set<String> result =
        resolver.resolve(
            AclSubject.user(USER_ZHAOLIU, Set.of(TEAM_HEGUIGUI)),
            List.of(node, scoped, rootNode),
            null);

    assertThat(result).as("链末端根团队实例命中 deny").isEmpty();
  }

  @Test
  @DisplayName("边界：空链 → ∅")
  void resolve_emptyChain_empty() {
    Set<String> result =
        resolver.resolve(AclSubject.user(USER_ZHANGSAN, Set.of()), List.of(), null);
    assertThat(result).isEmpty();
  }

  @Test
  @DisplayName("边界：单节点链（实例段继承，grant 命中）")
  void resolve_singleNodeChain() {
    ChainNode node = ChainNode.instance(ResourceType.KB_CATEGORY.name(), "96");
    lookup.grant(node, SubjectType.TEAM, TEAM_HEGUIGUI, ROLE_EDITOR);
    Set<String> result =
        resolver.resolve(AclSubject.user(USER_LISI, Set.of(TEAM_HEGUIGUI)), List.of(node), null);
    assertThat(result)
        .containsExactlyInAnyOrder(
            PermissionCode.KB_CATEGORY_READ.name(), PermissionCode.KB_CATEGORY_WRITE.name());
  }

  @Test
  @DisplayName("边界：role 码集含他类型 code 时只映本类型（KB_CATEGORY 链不返 IAM_USER_VIEW）")
  void resolve_roleWithOtherTypeCodes_onlyMapsOwnType() {
    ChainNode node = ChainNode.instance(ResourceType.KB_CATEGORY.name(), "97");
    lookup.roleCodes(
        ROLE_MIXED, Set.of(PermissionCode.KB_CATEGORY_READ, PermissionCode.IAM_USER_VIEW));
    lookup.grant(node, SubjectType.TEAM, TEAM_HEGUIGUI, ROLE_MIXED);

    Set<String> result =
        resolver.resolve(AclSubject.user(USER_LISI, Set.of(TEAM_HEGUIGUI)), List.of(node), null);

    assertThat(result)
        .as("只映 KB_CATEGORY 类型码，IAM_USER_VIEW 被过滤")
        .containsExactly(PermissionCode.KB_CATEGORY_READ.name());
  }

  @Test
  @DisplayName("范围段命中：scope=合规部 的锚点 grant 命中归属合规部的资源")
  void resolve_scopedGrantHits() {
    ChainNode instance = ChainNode.instance(ResourceType.KB_CATEGORY.name(), "98");
    ChainNode scoped = ChainNode.scoped(TEAM_HEGUIGUI, ResourceType.KB_CATEGORY.name());
    ChainNode rootNode = ChainNode.instance(ResourceType.IAM_TEAM.name(), TEAM_ROOT);
    lookup.grant(scoped, SubjectType.USER, USER_LISI, ROLE_EDITOR);

    Set<String> result =
        resolver.resolve(
            AclSubject.user(USER_LISI, Set.of()), List.of(instance, scoped, rootNode), null);

    assertThat(result)
        .containsExactlyInAnyOrder(
            PermissionCode.KB_CATEGORY_READ.name(), PermissionCode.KB_CATEGORY_WRITE.name());
  }

  @Test
  @DisplayName("范围段隔离：scope=合规部 的 grant 不命中归属研发部的资源（链不含该 scope 节点）")
  void resolve_scopedGrantIsolated() {

    ChainNode instance = ChainNode.instance(ResourceType.KB_CATEGORY.name(), "99");
    ChainNode yanfaScoped = ChainNode.scoped(TEAM_YANFA, ResourceType.KB_CATEGORY.name());
    ChainNode rootNode = ChainNode.instance(ResourceType.IAM_TEAM.name(), TEAM_ROOT);

    lookup.grant(
        ChainNode.scoped(TEAM_HEGUIGUI, ResourceType.KB_CATEGORY.name()),
        SubjectType.USER,
        USER_LISI,
        ROLE_MANAGER);

    Set<String> result =
        resolver.resolve(
            AclSubject.user(USER_LISI, Set.of()), List.of(instance, yanfaScoped, rootNode), null);

    assertThat(result).as("范围外资源不命中（隔离正确）").isEmpty();
  }

  @Test
  @DisplayName("多 TEAM 并集：无 USER 直配时取各 TEAM 交集结果的并集")
  void resolve_multipleTeams_union() {
    ChainNode node = ChainNode.instance(ResourceType.KB_CATEGORY.name(), "100");

    lookup.grant(node, SubjectType.TEAM, TEAM_HEGUIGUI, ROLE_READER);
    lookup.grant(node, SubjectType.TEAM, TEAM_YANFA, ROLE_EDITOR);

    Set<String> result =
        resolver.resolve(
            AclSubject.user(USER_LISI, Set.of(TEAM_HEGUIGUI, TEAM_YANFA)), List.of(node), null);

    assertThat(result)
        .containsExactlyInAnyOrder(
            PermissionCode.KB_CATEGORY_READ.name(), PermissionCode.KB_CATEGORY_WRITE.name());
  }

  @Test
  @DisplayName("CLIENT subject：teamIds 空，仅 CLIENT:clientId 参与")
  void resolve_clientSubject() {
    ChainNode node = ChainNode.instance(ResourceType.KB_CATEGORY.name(), "101");
    lookup.grant(node, SubjectType.CLIENT, CLIENT_M2M, ROLE_EDITOR);
    Set<String> result = resolver.resolve(AclSubject.client(CLIENT_M2M), List.of(node), null);
    assertThat(result)
        .containsExactlyInAnyOrder(
            PermissionCode.KB_CATEGORY_READ.name(), PermissionCode.KB_CATEGORY_WRITE.name());
  }

  @Test
  @DisplayName("resolveBatch：一批链合并去重后一次取条目（批量调用次数=1，非逐节点循环）")
  void resolveBatch_singleBatchLookup_noNPlusOne() {

    ChainNode kbRoot = ChainNode.instance(ResourceType.KB_CATEGORY.name(), KB_ROOT_ID);
    ChainNode rootNode = ChainNode.instance(ResourceType.IAM_TEAM.name(), TEAM_ROOT);
    ChainNode folder1 = ChainNode.instance(ResourceType.KB_CATEGORY.name(), "201");
    ChainNode folder2 = ChainNode.instance(ResourceType.KB_CATEGORY.name(), "202");
    ChainNode folder3 = ChainNode.instance(ResourceType.KB_CATEGORY.name(), "203");

    lookup.grant(kbRoot, SubjectType.TEAM, TEAM_HEGUIGUI, ROLE_READER);
    lookup.grant(folder1, SubjectType.TEAM, TEAM_HEGUIGUI, ROLE_EDITOR);
    lookup.grant(folder2, SubjectType.TEAM, TEAM_HEGUIGUI, ROLE_EDITOR);

    Map<Long, List<ChainNode>> chains = new HashMap<>();
    chains.put(201L, List.of(folder1, kbRoot, rootNode));
    chains.put(202L, List.of(folder2, kbRoot, rootNode));
    chains.put(203L, List.of(folder3, kbRoot, rootNode));

    Map<Long, Set<String>> result =
        resolver.resolveBatch(AclSubject.user(USER_LISI, Set.of(TEAM_HEGUIGUI)), chains, Map.of());

    assertThat(lookup.findEntriesByNodesCalls).as("一批链应一次取条目，非逐节点循环").isEqualTo(1);
    assertThat(lookup.findRoleCodesCalls).as("role 码集应批量一次取").isLessThanOrEqualTo(1);

    assertThat(result.get(201L)).containsExactly(PermissionCode.KB_CATEGORY_READ.name());
    assertThat(result.get(202L)).containsExactly(PermissionCode.KB_CATEGORY_READ.name());
    assertThat(result.get(203L)).containsExactly(PermissionCode.KB_CATEGORY_READ.name());
    assertThat(result).containsOnlyKeys(201L, 202L, 203L);
  }

  @Test
  @DisplayName("resolveBatch：owner 短路按资源独立判定（个人空间资源全权，他资源正常解析）")
  void resolveBatch_ownerShortcutPerResource() {
    ChainNode personalNode = ChainNode.instance(ResourceType.KB_CATEGORY.name(), "301");
    ChainNode teamNode = ChainNode.instance(ResourceType.KB_CATEGORY.name(), "302");
    ChainNode rootNode = ChainNode.instance(ResourceType.IAM_TEAM.name(), TEAM_ROOT);
    lookup.grant(teamNode, SubjectType.TEAM, TEAM_HEGUIGUI, ROLE_READER);

    Map<Long, List<ChainNode>> chains = new HashMap<>();
    chains.put(301L, List.of(personalNode, rootNode));
    chains.put(302L, List.of(teamNode, rootNode));
    Map<Long, String> owners = new HashMap<>();
    owners.put(301L, USER_ZHANGSAN);

    Map<Long, Set<String>> result =
        resolver.resolveBatch(
            AclSubject.user(USER_ZHANGSAN, Set.of(TEAM_HEGUIGUI)), chains, owners);

    assertThat(result.get(301L))
        .as("个人空间 owner 短路全权")
        .isEqualTo(
            PermissionCode.codesOf(ResourceType.KB_CATEGORY).stream()
                .map(Enum::name)
                .collect(java.util.stream.Collectors.toSet()));
    assertThat(result.get(302L))
        .as("团队库正常解析")
        .containsExactly(PermissionCode.KB_CATEGORY_READ.name());
  }

  private static final class StubLookup implements AclEntryLookup {
    private final Map<ChainNode, List<IamAclEntry>> entriesByNode = new HashMap<>();
    private final Map<String, Set<PermissionCode>> roleCodes = new HashMap<>();
    private final Set<String> superRoleIds = new HashSet<>();
    int findEntriesByNodesCalls = 0;
    int findRoleCodesCalls = 0;

    void grant(ChainNode node, SubjectType subjectType, String subjectId, String roleId) {
      IamAclEntry e = baseEntry(node, subjectType, subjectId);
      e.setRoleId(roleId);
      e.setIsDenied(Boolean.FALSE);
      entriesByNode.computeIfAbsent(node, k -> new ArrayList<>()).add(e);
    }

    void deny(ChainNode node, SubjectType subjectType, String subjectId) {
      IamAclEntry e = baseEntry(node, subjectType, subjectId);
      e.setRoleId(null);
      e.setIsDenied(Boolean.TRUE);
      entriesByNode.computeIfAbsent(node, k -> new ArrayList<>()).add(e);
    }

    private IamAclEntry baseEntry(ChainNode node, SubjectType subjectType, String subjectId) {
      IamAclEntry e = new IamAclEntry();
      e.setScopeResourceType(node.scopeResourceType());
      e.setScopeResourceId(node.scopeResourceId());
      e.setResourceType(ResourceType.fromString(node.resourceType()));
      e.setResourceId(node.resourceId());
      e.setSubjectType(subjectType);
      e.setSubjectId(subjectId);
      return e;
    }

    void roleCodes(String roleId, Set<PermissionCode> codes) {
      roleCodes.put(roleId, new HashSet<>(codes));
    }

    void markSuper(String roleId) {
      superRoleIds.add(roleId);
    }

    @Override
    public List<IamAclEntry> findEntriesByNodes(Collection<ChainNode> nodes) {
      findEntriesByNodesCalls++;
      List<IamAclEntry> result = new ArrayList<>();
      for (ChainNode node : nodes) {
        result.addAll(entriesByNode.getOrDefault(node, List.of()));
      }
      return result;
    }

    @Override
    public Map<String, Set<PermissionCode>> findRoleCodes(Collection<String> roleIds) {
      findRoleCodesCalls++;
      Map<String, Set<PermissionCode>> result = new HashMap<>();
      for (String roleId : roleIds) {
        result.put(roleId, roleCodes.getOrDefault(roleId, Set.of()));
      }
      return result;
    }

    @Override
    public Set<String> findSuperRoleIds(Collection<String> roleIds) {
      Set<String> result = new HashSet<>(superRoleIds);
      result.retainAll(roleIds);
      return result;
    }
  }
}
