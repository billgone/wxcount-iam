/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.acl;

import com.wxcount.iam.core.entity.IamAclEntry;
import com.wxcount.iam.sdk.enums.ChainNode;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

public interface AclEntryLookup {

  List<IamAclEntry> findEntriesByNodes(Collection<ChainNode> nodes);

  Map<String, Set<PermissionCode>> findRoleCodes(Collection<String> roleIds);

  Set<String> findSuperRoleIds(Collection<String> roleIds);
}
