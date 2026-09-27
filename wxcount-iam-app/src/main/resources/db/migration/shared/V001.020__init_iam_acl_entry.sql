CREATE TABLE iam_acl_entry (
    id                  VARCHAR(21)  NOT NULL PRIMARY KEY,

    tenant_id           VARCHAR(64)  NOT NULL,

    scope_resource_type VARCHAR(32)  NOT NULL DEFAULT 'NONE',
    scope_resource_id   VARCHAR(21)  NOT NULL DEFAULT '0',
    resource_type       VARCHAR(32)  NOT NULL,
    resource_id         VARCHAR(21)  NOT NULL,
    subject_type        VARCHAR(16)  NOT NULL,
    subject_id          VARCHAR(21)  NOT NULL,
    role_id             VARCHAR(21)  NULL REFERENCES iam_role(id),
    is_denied           BOOLEAN      NOT NULL,

    created_at          TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version             INTEGER      NOT NULL DEFAULT 0,
    deleted_at          TIMESTAMP,

    CHECK ( (resource_id <> '0' AND scope_resource_id = '0')
         OR (resource_id = '0' AND scope_resource_id <> '0') )
);

CREATE UNIQUE INDEX uk_iam_acl_entry ON iam_acl_entry
    (tenant_id, scope_resource_type, scope_resource_id, resource_type, resource_id, subject_type, subject_id)
    WHERE deleted_at IS NULL;
CREATE INDEX idx_iam_acl_entry_subject  ON iam_acl_entry (subject_type, subject_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_iam_acl_entry_resource ON iam_acl_entry (resource_type, resource_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_iam_acl_entry_scope    ON iam_acl_entry (scope_resource_type, scope_resource_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_iam_acl_entry_role     ON iam_acl_entry (role_id) WHERE deleted_at IS NULL;

COMMENT ON TABLE  iam_acl_entry IS '通用 ACL 条目：一个 subject 在一个（scope, resource）上一条记录（grant 某 role / deny / 无记录）';
COMMENT ON COLUMN iam_acl_entry.tenant_id           IS '租户 code（shared schema 显式隔离）';
COMMENT ON COLUMN iam_acl_entry.scope_resource_type IS '范围资源类型（NONE=实例级；IAM_TEAM=团队范围级；应用层 enum 校验）';
COMMENT ON COLUMN iam_acl_entry.scope_resource_id   IS '范围资源 id（0=实例级；>0=范围级团队 id）';
COMMENT ON COLUMN iam_acl_entry.resource_type       IS '目标资源类型（ResourceType enum name，全大写）';
COMMENT ON COLUMN iam_acl_entry.resource_id         IS '目标资源 id（0=类型锚点，必带范围；>0=实例）';
COMMENT ON COLUMN iam_acl_entry.subject_type        IS '主体类型（SubjectType enum name：USER/TEAM/CLIENT）';
COMMENT ON COLUMN iam_acl_entry.subject_id          IS '主体 id（多态，无 FK，应用层校验 KB-2028）';
COMMENT ON COLUMN iam_acl_entry.role_id             IS '授予角色（NULL=deny 行；FK iam_role(id)）';
COMMENT ON COLUMN iam_acl_entry.is_denied           IS '是否黑名单（TRUE=deny，role_id 必为 NULL；FALSE=grant）';
