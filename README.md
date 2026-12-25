> [!WARNING]
> **Not ready for public release.** This repository is currently public only to facilitate ongoing engineering work (CI, publishing infrastructure). The project has not been officially released — everything here is subject to change and should not be treated as a published version.

English | [简体中文](README.zh.md)

# wxcount-iam

The standalone identity service (IAM) of the wxcount platform: an OAuth 2.0 / OpenID Connect provider
plus tenant-scoped identity APIs and a platform administration surface. A two-module Maven reactor
(groupId `com.wxcount.iam`, Java package root `com.wxcount.iam.*`, Java 25 + Spring Boot 4.1; the
single source of versioning is the `-Drevision` line in `.mvn/maven.config`, resolved by
flatten-maven-plugin at install/deploy time):

| Module | Role |
|------|------|
| `wxcount-iam-sdk` | Contract jar: API interfaces + DTO records, zero dependencies (no Spring/Jackson) — the server-side carrier of the "controller implements sdk interface" three-party contract pattern; consumers (Generated Clients, generated from OpenAPI) call the REST endpoints remotely |
| `wxcount-iam-app` | The Spring Boot service itself (web + actuator + jdbc/flyway, PG business database `wxcount_iam`; RabbitMQ messaging surface): controllers implement sdk interfaces; the revision is injected via the spring-boot-maven-plugin build-info as `BuildProperties` (startup fails fast when missing — no placeholder fallback) |

Static analysis: PMD + SpotBugs + Spotless, configured in the parent pom's pluginManagement plus a
`check` profile (activated with `mvn verify -Pcheck`); ruleset/excludeFilterFile point at the
repo-root `config/` directory.

## Building from source

Plain Maven works out of the box:

```bash
mvn install              # compile + package + unit tests
mvn install -DskipTests  # skip tests
```

mvnd / mvnw work as well. Integration tests (`src/it/`) rely on an internal test environment and are
not published with the public repo; public CI (`.github/workflows/`) runs unit tests plus a Python
client smoke check.

## Public Maven Repositories (Pages / Central)

Public consumption goes through two Maven repositories — files for the same version are
byte-identical, while Central carries only the subset of versions manually selected for release:

- **GitHub Pages repo (everyday versions)**: `https://billgone.github.io/maven` — published
  immediately on every official release (the GitHub Actions `Release Maven Pages` workflow),
  static and read-only.
- **Maven Central (periodic versions)**: the `Release` workflow (surface=all/maven) re-packages the
  **exact same set of files** from the Pages repo's release manifest (after SHA-256 verification)
  and uploads the bundle to central.sonatype.com — Central is never rebuilt from source and is
  published periodically at the team's discretion. A successful `upload-central` run only means the
  bundle has been uploaded and passed Central Portal validation; under the default `USER_MANAGED`
  mode, once a deployment reaches `VALIDATED`, a maintainer must manually review it and click
  Publish on the Central Portal Deployments page — artifacts are live on Maven Central only after
  reaching `PUBLISHED`.

**Content boundary of the public Maven repo**: only two artifacts — the parent POM
(`com.wxcount.iam:wxcount-iam-parent`) and the contract jar (`com.wxcount.iam:wxcount-iam-sdk`,
API interfaces + DTOs, for business systems integrating with IAM). **`wxcount-iam-app` is NOT
published as a dependency** — it is a Docker deliverable (the service image); the artifact does not
exist in the public Maven repos.

Consumer configuration (pom.xml):

```xml
<repositories>
    <repository>
        <id>wxcount-maven</id>
        <url>https://billgone.github.io/maven</url>
        <releases><enabled>true</enabled></releases>
    </repository>
</repositories>

<dependency>
    <groupId>com.wxcount.iam</groupId>
    <artifactId>wxcount-iam-sdk</artifactId>
    <version>0.5.0</version>
</dependency>
```

- **Version strategy**: pin exact versions for production consumption. Dynamic versions
  (`LATEST`/ranges) against the static Pages repo depend on `maven-metadata.xml`, and Maven caches
  release artifacts locally — `mvn -U` is needed to pick up a new resolution.
