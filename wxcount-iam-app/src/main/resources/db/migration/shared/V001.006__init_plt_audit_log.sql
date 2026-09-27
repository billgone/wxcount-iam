CREATE TABLE plt_audit_log (
    id                    BIGSERIAL    PRIMARY KEY,

    actor_admin_id        BIGINT,       -- plt_admin.id（无 FK，跨表查询方便）

    action                VARCHAR(128) NOT NULL,
    target_type           VARCHAR(64)  NOT NULL,
    target_id             VARCHAR(255),

    tenant_code           VARCHAR(64),

    metadata              JSONB,

    created_at            TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_plt_audit_log_tenant_code ON plt_audit_log (tenant_code);

CREATE INDEX idx_plt_audit_log_created_at  ON plt_audit_log (created_at);

CREATE INDEX idx_plt_audit_log_actor       ON plt_audit_log (actor_admin_id);

COMMENT ON TABLE  plt_audit_log IS '控制面审计日志：超管操作、provisioning/migration、计费操作';
COMMENT ON COLUMN plt_audit_log.actor_admin_id IS '操作主体（plt_admin.id，无 FK 约束便于审计跨表查询）';
COMMENT ON COLUMN plt_audit_log.action        IS '操作动作（如 provision_tenant / update_plt_config）';
COMMENT ON COLUMN plt_audit_log.target_type   IS '操作对象类型（如 tenant / config / admin）';
COMMENT ON COLUMN plt_audit_log.target_id     IS '操作对象 ID（字符串，适配不同 ID 类型）';
COMMENT ON COLUMN plt_audit_log.tenant_code   IS '被操作的 tenant code（平台级操作填 NULL，跨租户事件填具体 code）';
COMMENT ON COLUMN plt_audit_log.metadata      IS '操作详情 JSONB（含请求参数、变更前后值等）';
