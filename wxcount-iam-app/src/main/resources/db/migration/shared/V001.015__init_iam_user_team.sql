CREATE TABLE iam_user_team (
    id                    VARCHAR(21)  NOT NULL PRIMARY KEY,

    tenant_id             VARCHAR(64)  NOT NULL,

    user_id               VARCHAR(21)  NOT NULL REFERENCES iam_user(id) ON DELETE CASCADE,
    team_id               VARCHAR(21)  NOT NULL REFERENCES iam_team(id) ON DELETE CASCADE,
    position_id           VARCHAR(21)  REFERENCES iam_position(id),

    is_primary            BOOLEAN      NOT NULL DEFAULT FALSE,
    joined_at             TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,

    created_at            TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at            TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version               INTEGER   NOT NULL DEFAULT 0,
    deleted_at            TIMESTAMP
);

CREATE UNIQUE INDEX uk_iam_user_team ON iam_user_team (tenant_id, user_id, team_id) WHERE deleted_at IS NULL;

CREATE UNIQUE INDEX uk_iam_user_team_primary ON iam_user_team (tenant_id, user_id) WHERE is_primary = TRUE AND deleted_at IS NULL;

CREATE INDEX idx_iam_user_team_position_id ON iam_user_team (position_id);

COMMENT ON TABLE  iam_user_team IS '3-way 用户-团队-岗位绑定（user×team×position；合并原 iam_user_position）';
COMMENT ON COLUMN iam_user_team.tenant_id   IS '租户 code（shared schema 显式隔离）';
COMMENT ON COLUMN iam_user_team.position_id IS '岗位 FK iam_position（可空，未指定岗位时 NULL）';
COMMENT ON COLUMN iam_user_team.is_primary  IS '是否主部门（同一租户同一 user 仅一个主部门，partial unique 兜底）';
