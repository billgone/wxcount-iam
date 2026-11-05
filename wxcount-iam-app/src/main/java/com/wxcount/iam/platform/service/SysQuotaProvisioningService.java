/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.service;

import com.wxcount.common.error.SystemErrorCode;
import com.wxcount.common.exception.SystemException;
import com.wxcount.iam.core.framework.condition.ConditionalOnTenantRouting;
import java.util.Map;
import javax.sql.DataSource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@ConditionalOnTenantRouting
public class SysQuotaProvisioningService {

  private final JdbcTemplate tenantJdbc;

  public SysQuotaProvisioningService(
      @Qualifier("tenantRoutingDataSource") DataSource tenantRoutingDataSource) {
    this.tenantJdbc = new JdbcTemplate(tenantRoutingDataSource);
  }

  public void applyDefaults(Map<String, String> quotaDefaults) {
    for (Map.Entry<String, String> entry : quotaDefaults.entrySet()) {
      long value;
      try {
        value = Long.parseLong(entry.getValue());
      } catch (NumberFormatException e) {
        throw new SystemException(
            SystemErrorCode.INVALID_ARGUMENT,
            "sys_quota default value invalid (must be an integer): key="
                + entry.getKey()
                + ", value="
                + entry.getValue());
      }

      tenantJdbc.update(
          "INSERT INTO sys_quota (quota_key, quota_value)"
              + " VALUES (?, ?)"
              + " ON CONFLICT (quota_key) WHERE deleted_at IS NULL DO UPDATE SET"
              + " quota_value = EXCLUDED.quota_value,"
              + " updated_at = CURRENT_TIMESTAMP,"
              + " version = sys_quota.version + 1"
              + " WHERE sys_quota.deleted_at IS NULL",
          entry.getKey(),
          value);
    }
    log.info("[sys-quota-provisioning] applied {} quota defaults", quotaDefaults.size());
  }
}
