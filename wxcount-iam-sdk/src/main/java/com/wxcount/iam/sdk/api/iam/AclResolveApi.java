/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.sdk.api.iam;

import com.wxcount.iam.sdk.dto.iam.acl.ResolveBatchRequest;
import com.wxcount.iam.sdk.dto.iam.acl.ResolveRequest;
import com.wxcount.iam.sdk.dto.iam.acl.ResolveResponse;
import com.wxcount.iam.sdk.dto.iam.acl.ResolveViewsRequest;
import com.wxcount.iam.sdk.dto.iam.acl.ResolveViewsResponse;
import com.wxcount.iam.sdk.dto.iam.acl.VisibleCategoriesRequest;
import com.wxcount.iam.sdk.dto.iam.acl.VisibleCategoriesResponse;
import java.util.List;

public interface AclResolveApi {

  ResolveResponse resolve(ResolveRequest request);

  List<ResolveResponse> resolveBatch(ResolveBatchRequest request);

  VisibleCategoriesResponse resolveVisibleCategories(VisibleCategoriesRequest request);

  ResolveViewsResponse resolveViews(ResolveViewsRequest request);
}
