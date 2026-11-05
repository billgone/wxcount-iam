/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.entity;

import com.wxcount.common.exception.SystemException;
import com.wxcount.iam.platform.error.PlatformErrorCode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PltProvisioningRequestDriftTest {

  @Test
  @DisplayName("Status.fromDbValue 合法值返回对应 enum")
  void status_fromDbValue_valid() throws Exception {
    for (PltProvisioningRequest.Status s : PltProvisioningRequest.Status.values()) {
      assertEquals(s, invokeStatusFromDbValue(s.getDbValue()));
    }
  }

  @Test
  @DisplayName("Status.fromDbValue null 返回 null")
  void status_fromDbValue_null() throws Exception {
    assertNull(invokeStatusFromDbValue(null));
  }

  @Test
  @DisplayName("Status.fromDbValue 漂移值抛 SystemException(PLT-5001) 503")
  void status_fromDbValue_drift() throws Exception {
    SystemException ex =
        assertThrows(
            SystemException.class, () -> invokeStatusFromDbValue("future_status_added_in_v2"));
    assertEquals("PLT-5001", ex.getErrorCode().code());
    assertEquals(503, ex.getErrorCode().httpStatus());
    assertEquals(PlatformErrorCode.PROVISIONING_REQUEST_DRIFT_DETECTED, ex.getErrorCode());
    assertTrue(
        ex.getMessage().contains("future_status_added_in_v2"),
        "overrideMessage 应含原始漂移值便于排查: " + ex.getMessage());
  }

  @Test
  @DisplayName("RequestType.fromDbValue 合法值返回对应 enum")
  void requestType_fromDbValue_valid() throws Exception {
    for (PltProvisioningRequest.RequestType t : PltProvisioningRequest.RequestType.values()) {
      assertEquals(t, invokeRequestTypeFromDbValue(t.getDbValue()));
    }
  }

  @Test
  @DisplayName("RequestType.fromDbValue 漂移值抛 SystemException(PLT-5001) 503")
  void requestType_fromDbValue_drift() throws Exception {
    SystemException ex =
        assertThrows(
            SystemException.class, () -> invokeRequestTypeFromDbValue("future_type_added_in_v2"));
    assertEquals("PLT-5001", ex.getErrorCode().code());
    assertEquals(503, ex.getErrorCode().httpStatus());
  }

  private static PltProvisioningRequest.Status invokeStatusFromDbValue(String db) throws Exception {
    java.lang.reflect.Method m =
        PltProvisioningRequest.Status.class.getDeclaredMethod("fromDbValue", String.class);
    m.setAccessible(true);
    try {
      return (PltProvisioningRequest.Status) m.invoke(null, db);
    } catch (java.lang.reflect.InvocationTargetException e) {

      if (e.getCause() instanceof RuntimeException re) throw re;
      throw e;
    }
  }

  private static PltProvisioningRequest.RequestType invokeRequestTypeFromDbValue(String db)
      throws Exception {
    java.lang.reflect.Method m =
        PltProvisioningRequest.RequestType.class.getDeclaredMethod("fromDbValue", String.class);
    m.setAccessible(true);
    try {
      return (PltProvisioningRequest.RequestType) m.invoke(null, db);
    } catch (java.lang.reflect.InvocationTargetException e) {
      if (e.getCause() instanceof RuntimeException re) throw re;
      throw e;
    }
  }
}
