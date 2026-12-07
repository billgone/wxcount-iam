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
import java.util.EnumSet;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;

@SuppressWarnings({"PMD.NPathComplexity", "PMD.UseConcurrentHashMap"})
@Slf4j
final class AclResolveCore {

  private AclResolveCore() {}

  static Set<PermissionCode> resolve(
      AclSubject currentUser, List<ChainNode> chain, String ownerUserId, Snapshot snapshot) {
    return resolve(currentUser, chain, ownerUserId, snapshot, AclResolveTracer.noop());
  }

  static Set<PermissionCode> resolve(
      AclSubject currentUser,
      List<ChainNode> chain,
      String ownerUserId,
      Snapshot snapshot,
      AclResolveTracer tracer) {

    if (chain.isEmpty()) {
      if (log.isDebugEnabled()) {
        log.debug("[acl-resolve] empty chain → ∅");
      }
      tracer.onEmptyChain();
      return Set.of();
    }

    if (isPersonalSpaceOwner(currentUser, ownerUserId)) {
      ResourceType type = ResourceType.fromString(chain.get(0).resourceType());
      log.info(
          "[acl-resolve] personal space owner short-circuit subject=USER:{} resourceType={} → full permissions",
          currentUser.subjectId(),
          type);
      tracer.onPersonalSpaceOwner(type.name());
      return immutableCopy(PermissionCode.codesOf(type));
    }

    ResourceType resourceType = ResourceType.fromString(chain.get(0).resourceType());

    Set<SubjectKey> subjects = subjectKeysOf(currentUser);
    tracer.onSubjects(subjectLabels(subjects));

    List<IamAclEntry> entries = new ArrayList<>();
    for (ChainNode node : chain) {
      entries.addAll(snapshot.entriesByNode().getOrDefault(node, List.of()));
    }

    for (IamAclEntry entry : entries) {
      if (isGrant(entry)
          && snapshot.superRoleIds().contains(entry.getRoleId())
          && subjects.contains(
              SubjectKey.of(entry.getSubjectType().name(), entry.getSubjectId()))) {
        log.info(
            "[acl-resolve] is_super hit subject={}:{} resourceType={} roleId={} → full permissions (immune to deny)",
            currentUser.subjectType(),
            currentUser.subjectId(),
            resourceType,
            entry.getRoleId());
        tracer.onSuperRole(resourceType.name(), entry.getRoleId());
        return immutableCopy(PermissionCode.codesOf(resourceType));
      }
    }

    for (IamAclEntry entry : entries) {
      if (Boolean.TRUE.equals(entry.getIsDenied())
          && subjects.contains(
              SubjectKey.of(entry.getSubjectType().name(), entry.getSubjectId()))) {
        log.info(
            "[acl-resolve] blacklist short-circuit subject={}:{} denySubject={}:{} resourceType={} → ∅",
            currentUser.subjectType(),
            currentUser.subjectId(),
            entry.getSubjectType(),
            entry.getSubjectId(),
            resourceType);
        tracer.onBlacklistDenied(
            nodeKeyOf(entry), entry.getSubjectType().name(), entry.getSubjectId());
        return Set.of();
      }
    }

    Map<SubjectKey, List<IamAclEntry>> grantsBySubject = new LinkedHashMap<>();
    boolean hasUserDirectGrant = false;
    for (IamAclEntry entry : entries) {
      if (Boolean.TRUE.equals(entry.getIsDenied())) {
        continue;
      }
      SubjectKey key = SubjectKey.of(entry.getSubjectType().name(), entry.getSubjectId());
      if (!subjects.contains(key)) {
        continue;
      }
      grantsBySubject.computeIfAbsent(key, k -> new ArrayList<>()).add(entry);
      if (AclSubject.TYPE_USER.equals(key.type())) {
        hasUserDirectGrant = true;
      }
    }

    Map<String, Set<String>> intersectionBySubject = new LinkedHashMap<>();
    for (Map.Entry<SubjectKey, List<IamAclEntry>> e : grantsBySubject.entrySet()) {
      intersectionBySubject.put(
          subjectLabel(e.getKey()),
          codeNames(intersectTypeCodes(e.getValue(), snapshot.roleCodes(), resourceType)));
    }
    tracer.onWhitelistIntersect(intersectionBySubject, hasUserDirectGrant);

    Set<PermissionCode> result;
    if (AclSubject.TYPE_USER.equals(currentUser.subjectType()) && hasUserDirectGrant) {
      SubjectKey userKey = SubjectKey.of(AclSubject.TYPE_USER, currentUser.subjectId());
      result = codesOfNames(intersectionBySubject.getOrDefault(subjectLabel(userKey), Set.of()));
      if (log.isDebugEnabled()) {
        log.debug(
            "[acl-resolve] USER direct grant priority subject=USER:{} intersection={} (no fallback to TEAM)",
            currentUser.subjectId(),
            result);
      }
      tracer.onMergeUserDirect(codeNames(result));
    } else {
      Set<String> mergedNames = new HashSet<>();
      for (Set<String> intersection : intersectionBySubject.values()) {
        mergedNames.addAll(intersection);
      }
      result = codesOfNames(mergedNames);
      if (log.isDebugEnabled()) {
        log.debug(
            "[acl-resolve] TEAM/CLIENT union subject={}:{} result={}",
            currentUser.subjectType(),
            currentUser.subjectId(),
            result);
      }
      tracer.onMergeTeamUnion(codeNames(result));
    }
    return immutableCopy(result);
  }

