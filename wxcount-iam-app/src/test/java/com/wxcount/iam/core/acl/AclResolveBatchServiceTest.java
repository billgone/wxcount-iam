/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.acl;

import com.wxcount.iam.core.entity.IamAclEntry;
import com.wxcount.iam.sdk.api.iam.AclSubject;
import com.wxcount.iam.sdk.api.iam.IamTeamChainApi;
import com.wxcount.iam.sdk.api.kb.KbCategoryAclViewApi.KbCategoryAclView;
import com.wxcount.iam.sdk.dto.iam.acl.VisibleCategoriesResponse;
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

class AclResolveBatchServiceTest {

  private static final String USER_ZHANGSAN = "101";
  private static final String USER_LISI = "102";
  private static final String USER_WANGER = "103";
  private static final String TEAM_HEGUIGUI = "201";
  private static final String TEAM_ROOT = "200";
  private static final String ROLE_READER = "401";
  private static final String ROLE_SUPER = "404";

  private StubSubjectEntryLookup subjectLookup;

  private StubEntryLookup entryLookup;

  private StubTeamChainApi teamChainApi;

  private AclResolveBatchService service;

  @BeforeEach
  void setUp() {
    subjectLookup = new StubSubjectEntryLookup();
    entryLookup = new StubEntryLookup();
    teamChainApi = new StubTeamChainApi();
    teamChainApi.rootTeamId = TEAM_ROOT;
    teamChainApi.teamPaths.put(TEAM_HEGUIGUI, TEAM_ROOT + "." + TEAM_HEGUIGUI);
    service = new AclResolveBatchService(subjectLookup, entryLookup, teamChainApi);
    entryLookup.roleCodes(ROLE_READER, Set.of(PermissionCode.KB_CATEGORY_READ));
    entryLookup.markSuper(ROLE_SUPER);
  }

  @Test
  @DisplayName("一把捞防 N+1：3 条链批量解析只调一次主体条目取数 + 一次 role 码集查询")
  void resolve_subjectEntriesFetchedOnce() {
    ChainNode catA = ChainNode.instance(ResourceType.KB_CATEGORY.name(), "11");
    ChainNode catB = ChainNode.instance(ResourceType.KB_CATEGORY.name(), "12");
    ChainNode catC = ChainNode.instance(ResourceType.KB_CATEGORY.name(), "13");
    ChainNode rootNode = ChainNode.instance(ResourceType.IAM_TEAM.name(), TEAM_ROOT);

    subjectLookup.grant(SubjectType.USER, USER_ZHANGSAN, catA, ROLE_READER);

    List<AclResolveBatchService.OwnedChain> checks =
        List.of(
            new AclResolveBatchService.OwnedChain(List.of(catA, rootNode), null),
            new AclResolveBatchService.OwnedChain(List.of(catB, rootNode), null),
            new AclResolveBatchService.OwnedChain(List.of(catC, rootNode), null));

    List<Set<String>> result =
        service.resolve(AclSubject.user(USER_ZHANGSAN, Set.of(TEAM_HEGUIGUI)), checks);

    assertThat(subjectLookup.findEntriesBySubjectsCalls)
        .as("3 条链只一把捞一次主体条目（非逐 check 查）")
        .isEqualTo(1);
    assertThat(entryLookup.findRoleCodesCalls).as("role 码集一次批量查").isEqualTo(1);

    assertThat(result).hasSize(3);
    assertThat(result.get(0)).containsExactly(PermissionCode.KB_CATEGORY_READ.name());
    assertThat(result.get(1)).isEmpty();
    assertThat(result.get(2)).isEmpty();
  }

