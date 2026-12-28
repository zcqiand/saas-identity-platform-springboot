# CHANGELOG — saas-identity-platform-springboot

格式参照 [Keep a Changelog](https://keepachangelog.com/zh-CN/1.1.0/)。


## [Unreleased]
- chore(tree): **M00.F02.I06/I07 树行翻废弃（2026-12-08 人裁① invitations 链全家族退役的树面收口，2026-12-28 批 C 挂账清偿）**——人批 tree-change 提案（废弃类人裁，令牌单笔 Edit 翻行），代码面 2026-12-08 回放批已退役在库（零 invitations 残留）。门 L5 exit 0（71 条引用完整）。兄弟仓同步：邀请链树面收口 12 仓满格收官（miniprogram/angular/react/flutter 先行批 + 本批 8 仓）。
- chore(gen-shared): marker 刷至 shared ff07347（2026-12-28 CT SSOT §3 staleness 收账）——本批 shared i18n 种子 B 案推进的机械连带，gen 复跑生成物零 diff，仅补 marker 同步账。
- chore(gen-shared): marker 刷至 shared 47ad8c1（2026-12-22 CT SSOT §3 staleness 零 diff 收账批）——invitations 死模型清理镜像已随 0aa9bf7 回放波在库，gen 复跑生成物零 diff（openapi-generator 全链复跑），仅补 marker 同步账。本仓门 2026-12-22 收工 --all run3 轮 rc=0（树字节不变）。
- ci(contract-baseline): **contract-baseline job 接线——本仓 vs nextjs 基准比对双闸
  （REQ-2026-046，2026-12-15 人裁）**——job 形状照 saas-fastapi 正典镜像（ephemeral PG
  saas_p2_test + sibling clone shared/nextjs/contract-test + shared migrate/seed +
  nextjs :5101 + 本仓 :5105 双起服 + CT 全量 `CONTRACT_TARGETS=nextjs,springboot`）；
  deploy.needs 扩双闸 `[test, contract-baseline]`；本仓起服=java -jar fat jar
  （Dockerfile ENTRYPOINT 同款）+ DB 三件套（DATABASE_URL jdbc 形式 + USER + PASSWORD，
  缺一即 health 假活 DOWN）；本地盘点 219/219 全绿（2026-12-17 Task 14）。
- refactor(contract 回放 2026-12-08 人裁①③批)：**invitations 退役 + oauth authorize
  scope 必填**，shared 0aa9bf7（Phase A）回放本仓。
  ①shared op `POST /tenants/{tenantId}/members/invitations`（M00.F02.I06）移除
  （nextjs 缺失 405 阻塞 flutter，人裁按退役处理）——regen 后 `TenantMembersApi.java`
  无 invitations 方法，生成 DTO 删 `TenantMember` / `TenantMemberView` /
  `TenantMembersInviteTenantUserRequest` 三件（I42 嵌套 view 仅 invitations 消费）；
  手写 `TenantMembersController` 删 `tenantMembersInviteTenantUser` override /
  toNestedView / mapSysUserStatusEnum，@impl M00.F02.I06 锚随退。
  ②shared `AuthorizeCodeRequest.scope` optional→required（`@minLength(1)`）——regen
  后 DTO `@NotNull @Schema(requiredMode = REQUIRED)`，`@Valid @RequestBody` +
  既有 GlobalExceptionHandler `MethodArgumentNotValidException`→400 拒于验证层，
  控制器零改动。测试全绿（OauthTokenRaceTest 需 .env.test 真 PG，门注入）。
  兄弟仓同步清单（同批回放）：shared（主批）/ nextjs（零改动）/ rails / laravel /
  fastapi / kotlin / aspnetcore / contract-test / flutter（codegen + 邀请 UI 移除）；
  go / django 探明零改动。
- chore(cors): SAAS_CORS_ALLOWED_ORIGINS 白名单补 saas-angular prod origin（2026-12-07，
  angular 进切换器七栈注册表前置件，lab-nextjs 30cdb3d / lab-rules 3cf4a3e 同款形状）。
  saas-angular SPA prod 浏览器可切换直连本后端（切换器 knownBackendsFor prod 域名表）。
  deploy 脚本三处（bootstrap printf / append-if-missing / origin 级 reconcile loop）补 https://saas-angular.xiangru.uk；.env.example dev 表补
  http://localhost:5112（angular dev server）。零代码面改动。兄弟仓同步清单：
  saas-aspnetcore（鉴权根修批同批落）、saas-nextjs（已含 saas-angular reconcile）、
  saas-laravel（ACAO=* 天然放行）、saas-angular（注册表扩容批本批）。
- fix(M00.F01)：**tenant status 读侧两态转正**（2026-12-05 人裁批，plan
  `2026-12-05-tenant-status-two-state.md` Task 4）——全家族统一 smallint
  **1=active / 0=suspended**，读侧 `n==1→ACTIVE，其余→SUSPENDED`
  （AdminTenantsController.toDto L96 原恒 ACTIVE quirk 退役，老行 2/3 重浇前读
  suspended=严格两态语义下正确）；写侧已是 ACTIVE→1/else→0 本批不动；契约枚举
  TenantStatus(active|suspended) 不动。测试：AdminTenantsControllerTest 新增
  status 0/3/1 构造行三态读回断言（@MockBean 构造行承载，不依赖重浇库值），
  TDD 红证据 L4 2026-12-05T19:51:44+0800（expected suspended but was active）。
  兄弟仓同步清单（同批 2026-12-05 人裁）：shared（灌库映射 tenant 专用两态 +
  ADR）/ nextjs（两路由读写 1/0）/ contract-test（种子锚断言）/ fastapi /
  rails / laravel（读侧 quirk 转正）/ aspnetcore / django（读写两侧 1/0）。
  本仓无「恒 ACTIVE」误导性注记（grep 在案），DB 重浇与 saas_prod UPDATE 待批另批。
- feat(M00.F02.I02 / M01.F05.I01)：**批16/18 语义同步本仓**（2026-12-02，nextjs 参照实现同语义；TDD 红证据 L4 2026-12-02T23:53 在案）——
  ①重建即复用：POST members 命中既有 sys_user（username/email 精确）不插新行、建 tenant_member 挂靠（body.password 忽略、user id 保留）→ **201**（原 200 同批翻 201，家族 CT 严格断言）；同租户已在册 → 409 ALREADY_MEMBER；username/email 分属两用户 → 409 USER_CONFLICT（新 ConflictException + GlobalExceptionHandler 409 映射）；无命中且无 password → 400（新建路径仍必填）。
  ②GET /admin/users 平台级模糊搜索（M01.F05.I01）：query contains 大小写不敏感 username/email，page 0 基、pageSize 缺省 20 上限 100，家族排序 created_at DESC + id ASC tiebreak，Page 信封，DTO 无 password 不泄凭据。新 SysUserRepository 派生查询两件（findTop2ByUsernameOrEmail / findByUsernameIgnoreCaseContainingOrEmailIgnoreCaseContaining）。
  测试：TenantMembersCreateRelinkTest 4 例 + AdminUsersControllerTest 3 例（@Fn 锚 M00.F02.I02 / M01.F05.I01）。剩余欠账：aspnetcore / rails 未同步（在册）。**本批实装与 CT 比对面收窄联动**（CT M96.F02.I78/I79 比对面=已落地仓，springboot 入面即自动扩回）。
- chore(gen-shared 2026-12-02)：marker 刷至 shared 5012195（REQ-2026-038 契约补登消费侧对齐——openapi-generator 产物新增 AdminUsersApi 接口 + AdminUsersListSysUsers200Response DTO + CreateSysUserRequest.password 改 optional；~~本仓服务端未实现 GET /admin/users~~ 同批 feat 实装，欠账清偿）。family marker 收敛批成员（nextjs 主批同节奏）。

- test(controller): **OauthTokenRaceTest 清种子行为收敛**（2026-11-25 人批，
  saas_dev 空库二度事件·同向风险收敛）——该真 PG 切片测试 @AfterEach 曾用六连
  `deleteAll()` 清空目标库全部行（含种子；2026-11-25 gate 实测把 saas_test 六表
  清零）。三点改：① CLIENT_ID 每次运行唯一（`race-console-<uuid>`），不再抢占
  种子 `saas-console`（原 seed() 里 `findByClientId…delete` 一并删除）；②
  @AfterEach 改 own-rows 清理——按 CLIENT_ID 圈定 token/code/client 行 +
  deleteById 圈定本测试种的 user/tenant，种子行零触碰（前后行数对账实证：
  tenant 3 / sys_user 5 / oauth_client 4 / sys_menu 42 全等）；③ code 值运行
  唯一，防上轮异常退出残留撞 uk。配套新增守卫 OauthTokenRaceSeedGuardTest
  （源码扫描钉死该测试类禁 `deleteAll(` 形状，RED→GREEN 过程灯取证）；三个
  token 仓库补派生查询 `findByClientId`。兄弟仓同步清单：无（rails 先行仓
  同名测试已核：其 delete_all 为 `where(code:).delete_all` 单行圈定且只读种子
  client，无同形风险）。

- chore(env): .env.test PG_DATABASE / DATABASE_URL / DATABASE_NAME saas_dev→saas_test
  （2026-11-25 人批立项，saas_dev 空库二度事件防复发②——测试态永不指 _dev；
  既有 PG 真库测试本就连 saas_test，此改令 env 声明与实际一致）。key 集合不变，
  L0.5 键集门不受影响。兄弟仓同步清单：shared（seed-db CLI _dev 护栏 + 同改）/
  aspnetcore（同改）。

- chore(rename): 系统显示名统一（suite 全家族批）——「实验室管理系统」→「建筑工程实验室管理系统」；「身份平台」名称位（标题/品牌/包描述/UI 标签）→「SaaS 多租户多应用身份平台」，行文短称保留。同批兄弟仓同节奏提交。

## [0.2.29] — 2026-09-04

- fix(repository): `RoleMenuGrantRepository.findMenuIdsByRoleIds` native SQL
  `ANY(:roleIds)` 多角色必炸 —— Hibernate 把 Collection&lt;UUID&gt; 展开成多占位符
  （`ANY(?,?)`）PG 语法错；单角色恰好合法所以冒烟测不出。真库测试首跑抓出，
  改 `IN (:roleIds)`。prod 主路径（MeService）此前已绕行 JdbcTemplate，本修
  消灭 jdbc=null 回退分支的隐患。
- test(repository): 删 @Disabled 三个月的 `UserRepositoryDataJpaTest`
  （"Phase 5 Testcontainers"一直未兑现），新增真库版 `RepositoryPgTest`
  （saas_test 硬依赖，连不上即败不 skip）：uuid[] unnest 平铺、IN + unnest +
  DISTINCT、user 分页/status 过滤/唯一约束、真 FK 链（tenant→role→grant）。
  H2 镜像不了的 uuid[]/jsonb/native enum 全走真方言。
- ci.yml：L4 `-DexcludedGroups=pg`（CI=编译+mock / gate=真库分层，全家族统一）。

## [0.2.16] — 2026-08-28

- fix(service): MeService.getMyMenus `unnest()` 查询改走 JdbcTemplate 直连，绕开
  Spring Data `@Query nativeQuery=true` + `List<UUID>` 在 prod PG driver 上的
  JDBC 类型映射失败（v0.2.12/v0.2.13/v0.2.14/v0.2.15 共 4 次 deploy 全部 500，
  mock 单测全绿）。复制 OauthService 已验证的 JdbcTemplate 模式：
    `queryForList(UUID.class, ...) ` 查 role_ids
    `query(... createArrayOf("uuid", ...))` 查 menu_ids
  MeService 构造 +1 JdbcTemplate 形参，单测 jdbc=null 时回退 Spring Data
  仓库（保持 mock 注入兼容）。MeServiceGetMyMenusTest/MeServiceTest 都补参数。
- 教训：mock 单测全绿 ≠ prod 通，**prod PG driver 对 `unnest(uuid[])` 经 Spring Data
  映射 List<UUID> 的兼容性与 JDBC 直连不同**。新加 native query 必须有 prod 烟测，
  不能依赖单测。HikariCP 也无相关配置可救。

## [0.2.15] — 2026-08-28

- chore(repo): findRoleIdsByUserId 简化去掉 status='active' 过滤（v0.2.13 显式
  cast 仍 500 → 应用层由 role_menu_grants 二次过滤隐式排除 removed 成员的
  role_id）。**该版本并未解决 500，留作调查轨迹**。

## [0.2.13] — 2026-08-28

- fix(repo): findRoleIdsByUserId 'active'::membership_status 显式 cast — **无效**，
  仍 500。

## [0.2.12] — 2026-08-28

- fix(service): MeService.getMyMenus 真实现（M09.F03.I02/I03/I04）。
  线上 `/api/v1/me/menus` 此前返 `Map.of()`（空），前端拿到 200 + 空树 → 菜单不渲染。
  真链路：userId → membership.roleIds (DISTINCT unnest) → role_menu_grants.menuIds (DISTINCT unnest) →
  menus 表 + 父链补全 → 按 app.code 分组输出 `Map<appCode, List<EffectiveMenuNode>>`。
  role_ids / menu_ids 都是 `@Transient` 数组列（hypersistence StringArrayType 误诊未解），
  走 repository `@Query(nativeQuery=true)` 直接 `unnest()`，绕开 entity 映射。
  MeController.meGetMyMenus 同步从 stub 改为真调用。
- test: 新增 `MeServiceGetMyMenusTest` 3 个用例 — 返回树按 app.code 分组、无角色返空 map、
  group 节点不在 grant 中也保留作容器（父链补全，msw mock 语义镜像）。同时给 MeServiceTest
  补齐 5 参构造调用（grantRepository/menuRepository/appRepository mocks）。
- chore(gen-shared): step 2/2 拷贝 codegen 前同步 `rm -rf src/main/java/saas/identity/shared/api`，
  b67419b 之前 codegen 产物放 saas.identity.shared.api 现已迁到 platform/api，
  残留会让 javac 报 duplicate class。

## [0.2.11] — 2026-08-28

- fix(service): 删除 create/rotate 路径的手动 `setId(UUID.randomUUID())`（api-keys /
  tenants / roles / apps / menus 共 5 处）。entity 已有 `@GeneratedValue(UUID)`，
  预置 id 会被 Spring Data 判为 detached → `merge()` → UPDATE 0 行 →
  `StaleObjectStateException` → 线上 POST 500。本地实测 tenant/role create 同炸，
  属系统性问题。
- fix(datasource): Hikari `stringtype=unspecified` —— `AttributeConverter` 输出的
  String 以 unknown 类型绑定，PG 按目标列解析成原生 enum。此前 varchar →
  `tenant_status`/`api_key_status` 列 42804（id 修好后露出的第二层写路径 500）。
  注意 `NAMED_ENUM` + converter 组合启动即崩（`PostgreSQLEnumJdbcType` NPE），不可用。
- test: `TenantApiKeyServiceIsNewTest` isNew 语义守卫（旧代码实测红）——create/rotate
  传入 repository 的 entity id 必须为 null；entity 主键必须保持 `@GeneratedValue`。
- 本地 E2E（连 saas_dev）：POST api-key / tenant / role 全 200；api-key 完整
  生命周期 create→list→rotate→revoke 全 200（rotate 撤旧发新语义正确）。

## [0.2.10] — 2026-08-28

- fix(entity): ApiKeyEntity.scopes `@Type(StringArrayType)` → `ListArrayType`。StringArrayType
  只支持 `String[]` 属性，用在 `List<String>` 上读回时 hypersistence `ArrayUtil.unwrapArray` →
  `Array.newInstance(null)` NPE → 线上 GET/POST `/api/v1/tenants/{id}/api-keys` 500
  （users/roles 同链路正常，仅 api-keys 中招）。AppEntity 时代（b67419b）曾把同类 NPE
  误诊为「hypersistence 数组 bug」用 `@Transient` 绕过，本案证伪：是 UserType 与属性类型不匹配。
- test: 新增 `ArrayUserTypeMappingGuardTest` 映射守卫——扫描全部 entity，断言数组
  UserType（StringArrayType/UUIDArrayType）不挂在 List 属性、ListArrayType 不挂数组属性。
  旧代码实测红。堵住「单测全 mock、H2 镜像不了 text[]」的映射层盲区。

## [0.2.9] — 2026-08-28

- fix(auth): AuthService（login/refresh）与 MeService（switchTenant）迁移到 JwtIssuer HS256
  真签。此前二者仍手搓 `alg=none + .dev-placeholder` 假 token，而 SecurityConfig Phase 2 起
  只认真签 → 线上登录后所有业务接口 401。对称 saas-aspnetcore AuthController/MeController（v0.2.0）。
- refresh 兼容新旧两种 refresh token 格式（`refresh-<uuid>-<epoch>` / `saas-rt-<uuid>-<ts>-<rand>`）。
- 测试断言 login/switchTenant 返回三段 HS256 且非 dev-placeholder；本地 E2E 验证
  login → Bearer token → `/api/v1/admin/tenants` 200。

## [0.2.8] — 2026-08-28

- fix(deps): swagger-annotations-jakarta 2.2.22 → 2.2.30，对齐 springdoc 2.8.9 传递的
  swagger-core。nearest-wins 让旧 annotations 上 classpath，`/v3/api-docs` 运行时
  `NoClassDefFoundError: Schema$SchemaResolution`，且被 ExceptionTranslationFilter 转成
  401 掩盖（swagger-config 200、精确路径 401）。
- test: SpringdocCompatibilityTest 扩展层 2 守卫——断言 annotations ≥ swagger-models/core。

## [0.2.7] — 2026-08-28

- fix(deps): springdoc-openapi 2.6.0 → 2.8.9。spring-web 6.2（Boot 3.4 自带）删除
  `ControllerAdviceBean.<init>(Object)`，springdoc < 2.7.0 调它 → 线上 `/v3/api-docs`
  运行时 `NoSuchMethodError`（springdoc #2687）。编译期与单测无感知。
- test: 新增 `SpringdocCompatibilityTest` 类路径级二进制兼容守卫（升级前实测红）。

## [0.2.4] — 2026-08-27

- 初始化台账：Java 21 + Spring Boot 3.4 后端。历史变更见 git log 与 `.state/session.json`。
