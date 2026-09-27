CREATE TABLE plt_config (
    id                    BIGSERIAL    PRIMARY KEY,

    config_key            VARCHAR(255) NOT NULL,
    config_value          JSONB        NOT NULL,
    description           TEXT,

    updated_by            BIGINT,       -- 关联 plt_admin.id（不加 FK，便于跨表查询）

    created_at            TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at            TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version               INTEGER   NOT NULL DEFAULT 0,
    deleted_at            TIMESTAMP
);

CREATE UNIQUE INDEX uk_plt_config_config_key ON plt_config (config_key) WHERE deleted_at IS NULL;

COMMENT ON TABLE  plt_config IS '控制面平台默认配置：embedding/rerank 模型默认值、检索参数、功能开关';
COMMENT ON COLUMN plt_config.config_key   IS '配置项键名（如 default_llm_model / default_embedding_model）';
COMMENT ON COLUMN plt_config.config_value IS '配置项值（JSONB，结构因 key 而异）';
