CREATE TABLE IF NOT EXISTS tangka_infra_location (
    tenant_id              VARCHAR(64)  NOT NULL PRIMARY KEY,

    db_schema              VARCHAR(255) NOT NULL,
    es_index_prefix        VARCHAR(255) NOT NULL,
    minio_bucket           VARCHAR(255) NOT NULL,
    redis_prefix           VARCHAR(255) NOT NULL,
    hatchet_tenant_key     VARCHAR(255) NOT NULL,

    hatchet_tenant_id      VARCHAR(36),
    hatchet_token          TEXT,

    status                 VARCHAR(16)  NOT NULL DEFAULT 'active',

    created_at             TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE  tangka_infra_location                IS '五件套数据面位置表：PG schema / ES index / MinIO bucket / Redis prefix / Hatchet tenant（P7 拆分后五件套位置唯一权威源）';
COMMENT ON COLUMN tangka_infra_location.tenant_id      IS '租户编码（= plt_tenant.code，主键，一租户一行）';
COMMENT ON COLUMN tangka_infra_location.db_schema      IS 'PG 数据面 schema 名（约定 tenant_<code>）';
COMMENT ON COLUMN tangka_infra_location.es_index_prefix IS 'ES index 前缀（约定 tenant_<code>，最终 index = tenant_<code>_<logical>）';
COMMENT ON COLUMN tangka_infra_location.minio_bucket   IS 'MinIO bucket 名（约定 tenant-<code>，DNS 连字符）';
COMMENT ON COLUMN tangka_infra_location.redis_prefix   IS 'Redis key 前缀（约定 t:<code>:）';
COMMENT ON COLUMN tangka_infra_location.hatchet_tenant_key IS 'Hatchet 租户键（约定 tenant_<code>）';
COMMENT ON COLUMN tangka_infra_location.hatchet_tenant_id IS 'Hatchet 引擎 tenant UUID（provision 5b mint 后回填；可空）';
COMMENT ON COLUMN tangka_infra_location.hatchet_token  IS 'Hatchet JWT token（per-tenant hatchet 认证令牌；可空）';
COMMENT ON COLUMN tangka_infra_location.status           IS '生命周期状态（active/disabled/deleted——tenant.disabled/deleted 远程事件处置标记）';
COMMENT ON COLUMN tangka_infra_location.created_at     IS '开通时刻（业务段写入行的时刻）';
