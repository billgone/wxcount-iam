/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.acl;

import com.wxcount.common.error.SystemErrorCode;
import com.wxcount.common.exception.SystemException;
import com.wxcount.iam.sdk.api.kb.KbCategoryAclViewApi;
import com.wxcount.iam.sdk.api.kb.KbOwnershipQueryApi;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;

@Component
public class PulledViewKbOwnershipQuery implements KbOwnershipQueryApi {

  private final ObjectProvider<KbCategoryAclViewApi> viewApiProvider;

  public PulledViewKbOwnershipQuery(ObjectProvider<KbCategoryAclViewApi> viewApiProvider) {
    this.viewApiProvider = viewApiProvider;
  }

  @Override
  public boolean hasOwnedCategory(String teamId) {
    KbCategoryAclViewApi remoteViews = viewApiProvider.getIfAvailable();
    if (remoteViews == null) {

      throw new SystemException(
          SystemErrorCode.INTERNAL_ERROR,
          "KB_CATEGORY view channel missing (wxcount.iam.acl.kb-category-view.enabled=false?) — "
              + "team-delete KB ownership check unavailable, fail-closed refuse to release teamId="
              + teamId);
    }
    return remoteViews.listAllForAcl().stream()
        .anyMatch(v -> teamId.equals(v.ownerTeamId()) || teamId.equals(v.effectiveOwnerTeamId()));
  }
}
