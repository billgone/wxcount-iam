/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.devtools;

import com.wxcount.framework.tenant.TenantContext;
import com.wxcount.iam.core.acl.AclCacheService;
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

@Slf4j
@RestController
@RequestMapping(value = "/devtools/acl/cache", produces = MediaType.APPLICATION_JSON_VALUE)
public class DevtoolsAclCacheController {

  private final AclCacheService aclCacheService;
  private final TenantContext tenantContext;

  public DevtoolsAclCacheController(AclCacheService aclCacheService, TenantContext tenantContext) {
    this.aclCacheService = aclCacheService;
    this.tenantContext = tenantContext;
  }

  @PostMapping(value = "/evict", consumes = MediaType.APPLICATION_JSON_VALUE)
  @ResponseStatus(HttpStatus.OK)
  public EvictAclCacheResponse evictCache(@Valid @RequestBody EvictAclCacheRequest request) {
    log.info("[devtools-acl-cache] evict request: tenantCode={}", request.tenantCode());
    tenantContext.setCurrentTenantCode(request.tenantCode());
    try {
      aclCacheService.evictAllForCurrentTenant();
    } finally {
      tenantContext.clear();
    }
    return new EvictAclCacheResponse(request.tenantCode());
  }

  public record EvictAclCacheRequest(
      @NotBlank
          @Pattern(regexp = "^[a-z][a-z0-9_]{0,63}$", message = "{plt.prov.tenant_code.pattern}")
          String tenantCode) {}

  public record EvictAclCacheResponse(String tenantCode) {}
}
