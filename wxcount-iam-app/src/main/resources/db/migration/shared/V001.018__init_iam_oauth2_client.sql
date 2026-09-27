CREATE TABLE iam_oauth2_client (
    id                       VARCHAR(21)  NOT NULL PRIMARY KEY,

    tenant_id                VARCHAR(64)  NOT NULL,

    client_id                VARCHAR(128) NOT NULL,

    client_secret_hash      VARCHAR(100) NOT NULL,

    client_name              VARCHAR(128),

    scopes                   JSONB        NOT NULL DEFAULT '[]'::jsonb,

    status                   VARCHAR(16) NOT NULL DEFAULT 'active',

    owner_team_id            VARCHAR(21)  NOT NULL REFERENCES iam_team(id),

    created_at               TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at               TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version                  INTEGER   NOT NULL DEFAULT 0,
    deleted_at               TIMESTAMP
);

CREATE UNIQUE INDEX uk_iam_oauth2_client_client_id ON iam_oauth2_client (tenant_id, client_id) WHERE deleted_at IS NULL;

CREATE INDEX idx_iam_oauth2_client_owner_team_id ON iam_oauth2_client (owner_team_id) WHERE deleted_at IS NULL;

COMMENT ON TABLE  iam_oauth2_client IS 'OAuth2 client credentials 存储（client_id 内嵌 tenant_code；CRUD 留给 iter 14.2）';
COMMENT ON COLUMN iam_oauth2_client.tenant_id           IS '租户 code（shared schema 显式隔离）';
COMMENT ON COLUMN iam_oauth2_client.client_id           IS 'client 标识（格式 <tenant_code>.<random>）';
COMMENT ON COLUMN iam_oauth2_client.client_secret_hash  IS 'client secret 的 bcrypt hash';
COMMENT ON COLUMN iam_oauth2_client.scopes              IS '授权范围 JSONB 数组（如 ["read","write"]）';
COMMENT ON COLUMN iam_oauth2_client.status              IS '状态：active/inactive';
COMMENT ON COLUMN iam_oauth2_client.owner_team_id       IS '归属团队（NOT NULL，默认根团队）';
