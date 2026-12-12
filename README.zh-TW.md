# SaaS 多租戶多應用身份平臺 · Spring Boot 後端

[English](README.md) | [简体中文](README.zh-CN.md) | 繁體中文 | [日本語](README.ja.md)

SaaS 多租戶多應用身份平臺的 Java 後端 —— codegen Controller + 手寫 Service，對接 PostgreSQL（Flyway 真源在 shared 倉）。

本倉為《Spring Boot 從入門到專案實踐》（亞馬遜電子書）案例二「SaaS 統一身份管理系統」（第 47-56 章）的可執行配套工程，是書稿程式碼塊的 **source of truth**。

## 快速開始

```bash
mvn verify                    # 全量测试（含 Spotless / SpotBugs）
bash scripts/gen-shared.sh    # 改了 shared 仓后同步 codegen 产物
mvn spring-boot:run           # 本地起服务
```

## 功能特性

- Controller 與 DTO 由 shared 倉 TypeSpec codegen 全覆蓋（openapi-generator）
- 手寫 Service 與 Repository；TenantGuard 多租戶校驗
- OAuth2 resource server（JWT）；prod 走 issuer-uri，dev 走 DevJwtDecoder（dev-only）

## 技術棧

| 技術 | 版本 |
| :--- | :--- |
| Java | 21 |
| Spring Boot | 3.4.0 |
| Flyway | 隨 spring-boot-starter-parent |
| PostgreSQL driver | 隨 spring-boot-starter-parent |
| JUnit 5 | 隨 starter-test |
| Maven | 3.9+ |

> 依賴版本與 `version-lock.json` 的 `version_lock` 一致，不引入 lock 外的庫。

## 配套書籍及章節對映

> 同一案例倉後續接入其他書籍時，在此節下新增書籍小節。

### 書一《Spring Boot 從入門到專案實踐》（亞馬遜電子書）

- 書稿基線：tag `v0.2.34-20260926`（凍結，正文程式碼清單以此為準）
- 書稿定位：案例二「SaaS 統一身份管理系統」，覆蓋第 47-56 章

| 章 | 主題 | 對應原始檔 |
| :--- | :--- | :--- |
| 47 | 多租戶架構設計：租戶模型與資料層落點 | `src/main/java/saas/identity/platform/entity/Generated/Tenant.java`、`src/main/java/saas/identity/platform/repository/TenantRepository.java`、`src/main/java/saas/identity/platform/security/TenantGuard.java` |
| 48 | 平臺租戶管理與應用訂閱：Admin API 設計 | `src/main/java/saas/identity/platform/controller/AdminTenantsController.java`、`src/main/java/saas/identity/platform/controller/TenantApplicationsController.java` |
| 49 | 成員管理與密碼登入：JWT 簽發與失敗鎖定 | `src/main/java/saas/identity/platform/controller/TenantMembersController.java`、`src/main/java/saas/identity/platform/controller/AuthController.java`、`src/main/java/saas/identity/platform/security/JwtIssuer.java` |
| 50 | 租戶上下文與資料隔離：TenantContext 實現行級隔離 | `src/main/java/saas/identity/platform/security/TenantContext.java`、`src/main/java/saas/identity/platform/controller/MeController.java`、`src/main/java/saas/identity/platform/repository/TenantMemberRepository.java` |
| 51 | OAuth2 授權碼模式：authorize 與 token 端點實現 | `src/main/java/saas/identity/platform/controller/OauthController.java`、`src/main/java/saas/identity/platform/controller/TokenIssuer.java`、`src/main/java/saas/identity/platform/repository/OauthCodeRepository.java` |
| 52 | OAuth 應用管理：client 註冊、後設資料與啟停 | `src/main/java/saas/identity/platform/controller/AdminClientsController.java`、`src/main/java/saas/identity/platform/repository/OauthClientRepository.java`、`src/main/java/saas/identity/platform/config/SecurityConfig.java` |
| 53 | 審計基建：時間戳攔截器與審計欄位規範 | `src/main/java/saas/identity/platform/config/AuditTimestampInterceptor.java`、`src/main/java/saas/identity/platform/config/HibernateAuditConfig.java` |
| 54 | 選單與許可權矩陣：角色授權與有效選單查詢 | `src/main/java/saas/identity/platform/entity/Generated/SysMenu.java`、`src/main/java/saas/identity/platform/repository/SysRoleMenuRepository.java`、`src/main/java/saas/identity/platform/controller/TenantRoleMenusController.java` |
| 55 | Docker 部署與交付物：從映象到 VPS 上線 | `Dockerfile`、`deploy/setup-vps.sh`、`deploy/saas-identity-platform-springboot.sh` |
| 56 | 專案總結：SaaS 多租戶多應用身份平臺的覆盤與運維清單 | — |

