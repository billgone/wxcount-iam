/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.position;

import com.wxcount.common.page.PageQuery;
import com.wxcount.common.page.PageResult;
import com.wxcount.iam.sdk.dto.iam.position.PositionCreateRequest;
import com.wxcount.iam.sdk.dto.iam.position.PositionResponse;
import com.wxcount.iam.sdk.dto.iam.position.PositionUpdateRequest;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PositionFacadeTest {

  private PositionService service;
  private PositionFacade facade;

  @BeforeEach
  void setUp() {
    service = mock(PositionService.class);
    facade = new PositionFacade(service);
  }

  @Test
  @DisplayName("create：委托 code/name/description 并映射 SDK 响应")
  void create_delegatesAndMaps() {
    PositionCreateRequest req = new PositionCreateRequest("p1", "Pos1", "desc");
    when(service.create("p1", "Pos1", "desc"))
        .thenReturn(new PositionResponse("1", "p1", "Pos1", "desc"));

    com.wxcount.iam.sdk.dto.iam.position.PositionResponse r = facade.create(req);

    verify(service).create("p1", "Pos1", "desc");
    assertEquals("1", r.id());
    assertEquals("p1", r.code());
    assertEquals("desc", r.description());
  }

  @Test
  @DisplayName("update：委托 id+code/name/description 并映射")
  void update_delegatesAndMaps() {
    PositionUpdateRequest req = new PositionUpdateRequest("p2", "Pos2", "d2");
    when(service.update("2", "p2", "Pos2", "d2"))
        .thenReturn(new PositionResponse("2", "p2", "Pos2", "d2"));

    com.wxcount.iam.sdk.dto.iam.position.PositionResponse r = facade.update("2", req);

    verify(service).update("2", "p2", "Pos2", "d2");
    assertEquals("2", r.id());
  }

  @Test
  @DisplayName("delete：委托 id")
  void delete_delegates() {
    facade.delete("3");
    verify(service).delete("3");
  }

  @Test
  @DisplayName("get：委托 id 并映射")
  void get_delegatesAndMaps() {
    when(service.get("4")).thenReturn(new PositionResponse("4", "p4", "P4", "d4"));
    com.wxcount.iam.sdk.dto.iam.position.PositionResponse r = facade.get("4");
    verify(service).get("4");
    assertEquals("4", r.id());
  }

  @Test
  @DisplayName("list：正常 page=2/size=10 直接委托，Pageable 用 page-1，结果 0-based→1-based")
  void list_normalPaging() {
    Page<PositionResponse> springPage =
        mockPage(List.of(new PositionResponse("5", "p5", "P5", "d5")), 1, 10, 30L);
    when(service.list(eq("kw"), any(Pageable.class))).thenReturn(springPage);

    PageResult<com.wxcount.iam.sdk.dto.iam.position.PositionResponse> r =
        facade.list("kw", new PageQuery(2, 10, null, null));

    ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
    verify(service).list(eq("kw"), captor.capture());
    assertEquals(1, captor.getValue().getPageNumber());
    assertEquals(10, captor.getValue().getPageSize());

    assertEquals(1, r.content().size());
    assertEquals("5", r.content().get(0).id());
    assertEquals(2, r.page());
    assertEquals(10, r.size());
    assertEquals(30L, r.totalElements());
  }

  @Test
  @DisplayName("list：page<=0 回落 1，size<=0 回落 20")
  void list_nonPositivePagingFallsBackToDefaults() {
    Page<PositionResponse> springPage = mockPage(List.of(), 0, 20, 0L);
    when(service.list(eq(null), any(Pageable.class))).thenReturn(springPage);

    PageResult<com.wxcount.iam.sdk.dto.iam.position.PositionResponse> r =
        facade.list(null, new PageQuery(0, 0, null, null));

    ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
    verify(service).list(eq(null), captor.capture());
    assertEquals(0, captor.getValue().getPageNumber());
    assertEquals(20, captor.getValue().getPageSize());
    assertEquals(1, r.page());
    assertEquals(20, r.size());
  }

  @Test
  @DisplayName("list：负值同样回落（page=-3/size=-5 → 1/20）")
  void list_negativePagingFallsBackToDefaults() {
    Page<PositionResponse> springPage = mockPage(List.of(), 0, 20, 0L);
    when(service.list(any(), any(Pageable.class))).thenReturn(springPage);

    facade.list("kw", new PageQuery(-3, -5, null, null));

    ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
    verify(service).list(eq("kw"), captor.capture());
    assertEquals(0, captor.getValue().getPageNumber());
    assertEquals(20, captor.getValue().getPageSize());
  }

  @SuppressWarnings("unchecked")
  private static <T> Page<T> mockPage(List<T> content, int number, int size, long total) {
    Page<T> page = mock(Page.class);
    when(page.getContent()).thenReturn(content);
    when(page.getNumber()).thenReturn(number);
    when(page.getSize()).thenReturn(size);
    when(page.getTotalElements()).thenReturn(total);
    return page;
  }
}
