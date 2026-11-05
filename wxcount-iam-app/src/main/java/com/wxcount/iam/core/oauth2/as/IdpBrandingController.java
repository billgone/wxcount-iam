/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.oauth2.as;

import com.wxcount.common.exception.NotFoundException;
import com.wxcount.iam.sdk.error.IamErrorCode;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
public class IdpBrandingController {

  private static final String EMPTY_BRAND_JSON = "{}";

  private final IdpTenantBrandingReader brandingReader;

  public IdpBrandingController(IdpTenantBrandingReader brandingReader) {
    this.brandingReader = brandingReader;
  }

  @GetMapping("/idp/api/branding")
  public ResponseEntity<String> branding(
      @RequestParam(name = "tenantCode", required = false) String tenantCode) {
    Optional<String> brandConfig = brandingReader.findActiveTenantBrandConfig(tenantCode);
    if (brandConfig.isEmpty()) {

      log.info(
          "[idp-branding] tenant not found 404 (no active row, length {})",
          tenantCode == null ? -1 : tenantCode.length());
      throw new NotFoundException(IamErrorCode.TENANT_NOT_FOUND);
    }
    String stored = brandConfig.get();
    String body = stored.isEmpty() ? EMPTY_BRAND_JSON : stored;
    return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(body);
  }
}
