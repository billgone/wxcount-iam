/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.seed;

import com.wxcount.common.misc.NanoIdGenerator;
import javax.sql.DataSource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class IamBuiltinDataSeeder {

  private static final String ROOT_TEAM_CODE = "root";

  private final JdbcTemplate jdbc;

  private final MachineClientSeeder machineClientSeeder;

  @Autowired
  public IamBuiltinDataSeeder(
      @Qualifier("sharedDataSource") DataSource sharedDataSource,
      ObjectProvider<MachineClientSeeder> machineClientSeeder) {
    this(sharedDataSource, machineClientSeeder.getIfAvailable());
  }

  IamBuiltinDataSeeder(DataSource sharedDataSource, MachineClientSeeder machineClientSeeder) {
    this.jdbc = new JdbcTemplate(sharedDataSource);
    this.machineClientSeeder = machineClientSeeder;
  }

  public void seed(String tenantCode) {

    jdbc.update(
        "INSERT INTO "
            + "iam_team(id, tenant_id, code, name, is_builtin) VALUES (?, ?, ?, '根团队', TRUE)"
            + " ON CONFLICT (tenant_id, code) WHERE deleted_at IS NULL DO NOTHING",
        NanoIdGenerator.next(),
        tenantCode,
        ROOT_TEAM_CODE);
    String rootTeamId =
        jdbc.queryForObject(
            "SELECT id FROM " + "iam_team WHERE tenant_id = ? AND code = ? AND deleted_at IS NULL",
            String.class,
            tenantCode,
            ROOT_TEAM_CODE);

    jdbc.update(
        "UPDATE " + "iam_team SET path = id::text::public.ltree WHERE id = ? AND path IS NULL",
        rootTeamId);

    jdbc.update(
        "INSERT INTO "
            + "iam_role(id, tenant_id, code, name, owner_team_id, is_super, is_builtin, description)"
            + " VALUES (?, ?, 'tenant_admin_role', '租户管理员', ?, TRUE, TRUE,"
            + " '超级角色（is_super 特判全权，不装 code）')"
            + " ON CONFLICT (tenant_id, code) WHERE deleted_at IS NULL DO NOTHING",
        NanoIdGenerator.next(),
        tenantCode,
        rootTeamId);
    jdbc.update(
        "INSERT INTO "
            + "iam_role(id, tenant_id, code, name, owner_team_id, is_super, is_builtin, description)"
            + " SELECT t.id, ?, code, name, ?, FALSE, TRUE, description FROM (VALUES"
            + " (?, 'reader', '只读者', 'kb_category 只读（KB_CATEGORY_READ）'),"
            + " (?, 'editor', '编辑者', 'kb_category 读+写（KB_CATEGORY_READ/WRITE）'),"
            + " (?, 'manager', '管理者', 'kb_category 全部（READ/WRITE/ADMIN/DELETE）')"
            + ") AS t(id, code, name, description)"
            + " ON CONFLICT (tenant_id, code) WHERE deleted_at IS NULL DO NOTHING",
        tenantCode,
        rootTeamId,
        NanoIdGenerator.next(),
        NanoIdGenerator.next(),
        NanoIdGenerator.next());

    jdbc.update(
        "INSERT INTO "
            + "iam_role_permission(role_id, permission_code, tenant_id)"
            + " SELECT r.id, c.code, ? FROM "
            + "iam_role r JOIN (VALUES"
            + " ('reader', 'KB_CATEGORY_READ'),"
            + " ('editor', 'KB_CATEGORY_READ'),"
            + " ('editor', 'KB_CATEGORY_WRITE'),"
            + " ('manager', 'KB_CATEGORY_READ'),"
            + " ('manager', 'KB_CATEGORY_WRITE'),"
            + " ('manager', 'KB_CATEGORY_ADMIN'),"
            + " ('manager', 'KB_CATEGORY_DELETE')"
            + ") AS c(role_code, code) ON r.code = c.role_code WHERE r.tenant_id = ?"
            + " ON CONFLICT (role_id, permission_code) DO NOTHING",
        tenantCode,
        tenantCode);

    jdbc.update(
        "INSERT INTO "
            + "iam_user(id, tenant_id, username, display_name, status, owner_team_id, is_builtin)"
            + " VALUES (?, ?, 'sys_admin', '系统管理员', 'active', ?, TRUE)"
            + " ON CONFLICT (tenant_id, username) WHERE deleted_at IS NULL DO NOTHING",
        NanoIdGenerator.next(),
        tenantCode,
        rootTeamId);

    jdbc.update(
        "INSERT INTO "
            + "iam_user_team(id, tenant_id, user_id, team_id, is_primary)"
            + " SELECT ?, ?, u.id, ?, TRUE FROM "
            + "iam_user u WHERE u.tenant_id = ? AND u.username = 'sys_admin'"
            + " ON CONFLICT (tenant_id, user_id, team_id) WHERE deleted_at IS NULL DO NOTHING",
        NanoIdGenerator.next(),
        tenantCode,
        rootTeamId,
        tenantCode);

    jdbc.update(
        "INSERT INTO "
            + "iam_acl_entry(id, tenant_id, scope_resource_type, scope_resource_id, resource_type,"
            + " resource_id, subject_type, subject_id, role_id, is_denied)"
            + " SELECT ?, ?, 'NONE', '0', 'IAM_TEAM', ?, 'USER', u.id, r.id, FALSE FROM "
            + "iam_user u, "
            + "iam_role r"
            + " WHERE u.tenant_id = ? AND u.username = 'sys_admin'"
            + " AND r.tenant_id = ? AND r.code = 'tenant_admin_role'"
            + " ON CONFLICT (tenant_id, scope_resource_type, scope_resource_id, resource_type,"
            + " resource_id, subject_type, subject_id) WHERE deleted_at IS NULL DO NOTHING",
        NanoIdGenerator.next(),
        tenantCode,
        rootTeamId,
        tenantCode,
        tenantCode);

    if (machineClientSeeder != null) {
      machineClientSeeder.seed(tenantCode);
    }
    log.info(
        "[iam-seed] ensured iam builtin data (root/4 builtin roles/permission matrix/sys_admin/"
            + "root binding/is_super grant) for tenant {}",
        tenantCode);
  }

  public void delete(String tenantCode) {

    if (machineClientSeeder != null) {
      machineClientSeeder.delete(tenantCode);
    }

    String[] tables = {
      "iam_acl_entry",
      "iam_oauth2_client",
      "iam_user_team",
      "iam_position",
      "iam_role_permission",
      "iam_user",
      "iam_role",
      "iam_team"
    };
    for (String table : tables) {
      jdbc.update("DELETE FROM " + table + " WHERE tenant_id = ?", tenantCode);
    }
    log.info(
        "[iam-seed] deleted iam builtin rows for tenant {} (identity data cleanup)", tenantCode);
  }
}
