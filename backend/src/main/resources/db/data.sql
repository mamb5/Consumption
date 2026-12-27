-- System categories (expense)
INSERT IGNORE INTO categories (id, user_id, type, name, icon, color, sort_order, is_system, created_at, updated_at) VALUES
  (1, NULL, 'EXPENSE', '餐饮', 'food', '#F4A261', 1, 1, NOW(), NOW()),
  (2, NULL, 'EXPENSE', '交通', 'transport', '#2A9D8F', 2, 1, NOW(), NOW()),
  (3, NULL, 'EXPENSE', '购物', 'shopping', '#E76F51', 3, 1, NOW(), NOW()),
  (4, NULL, 'EXPENSE', '娱乐', 'entertainment', '#8D99AE', 4, 1, NOW(), NOW()),
  (5, NULL, 'EXPENSE', '居家', 'home', '#DDA15E', 5, 1, NOW(), NOW());

-- System categories (income)
INSERT IGNORE INTO categories (id, user_id, type, name, icon, color, sort_order, is_system, created_at, updated_at) VALUES
  (11, NULL, 'INCOME', '工资', 'salary', '#2D6A4F', 1, 1, NOW(), NOW()),
  (12, NULL, 'INCOME', '奖金', 'bonus', '#40916C', 2, 1, NOW(), NOW());

-- System payment methods
INSERT IGNORE INTO payment_methods (id, user_id, name, icon, sort_order, is_system, created_at, updated_at) VALUES
  (1, NULL, '现金', 'cash', 1, 1, NOW(), NOW()),
  (2, NULL, '微信', 'wechat', 2, 1, NOW(), NOW()),
  (3, NULL, '支付宝', 'alipay', 3, 1, NOW(), NOW()),
  (4, NULL, '银行卡', 'card', 4, 1, NOW(), NOW());

-- Demo user + personal book
INSERT IGNORE INTO users (id, openid, unionid, nickname, avatar_url, phone, gender, country, province, city, current_book_id, created_at, updated_at)
VALUES (1, 'demo_openid', NULL, 'Demo', NULL, NULL, 0, '中国', '上海', '上海', 1, NOW(), NOW());

INSERT IGNORE INTO books (id, owner_user_id, name, type, created_at, updated_at)
VALUES (1, 1, '我的账本', 'PERSONAL', NOW(), NOW());

INSERT IGNORE INTO book_members (id, book_id, user_id, role, joined_at)
VALUES (1, 1, 1, 'OWNER', NOW());

-- Demo budgets
INSERT IGNORE INTO budgets (id, book_id, user_id, category_id, period_type, period_start, period_end, amount, created_at, updated_at) VALUES
  (1, 1, 1, NULL, 'MONTH', DATE_FORMAT(CURDATE(), '%Y-%m-01'), LAST_DAY(CURDATE()), 3000.00, NOW(), NOW()),
  (2, 1, 1, 1, 'WEEK', DATE_SUB(CURDATE(), INTERVAL (DAYOFWEEK(CURDATE())-2) DAY), DATE_ADD(DATE_SUB(CURDATE(), INTERVAL (DAYOFWEEK(CURDATE())-2) DAY), INTERVAL 6 DAY), 500.00, NOW(), NOW());

-- Demo ledger entries
INSERT IGNORE INTO ledger_entries (id, book_id, user_id, type, category_id, payment_method_id, amount, currency, occurred_at, note, merchant, location, created_at, updated_at, deleted_at) VALUES
  (1, 1, 1, 'EXPENSE', 1, 2, 45.50, 'CNY', NOW(), '午餐', '小馆子', '上海', NOW(), NOW(), NULL),
  (2, 1, 1, 'EXPENSE', 3, 3, 128.00, 'CNY', NOW(), '衣服', '商场', '上海', NOW(), NOW(), NULL),
  (3, 1, 1, 'INCOME', 11, 4, 8000.00, 'CNY', NOW(), '工资', '公司', '上海', NOW(), NOW(), NULL);
