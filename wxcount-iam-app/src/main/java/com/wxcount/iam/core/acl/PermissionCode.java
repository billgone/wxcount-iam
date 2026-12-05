/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.acl;

import com.wxcount.common.exception.SystemException;
import com.wxcount.iam.sdk.error.IamErrorCode;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public enum PermissionCode {

  KB_CATEGORY_READ(ResourceType.KB_CATEGORY),
  KB_CATEGORY_WRITE(ResourceType.KB_CATEGORY),
  KB_CATEGORY_ADMIN(ResourceType.KB_CATEGORY),
  KB_CATEGORY_DELETE(ResourceType.KB_CATEGORY),

  IAM_USER_VIEW(ResourceType.IAM_USER),
  IAM_USER_INVITE(ResourceType.IAM_USER),
  IAM_USER_MANAGE(ResourceType.IAM_USER),
  IAM_USER_RESET_PASSWORD(ResourceType.IAM_USER),

  IAM_TEAM_VIEW(ResourceType.IAM_TEAM),
  IAM_TEAM_MANAGE(ResourceType.IAM_TEAM),
  IAM_TEAM_MEMBER_MANAGE(ResourceType.IAM_TEAM),

  IAM_POSITION_VIEW(ResourceType.IAM_POSITION),
  IAM_POSITION_MANAGE(ResourceType.IAM_POSITION),

  IAM_ROLE_VIEW(ResourceType.IAM_ROLE),
  IAM_ROLE_MANAGE(ResourceType.IAM_ROLE),

  SYS_CONFIG_VIEW(ResourceType.SYS_CONFIG),
  SYS_CONFIG_LLM_MANAGE(ResourceType.SYS_CONFIG),
  SYS_CONFIG_SSO_MANAGE(ResourceType.SYS_CONFIG),
  SYS_CONFIG_TOGGLE_MANAGE(ResourceType.SYS_CONFIG),
  SYS_CONFIG_QUOTA_VIEW(ResourceType.SYS_CONFIG),

  OAUTH2_CLIENT_VIEW(ResourceType.OAUTH2_CLIENT),
  OAUTH2_CLIENT_MANAGE(ResourceType.OAUTH2_CLIENT),
  OAUTH2_CLIENT_ROTATE_SECRET(ResourceType.OAUTH2_CLIENT);

  private final ResourceType resourceType;

  public static final Set<PermissionCode> ALL_CODES =
      Set.copyOf(EnumSet.allOf(PermissionCode.class));

  PermissionCode(ResourceType resourceType) {
    this.resourceType = resourceType;
  }

  public ResourceType getResourceType() {
    return resourceType;
  }

  public static Set<PermissionCode> codesOf(ResourceType type) {
    Set<PermissionCode> result = EnumSet.noneOf(PermissionCode.class);
    for (PermissionCode c : values()) {
      if (c.resourceType == type) {
        result.add(c);
      }
    }
    return result;
  }

  public static PermissionCode fromString(String code) {
    for (PermissionCode c : values()) {
      if (c.name().equals(code)) {
        return c;
      }
    }
    throw new SystemException(
        IamErrorCode.FIELD_DRIFT_DETECTED, "Unknown permission_code value: " + code);
  }

  public static List<String> sortedNames(Collection<PermissionCode> codes) {
    return codes.stream()
        .map(PermissionCode::name)
        .sorted()
        .collect(Collectors.toCollection(ArrayList::new));
  }
}
