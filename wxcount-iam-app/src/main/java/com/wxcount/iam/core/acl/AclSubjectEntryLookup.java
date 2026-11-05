/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.acl;

import com.wxcount.iam.core.entity.IamAclEntry;
import java.util.Collection;
import java.util.List;
import java.util.Set;

public interface AclSubjectEntryLookup {

  List<IamAclEntry> findEntriesBySubjects(String userId, Set<String> teamIds);

  List<IamAclEntry> findEntriesByUsersAndTeams(Collection<String> userIds, Set<String> teamIds);
}
