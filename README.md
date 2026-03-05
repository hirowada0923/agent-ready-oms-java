# Agent-Ready Order Management System (OMS) - Java Edition

Java (Spring Boot 3.x) ベースで構築された、AIエージェントと協調動作することを前提とした受注管理システム（OMS）です。

## 🌟 特徴
- **Modern UI**: グラスモーフィズム（Soft Modern）を採用したプレミアムなデザイン。
- **Spring Boot 3.x**: Java 21 + Spring Boot + Thymeleaf + JPA。
- **SQLite**: 軽量なファイルベースDB。
- **Agent-Ready Architecture**: OpenTelemetry (Jaeger) によるトレース基盤を標準搭載。AIがシステムの内部挙動を動的に観測可能。
- **Autonomous Skill Generation**: エージェント自身がアプリを操作・解析し、新しいMCPツールや操作スキルを自律生成できるメタスキル（`agentic-skill-generator`）を内包。

## 🛠 セットアップ

### 前提条件
- Java 21 (Eclipse Temurin 推奨)
- Maven 3.9+
- Docker (`agentic-skill-generator` のJaegerコンテナ等起動用)
- Node.js / npm (同上のMCPサーバー動的起動用)

### 起動手順
```bash
# ビルド
mvn clean compile

# 起動
mvn spring-boot:run
```
ブラウザで http://localhost:8080 にアクセスしてください。

## 📁 主要構成
- `src/main/java/com/example/oms/entity/` — JPA エンティティ
- `src/main/java/com/example/oms/repository/` — Spring Data JPA リポジトリ
- `src/main/java/com/example/oms/service/` — ビジネスロジック
- `src/main/java/com/example/oms/controller/` — Spring MVC コントローラー
- `src/main/resources/templates/` — Thymeleaf テンプレート

## 🤖 自律的スキル生成（Agentic Skill Generator）
当プロジェクト最大の特徴は、AIエージェントが自律的にシステム構成と挙動を学習し、独自の操作スキル（MCPサーバー等）を自ら生成できる「Agent-Ready」なアーキテクチャです。

人間が指示（SOP）を与えるだけで、エージェントは以下のサイクルを自動で実行し、自身の能力を拡張し続けます。

1. **SETUP**: エージェント自身が観測基盤（Jaegerコンテナ）やツールを自動起動。アプリをOpenTelemetry Agent付きで立ち上げます。
2. **PLAN (観測)**: エージェントがSOPに沿ってアプリを操作し、Jaegerから直近のバックエンドトレースを取得します。
3. **EXPLORE (探索)**: トレースデータからフレームワークのノイズを除外して、純粋なビジネスロジックの結合点（Controller/Service）を特定します。
4. **FETCH (解析)**: 特定したソースコードと依存関係（DTO/Entity）を再帰的に取得し、APIの入力スキーマを抽出します。
5. **BUILD (生成)**: 操作用のMCPサーバーやエージェント実行スクリプトを自動生成し、テスト検証を実施後に新たな「スキル」として配備します。

詳細なメタスキルの仕様は `.agents/skills/agentic-skill-generator/SKILL.md` をご参照ください。
