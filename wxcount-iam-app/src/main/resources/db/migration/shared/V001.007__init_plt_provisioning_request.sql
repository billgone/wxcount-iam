CREATE TABLE plt_provisioning_request (
    id                       BIGSERIAL    PRIMARY KEY,

    requested_by_admin_id    BIGINT       NOT NULL REFERENCES plt_admin(id),

    tenant_code              VARCHAR(64),
    tenant_name              VARCHAR(255),                               -- 租户显示名（申请时记录，审计用；Service 创建时总 set）

    request_type             VARCHAR(64)  NOT NULL,
    status                   VARCHAR(32)  NOT NULL DEFAULT 'pending',

    payload                  JSONB,
    result                   JSONB,

    processed_by_admin_id    BIGINT       REFERENCES plt_admin(id),
    processed_at             TIMESTAMP,
    error_message            TEXT,

    created_at               TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at               TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version                  INTEGER   NOT NULL DEFAULT 0,
    deleted_at               TIMESTAMP,

    CONSTRAINT chk_plt_prov_req_status       CHECK (status IN ('pending','approved','rejected','in_progress','triggered','completed','failed')),
    CONSTRAINT chk_plt_prov_req_request_type CHECK (request_type IN ('create_tenant','delete_tenant','resize_storage','change_plan','purge_data','toggle_status'))
);

CREATE INDEX idx_plt_prov_req_status        ON plt_provisioning_request (status);
CREATE INDEX idx_plt_prov_req_tenant_code   ON plt_provisioning_request (tenant_code);
CREATE INDEX idx_plt_prov_req_requested_by  ON plt_provisioning_request (requested_by_admin_id);

CREATE UNIQUE INDEX uk_plt_prov_req_open_tenant ON plt_provisioning_request (tenant_code)
    WHERE status IN ('pending','approved','in_progress');

COMMENT ON TABLE  plt_provisioning_request IS '控制面 provisioning 请求记录：tenant 开通 / 资源扩容 / 配置变更等异步操作的可审计状态机';
COMMENT ON COLUMN plt_provisioning_request.request_type          IS '操作类型：create_tenant/delete_tenant/resize_storage/change_plan/purge_data/toggle_status';
COMMENT ON COLUMN plt_provisioning_request.status                 IS '状态机：pending→approved→in_progress→triggered→completed | rejected | failed（triggered = 业务段已触发在跑）';
COMMENT ON COLUMN plt_provisioning_request.payload               IS '请求参数 JSONB（如 {"db_schema":"tenant_xxx","billing_plan":"enterprise"}）';
COMMENT ON COLUMN plt_provisioning_request.result                 IS '完成后写入的结果 JSONB（如 {"provisioned_at":"2026-..."}）';
COMMENT ON COLUMN plt_provisioning_request.requested_by_admin_id  IS '请求发起人（FK shared.plt_admin.id）';
COMMENT ON COLUMN plt_provisioning_request.processed_by_admin_id  IS '实际处理人（FK shared.plt_admin.id，可不同于发起人）';
