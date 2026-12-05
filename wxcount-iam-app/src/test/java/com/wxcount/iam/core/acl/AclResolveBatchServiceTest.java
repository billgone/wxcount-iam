/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.acl;

import com.wxcount.common.exception.NotFoundException;
import com.wxcount.iam.core.entity.IamAclEntry;
import com.wxcount.iam.sdk.api.iam.AclSubject;
import com.wxcount.iam.sdk.api.iam.IamTeamChainApi;
import com.wxcount.iam.sdk.api.kb.KbCategoryAclViewApi.KbCategoryAclView;
import com.wxcount.iam.sdk.dto.iam.acl.VisibleCategoriesResponse;
import com.wxcount.iam.sdk.enums.ChainNode;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AclResolveBatchServiceTest {

  private static final String USER_ZHANGSAN = "101";
  private static final String USER_LISI = "102";
  private static final String USER_WANGER = "103";
  private static final String USER_ZHAOLIU = "104";
  private static final String TEAM_HEGUIGUI = "201";
  private static final String TEAM_ROOT = "200";
  private static final String ROLE_READER = "401";
  private static final String ROLE_SUPER = "404";
  private static final String ROLE_TEAMVIEWER = "402";
  private static final String ROLE_DIRECT = "403";
  private static final String ROLE_TEAMOPS = "405";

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

    teamChainApi.teamPaths.put(TEAM_ROOT, TEAM_ROOT);
    teamChainApi.teamPaths.put(TEAM_HEGUIGUI, TEAM_ROOT + "." + TEAM_HEGUIGUI);
    service = new AclResolveBatchService(subjectLookup, entryLookup, teamChainApi);
    entryLookup.roleCodes(ROLE_READER, Set.of(PermissionCode.KB_CATEGORY_READ));
    entryLookup.markSuper(ROLE_SUPER);

    ((ch.qos.logback.classic.Logger)
            org.slf4j.LoggerFactory.getLogger(AclResolveBatchService.class))
        .setLevel(ch.qos.logback.classic.Level.DEBUG);
  }

  @AfterEach
  void restoreLogLevel() {
    ((ch.qos.logback.classic.Logger)
            org.slf4j.LoggerFactory.getLogger(AclResolveBatchService.class))
        .setLevel(null);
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

  private static AclResolveBatchService.DirectorySubject heguiguiMember() {
    return new AclResolveBatchService.DirectorySubject(Set.of(TEAM_HEGUIGUI), TEAM_HEGUIGUI);
  }

  private static AclResolveBatchService.DirectorySubject rootMember(Set<String> teamIds) {
    return new AclResolveBatchService.DirectorySubject(teamIds, TEAM_ROOT);
  }

  @Test
  @DisplayName("isAdmin：USER 本人在根团队实例持 is_super grant → 命中该用户")
  void directoryAcl_userSelfSuperHit() {
    ChainNode rootNode = ChainNode.instance(ResourceType.IAM_TEAM.name(), TEAM_ROOT);
    subjectLookup.grant(SubjectType.USER, USER_ZHANGSAN, rootNode, ROLE_SUPER);

    AclResolveBatchService.DirectoryAcl result =
        service.findDirectoryAcl(
            Map.of(USER_ZHANGSAN, heguiguiMember(), USER_LISI, heguiguiMember()));

    assertThat(result.superUserIds())
        .as("张三本人持 is_super grant → isAdmin=true；李四无任何 grant → false")
        .containsExactlyInAnyOrder(USER_ZHANGSAN);
  }

  @Test
  @DisplayName("isAdmin：本人所属 TEAM 在根团队实例持 is_super grant → 命中（TEAM 传递）")
  void directoryAcl_teamMediatedSuperHit() {
    ChainNode rootNode = ChainNode.instance(ResourceType.IAM_TEAM.name(), TEAM_ROOT);
    subjectLookup.grant(SubjectType.TEAM, TEAM_HEGUIGUI, rootNode, ROLE_SUPER);

    AclResolveBatchService.DirectoryAcl result =
        service.findDirectoryAcl(Map.of(USER_ZHANGSAN, heguiguiMember()));

    assertThat(result.superUserIds())
        .as("合规部整体持 is_super → 其成员张三 isAdmin=true")
        .containsExactlyInAnyOrder(USER_ZHANGSAN);
  }

  @Test
  @DisplayName("isAdmin：TEAM grant 只命中该团队成员，不波及其他用户")
  void directoryAcl_teamGrantScopedToMembers() {
    ChainNode rootNode = ChainNode.instance(ResourceType.IAM_TEAM.name(), TEAM_ROOT);
    subjectLookup.grant(SubjectType.TEAM, TEAM_HEGUIGUI, rootNode, ROLE_SUPER);

    AclResolveBatchService.DirectoryAcl result =
        service.findDirectoryAcl(
            Map.of(USER_ZHANGSAN, heguiguiMember(), USER_LISI, rootMember(Set.of(TEAM_ROOT))));

    assertThat(result.superUserIds())
        .as("李四不在合规部 → 不受合规部 grant 影响")
        .containsExactlyInAnyOrder(USER_ZHANGSAN);
  }

  @Test
  @DisplayName("isAdmin：根团队实例 deny 行不计（黑名单不产生 is_super）")
  void directoryAcl_denyRowNotCounted() {
    ChainNode rootNode = ChainNode.instance(ResourceType.IAM_TEAM.name(), TEAM_ROOT);
    subjectLookup.deny(SubjectType.USER, USER_ZHANGSAN, rootNode);

    AclResolveBatchService.DirectoryAcl result =
        service.findDirectoryAcl(Map.of(USER_ZHANGSAN, heguiguiMember()));

    assertThat(result.superUserIds()).as("deny 行 role_id 恒 NULL → 无 grant 可判").isEmpty();
  }

  @Test
  @DisplayName("isAdmin：根团队实例持普通 role（非 is_super）→ 不命中")
  void directoryAcl_nonSuperRoleNotCounted() {
    ChainNode rootNode = ChainNode.instance(ResourceType.IAM_TEAM.name(), TEAM_ROOT);
    subjectLookup.grant(SubjectType.USER, USER_ZHANGSAN, rootNode, ROLE_READER);

    AclResolveBatchService.DirectoryAcl result =
        service.findDirectoryAcl(Map.of(USER_ZHANGSAN, rootMember(Set.of())));

    assertThat(result.superUserIds()).as("普通 role grant 不是 is_super → isAdmin=false").isEmpty();
  }

  @Test
  @DisplayName("isAdmin：非根团队节点的 is_super grant 不算 isAdmin（只认根团队实例节点）")
  void directoryAcl_nonRootNodeNotCounted() {
    subjectLookup.grant(
        SubjectType.USER,
        USER_ZHANGSAN,
        ChainNode.instance(ResourceType.KB_CATEGORY.name(), "11"),
        ROLE_SUPER);

    AclResolveBatchService.DirectoryAcl result =
        service.findDirectoryAcl(Map.of(USER_ZHANGSAN, rootMember(Set.of())));

    assertThat(result.superUserIds()).as("is_super 只在根团队实例节点统一挂点判定，KB_CATEGORY 节点不算").isEmpty();
  }

  @Test
  @DisplayName("空入参 → 零查询（isAdmin 与有效权限码都为空）")
  void directoryAcl_emptyInput_noQuery() {
    AclResolveBatchService.DirectoryAcl result = service.findDirectoryAcl(Map.of());

    assertThat(result.superUserIds()).isEmpty();
    assertThat(result.codesByUserId()).isEmpty();
    assertThat(subjectLookup.findEntriesByUsersAndTeamsCalls).as("空批不查条目").isZero();
    assertThat(entryLookup.findSuperRoleIdsCalls).as("空批不查 is_super 角色").isZero();
    assertThat(teamChainApi.ancestorCalls).as("空批不查祖先链").isEmpty();
  }

  @Test
  @DisplayName("① 根团队实例持 is_super 授权 → 直接全量 23 码，不逐类解析、不取祖先链（与 myPermissions 第 ① 步一致）")
  void directoryAcl_superUserGetsAllCodesWithoutResolvingChains() {
    ChainNode rootNode = ChainNode.instance(ResourceType.IAM_TEAM.name(), TEAM_ROOT);
    subjectLookup.grant(SubjectType.TEAM, TEAM_HEGUIGUI, rootNode, ROLE_SUPER);

    AclResolveBatchService.DirectoryAcl result =
        service.findDirectoryAcl(Map.of(USER_ZHANGSAN, heguiguiMember()));

    assertThat(result.codesByUserId().get(USER_ZHANGSAN))
        .as("is_super → 全量权限码")
        .isEqualTo(EnumSet.allOf(PermissionCode.class));
    assertThat(teamChainApi.ancestorCalls)
        .as("超管走 ① 短路，不取主团队祖先链（否则每次目录请求逐类命中解析核心的 is_super INFO 日志）")
        .isEmpty();
  }

  @Test
  @DisplayName("① 超管用户的主团队查不到祖先链 → 仍得全量、不报错（token 侧第 ① 步短路后同样不碰主团队）")
  void directoryAcl_superUserWithUnresolvablePrimaryTeamStillGetsAllCodes() {
    ChainNode rootNode = ChainNode.instance(ResourceType.IAM_TEAM.name(), TEAM_ROOT);
    subjectLookup.grant(SubjectType.USER, USER_ZHANGSAN, rootNode, ROLE_SUPER);

    AclResolveBatchService.DirectoryAcl result =
        service.findDirectoryAcl(
            Map.of(USER_ZHANGSAN, new AclResolveBatchService.DirectorySubject(Set.of(), "777")));

    assertThat(result.codesByUserId().get(USER_ZHANGSAN))
        .isEqualTo(EnumSet.allOf(PermissionCode.class));
  }

  @Test
  @DisplayName("② 主团队自身锚点上的 TEAM 授权 → 成员得该 role 的码；非成员不受影响")
  void directoryAcl_primaryTeamAnchorChain() {
    entryLookup.roleCodes(ROLE_TEAMVIEWER, Set.of(PermissionCode.IAM_USER_VIEW));
    subjectLookup.grant(
        SubjectType.TEAM,
        TEAM_HEGUIGUI,
        ChainNode.scoped(TEAM_HEGUIGUI, ResourceType.IAM_USER.name()),
        ROLE_TEAMVIEWER);

    AclResolveBatchService.DirectoryAcl result =
        service.findDirectoryAcl(
            Map.of(USER_ZHANGSAN, heguiguiMember(), USER_WANGER, rootMember(Set.of())));

    assertThat(result.codesByUserId().get(USER_ZHANGSAN))
        .as("② 链上命中合规部锚点 → 该 role 的 iam_user 码")
        .isEqualTo(EnumSet.of(PermissionCode.IAM_USER_VIEW));
    assertThat(result.codesByUserId().get(USER_WANGER)).as("不属该团队 → 空").isEmpty();
  }

  @Test
  @DisplayName("② 祖先团队（根团队）锚点上的 TEAM 授权 → 子团队成员经祖先链命中")
  void directoryAcl_ancestorTeamAnchorChain() {
    entryLookup.roleCodes(ROLE_READER, Set.of(PermissionCode.KB_CATEGORY_READ));
    subjectLookup.grant(
        SubjectType.TEAM,
        TEAM_HEGUIGUI,
        ChainNode.scoped(TEAM_ROOT, ResourceType.KB_CATEGORY.name()),
        ROLE_READER);

    AclResolveBatchService.DirectoryAcl result =
        service.findDirectoryAcl(
            Map.of(USER_ZHANGSAN, heguiguiMember(), USER_WANGER, rootMember(Set.of())));

    assertThat(result.codesByUserId().get(USER_ZHANGSAN))
        .as("张三的链 = 合规部锚点 → 根团队锚点 → 根团队实例，命中根团队锚点上的团队授权")
        .isEqualTo(EnumSet.of(PermissionCode.KB_CATEGORY_READ));
    assertThat(result.codesByUserId().get(USER_WANGER)).as("王二不在合规部 → 空").isEmpty();
  }

  @Test
  @DisplayName("③ 跨部门直配锚点（scope 团队不在主团队祖先链上）→ 只有直配展开能取到")
  void directoryAcl_directAnchorOutsidePrimaryChain() {
    entryLookup.roleCodes(ROLE_DIRECT, Set.of(PermissionCode.SYS_CONFIG_VIEW));
    subjectLookup.grant(
        SubjectType.USER,
        USER_ZHANGSAN,
        ChainNode.scoped("999", ResourceType.SYS_CONFIG.name()),
        ROLE_DIRECT);

    AclResolveBatchService.DirectoryAcl result =
        service.findDirectoryAcl(Map.of(USER_ZHANGSAN, heguiguiMember()));

    assertThat(result.codesByUserId().get(USER_ZHANGSAN))
        .as("③ 直配锚点展开 → role 码并入")
        .isEqualTo(EnumSet.of(PermissionCode.SYS_CONFIG_VIEW));
  }

  @Test
  @DisplayName("黑名单：本人在链上某节点被 deny → 该链解析为空；同批未被 deny 的人照常得码")
  void directoryAcl_blacklistShortCircuitsChain() {

    ChainNode rootNode = ChainNode.instance(ResourceType.IAM_TEAM.name(), TEAM_ROOT);
    entryLookup.roleCodes(
        ROLE_TEAMOPS, Set.of(PermissionCode.IAM_TEAM_VIEW, PermissionCode.IAM_TEAM_MANAGE));
    subjectLookup.grant(SubjectType.USER, USER_ZHANGSAN, rootNode, ROLE_TEAMOPS);
    subjectLookup.grant(SubjectType.USER, USER_LISI, rootNode, ROLE_TEAMOPS);
    subjectLookup.deny(
        SubjectType.USER, USER_ZHANGSAN, ChainNode.scoped(TEAM_ROOT, ResourceType.IAM_TEAM.name()));

    AclResolveBatchService.DirectoryAcl result =
        service.findDirectoryAcl(
            Map.of(USER_ZHANGSAN, rootMember(Set.of()), USER_LISI, rootMember(Set.of())));

    assertThat(result.codesByUserId().get(USER_ZHANGSAN))
        .as("张三：IAM_TEAM 链上有本人 deny → 整条链为空（解析第 4 步先于白名单）")
        .isEmpty();
    assertThat(result.codesByUserId().get(USER_LISI))
        .as("李四未被 deny → 得到根团队实例授权的 iam_team 码")
        .isEqualTo(EnumSet.of(PermissionCode.IAM_TEAM_VIEW, PermissionCode.IAM_TEAM_MANAGE));
  }

  @Test
  @DisplayName("同一条链上本人多条授权 → 取交集（解析第 5 步）：一条含 VIEW+MANAGE、一条只含 VIEW → 只剩 VIEW")
  void directoryAcl_grantsOnDifferentChainNodesIntersect() {
    entryLookup.roleCodes(
        ROLE_TEAMOPS, Set.of(PermissionCode.IAM_TEAM_VIEW, PermissionCode.IAM_TEAM_MANAGE));
    entryLookup.roleCodes(ROLE_TEAMVIEWER, Set.of(PermissionCode.IAM_TEAM_VIEW));

    subjectLookup.grant(
        SubjectType.USER,
        USER_ZHANGSAN,
        ChainNode.instance(ResourceType.IAM_TEAM.name(), TEAM_ROOT),
        ROLE_TEAMOPS);
    subjectLookup.grant(
        SubjectType.USER,
        USER_ZHANGSAN,
        ChainNode.scoped(TEAM_ROOT, ResourceType.IAM_TEAM.name()),
        ROLE_TEAMVIEWER);

    AclResolveBatchService.DirectoryAcl result =
        service.findDirectoryAcl(Map.of(USER_ZHANGSAN, rootMember(Set.of())));

    assertThat(result.codesByUserId().get(USER_ZHANGSAN))
        .as("两条授权沿链取交集 → 只剩两条都含的 IAM_TEAM_VIEW")
        .isEqualTo(EnumSet.of(PermissionCode.IAM_TEAM_VIEW));
  }

  @Test
  @DisplayName(
      "本人 deny + 所属 TEAM 在同一锚点上有授权 → 仍得该码。这是 token 侧算法（myPermissions 第 ③ 步）的既有行为，"
          + "本用例只钉住「批量与单用户算法结果一致」，不代表该行为应该如此")
  void directoryAcl_personalDenyDoesNotNeutralizeTeamAnchor_sameAsSingleUserAlgorithm() {
    entryLookup.roleCodes(ROLE_TEAMVIEWER, Set.of(PermissionCode.IAM_USER_VIEW));
    subjectLookup.grant(
        SubjectType.TEAM,
        TEAM_HEGUIGUI,
        ChainNode.scoped(TEAM_HEGUIGUI, ResourceType.IAM_USER.name()),
        ROLE_TEAMVIEWER);
    subjectLookup.deny(
        SubjectType.USER,
        USER_ZHANGSAN,
        ChainNode.scoped(TEAM_HEGUIGUI, ResourceType.IAM_USER.name()));

    AclResolveBatchService.DirectoryAcl result =
        service.findDirectoryAcl(
            Map.of(USER_ZHANGSAN, heguiguiMember(), USER_LISI, heguiguiMember()));

    assertThat(result.codesByUserId().get(USER_ZHANGSAN))
        .as("张三 ② 链被黑名单短路为空，但 ③ 按所属 TEAM 独立展开锚点授权 → 仍含该码（与单用户算法同结果）")
        .isEqualTo(EnumSet.of(PermissionCode.IAM_USER_VIEW));
    assertThat(result.codesByUserId().get(USER_LISI))
        .as("李四 ② TEAM 并集 + ③ 展开")
        .isEqualTo(EnumSet.of(PermissionCode.IAM_USER_VIEW));
  }

  @Test
  @DisplayName("is_super 角色挂在非根节点 → isAdmin=false，但该节点所在的那一类链解析出该类全部码")
  void directoryAcl_superRoleOnNonRootNodeGivesThatTypeOnly() {
    subjectLookup.grant(
        SubjectType.TEAM,
        TEAM_HEGUIGUI,
        ChainNode.scoped(TEAM_HEGUIGUI, ResourceType.IAM_USER.name()),
        ROLE_SUPER);

    AclResolveBatchService.DirectoryAcl result =
        service.findDirectoryAcl(Map.of(USER_ZHANGSAN, heguiguiMember()));

    assertThat(result.superUserIds()).as("根团队实例节点上没有 is_super 授权 → isAdmin=false").isEmpty();
    assertThat(result.codesByUserId().get(USER_ZHANGSAN))
        .as("合规部锚点只在 IAM_USER 链上 → 只有 iam_user 这一类是全码")
        .isEqualTo(PermissionCode.codesOf(ResourceType.IAM_USER));
  }

  @Test
  @DisplayName("一批用户（超管 + 普通混合）：条目、角色码集、is_super 角色各取一次；祖先链按不同主团队各取一次且超管不取")
  void directoryAcl_batchFetchedOnce() {
    entryLookup.roleCodes(ROLE_TEAMVIEWER, Set.of(PermissionCode.IAM_USER_VIEW));
    subjectLookup.grant(
        SubjectType.TEAM,
        TEAM_HEGUIGUI,
        ChainNode.scoped(TEAM_HEGUIGUI, ResourceType.IAM_USER.name()),
        ROLE_TEAMVIEWER);
    subjectLookup.grant(
        SubjectType.USER,
        USER_ZHAOLIU,
        ChainNode.instance(ResourceType.IAM_TEAM.name(), TEAM_ROOT),
        ROLE_SUPER);

    AclResolveBatchService.DirectoryAcl result =
        service.findDirectoryAcl(
            Map.of(
                USER_ZHANGSAN, heguiguiMember(),
                USER_LISI, heguiguiMember(),
                USER_WANGER, rootMember(Set.of()),
                USER_ZHAOLIU, rootMember(Set.of())));

    assertThat(result.superUserIds()).containsExactlyInAnyOrder(USER_ZHAOLIU);
    assertThat(result.codesByUserId().get(USER_ZHAOLIU))
        .isEqualTo(EnumSet.allOf(PermissionCode.class));
    assertThat(result.codesByUserId().get(USER_LISI))
        .isEqualTo(EnumSet.of(PermissionCode.IAM_USER_VIEW));
    assertThat(result.codesByUserId().get(USER_WANGER)).isEmpty();
    assertThat(subjectLookup.findEntriesByUsersAndTeamsCalls)
        .as("一批用户（含各自团队）只取一次主体条目——isAdmin 与 roles 共用这一次")
        .isEqualTo(1);
    assertThat(entryLookup.findSuperRoleIdsCalls).as("is_super 角色只查一次").isEqualTo(1);
    assertThat(entryLookup.findRoleCodesCalls).as("角色码集只经一次 findRoleCodes 调用取得").isEqualTo(1);
    assertThat(teamChainApi.ancestorCalls)
        .as("祖先链：合规部一次、根团队一次；超管赵六（主团队根团队）不取，所以根团队那一次来自王二")
        .containsExactlyInAnyOrder(TEAM_HEGUIGUI, TEAM_ROOT);
  }

  @Test
  @DisplayName("全批没有任何授权行（只有 deny / 无条目）→ isAdmin 与有效权限码全空，不查角色；非超管用户仍取祖先链")
  void directoryAcl_noGrants_allEmpty() {
    subjectLookup.deny(
        SubjectType.USER,
        USER_ZHANGSAN,
        ChainNode.scoped(TEAM_HEGUIGUI, ResourceType.IAM_USER.name()));

    AclResolveBatchService.DirectoryAcl result =
        service.findDirectoryAcl(
            Map.of(USER_ZHANGSAN, heguiguiMember(), USER_LISI, heguiguiMember()));

    assertThat(result.superUserIds()).isEmpty();
    assertThat(result.codesByUserId().get(USER_ZHANGSAN)).isEmpty();
    assertThat(result.codesByUserId().get(USER_LISI)).isEmpty();
    assertThat(entryLookup.findRoleCodesCalls).as("无授权行则不查角色码集").isZero();
    assertThat(entryLookup.findSuperRoleIdsCalls).as("无授权行则不查 is_super 角色").isZero();
    assertThat(teamChainApi.ancestorCalls)
        .as("单用户算法里非超管用户一定会构链（主团队异常必 404）——批量同样取祖先链，行为不随同批有无授权而变")
        .containsExactly(TEAM_HEGUIGUI);
  }

  @Test
  @DisplayName("非超管用户的主团队查不到祖先链 → 404，整批失败（与单用户构链时的 404 同语义，不返回空值）")
  void directoryAcl_primaryTeamWithoutAncestorsFailsWholeBatch() {
    subjectLookup.grant(
        SubjectType.USER,
        USER_ZHANGSAN,
        ChainNode.scoped("999", ResourceType.SYS_CONFIG.name()),
        ROLE_DIRECT);

    assertThatThrownBy(
            () ->
                service.findDirectoryAcl(
                    Map.of(
                        USER_ZHANGSAN,
                        heguiguiMember(),
                        USER_WANGER,
                        new AclResolveBatchService.DirectorySubject(Set.of(), "777"))))
        .isInstanceOf(NotFoundException.class)
        .hasMessageContaining("777");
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

    final List<String> ancestorCalls = new ArrayList<>();

    @Override
    public List<String> getAncestorTeamIds(String teamId) {
      ancestorCalls.add(teamId);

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
