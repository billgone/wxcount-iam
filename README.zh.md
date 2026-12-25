> [!WARNING]
> **尚未准备好公开发布。** 本仓当前公开仅为方便实施（CI、发布基础设施等工程工作），项目尚未正式对外发布——内容随时可能变动，请勿视为已发布版本。

[English](README.md) | 简体中文

# wxcount-iam

wxcount 独立身份服务（IAM）：OAuth 2.0 / OpenID Connect provider + 租户级身份 API + 平台管理面。
双模块 maven reactor（groupId `com.wxcount.iam`，Java 包名 `com.wxcount.iam.*`，Java 25 + Spring Boot 4.1；
版本单一源 = `.mvn/maven.config` 的 `-Drevision`，flatten 在 install/deploy 时解析）：

| 模块 | 角色 |
|------|------|
| `wxcount-iam-sdk` | 契约 jar：API 接口 + DTO record，零依赖（不引 Spring/Jackson）——「controller implements sdk 接口」家族三方契约模式的 Server 侧载体；消费方（Generated Client，经 OpenAPI 生成）调 REST 远程端点 |
| `wxcount-iam-app` | Spring Boot 服务本体（web + actuator + jdbc/flyway，PG 业务库 `wxcount_iam`；RabbitMQ 消息面）：controller implements sdk 接口；revision 经 spring-boot-maven-plugin build-info → `BuildProperties` 注入（缺失即启动 fail-fast，不落占位回退） |

静态分析：PMD + SpotBugs + Spotless，配置在 parent pom 的 pluginManagement + `check` profile
（`mvn verify -Pcheck` 激活）；ruleset/excludeFilterFile 指向仓根 `config/`。

## 构建源码

mvn 直接可用：

```bash
mvn install              # 编译 + 打包 + 单元测试
mvn install -DskipTests  # 跳过测试
```

mvnd / mvnw 同样可用。集成测试（`src/it/`）依赖内部测试环境，不随公开仓发布；公开 CI（`.github/workflows/`）
只跑单元测试与 Python client 冒烟口径。

## 公开 Maven 仓库（Pages / Central）

公开消费走两个 Maven 仓库，同一版本的文件字节一致，Central 只含人工挑选的部分版本：

- **GitHub Pages 仓（日常版本）**：`https://billgone.github.io/maven`——每次正式发版
  （GitHub Actions 的 `Release Maven Pages` workflow）立即发布，静态只读。
- **Maven Central（定期版本）**：由 `Release` workflow（surface=all/maven）从 Pages 仓的
  release manifest 复用**同版本同一批文件**（SHA-256 校验后重打包）上传到
  central.sonatype.com——Central 不重新构建，定期择机发布。`upload-central` 成功只代表
  bundle 已上传并通过 Central Portal 校验；默认 `USER_MANAGED` 模式下部署到达 `VALIDATED`
  后，必须由维护者人工登录 Central Portal 的 Deployments 页面 review 并点击 Publish，进入
  `PUBLISHED` 后才真正上架。

**公开 Maven 库的内容边界**：只有两个构件——parent POM（`com.wxcount.iam:wxcount-iam-parent`）
和契约 jar（`com.wxcount.iam:wxcount-iam-sdk`，API 接口 + DTO，供业务系统对接 IAM 用）。
**`wxcount-iam-app` 不作为依赖库发布**——它是 Docker 交付物（服务本体镜像），公共 Maven
仓库里不存在该构件。

消费配置（pom.xml）：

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

- **版本策略**：生产消费建议钉固定版本。动态版本（`LATEST`/版本区间）在静态 Pages 仓上
  依赖 `maven-metadata.xml`，Maven 对 release 构件有本地缓存——需要 `mvn -U`
  才会拉取新解析结果。