  @Test
  @DisplayName("同序返回：结果列表与 checks 输入顺序一一对应（deny/无条目/TEAM 继承混排）")
  void resolve_sameOrderAsInput() {
    ChainNode catA = ChainNode.instance(ResourceType.KB_CATEGORY.name(), "21");
    ChainNode catB = ChainNode.instance(ResourceType.KB_CATEGORY.name(), "22");
    ChainNode catC = ChainNode.instance(ResourceType.KB_CATEGORY.name(), "23");
    ChainNode rootNode = ChainNode.instance(ResourceType.IAM_TEAM.name(), TEAM_ROOT);

    subjectLookup.grant(SubjectType.TEAM, TEAM_HEGUIGUI, catA, ROLE_READER);

    subjectLookup.deny(SubjectType.USER, USER_ZHANGSAN, catB);

    List<AclResolveBatchService.OwnedChain> checks =
        List.of(
            new AclResolveBatchService.OwnedChain(List.of(catC, rootNode), null),
            new AclResolveBatchService.OwnedChain(List.of(catA, rootNode), null),
            new AclResolveBatchService.OwnedChain(List.of(catB, rootNode), null));

    List<Set<String>> result =
        service.resolve(AclSubject.user(USER_ZHANGSAN, Set.of(TEAM_HEGUIGUI)), checks);

    assertThat(result).hasSize(3);
    assertThat(result.get(0)).as("catC 无条目 → ∅").isEmpty();
    assertThat(result.get(1))
        .as("catA TEAM grant → READ")
        .containsExactly(PermissionCode.KB_CATEGORY_READ.name());
    assertThat(result.get(2)).as("catB deny → ∅（黑名单短路）").isEmpty();
  }

  @Test
  @DisplayName("is_super 快照命中：主体条目含 is_super grant → 该类型全 code（引擎第 2 步特判）")
  void resolve_superRoleViaSubjectEntries() {
    ChainNode catA = ChainNode.instance(ResourceType.KB_CATEGORY.name(), "31");
    ChainNode rootNode = ChainNode.instance(ResourceType.IAM_TEAM.name(), TEAM_ROOT);

    subjectLookup.grant(SubjectType.USER, USER_ZHANGSAN, rootNode, ROLE_SUPER);

    List<Set<String>> result =
        service.resolve(
            AclSubject.user(USER_ZHANGSAN, Set.of()),
            List.of(new AclResolveBatchService.OwnedChain(List.of(catA, rootNode), null)));

    assertThat(result.get(0))
        .as("is_super 特判 → KB_CATEGORY 全 code")
        .isEqualTo(
            PermissionCode.codesOf(ResourceType.KB_CATEGORY).stream()
                .map(Enum::name)
                .collect(java.util.stream.Collectors.toSet()));
  }

  @Test
  @DisplayName("主体无任何条目：全部链默认封闭 ∅（一次空取数，不额外查询）")
  void resolve_noSubjectEntries_defaultClosed() {
    ChainNode catA = ChainNode.instance(ResourceType.KB_CATEGORY.name(), "41");
    ChainNode rootNode = ChainNode.instance(ResourceType.IAM_TEAM.name(), TEAM_ROOT);

    List<Set<String>> result =
        service.resolve(
            AclSubject.user(USER_ZHANGSAN, Set.of()),
            List.of(new AclResolveBatchService.OwnedChain(List.of(catA, rootNode), null)));

    assertThat(result.get(0)).isEmpty();
    assertThat(subjectLookup.findEntriesBySubjectsCalls).isEqualTo(1);
    assertThat(entryLookup.findRoleCodesCalls).as("无 grant 条目则不查 role 码集").isEqualTo(0);
  }

  @Test
  @DisplayName("可见集：视图 → 链构造（实例段 + 团队范围段 + 根团队末端）→ 逐视图判 READ，一把捞一次")
  void visibleCategories_viewChainBuiltAndFiltered() {

    subjectLookup.grant(
        SubjectType.TEAM,
        TEAM_HEGUIGUI,
        ChainNode.scoped(TEAM_HEGUIGUI, ResourceType.KB_CATEGORY.name()),
        ROLE_READER);
    List<KbCategoryAclView> views =
        List.of(
            new KbCategoryAclView(11L, "1.11", null, TEAM_HEGUIGUI, null),
            new KbCategoryAclView(12L, "1.11.12", null, TEAM_HEGUIGUI, null),
            new KbCategoryAclView(13L, "1.13", null, null, null));

    VisibleCategoriesResponse response =
        service.visibleCategories(AclSubject.user(USER_ZHANGSAN, Set.of(TEAM_HEGUIGUI)), views);

    assertThat(response.unfiltered()).isFalse();
    assertThat(response.visibleCategoryIds())
        .as("合规部锚点 read → kb1/folder1 可见（范围段沿团队祖先链构造）；无归属 kb2 默认封闭不可见")
        .containsExactlyInAnyOrder(11L, 12L);

    assertThat(subjectLookup.findEntriesBySubjectsCalls).isEqualTo(1);
    assertThat(entryLookup.findSuperRoleIdsCalls)
        .as("单份快照单次 is_super 角色查询（isSuper 预查折叠，M2-P4 Task 4）")
        .isEqualTo(1);
  }

