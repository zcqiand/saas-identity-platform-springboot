# SaaS マルチテナント・マルチアプリケーション ID プラットフォーム · Spring Boot バックエンド

[English](README.md) | [简体中文](README.zh-CN.md) | [繁體中文](README.zh-TW.md) | 日本語

SaaS マルチテナント・マルチアプリケーション ID プラットフォームの Java バックエンド —— codegen Controller + 手書き Service で構成し、PostgreSQL に接続します（Flyway の真実源は shared リポジトリにあります）。

本リポジトリは『Spring Boot 基礎から実プロジェクトまで』（Amazon電子書籍）ケース2「SaaS 統一 ID 管理システム」（第 47-56 章）の実行可能な付属プロジェクトであり、書籍本文コードブロックの **source of truth** です。

## クイックスタート

```bash
mvn verify                    # 全量テスト（Spotless / SpotBugs を含む）
bash scripts/gen-shared.sh    # shared リポジトリ変更後に codegen 成果物を同期
mvn spring-boot:run           # サービスをローカル起動
```

## 機能特性

- Controller と DTO は shared リポジトリの TypeSpec codegen がフルカバー（openapi-generator）
- 手書きの Service と Repository。TenantGuard によるマルチテナント検証
- OAuth2 リソースサーバー（JWT）。prod は issuer-uri、dev は DevJwtDecoder（dev 専用）を使用

## 技術スタック

| 技術 | バージョン |
| :--- | :--- |
| Java | 21 |
| Spring Boot | 3.4.0 |
| Flyway | spring-boot-starter-parent に準拠 |
| PostgreSQL driver | spring-boot-starter-parent に準拠 |
| JUnit 5 | starter-test に準拠 |
| Maven | 3.9+ |

> 依存バージョンは `version-lock.json` の `version_lock` と一致させており、lock 外のライブラリは導入しません。

## 関連書籍と章マッピング

> 同一ケースリポジトリに他の書籍が今後紐付く場合は、この節の下に書籍小節を追加します。

### 書籍1『Spring Boot 基礎から実プロジェクトまで』（Amazon電子書籍）

- 書籍基準：タグ `v0.2.34-20260926`（フリーズ済み。本文のコードリストはこれに準拠）
- 書籍での位置づけ：ケース2「SaaS 統一 ID 管理システム」、第 47-56 章をカバー

| 章 | テーマ | 対応ソースファイル |
| :--- | :--- | :--- |
| 47 | マルチテナントアーキテクチャ設計：テナントモデルとデータ層の配置 | `src/main/java/saas/identity/platform/entity/Generated/Tenant.java`、`src/main/java/saas/identity/platform/repository/TenantRepository.java`、`src/main/java/saas/identity/platform/security/TenantGuard.java` |
| 48 | プラットフォームテナント管理とアプリ購読：Admin API 設計 | `src/main/java/saas/identity/platform/controller/AdminTenantsController.java`、`src/main/java/saas/identity/platform/controller/TenantApplicationsController.java` |
| 49 | メンバー管理とパスワードログイン：JWT 発行と失敗ロック | `src/main/java/saas/identity/platform/controller/TenantMembersController.java`、`src/main/java/saas/identity/platform/controller/AuthController.java`、`src/main/java/saas/identity/platform/security/JwtIssuer.java` |
| 50 | テナントコンテキストとデータ分離：TenantContext による行レベル分離 | `src/main/java/saas/identity/platform/security/TenantContext.java`、`src/main/java/saas/identity/platform/controller/MeController.java`、`src/main/java/saas/identity/platform/repository/TenantMemberRepository.java` |
| 51 | OAuth2 認可コードフロー：authorize と token エンドポイントの実装 | `src/main/java/saas/identity/platform/controller/OauthController.java`、`src/main/java/saas/identity/platform/controller/TokenIssuer.java`、`src/main/java/saas/identity/platform/repository/OauthCodeRepository.java` |
| 52 | OAuth アプリ管理：クライアント登録・メタデータ・有効/無効化 | `src/main/java/saas/identity/platform/controller/AdminClientsController.java`、`src/main/java/saas/identity/platform/repository/OauthClientRepository.java`、`src/main/java/saas/identity/platform/config/SecurityConfig.java` |
| 53 | 監査基盤：タイムスタンプインターセプターと監査フィールド規約 | `src/main/java/saas/identity/platform/config/AuditTimestampInterceptor.java`、`src/main/java/saas/identity/platform/config/HibernateAuditConfig.java` |
| 54 | メニューと権限マトリクス：ロール付与と実効メニュー取得 | `src/main/java/saas/identity/platform/entity/Generated/SysMenu.java`、`src/main/java/saas/identity/platform/repository/SysRoleMenuRepository.java`、`src/main/java/saas/identity/platform/controller/TenantRoleMenusController.java` |
| 55 | Docker デプロイと成果物：イメージから VPS 本番稼働まで | `Dockerfile`、`deploy/setup-vps.sh`、`deploy/saas-identity-platform-springboot.sh` |
| 56 | プロジェクト総括：SaaS マルチテナント・マルチアプリケーション ID プラットフォームの振り返りと運用チェックリスト | — |