- **Signature verification**: all artifacts carry GPG signatures, fingerprint
  `6C1F74FA8C7688861CFD653FF1D76E039925D973`; the public key is the
  [`tools/keys/wxcount-release.asc`](https://github.com/billgone/maven/blob/master/tools/keys/wxcount-release.asc)
  file in the `billgone/maven` repo — import it and verify explicitly with `gpg --verify`.

## Deployment (wxcount-iam/deploy/, self-contained Compose)

The stack consists of the app (the Spring Boot service) + pg (business database `wxcount_iam`, the
Flyway migration carrier, ephemeral with no data volume) + rabbitmq (the management variant) +
`wxcount-iam-init` (a one-shot container: idempotently creates the `wxcount_iam` vhost plus a
dedicated `wxcount-iam` account — least privilege, no tags, permissions limited to this vhost):

```bash
cd deploy
cp <your env file> .env       # keys required by compose interpolation (see "env contract" below)
docker compose --env-file .env up -d && docker wait wxcount-iam-init   # readiness gate: init container exit code
docker compose down --remove-orphans                                   # tear down; add -v to also drop volumes
```

- **Fixed ports**: app 28080 | pg 25433 | rabbitmq management console 25673; AMQP 5672 is
  deliberately not mapped to the host (in-stack access only).
- **env contract**: compose interpolates via `--env-file .env`. Required keys (`${VAR:?missing}`
  fails fast when absent): `POSTGRES_IMAGE` / `RABBITMQ_IMAGE` (infra image tags) +
  `WXCOUNT_IAM_APP_IMAGE` (the app image, tag = the `-Drevision` of `.mvn/maven.config`); every
  other key has a default (connection coordinates, credentials, TTLs, …) — the authoritative key
  list is the set of `${VAR}` placeholders in `docker-compose.yml`. Personal secrets can be
  overridden by exporting shell variables before `up`.
- **app image**: multi-stage local build via the `Dockerfile` (compose `build:` section; `up`
  builds it automatically when the image is missing); after code changes run
  `docker compose build app` and then `up` again.
- **Optional configuration: edit the yaml directly (no override — the deployment files are the
  configuration)**: pg password / rabbit admin credentials etc. are overridden via `.env` keys;
  everything else is edited directly in `docker-compose.yml`.
- **Default Spring profile is `dev`** (app service `SPRING_PROFILES_ACTIVE: ${SPRING_PROFILES_ACTIVE:-dev}`):
  this stack is a local dev smoke stack; by default it wires the dev/e2e/bench-gated
  `IdpClientSeedRunner` (first-party SPA/machine client seed — a prerequisite of the
  `/oauth2/authorize` login chain) + `MachineClientSeeder` + the dev/e2e CORS bean. The release
  profile never auto-seeds — pass a different profile value explicitly for an unseeded stack.
- **Running the app on the host against the compose pg (zero-config path)**: the datasource defaults
  in `application.yml` (127.0.0.1:25433 / `wxcount_iam` / `wxcount_iam_dev`) match the stack's host
  mapping; the `WXCOUNT_IAM_PG_*` env vars override all of them. In the deployed (compose-internal)
  form the app service env points at in-stack addresses.

## Platform admin accounts and tenant lifecycle

The platform admin surface (`/api/platform/**`) requires a platform token everywhere — admins
obtain it through the IdP login flow (password + TOTP second factor, issued via `/oauth2/authorize`
with the `tangka-platform` client — `tangka-platform` is a built-in OAuth client identifier of the
product), verified as a JWT plus a `tenant==""` platform-token gate. The token's `roles` claim looks
like `["PLATFORM_ADMIN", "<role>"]`, and the `admin_id` claim carries the `plt_admin` primary key
(the identity anchor for authorization and operation attribution). Self-service capabilities after
sign-in: `POST /api/platform/password/change` (204), `GET /api/platform/totp/setup`,
`POST /api/platform/totp/bind` (returns recovery codes).

### Three roles and the two-person rule

`plt_admin` (shared schema) holds the three `PltAdminRole` values — SUPER_ADMIN / ADMIN / OPERATOR.
Capabilities differ on exactly two axes (account administration + approval); every other platform
operation is identical across the three roles:

| Role | Submit provision request | Approve (accept/reject) | Account administration (create/disable/enable/reset password) |
|------|------|------|------|
| OPERATOR | ✅ | ❌ (403 PLT-5036) | ❌ (403 PLT-5034) |
| ADMIN | ✅ | ✅ | ❌ (403 PLT-5034) |
| SUPER_ADMIN | ✅ | ✅ | ✅ |

- **Two-person rule** (enforced in the service layer, on both the approve and reject endpoints): the
  approver must not be the same account as the requester — if the request's `requested_by_admin_id`
  equals the approving token's `admin_id`, the API returns 403 PLT-5035, preventing self-initiated
  and self-approved requests.
- **Attribution comes from the login state**: create/approve/deprovision endpoints always take the
  operator's primary key from the token's `admin_id` claim; request bodies no longer carry identity
  fields (anyone could claim any identity — the signed, verified token claim is the real identity).
  A missing or malformed claim → 401 (PLT-5037 or TOKEN_INVALID depending on the endpoint); no
  guessing, no default values.
- **Legacy token tolerance**: tokens issued before the unified account system carry neither the
  three roles nor `admin_id`; within their TTL window (900s) they pass the basic platform
  capabilities as ADMIN, while attribution/account-administration endpoints always return 401 and
  callers must sign in again for a fresh token.

### Bootstrap injection (initial super admin)

`PlatformAdminBootstrapRunner` — one code path for every environment, no profile gate; when the
`plt_admin` table is empty it creates the initial SUPER_ADMIN from three keys:

| Config key (relaxed binding) | env | Meaning |
|------|------|------|
| `wxcount.iam.platform-admin.bootstrap.username` | `WXCOUNT_IAM_PLATFORM_ADMIN_BOOTSTRAP_USERNAME` | Account name |
| `wxcount.iam.platform-admin.bootstrap.email` | `WXCOUNT_IAM_PLATFORM_ADMIN_BOOTSTRAP_EMAIL` | Email |
| `wxcount.iam.platform-admin.bootstrap.password` | `WXCOUNT_IAM_PLATFORM_ADMIN_BOOTSTRAP_PASSWORD` | Initial password (stored as bcrypt(10); injected via deployment env, never committed) |

Three-state behavior: table empty and all three keys present → create SUPER_ADMIN (status=active);
table non-empty → log info and ignore the config (idempotent, no re-creation on restart); config
missing and table empty → warn and skip, **no fail-fast** (single-module IT/UT runs have no
credentials). `application.yml` does not configure these keys (default null).

### Production account provisioning

1. Inject the three keys via the deployment env — compose uses the
   `${WXCOUNT_IAM_PLATFORM_ADMIN_BOOTSTRAP_PASSWORD:?missing}` form: username/email have team
   defaults (the superadmin group), the password has no default and a missing key refuses to start
   the stack (a production deploy without the key = no super admin can log in).
2. Startup injection creates the initial SUPER_ADMIN.
3. The super admin signs in and creates ADMIN / OPERATOR accounts via `POST /api/platform/admins` —
   initial passwords must satisfy the strong password policy (≥14 chars + upper + lower + digit +
   symbol).
4. All subsequent account issuance goes through the admin surface (create/disable/enable/reset
   password); never insert rows directly into the database.

Internal dev/e2e examples commonly use the weak credential set `superadmin` /
`superadmin@tangka.com` / `superadmin123!` via env injection (`deploy/docker-compose.yml` requires
`WXCOUNT_IAM_PLATFORM_ADMIN_BOOTSTRAP_PASSWORD` explicitly via `:?missing` and does not provide a
default password); public deployments must explicitly provide an independent strong password and
must not reuse the example value.

### Account administration endpoints (SUPER_ADMIN only)

`/api/platform/admins` — anything other than SUPER_ADMIN gets 403 PLT-5034 (before any business
read/write):

| Method + path | Success | Semantics | Key error codes |
|------|------|------|------|
| `POST /api/platform/admins` | 201 | Create an account (username/email/initial password/any role) | 409 PLT-5030 username conflict / 409 PLT-5031 email conflict (including genuine concurrent unique-index hits) / 400 PLT-5018 weak password |
| `GET /api/platform/admins` | 200 | Full listing (including disabled rows; responses never contain password hashes) | — |
| `POST /api/platform/admins/{id}/disable` | 204 | Disable (idempotent: an already-inactive row returns as-is) | 400 PLT-5033 cannot disable yourself / 404 PLT-5032 target not found |
| `POST /api/platform/admins/{id}/enable` | 204 | Enable (idempotent) | 404 PLT-5032 |
| `POST /api/platform/admins/{id}/password/reset` | 204 | Reset the target admin's password (always sets the new value; resetting to the same value still returns 204) | 400 PLT-5018 weak password / 404 PLT-5032 |

Disabling only writes the `status` column (active/inactive). Issued access tokens retain an
inherent **900s validity window** during which they still pass the platform-token role gate; but
every refresh (including authorization_code redemptions) re-reads the current `plt_admin` row and
verifies `status=active`, refusing issuance for disabled, deleted, or missing accounts —
`/oauth2/token` returns 400 `invalid_grant` per the SAS protocol error surface
(`error_description` carries the `IAM-1005` marker; `/oauth2/*` lives inside the Spring Security
filter chain, so the wxcount business-error JSON shape does not apply). Consequently, disabling or
deleting an account cannot be circumvented via the 7-day refresh token renewal chain; once the
current access token expires the admin surface becomes unusable until the account is re-enabled and
the user signs in again.

### Provisioning request endpoints (create / approve)

`/api/platform/provisioning/requests` — any role can create; approval requires ADMIN and above
(OPERATOR gets 403 PLT-5036); the two query endpoints (`GET /{id}`,
`GET /?status=&requestType=`) have no role gate — a platform token suffices:

| Method + path | Permission | Success | Semantics | Key error codes |
|------|------|------|------|------|
| `POST /api/platform/provisioning/requests` | any role | 201 | Create a request (status=PENDING); the requester is attributed from the token `admin_id` | 409 PLT-5002 tenant code already exists / 401 PLT-5037 claim missing |
| `PUT /api/platform/provisioning/requests/{id}/approve` | ADMIN+ | 200 | Approve (triggers the provisioning workflow) | 403 PLT-5035 two-person rule / 404 PLT-5003 request not found / 400 PLT-5004 status is not PENDING |
| `PUT /api/platform/provisioning/requests/{id}/reject` | ADMIN+ | 200 | Reject (PENDING → REJECTED, body may carry a reason) | 403 PLT-5035 two-person rule / 404 PLT-5003 request not found / 400 PLT-5004 status is not PENDING |

### Tenant lifecycle endpoints (deprovision / disable / enable, ADMIN and above)

`/api/platform/tenants` — OPERATOR may only submit provision requests; deprovision/disable/enable
require ADMIN / SUPER_ADMIN (403 PLT-5036):

| Method + path | Permission | Success | Semantics | Key error codes |
|------|------|------|------|------|
| `DELETE /api/platform/tenants/{code}` | ADMIN+ | 200 | Start deprovisioning: active → DEPROVISIONING + create a delete_tenant request + emit `tenant.deleted`; the response body carries `deprovisionRequestId` (the reporting locator) | 404 PLT-5038 tenant not found / 409 PLT-5039 status is not active / 409 PLT-5008 open request exists |
| `PUT /api/platform/tenants/{code}/disable` | ADMIN+ | 204 | Temporary suspension: active → suspended + emit `tenant.disabled` (idempotent: already suspended is skipped) | 404 PLT-5038 / 409 PLT-5039 deprovisioning/deprovisioned cannot be disabled |
| `PUT /api/platform/tenants/{code}/enable` | ADMIN+ | 204 | Re-enable: suspended → active (no event; routing reload applies it naturally; idempotent) | 404 PLT-5038 / 409 PLT-5039 status is not suspended (the deprovision chain is one-way; re-provisioning starts with a new request) |

Deprovision chain state machine: `active → DEPROVISIONING` (event emitted, waiting for business
systems to report cleanup; `ProvisioningReconcileTask` re-emits `tenant.deleted` on timeout)
`→ DEPROVISIONED` (identity data deleted, rows retained for audit). The `tenant.deleted` event
payload = `tenantCode` + `deprovisionRequestId` — the report API locates by request id, never by
guessing from the tenant code.

### Reconciliation fallback (ProvisioningReconcileTask)

`plt.deprovision.reconcile.interval-ms` (default 60s) periodic scheduling — a fallback that must run
even in single-database production form (not gated on routing):

- **Deprovision leg** (gated by `plt.deprovision.report-timeout`, default 30min): when
  DEPROVISIONING exceeds the timeout without complete reports → re-emit `tenant.deleted`, throttled
  with an explicit `setUpdatedAt` (at most once per timeout window).
- **No automatic re-delivery on the provisioning side**: when a provision request is stuck or
  failed, the system does not automatically re-emit `tenant.provisioned`; the recovery path is the
  admin retry endpoint `POST /internal/provisioning/requests/{requestId}/retry` — a stuck
  `triggered` request is flipped back to `in_progress` in one transaction with the event re-emitted
  in the same transaction (see the endpoint table below). A single, auditable recovery entry point;
  automatic re-delivery would carry a new event_id each time and be treated as "not yet triggered"
  by the trigger-claim endpoint (`POST .../trigger` flips to `triggered` in one transaction,
  duplicate claims 409), running the business-side workflow twice — which is exactly why automatic
  re-delivery is not provided.

### Deprovision report endpoint (called by business systems)

`POST /internal/deprovision/{requestId}/report` — Bearer service credential (issued on the business
system side from its `wxcount.iam.admin-token` config) + is_super gate; the business system reports
the cleanup result after cleaning up its own resources; 204 with no response body:

- Request body: `source` (required, currently `tangka`), `status` (required, `DONE` / `FAILED`,
  case-insensitive), `detail` (optional).
- `DONE` → delete identity data (iam rows + the machine client triple) + tenant terminal state
  DEPROVISIONED + request COMPLETED; duplicate reports are idempotently skipped.
- `FAILED` → the tenant stays DEPROVISIONING with the detail written to the request's
  `error_message`, waiting for the reconciliation task to re-emit the event on timeout.
- Key error codes: 401 missing Bearer / 403 KB-2027 not is_super / 404 PLT-5041 request not found /
  400 PLT-5040 not a deprovision request, unreportable state, or unrecognized status value.

### Business-system read/report API (Bearer admin-token + is_super)

Server endpoints replacing direct platform-table reads / direct request-table writes by business
systems (`/internal/**` sits inside the tenant auth chain: no Bearer → 401; not is_super → 403
KB-2027):

| Method + path | Success | Semantics | Key error codes |
|------|------|------|------|
| `GET /internal/tenants/{code}` | 200 | Tenant routing lookup (the business system decides to reject or divert on non-active) | 404 PLT-5038 |
| `GET /internal/tenants?status=` | 200 | Tenant listing (optional status filter, defaults to all; no ordering guarantee) | — |
| `GET /internal/platform-config` | 200 | Full platform default config (`plt_config`, the top default layer of the business system's config inheritance chain) | — |
| `GET /internal/provisioning/requests?tenantCode=&status=` | 200 | Provision request query (the business system's reconciliation-rebuild anchor / event-handler re-emit safety gate; queried by tenant code, optional status filter, id descending, empty array with 200 when none) | 400 WXCOUNT-4000 missing tenantCode / 400 SYS-3007 unrecognized status value |
| `POST /internal/provisioning/{requestId}/business-status` | 204 | Business-side progress report (replaces writing the request table directly) | 400 PLT-5042 unrecognized status value / 404 PLT-5003 request not found / 409 PLT-5039 illegal transition |
| `POST /internal/provisioning/{requestId}/reconcile-reopen` | 204 | Reconciliation-rebuild reopen (completed/failed → in_progress + currentStep=3, idempotent for already-open requests) | 404 PLT-5003 / 409 PLT-5039 tenant not active / 409 PLT-5008 another open request |
| `POST /internal/provisioning/requests/{requestId}/trigger` | 200 | Business-side trigger claim (a placeholder taken before the business system triggers its workflow; flips approved/in_progress → triggered in one transaction; 200 body `{"requestId":N,"status":"triggered"}`) | 404 PLT-5003 request not found / 400 PLT-5004 not CREATE_TENANT or not triggerable / 409 PLT-5039 already triggered (claim failed) |
| `POST /internal/provisioning/requests/{requestId}/retry` | 200 | Admin manual retry (a stuck triggered request flips back to in_progress in one transaction with `tenant.provisioned` re-emitted in the same transaction; 200 body `{"requestId":N,"status":"in_progress"}` — no automatic re-delivery exists; this is the only recovery path) | 404 PLT-5003 request not found / 400 PLT-5004 not a triggered request / 404 PLT-5038 tenant row missing / 409 PLT-5039 tenant not active |

DTO fields:

- `TenantDto`: `code` / `name` / `status` (active / suspended / DEPROVISIONING / DEPROVISIONED) /
  `brandConfig` (optional, branding-layer JSONB) / `billingPlan` (optional).
- `PlatformConfigDto`: `key` / `value` (JSONB) / `description` (optional).
- `ProvisioningRequestDto`: `requestId` / `tenantCode` / `status` (DB lowercase values, e.g.
  `in_progress`) / `requestType` (DB lowercase values, e.g. `create_tenant`) / `currentStep`
  (optional, from the payload jsonb) / `updatedAt` (optional, ISO-8601).
- `BusinessStatusRequest`: `status` (required, IN_PROGRESS / COMPLETED / FAILED,
  case-insensitive) / `currentStep` (optional, merged into the request's `payload.currentStep`
  without clobbering business parameters) / `detail` (optional, written to the request's
  `error_message`).

Legal business-side report transitions: `APPROVED → IN_PROGRESS / FAILED`,
`IN_PROGRESS → IN_PROGRESS / COMPLETED / FAILED`, `TRIGGERED → IN_PROGRESS` (triggered = the
business workflow has been triggered and is running; the `POST .../trigger` endpoint owns this
flip; an IN_PROGRESS report in this state only advances `payload.currentStep` without flipping the
status — flipping back to IN_PROGRESS would reopen the claim window and run the business workflow
twice), `TRIGGERED → COMPLETED / FAILED` (terminal, status-flipping reports), `FAILED →
IN_PROGRESS`; a COMPLETED request reporting COMPLETED again is idempotently skipped.

**FAILED automatically triggers unified deprovisioning**: when `IN_PROGRESS / TRIGGERED → FAILED`
lands (the before state of the first failure after triggering is usually `triggered` — progress
reports never flip back to IN_PROGRESS), the same transaction enters the same deprovision
orchestration as a manual deprovision — creating a `delete_tenant` request (attributed to the
original requester `requested_by_admin_id`) + flipping the tenant to `DEPROVISIONING` + publishing
`tenant.deleted` (the event leaves MQ only after the transaction commits); the business system
reports DONE per the event payload to close out `DEPROVISIONED`. Idempotency: a duplicate FAILED
report on an already-FAILED request is blocked by the state machine (409 PLT-5039) and does not
re-trigger; if the tenant is no longer active (a concurrent manual deprovision won) → idempotent
skip, the report still succeeds. Trigger failures (missing tenant row / request-creation conflict)
propagate as-is and roll back the whole report (the FAILED write is undone too); the reporter can
retry the whole report — the half-state "FAILED recorded but deprovision not triggered" cannot
exist.

## License

wxcount-iam is released under the **Mozilla Public License 2.0** (MPL 2.0) — an OSI-approved open
source license. Key properties:

- **File-level copyleft**: modified MPL source files must stay open source under MPL 2.0;
  unmodified files and new files may be released under other licenses
- **Larger works may use different terms**: when MPL files are combined with proprietary code into
  a larger work, the whole does not have to be re-licensed under MPL
- **Patent grant**: contributors grant users a patent license, with a defensive termination clause
- **No additional use restrictions**: usable in commercial products and for external services

wxcount-iam is the standalone identity service of the wxcount platform (OAuth 2.0 / OpenID Connect
provider + tenant-scoped identity APIs).

See [LICENSE](LICENSE) for the full terms (the English text is authoritative).
