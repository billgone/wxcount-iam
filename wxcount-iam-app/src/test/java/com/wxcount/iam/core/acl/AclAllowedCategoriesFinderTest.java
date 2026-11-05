/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.acl;

import com.wxcount.framework.tenant.TenantContext;
import com.wxcount.iam.core.entity.IamAclEntry;
import com.wxcount.iam.sdk.api.iam.AclSubject;
import com.wxcount.iam.sdk.api.iam.IamTeamChainApi;
import com.wxcount.iam.sdk.api.kb.KbCategoryAclViewApi;
import com.wxcount.iam.sdk.api.kb.KbCategoryAclViewApi.KbCategoryAclView;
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
import org.mockito.Mockito;

import static org.assertj.core.api.Assertions.assertThat;

class AclAllowedCategoriesFinderTest {

  private static final String ZHANGSAN = "101";
  private static final String LISI = "102";
  private static final String TEAM_HEGUI = "201";
  private static final String TEAM_YANFA = "202";
  private static final String TEAM_ROOT = "200";

  private static final String ROLE_READER = "401";
  private static final String ROLE_EDITOR = "402";
  private static final String ROLE_SUPER = "404";

  private static final long KB1 = 11L;
  private static final long FOLDER1 = 12L;
  private static final long FOLDER2 = 13L;
  private static final long KB_ROOT = 14L;
  private static final long PERSONAL = 15L;

  private StubSubjectEntryLookup subjectEntryLookup;
  private StubEntryLookup entryLookup;
  private StubCategoryViewApi categoryViewApi;
  private StubTeamChainApi teamChainApi;

  private AclAllowedCategoriesFinder finder;

  @BeforeEach
  void setUp() {
    subjectEntryLookup = new StubSubjectEntryLookup();
    entryLookup = new StubEntryLookup();
    categoryViewApi = new StubCategoryViewApi();
    teamChainApi = new StubTeamChainApi();

    AclResolveBatchService batchService =
        new AclResolveBatchService(subjectEntryLookup, entryLookup, teamChainApi);
    finder = new AclAllowedCategoriesFinder(categoryViewApi, batchService, newCacheServiceStub());

    entryLookup.roleCodes(ROLE_READER, Set.of(PermissionCode.KB_CATEGORY_READ));
    entryLookup.roleCodes(
        ROLE_EDITOR, Set.of(PermissionCode.KB_CATEGORY_READ, PermissionCode.KB_CATEGORY_WRITE));
    entryLookup.markSuper(ROLE_SUPER);

    teamChainApi.teamPath(TEAM_ROOT, "200");
    teamChainApi.teamPath(TEAM_HEGUI, "200.201");
    teamChainApi.teamPath(TEAM_YANFA, "200.202");
    teamChainApi.rootTeamId(TEAM_ROOT);

    categoryViewApi.add(KB1, "1.11", TEAM_HEGUI, null);
    categoryViewApi.add(FOLDER1, "1.11.12", TEAM_HEGUI, null);
    categoryViewApi.add(FOLDER2, "1.11.13", TEAM_HEGUI, null);
    categoryViewApi.add(KB_ROOT, "1.14", TEAM_YANFA, null);
    categoryViewApi.add(PERSONAL, "1.15", null, ZHANGSAN);
  }

  private static AclCacheService newCacheServiceStub() {
    TenantContext tenantContext = Mockito.mock(TenantContext.class);
    Mockito.when(tenantContext.getCurrentTenantCode()).thenReturn("findertest");
    return AclCacheService.forTest(tenantContext);
  }

