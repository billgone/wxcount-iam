/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.directory;

import com.wxcount.iam.sdk.dto.iam.tenant.TenantView;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class PltTenantDirectoryReader {

  private final JdbcTemplate jdbcTemplate;

  public PltTenantDirectoryReader(@Qualifier("sharedDataSource") DataSource sharedDataSource) {
    this.jdbcTemplate = new JdbcTemplate(sharedDataSource);
  }

  public List<TenantView> listActiveTenants() {
    return jdbcTemplate
        .query(
            "SELECT id, code, name, status FROM plt_tenant"
                + " WHERE status = 'active' AND deleted_at IS NULL",
            (rs, rowNum) ->
                new TenantView(
                    rs.getString("id"),
                    rs.getString("code"),
                    rs.getString("name"),
                    rs.getString("status")))
        .stream()
        .sorted(Comparator.comparing(TenantView::code))
        .toList();
  }

  public Optional<TenantView> findActiveTenant(String code) {
    if (code == null || code.isBlank()) {

      return Optional.empty();
    }
    List<TenantView> rows =
        jdbcTemplate.query(
            "SELECT id, code, name, status FROM plt_tenant"
                + " WHERE code = ? AND status = 'active' AND deleted_at IS NULL",
            (rs, rowNum) ->
                new TenantView(
                    rs.getString("id"),
                    rs.getString("code"),
                    rs.getString("name"),
                    rs.getString("status")),
            code);
    if (rows.isEmpty()) {
      if (log.isDebugEnabled()) {
        log.debug("[directory] no active tenant found (code length {})", code.length());
      }
      return Optional.empty();
    }
    return Optional.of(rows.get(0));
  }
}
