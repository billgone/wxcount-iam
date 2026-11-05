/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.sdk.api.iam;

import com.wxcount.common.page.PageQuery;
import com.wxcount.common.page.PageResult;
import com.wxcount.iam.sdk.dto.iam.position.PositionCreateRequest;
import com.wxcount.iam.sdk.dto.iam.position.PositionResponse;
import com.wxcount.iam.sdk.dto.iam.position.PositionUpdateRequest;

public interface PositionApi {

  PositionResponse create(PositionCreateRequest request);

  PositionResponse update(String id, PositionUpdateRequest request);

  void delete(String id);

  PageResult<PositionResponse> list(String keyword, PageQuery query);

  PositionResponse get(String id);
}
