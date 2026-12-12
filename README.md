# SaaS Multi-Tenant Multi-Application Identity Platform · Spring Boot Backend

English | [简体中文](README.zh-CN.md) | [繁體中文](README.zh-TW.md) | [日本語](README.ja.md)

The Java backend of the SaaS multi-tenant multi-application identity platform — codegen Controllers + hand-written Services, backed by PostgreSQL (the Flyway source of truth lives in the shared repo).

This repo is the runnable companion project for Case 2 "SaaS Unified Identity Management System" (Chapters 47-56) of *Spring Boot: From Basics to Real-World Projects* (Amazon eBook), and is the **source of truth** for the code blocks in the book manuscript.

## Quick Start

```bash
mvn verify                    # Full test suite (includes Spotless / SpotBugs)
bash scripts/gen-shared.sh    # Sync codegen artifacts after changes to the shared repo
mvn spring-boot:run           # Start the service locally
```

## Features

- Controllers and DTOs are fully covered by TypeSpec codegen from the shared repo (openapi-generator)
- Hand-written Services and Repositories; TenantGuard multi-tenant validation
- OAuth2 resource server (JWT); prod uses issuer-uri, dev uses DevJwtDecoder (dev-only)

## Tech Stack

| Technology | Version |
| :--- | :--- |
| Java | 21 |
| Spring Boot | 3.4.0 |
| Flyway | follows spring-boot-starter-parent |
| PostgreSQL driver | follows spring-boot-starter-parent |
| JUnit 5 | follows starter-test |
| Maven | 3.9+ |

> Dependency versions match the `version_lock` in `version-lock.json`; do not introduce libraries outside the lock.

## Companion Book and Chapter Mapping

> When the same case repo is later bound to other books, add a book subsection under this section.

### Book 1: Spring Boot: From Basics to Real-World Projects (Amazon eBook)

- Manuscript baseline: tag `v0.2.34-20260926` (frozen; the code listings in the book follow this)
- Manuscript scope: Case 2 "SaaS Unified Identity Management System", covering Chapters 47-56

| Chapter | Topic | Source Files |
| :--- | :--- | :--- |
| 47 | Multi-tenant architecture design: tenant model and data-layer placement | `src/main/java/saas/identity/platform/entity/Generated/Tenant.java`, `src/main/java/saas/identity/platform/repository/TenantRepository.java`, `src/main/java/saas/identity/platform/security/TenantGuard.java` |
| 48 | Platform tenant management and app subscriptions: Admin API design | `src/main/java/saas/identity/platform/controller/AdminTenantsController.java`, `src/main/java/saas/identity/platform/controller/TenantApplicationsController.java` |
| 49 | Member management and password login: JWT issuance and lockout on failure | `src/main/java/saas/identity/platform/controller/TenantMembersController.java`, `src/main/java/saas/identity/platform/controller/AuthController.java`, `src/main/java/saas/identity/platform/security/JwtIssuer.java` |
| 50 | Tenant context and data isolation: row-level isolation via TenantContext | `src/main/java/saas/identity/platform/security/TenantContext.java`, `src/main/java/saas/identity/platform/controller/MeController.java`, `src/main/java/saas/identity/platform/repository/TenantMemberRepository.java` |
| 51 | OAuth2 authorization code flow: implementing the authorize and token endpoints | `src/main/java/saas/identity/platform/controller/OauthController.java`, `src/main/java/saas/identity/platform/controller/TokenIssuer.java`, `src/main/java/saas/identity/platform/repository/OauthCodeRepository.java` |
| 52 | OAuth app management: client registration, metadata, and enable/disable | `src/main/java/saas/identity/platform/controller/AdminClientsController.java`, `src/main/java/saas/identity/platform/repository/OauthClientRepository.java`, `src/main/java/saas/identity/platform/config/SecurityConfig.java` |
| 53 | Audit infrastructure: timestamp interceptor and audit field conventions | `src/main/java/saas/identity/platform/config/AuditTimestampInterceptor.java`, `src/main/java/saas/identity/platform/config/HibernateAuditConfig.java` |
| 54 | Menus and permission matrix: role grants and effective-menu queries | `src/main/java/saas/identity/platform/entity/Generated/SysMenu.java`, `src/main/java/saas/identity/platform/repository/SysRoleMenuRepository.java`, `src/main/java/saas/identity/platform/controller/TenantRoleMenusController.java` |
| 55 | Docker deployment and deliverables: from image to VPS launch | `Dockerfile`, `deploy/setup-vps.sh`, `deploy/saas-identity-platform-springboot.sh` |
| 56 | Project wrap-up: retrospective and operations checklist for the SaaS multi-tenant multi-application identity platform | — |

