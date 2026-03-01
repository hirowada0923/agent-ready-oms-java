# Agent-Ready Order Management System (OMS) - Java Edition

Java (Spring Boot) ベースの受注管理システムです。  
Python (FastAPI) 版からの移植プロジェクトです。

## 🌟 特徴
- **Modern UI**: グラスモーフィズム（Soft Modern）を採用したプレミアムなデザイン。
- **Spring Boot 3.x**: Java 21 + Spring Boot + Thymeleaf + JPA。
- **SQLite**: 軽量なファイルベースDB。

## 🛠 セットアップ

### 前提条件
- Java 21 (Eclipse Temurin 推奨)
- Maven 3.9+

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

## 🔄 Python版との対応
| Python (FastAPI) | Java (Spring Boot) |
|---|---|
| SQLAlchemy Models | JPA Entities |
| Service classes | @Service classes |
| FastAPI endpoints | @Controller classes |
| Jinja2 templates | Thymeleaf templates |
| SQLite (sqlite3) | SQLite (JDBC) |