- **验签**：全部构件带 GPG 签名，指纹
  `6C1F74FA8C7688861CFD653FF1D76E039925D973`；公钥见 `billgone/maven` 仓
  [`tools/keys/wxcount-release.asc`](https://github.com/billgone/maven/blob/master/tools/keys/wxcount-release.asc)，
  可导入后用 `gpg --verify` 显式验证。

## 部署（wxcount-iam/deploy/，compose 原生自足）

栈组成 = app（Spring Boot 本体）+ pg（业务库 `wxcount_iam`，Flyway 迁移载体，ephemeral 无数据卷）
+ rabbitmq（management 变体）+ `wxcount-iam-init`（一次性容器：幂等建 `wxcount_iam` vhost +
专用账号 `wxcount-iam`——最小权限，无 tags、权限仅限本 vhost）：

```bash
cd deploy
cp <你的 env 文件> .env        # compose 插值所需的键（见下「env 契约」）
docker compose --env-file .env up -d && docker wait wxcount-iam-init   # 就绪门：init 一次性容器退出码
docker compose down --remove-orphans                                   # 拆栈；连数据卷一起清另加 -v
```

- **固定端口**：app 28080 | pg 25433 | rabbitmq 管理台 25673；AMQP 5672 刻意不映射宿主（栈内互访）。
- **env 契约**：compose 以 `--env-file .env` 插值。必填键（`${VAR:?missing}` 缺失即 fail-fast）：
  `POSTGRES_IMAGE` / `RABBITMQ_IMAGE`（infra 镜像 tag）+ `WXCOUNT_IAM_APP_IMAGE`（app 业务镜像，
  tag = `.mvn/maven.config` 的 revision）；其余键均有缺省值（连接坐标、凭证、TTL 等），完整键清单
  以 `docker-compose.yml` 的 `${VAR}` 占位符为准。个人 secrets 需覆盖时 shell export 后再 up。
- **app 镜像**：`Dockerfile` 多阶段本地构建（compose `build:` 段，镜像缺失时 up 自动构建）；
  改代码后需 `docker compose build app` 再 up。
- **可选配置直改 yaml（无 override——部署文件即配置）**：pg 密码 / rabbit admin 凭证等经
  `.env` 键覆盖，其余直改 `docker-compose.yml`。
- **Spring profile 缺省 `dev`**（app 服务段 `SPRING_PROFILES_ACTIVE: ${SPRING_PROFILES_ACTIVE:-dev}`）：
  本栈是本地 dev 冒烟栈，缺省装配 dev/e2e/bench 门的 `IdpClientSeedRunner`（第一方 SPA/机器 client
  seed——`/oauth2/authorize` 登录链的前提）+ `MachineClientSeeder` + dev/e2e 门的 CORS bean。
  release 不自动 seed 的语义不变——要起不 seed 的栈显式传其他 profile 值。
- **宿主机直跑 app 连 compose pg（零配置路径）**：`application.yml` 的 datasource 缺省值
  （127.0.0.1:25433 / `wxcount_iam` / `wxcount_iam_dev`）= compose 栈宿主映射，`WXCOUNT_IAM_PG_*`
  env 全覆盖；部署态（compose 内）经 app 服务段 env 指向栈内地址。

## 平台管理员账号体系与租户生命周期

平台管理面（`/api/platform/**`）统一要求平台 token——管理员经 IdP 登录流换取（密码 + TOTP 二步，
`/oauth2/authorize` + `tangka-platform` client 签发——`tangka-platform` 是产品内置的 OAuth
client 标识），JWT 验签 + `tenant==""` 过平台 token 门。
token 的 `roles` claim 形如 `["PLATFORM_ADMIN", "<三角色>"]`，`admin_id` claim 载 `plt_admin`
主键（判权与操作署名的身份锚点）。认证后自助能力：`POST /api/platform/password/change`（204）、
`GET /api/platform/totp/setup`、`POST /api/platform/totp/bind`（返回恢复码）。

### 三角色与四眼原则

`plt_admin` 表（shared schema）的 `PltAdminRole` 三值——SUPER_ADMIN / ADMIN / OPERATOR。
能力差异只有两条线（账号管理权 + 审批权），其余平台操作三角色一致：

| 角色 | 提开通申请 | 审批（通过/拒绝） | 账号管理（建/停用/启用/重置密码） |
|------|------|------|------|
| OPERATOR | ✅ | ❌（403 PLT-5036） | ❌（403 PLT-5034） |
| ADMIN | ✅ | ✅ | ❌（403 PLT-5034） |
| SUPER_ADMIN | ✅ | ✅ | ✅ |

- **四眼原则**（服务层强制，审批通过/拒绝两端点同规则）：审批人不得与申请人同一账号——申请单
  `requested_by_admin_id` 与审批 token 的 `admin_id` 相同即 403 PLT-5035，防单人自开自批。
- **署名接登录态**：建单/审批/注销端点操作人主键一律取 token `admin_id` claim，请求体不再自报
  身份字段（自称谁都能写，token claim 才是验签过的真实身份）；claim 缺席/异形 → 401
  （PLT-5037 或 TOKEN_INVALID，按端点），不猜身份、不落默认值。
- **存量 token 宽容**：账号体系统一上线前签发的 token 无三角色值、无 `admin_id`，TTL 窗口
  （900s）内按 ADMIN 放行基础平台能力，涉署名/账号管理的端点恒 401，由调用方重登换新 token。

### 启动注入（初始超管）

`PlatformAdminBootstrapRunner`——全环境同一段代码，无 profile 门；`plt_admin` 表空时按三键
建初始 SUPER_ADMIN：

| 配置键（relaxed binding） | env | 说明 |
|------|------|------|
| `wxcount.iam.platform-admin.bootstrap.username` | `WXCOUNT_IAM_PLATFORM_ADMIN_BOOTSTRAP_USERNAME` | 账号名 |
| `wxcount.iam.platform-admin.bootstrap.email` | `WXCOUNT_IAM_PLATFORM_ADMIN_BOOTSTRAP_EMAIL` | 邮箱 |
| `wxcount.iam.platform-admin.bootstrap.password` | `WXCOUNT_IAM_PLATFORM_ADMIN_BOOTSTRAP_PASSWORD` | 初始密码（bcrypt(10) 存储；经部署 env 注入，不进 git） |

三态行为：表空且三键齐 → 建 SUPER_ADMIN（status=active）；表非空 → 记 info 忽略配置（幂等，
重启不重建）；缺配置且表空 → warn 提示后跳过，**不 fail-fast**（单模块 IT/UT 无号可跑）。
`application.yml` 不配这三个键（缺省 null）。

### 生产建号流程

1. 部署 env 注入三键——compose 写 `${WXCOUNT_IAM_PLATFORM_ADMIN_BOOTSTRAP_PASSWORD:?missing}`
   形态：username/email 有团队缺省（superadmin 组），password 无缺省、缺配即拒起栈（生产忘记配
   = 无超管可登录）。
2. 启动注入建初始 SUPER_ADMIN。
3. 超管登录后经 `POST /api/platform/admins` 建 ADMIN / OPERATOR 号——初始密码须满足强密码策略
   （≥14 字符 + 大写 + 小写 + 数字 + 特殊符号）。
4. 后续账号发放全走管理面（建/停用/启用/重置密码），不直连数据库插行。

内部 dev/e2e 示例常用该弱值组合 `superadmin` / `superadmin@tangka.com` /
`superadmin123!`（通过 env 注入，`deploy/docker-compose.yml` 本身经 `:?missing` 强制要求
显式提供 `WXCOUNT_IAM_PLATFORM_ADMIN_BOOTSTRAP_PASSWORD`，不内置默认密码）；公开部署必须
显式提供独立强密码，不得复用示例值。

### 账号管理端点（仅 SUPER_ADMIN）

`/api/platform/admins`——非 SUPER_ADMIN 一律 403 PLT-5034（先于任何业务读写）：

| 方法 + 路径 | 成功 | 语义 | 关键错误码 |
|------|------|------|------|
| `POST /api/platform/admins` | 201 | 建号（username/email/初始密码/三角色任选） | 409 PLT-5030 username 冲突 / 409 PLT-5031 email 冲突（含并发真撞唯一索引）/ 400 PLT-5018 弱密码 |
| `GET /api/platform/admins` | 200 | 全量列表（含停用行；响应不含密码哈希） | — |
| `POST /api/platform/admins/{id}/disable` | 204 | 停用（幂等：已 inactive 原样返回） | 400 PLT-5033 不能停自己 / 404 PLT-5032 目标不存在 |
| `POST /api/platform/admins/{id}/enable` | 204 | 启用（幂等） | 404 PLT-5032 |
| `POST /api/platform/admins/{id}/password/reset` | 204 | 重置目标管理员密码（恒设新值；重复重置同一新值仍 204） | 400 PLT-5018 弱密码 / 404 PLT-5032 |

停用只写 `status` 列（active/inactive）。已签发的 access token 有 **900s 固有有效期窗口**，窗口内仍可
过平台 token 角色门；但每轮 refresh（含 authorization_code 换 token）都会重新读取 `plt_admin` 当前行并强制
核验 `status=active`，账号已停用、已删除或查无有效行时拒绝签发——`/oauth2/token` 按 SAS 协议错误面返回
400 `invalid_grant`（`error_description` 带 `IAM-1005` 标识；`/oauth2/*` 在 Spring Security filter 链内，
wxcount 业务错误 JSON 形态不适用）。由此，停用/删除账号不能利用 7 天 refresh token 持续续期；现有 access
token 到期后管理面即不可调用，需重新启用账号并登录。

### 开通申请单端点（建单 / 审批）

`/api/platform/provisioning/requests`——建单三角色均可；审批限 ADMIN 及以上（OPERATOR
403 PLT-5036）；查询两端点（`GET /{id}`、`GET /?status=&requestType=`）无角色门，平台 token
即可：

| 方法 + 路径 | 权限 | 成功 | 语义 | 关键错误码 |
|------|------|------|------|------|
| `POST /api/platform/provisioning/requests` | 三角色 | 201 | 建单（status=PENDING）；申请人署名取 token `admin_id` | 409 PLT-5002 tenant code 已存在 / 401 PLT-5037 claim 缺席 |
| `PUT /api/platform/provisioning/requests/{id}/approve` | ADMIN+ | 200 | 审批通过（触发开通 workflow） | 403 PLT-5035 四眼 / 404 PLT-5003 单号无行 / 400 PLT-5004 状态非 PENDING |
| `PUT /api/platform/provisioning/requests/{id}/reject` | ADMIN+ | 200 | 拒绝（PENDING → REJECTED，body 可带 reason） | 403 PLT-5035 四眼 / 404 PLT-5003 单号无行 / 400 PLT-5004 状态非 PENDING |

### 租户生命周期端点（注销 / 停用 / 启用，ADMIN 及以上）

`/api/platform/tenants`——OPERATOR 仅可提开通申请，注销/停用/启用需 ADMIN / SUPER_ADMIN
（403 PLT-5036）：

| 方法 + 路径 | 权限 | 成功 | 语义 | 关键错误码 |
|------|------|------|------|------|
| `DELETE /api/platform/tenants/{code}` | ADMIN+ | 200 | 发起注销：active → DEPROVISIONING + 建 delete_tenant 申请单 + 发 `tenant.deleted`；响应体带 `deprovisionRequestId`（回报定位凭据） | 404 PLT-5038 租户不存在 / 409 PLT-5039 状态非 active / 409 PLT-5008 有开放申请单 |
| `PUT /api/platform/tenants/{code}/disable` | ADMIN+ | 204 | 临时停用：active → suspended + 发 `tenant.disabled`（幂等：已 suspended 跳过） | 404 PLT-5038 / 409 PLT-5039 注销中/已注销不可停用 |
| `PUT /api/platform/tenants/{code}/enable` | ADMIN+ | 204 | 恢复启用：suspended → active（不发事件，路由 reload 自然生效；幂等） | 404 PLT-5038 / 409 PLT-5039 状态非 suspended（注销链单向不可逆，重新开通走新申请单） |

注销链状态机：`active → DEPROVISIONING`（事件已发、等业务系统清理回报；
`ProvisioningReconcileTask` 按超时重发 `tenant.deleted`）`→ DEPROVISIONED`（身份数据已删、
行保留作审计）。`tenant.deleted` 事件负载 = `tenantCode` + `deprovisionRequestId`——回报 API
按单号定位，不按租户代号猜。

### 对账兜底（ProvisioningReconcileTask）

`plt.deprovision.reconcile.interval-ms`（缺省 60s）周期调度，是生产单库形态也必须运行的兜底
（不挂 routing 门）：

- **注销腿**（判据 `plt.deprovision.report-timeout`
  缺省 30min）：DEPROVISIONING 超时未收齐回报 → 重发 `tenant.deleted`，显式 `setUpdatedAt`
  节流（每超时窗最多一次）。
- **开通侧不自动重投**：开通申请单卡死/失败后不靠周期任务自动重发 `tenant.provisioned`，恢复入口
  = 管理员手动重试端点
  `POST /internal/provisioning/requests/{requestId}/retry`——卡死的 `triggered` 单
  单事务翻回 `in_progress` + 同事务重发事件（见下方端点表）。恢复入口单一、可审计；自动重投
  每次带新 event_id，会被触发认领端点（`POST .../trigger` 单事务翻 `triggered`、重复认领 409）
  当「未触发」放行、业务段跑两遍——自动重投因此不提供。

### 注销回报端点（业务系统调）

`POST /internal/deprovision/{requestId}/report`——Bearer 服务凭证（业务系统侧以
`wxcount.iam.admin-token` 配置项签出）+ is_super 门禁；业务系统清理完自身资源后上供结果，
204 无响应体：

- 请求体：`source`（必填，当前为 `tangka`）、`status`（必填，`DONE` / `FAILED`，大小写不敏感）、
  `detail`（可空）。
- `DONE` → 删身份数据（iam 行 + 机器 client 三件套）+ 租户终态 DEPROVISIONED + 申请单
  COMPLETED；重复回报幂等跳过。
- `FAILED` → 租户保持 DEPROVISIONING、详情落申请单 `error_message`，等对账任务按超时重发事件。
- 关键错误码：401 无 Bearer / 403 KB-2027 非 is_super / 404 PLT-5041 单号无行 / 400 PLT-5040
  非注销单、状态不可回报或 status 值不识。

### 业务系统只读 / 回报 API（Bearer admin-token + is_super）

替代业务系统直读平台表 / 直写申请单表的服务端点（`/internal/**` 落租户鉴权链，无 Bearer
401；非 is_super 403 KB-2027）：

| 方法 + 路径 | 成功 | 语义 | 关键错误码 |
|------|------|------|------|
| `GET /internal/tenants/{code}` | 200 | 租户路由查询（非 active 由业务系统侧决定拒绝或引流） | 404 PLT-5038 |
| `GET /internal/tenants?status=` | 200 | 租户列表（status 过滤可选、缺省全量；不承诺排序） | — |
| `GET /internal/platform-config` | 200 | 平台默认配置全量（`plt_config`，业务系统配置继承链的顶层默认层） | — |
| `GET /internal/provisioning/requests?tenantCode=&status=` | 200 | 申请单查询（业务系统对账补建锚点 / 事件 handler 重发安全闸；按租户代号查，status 过滤可选，id 降序，无单 200+空数组） | 400 WXCOUNT-4000 tenantCode 缺失 / 400 SYS-3007 status 值不识 |
| `POST /internal/provisioning/{requestId}/business-status` | 204 | 业务段进度回报（替代直写申请单表） | 400 PLT-5042 status 值不识 / 404 PLT-5003 单号无行 / 409 PLT-5039 非法流转 |
| `POST /internal/provisioning/{requestId}/reconcile-reopen` | 204 | 对账补建专用重开（completed/failed → in_progress + currentStep=3，已开放单幂等） | 404 PLT-5003 / 409 PLT-5039 租户非 active / 409 PLT-5008 另有开放单 |
| `POST /internal/provisioning/requests/{requestId}/trigger` | 200 | 业务段触发认领（业务系统触发业务段 workflow 前占位，单事务 approved/in_progress → triggered；200 体 `{"requestId":N,"status":"triggered"}`） | 404 PLT-5003 单号无行 / 400 PLT-5004 非 CREATE_TENANT 或非可触发态 / 409 PLT-5039 已触发（认领失败） |
| `POST /internal/provisioning/requests/{requestId}/retry` | 200 | 管理员手动重试（卡死的 triggered 单单事务翻回 in_progress + 同事务重发 `tenant.provisioned`；200 体 `{"requestId":N,"status":"in_progress"}`——开通链无自动重投，这是唯一恢复通道） | 404 PLT-5003 单号无行 / 400 PLT-5004 非 triggered 单 / 404 PLT-5038 租户行缺失 / 409 PLT-5039 租户非 active |

DTO 字段：

- `TenantDto`：`code` / `name` / `status`（active / suspended / DEPROVISIONING / DEPROVISIONED）/
  `brandConfig`（可空，品牌层 JSONB）/ `billingPlan`（可空）。
- `PlatformConfigDto`：`key` / `value`（JSONB）/ `description`（可空）。
- `ProvisioningRequestDto`：`requestId` / `tenantCode` / `status`（DB 小写值，如 `in_progress`）/
  `requestType`（DB 小写值，如 `create_tenant`）/ `currentStep`（可空，取自 payload jsonb）/
  `updatedAt`（可空，ISO-8601）。
- `BusinessStatusRequest`：`status`（必填，IN_PROGRESS / COMPLETED / FAILED，大小写不敏感）/
  `currentStep`（可空，合并进申请单 `payload.currentStep`，不冲掉业务参数）/ `detail`（可空，
  落申请单 `error_message`）。

业务段回报合法流转：`APPROVED → IN_PROGRESS / FAILED`、`IN_PROGRESS → IN_PROGRESS /
COMPLETED / FAILED`、`TRIGGERED → IN_PROGRESS`（triggered = 业务段已触发在跑，由 `POST .../trigger`
端点独占翻转；此态 IN_PROGRESS 回报是「仅推进 `payload.currentStep`、不翻状态」——翻回 IN_PROGRESS
会重开认领窗口、业务段被触发两遍）、`TRIGGERED → COMPLETED / FAILED`（翻状态的终态
回报）、`FAILED → IN_PROGRESS`；已达 COMPLETED 重复回报 COMPLETED 幂等跳过。

**FAILED 自动触发统一注销**：`IN_PROGRESS / TRIGGERED → FAILED` 落成时（触发点后业务段
首败的 before 常为 `triggered`——进度回报不翻回 IN_PROGRESS），同一事务内自动进入与
手动注销同一条注销编排——建 `delete_tenant` 注销单（署名=申请单原提单人 `requested_by_admin_id`）+
租户翻 `DEPROVISIONING` + 发布 `tenant.deleted`（事务提交后事件才出 MQ），业务系统按事件负载回报 DONE
收口 `DEPROVISIONED`。幂等：申请单已 FAILED 的重复 FAILED 回报被状态机挡下（409 PLT-5039）不重复
触发；租户已不在 active（并发手动注销先行）→ 幂等跳过、回报照常成功。触发失败（租户行缺失/建单冲突）
原样上抛、整个回报回滚（FAILED 落库一并撤销），回报方可整体重报——「FAILED 已落但注销未触发」的半态
不存在。

## 许可证

wxcount-iam 采用 **Mozilla Public License 2.0**（MPL 2.0）发布——OSI 认证的开源许可证，核心特征：

- **文件级 Copyleft**：被修改的 MPL 源码文件必须以 MPL 2.0 继续开源；未修改的文件与新写的文件可按其他许可证发布
- **更大作品可用不同条款**：MPL 文件与专有代码组合成更大作品时，整体不必改用 MPL
- **专利授权**：贡献者授予用户专利许可，含防御性终止条款
- **无附加使用限制**：可用于商业产品与对外提供服务

wxcount-iam 是 wxcount 平台的独立身份服务（OAuth 2.0 / OpenID Connect provider + 租户级身份 API）。

完整条款见 [LICENSE](LICENSE)（英文原文为准）。
