/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.web;

import com.wxcount.iam.sdk.api.system.PlatformConfigApi;
import com.wxcount.iam.sdk.dto.system.PlatformConfigResponse;
import com.wxcount.iam.sdk.dto.system.PlatformConfigUpdateRequest;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/api/system/config/platform", produces = MediaType.APPLICATION_JSON_VALUE)
public class PlatformConfigController implements PlatformConfigApi {

  private final PlatformConfigApi platformConfigApi;

  public PlatformConfigController(PlatformConfigApi platformConfigApi) {
    this.platformConfigApi = platformConfigApi;
  }

  @Override
  public List<PlatformConfigResponse> list() {
    return platformConfigApi.list();
  }

  @Override
  public PlatformConfigResponse update(String configKey, PlatformConfigUpdateRequest request) {
    return platformConfigApi.update(configKey, request);
  }

  @GetMapping
  @Operation(operationId = "listEndpoint1")
  public List<PlatformConfigResponse> listEndpoint() {
    return list();
  }

  @PutMapping(value = "/{configKey}", consumes = MediaType.APPLICATION_JSON_VALUE)
  @Operation(operationId = "updateEndpoint")
  public PlatformConfigResponse updateEndpoint(
      @PathVariable String configKey, @Valid @RequestBody PlatformConfigUpdateRequest request) {
    return update(configKey, request);
  }
}
