/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.sdk.dto.iam.team;

import java.util.ArrayList;
import java.util.List;

public record TeamTreeNodeResponse(
    String id,
    String code,
    String name,
    String parentId,
    String path,
    Boolean isBuiltin,
    List<TeamTreeNodeResponse> children) {

  public static TeamTreeNodeResponse leaf(
      String id, String code, String name, String parentId, String path, Boolean isBuiltin) {
    return new TeamTreeNodeResponse(id, code, name, parentId, path, isBuiltin, List.of());
  }

  public TeamTreeNodeResponse withChild(TeamTreeNodeResponse child) {
    List<TeamTreeNodeResponse> newChildren = new ArrayList<>(this.children);
    newChildren.add(child);
    return new TeamTreeNodeResponse(
        this.id, this.code, this.name, this.parentId, this.path, this.isBuiltin, newChildren);
  }
}
