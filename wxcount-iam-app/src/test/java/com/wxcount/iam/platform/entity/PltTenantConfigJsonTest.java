/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.entity;

import java.lang.reflect.Field;
import java.util.Arrays;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PltTenantConfigJsonTest {

  private static java.util.List<String> fieldNames() {
    return Arrays.stream(PltTenant.class.getDeclaredFields()).map(Field::getName).toList();
  }

  @Test
  @DisplayName("PltTenant 不含 configJson 字段（iter1-1 删除）")
  void pltTenant_hasNoConfigJsonField() {
    assertFalse(
        fieldNames().contains("configJson"), "PltTenant 不应含 configJson 字段: " + fieldNames());
  }

  @Test
  @DisplayName("PltTenant 保留 brandConfig / billingPlan，不含五件套字段（M1-P7 切段）")
  void pltTenant_keepsBrandConfigAndBillingPlan() {
    var names = fieldNames();
    assertTrue(names.contains("brandConfig"), names.toString());
    assertTrue(names.contains("billingPlan"), names.toString());
    var removed =
        names.stream()
            .filter(
                n ->
                    n.equals("dbSchema")
                        || n.equals("esIndexPrefix")
                        || n.equals("minioBucket")
                        || n.equals("redisPrefix")
                        || n.equals("hatchetTenantKey")
                        || n.equals("hatchetTenantId")
                        || n.equals("hatchetToken"))
            .toList();
    assertTrue(removed.isEmpty(), "PltTenant 不应再有五件套字段（已迁 TangkaInfraLocation）: " + removed);
  }
}
