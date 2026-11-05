/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.sdk.api.iam;

import com.wxcount.iam.sdk.enums.ChainNode;
import java.util.List;
import java.util.Map;
import java.util.Set;

public interface AclResolver {

  Set<String> resolve(AclSubject currentUser, List<ChainNode> chain, String ownerUserId);

  Map<Long, Set<String>> resolveBatch(
      AclSubject currentUser, Map<Long, List<ChainNode>> chains, Map<Long, String> ownerUserIds);

  Set<Long> findAllowedCategories(AclSubject currentUser);
}