  @Test
  @DisplayName(
      "越权反例①：KB_ROOT grant USER:张三{write}，folder1 grant USER:张三{read} → 可见集不含 folder1（收紧排除）")
  void counterexample1_userGrantWithoutReadOnAncestor_excludesSubtree() {

    String roleWriteOnly = "410";
    entryLookup.roleCodes(roleWriteOnly, Set.of(PermissionCode.KB_CATEGORY_WRITE));

    subjectEntryLookup.grant(
        ChainNode.instance(ResourceType.KB_CATEGORY.name(), String.valueOf(KB1)),
        SubjectType.USER,
        ZHANGSAN,
        roleWriteOnly);

    subjectEntryLookup.grant(
        ChainNode.instance(ResourceType.KB_CATEGORY.name(), String.valueOf(FOLDER1)),
        SubjectType.USER,
        ZHANGSAN,
        ROLE_READER);

    Set<Long> allowed = finder.findAllowedCategories(AclSubject.user(ZHANGSAN, Set.of()));

    assertThat(allowed)
        .as("链上存在不含 READ 的 USER grant（KB1 write-only）→ folder1 子树整个收紧排除；resolve 同判 ∅")
        .doesNotContain(FOLDER1);
    assertThat(allowed).as("folder2 同属 KB1 子树，也被 KB1 write-only 收紧排除").doesNotContain(FOLDER2);

    assertThat(allowed).contains(PERSONAL);
  }

  @Test
  @DisplayName("越权反例②：KB_ROOT deny USER:张三，folder1 grant USER:张三{read} → 可见集不含 folder1（祖先拉黑波及后代）")
  void counterexample2_denyOnAncestor_propagatesToDescendants() {

    subjectEntryLookup.deny(
        ChainNode.instance(ResourceType.KB_CATEGORY.name(), String.valueOf(KB1)),
        SubjectType.USER,
        ZHANGSAN);

    subjectEntryLookup.grant(
        ChainNode.instance(ResourceType.KB_CATEGORY.name(), String.valueOf(FOLDER1)),
        SubjectType.USER,
        ZHANGSAN,
        ROLE_READER);

    Set<Long> allowed = finder.findAllowedCategories(AclSubject.user(ZHANGSAN, Set.of()));

    assertThat(allowed)
        .as("KB1 祖先 deny 波及后代 folder1（拉黑 ltree 传后代）；resolve 黑名单短路同判 ∅")
        .doesNotContain(FOLDER1);
    assertThat(allowed).doesNotContain(KB1, FOLDER2);
  }

  @Test
  @DisplayName(
      "越权反例③：folder1 grant USER:张三{write}（不含 READ），（合规部,KB_CATEGORY:0) grant TEAM:合规部{read} → 不含 folder1（USER 直配优先不回落）")
  void counterexample3_userDirectGrantPriority_noFallbackToTeam() {
    String roleWriteOnly = "410";
    entryLookup.roleCodes(roleWriteOnly, Set.of(PermissionCode.KB_CATEGORY_WRITE));

    subjectEntryLookup.grant(
        ChainNode.instance(ResourceType.KB_CATEGORY.name(), String.valueOf(FOLDER1)),
        SubjectType.USER,
        ZHANGSAN,
        roleWriteOnly);

    subjectEntryLookup.grant(
        ChainNode.scoped(TEAM_HEGUI, ResourceType.KB_CATEGORY.name()),
        SubjectType.TEAM,
        TEAM_HEGUI,
        ROLE_READER);

    Set<Long> allowed = finder.findAllowedCategories(AclSubject.user(ZHANGSAN, Set.of(TEAM_HEGUI)));

    assertThat(allowed)
        .as("folder1 链上有 USER 直配（write-only 不含 READ）→ 团队分支不回落，folder1 不可见；resolve 同样无 READ")
        .doesNotContain(FOLDER1);

    assertThat(allowed).as("folder2 无 USER 直配 → 团队分支（合规部锚点 read）生效 → 可见").contains(FOLDER2);
  }

