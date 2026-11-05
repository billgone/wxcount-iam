/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.sdk.api.iam;

import com.wxcount.iam.sdk.enums.ChainNode;
import java.util.Map;
import java.util.Set;

public interface AclResolveTracer {

  static AclResolveTracer noop() {
    return NoopHolder.INSTANCE;
  }

  default void onEmptyChain() {

  }

  default void onPersonalSpaceOwner(String resourceType) {

  }

  default void onSuperRole(String resourceType, String roleId) {

  }

  default void onSubjects(Set<String> subjects) {

  }

  default void onBlacklistDenied(ChainNode node, String subjectType, String subjectId) {

  }

  default void onWhitelistIntersect(
      Map<String, Set<String>> intersectionBySubject, boolean hasUserDirectGrant) {

  }

  default void onMergeUserDirect(Set<String> result) {

  }

  default void onMergeTeamUnion(Set<String> result) {

  }

  final class NoopHolder {
    private static final AclResolveTracer INSTANCE = new AclResolveTracer() {};

    private NoopHolder() {}
  }
}
