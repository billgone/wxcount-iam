CREATE TABLE idp_signing_key (
    kid         VARCHAR(64)  NOT NULL PRIMARY KEY,

    kty         VARCHAR(16)  NOT NULL,
    crv         VARCHAR(16)  NOT NULL,
    public_x    VARCHAR(128) NOT NULL,
    alg         VARCHAR(16)  NOT NULL,

    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    retired_at  TIMESTAMP
);

CREATE INDEX idx_idp_signing_key_retired ON idp_signing_key (retired_at);

COMMENT ON TABLE  idp_signing_key        IS 'IdP 签名公钥登记（Ed25519；私钥文件不落库，本表只存公开材料 + 轮换生命周期）';
COMMENT ON COLUMN idp_signing_key.kid      IS 'RFC 7638 JWK SHA-256 指纹（base64url），天然主键，重启/轮换的稳定标识';
COMMENT ON COLUMN idp_signing_key.kty      IS 'JWK key type（Ed25519 固定 OKP）';
COMMENT ON COLUMN idp_signing_key.crv      IS '椭圆曲线（Ed25519 固定 Ed25519）';
COMMENT ON COLUMN idp_signing_key.public_x IS 'JWK 公开 x 参数（base64url，32 字节公钥）';
COMMENT ON COLUMN idp_signing_key.alg      IS '签名算法（Ed25519 固定 EdDSA）';
COMMENT ON COLUMN idp_signing_key.retired_at IS '轮换退役时刻（NULL=活跃；非 NULL 经 retention 查询过滤后下架）';