  @Test
  @DisplayName("正向①：范围级授权命中——（合规部,KB_CATEGORY:0) grant TEAM:合规部{read} → kb1 及子树（含未单独配置 folder）可见")
  void positive1_scopedTeamGrant_includesOwnedSubtree() {
    subjectEntryLookup.grant(
        ChainNode.scoped(TEAM_HEGUI, ResourceType.KB_CATEGORY.name()),
        SubjectType.TEAM,
        TEAM_HEGUI,
        ROLE_READER);

    Set<Long> allowed = finder.findAllowedCategories(AclSubject.user(LISI, Set.of(TEAM_HEGUI)));

    assertThat(allowed)
        .as("合规部锚点 read → 归属合规部的 kb1/folder1/folder2 全可见（含未单独配置的 folder）")
        .contains(KB1, FOLDER1, FOLDER2);
    assertThat(allowed).as("研发部归属的 KB_ROOT 不在合规部范围 → 不可见").doesNotContain(KB_ROOT);
  }

  @Test
  @DisplayName("正向②：个人空间全部可见——张三无任何 ACL 条目，其个人空间 category 仍全部可见")
  void positive2_personalSpace_allVisibleWithoutAnyEntry() {
    Set<Long> allowed = finder.findAllowedCategories(AclSubject.user(ZHANGSAN, Set.of()));

    assertThat(allowed).as("个人空间（owner_user_id=张三）无需任何 ACL 条目即全部可见").contains(PERSONAL);
    assertThat(allowed)
        .as("无任何 grant → 常规 category 全不可见（默认封闭）")
        .doesNotContain(KB1, FOLDER1, FOLDER2, KB_ROOT);
  }

  @Test
  @DisplayName("正向③：多 team 并集——张三属合规部+研发部，两团队各有锚点 read → 两团队归属 category 并集可见")
  void positive3_multiTeam_unionOfVisible() {
    subjectEntryLookup.grant(
        ChainNode.scoped(TEAM_HEGUI, ResourceType.KB_CATEGORY.name()),
        SubjectType.TEAM,
        TEAM_HEGUI,
        ROLE_READER);
    subjectEntryLookup.grant(
        ChainNode.scoped(TEAM_YANFA, ResourceType.KB_CATEGORY.name()),
        SubjectType.TEAM,
        TEAM_YANFA,
        ROLE_READER);

    Set<Long> allowed =
        finder.findAllowedCategories(AclSubject.user(ZHANGSAN, Set.of(TEAM_HEGUI, TEAM_YANFA)));

    assertThat(allowed)
        .as("任一 team 满足即并入：合规部 kb1 子树 ∪ 研发部 KB_ROOT")
        .contains(KB1, FOLDER1, FOLDER2, KB_ROOT);
  }

  @Test
  @DisplayName("is_super 短路：张三持有根团队实例 is_super grant → 返回 null（不过滤，不物化全量可见集）")
  void isSuper_rootTeamInstanceGrant_returnsNullUnfiltered() {

    subjectEntryLookup.grantOnTeamInstance(
        ChainNode.instance(ResourceType.IAM_TEAM.name(), TEAM_ROOT),
        SubjectType.USER,
        ZHANGSAN,
        ROLE_SUPER);

    Set<Long> allowed = finder.findAllowedCategories(AclSubject.user(ZHANGSAN, Set.of()));

    assertThat(allowed).as("is_super 短路 → null（不过滤；全量可见集不物化）").isNull();
  }

  @Test
  @DisplayName(
      "等价性边界：category 实例上 USER grant is_super role → 该 category 子树可见（resolve 第2步 is_super 特判等价）")
  void boundary_userSuperGrantOnCategoryInstance_includesSubtree() {

    subjectEntryLookup.grant(
        ChainNode.instance(ResourceType.KB_CATEGORY.name(), String.valueOf(FOLDER1)),
        SubjectType.USER,
        ZHANGSAN,
        ROLE_SUPER);

    Set<Long> allowed = finder.findAllowedCategories(AclSubject.user(ZHANGSAN, Set.of()));

    assertThat(allowed)
        .as("folder1 实例 is_super grant → folder1 子树可见（resolve is_super 特判等价：该节点全权含 READ）")
        .contains(FOLDER1);
    assertThat(allowed)
        .as("is_super grant 打在 folder1（非根团队实例）→ 不触发全量短路，KB1/KB_ROOT 仍不可见")
        .doesNotContain(KB1, KB_ROOT);
  }

