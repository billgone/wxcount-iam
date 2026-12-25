# Security Policy

wxcount-iam is the standalone identity service for the wxcount platform: an OAuth 2.0 /
OpenID Connect provider (Spring Authorization Server) plus tenant-scoped identity and
authorization APIs. It is designed to run on a trusted intranet in front of internal
services, which verify its Ed25519-signed access tokens via the published JWKS.

## Supported versions

| Version | Supported |
|---|---|
| 0.3.x | yes (first public release line) |
| < 0.3.0 | no (internal pre-release iterations) |

## Reporting a vulnerability

Please do **not** report security vulnerabilities through public GitHub issues.

- Preferred: open a private vulnerability report via
  [GitHub Security Advisories](https://github.com/billgone/wxcount-iam/security/advisories).
- Alternatively, email **qiangyt@wxcount.com** (please use a descriptive subject such as
  "wxcount-iam security report").

Include as much of the following as you can: affected version, reproduction steps or
PoC, impact assessment, and any suggested fix. You will get an initial response within
a few days; we will keep you informed as the fix progresses and credit you in the
release notes unless you prefer to stay anonymous.

## Authentication model (what is enforced)

- Passwords are stored with BCrypt (via Spring's `DelegatingPasswordEncoder`,
  `{bcrypt}`-prefixed hashes in the database).
- The platform super-admin account is bootstrapped from deployment environment
  variables: it is created only when the account table is empty and all three
  configuration keys are present. There is no default password — deployments must
  inject one.
- Access tokens are Ed25519-signed JWTs (default TTL 15 minutes). Refresh tokens
  (default TTL 7 days) rotate on every use; a replayed refresh token is rejected.
  Token revocation follows RFC 7009 (`POST /oauth2/revoke`) and cascades to the
  access tokens of the same authorization.
- Public keys are published at `GET /oauth2/jwks`, with OpenID discovery at
  `/.well-known/openid-configuration` (both anonymous). The signing key is an
  Ed25519 PEM kept outside the database (file, mode 0600, auto-generated on first
  start); the private key never enters the database or logs.
- Login failures are rate-limited: 5 consecutive failures lock the identifier for
  15 minutes, and locked attempts are rejected with the same message as a wrong
  password (no account enumeration). The throttle is in-memory and per-instance.
- Cross-tenant isolation is enforced server-side and covered by integration tests:
  cross-tenant access yields 404 (not 403), so resource existence is not disclosed.

## Known limitations in the current release

These are gaps we choose to state explicitly so deployers can decide whether the
current release fits their environment and can compensate at the reverse proxy where
needed:

1. **Password change does not revoke existing tokens.** Access tokens are stateless
   JWTs; there is no server-side logout endpoint and no token blacklist or version
   mechanism yet. Per-authorization revocation via RFC 7009 is available.
2. **Two administrative endpoints are currently anonymous** (`/api/event-subscriptions`
   and `/api/admin/events/sync`); gating them behind the platform-admin authority is a
   planned follow-up. Restrict them at the reverse proxy in the meantime.
3. **`/devtools/**` is an unauthenticated test-facility endpoint** (tenant identity
   provisioning). Production deployments must block the `/devtools/` prefix at the
   reverse proxy.
4. **No security response headers** (CSP, X-Frame-Options, ...) are emitted by the
   service itself; put a reverse proxy in front that sets them.
5. **Login auditing is not persisted yet.** An audit table exists, but login
   success/failure is currently only recorded in application logs.
6. **Password strength is validated only for the platform-admin password change**
   (minimum 14 chars with mixed character classes, 90-day rotation, last 5 passwords
   blocked). Tenant user registration and invite acceptance do not enforce strength
   yet.
7. **Invite tokens are delivered via application logs in this release** (SMTP
   integration is pending). They are stored hashed, but anyone with access to the
   logs can read them.
8. **Plain HTTP only.** Terminate TLS at a reverse proxy. Set the JWT signing secret
   explicitly in production via `WXCOUNT_IAM_JWT_SECRET` — the default in the
   shipped configuration is a development value.

## Deployment guidance

- Run the service on a trusted network; do not expose it unfiltered to the public
  internet.
- Terminate TLS and set security headers at a reverse proxy; block `/devtools/` and
  the two anonymous admin endpoints listed above at the proxy until they are gated
  in-code.
- Inject all secrets (platform-admin bootstrap password, JWT signing secret) via
  environment variables; never rely on development defaults.

## Security update policy

Security fixes are released as patch versions and announced in the release notes of
this repository.
