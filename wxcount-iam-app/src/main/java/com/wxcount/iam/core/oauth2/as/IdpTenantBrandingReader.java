/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.oauth2.as;

import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class IdpTenantBrandingReader {

  private final JdbcTemplate jdbcTemplate;

  public IdpTenantBrandingReader(@Qualifier("sharedDataSource") DataSource sharedDataSource) {
    this.jdbcTemplate = new JdbcTemplate(sharedDataSource);
  }

  public Optional<String> findActiveTenantBrandConfig(String tenantCode) {
    if (tenantCode == null || tenantCode.isBlank()) {

      return Optional.empty();
    }
    List<String> rows =
        jdbcTemplate.queryForList(
            "SELECT COALESCE(brand_config::text, '') FROM plt_tenant"
                + " WHERE code = ? AND status = 'active' AND deleted_at IS NULL",
            String.class,
            tenantCode);
    if (rows.isEmpty()) {
      if (log.isDebugEnabled()) {
        log.debug(
            "[idp-branding] no active tenant found (tenantCode length {})", tenantCode.length());
      }
      return Optional.empty();
    }
    return Optional.of(rows.get(0));
  }
}
