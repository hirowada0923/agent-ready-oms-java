import os
import sys
from mcp.server.fastmcp import FastMCP

# 正式な MCP サーバー (FastMCP を使用)
# 実行方法: mcp run mcp/oms_dev_mcp.py
# または直接 python mcp/oms_dev_mcp.py

mcp = FastMCP("OMS-Dev-Governance")

# 重要ファイルの定義 (Java/Spring Boot 構造)
PROTECTED_FILES = [
    "src/main/resources/application.properties",
    "src/main/java/com/example/oms/entity/Order.java",
    "src/main/java/com/example/oms/entity/OrderItem.java",
    "src/main/java/com/example/oms/entity/Product.java",
    "src/main/java/com/example/oms/entity/Customer.java",
    "src/main/java/com/example/oms/service/OrderService.java",
    "src/main/java/com/example/oms/service/MasterService.java"
]

@mcp.tool()
def list_protected_assets() -> str:
    """保護対象の重要ファイルリストと、その重要性についての説明を返します。"""
    files = "\n".join([f"- {f}" for f in PROTECTED_FILES])
    return f"【保護対象ファイル】\n{files}\n\n説明: これらのファイルへの変更は、ビジネスロジックの整合性に直結するため慎重に行う必要があります。entity/ はデータベーススキーマ定義、service/ はコア・ビジネスロジックを含みます。"

@mcp.tool()
def verify_architecture(file_path: str, content: str) -> str:
    """
    コードが3層アーキテクチャの原則に従っているかチェックします。
    
    Args:
        file_path: チェック対象のファイルパス
        content: ファイルの内容
    """
    alerts = []
    
    # テンプレート内でのDB操作チェック
    if file_path.endswith(".html") or "templates/" in file_path:
        if "EntityManager" in content or "JdbcTemplate" in content or "nativeQuery" in content:
            alerts.append("⚠️ 警告: テンプレート内でデータベース操作を行おうとしています。ロジックはサービス層 (service/) に実装してください。")
    
    # コントローラー内でのビジネスロジックチェック
    if "controller/" in file_path and file_path.endswith(".java"):
        if "totalAmount" in content and ("+" in content or "*" in content):
            alerts.append("ℹ️ 通知: 合計金額の計算ロジックをコントローラーに書こうとしています。サービス層での実装を推奨します。")
        if "@Query" in content or "EntityManager" in content:
            alerts.append("⚠️ 警告: コントローラー内でデータベース操作を行おうとしています。Repository 経由で Service 層から呼び出してください。")
    
    # エンティティ内でのビジネスロジックチェック
    if "entity/" in file_path and file_path.endswith(".java"):
        if "Repository" in content or "Service" in content:
            alerts.append("ℹ️ 通知: エンティティクラス内で他層への依存が見つかりました。エンティティはデータ構造の定義に留めてください。")
    
    if not alerts:
        return "✅ アーキテクチャの原則に従っています。問題は見つかりませんでした。"
    
    return "\n".join(alerts)

@mcp.tool()
def analyze_impact(proposed_paths: list[str]) -> str:
    """
    変更案がシステムに与える影響範囲を分析します。
    
    Args:
        proposed_paths: 変更予定のファイルパス（リスト）
    """
    impacts = []
    for path in proposed_paths:
        if path in PROTECTED_FILES:
            impacts.append(f"🔴 CRITICAL: {path} はコア・コンポーネントです。このファイルへの変更は、データベースの整合性やビジネスロジックに重大な影響を与える可能性があるため、ユーザーの明示的な承認が必須です。")
        elif "entity/" in path:
            impacts.append(f"🟡 WARNING: {path} はエンティティファイルです。変更はデータベーススキーマに影響する可能性があります。")
        elif "repository/" in path:
            impacts.append(f"🟡 WARNING: {path} はリポジトリファイルです。データアクセスパターンへの影響を確認してください。")
    
    if not impacts:
        return "🟢 特筆すべきコアロジックへの影響は見つかりませんでした。通常の改修プロセスを進めてください。"
    
    return "\n".join(impacts)

if __name__ == "__main__":
    mcp.run()
