CREATE TABLE iam_invitation (
    id                       VARCHAR(21)  NOT NULL PRIMARY KEY,

    tenant_id                VARCHAR(64)  NOT NULL,

    token_hash               CHAR(64)     NOT NULL,

    email                    VARCHAR(255) NOT NULL,

    team_id                  VARCHAR(21)  NOT NULL REFERENCES iam_team(id) ON DELETE CASCADE,

    expires_at               TIMESTAMP    NOT NULL,

    accepted_at              TIMESTAMP,

    inviter_id               VARCHAR(21)  REFERENCES iam_user(id) ON DELETE SET NULL,

    created_at               TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at               TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version                  INTEGER   NOT NULL DEFAULT 0,
    deleted_at               TIMESTAMP
);

CREATE UNIQUE INDEX uk_iam_invitation_token_hash ON iam_invitation (tenant_id, token_hash) WHERE deleted_at IS NULL;

CREATE INDEX idx_iam_invitation_expires_at ON iam_invitation (expires_at) WHERE deleted_at IS NULL;

COMMENT ON TABLE  iam_invitation IS '用户邀请 token 存储（opaque UUID + SHA-256 hash + 过期 7d + 一次性；iter1-3）';
COMMENT ON COLUMN iam_invitation.tenant_id    IS '租户 code（shared schema 显式隔离）';
COMMENT ON COLUMN iam_invitation.token_hash   IS '邀请 token 的 SHA-256 hash hex（DB 仅存 hash，明文由 InviteService 生成）';
COMMENT ON COLUMN iam_invitation.email        IS '被邀请人 email（accept 时创建 iam_account.identifier）';
COMMENT ON COLUMN iam_invitation.team_id      IS '邀请加入的团队（FK iam_team）';
COMMENT ON COLUMN iam_invitation.expires_at   IS '过期时间（TTL 7d）';
COMMENT ON COLUMN iam_invitation.accepted_at  IS '接受时间（NULL=未接受；一次性，重用拒绝）';
COMMENT ON COLUMN iam_invitation.inviter_id   IS '邀请人（FK iam_user，审计用）';
