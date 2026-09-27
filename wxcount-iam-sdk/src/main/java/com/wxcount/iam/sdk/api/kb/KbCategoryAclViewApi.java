package com.wxcount.iam.sdk.api.kb;

import java.util.List;

public interface KbCategoryAclViewApi {

  List<KbCategoryAclView> listAllForAcl();

  record KbCategoryAclView(Long id, String path, String effectiveOwnerTeamId, String ownerUserId) {}
}
