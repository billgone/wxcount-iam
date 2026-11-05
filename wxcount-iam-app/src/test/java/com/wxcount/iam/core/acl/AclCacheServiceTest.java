/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.acl;

import com.wxcount.framework.tenant.TenantContext;
import com.wxcount.iam.core.entity.IamAclEntry;
import com.wxcount.iam.sdk.api.kb.KbCategoryAclViewApi.KbCategoryAclView;
import com.wxcount.iam.sdk.enums.ChainNode;
import java.time.Duration;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AclCacheServiceTest {

  private static final Duration SHORT_TTL = Duration.ofMillis(150);

  @Mock TenantContext tenantContext;

  private AclCacheService cacheService;

  @BeforeEach
  void setUp() {
    when(tenantContext.getCurrentTenantCode()).thenReturn("test-tenant");
    cacheService = AclCacheService.forTest(tenantContext);
  }

  private IamAclEntry makeEntry(ResourceType rt, String rid, SubjectType st, String sid) {
    IamAclEntry entry = new IamAclEntry();
    entry.setScopeResourceType("NONE");
    entry.setScopeResourceId("0");
    entry.setResourceType(rt);
    entry.setResourceId(rid);
    entry.setSubjectType(st);
    entry.setSubjectId(sid);
    return entry;
  }

  private Supplier<List<IamAclEntry>> countingLoader(AtomicInteger calls, IamAclEntry entry) {
    return () -> {
      calls.incrementAndGet();
      return List.of(entry);
    };
  }

  @Test
  @DisplayName("getNodeEntries：首次回源 + 二次 L1 命中（回源计数只一次）")
  void getNodeEntries_firstLoadThenL1Hit() {
    var node = ChainNode.instance(ResourceType.KB_CATEGORY.name(), "1");
    var entry = makeEntry(ResourceType.KB_CATEGORY, "1", SubjectType.USER, "100");
    AtomicInteger loaderCalls = new AtomicInteger();

    List<IamAclEntry> first = cacheService.getNodeEntries(node, countingLoader(loaderCalls, entry));
    List<IamAclEntry> second =
        cacheService.getNodeEntries(node, countingLoader(loaderCalls, entry));

    assertThat(first).hasSize(1);
    assertThat(second).hasSize(1);
    assertThat(loaderCalls.get()).isEqualTo(1).as("第二次应命中 L1，回源计数不增");
  }

  @Test
  @DisplayName("getNodeEntries：空列表也缓存防穿透（回源计数只一次）")
  void getNodeEntries_emptyListCachedForPenetration() {
    var node = ChainNode.instance(ResourceType.KB_CATEGORY.name(), "2");
    AtomicInteger loaderCalls = new AtomicInteger();
    Supplier<List<IamAclEntry>> emptyLoader =
        () -> {
          loaderCalls.incrementAndGet();
          return List.of();
        };

    assertThat(cacheService.getNodeEntries(node, emptyLoader)).isEmpty();
    assertThat(cacheService.getNodeEntries(node, emptyLoader)).isEmpty();
    assertThat(loaderCalls.get()).isEqualTo(1).as("空列表应缓存（防穿透），二次回源计数不增");
  }

  @Test
  @DisplayName("invalidateNodeEntries：精准单 key 失效，兄弟节点不受影响")
  void invalidateNodeEntries_onlyTargetKeyEvicted() {
    var target = ChainNode.instance(ResourceType.KB_CATEGORY.name(), "3");
    var sibling = ChainNode.instance(ResourceType.KB_CATEGORY.name(), "4");
    AtomicInteger targetLoads = new AtomicInteger();
    AtomicInteger siblingLoads = new AtomicInteger();

    cacheService.getNodeEntries(
        target,
        countingLoader(
            targetLoads, makeEntry(ResourceType.KB_CATEGORY, "3", SubjectType.USER, "1")));
    cacheService.getNodeEntries(
        sibling,
        countingLoader(
            siblingLoads, makeEntry(ResourceType.KB_CATEGORY, "4", SubjectType.USER, "2")));

    cacheService.invalidateNodeEntries(target);

    cacheService.getNodeEntries(
        target,
        countingLoader(
            targetLoads, makeEntry(ResourceType.KB_CATEGORY, "3", SubjectType.USER, "1")));
    cacheService.getNodeEntries(
        sibling,
        countingLoader(
            siblingLoads, makeEntry(ResourceType.KB_CATEGORY, "4", SubjectType.USER, "2")));
    assertThat(targetLoads.get()).isEqualTo(2).as("失效后 target 应回源");
    assertThat(siblingLoads.get()).isEqualTo(1).as("兄弟节点 key 不受影响，仍命中");
  }

  @Test
  @DisplayName("getNodeEntriesIfCached：未命中返回 null（miss 哨兵），put 后命中")
  void getNodeEntriesIfCached_nullOnMiss_thenHitAfterPut() {
    var node = ChainNode.instance(ResourceType.KB_CATEGORY.name(), "5");
    assertThat(cacheService.getNodeEntriesIfCached(node)).as("未命中返回 null（调用方收集后批量回源）").isNull();

    cacheService.putNodeEntries(
        node, List.of(makeEntry(ResourceType.KB_CATEGORY, "5", SubjectType.USER, "7")));

    assertThat(cacheService.getNodeEntriesIfCached(node)).hasSize(1);
  }

  @Test
  @DisplayName("putNodeEntries 事务回滚 → afterCompletion 失效本 key（防脏缓存残留）")
  void putNodeEntries_rolledBack_evictsKey() {
    var node = ChainNode.instance(ResourceType.KB_CATEGORY.name(), "6");
    TransactionSynchronizationManager.initSynchronization();

    TransactionSynchronizationManager.setActualTransactionActive(true);
    try {
      cacheService.putNodeEntries(
          node, List.of(makeEntry(ResourceType.KB_CATEGORY, "6", SubjectType.USER, "8")));
      assertThat(cacheService.l1Contains(node)).as("事务内写入后 L1 可见").isTrue();
      for (var sync : TransactionSynchronizationManager.getSynchronizations()) {
        sync.afterCompletion(TransactionSynchronization.STATUS_ROLLED_BACK);
      }
      assertThat(cacheService.l1Contains(node)).as("回滚后 L1 应失效").isFalse();
    } finally {
      TransactionSynchronizationManager.setActualTransactionActive(false);
      if (TransactionSynchronizationManager.isSynchronizationActive()) {
        TransactionSynchronizationManager.clearSynchronization();
      }
    }
  }

  @Test
  @DisplayName("putNodeEntries 事务提交 → 缓存保留（对照组）")
  void putNodeEntries_committed_retainsKey() {
    var node = ChainNode.instance(ResourceType.KB_CATEGORY.name(), "7");
    TransactionSynchronizationManager.initSynchronization();
    TransactionSynchronizationManager.setActualTransactionActive(true);
    try {
      cacheService.putNodeEntries(
          node, List.of(makeEntry(ResourceType.KB_CATEGORY, "7", SubjectType.USER, "8")));
      for (var sync : TransactionSynchronizationManager.getSynchronizations()) {
        sync.afterCompletion(TransactionSynchronization.STATUS_COMMITTED);
      }
      assertThat(cacheService.l1Contains(node)).as("提交后 L1 应保留").isTrue();
    } finally {
      TransactionSynchronizationManager.setActualTransactionActive(false);
      if (TransactionSynchronizationManager.isSynchronizationActive()) {
        TransactionSynchronizationManager.clearSynchronization();
      }
    }
  }

  @Test
  @DisplayName("team members / user teams 各自读写 + 组合失效（含可见集）")
  void teamMembersAndUserTeams_readWriteAndCombinedInvalidate() {
    AtomicInteger memberLoads = new AtomicInteger();
    AtomicInteger userTeamLoads = new AtomicInteger();
    AtomicInteger visibleLoads = new AtomicInteger();

    assertThat(cacheService.getTeamMembers("t1", countingSet(memberLoads, Set.of("u1", "u2"))))
        .containsExactlyInAnyOrder("u1", "u2");
    assertThat(memberLoads.get()).isEqualTo(1);
    assertThat(cacheService.getUserTeams("u1", countingSet(userTeamLoads, Set.of("t1"))))
        .containsExactly("t1");
    assertThat(cacheService.getAllowedCategories("u1", countingLongSet(visibleLoads, Set.of(11L))))
        .containsExactly(11L);

    cacheService.invalidateOnTeamMembershipChange("u1", "t1");

    assertThat(cacheService.getTeamMembers("t1", countingSet(memberLoads, Set.of("u1"))))
        .hasSize(1);
    assertThat(memberLoads.get()).isEqualTo(2).as("team:members 失效后回源");
    assertThat(cacheService.getUserTeams("u1", countingSet(userTeamLoads, Set.of("t1"))))
        .hasSize(1);
    assertThat(userTeamLoads.get()).isEqualTo(2).as("user:teams 失效后回源");
    assertThat(cacheService.getAllowedCategories("u1", countingLongSet(visibleLoads, Set.of(11L))))
        .hasSize(1);
    assertThat(visibleLoads.get()).isEqualTo(2).as("成员可见集随组合失效回源");
  }

  @Test
  @DisplayName("team ancestors 读写 + 失效")
  void teamAncestors_readWriteAndInvalidate() {
    AtomicInteger loads = new AtomicInteger();

    assertThat(cacheService.getTeamAncestors("ta", countingList(loads, List.of("ta", "root"))))
        .containsExactly("ta", "root");
    assertThat(loads.get()).isEqualTo(1);

    cacheService.invalidateTeamAncestors("ta");
    assertThat(cacheService.getTeamAncestors("ta", countingList(loads, List.of("ta", "root"))))
        .hasSize(2);
    assertThat(loads.get()).isEqualTo(2).as("team:ancestors 失效后回源");
  }

  @Test
  @DisplayName("根团队 id 读写 + 失效（M2-P4 Task 4：getRootTeamId 每请求 50 次直查的根因修复）")
  void rootTeamId_readWriteAndInvalidate() {
    AtomicInteger loads = new AtomicInteger();
    java.util.function.Supplier<String> loader =
        () -> {
          loads.incrementAndGet();
          return "root-1";
        };

    assertThat(cacheService.getRootTeamId(loader)).isEqualTo("root-1");
    assertThat(cacheService.getRootTeamId(loader)).isEqualTo("root-1");
    assertThat(loads.get()).isEqualTo(1).as("同租户根团队 id 命中缓存不回源");

    cacheService.invalidateRootTeamId();
    assertThat(cacheService.getRootTeamId(loader)).isEqualTo("root-1");
    assertThat(loads.get()).isEqualTo(2).as("team:root:id 失效后回源");
  }

  @Test
  @DisplayName("根团队 id 跨租户隔离：物理 key 前缀隔离，互不命中")
  void rootTeamId_tenantIsolation() {
    AtomicInteger loads = new AtomicInteger();
    java.util.function.Supplier<String> loader =
        () -> {
          loads.incrementAndGet();
          return "root-" + tenantContext.getCurrentTenantCode();
        };

    org.mockito.Mockito.when(tenantContext.getCurrentTenantCode()).thenReturn("t1");
    assertThat(cacheService.getRootTeamId(loader)).isEqualTo("root-t1");
    org.mockito.Mockito.when(tenantContext.getCurrentTenantCode()).thenReturn("t2");
    assertThat(cacheService.getRootTeamId(loader)).isEqualTo("root-t2");
    assertThat(loads.get()).isEqualTo(2).as("两租户各自回源一次（物理 key 隔离）");
  }

  @Test
  @DisplayName("role perms 读写 + 失效")
  void rolePerms_readWriteAndInvalidate() {
    AtomicInteger loads = new AtomicInteger();

    assertThat(
            cacheService.getRolePerms(
                "r1",
                () -> {
                  loads.incrementAndGet();
                  return Set.of(PermissionCode.KB_CATEGORY_READ, PermissionCode.KB_CATEGORY_WRITE);
                }))
        .containsExactlyInAnyOrder(
            PermissionCode.KB_CATEGORY_READ, PermissionCode.KB_CATEGORY_WRITE);
    assertThat(loads.get()).isEqualTo(1);

    cacheService.invalidateRolePerms("r1");
    assertThat(
            cacheService.getRolePerms(
                "r1",
                () -> {
                  loads.incrementAndGet();
                  return Set.of(PermissionCode.KB_CATEGORY_READ);
                }))
        .hasSize(1);
    assertThat(loads.get()).isEqualTo(2).as("role:perms 失效后回源");
  }

  @Test
  @DisplayName("可见集读写 + 失效")
  void allowedCategories_readWriteAndInvalidate() {
    AtomicInteger loads = new AtomicInteger();

    assertThat(cacheService.getAllowedCategories("u9", countingLongSet(loads, Set.of(11L, 12L))))
        .containsExactlyInAnyOrder(11L, 12L);
    assertThat(loads.get()).isEqualTo(1);

    cacheService.invalidateAllowedCategories("u9");
    assertThat(cacheService.getAllowedCategories("u9", countingLongSet(loads, Set.of(11L, 12L))))
        .hasSize(2);
    assertThat(loads.get()).isEqualTo(2).as("可见集失效后回源");
  }

  @Test
  @DisplayName("category ACL 反查视图：整份缓存 + 失效（空视图也缓存防穿透）")
  void categoryAclView_readWriteAndInvalidate() {
    AtomicInteger loads = new AtomicInteger();
    Supplier<List<KbCategoryAclView>> emptyViewLoader =
        () -> {
          loads.incrementAndGet();
          return List.of();
        };

    assertThat(cacheService.getCategoryAclView(emptyViewLoader)).isEmpty();
    assertThat(cacheService.getCategoryAclView(emptyViewLoader)).isEmpty();
    assertThat(loads.get()).isEqualTo(1).as("空视图也缓存（防穿透）");

    cacheService.invalidateCategoryAclView();
    assertThat(cacheService.getCategoryAclView(emptyViewLoader)).isEmpty();
    assertThat(loads.get()).isEqualTo(2).as("视图失效后回源");
  }

  @Test
  @DisplayName("invalidateOnDelete：节点条目 + 涉及主体可见集组合失效")
  void invalidateOnDelete_nodesAndSubjects() {
    var node = ChainNode.instance(ResourceType.KB_CATEGORY.name(), "8");
    AtomicInteger nodeLoads = new AtomicInteger();
    AtomicInteger subjectLoads = new AtomicInteger();

    cacheService.getNodeEntries(
        node,
        countingLoader(nodeLoads, makeEntry(ResourceType.KB_CATEGORY, "8", SubjectType.USER, "5")));
    assertThat(nodeLoads.get()).isEqualTo(1);
    assertThat(cacheService.getAllowedCategories("u5", countingLongSet(subjectLoads, Set.of(1L))))
        .hasSize(1);
    assertThat(subjectLoads.get()).isEqualTo(1);

    cacheService.invalidateOnDelete(List.of(node), List.of("u5"));

    cacheService.getNodeEntries(
        node,
        countingLoader(nodeLoads, makeEntry(ResourceType.KB_CATEGORY, "8", SubjectType.USER, "5")));
    assertThat(nodeLoads.get()).isEqualTo(2).as("删除后节点条目应回源");
    assertThat(cacheService.getAllowedCategories("u5", countingLongSet(subjectLoads, Set.of(1L))))
        .hasSize(1);
    assertThat(subjectLoads.get()).isEqualTo(2).as("删除后可见集应回源");
  }

  @Test
  @DisplayName("TTL 边界：L1 过期后回源（毫秒级短 TTL + 真实短 sleep，禁止分钟级）")
  void ttlBoundary_l1ExpiresThenReload() throws InterruptedException {
    AclCacheService shortTtl =
        AclCacheService.forTest(tenantContext, SHORT_TTL, Duration.ofMinutes(1));
    var node = ChainNode.instance(ResourceType.KB_CATEGORY.name(), "9");
    AtomicInteger loads = new AtomicInteger();

    shortTtl.getNodeEntries(
        node,
        countingLoader(loads, makeEntry(ResourceType.KB_CATEGORY, "9", SubjectType.USER, "3")));
    assertThat(loads.get()).isEqualTo(1);

    Thread.sleep(SHORT_TTL.toMillis() + 100);

    shortTtl.getNodeEntries(
        node,
        countingLoader(loads, makeEntry(ResourceType.KB_CATEGORY, "9", SubjectType.USER, "3")));
    assertThat(loads.get()).isEqualTo(2).as("L1 过期后应回源");
  }

  @Test
  @DisplayName("no fallback：loader 故障抛异常（不吞、不返回空兜底）")
  void noFallback_loaderFailurePropagates() {
    var node = ChainNode.instance(ResourceType.KB_CATEGORY.name(), "10");

    assertThatThrownBy(
            () ->
                cacheService.getNodeEntries(
                    node,
                    () -> {
                      throw new IllegalStateException("DB down");
                    }))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("DB down");
  }

  private Supplier<Set<String>> countingSet(AtomicInteger calls, Set<String> value) {
    return () -> {
      calls.incrementAndGet();
      return value;
    };
  }

  private Supplier<Set<Long>> countingLongSet(AtomicInteger calls, Set<Long> value) {
    return () -> {
      calls.incrementAndGet();
      return value;
    };
  }

  private Supplier<List<String>> countingList(AtomicInteger calls, List<String> value) {
    return () -> {
      calls.incrementAndGet();
      return value;
    };
  }
}
