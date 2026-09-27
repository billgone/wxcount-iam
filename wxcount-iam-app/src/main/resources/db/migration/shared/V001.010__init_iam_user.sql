CREATE TABLE iam_user (
    id                    VARCHAR(21)  NOT NULL PRIMARY KEY,

    tenant_id             VARCHAR(64)  NOT NULL,

    username              VARCHAR(64)  NOT NULL,
    display_name          VARCHAR(255),
    avatar_url            VARCHAR(512),
    primary_email         VARCHAR(255),
    status                VARCHAR(32)  NOT NULL DEFAULT 'active',

    owner_team_id         VARCHAR(21)  NOT NULL,

    is_builtin            BOOLEAN      NOT NULL DEFAULT FALSE,

    created_at            TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at            TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version               INTEGER   NOT NULL DEFAULT 0,
    deleted_at            TIMESTAMP
);

CREATE UNIQUE INDEX uk_iam_user_username ON iam_user (tenant_id, username) WHERE deleted_at IS NULL;
CREATE UNIQUE INDEX uk_iam_user_primary_email ON iam_user (tenant_id, primary_email) WHERE deleted_at IS NULL;

CREATE INDEX idx_iam_user_owner_team_id ON iam_user (owner_team_id) WHERE deleted_at IS NULL;

COMMENT ON TABLE  iam_user IS '自然人画像表（shared schema + tenant_id 显式隔离）：iter1-1 拆分，认证凭证迁 iam_account';
COMMENT ON COLUMN iam_user.tenant_id      IS '租户 code（shared schema 显式隔离）';
COMMENT ON COLUMN iam_user.username       IS '用户名（tenant 内唯一，登录标识之一）';
COMMENT ON COLUMN iam_user.primary_email  IS '主邮箱（iam_account account_type=email 的 identifier 镜像，反范式方便查询；1.3+ Service 层维护一致性）';
COMMENT ON COLUMN iam_user.owner_team_id  IS '归属团队（主团队，NOT NULL；新用户默认根团队，随主团队联动；FK 在 V001.012 补）';
COMMENT ON COLUMN iam_user.is_builtin     IS '内置标记（iter5-2 4A 场景⑦）：TRUE 用户禁删（sys_admin 系统恢复账号等）';