  @Test
  @DisplayName("可见集：个人空间 owner 短路（视图 ownerUserId == subject → 可见，无需任何条目）")
  void visibleCategories_personalSpaceOwnerVisible() {
    List<KbCategoryAclView> views =
        List.of(new KbCategoryAclView(15L, "1.15", null, null, USER_ZHANGSAN));

    VisibleCategoriesResponse response =
        service.visibleCategories(AclSubject.user(USER_ZHANGSAN, Set.of()), views);

    assertThat(response.unfiltered()).isFalse();
    assertThat(response.visibleCategoryIds())
        .as("owner 短路（解析核心第 1 步）→ 个人空间可见，零条目")
        .containsExactly(15L);
  }

  @Test
  @DisplayName("可见集：is_super → unfiltered=true（服务端短路，视图不参与计算）")
  void visibleCategories_superShortCircuit_unfiltered() {
    subjectLookup.grant(
        SubjectType.USER,
        USER_ZHANGSAN,
        ChainNode.instance(ResourceType.IAM_TEAM.name(), TEAM_ROOT),
        ROLE_SUPER);
    List<KbCategoryAclView> views =
        List.of(new KbCategoryAclView(11L, "1.11", null, TEAM_HEGUIGUI, null));

    VisibleCategoriesResponse response =
        service.visibleCategories(AclSubject.user(USER_ZHANGSAN, Set.of()), views);

    assertThat(response.unfiltered()).as("根团队实例 is_super grant → 不过滤（不物化全量可见集）").isTrue();
    assertThat(response.visibleCategoryIds()).isEmpty();

    assertThat(subjectLookup.findEntriesBySubjectsCalls)
        .as("isSuper 预查与逐视图解析共用同一份主体维快照（不二次取数）")
        .isEqualTo(1);
  }

  @Test
  @DisplayName("可见集：空视图（租户尚无 category）→ 空可见集（非 unfiltered）")
  void visibleCategories_emptyViews_emptySet() {
    VisibleCategoriesResponse response =
        service.visibleCategories(AclSubject.user(USER_ZHANGSAN, Set.of()), List.of());

    assertThat(response.unfiltered()).isFalse();
    assertThat(response.visibleCategoryIds()).isEmpty();
  }

  @Test
  @DisplayName("findSuperUserIds：USER 本人在根团队实例持 is_super grant → 命中该用户")
  void findSuperUserIds_userSelfSuperHit() {
    ChainNode rootNode = ChainNode.instance(ResourceType.IAM_TEAM.name(), TEAM_ROOT);
    subjectLookup.grant(SubjectType.USER, USER_ZHANGSAN, rootNode, ROLE_SUPER);

    Set<String> result =
        service.findSuperUserIds(
            Map.of(USER_ZHANGSAN, Set.of(TEAM_HEGUIGUI), USER_LISI, Set.of(TEAM_HEGUIGUI)));

    assertThat(result)
        .as("张三本人持 is_super grant → isAdmin=true；李四无任何 grant → false")
        .containsExactlyInAnyOrder(USER_ZHANGSAN);
  }

  @Test
  @DisplayName("findSuperUserIds：本人所属 TEAM 在根团队实例持 is_super grant → 命中（TEAM 传递）")
  void findSuperUserIds_teamMediatedSuperHit() {
    ChainNode rootNode = ChainNode.instance(ResourceType.IAM_TEAM.name(), TEAM_ROOT);
    subjectLookup.grant(SubjectType.TEAM, TEAM_HEGUIGUI, rootNode, ROLE_SUPER);

    Set<String> result = service.findSuperUserIds(Map.of(USER_ZHANGSAN, Set.of(TEAM_HEGUIGUI)));

    assertThat(result)
        .as("合规部整体持 is_super → 其成员张三 isAdmin=true（与 isSuper 的 subject 命中口径同源）")
        .containsExactlyInAnyOrder(USER_ZHANGSAN);
  }