  @Test
  @DisplayName("等价语义：合规部团队实例 deny TEAM:合规部 → 不波及归属合规部的 category（非根团队实例不在 category 链上）")
  void boundary_denyOnNonRootTeamInstance_doesNotAffectCategories() {

    subjectEntryLookup.grant(
        ChainNode.scoped(TEAM_HEGUI, ResourceType.KB_CATEGORY.name()),
        SubjectType.TEAM,
        TEAM_HEGUI,
        ROLE_READER);

    subjectEntryLookup.deny(
        ChainNode.instance(ResourceType.IAM_TEAM.name(), TEAM_HEGUI), SubjectType.TEAM, TEAM_HEGUI);

    Set<Long> allowed = finder.findAllowedCategories(AclSubject.user(LISI, Set.of(TEAM_HEGUI)));

    assertThat(allowed)
        .as(
            "非根团队实例（合规部团队实例）不在 category 链上 → 其 deny 不波及归属合规部的 category；"
                + "范围锚点 read 仍生效，kb1/folder1/folder2 可见（resolve 同判：链上无此节点）")
        .contains(KB1, FOLDER1, FOLDER2);
  }

  @Test
  @DisplayName("等价语义：合规部团队实例 grant TEAM:合规部{read} → 不让归属合规部的 category 可见（非根团队实例 grant 无效）")
  void boundary_grantOnNonRootTeamInstance_doesNotGrantCategories() {

    subjectEntryLookup.grant(
        ChainNode.instance(ResourceType.IAM_TEAM.name(), TEAM_HEGUI),
        SubjectType.TEAM,
        TEAM_HEGUI,
        ROLE_READER);

    Set<Long> allowed = finder.findAllowedCategories(AclSubject.user(LISI, Set.of(TEAM_HEGUI)));

    assertThat(allowed)
        .as(
            "非根团队实例（合规部团队实例）不在 category 链上 → 其 grant 不让归属合规部的 category 可见"
                + "（resolve 同判：链上无此节点，默认封闭）")
        .doesNotContain(KB1, FOLDER1, FOLDER2);
  }

  @Test
  @DisplayName("等价性边界：范围锚点 (合规部,KB_CATEGORY:0) deny TEAM:合规部 → 归属合规部的 category 全波及（锚点在链上，对照非根团队实例）")
  void boundary_denyOnScopedAnchor_propagatesToOwnedCategories() {

    subjectEntryLookup.grant(
        ChainNode.scoped(TEAM_HEGUI, ResourceType.KB_CATEGORY.name()),
        SubjectType.TEAM,
        TEAM_HEGUI,
        ROLE_READER);

    subjectEntryLookup.deny(
        ChainNode.scoped(TEAM_HEGUI, ResourceType.KB_CATEGORY.name()),
        SubjectType.TEAM,
        TEAM_HEGUI);

    Set<Long> allowed = finder.findAllowedCategories(AclSubject.user(LISI, Set.of(TEAM_HEGUI)));

    assertThat(allowed)
        .as(
            "范围锚点 (合规部,KB_CATEGORY:0) 在 category 链范围段 → 其 deny 波及归属合规部的 category"
                + "（kb1/folder1/folder2）；resolve 黑名单短路同判 ∅（对照：非根团队实例 deny 不波及）")
        .doesNotContain(KB1, FOLDER1, FOLDER2);
  }

  @Test
  @DisplayName("用户无任何可见 category → 空集（非 null；调用方返回空结果不报错）")
  void noVisible_returnsEmptySetNotNull() {
    Set<Long> allowed = finder.findAllowedCategories(AclSubject.user(LISI, Set.of()));

    assertThat(allowed).as("李四无个人空间/无 grant → 空集（物化可见集，非 is_super null）").isNotNull().isEmpty();
  }

