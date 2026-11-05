/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.sdk.api.iam;

import java.util.Set;

public record AclSubject(String subjectType, String subjectId, Set<String> teamIds) {

  public static final String TYPE_USER = "USER";

  public static final String TYPE_CLIENT = "CLIENT";

  public static AclSubject user(String userId, Set<String> teamIds) {
    return new AclSubject(TYPE_USER, userId, teamIds == null ? Set.of() : Set.copyOf(teamIds));
  }

  public static AclSubject client(String clientId) {
    return new AclSubject(TYPE_CLIENT, clientId, Set.of());
  }
}
