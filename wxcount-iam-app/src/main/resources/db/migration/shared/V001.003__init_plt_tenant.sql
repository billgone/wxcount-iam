CREATE TABLE plt_tenant (
    id                    BIGSERIAL    PRIMARY KEY,

    code                  VARCHAR(64)  NOT NULL,
    name                  VARCHAR(255) NOT NULL,
    status                VARCHAR(32)  NOT NULL DEFAULT 'active',

    brand_config          JSONB,
    billing_plan          VARCHAR(64),

    created_at            TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at            TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version               INTEGER   NOT NULL DEFAULT 0,
    deleted_at            TIMESTAMP
);

CREATE UNIQUE INDEX uk_plt_tenant_code ON plt_tenant (code) WHERE deleted_at IS NULL;

CREATE INDEX idx_plt_tenant_status ON plt_tenant (status);

COMMENT ON TABLE  plt_tenant IS '控制面租户注册表：租户身份/状态/品牌（身份段语义；五件套数据面位置见 tangka_infra_location）';
COMMENT ON COLUMN plt_tenant.code               IS '租户编码（全局唯一，DNS 兼容字符，用于 URL / bucket / index 命名）';
