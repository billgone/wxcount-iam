package com.wxcount.iam.sdk.api.iam;

public interface AclCascadeApi {

  int softDeleteByResource(String resourceType, String resourceId);

  int restoreByResource(String resourceType, String resourceId);
}