### 書籍2『PostgreSQL DBA 実戦：開発からデータベースエキスパートへの転身ガイド』（第二部）

- 書籍での位置づけ：xr-know-007、第 37・38・39・40・41・42 章の本文コードブロックが本リポジトリの `source=` アンカーに紐付け
- 対応バージョン：`v0.2.34-20260926`（registry フリーズタグ。コードはこれに準拠）

| 章 | 章題 | 対応ソースファイル |
| :--- | :--- | :--- |
| 37 | 実戦プロジェクト2 序章：SaaS マルチテナント・マルチアプリケーション ID プラットフォームのコンプライアンス分析と災害復旧アーキテクチャ設計 | `src/main/java/saas/identity/platform/repository/TenantRepository.java` + `src/main/java/saas/identity/platform/controller/TenantMembersController.java` + `src/main/java/saas/identity/platform/repository/SysUserRepository.java` + `src/main/java/saas/identity/platform/repository/SysRoleRepository.java` + `src/main/java/saas/identity/platform/controller/TenantApplicationsController.java` |
| 38 | 実戦プロジェクト2 第2章：ID プラットフォームのデータセキュリティ三本柱 | `src/main/java/saas/identity/platform/controller/AuthController.java` + `src/main/java/saas/identity/platform/security/JwtIssuer.java` + `src/main/java/saas/identity/platform/config/HibernateAuditConfig.java` + `src/main/java/saas/identity/platform/controller/TenantMembersController.java` + `src/main/java/saas/identity/platform/config/AuditTimestampInterceptor.java` |
| 39 | 実戦プロジェクト2 第3章：トークンデータの一貫性と拠点間レプリケーション | `src/main/java/saas/identity/platform/controller/OauthController.java` + `src/main/java/saas/identity/platform/repository/OauthCodeRepository.java` + `src/main/java/saas/identity/platform/controller/TokenIssuer.java` + `src/main/java/saas/identity/platform/repository/OauthRefreshTokenRepository.java` + `src/main/java/saas/identity/platform/repository/TenantMemberRepository.java` + `src/main/java/saas/identity/platform/security/TenantContext.java` |
| 40 | 実戦プロジェクト2 第4章：フルパス負荷試験と障害訓練 | `src/main/java/saas/identity/platform/repository/SysMenuRepository.java` + `src/main/java/saas/identity/platform/controller/MeController.java` + `src/main/java/saas/identity/platform/controller/ClientsController.java` |
| 41 | 実戦プロジェクト2 第5章：運用自動化と SOP マニュアル | `src/main/java/saas/identity/platform/controller/AdminTenantsController.java` + `src/main/java/saas/identity/platform/controller/AdminClientsController.java` + `src/main/java/saas/identity/platform/controller/TenantApplicationsController.java` |
| 42 | 終章：DBA 能力モデルとキャリアパス | — |
## クイックリンク

- [CLAUDE.md](CLAUDE.md) — 開発規約とコーディング規範
- [アーキテクチャ](ARCHITECTURE.md) — DeepWiki スタイルの七章速覧（構造 / 境界 / データフロー / ゲート）
- [功能规格.md](docs/functions/function-tree.md) — 機能名・説明・受け入れ基準
- [今後の開発計画](PLAN.md) — TODO とイテレーションの方針
- [更新履歴](CHANGELOG.md) — バージョンごとの変更記録