  private static boolean isPersonalSpaceOwner(AclSubject currentUser, String ownerUserId) {
    return AclSubject.TYPE_USER.equals(currentUser.subjectType())
        && ownerUserId != null
        && ownerUserId.equals(currentUser.subjectId());
  }

  private static Set<PermissionCode> intersectTypeCodes(
      List<IamAclEntry> grants,
      Map<String, Set<PermissionCode>> roleCodes,
      ResourceType resourceType) {
    if (grants == null || grants.isEmpty()) {
      return Set.of();
    }
    Set<PermissionCode> intersection = null;
    for (IamAclEntry grant : grants) {
      Set<PermissionCode> codesOfRole = roleCodes.getOrDefault(grant.getRoleId(), Set.of());
      Set<PermissionCode> typeCodes = EnumSet.noneOf(PermissionCode.class);
      for (PermissionCode code : codesOfRole) {
        if (code.getResourceType() == resourceType) {
          typeCodes.add(code);
        }
      }
      if (intersection == null) {
        intersection = typeCodes;
      } else {
        intersection.retainAll(typeCodes);
      }
      if (intersection.isEmpty()) {
        return Set.of();
      }
    }
    return intersection == null ? Set.of() : intersection;
  }

  private static Set<SubjectKey> subjectKeysOf(AclSubject currentUser) {
    Set<SubjectKey> keys = new HashSet<>();
    keys.add(SubjectKey.of(currentUser.subjectType(), currentUser.subjectId()));
    if (AclSubject.TYPE_USER.equals(currentUser.subjectType())) {
      for (String teamId : currentUser.teamIds()) {
        keys.add(SubjectKey.of(SubjectType.TEAM.name(), teamId));
      }
    }
    return keys;
  }

  private static Set<String> subjectLabels(Set<SubjectKey> keys) {
    Set<String> labels = new HashSet<>();
    for (SubjectKey key : keys) {
      labels.add(subjectLabel(key));
    }
    return labels;
  }

  private static String subjectLabel(SubjectKey key) {
    return key.type() + ":" + key.id();
  }

  private static ChainNode nodeKeyOf(IamAclEntry entry) {
    return new ChainNode(
        entry.getScopeResourceType(),
        entry.getScopeResourceId(),
        entry.getResourceType().name(),
        entry.getResourceId());
  }

  private static Set<PermissionCode> immutableCopy(Set<PermissionCode> codes) {
    if (codes.isEmpty()) {
      return Set.of();
    }
    return Set.copyOf(codes);
  }

  static Set<String> codeNames(Set<PermissionCode> codes) {
    Set<String> names = new HashSet<>(codes.size());
    for (PermissionCode code : codes) {
      names.add(code.name());
    }
    return names;
  }

  private static Set<PermissionCode> codesOfNames(Set<String> names) {
    if (names.isEmpty()) {
      return Set.of();
    }
    Set<PermissionCode> codes = EnumSet.noneOf(PermissionCode.class);
    for (String name : names) {
      codes.add(PermissionCode.fromString(name));
    }
    return codes;
  }

  static boolean isGrant(IamAclEntry entry) {
    return !Boolean.TRUE.equals(entry.getIsDenied()) && entry.getRoleId() != null;
  }

  static Set<String> directAnchorRoleIds(Collection<IamAclEntry> subjectEntries) {
    Set<String> roleIds = new HashSet<>();
    for (IamAclEntry entry : subjectEntries) {
      if (ChainNode.TYPE_ANCHOR_ID.equals(entry.getResourceId()) && isGrant(entry)) {
        roleIds.add(entry.getRoleId());
      }
    }
    return roleIds;
  }

  static Set<PermissionCode> unionCodesOfRoles(
      Set<String> roleIds, Map<String, Set<PermissionCode>> roleCodes) {
    Set<PermissionCode> result = EnumSet.noneOf(PermissionCode.class);
    for (String roleId : roleIds) {
      result.addAll(roleCodes.getOrDefault(roleId, Set.of()));
    }
    return result;
  }

  private record SubjectKey(String type, String id) {
    static SubjectKey of(String type, String id) {
      return new SubjectKey(type, id);
    }
  }

  record Snapshot(
      Map<ChainNode, List<IamAclEntry>> entriesByNode,
      Map<String, Set<PermissionCode>> roleCodes,
      Set<String> superRoleIds) {
    static Snapshot empty() {
      return new Snapshot(Map.of(), Map.of(), Set.of());
    }
  }
}
