/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.acl;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.wxcount.framework.tenant.TenantContext;
import com.wxcount.iam.core.entity.IamAclEntry;
import com.wxcount.iam.sdk.api.kb.KbCategoryAclViewApi.KbCategoryAclView;
import com.wxcount.iam.sdk.enums.ChainNode;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import java.time.Duration;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Service
@Slf4j

@SuppressWarnings({"PMD.TooManyMethods", "PMD.GodClass", "PMD.CouplingBetweenObjects"})
public class AclCacheService {

  static final Duration DEFAULT_L1_TTL = Duration.ofMinutes(2);

  static final Duration DEFAULT_ANCESTORS_TTL = Duration.ofHours(1);

  private final TenantContext tenantContext;

  private final Duration l1Ttl;
  private final Duration ancestorsTtl;

  private final Cache<String, List<IamAclEntry>> l1NodeEntries;
  private final Cache<String, Set<String>> l1TeamMembers;
  private final Cache<String, Set<String>> l1UserTeams;
  private final Cache<String, List<String>> l1TeamAncestors;
  private final Cache<String, String> l1RootTeamId;
  private final Cache<String, Set<PermissionCode>> l1RolePerms;
  private final Cache<String, Set<Long>> l1AllowedCategories;
  private final Cache<String, List<KbCategoryAclView>> l1CategoryAclView;

  private final Counter l1HitCounter;
  private final Counter missCounter;

  @Autowired
  public AclCacheService(
      TenantContext tenantContext,
      ObjectProvider<MeterRegistry> meterRegistryProvider,
      @Value("${tangka.acl.cache.l1-ttl:PT2M}") Duration l1Ttl,
      @Value("${tangka.acl.cache.ancestors-ttl:PT1H}") Duration ancestorsTtl) {
    this(tenantContext, meterRegistryProvider.getIfAvailable(), l1Ttl, ancestorsTtl);
  }

  AclCacheService(
      TenantContext tenantContext,
      MeterRegistry meterRegistry,
      Duration l1Ttl,
      Duration ancestorsTtl) {
    this.tenantContext = tenantContext;
    this.l1Ttl = l1Ttl;
    this.ancestorsTtl = ancestorsTtl;

    this.l1NodeEntries = Caffeine.newBuilder().expireAfterWrite(l1Ttl).build();
    this.l1TeamMembers = Caffeine.newBuilder().expireAfterWrite(l1Ttl).build();
    this.l1UserTeams = Caffeine.newBuilder().expireAfterWrite(l1Ttl).build();
    this.l1TeamAncestors = Caffeine.newBuilder().expireAfterWrite(ancestorsTtl).build();
    this.l1RootTeamId = Caffeine.newBuilder().expireAfterWrite(ancestorsTtl).build();
    this.l1RolePerms = Caffeine.newBuilder().expireAfterWrite(l1Ttl).build();
    this.l1AllowedCategories = Caffeine.newBuilder().expireAfterWrite(l1Ttl).build();
    this.l1CategoryAclView = Caffeine.newBuilder().expireAfterWrite(l1Ttl).build();

    this.l1HitCounter = counter(meterRegistry, "tangka.acl.cache.l1.hit");
    this.missCounter = counter(meterRegistry, "tangka.acl.cache.miss");
  }

  public static AclCacheService forTest(TenantContext tenantContext) {
    return new AclCacheService(
        tenantContext, (MeterRegistry) null, DEFAULT_L1_TTL, DEFAULT_ANCESTORS_TTL);
  }

  public static AclCacheService forTest(
      TenantContext tenantContext, Duration l1Ttl, Duration ancestorsTtl) {
    return new AclCacheService(tenantContext, (MeterRegistry) null, l1Ttl, ancestorsTtl);
  }

  public List<IamAclEntry> getNodeEntries(ChainNode node, Supplier<List<IamAclEntry>> loader) {
    String pkey = physical(nodeEntriesKey(node));
    List<IamAclEntry> hit = l1NodeEntries.getIfPresent(pkey);
    if (hit != null) {
      l1HitCounter.increment();
      return hit;
    }
    missCounter.increment();
    List<IamAclEntry> loaded = loader.get();
    List<IamAclEntry> immutable = List.copyOf(loaded);
    l1NodeEntries.put(pkey, immutable);
    return immutable;
  }

  public void invalidateNodeEntries(ChainNode node) {
    l1NodeEntries.invalidate(physical(nodeEntriesKey(node)));
    log.info("[acl-cache] invalidateNodeEntries key={}", nodeEntriesKey(node));
  }

