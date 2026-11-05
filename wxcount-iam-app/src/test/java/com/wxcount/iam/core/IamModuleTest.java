/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class IamModuleTest {

  @Test
  void packagePathShouldExist() {
    assertNotNull(IamModuleTest.class.getPackage());
    assertEquals("com.wxcount.iam.core", IamModuleTest.class.getPackageName());
  }
}
