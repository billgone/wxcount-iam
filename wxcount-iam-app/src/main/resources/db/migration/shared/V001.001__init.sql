SELECT 1;

CREATE TABLE event_signing_key (
    kid         VARCHAR(64)  PRIMARY KEY,
    kty         VARCHAR(16)  NOT NULL,
    crv         VARCHAR(16)  NOT NULL,
    public_x    VARCHAR(128) NOT NULL,
    private_key VARCHAR(128) NOT NULL,
    alg         VARCHAR(16)  NOT NULL,
    enabled     BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE event_subscription (
    id           VARCHAR(32)   PRIMARY KEY,
    callback_url VARCHAR(2048) NOT NULL UNIQUE,
    event_types  TEXT          NOT NULL,
    secret       VARCHAR(128)  NULL,
    status       VARCHAR(16)   NOT NULL,
    created_at   TIMESTAMPTZ   NOT NULL DEFAULT now()
);

CREATE TABLE event_dead_letter (
    id              BIGSERIAL   PRIMARY KEY,
    subscription_id VARCHAR(32) NOT NULL,
    event_id        VARCHAR(32) NOT NULL,
    payload         TEXT        NOT NULL,
    error           TEXT        NOT NULL,
    failed_at       TIMESTAMPTZ NOT NULL DEFAULT now(),
    attempts        INTEGER     NOT NULL
);
