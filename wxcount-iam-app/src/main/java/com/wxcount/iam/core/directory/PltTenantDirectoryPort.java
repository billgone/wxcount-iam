/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.directory;

import com.wxcount.framework.tenant.routing.TenantDirectoryPort;
import com.wxcount.iam.core.framework.condition.ConditionalOnTenantRouting;
import java.util.List;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnTenantRouting
public class PltTenantDirectoryPort implements TenantDirectoryPort {

  private final JdbcTemplate jdbcTemplate;

  public PltTenantDirectoryPort(@Qualifier("sharedDataSource") DataSource sharedDataSource) {
    this.jdbcTemplate = new JdbcTemplate(sharedDataSource);
  }

  @Override
  public List<RoutableTenant> listRoutableTenants() {
    return jdbcTemplate.query(
        "SELECT t.code, i.db_schema FROM plt_tenant t"
            + " JOIN tangka_infra_location i ON i.tenant_id = t.code"
            + " WHERE t.status = 'active' AND t.deleted_at IS NULL",
        (rs, rowNum) -> new RoutableTenant(rs.getString("code"), rs.getString("db_schema")));
  }
}
