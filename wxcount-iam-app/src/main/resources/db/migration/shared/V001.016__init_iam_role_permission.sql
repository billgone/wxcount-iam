CREATE TABLE iam_role_permission (
    tenant_id             VARCHAR(64)  NOT NULL,

    role_id               VARCHAR(21)  NOT NULL REFERENCES iam_role(id) ON DELETE CASCADE,
    permission_code       VARCHAR(64)  NOT NULL,
    created_at            TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (role_id, permission_code)
);

COMMENT ON TABLE iam_role_permission IS '角色-权限关联（复合主键 role_id+permission_code；permission_code=sdk PermissionCode 全大写 enum code）';
COMMENT ON COLUMN iam_role_permission.tenant_id      IS '租户 code（shared schema 显式隔离）';
COMMENT ON COLUMN iam_role_permission.permission_code IS '权限码（sdk PermissionCode.name()，全大写；码原子无隐含）';
