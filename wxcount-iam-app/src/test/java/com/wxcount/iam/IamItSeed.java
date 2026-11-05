/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam;

import com.wxcount.common.misc.NanoIdGenerator;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import javax.sql.DataSource;

public final class IamItSeed {

  private IamItSeed() {}

  @SuppressFBWarnings("SQL_PREPARED_STATEMENT_GENERATED_FROM_NONCONSTANT_STRING")
  public static void insertPltTenantRows(
      DataSource ds, String sharedSchema, Iterable<String> tenantCodes)
      throws java.sql.SQLException {
    for (String code : tenantCodes) {
      try (java.sql.Connection c = ds.getConnection();
          java.sql.PreparedStatement ps =
              c.prepareStatement(
                  "INSERT INTO " + sharedSchema + ".plt_tenant(code,name,status) VALUES(?,?,?)")) {
        ps.setString(1, code);
        ps.setString(2, code);
        ps.setString(3, "active");
        ps.executeUpdate();
      }
    }
  }

  @SuppressFBWarnings("SQL_PREPARED_STATEMENT_GENERATED_FROM_NONCONSTANT_STRING")
  public static void seedIamBuiltinData(
      DataSource ds, String sharedSchema, Iterable<String> tenantCodes) {
    for (String tenantCode : tenantCodes) {
      try (java.sql.Connection c = ds.getConnection()) {

        String rootTeamId = NanoIdGenerator.next();
        try (java.sql.PreparedStatement ps =
            c.prepareStatement(
                "INSERT INTO "
                    + sharedSchema
                    + ".iam_team(id,tenant_id,code,name,is_builtin)"
                    + " VALUES (?,?, 'root', '根团队', TRUE) RETURNING id")) {
          ps.setString(1, rootTeamId);
          ps.setString(2, tenantCode);
          try (java.sql.ResultSet rs = ps.executeQuery()) {
            if (!rs.next()) {
              throw new IllegalStateException("iam builtin seed 未返回 root 团队 id: " + tenantCode);
            }
            rootTeamId = rs.getString(1);
          }
        }
        try (java.sql.PreparedStatement ps =
            c.prepareStatement(
                "UPDATE "
                    + sharedSchema
                    + ".iam_team SET path = id::text::public.ltree"
                    + " WHERE id = ?")) {
          ps.setString(1, rootTeamId);
          ps.executeUpdate();
        }

        try (java.sql.PreparedStatement ps =
                c.prepareStatement(
                    "INSERT INTO "
                        + sharedSchema
                        + ".iam_role(id,tenant_id,code,name,owner_team_id,is_super,is_builtin,description)"
                        + " SELECT ?, ?, 'tenant_admin_role', '租户管理员', id, TRUE, TRUE,"
                        + " '超级角色（is_super 特判全权，不装 code）'"
                        + " FROM "
                        + sharedSchema
                        + ".iam_team WHERE id = ?");
            java.sql.PreparedStatement ps2 =
                c.prepareStatement(
                    "INSERT INTO "
                        + sharedSchema
                        + ".iam_role(id,tenant_id,code,name,owner_team_id,is_super,is_builtin,description)"
                        + " SELECT t.id, ?, code, name, ?, FALSE, TRUE, description FROM (VALUES"
                        + " (?, 'reader', '只读者', 'kb_category 只读（KB_CATEGORY_READ）'),"
                        + " (?, 'editor', '编辑者', 'kb_category 读+写（KB_CATEGORY_READ/WRITE）'),"
                        + " (?, 'manager', '管理者', 'kb_category 全部（READ/WRITE/ADMIN/DELETE）')"
                        + ") AS t(id, code, name, description)");
            java.sql.PreparedStatement ps3 =
                c.prepareStatement(
                    "INSERT INTO "
                        + sharedSchema
                        + ".iam_role_permission(role_id, permission_code,"
                        + " tenant_id)"
                        + " SELECT r.id, c.code, ? FROM "
                        + sharedSchema
                        + ".iam_role r"
                        + " JOIN (VALUES"
                        + " ('reader', 'KB_CATEGORY_READ'),"
                        + " ('editor', 'KB_CATEGORY_READ'),"
                        + " ('editor', 'KB_CATEGORY_WRITE'),"
                        + " ('manager', 'KB_CATEGORY_READ'),"
                        + " ('manager', 'KB_CATEGORY_WRITE'),"
                        + " ('manager', 'KB_CATEGORY_ADMIN'),"
                        + " ('manager', 'KB_CATEGORY_DELETE')"
                        + ") AS c(role_code, code) ON r.code = c.role_code WHERE r.tenant_id = ?")) {
          ps.setString(1, NanoIdGenerator.next());
          ps.setString(2, tenantCode);
          ps.setString(3, rootTeamId);
          ps.executeUpdate();
          ps2.setString(1, tenantCode);
          ps2.setString(2, rootTeamId);
          ps2.setString(3, NanoIdGenerator.next());
          ps2.setString(4, NanoIdGenerator.next());
          ps2.setString(5, NanoIdGenerator.next());
          ps2.executeUpdate();
          ps3.setString(1, tenantCode);
          ps3.setString(2, tenantCode);
          ps3.executeUpdate();
        }

        try (java.sql.PreparedStatement ps =
                c.prepareStatement(
                    "INSERT INTO "
                        + sharedSchema
                        + ".iam_user(id,tenant_id,username,display_name,status,owner_team_id,is_builtin)"
                        + " SELECT ?, ?, 'sys_admin', '系统管理员', 'active', id, TRUE"
                        + " FROM "
                        + sharedSchema
                        + ".iam_team WHERE id = ?");
            java.sql.PreparedStatement ps2 =
                c.prepareStatement(
                    "INSERT INTO "
                        + sharedSchema
                        + ".iam_user_team(id,tenant_id,user_id,team_id,is_primary)"
                        + " SELECT ?, ?, u.id, t.id, TRUE FROM "
                        + sharedSchema
                        + ".iam_user u,"
                        + " "
                        + sharedSchema
                        + ".iam_team t"
                        + " WHERE u.tenant_id = ? AND u.username = 'sys_admin'"
                        + " AND t.id = ?")) {
          ps.setString(1, NanoIdGenerator.next());
          ps.setString(2, tenantCode);
          ps.setString(3, rootTeamId);
          ps.executeUpdate();
          ps2.setString(1, NanoIdGenerator.next());
          ps2.setString(2, tenantCode);
          ps2.setString(3, tenantCode);
          ps2.setString(4, rootTeamId);
          ps2.executeUpdate();
        }

        try (java.sql.PreparedStatement ps =
            c.prepareStatement(
                "INSERT INTO "
                    + sharedSchema
                    + ".iam_acl_entry(id,tenant_id,scope_resource_type,scope_resource_id,resource_type,"
                    + "resource_id,subject_type,subject_id,role_id,is_denied)"
                    + " SELECT ?, ?, 'NONE', '0', 'IAM_TEAM', t.id, 'USER', u.id, r.id, FALSE"
                    + " FROM "
                    + sharedSchema
                    + ".iam_team t, "
                    + sharedSchema
                    + ".iam_user u,"
                    + " "
                    + sharedSchema
                    + ".iam_role r"
                    + " WHERE t.id = ? AND u.tenant_id = ? AND u.username = 'sys_admin'"
                    + " AND r.tenant_id = ? AND r.code = 'tenant_admin_role'")) {
          ps.setString(1, NanoIdGenerator.next());
          ps.setString(2, tenantCode);
          ps.setString(3, rootTeamId);
          ps.setString(4, tenantCode);
          ps.setString(5, tenantCode);
          ps.executeUpdate();
        }
      } catch (java.sql.SQLException e) {
        throw new IllegalStateException(
            "[IamItSeed] iam builtin seed failed, sharedSchema="
                + sharedSchema
                + " tenant="
                + tenantCode,
            e);
      }
    }
  }
}
