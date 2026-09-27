CREATE TABLE iam_role (
    id                    VARCHAR(21)  NOT NULL PRIMARY KEY,

    tenant_id             VARCHAR(64)  NOT NULL,

    code                  VARCHAR(64)  NOT NULL, -- TODO: code 是否还有必要？
    name                  VARCHAR(255) NOT NULL,
    owner_team_id         VARCHAR(21)  NOT NULL REFERENCES iam_team(id),
    is_super              BOOLEAN      NOT NULL DEFAULT FALSE,
    is_builtin            BOOLEAN      NOT NULL DEFAULT FALSE,
    description           TEXT,

    created_at            TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at            TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version               INTEGER   NOT NULL DEFAULT 0,
    deleted_at            TIMESTAMP
);

CREATE UNIQUE INDEX uk_iam_role_code_team ON iam_role (tenant_id, code) WHERE deleted_at IS NULL;

CREATE UNIQUE INDEX uk_iam_role_owner_team_id_and_name ON iam_role (tenant_id, owner_team_id, name) WHERE deleted_at IS NULL;

COMMENT ON TABLE  iam_role IS '角色表：permission 集合的命名载体，归属 team（全租户角色=根团队 id）';
COMMENT ON COLUMN iam_role.tenant_id      IS '租户 code（shared schema 显式隔离）';
COMMENT ON COLUMN iam_role.owner_team_id IS '归属团队（全租户角色=根团队 id）';
COMMENT ON COLUMN iam_role.is_super    IS '超级角色（特判全权，只 seed 产生；应用层建角色强制 false）';
COMMENT ON COLUMN iam_role.is_builtin  IS '内置角色（不可删，与租户可编辑角色解耦）';
