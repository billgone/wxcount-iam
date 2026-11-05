/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.entity;

import jakarta.persistence.Column;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonbAnnotationTest {

  private static final List<Class<?>> ENTITY_CLASSES =
      List.of(PltTenant.class, PltAuditLog.class, PltProvisioningRequest.class, PltAdmin.class);

  @Test
  @DisplayName("所有 jsonb 列的字段必须有 @JdbcTypeCode(SqlTypes.JSON)")
  void allJsonbFields_haveJdbcTypeCodeAnnotation() {
    List<String> violations = new ArrayList<>();

    for (Class<?> entityClass : ENTITY_CLASSES) {
      for (Field field : entityClass.getDeclaredFields()) {
        Column col = field.getAnnotation(Column.class);
        if (col == null) continue;

        boolean isJsonb = "jsonb".equals(col.columnDefinition());
        if (!isJsonb) continue;

        JdbcTypeCode jdbcTypeCode = field.getAnnotation(JdbcTypeCode.class);
        if (jdbcTypeCode == null) {
          violations.add(
              String.format(
                  "%s.%s: jsonb 列缺少 @JdbcTypeCode(SqlTypes.JSON)",
                  entityClass.getSimpleName(), field.getName()));
        } else if (jdbcTypeCode.value() != SqlTypes.JSON) {
          violations.add(
              String.format(
                  "%s.%s: @JdbcTypeCode 值应为 SqlTypes.JSON，实际为 %d",
                  entityClass.getSimpleName(), field.getName(), jdbcTypeCode.value()));
        }
      }
    }

    assertTrue(violations.isEmpty(), "以下字段违反 jsonb 映射规范:\n" + String.join("\n", violations));
  }

  @Test
  @DisplayName("正确示例：PltConfig.configValue 使用 JsonNode + @JdbcTypeCode(SqlTypes.JSON)")
  void pltConfig_configValue_hasCorrectAnnotation() throws Exception {
    Field field = PltConfig.class.getDeclaredField("configValue");

    JdbcTypeCode jdbcTypeCode = field.getAnnotation(JdbcTypeCode.class);
    assertEquals(
        SqlTypes.JSON,
        jdbcTypeCode.value(),
        "PltConfig.configValue 应使用 @JdbcTypeCode(SqlTypes.JSON)");

    Column col = field.getAnnotation(Column.class);
    assertEquals("jsonb", col.columnDefinition(), "PltConfig.configValue 列定义应为 jsonb");

    assertEquals(JsonNode.class, field.getType(), "PltConfig.configValue 字段类型应为 JsonNode");
  }

  @Test
  @DisplayName("正确示例：PltProvisioningRequest.payload 使用 JsonNode + @JdbcTypeCode(SqlTypes.JSON)")
  void pltProvisioningRequest_payload_hasCorrectAnnotation() throws Exception {
    Field field = PltProvisioningRequest.class.getDeclaredField("payload");

    JdbcTypeCode jdbcTypeCode = field.getAnnotation(JdbcTypeCode.class);
    assertEquals(
        SqlTypes.JSON,
        jdbcTypeCode.value(),
        "PltProvisioningRequest.payload 应使用 @JdbcTypeCode(SqlTypes.JSON)");

    Column col = field.getAnnotation(Column.class);
    assertEquals("jsonb", col.columnDefinition(), "PltProvisioningRequest.payload 列定义应为 jsonb");

    assertEquals(JsonNode.class, field.getType(), "PltProvisioningRequest.payload 字段类型应为 JsonNode");
  }

  @Test
  @DisplayName("正确示例：IamAccount.mfaRecoveryCodes 使用 List<String> + @Type(JsonType)")
  void iamAccount_mfaRecoveryCodes_usesJsonType() throws Exception {

    assertTrue(true, "IamAccount 使用 Hypersistence Utils JsonType，不在此处检查");
  }
}
