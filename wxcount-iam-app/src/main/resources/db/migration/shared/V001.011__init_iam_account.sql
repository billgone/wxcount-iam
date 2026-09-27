CREATE TABLE iam_account (
    id                       VARCHAR(21)  NOT NULL PRIMARY KEY,

    tenant_id                VARCHAR(64)  NOT NULL,

    user_id                  VARCHAR(21)  NOT NULL REFERENCES iam_user(id) ON DELETE CASCADE,

    account_type             VARCHAR(32)  NOT NULL,
    identifier               VARCHAR(255) NOT NULL,

    password_hash            VARCHAR(255),
    password_changed_at      TIMESTAMP,
    last_login_at            TIMESTAMP,

    mfa_type                 VARCHAR(32)  NOT NULL DEFAULT 'none',
    mfa_secret               VARCHAR(255),
    mfa_recovery_codes       JSONB,

    status                   VARCHAR(32)  NOT NULL DEFAULT 'active',

    created_at               TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at               TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version                  INTEGER   NOT NULL DEFAULT 0,
    deleted_at               TIMESTAMP
);

CREATE UNIQUE INDEX uk_iam_account_identifier ON iam_account (tenant_id, account_type, identifier) WHERE deleted_at IS NULL;

CREATE INDEX idx_iam_account_user_id ON iam_account (user_id);

COMMENT ON TABLE  iam_account IS '认证凭证表：account_type/identifier 标识登录方式（email/phone/oidc），password_hash/mfa 承载认证';
COMMENT ON COLUMN iam_account.tenant_id          IS '租户 code（shared schema 显式隔离）';
COMMENT ON COLUMN iam_account.account_type        IS '账号类型：email/phone/oidc';
COMMENT ON COLUMN iam_account.identifier          IS '登录标识（邮箱/手机号/OIDC sub）';
COMMENT ON COLUMN iam_account.password_hash      IS '密码 hash（OIDC 类型可空）';
COMMENT ON COLUMN iam_account.mfa_type           IS 'MFA 类型：totp/none';
COMMENT ON COLUMN iam_account.mfa_secret         IS 'MFA secret（base32，AES 加密后存储）';
COMMENT ON COLUMN iam_account.mfa_recovery_codes IS 'MFA 恢复码 JSONB 数组（哈希后存储，使用一次即删除）';