### Book 2: PostgreSQL DBA in Practice: A Transition Guide from Developer to Database Expert (Part II)

- Manuscript scope: xr-know-007; the code blocks in Chapters 37, 38, 39, 40, 41, 42 carry `source=` anchors into this repo
- Companion version: `v0.2.34-20260926` (registry-frozen tag; the code follows this)

| Chapter | Chapter Title | Source Files |
| :--- | :--- | :--- |
| 37 | Practical Project 2 opener: compliance analysis and disaster-recovery architecture design of the SaaS multi-tenant multi-application identity platform | `src/main/java/saas/identity/platform/repository/TenantRepository.java` + `src/main/java/saas/identity/platform/controller/TenantMembersController.java` + `src/main/java/saas/identity/platform/repository/SysUserRepository.java` + `src/main/java/saas/identity/platform/repository/SysRoleRepository.java` + `src/main/java/saas/identity/platform/controller/TenantApplicationsController.java` |
| 38 | Practical Project 2, chapter 2: the identity platform's three pillars of data security | `src/main/java/saas/identity/platform/controller/AuthController.java` + `src/main/java/saas/identity/platform/security/JwtIssuer.java` + `src/main/java/saas/identity/platform/config/HibernateAuditConfig.java` + `src/main/java/saas/identity/platform/controller/TenantMembersController.java` + `src/main/java/saas/identity/platform/config/AuditTimestampInterceptor.java` |
| 39 | Practical Project 2, chapter 3: token data consistency and cross-site replication | `src/main/java/saas/identity/platform/controller/OauthController.java` + `src/main/java/saas/identity/platform/repository/OauthCodeRepository.java` + `src/main/java/saas/identity/platform/controller/TokenIssuer.java` + `src/main/java/saas/identity/platform/repository/OauthRefreshTokenRepository.java` + `src/main/java/saas/identity/platform/repository/TenantMemberRepository.java` + `src/main/java/saas/identity/platform/security/TenantContext.java` |
| 40 | Practical Project 2, chapter 4: end-to-end load testing and failure drills | `src/main/java/saas/identity/platform/repository/SysMenuRepository.java` + `src/main/java/saas/identity/platform/controller/MeController.java` + `src/main/java/saas/identity/platform/controller/ClientsController.java` |
| 41 | Practical Project 2, chapter 5: operations automation and the SOP handbook | `src/main/java/saas/identity/platform/controller/AdminTenantsController.java` + `src/main/java/saas/identity/platform/controller/AdminClientsController.java` + `src/main/java/saas/identity/platform/controller/TenantApplicationsController.java` |
| 42 | Final chapter: the DBA competency model and career paths | — |
## Quick Links

- [CLAUDE.md](CLAUDE.md) — Development conventions and coding standards
- [Architecture](ARCHITECTURE.md) — A DeepWiki-style seven-chapter quick tour (structure / boundaries / data flow / gates)
- [功能规格.md](docs/functions/function-tree.md) — Feature names, descriptions, and acceptance criteria
- [Future development plan](PLAN.md) — To-dos and iteration directions
- [Changelog](CHANGELOG.md) — Version change history
