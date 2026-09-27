package com.wxcount.iam.sdk.api.iam;

public interface AclKbRootBootstrapApi {

  String resolvePrimaryTeamId(String userId);

  void grantCreatorManager(String creatorUserId, String kbRootCategoryId);
}
