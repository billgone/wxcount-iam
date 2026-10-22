CREATE TABLE plt_admin (
    id                    BIGSERIAL    PRIMARY KEY,

    username              VARCHAR(64)  NOT NULL,
    email                 VARCHAR(255) NOT NULL,

    password_hash         VARCHAR(255) NOT NULL,
    password_changed_at   TIMESTAMP,
    password_history      JSONB,       -- 历史密码 hash 数组，防止重用

    mfa_enabled           BOOLEAN      NOT NULL DEFAULT FALSE,
    totp_secret           VARCHAR(255),  -- 加密存储的 base32 secret
    totp_recovery_codes   JSONB,       -- 一次性恢复码数组

    status                VARCHAR(32)  NOT NULL DEFAULT 'active',
    role                  VARCHAR(32)  NOT NULL DEFAULT 'SUPER_ADMIN',
    last_login_at         TIMESTAMP,

    created_at            TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at            TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version               INTEGER   NOT NULL DEFAULT 0,
    deleted_at            TIMESTAMP
);

CREATE UNIQUE INDEX uk_plt_admin_username ON plt_admin (username) WHERE deleted_at IS NULL;

CREATE UNIQUE INDEX uk_plt_admin_email    ON plt_admin (email) WHERE deleted_at IS NULL;

COMMENT ON TABLE  plt_admin IS '控制面超管账号表：tangka 公司内部使用，独立认证体系（不走 OAuth2 AS）';
COMMENT ON COLUMN plt_admin.totp_secret         IS 'TOTP secret（base32 编码，AES 加密后存储）';
COMMENT ON COLUMN plt_admin.totp_recovery_codes IS '一次性恢复码 JSONB 数组（哈希后存储，使用一次即删除）';
COMMENT ON COLUMN plt_admin.password_history   IS '历史密码 hash JSONB 数组（最近 N 条，新密码不可与历史重复）';
COMMENT ON COLUMN plt_admin.password_changed_at IS '最近一次密码修改时间（90 天轮换校验基准）';
