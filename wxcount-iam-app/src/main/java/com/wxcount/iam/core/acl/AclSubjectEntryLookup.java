/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MIT
 */
package com.wxcount.iam.core.acl;

import com.wxcount.iam.core.entity.IamAclEntry;
import java.util.List;
import java.util.Set;

public interface AclSubjectEntryLookup {

  List<IamAclEntry> findEntriesBySubjects(String userId, Set<String> teamIds);
}
