/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.service;

import com.wxcount.common.exception.SystemException;
import com.wxcount.iam.core.framework.condition.ConditionalOnTenantRouting;
import com.wxcount.iam.platform.entity.PltConfig;
import com.wxcount.iam.platform.repository.PltConfigRepository;
import com.wxcount.iam.platform.system.entity.SysConfig;
import com.wxcount.iam.platform.system.error.SysConfigErrorCode;
import com.wxcount.iam.platform.system.repository.SysConfigRepository;
import com.wxcount.iam.platform.system.service.ConfigSource;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ConditionalOnTenantRouting
class SysConfigProvisioningServiceTest {

  @Mock private PltConfigRepository pltConfigRepository;
  @Mock private SysConfigRepository sysConfigRepository;

  private SysConfigProvisioningService service;
  private final ObjectMapper objectMapper = new ObjectMapper();

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
    service = new SysConfigProvisioningService(pltConfigRepository, sysConfigRepository);
  }

  @Test
  @DisplayName("initFromPlatformDefault: 成功 → 复制所有配置项")
  void initFromPlatformDefault_success() throws Exception {
    JsonNode value1 = objectMapper.readTree("{\"type\":\"openai\"}");
    JsonNode value2 = objectMapper.readTree("{\"name\":\"gpt-4\"}");
    PltConfig cfg1 = createPltConfig("llm_provider", value1, "LLM 提供商");
    PltConfig cfg2 = createPltConfig("llm_model", value2, "默认模型");

    when(pltConfigRepository.findAll()).thenReturn(List.of(cfg1, cfg2));
    when(sysConfigRepository.existsByConfigKey("llm_provider")).thenReturn(false);
    when(sysConfigRepository.existsByConfigKey("llm_model")).thenReturn(false);
    when(sysConfigRepository.save(any(SysConfig.class))).thenAnswer(inv -> inv.getArgument(0));

    service.initFromPlatformDefault();

    verify(sysConfigRepository)
        .save(
            argThat(
                sc ->
                    sc.getConfigKey().equals("llm_provider")
                        && sc.getSource() == ConfigSource.PLATFORM_DEFAULT));
    verify(sysConfigRepository)
        .save(
            argThat(
                sc ->
                    sc.getConfigKey().equals("llm_model")
                        && sc.getSource() == ConfigSource.PLATFORM_DEFAULT));

    org.mockito.ArgumentCaptor<SysConfig> saveCaptor =
        org.mockito.ArgumentCaptor.forClass(SysConfig.class);
    verify(sysConfigRepository, times(2)).save(saveCaptor.capture());
    assertEquals(
        List.of("llm_provider", "llm_model"),
        saveCaptor.getAllValues().stream().map(SysConfig::getConfigKey).toList());
  }

  @Test
  @DisplayName("initFromPlatformDefault: plt_config 为空 → SystemException")
  void initFromPlatformDefault_empty() {
    when(pltConfigRepository.findAll()).thenReturn(List.of());

    SystemException ex =
        assertThrows(SystemException.class, () -> service.initFromPlatformDefault());
    assertEquals(SysConfigErrorCode.PROVISIONING_PLT_CONFIG_EMPTY, ex.getErrorCode());

    verifyNoInteractions(sysConfigRepository);
  }

  @Test
  @DisplayName("initFromPlatformDefault: 幂等 → 已存在的 key 跳过")
  void initFromPlatformDefault_idempotent() throws Exception {
    JsonNode value = objectMapper.readTree("{\"type\":\"openai\"}");
    PltConfig cfg = createPltConfig("llm_provider", value, "LLM 提供商");

    when(pltConfigRepository.findAll()).thenReturn(List.of(cfg));
    when(sysConfigRepository.existsByConfigKey("llm_provider")).thenReturn(true);

    service.initFromPlatformDefault();

    verify(sysConfigRepository).existsByConfigKey("llm_provider");
    verifyNoMoreInteractions(sysConfigRepository);
  }

  @Test
  @DisplayName("initFromPlatformDefault: 部分已存在 → 只保存不存在的")
  void initFromPlatformDefault_partialExists() throws Exception {
    JsonNode v1 = objectMapper.readTree("{\"type\":\"openai\"}");
    JsonNode v2 = objectMapper.readTree("{\"name\":\"gpt-4\"}");
    PltConfig cfg1 = createPltConfig("llm_provider", v1, "LLM 提供商");
    PltConfig cfg2 = createPltConfig("llm_model", v2, "默认模型");

    when(pltConfigRepository.findAll()).thenReturn(List.of(cfg1, cfg2));
    when(sysConfigRepository.existsByConfigKey("llm_provider")).thenReturn(true);
    when(sysConfigRepository.existsByConfigKey("llm_model")).thenReturn(false);
    when(sysConfigRepository.save(any(SysConfig.class))).thenAnswer(inv -> inv.getArgument(0));

    service.initFromPlatformDefault();

    verify(sysConfigRepository).save(argThat(sc -> sc.getConfigKey().equals("llm_model")));
    verify(sysConfigRepository, never())
        .save(argThat(sc -> sc.getConfigKey().equals("llm_provider")));
  }

  @Test
  @DisplayName("initFromPlatformDefault: 正确映射 source/description")
  void initFromPlatformDefault_correctMapping() throws Exception {
    JsonNode value = objectMapper.readTree("{\"type\":\"openai\"}");
    PltConfig cfg = createPltConfig("llm_provider", value, "LLM 提供商");

    when(pltConfigRepository.findAll()).thenReturn(List.of(cfg));
    when(sysConfigRepository.existsByConfigKey("llm_provider")).thenReturn(false);
    when(sysConfigRepository.save(any(SysConfig.class))).thenAnswer(inv -> inv.getArgument(0));

    service.initFromPlatformDefault();

    verify(sysConfigRepository)
        .save(
            argThat(
                sc -> {
                  assertEquals(ConfigSource.PLATFORM_DEFAULT, sc.getSource());
                  assertEquals("LLM 提供商", sc.getDescription());
                  assertEquals(value, sc.getConfigValue());
                  return true;
                }));
  }

  private PltConfig createPltConfig(String key, JsonNode value, String description) {
    PltConfig config = new PltConfig();
    config.setConfigKey(key);
    config.setConfigValue(value);
    config.setDescription(description);
    return config;
  }
}
