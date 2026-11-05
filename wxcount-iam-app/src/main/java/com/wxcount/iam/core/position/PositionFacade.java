/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.position;

import com.wxcount.common.page.PageQuery;
import com.wxcount.common.page.PageResult;
import com.wxcount.iam.sdk.api.iam.PositionApi;
import com.wxcount.iam.sdk.dto.iam.position.PositionCreateRequest;
import com.wxcount.iam.sdk.dto.iam.position.PositionUpdateRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PositionFacade implements PositionApi {

  private final PositionService positionService;

  public PositionFacade(PositionService positionService) {
    this.positionService = positionService;
  }

  @Override
  @Transactional("iamTransactionManager")
  public com.wxcount.iam.sdk.dto.iam.position.PositionResponse create(
      PositionCreateRequest request) {
    return positionService.create(request.code(), request.name(), request.description());
  }

  @Override
  @Transactional("iamTransactionManager")
  public com.wxcount.iam.sdk.dto.iam.position.PositionResponse update(
      String id, PositionUpdateRequest request) {
    return positionService.update(id, request.code(), request.name(), request.description());
  }

  @Override
  @Transactional("iamTransactionManager")
  public void delete(String id) {
    positionService.delete(id);
  }

  @Override
  @Transactional(value = "iamTransactionManager", readOnly = true)
  public PageResult<com.wxcount.iam.sdk.dto.iam.position.PositionResponse> list(
      String keyword, PageQuery query) {
    int page = query.page() <= 0 ? 1 : query.page();
    int size = query.size() <= 0 ? 20 : query.size();
    Pageable pageable = PageRequest.of(page - 1, size);
    Page<com.wxcount.iam.sdk.dto.iam.position.PositionResponse> p =
        positionService.list(keyword, pageable);
    return PageResult.fromSpringPage(
        p.getContent(), p.getNumber(), p.getSize(), p.getTotalElements());
  }

  @Override
  @Transactional(value = "iamTransactionManager", readOnly = true)
  public com.wxcount.iam.sdk.dto.iam.position.PositionResponse get(String id) {
    return positionService.get(id);
  }
}
