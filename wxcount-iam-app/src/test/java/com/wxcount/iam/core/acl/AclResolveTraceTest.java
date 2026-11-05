/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.acl;

import com.wxcount.iam.core.entity.IamAclEntry;
import com.wxcount.iam.sdk.api.iam.AclResolveTracer;
import com.wxcount.iam.sdk.api.iam.AclSubject;
import com.wxcount.iam.sdk.enums.ChainNode;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AclResolveTraceTest {

  private static final String USER_ZHANGSAN = "101";
  private static final String USER_SYSADMIN = "103";
  private static final String TEAM_HEGUIGUI = "201";
  private static final String TEAM_ROOT = "200";
  private static final String CLIENT_M2M = "301";

  private static final String ROLE_READER = "401";
  private static final String ROLE_MANAGER = "403";
  private static final String ROLE_SUPER = "404";

  private StubLookup lookup;
  private AclResolverService resolver;

  @BeforeEach
  void setUp() {
    lookup = new StubLookup();
    resolver = new AclResolverService(lookup);
    lookup.roleCodes(ROLE_READER, Set.of(PermissionCode.KB_CATEGORY_READ));
    lookup.roleCodes(
        ROLE_MANAGER,
        Set.of(
            PermissionCode.KB_CATEGORY_READ,
            PermissionCode.KB_CATEGORY_WRITE,
            PermissionCode.KB_CATEGORY_ADMIN,
            PermissionCode.KB_CATEGORY_DELETE));
    lookup.markSuper(ROLE_SUPER);
  }

  @Test
  @DisplayName("trace 空链：发 onEmptyChain，结果与 resolve 一致（∅）")
  void trace_emptyChain() {
    RecordingTracer tracer = new RecordingTracer();
    Set<PermissionCode> traced =
        resolver.resolveWithTrace(
            AclSubject.user(USER_ZHANGSAN, Set.of()), List.of(), null, tracer);
    Set<String> plain = resolver.resolve(AclSubject.user(USER_ZHANGSAN, Set.of()), List.of(), null);

    assertThat(names(traced)).isEqualTo(plain).isEmpty();
    assertThat(tracer.emptyChain).as("应发 onEmptyChain").isTrue();
  }

  @Test
  @DisplayName("trace 个人空间 owner 短路：发 onPersonalSpaceOwner，结果与 resolve 一致（全权）")
  void trace_personalSpaceOwner() {
    ChainNode personalNode = ChainNode.instance(ResourceType.KB_CATEGORY.name(), "50");
    ChainNode rootNode = ChainNode.instance(ResourceType.IAM_TEAM.name(), TEAM_ROOT);
    List<ChainNode> chain = List.of(personalNode, rootNode);

    RecordingTracer tracer = new RecordingTracer();
    Set<PermissionCode> traced =
        resolver.resolveWithTrace(
            AclSubject.user(USER_ZHANGSAN, Set.of()), chain, USER_ZHANGSAN, tracer);
    Set<String> plain =
        resolver.resolve(AclSubject.user(USER_ZHANGSAN, Set.of()), chain, USER_ZHANGSAN);

    assertThat(names(traced))
        .isEqualTo(plain)
        .isEqualTo(names(PermissionCode.codesOf(ResourceType.KB_CATEGORY)));
    assertThat(tracer.personalSpaceType)
        .as("应发 onPersonalSpaceOwner(KB_CATEGORY)")
        .isEqualTo(ResourceType.KB_CATEGORY.name());
  }

  @Test
  @DisplayName("trace is_super 命中：发 onSubjects + onSuperRole，结果与 resolve 一致（全权免疫 deny）")
  void trace_isSuper() {
    ChainNode node = ChainNode.instance(ResourceType.KB_CATEGORY.name(), "60");
    ChainNode rootNode = ChainNode.instance(ResourceType.IAM_TEAM.name(), TEAM_ROOT);
    lookup.grant(rootNode, SubjectType.USER, USER_SYSADMIN, ROLE_SUPER);
    lookup.deny(node, SubjectType.USER, USER_SYSADMIN);
    List<ChainNode> chain = List.of(node, rootNode);

    RecordingTracer tracer = new RecordingTracer();
    Set<PermissionCode> traced =
        resolver.resolveWithTrace(AclSubject.user(USER_SYSADMIN, Set.of()), chain, null, tracer);
    Set<String> plain = resolver.resolve(AclSubject.user(USER_SYSADMIN, Set.of()), chain, null);

    assertThat(names(traced))
        .isEqualTo(plain)
        .isEqualTo(names(PermissionCode.codesOf(ResourceType.KB_CATEGORY)));
    assertThat(tracer.subjects)
        .as("第 3 步应发 subjects 集合")
        .containsExactlyInAnyOrder("USER:" + USER_SYSADMIN);
    assertThat(tracer.superRoleId).as("第 2 步应发 onSuperRole").isEqualTo(ROLE_SUPER);
    assertThat(tracer.blacklistHit).as("is_super 先命中，不应走到黑名单").isFalse();
  }

  @Test
  @DisplayName("trace 黑名单短路：发 onSubjects + onBlacklistDenied（命中节点），结果与 resolve 一致（∅）")
  void trace_blacklist() {
    ChainNode node = ChainNode.instance(ResourceType.KB_CATEGORY.name(), "70");
    lookup.deny(node, SubjectType.TEAM, TEAM_HEGUIGUI);
    lookup.grant(node, SubjectType.USER, USER_ZHANGSAN, ROLE_MANAGER);
    List<ChainNode> chain = List.of(node);

    RecordingTracer tracer = new RecordingTracer();
    Set<PermissionCode> traced =
        resolver.resolveWithTrace(
            AclSubject.user(USER_ZHANGSAN, Set.of(TEAM_HEGUIGUI)), chain, null, tracer);
    Set<String> plain =
        resolver.resolve(AclSubject.user(USER_ZHANGSAN, Set.of(TEAM_HEGUIGUI)), chain, null);

    assertThat(names(traced)).isEqualTo(plain).isEmpty();
    assertThat(tracer.subjects)
        .containsExactlyInAnyOrder("USER:" + USER_ZHANGSAN, "TEAM:" + TEAM_HEGUIGUI);
    assertThat(tracer.blacklistHit).as("第 4 步应发黑名单命中").isTrue();
    assertThat(tracer.blacklistNode).as("黑名单命中节点应为 deny 所在节点").isEqualTo(node);
    assertThat(tracer.blacklistSubjectType).isEqualTo(SubjectType.TEAM.name());
    assertThat(tracer.blacklistSubjectId).isEqualTo(TEAM_HEGUIGUI);
  }

  @Test
  @DisplayName("trace USER 直配优先：发 onWhitelistIntersect + onMergeUserDirect，结果与 resolve 一致")
  void trace_userDirectMerge() {
    ChainNode node = ChainNode.instance(ResourceType.KB_CATEGORY.name(), "80");

    lookup.grant(node, SubjectType.USER, USER_ZHANGSAN, ROLE_READER);
    lookup.grant(node, SubjectType.TEAM, TEAM_HEGUIGUI, ROLE_MANAGER);
    List<ChainNode> chain = List.of(node);

    RecordingTracer tracer = new RecordingTracer();
    Set<PermissionCode> traced =
        resolver.resolveWithTrace(
            AclSubject.user(USER_ZHANGSAN, Set.of(TEAM_HEGUIGUI)), chain, null, tracer);
    Set<String> plain =
        resolver.resolve(AclSubject.user(USER_ZHANGSAN, Set.of(TEAM_HEGUIGUI)), chain, null);

    assertThat(names(traced))
        .isEqualTo(plain)
        .as("USER 直配优先（不回落 TEAM manager 全码）")
        .containsExactly(PermissionCode.KB_CATEGORY_READ.name());
    assertThat(tracer.hasUserDirectGrant).isTrue();
    assertThat(tracer.intersectionBySubject)
        .as("第 5 步应发各 subject 交集")
        .containsEntry("USER:" + USER_ZHANGSAN, Set.of(PermissionCode.KB_CATEGORY_READ.name()));
    assertThat(tracer.mergedUserDirect)
        .as("第 6 步应发 USER 直配合并")
        .containsExactly(PermissionCode.KB_CATEGORY_READ.name());
    assertThat(tracer.mergedTeamUnion).as("USER 直配优先，不应走 TEAM 并集").isNull();
  }

  @Test
  @DisplayName("trace TEAM 并集：无 USER 直配 → onMergeTeamUnion，结果与 resolve 一致")
  void trace_teamUnionMerge() {
    ChainNode node = ChainNode.instance(ResourceType.KB_CATEGORY.name(), "81");
    lookup.grant(node, SubjectType.TEAM, TEAM_HEGUIGUI, ROLE_MANAGER);
    List<ChainNode> chain = List.of(node);

    RecordingTracer tracer = new RecordingTracer();
    Set<PermissionCode> traced =
        resolver.resolveWithTrace(
            AclSubject.user(USER_ZHANGSAN, Set.of(TEAM_HEGUIGUI)), chain, null, tracer);
    Set<String> plain =
        resolver.resolve(AclSubject.user(USER_ZHANGSAN, Set.of(TEAM_HEGUIGUI)), chain, null);

    assertThat(names(traced))
        .isEqualTo(plain)
        .isEqualTo(names(PermissionCode.codesOf(ResourceType.KB_CATEGORY)));
    assertThat(tracer.hasUserDirectGrant).isFalse();
    assertThat(tracer.mergedTeamUnion)
        .as("第 6 步应发 TEAM 并集")
        .isEqualTo(names(PermissionCode.codesOf(ResourceType.KB_CATEGORY)));
    assertThat(tracer.mergedUserDirect).as("无 USER 直配，不应走 USER 合并").isNull();
  }

  @Test
  @DisplayName("trace CLIENT subject：subjects 仅 {CLIENT:id}（无团队分支），结果与 resolve 一致")
  void trace_clientSubject() {
    ChainNode node = ChainNode.instance(ResourceType.KB_CATEGORY.name(), "82");
    lookup.grant(node, SubjectType.CLIENT, CLIENT_M2M, ROLE_READER);
    List<ChainNode> chain = List.of(node);

    RecordingTracer tracer = new RecordingTracer();
    Set<PermissionCode> traced =
        resolver.resolveWithTrace(AclSubject.client(CLIENT_M2M), chain, null, tracer);
    Set<String> plain = resolver.resolve(AclSubject.client(CLIENT_M2M), chain, null);

    assertThat(names(traced))
        .isEqualTo(plain)
        .containsExactly(PermissionCode.KB_CATEGORY_READ.name());
    assertThat(tracer.subjects).containsExactlyInAnyOrder("CLIENT:" + CLIENT_M2M);
  }

  private static Set<String> names(Set<PermissionCode> codes) {
    return codes.stream().map(Enum::name).collect(java.util.stream.Collectors.toSet());
  }

  private static final class RecordingTracer implements AclResolveTracer {
    boolean emptyChain = false;
    String personalSpaceType = null;
    String superRoleId = null;
    Set<String> subjects = null;
    boolean blacklistHit = false;
    ChainNode blacklistNode = null;
    String blacklistSubjectType = null;
    String blacklistSubjectId = null;
    Map<String, Set<String>> intersectionBySubject = null;
    boolean hasUserDirectGrant = false;
    Set<String> mergedUserDirect = null;
    Set<String> mergedTeamUnion = null;

    @Override
    public void onEmptyChain() {
      emptyChain = true;
    }

    @Override
    public void onPersonalSpaceOwner(String resourceType) {
      personalSpaceType = resourceType;
    }

    @Override
    public void onSuperRole(String resourceType, String roleId) {
      superRoleId = roleId;
    }

    @Override
    public void onSubjects(Set<String> subjectsArg) {
      subjects = subjectsArg;
    }

    @Override
    public void onBlacklistDenied(ChainNode node, String subjectType, String subjectId) {
      blacklistHit = true;
      blacklistNode = node;
      blacklistSubjectType = subjectType;
      blacklistSubjectId = subjectId;
    }

    @Override
    public void onWhitelistIntersect(
        Map<String, Set<String>> intersectionBySubjectArg, boolean hasUserDirectGrantArg) {
      intersectionBySubject = intersectionBySubjectArg;
      hasUserDirectGrant = hasUserDirectGrantArg;
    }

    @Override
    public void onMergeUserDirect(Set<String> result) {
      mergedUserDirect = result;
    }

    @Override
    public void onMergeTeamUnion(Set<String> result) {
      mergedTeamUnion = result;
    }
  }

  private static final class StubLookup implements AclEntryLookup {
    private final Map<ChainNode, List<IamAclEntry>> entriesByNode = new HashMap<>();
    private final Map<String, Set<PermissionCode>> roleCodes = new HashMap<>();
    private final Set<String> superRoleIds = new HashSet<>();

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
      List<IamAclEntry> result = new ArrayList<>();
      for (ChainNode node : nodes) {
        result.addAll(entriesByNode.getOrDefault(node, List.of()));
      }
      return result;
    }

    @Override
    public Map<String, Set<PermissionCode>> findRoleCodes(Collection<String> roleIds) {
      Map<String, Set<PermissionCode>> result = new LinkedHashMap<>();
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
