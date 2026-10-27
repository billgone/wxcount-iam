/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MIT
 */
package com.wxcount.iam.platform.devtools;

import com.wxcount.iam.platform.devtools.DevtoolsIdentityProvisionFacade.DevtoolsProvisionTenantResult;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.databind.JsonNode;

@Slf4j
@RestController
@RequestMapping(value = "/devtools/provisioning", produces = MediaType.APPLICATION_JSON_VALUE)
public class DevtoolsIdentityProvisionController {

  private final DevtoolsIdentityProvisionFacade facade;

  public DevtoolsIdentityProvisionController(DevtoolsIdentityProvisionFacade facade) {
    this.facade = facade;
  }

  @PostMapping(value = "/tenant", consumes = MediaType.APPLICATION_JSON_VALUE)
  @ResponseStatus(HttpStatus.CREATED)
  public DevtoolsProvisionTenantResponse provisionTenant(
      @Valid @RequestBody CreateDevtoolsTenantRequest request) {
    log.info(
        "[devtools-provision] identity segment request: tenantCode={}, tenantName={}",
        request.tenantCode(),
        request.tenantName());
    DevtoolsProvisionTenantResult result =
        facade.provisionTenant(request.tenantCode(), request.tenantName(), request.brandConfig());
    return new DevtoolsProvisionTenantResponse(
        result.requestId(), result.tenantCode(), result.quotaDefaults());
  }

  @PostMapping(value = "/seed-tenant", consumes = MediaType.APPLICATION_JSON_VALUE)
  @ResponseStatus(HttpStatus.CREATED)
  public DevtoolsSeedTenantResponse seedTenant(
      @Valid @RequestBody CreateDevtoolsTenantRequest request) {
    log.info(
        "[devtools-seed] identity-only request: tenantCode={}, tenantName={}",
        request.tenantCode(),
        request.tenantName());
    facade.seedTenant(request.tenantCode(), request.tenantName(), request.brandConfig());
    return new DevtoolsSeedTenantResponse(request.tenantCode());
  }

  public record CreateDevtoolsTenantRequest(
      @NotBlank
          @Pattern(regexp = "^[a-z][a-z0-9_]{0,63}$", message = "{plt.prov.tenant_code.pattern}")
          String tenantCode,
      @NotBlank String tenantName,
      JsonNode brandConfig) {}

  public record DevtoolsSeedTenantResponse(String tenantCode) {}

  public record DevtoolsProvisionTenantResponse(
      Long requestId, String tenantCode, java.util.Map<String, String> quotaDefaults) {}
}
