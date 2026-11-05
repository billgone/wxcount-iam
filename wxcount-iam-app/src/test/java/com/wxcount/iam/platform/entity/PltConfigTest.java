/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.entity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import static org.junit.jupiter.api.Assertions.*;

class PltConfigTest {

  private final ObjectMapper objectMapper = new ObjectMapper();

  @Test
  @DisplayName("getConfigKey/setConfigKey: 正确设置和获取")
  void testGetSetConfigKey() {
    PltConfig config = new PltConfig();
    config.setConfigKey("llm_provider");
    assertEquals("llm_provider", config.getConfigKey());
  }

  @Test
  @DisplayName("getConfigValue/setConfigValue: 正确设置和获取 JSON 值")
  void testGetSetConfigValue() throws Exception {
    PltConfig config = new PltConfig();
    JsonNode value = objectMapper.readTree("{\"type\":\"openai\"}");
    config.setConfigValue(value);
    assertEquals("openai", config.getConfigValue().get("type").asText());
  }

  @Test
  @DisplayName("getDescription/setDescription: 正确设置和获取")
  void testGetSetDescription() {
    PltConfig config = new PltConfig();
    config.setDescription("LLM 提供商");
    assertEquals("LLM 提供商", config.getDescription());
  }

  @Test
  @DisplayName("getUpdatedBy/setUpdatedBy: 正确设置和获取")
  void testGetSetUpdatedBy() {
    PltConfig config = new PltConfig();
    config.setUpdatedBy(100L);
    assertEquals(100L, config.getUpdatedBy());
  }

  @Test
  @DisplayName("null description → 返回 null")
  void testNullDescription() {
    PltConfig config = new PltConfig();
    assertNull(config.getDescription());
  }

  @Test
  @DisplayName("null updatedBy → 返回 null")
  void testNullUpdatedBy() {
    PltConfig config = new PltConfig();
    assertNull(config.getUpdatedBy());
  }

  @Test
  @DisplayName("null configValue → 返回 null")
  void testNullConfigValue() {
    PltConfig config = new PltConfig();
    assertNull(config.getConfigValue());
  }
}
