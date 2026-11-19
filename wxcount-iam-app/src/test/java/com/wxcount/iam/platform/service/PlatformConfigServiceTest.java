/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.service;

import com.wxcount.common.exception.BusinessException;
import com.wxcount.common.json.Jackson;
import com.wxcount.iam.platform.entity.PltConfig;
import com.wxcount.iam.platform.repository.PltConfigRepository;
import com.wxcount.iam.sdk.dto.system.PlatformConfigResponse;
import com.wxcount.iam.sdk.dto.system.PlatformConfigUpdateRequest;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class PlatformConfigServiceTest {

  @Mock private PltConfigRepository pltConfigRepository;
  @Mock private Jackson jackson;

  private PlatformConfigService service;
  private final ObjectMapper objectMapper = new ObjectMapper();

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
    service = new PlatformConfigService(pltConfigRepository, jackson);
  }

  @Test
  @DisplayName("getPlatformConfigs: 返回所有配置项")
  void getPlatformConfigs_returnsAll() {
    PltConfig config1 = createConfig(1L, "llm_provider", "{\"type\":\"openai\"}", "LLM 提供商");
    PltConfig config2 = createConfig(2L, "llm_model", "{\"name\":\"gpt-4\"}", "默认模型");
    when(pltConfigRepository.findAll()).thenReturn(List.of(config1, config2));

    List<PlatformConfigResponse> result = service.getPlatformConfigs();

    assertEquals(2, result.size());
    assertEquals("llm_provider", result.get(0).configKey());
    assertEquals("llm_model", result.get(1).configKey());
    assertNotNull(result.get(0).configValue());
    assertNotNull(result.get(0).updatedAt());
    verify(pltConfigRepository).findAll();
  }

  @Test
  @DisplayName("getPlatformConfigs: 空列表 → 返回空列表")
  void getPlatformConfigs_empty() {
    when(pltConfigRepository.findAll()).thenReturn(List.of());

    List<PlatformConfigResponse> result = service.getPlatformConfigs();

    assertTrue(result.isEmpty());
  }

  @Test
  @DisplayName("updatePlatformConfig: 成功 → 返回更新后的配置")
  void updatePlatformConfig_success() throws Exception {
    PltConfig existing = createConfig(1L, "llm_provider", "{\"type\":\"openai\"}", "LLM 提供商");
    when(pltConfigRepository.findByConfigKey("llm_provider")).thenReturn(Optional.of(existing));
    when(pltConfigRepository.save(existing)).thenReturn(existing);

    JsonNode expectedNode = objectMapper.readTree("{\"type\":\"anthropic\"}");
    when(jackson.objectMapper()).thenReturn(objectMapper);

    PlatformConfigUpdateRequest request =
        new PlatformConfigUpdateRequest("{\"type\":\"anthropic\"}", "Anthropic 提供商");
    PlatformConfigResponse result = service.updatePlatformConfig("llm_provider", request);

    assertEquals("llm_provider", result.configKey());
    assertEquals("Anthropic 提供商", result.description());
    assertNotNull(result.updatedAt());
    verify(pltConfigRepository).findByConfigKey("llm_provider");
    verify(pltConfigRepository).save(existing);
  }

  @Test
  @DisplayName("updatePlatformConfig: configKey 不存在 → 404 BusinessException(CONFIG_KEY_NOT_FOUND)")
  void updatePlatformConfig_notFound() {
    when(pltConfigRepository.findByConfigKey("unknown")).thenReturn(Optional.empty());

    BusinessException ex =
        assertThrows(
            BusinessException.class,
            () ->
                service.updatePlatformConfig(
                    "unknown", new PlatformConfigUpdateRequest("{}", "desc")));
    assertEquals("SYSCFG-1001", ex.getCode());

    verify(pltConfigRepository).findByConfigKey("unknown");
    verifyNoMoreInteractions(pltConfigRepository);
  }

  @Test
  @DisplayName("updatePlatformConfig: 无效 JSON → BusinessException(INVALID_CONFIG_VALUE)")
  void updatePlatformConfig_invalidJson() throws Exception {
    PltConfig existing = createConfig(1L, "llm_provider", "{\"type\":\"openai\"}", "LLM 提供商");
    when(pltConfigRepository.findByConfigKey("llm_provider")).thenReturn(Optional.of(existing));

    ObjectMapper mockMapper = mock(ObjectMapper.class);
    when(jackson.objectMapper()).thenReturn(mockMapper);
    tools.jackson.core.JacksonException mockEx = mock(tools.jackson.core.JacksonException.class);
    when(mockMapper.readTree("{invalid json}")).thenThrow(mockEx);

    BusinessException ex =
        assertThrows(
            BusinessException.class,
            () ->
                service.updatePlatformConfig(
                    "llm_provider", new PlatformConfigUpdateRequest("{invalid json}", "desc")));
    assertEquals("SYSCFG-1002", ex.getCode());

    verify(pltConfigRepository).findByConfigKey("llm_provider");
    verifyNoMoreInteractions(pltConfigRepository);
  }

  @Test
  @DisplayName("updatePlatformConfig: description 为 null → 仍可更新")
  void updatePlatformConfig_nullDescription() throws Exception {
    PltConfig existing = createConfig(1L, "llm_provider", "{\"type\":\"openai\"}", "LLM 提供商");
    when(pltConfigRepository.findByConfigKey("llm_provider")).thenReturn(Optional.of(existing));
    when(pltConfigRepository.save(existing)).thenReturn(existing);

    JsonNode expectedNode = objectMapper.readTree("{\"type\":\"anthropic\"}");
    when(jackson.objectMapper()).thenReturn(objectMapper);

    PlatformConfigUpdateRequest request =
        new PlatformConfigUpdateRequest("{\"type\":\"anthropic\"}", null);
    PlatformConfigResponse result = service.updatePlatformConfig("llm_provider", request);

    assertEquals("llm_provider", result.configKey());
    assertNotNull(result.updatedAt());
    verify(pltConfigRepository).save(existing);
  }

  @Test
  @DisplayName("toResponse: 正确转换 entity → DTO")
  void toResponse_correctConversion() {
    JsonNode value = objectMapper.createObjectNode().put("type", "openai");
    PltConfig config = createConfig(1L, "llm_provider", "{\"type\":\"openai\"}", "LLM 提供商");
    config.setConfigValue(value);
    when(pltConfigRepository.findAll()).thenReturn(List.of(config));

    PlatformConfigResponse result = service.getPlatformConfigs().get(0);

    assertEquals(1L, result.id());
    assertEquals("llm_provider", result.configKey());
    assertNotNull(result.configValue());
    assertEquals("LLM 提供商", result.description());
    assertNotNull(result.updatedAt());
  }

  @Test
  @DisplayName("toResponse: updatedAt 为 null → updatedAt 字段为 null")
  void toResponse_nullUpdatedAt() {
    PltConfig config = createConfig(1L, "test_key", "{}", "desc");
    config.setUpdatedAt(null);

    when(pltConfigRepository.findAll()).thenReturn(List.of(config));
    PlatformConfigResponse result = service.getPlatformConfigs().get(0);

    assertNull(result.updatedAt());
  }

  private PltConfig createConfig(Long id, String key, String value, String description) {
    PltConfig config = new PltConfig();
    config.setId(id);
    config.setConfigKey(key);
    try {
      config.setConfigValue(objectMapper.readTree(value));
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
    config.setDescription(description);
    config.setUpdatedBy(1L);
    config.setUpdatedAt(OffsetDateTime.now());
    return config;
  }
}