  private static final class StubSubjectEntryLookup implements AclSubjectEntryLookup {
    private final Map<ChainNode, List<IamAclEntry>> entriesByNode = new HashMap<>();

    void grant(ChainNode node, SubjectType subjectType, String subjectId, String roleId) {
      IamAclEntry e = baseEntry(node, subjectType, subjectId);
      e.setRoleId(roleId);
      e.setIsDenied(Boolean.FALSE);
      entriesByNode.computeIfAbsent(node, k -> new ArrayList<>()).add(e);
    }

    void grantOnTeamInstance(
        ChainNode node, SubjectType subjectType, String subjectId, String roleId) {
      grant(node, subjectType, subjectId, roleId);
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

    @Override
    public List<IamAclEntry> findEntriesBySubjects(String userId, Set<String> teamIds) {
      return findEntriesByUsersAndTeams(List.of(userId), teamIds);
    }

    @Override
    public List<IamAclEntry> findEntriesByUsersAndTeams(
        Collection<String> userIds, Set<String> teamIds) {
      Set<String> subjectIds = new HashSet<>(teamIds);
      subjectIds.addAll(userIds);
      List<IamAclEntry> result = new ArrayList<>();
      for (List<IamAclEntry> entries : entriesByNode.values()) {
        for (IamAclEntry e : entries) {
          boolean isUser =
              e.getSubjectType() == SubjectType.USER && userIds.contains(e.getSubjectId());
          boolean isTeam =
              e.getSubjectType() == SubjectType.TEAM && subjectIds.contains(e.getSubjectId());
          if (isUser || isTeam) {
            result.add(e);
          }
        }
      }
      return result;
    }
  }

  private static final class StubEntryLookup implements AclEntryLookup {
    private final Map<String, Set<PermissionCode>> roleCodes = new HashMap<>();
    private final Set<String> superRoleIds = new HashSet<>();

    void roleCodes(String roleId, Set<PermissionCode> codes) {
      roleCodes.put(roleId, new HashSet<>(codes));
    }

    void markSuper(String roleId) {
      superRoleIds.add(roleId);
    }

    @Override
    public List<IamAclEntry> findEntriesByNodes(Collection<ChainNode> nodes) {
      throw new UnsupportedOperationException("reverse lookup does not query entries by node");
    }

    @Override
    public Map<String, Set<PermissionCode>> findRoleCodes(Collection<String> roleIds) {
      Map<String, Set<PermissionCode>> result = new HashMap<>();
      for (String roleId : roleIds) {
        result.put(roleId, roleCodes.getOrDefault(roleId, Set.of()));
      }
      return result;
    }

    @Override
    public Set<String> findSuperRoleIds(Collection<String> roleIds) {
      Set<String> result = new HashSet<>();
      for (String roleId : roleIds) {
        if (superRoleIds.contains(roleId)) {
          result.add(roleId);
        }
      }
      return result;
    }
  }

  private static final class StubCategoryViewApi implements KbCategoryAclViewApi {
    private final List<KbCategoryAclView> views = new ArrayList<>();

    void add(Long id, String path, String effectiveOwnerTeamId, String ownerUserId) {

      views.add(new KbCategoryAclView(id, path, null, effectiveOwnerTeamId, ownerUserId));
    }

    @Override
    public List<KbCategoryAclView> listAllForAcl() {
      return views;
    }
  }

  private static final class StubTeamChainApi implements IamTeamChainApi {
    private final Map<String, String> teamPaths = new HashMap<>();
    private String rootTeamId;

    void teamPath(String teamId, String path) {
      teamPaths.put(teamId, path);
    }

    void rootTeamId(String id) {
      this.rootTeamId = id;
    }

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