  @Test
  @DisplayName("findSuperUserIds：TEAM grant 只命中该团队成员，不波及其他用户")
  void findSuperUserIds_teamGrantScopedToMembers() {
    ChainNode rootNode = ChainNode.instance(ResourceType.IAM_TEAM.name(), TEAM_ROOT);
    subjectLookup.grant(SubjectType.TEAM, TEAM_HEGUIGUI, rootNode, ROLE_SUPER);

    Set<String> result =
        service.findSuperUserIds(
            Map.of(USER_ZHANGSAN, Set.of(TEAM_HEGUIGUI), USER_LISI, Set.of(TEAM_ROOT)));

    assertThat(result).as("李四不在合规部 → 不受合规部 grant 影响").containsExactlyInAnyOrder(USER_ZHANGSAN);
  }

  @Test
  @DisplayName("findSuperUserIds：根团队实例 deny 行不计（黑名单不产生 is_super）")
  void findSuperUserIds_denyRowNotCounted() {
    ChainNode rootNode = ChainNode.instance(ResourceType.IAM_TEAM.name(), TEAM_ROOT);
    subjectLookup.deny(SubjectType.USER, USER_ZHANGSAN, rootNode);

    Set<String> result = service.findSuperUserIds(Map.of(USER_ZHANGSAN, Set.of(TEAM_HEGUIGUI)));

    assertThat(result).as("deny 行 role_id 恒 NULL → 无 grant 可判").isEmpty();
  }

  @Test
  @DisplayName("findSuperUserIds：根团队实例持普通 role（非 is_super）→ 不命中")
  void findSuperUserIds_nonSuperRoleNotCounted() {
    ChainNode rootNode = ChainNode.instance(ResourceType.IAM_TEAM.name(), TEAM_ROOT);
    subjectLookup.grant(SubjectType.USER, USER_ZHANGSAN, rootNode, ROLE_READER);

    Set<String> result = service.findSuperUserIds(Map.of(USER_ZHANGSAN, Set.of()));

    assertThat(result).as("普通 role grant 不是 is_super → isAdmin=false").isEmpty();
  }

  @Test
  @DisplayName("findSuperUserIds：非根团队节点的 is_super grant 不参与（口径只认根团队实例节点）")
  void findSuperUserIds_nonRootNodeNotCounted() {
    subjectLookup.grant(
        SubjectType.USER,
        USER_ZHANGSAN,
        ChainNode.instance(ResourceType.KB_CATEGORY.name(), "11"),
        ROLE_SUPER);

    Set<String> result = service.findSuperUserIds(Map.of(USER_ZHANGSAN, Set.of()));

    assertThat(result).as("is_super 只在根团队实例节点统一挂点判定（与 isSuper 同维度），KB_CATEGORY 节点不算").isEmpty();
  }

  @Test
  @DisplayName("findSuperUserIds：空入参 → 零查询（短路）")
  void findSuperUserIds_emptyInput_noQuery() {
    Set<String> result = service.findSuperUserIds(Map.of());

    assertThat(result).isEmpty();
    assertThat(subjectLookup.findEntriesByUsersAndTeamsCalls).as("空页不查条目").isZero();
    assertThat(entryLookup.findSuperRoleIdsCalls).as("空页不查 is_super 角色").isZero();
  }

  @Test
  @DisplayName("findSuperUserIds：一批用户只一次批量取数 + 一次 is_super 角色查询（防逐用户 N+1）")
  void findSuperUserIds_batchFetchedOnce() {
    ChainNode rootNode = ChainNode.instance(ResourceType.IAM_TEAM.name(), TEAM_ROOT);
    subjectLookup.grant(SubjectType.USER, USER_ZHANGSAN, rootNode, ROLE_SUPER);

    Set<String> result =
        service.findSuperUserIds(
            Map.of(
                USER_ZHANGSAN, Set.of(TEAM_HEGUIGUI),
                USER_LISI, Set.of(TEAM_HEGUIGUI),
                USER_WANGER, Set.of()));

    assertThat(result).containsExactlyInAnyOrder(USER_ZHANGSAN);
    assertThat(subjectLookup.findEntriesByUsersAndTeamsCalls)
        .as("一批用户（含各自团队）只一把捞一次主体条目")
        .isEqualTo(1);
    assertThat(entryLookup.findSuperRoleIdsCalls).as("is_super 角色一次批量查").isEqualTo(1);
  }

