/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.entity;

import java.io.InputStream;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PltTenantDriftTest {

  private static final List<String> REMOVED_COLUMNS =
      List.of(
          "db_schema",
          "es_index_prefix",
          "minio_bucket",
          "redis_prefix",
          "hatchet_tenant_key",
          "hatchet_tenant_id",
          "hatchet_token");

  private static final String PLT_TENANT_MIGRATION =
      "db/migration/shared/V001.003__init_plt_tenant.sql";

  private static final String INFRA_LOCATION_MIGRATION =
      "db/migration/shared/V001.023__init_tangka_infra_location.sql";

  @Test
  @DisplayName("plt_tenant 迁移不再含五件套列（M1-P7 切段，防回迁漂移）")
  void pltTenantMigration_hasNoInfraLocationColumns() throws Exception {
    String sql = readMigrationScript(PLT_TENANT_MIGRATION);
    List<String> leaked = REMOVED_COLUMNS.stream().filter(sql::contains).toList();
    assertTrue(
        leaked.isEmpty(), "plt_tenant 迁移不应再含五件套列（已迁 tangka_infra_location/V001.023）: " + leaked);
  }

  @Test
  @DisplayName("PltTenant 实体不再有五件套字段")
  void pltTenantEntity_hasNoInfraLocationFields() {
    List<String> leaked =
        REMOVED_COLUMNS.stream()
            .map(PltTenantDriftTest::javaFieldName)
            .filter(PltTenantDriftTest::hasField)
            .toList();
    assertTrue(leaked.isEmpty(), "PltTenant 不应再有五件套字段: " + leaked);
  }

  @Test
  @DisplayName("TangkaInfraLocation 实体 @Column 与 V001.023 迁移列一一对应（无漂移）")
  void infraLocation_entityMatchesMigration() throws Exception {
    String sql = readMigrationScript(INFRA_LOCATION_MIGRATION);
    List<String> drifts = new ArrayList<>();
    for (String column :
        List.of(
            "tenant_id",
            "db_schema",
            "es_index_prefix",
            "minio_bucket",
            "redis_prefix",
            "hatchet_tenant_key",
            "hatchet_tenant_id",
            "hatchet_token",
            "created_at")) {
      if (!sql.contains(column)) {
        drifts.add("V001.023 缺列: " + column);
      }
      Field field = findField(TangkaInfraLocation.class, javaFieldName(column));
      if (field == null) {
        drifts.add("TangkaInfraLocation 缺字段: " + javaFieldName(column));
        continue;
      }
      jakarta.persistence.Column col = field.getAnnotation(jakarta.persistence.Column.class);
      String mapped = col != null ? col.name() : field.getName();
      if (!column.equals(mapped)) {
        drifts.add("映射不一致: " + javaFieldName(column) + " → " + mapped + "，期望 " + column);
      }
    }
    assertTrue(drifts.isEmpty(), "检测到漂移:\n" + String.join("\n", drifts));
  }

  @Test
  @DisplayName("TangkaInfraLocation 不继承 BaseEntity（表无通用列，无乐观锁/软删）")
  void infraLocation_noBaseEntity() {
    assertNull(
        TangkaInfraLocation.class
            .getSuperclass()
            .getAnnotation(jakarta.persistence.MappedSuperclass.class),
        "父类不应是 @MappedSuperclass");
    assertEquals(Object.class, TangkaInfraLocation.class.getSuperclass());
  }

  private static String readMigrationScript(String resource) throws Exception {
    try (InputStream is = PltTenantDriftTest.class.getClassLoader().getResourceAsStream(resource)) {
      if (is == null) {
        throw new IllegalStateException("migration script not found on classpath: " + resource);
      }
      return new String(is.readAllBytes(), StandardCharsets.UTF_8);
    }
  }

  private static String javaFieldName(String columnName) {
    String[] parts = columnName.split("_");
    StringBuilder sb = new StringBuilder(parts[0]);
    for (int i = 1; i < parts.length; i++) {
      sb.append(Character.toUpperCase(parts[i].charAt(0))).append(parts[i].substring(1));
    }
    return sb.toString();
  }

  private static boolean hasField(String fieldName) {
    return findField(PltTenant.class, fieldName) != null;
  }

  private static Field findField(Class<?> clazz, String fieldName) {
    try {
      return clazz.getDeclaredField(fieldName);
    } catch (NoSuchFieldException e) {
      return null;
    }
  }
}
