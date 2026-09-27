CREATE TABLE iam_position (
    id                    VARCHAR(21)  NOT NULL PRIMARY KEY,

    tenant_id             VARCHAR(64)  NOT NULL,

    code                  VARCHAR(64)  NOT NULL, -- ab_permission
    name                  VARCHAR(255) NOT NULL,
    description           TEXT,

    owner_team_id         VARCHAR(21)  NOT NULL REFERENCES iam_team(id),

    created_at            TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at            TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version               INTEGER   NOT NULL DEFAULT 0,
    deleted_at            TIMESTAMP
);

CREATE UNIQUE INDEX uk_iam_position_code ON iam_position (tenant_id, code) WHERE deleted_at IS NULL;

CREATE UNIQUE INDEX uk_iam_position_owner_team_id_and_name ON iam_position (tenant_id, owner_team_id, name) WHERE deleted_at IS NULL;

COMMENT ON TABLE iam_position IS '岗位字典表（tenant 内全局，无 team_id；user×team×position 三元关系由 iam_user_team 表达）';
COMMENT ON COLUMN iam_position.tenant_id      IS '租户 code（shared schema 显式隔离）';
COMMENT ON COLUMN iam_position.owner_team_id IS '归属团队（NOT NULL，默认根团队）';
