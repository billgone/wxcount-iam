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
          "KB_CATEGORY 视图通道缺席（wxcount.iam.acl.kb-category-view.enabled=false？）——"
              + "删团队 KB 占有校验不可用，fail-closed 拒绝放行 teamId="
              + teamId);
    }
    return remoteViews.listAllForAcl().stream()
        .anyMatch(v -> teamId.equals(v.ownerTeamId()) || teamId.equals(v.effectiveOwnerTeamId()));
  }
}