  private static final class StubSubjectEntryLookup implements AclSubjectEntryLookup {
    private final List<IamAclEntry> entries = new ArrayList<>();
    int findEntriesBySubjectsCalls = 0;
    int findEntriesByUsersAndTeamsCalls = 0;

    void grant(SubjectType subjectType, String subjectId, ChainNode node, String roleId) {
      IamAclEntry e = baseEntry(subjectType, subjectId, node);
      e.setRoleId(roleId);
      e.setIsDenied(Boolean.FALSE);
      entries.add(e);
    }

    void deny(SubjectType subjectType, String subjectId, ChainNode node) {
      IamAclEntry e = baseEntry(subjectType, subjectId, node);
      e.setRoleId(null);
      e.setIsDenied(Boolean.TRUE);
      entries.add(e);
    }

    private IamAclEntry baseEntry(SubjectType subjectType, String subjectId, ChainNode node) {
      IamAclEntry e = new IamAclEntry();
      e.setScopeResourceType(node.scopeResourceType());
      e.setScopeResourceId(node.scopeResourceId());
      e.setResourceType(ResourceType.fromString(node.resourceType()));
      e.setResourceId(node.resourceId());
      e.setSubjectType(subjectType);
      e.setSubjectId(subjectId);
      return e;
    }

    @Override
    public List<IamAclEntry> findEntriesBySubjects(String userId, Set<String> teamIds) {
      findEntriesBySubjectsCalls++;

      List<IamAclEntry> result = new ArrayList<>();
      for (IamAclEntry e : entries) {
        if (hitsSubject(e, List.of(userId), teamIds)) {
          result.add(e);
        }
      }
      return result;
    }

    @Override
    public List<IamAclEntry> findEntriesByUsersAndTeams(
        Collection<String> userIds, Set<String> teamIds) {
      findEntriesByUsersAndTeamsCalls++;
      List<IamAclEntry> result = new ArrayList<>();
      for (IamAclEntry e : entries) {
        if (hitsSubject(e, userIds, teamIds)) {
          result.add(e);
        }
      }
      return result;
    }

    private static boolean hitsSubject(
        IamAclEntry e, Collection<String> userIds, Set<String> teamIds) {
      return (e.getSubjectType() == SubjectType.USER && userIds.contains(e.getSubjectId()))
          || (e.getSubjectType() == SubjectType.TEAM && teamIds.contains(e.getSubjectId()));
    }
  }

  private static final class StubEntryLookup implements AclEntryLookup {
    private final Map<String, Set<PermissionCode>> roleCodes = new HashMap<>();
    private final Set<String> superRoleIds = new HashSet<>();
    int findRoleCodesCalls = 0;
    int findSuperRoleIdsCalls = 0;

    void roleCodes(String roleId, Set<PermissionCode> codes) {
      roleCodes.put(roleId, new HashSet<>(codes));
    }

    void markSuper(String roleId) {
      superRoleIds.add(roleId);
    }

    @Override
    public List<IamAclEntry> findEntriesByNodes(Collection<ChainNode> nodes) {
      throw new UnsupportedOperationException(
          "batch resolution path does not fetch entries by node (fetches subject dimension in one sweep)");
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
      findSuperRoleIdsCalls++;
      Set<String> result = new HashSet<>(superRoleIds);
      result.retainAll(roleIds);
      return result;
    }
  }

  private static final class StubTeamChainApi implements IamTeamChainApi {
    private final Map<String, String> teamPaths = new HashMap<>();
    String rootTeamId;

    @Override
    public List<String> getAncestorTeamIds(String teamId) {

      String path = teamPaths.get(teamId);
      if (path == null) {
        return List.of();
      }
      List<String> result = new ArrayList<>();
      String[] labels = path.split("\\.");
      for (int i = labels.length; i >= 1; i--) {
        result.add(labels[i - 1]);
      }
      return result;
    }

    @Override
    public String getRootTeamId() {
      return rootTeamId;
    }
  }
}
