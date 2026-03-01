# AGENTS.md — AI エージェント向けプロジェクトガイド

> このドキュメントは、本プロジェクトに初めて参加する AI エージェント向けの開発コンテキストです。
> ファイルを編集する前に、必ず `.agents/skills/oms-dev-governance/SKILL.md` を参照してください。

## プロジェクト概要

Python (FastAPI + Jinja2 + SQLAlchemy) 版の受注管理システム `agent-ready-oms` を、
Java (Spring Boot + Thymeleaf + JPA) に移植したものです。

- **移植元**: https://github.com/[owner]/agent-ready-oms (Python版)
- **技術スタック**: Java 21, Spring Boot 3.4.3, Thymeleaf 3.1.3, JPA (Hibernate 6.6), SQLite (xerial JDBC 3.49.1)

## クイックスタート

```bash
# 前提: Java 21 + Maven 3.9+ がインストール済み

# 起動（ビルド + 実行、oms.db が自動生成される）
mvn clean spring-boot:run

# ブラウザでアクセス
open http://localhost:8080
```

## アーキテクチャ上の決定事項

### なぜ SQLite なのか
- Python 版との互換性を維持するため。本番用 RDBMS への移行は想定しているが、現時点では SQLite を使用。
- Hibernate に公式 SQLite Dialect がないため、`hibernate-community-dialects` を使用。
- DDL は `spring.jpa.hibernate.ddl-auto=update` で自動生成。`oms.db` はプロジェクトルートに生成される。

### テンプレートエンジン: Thymeleaf の既知の罠

> [!CAUTION]
> **`¥`（円記号, U+00A5）を Thymeleaf 式内で使用するときは、リテラル置換構文を使うこと。**
>
> ```html
> <!-- ❌ パースエラーになる（¥がバックスラッシュとして解釈される） -->
> th:text="'¥' + #numbers.formatInteger(price, 1, 'COMMA')"
>
> <!-- ✅ 正しい書き方 -->
> th:text="|¥${#numbers.formatInteger(price, 1, 'COMMA')}|"
> ```

> [!WARNING]
> **インライン `<script>` / `<style>` で `{}` を使うと Thymeleaf が式として解釈する。**
> - CSS/JS は `src/main/resources/static/` 以下の外部ファイルにすること。
> - やむを得ずインラインで書く場合: `<script th:inline="none">` や `/*<![CDATA[*/ ... /*]]>*/` を使用。
> - 現在、CSS は `static/css/style.css`、Tailwind Config は `static/js/tailwind-config.js`、
>   サイドバーの Active 処理は `static/js/app.js` に分離済み。

### テンプレート構造
- **フラグメント**: `fragments/layout.html` にはサイドバーのみ配置。
  `<head>` や `<footer>` は各ページにインラインで記載。
- **理由**: `th:replace` で `<head>` フラグメントを読み込むと、フラグメント内の CSS/JS の `{}` が
  Thymeleaf パーサーに渡されてエラーになるため、意図的にこの構造を採用している。
- **Tailwind CSS**: CDN 版 (`cdn.tailwindcss.com`) を使用。ビルドステップは不要。

### ステータスの日本語値
受注ステータスは日本語文字列でデータベースに保存される。enum ではなく `String` 型。

| ステータス値 | 意味 |
|---|---|
| `未対応` | 新規受注（デフォルト） |
| `準備中` | 出荷準備中 |
| `出荷済` | 出荷完了 |
| `完了` | 取引完了 |
| `キャンセル` | キャンセル |

### シードデータ
`src/main/resources/data.sql` でアプリ起動時に初期データが投入される。
`spring.jpa.defer-datasource-initialization=true` により JPA スキーマ生成の後に `data.sql` が実行される。
SQLite は `INSERT OR IGNORE` をサポートしているため、重複挿入は無視される。

## MCP サーバー

`mcp/oms_dev_mcp.py` は **Python 製**の MCP サーバー。MCP プロトコルは言語非依存なので、
Java プロジェクトに対して Python MCP サーバーを使用することに問題はない。

```bash
# 実行方法（Python 3.10+ と mcp[cli] が必要）
pip install mcp[cli]
mcp run mcp/oms_dev_mcp.py
```

### 提供ツール
| ツール名 | 機能 |
|---|---|
| `list_protected_assets` | 保護対象ファイル一覧を返却 |
| `verify_architecture` | コードが 3 層アーキテクチャに準拠しているか検証 |
| `analyze_impact` | 変更案のシステム影響を分析 |

## Python 版との対応表

| レイヤー | Python 版 | Java 版 |
|---|---|---|
| エントリポイント | `app/main.py` | `OmsApplication.java` + `controller/` |
| DB モデル | `app/models/models.py` | `entity/*.java` |
| ビジネスロジック | `app/services/services.py` | `service/*.java` |
| DB 操作 | SQLAlchemy Session | Spring Data JPA `repository/` |
| テンプレート | Jinja2 (`templates/*.html`) | Thymeleaf (`templates/*.html`) |
| DB 設定 | `app/database.py` | `application.properties` |
| 初期データ | `seed.py` | `data.sql` + `DataLoader.java` |
| MCP サーバー | `mcp/oms_dev_mcp.py` (Python) | `mcp/oms_dev_mcp.py` (Python, 同一) |
| Skills | `.agents/skills/` | `.agents/skills/` (Java 適応済み) |

## やらないこと（スコープ外の決定）
- **Lombok は使わない**: getter/setter は手書き。移植の単純さを優先した。
- **テストは未実装**: 移植の第一段階ではテストコードは含まない。
- **REST API は未実装**: 現時点では Thymeleaf による SSR のみ。API 化は将来課題。
- **認証・認可は未実装**: 全ページが公開アクセス。