  @SuppressWarnings("PMD.ReturnEmptyCollectionRatherThanNull")
  public List<IamAclEntry> getNodeEntriesIfCached(ChainNode node) {
    String pkey = physical(nodeEntriesKey(node));
    List<IamAclEntry> hit = l1NodeEntries.getIfPresent(pkey);
    if (hit != null) {
      l1HitCounter.increment();
      return hit;
    }
    return null;
  }

  public void putNodeEntries(ChainNode node, List<IamAclEntry> entries) {
    String key = nodeEntriesKey(node);
    List<IamAclEntry> immutable = List.copyOf(entries);
    l1NodeEntries.put(physical(key), immutable);

    if (TransactionSynchronizationManager.isActualTransactionActive()) {

      String capturedPhysicalKey = physical(key);
      TransactionSynchronizationManager.registerSynchronization(
          new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
              if (status == STATUS_ROLLED_BACK) {
                l1NodeEntries.invalidate(capturedPhysicalKey);
                log.info("[acl-cache] transaction rollback invalidation cache miss key={}", key);
              }
            }
          });
    }
  }

  public Set<String> getTeamMembers(String teamId, Supplier<Set<String>> loader) {
    String pkey = physical(teamMembersKey(teamId));
    Set<String> hit = l1TeamMembers.getIfPresent(pkey);
    if (hit != null) {
      l1HitCounter.increment();
      return hit;
    }
    missCounter.increment();
    Set<String> immutable = Set.copyOf(loader.get());
    l1TeamMembers.put(pkey, immutable);
    return immutable;
  }

  public Set<String> getUserTeams(String userId, Supplier<Set<String>> loader) {
    String pkey = physical(userTeamsKey(userId));
    Set<String> hit = l1UserTeams.getIfPresent(pkey);
    if (hit != null) {
      l1HitCounter.increment();
      return hit;
    }
    missCounter.increment();
    Set<String> immutable = Set.copyOf(loader.get());
    l1UserTeams.put(pkey, immutable);
    return immutable;
  }

  public void invalidateTeamMembers(String teamId) {
    l1TeamMembers.invalidate(physical(teamMembersKey(teamId)));
    log.info("[acl-cache] invalidateTeamMembers key={}", teamMembersKey(teamId));
  }

  public void invalidateUserTeams(String userId) {
    l1UserTeams.invalidate(physical(userTeamsKey(userId)));
    log.info("[acl-cache] invalidateUserTeams key={}", userTeamsKey(userId));
  }

  public void invalidateOnTeamMembershipChange(String userId, String teamId) {
    invalidateTeamMembers(teamId);
    invalidateUserTeams(userId);
    invalidateAllowedCategories(userId);
    log.info("[acl-cache] invalidateOnTeamMembershipChange userId={} teamId={}", userId, teamId);
  }

  public List<String> getTeamAncestors(String teamId, Supplier<List<String>> loader) {
    String pkey = physical(teamAncestorsKey(teamId));
    List<String> hit = l1TeamAncestors.getIfPresent(pkey);
    if (hit != null) {
      l1HitCounter.increment();
      return hit;
    }
    missCounter.increment();
    List<String> immutable = List.copyOf(loader.get());
    l1TeamAncestors.put(pkey, immutable);
    return immutable;
  }

  public void invalidateTeamAncestors(String teamId) {
    l1TeamAncestors.invalidate(physical(teamAncestorsKey(teamId)));
    log.info("[acl-cache] invalidateTeamAncestors key={}", teamAncestorsKey(teamId));
  }

  public String getRootTeamId(Supplier<String> loader) {
    String pkey = physical(rootTeamIdKey());
    String hit = l1RootTeamId.getIfPresent(pkey);
    if (hit != null) {
      l1HitCounter.increment();
      return hit;
    }
    missCounter.increment();
    String loaded = loader.get();
    l1RootTeamId.put(pkey, loaded);
    return loaded;
  }

  public void invalidateRootTeamId() {
    l1RootTeamId.invalidate(physical(rootTeamIdKey()));
    log.info("[acl-cache] invalidateRootTeamId key={}", rootTeamIdKey());
  }

  public void invalidateOnTeamTreeChange(Iterable<String> teamIds) {
    int count = 0;
    for (String teamId : teamIds) {
      invalidateTeamAncestors(teamId);
      count++;
    }

    invalidateRootTeamId();
    log.info("[acl-cache] invalidateOnTeamTreeChange count={}", count);
  }

  public Set<PermissionCode> getRolePerms(String roleId, Supplier<Set<PermissionCode>> loader) {
    String pkey = physical(rolePermsKey(roleId));
    Set<PermissionCode> hit = l1RolePerms.getIfPresent(pkey);
    if (hit != null) {
      l1HitCounter.increment();
      return hit;
    }
    missCounter.increment();
    Set<PermissionCode> loaded = loader.get();
    Set<PermissionCode> immutable =
        loaded.isEmpty() ? Set.of() : Set.copyOf(EnumSet.copyOf(loaded));
    l1RolePerms.put(pkey, immutable);
    return immutable;
  }

  public void invalidateRolePerms(String roleId) {
    l1RolePerms.invalidate(physical(rolePermsKey(roleId)));
    log.info("[acl-cache] invalidateRolePerms key={}", rolePermsKey(roleId));
  }

  public Set<Long> getAllowedCategories(String userId, Supplier<Set<Long>> loader) {
    String pkey = physical(allowedCategoriesKey(userId));
    Set<Long> hit = l1AllowedCategories.getIfPresent(pkey);
    if (hit != null) {
      l1HitCounter.increment();
      return hit;
    }
    missCounter.increment();
    Set<Long> immutable = Set.copyOf(loader.get());
    l1AllowedCategories.put(pkey, immutable);
    return immutable;
  }

  public void invalidateAllowedCategories(String userId) {
    l1AllowedCategories.invalidate(physical(allowedCategoriesKey(userId)));
    log.info("[acl-cache] invalidateAllowedCategories key={}", allowedCategoriesKey(userId));
  }

  public List<KbCategoryAclView> getCategoryAclView(Supplier<List<KbCategoryAclView>> loader) {
    String pkey = physical(categoryAclViewKey());
    List<KbCategoryAclView> hit = l1CategoryAclView.getIfPresent(pkey);
    if (hit != null) {
      l1HitCounter.increment();
      return hit;
    }
    missCounter.increment();
    log.info("[acl-cache] categoryAclView miss → loading from source pkey={}", pkey);
    List<KbCategoryAclView> immutable = List.copyOf(loader.get());
    l1CategoryAclView.put(pkey, immutable);
    return immutable;
  }

  public void invalidateCategoryAclView() {
    l1CategoryAclView.invalidate(physical(categoryAclViewKey()));
    log.info("[acl-cache] invalidateCategoryAclView key={}", categoryAclViewKey());
  }

  public void invalidateOnDelete(
      Iterable<ChainNode> affectedNodes, Iterable<String> affectedSubjects) {
    int nodeCount = 0;
    for (ChainNode node : affectedNodes) {
      invalidateNodeEntries(node);
      nodeCount++;
    }
    int subjectCount = 0;
    for (String userId : affectedSubjects) {
      invalidateAllowedCategories(userId);
      subjectCount++;
    }
    log.info("[acl-cache] invalidateOnDelete nodes={} subjects={}", nodeCount, subjectCount);
  }

  boolean l1Contains(ChainNode node) {
    return l1NodeEntries.getIfPresent(physical(nodeEntriesKey(node))) != null;
  }

  public void evictAllForCurrentTenant() {
    l1NodeEntries.invalidateAll();
    l1TeamMembers.invalidateAll();
    l1UserTeams.invalidateAll();
    l1TeamAncestors.invalidateAll();
    l1RootTeamId.invalidateAll();
    l1RolePerms.invalidateAll();
    l1AllowedCategories.invalidateAll();
    l1CategoryAclView.invalidateAll();
  }

  static String nodeEntriesKey(ChainNode node) {
    return "acl:node:"
        + node.scopeResourceType()
        + ":"
        + node.scopeResourceId()
        + ":"
        + node.resourceType()
        + ":"
        + node.resourceId()
        + ":entries";
  }

  private static String teamMembersKey(String teamId) {
    return "team:" + teamId + ":members";
  }

  private static String userTeamsKey(String userId) {
    return "user:" + userId + ":teams";
  }

  private static String teamAncestorsKey(String teamId) {
    return "team:" + teamId + ":ancestors";
  }

  private static String rootTeamIdKey() {
    return "team:root:id";
  }

  private static String rolePermsKey(String roleId) {
    return "role:" + roleId + ":perms";
  }

  private static String allowedCategoriesKey(String userId) {
    return userId + ":allowed-categories";
  }

  private static String categoryAclViewKey() {
    return "kb-category-acl-view";
  }

  private String physicalPrefix() {
    return "t:" + tenantContext.getCurrentTenantCode() + ":";
  }

  private String physical(String logicalKey) {
    return physicalPrefix() + logicalKey;
  }

  private static Counter counter(MeterRegistry registry, String name) {
    if (registry == null) {
      return Counter.builder(name)
          .register(new io.micrometer.core.instrument.simple.SimpleMeterRegistry());
    }
    return Counter.builder(name).register(registry);
  }
}
