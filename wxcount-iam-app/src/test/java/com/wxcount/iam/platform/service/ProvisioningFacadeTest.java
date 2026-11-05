/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.service;

import com.wxcount.iam.platform.entity.PltProvisioningRequest;
import com.wxcount.iam.platform.entity.PltProvisioningRequest.RequestType;
import com.wxcount.iam.platform.entity.PltProvisioningRequest.Status;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import tools.jackson.databind.JsonNode;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProvisioningFacadeTest {

  @Mock private ProvisioningService provisioningService;

  private ProvisioningFacade facade;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
    facade = new ProvisioningFacade(provisioningService);
  }

  @Test
  @DisplayName("createProvisioningRequest: 委托给 service")
  void createProvisioningRequest_delegates() {
    JsonNode payload = mock(JsonNode.class);
    PltProvisioningRequest expected = new PltProvisioningRequest();
    expected.setId(1L);
    expected.setStatus(Status.PENDING);
    when(provisioningService.createProvisioningRequest(
            1L, "guolian", "Guolian", RequestType.CREATE_TENANT, payload))
        .thenReturn(expected);

    PltProvisioningRequest result =
        facade.createProvisioningRequest(
            1L, "guolian", "Guolian", RequestType.CREATE_TENANT, payload);

    assertSame(expected, result);
    assertEquals(Status.PENDING, result.getStatus());
    verify(provisioningService)
        .createProvisioningRequest(1L, "guolian", "Guolian", RequestType.CREATE_TENANT, payload);
  }

  @Test
  @DisplayName("approveProvisioningRequest: 委托给 service")
  void approveProvisioningRequest_delegates() {
    PltProvisioningRequest expected = new PltProvisioningRequest();
    expected.setId(1L);
    expected.setStatus(Status.APPROVED);
    when(provisioningService.approveProvisioningRequest(1L, 2L)).thenReturn(expected);

    PltProvisioningRequest result = facade.approveProvisioningRequest(1L, 2L);

    assertEquals(Status.APPROVED, result.getStatus());
    verify(provisioningService).approveProvisioningRequest(1L, 2L);
  }

  @Test
  @DisplayName("rejectProvisioningRequest: 委托给 service")
  void rejectProvisioningRequest_delegates() {
    PltProvisioningRequest expected = new PltProvisioningRequest();
    expected.setId(1L);
    expected.setStatus(Status.REJECTED);
    when(provisioningService.rejectProvisioningRequest(1L, 2L, "reason")).thenReturn(expected);

    PltProvisioningRequest result = facade.rejectProvisioningRequest(1L, 2L, "reason");

    assertEquals(Status.REJECTED, result.getStatus());
    verify(provisioningService).rejectProvisioningRequest(1L, 2L, "reason");
  }

  @Test
  @DisplayName("updateProvisioningRequestStatus: 委托给 service")
  void updateProvisioningRequestStatus_delegates() {
    PltProvisioningRequest expected = new PltProvisioningRequest();
    expected.setId(1L);
    expected.setStatus(Status.IN_PROGRESS);
    when(provisioningService.updateProvisioningRequestStatus(1L, Status.IN_PROGRESS, 3, null))
        .thenReturn(expected);

    PltProvisioningRequest result =
        facade.updateProvisioningRequestStatus(1L, Status.IN_PROGRESS, 3, null);

    assertEquals(Status.IN_PROGRESS, result.getStatus());
    verify(provisioningService).updateProvisioningRequestStatus(1L, Status.IN_PROGRESS, 3, null);
  }

  @Test
  @DisplayName("getProvisioningRequest: 委托给 service")
  void getProvisioningRequest_delegates() {
    PltProvisioningRequest expected = new PltProvisioningRequest();
    expected.setId(1L);
    when(provisioningService.getProvisioningRequest(1L)).thenReturn(expected);

    PltProvisioningRequest result = facade.getProvisioningRequest(1L);

    assertEquals(1L, result.getId());
    verify(provisioningService).getProvisioningRequest(1L);
  }

  @Test
  @DisplayName("listProvisioningRequests: 按状态过滤")
  void listProvisioningRequests_byStatus() {
    PltProvisioningRequest req = new PltProvisioningRequest();
    when(provisioningService.listProvisioningRequests(Status.PENDING, null))
        .thenReturn(List.of(req));

    List<PltProvisioningRequest> result = facade.listProvisioningRequests(Status.PENDING, null);

    assertEquals(1, result.size());
    verify(provisioningService).listProvisioningRequests(Status.PENDING, null);
  }

  @Test
  @DisplayName("listProvisioningRequests: 无过滤 → 返回全部")
  void listProvisioningRequests_noFilter() {
    PltProvisioningRequest req1 = new PltProvisioningRequest();
    PltProvisioningRequest req2 = new PltProvisioningRequest();
    when(provisioningService.listProvisioningRequests(null, null)).thenReturn(List.of(req1, req2));

    List<PltProvisioningRequest> result = facade.listProvisioningRequests(null, null);

    assertEquals(2, result.size());
    verify(provisioningService).listProvisioningRequests(null, null);
  }
}
