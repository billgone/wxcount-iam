/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.service;

import com.wxcount.common.exception.BusinessException;
import com.wxcount.common.json.Jackson;
import com.wxcount.iam.platform.entity.PltConfig;
import com.wxcount.iam.platform.repository.PltConfigRepository;
import com.wxcount.iam.platform.system.error.SysConfigErrorCode;
import com.wxcount.iam.sdk.dto.system.PlatformConfigResponse;
import com.wxcount.iam.sdk.dto.system.PlatformConfigUpdateRequest;
import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;

@Service
public class PlatformConfigService {

  private final Jackson jackson;

  private final PltConfigRepository pltConfigRepository;

  public PlatformConfigService(PltConfigRepository pltConfigRepository, Jackson jackson) {
    this.pltConfigRepository = pltConfigRepository;
    this.jackson = jackson;
  }

  public List<PlatformConfigResponse> getPlatformConfigs() {
    return pltConfigRepository.findAll().stream().map(PlatformConfigService::toResponse).toList();
  }

  public PlatformConfigResponse updatePlatformConfig(
      String configKey, PlatformConfigUpdateRequest request) {
    PltConfig config =
        pltConfigRepository
            .findByConfigKey(configKey)
            .orElseThrow(
                () ->
                    new BusinessException(
                        SysConfigErrorCode.CONFIG_KEY_NOT_FOUND,
                        "config key not found: " + configKey));
    JsonNode jsonNode = parseConfigValue(request.configValue());
    config.setConfigValue(jsonNode);
    if (request.description() != null) {
      config.setDescription(request.description());
    }
    PltConfig saved = pltConfigRepository.save(config);
    return toResponse(saved);
  }

  private JsonNode parseConfigValue(String configValue) {
    try {

      return jackson.objectMapper().readTree(configValue);
    } catch (JacksonException e) {
      throw new BusinessException(
          SysConfigErrorCode.INVALID_CONFIG_VALUE,
          "config_value is not valid JSON: " + configValue,
          e);
    }
  }

  private static PlatformConfigResponse toResponse(PltConfig entity) {
    return new PlatformConfigResponse(
        entity.getId(),
        entity.getConfigKey(),
        entity.getConfigValue(),
        entity.getDescription(),
        formatOffsetDateTime(entity.getUpdatedAt()));
  }

  private static String formatOffsetDateTime(OffsetDateTime updatedAt) {
    return updatedAt != null ? updatedAt.toString() : null;
  }
}
