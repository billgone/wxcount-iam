CREATE TABLE iam_team (
    id                    VARCHAR(21)  NOT NULL PRIMARY KEY,

    tenant_id             VARCHAR(64)  NOT NULL,

    code                  VARCHAR(64)  NOT NULL, -- code 是否还有必要？
    name                  VARCHAR(255) NOT NULL,
    parent_id             VARCHAR(21)  REFERENCES iam_team(id),
    path                  public.ltree,
    manager_id            VARCHAR(21)  REFERENCES iam_user(id),
    is_builtin            BOOLEAN      NOT NULL DEFAULT FALSE,

    created_at            TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at            TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version               INTEGER   NOT NULL DEFAULT 0,
    deleted_at            TIMESTAMP
);

CREATE UNIQUE INDEX uk_iam_team_code ON iam_team (tenant_id, code) WHERE deleted_at IS NULL;
CREATE UNIQUE INDEX uk_iam_team_parent_id_and_name ON iam_team (tenant_id, parent_id, name) WHERE deleted_at IS NULL;

CREATE INDEX idx_iam_team_path ON iam_team USING GIST (path public.gist_ltree_ops);

CREATE INDEX idx_iam_team_parent_id ON iam_team (parent_id);

COMMENT ON TABLE  iam_team IS '团队/部门表（ltree 物化路径树）：子树查询走 <@ / @> 操作符';
COMMENT ON COLUMN iam_team.tenant_id  IS '租户 code（shared schema 显式隔离）';
COMMENT ON COLUMN iam_team.path       IS '物化路径（ltree；根 path=self.id；非根 path=parent_path.self_id，业务层维护）';
COMMENT ON COLUMN iam_team.is_builtin  IS '内置团队（root 根团队，不可删）';
COMMENT ON COLUMN iam_team.manager_id  IS '团队负责人（FK iam_user，可空）';

ALTER TABLE iam_user
    ADD CONSTRAINT fk_iam_user_owner_team
    FOREIGN KEY (owner_team_id) REFERENCES iam_team(id);