### 書二《PostgreSQL DBA 實戰：從開發到資料庫專家的轉型指南》（第二部分）

- 書稿定位：xr-know-007，第 37、38、39、40、41、42 章正文程式碼塊掛本倉 `source=` 錨點
- 配套版本：`v0.2.34-20260926`（registry 凍結 tag，程式碼以此為準）

| 章 | 章題 | 對應原始檔 |
| :--- | :--- | :--- |
| 37 | 實戰二開卷：SaaS 多租戶多應用身份平臺的合規分析與容災架構設計 | `src/main/java/saas/identity/platform/repository/TenantRepository.java` + `src/main/java/saas/identity/platform/controller/TenantMembersController.java` + `src/main/java/saas/identity/platform/repository/SysUserRepository.java` + `src/main/java/saas/identity/platform/repository/SysRoleRepository.java` + `src/main/java/saas/identity/platform/controller/TenantApplicationsController.java` |
| 38 | 實戰二第二章：身份平臺的資料安全三件套 | `src/main/java/saas/identity/platform/controller/AuthController.java` + `src/main/java/saas/identity/platform/security/JwtIssuer.java` + `src/main/java/saas/identity/platform/config/HibernateAuditConfig.java` + `src/main/java/saas/identity/platform/controller/TenantMembersController.java` + `src/main/java/saas/identity/platform/config/AuditTimestampInterceptor.java` |
| 39 | 實戰二第三章：令牌資料的一致性與跨中心複製 | `src/main/java/saas/identity/platform/controller/OauthController.java` + `src/main/java/saas/identity/platform/repository/OauthCodeRepository.java` + `src/main/java/saas/identity/platform/controller/TokenIssuer.java` + `src/main/java/saas/identity/platform/repository/OauthRefreshTokenRepository.java` + `src/main/java/saas/identity/platform/repository/TenantMemberRepository.java` + `src/main/java/saas/identity/platform/security/TenantContext.java` |
| 40 | 實戰二第四章：全鏈路壓測與故障演練 | `src/main/java/saas/identity/platform/repository/SysMenuRepository.java` + `src/main/java/saas/identity/platform/controller/MeController.java` + `src/main/java/saas/identity/platform/controller/ClientsController.java` |
| 41 | 實戰二第五章：運維自動化與 SOP 手冊 | `src/main/java/saas/identity/platform/controller/AdminTenantsController.java` + `src/main/java/saas/identity/platform/controller/AdminClientsController.java` + `src/main/java/saas/identity/platform/controller/TenantApplicationsController.java` |
| 42 | 終章：DBA 能力模型與職業路徑 | — |
## 快速連結

- [CLAUDE.md](CLAUDE.md) — 開發約定與編碼規範
- [架構](ARCHITECTURE.md) — DeepWiki 風格七章速覽（結構 / 邊界 / 資料流 / 門禁）
- [功能規格.md](docs/functions/function-tree.md) — 功能名稱、描述與驗收標準
- [未來開發計劃](PLAN.md) — 待辦與迭代方向
- [更新日誌](CHANGELOG.md) — 版本變更記錄
