/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.acl;

import com.wxcount.iam.sdk.api.iam.IamTeamChainApi;
import com.wxcount.iam.sdk.api.kb.KbCategoryAclViewApi.KbCategoryAclView;
import com.wxcount.iam.sdk.enums.ChainNode;
import java.util.ArrayList;
import java.util.List;

public final class KbCategoryChainAssembler {

  private KbCategoryChainAssembler() {}

  public static List<ChainNode> build(KbCategoryAclView view, IamTeamChainApi teamChainApi) {
    List<ChainNode> chain = new ArrayList<>();

    String[] labels = view.path().split("\\.");
    for (int i = labels.length - 1; i >= 0; i--) {

      chain.add(ChainNode.instance(ResourceType.KB_CATEGORY.name(), labels[i]));
    }

    if (view.effectiveOwnerTeamId() != null) {
      List<String> teamAncestorIds = teamChainApi.getAncestorTeamIds(view.effectiveOwnerTeamId());
      for (String teamId : teamAncestorIds) {
        chain.add(ChainNode.scoped(teamId, ResourceType.KB_CATEGORY.name()));
      }
    }

    chain.add(ChainNode.instance(ResourceType.IAM_TEAM.name(), teamChainApi.getRootTeamId()));
    return chain;
  }
}
