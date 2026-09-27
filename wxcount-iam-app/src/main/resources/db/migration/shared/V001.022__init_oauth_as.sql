CREATE TABLE oauth2_registered_client (
    id                             VARCHAR(100) NOT NULL PRIMARY KEY,
    client_id                      VARCHAR(100) NOT NULL,
    client_id_issued_at            TIMESTAMP,
    client_secret                  VARCHAR(200),
    client_secret_expires_at       TIMESTAMP,
    client_name                    VARCHAR(200) NOT NULL,
    client_authentication_methods  VARCHAR(1000) NOT NULL,
    authorization_grant_types      VARCHAR(1000) NOT NULL,
    redirect_uris                  VARCHAR(1000),
    post_logout_redirect_uris      VARCHAR(1000),
    scopes                         VARCHAR(1000),
    client_settings                TEXT NOT NULL,
    token_settings                 TEXT NOT NULL
);

CREATE UNIQUE INDEX uk_oauth2_registered_client_client_id ON oauth2_registered_client (client_id);

CREATE TABLE oauth2_authorization (
    id                             VARCHAR(100) NOT NULL PRIMARY KEY,
    registered_client_id           VARCHAR(100) NOT NULL,
    principal_name                 VARCHAR(200) NOT NULL,
    authorization_grant_type       VARCHAR(100) NOT NULL,
    authorized_scopes              VARCHAR(1000),
    attributes                     TEXT,
    state                          VARCHAR(500),
    authorization_code_value       TEXT,
    authorization_code_issued_at   TIMESTAMP,
    authorization_code_expires_at  TIMESTAMP,
    authorization_code_metadata    TEXT,
    access_token_value             TEXT,
    access_token_issued_at         TIMESTAMP,
    access_token_expires_at        TIMESTAMP,
    access_token_metadata          TEXT,
    access_token_type              VARCHAR(100),
    access_token_scopes            VARCHAR(1000),
    oidc_id_token_value            TEXT,
    oidc_id_token_issued_at        TIMESTAMP,
    oidc_id_token_expires_at       TIMESTAMP,
    oidc_id_token_metadata         TEXT,
    refresh_token_value            TEXT,
    refresh_token_issued_at        TIMESTAMP,
    refresh_token_expires_at       TIMESTAMP,
    refresh_token_metadata         TEXT,
    user_code_value                TEXT,
    user_code_issued_at            TIMESTAMP,
    user_code_expires_at           TIMESTAMP,
    user_code_metadata             TEXT,
    device_code_value              TEXT,
    device_code_issued_at          TIMESTAMP,
    device_code_expires_at         TIMESTAMP,
    device_code_metadata           TEXT
);

CREATE INDEX idx_oauth2_authorization_authorization_code ON oauth2_authorization (authorization_code_value);
CREATE INDEX idx_oauth2_authorization_access_token ON oauth2_authorization (access_token_value);
CREATE INDEX idx_oauth2_authorization_oidc_id_token ON oauth2_authorization (oidc_id_token_value);
CREATE INDEX idx_oauth2_authorization_refresh_token ON oauth2_authorization (refresh_token_value);
CREATE INDEX idx_oauth2_authorization_user_code ON oauth2_authorization (user_code_value);
CREATE INDEX idx_oauth2_authorization_device_code ON oauth2_authorization (device_code_value);
CREATE INDEX idx_oauth2_authorization_state ON oauth2_authorization (state);

CREATE TABLE oauth2_authorization_consent (
    registered_client_id           VARCHAR(100) NOT NULL,
    principal_name                 VARCHAR(200) NOT NULL,
    authorities                    VARCHAR(1000) NOT NULL,
    PRIMARY KEY (registered_client_id, principal_name)
);

COMMENT ON TABLE  oauth2_registered_client IS 'SAS 注册 client（RegisteredClientRepository 的 JPA 存储；取代旧 iam_oauth2_client，1.4 删旧表）';
COMMENT ON TABLE  oauth2_authorization        IS 'SAS 授权/令牌存储（OAuth2AuthorizationService 的 JPA 存储；取代旧 iam_refresh_token）';
COMMENT ON TABLE  oauth2_authorization_consent IS 'SAS 同意记录（OAuth2AuthorizationConsentService 的 JPA 存储）';
COMMENT ON COLUMN oauth2_registered_client.client_id IS 'client 标识（全局唯一）';
COMMENT ON COLUMN oauth2_registered_client.client_settings IS 'ClientSettings settings map 的 JSON（requireProofKey 等）';
COMMENT ON COLUMN oauth2_registered_client.token_settings IS 'TokenSettings settings map 的 JSON（access TTL/reuseRefreshTokens 等）';
COMMENT ON COLUMN oauth2_authorization.authorization_code_value IS '原始授权码（一次性消费：consumed 后 metadata.invalidated=true）';
COMMENT ON COLUMN oauth2_authorization.access_token_type IS 'access token 类型（Bearer/DPoP）';
