-- 商品データの初期投入
INSERT OR IGNORE INTO products (id, name, price, stock_quantity, updated_at)
VALUES
    (1, 'MacBook Pro 14', 248000, 10, datetime('now')),
    (2, 'iPhone 15 Pro', 159800, 20, datetime('now')),
    (3, 'AirPods Pro', 39800, 50, datetime('now'));

-- 顧客データの初期投入
INSERT OR IGNORE INTO customers (id, name, name_kana, address, contact, updated_at)
VALUES
    (1, '山田 太郎', NULL, '東京都渋谷区...', '090-0000-0000', datetime('now')),
    (2, '株式会社テック', NULL, '大阪府大阪市...', 'info@tech-corp.com', datetime('now'));
