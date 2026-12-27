-- Consumption (剁手日记) schema for MySQL 8.x
-- charset: utf8mb4

CREATE DATABASE IF NOT EXISTS consumption
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_0900_ai_ci;

USE consumption;

CREATE TABLE IF NOT EXISTS users (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  openid VARCHAR(64) NOT NULL,
  unionid VARCHAR(64) DEFAULT NULL,
  nickname VARCHAR(64) DEFAULT NULL,
  avatar_url VARCHAR(512) DEFAULT NULL,
  phone VARCHAR(32) DEFAULT NULL,
  gender TINYINT DEFAULT NULL,
  country VARCHAR(64) DEFAULT NULL,
  province VARCHAR(64) DEFAULT NULL,
  city VARCHAR(64) DEFAULT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_users_openid (openid)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS categories (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  user_id BIGINT UNSIGNED DEFAULT NULL,
  type ENUM('EXPENSE', 'INCOME') NOT NULL,
  name VARCHAR(32) NOT NULL,
  icon VARCHAR(32) DEFAULT NULL,
  color VARCHAR(16) DEFAULT NULL,
  sort_order INT NOT NULL DEFAULT 0,
  is_system TINYINT NOT NULL DEFAULT 0,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_categories_user (user_id),
  KEY idx_categories_type (type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS payment_methods (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  user_id BIGINT UNSIGNED DEFAULT NULL,
  name VARCHAR(32) NOT NULL,
  icon VARCHAR(32) DEFAULT NULL,
  sort_order INT NOT NULL DEFAULT 0,
  is_system TINYINT NOT NULL DEFAULT 0,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_payment_methods_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS ledger_entries (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  user_id BIGINT UNSIGNED NOT NULL,
  type ENUM('EXPENSE', 'INCOME') NOT NULL,
  category_id BIGINT UNSIGNED DEFAULT NULL,
  payment_method_id BIGINT UNSIGNED DEFAULT NULL,
  amount DECIMAL(12, 2) NOT NULL,
  currency CHAR(3) NOT NULL DEFAULT 'CNY',
  occurred_at DATETIME NOT NULL,
  note VARCHAR(256) DEFAULT NULL,
  merchant VARCHAR(128) DEFAULT NULL,
  location VARCHAR(128) DEFAULT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted_at DATETIME DEFAULT NULL,
  PRIMARY KEY (id),
  KEY idx_ledger_user_time (user_id, occurred_at),
  KEY idx_ledger_category (category_id),
  KEY idx_ledger_payment (payment_method_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS tags (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  user_id BIGINT UNSIGNED DEFAULT NULL,
  name VARCHAR(32) NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_tags_user_name (user_id, name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS ledger_entry_tags (
  entry_id BIGINT UNSIGNED NOT NULL,
  tag_id BIGINT UNSIGNED NOT NULL,
  PRIMARY KEY (entry_id, tag_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS ledger_attachments (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  entry_id BIGINT UNSIGNED NOT NULL,
  url VARCHAR(512) NOT NULL,
  file_type VARCHAR(32) DEFAULT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_attachments_entry (entry_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- demo data
INSERT INTO users (id, openid, unionid, nickname, avatar_url, phone, gender, country, province, city)
VALUES
  (1, 'wx_openid_demo_001', 'wx_unionid_demo_001', '小柚子', 'https://example.com/avatar/1.png', '13800000001', 2, '中国', '北京', '北京'),
  (2, 'wx_openid_demo_002', 'wx_unionid_demo_002', '山岚', 'https://example.com/avatar/2.png', '13800000002', 1, '中国', '上海', '上海')
ON DUPLICATE KEY UPDATE
  nickname = VALUES(nickname),
  avatar_url = VALUES(avatar_url),
  phone = VALUES(phone);

INSERT INTO categories (id, user_id, type, name, icon, color, sort_order, is_system)
VALUES
  (1, NULL, 'EXPENSE', '餐饮', '☕', '#f59e0b', 1, 1),
  (2, NULL, 'EXPENSE', '出行', '🚌', '#38bdf8', 2, 1),
  (3, NULL, 'EXPENSE', '购物', '🛍️', '#f472b6', 3, 1),
  (4, NULL, 'EXPENSE', '娱乐', '🎬', '#a78bfa', 4, 1),
  (5, NULL, 'INCOME', '工资', '💰', '#34d399', 1, 1),
  (6, 1, 'EXPENSE', '咖啡', '🥤', '#fbbf24', 5, 0)
ON DUPLICATE KEY UPDATE
  name = VALUES(name),
  icon = VALUES(icon),
  color = VALUES(color),
  sort_order = VALUES(sort_order);

INSERT INTO payment_methods (id, user_id, name, icon, sort_order, is_system)
VALUES
  (1, NULL, '微信', '💳', 1, 1),
  (2, NULL, '支付宝', '💳', 2, 1),
  (3, NULL, '现金', '💵', 3, 1),
  (4, 1, '信用卡', '💳', 4, 0)
ON DUPLICATE KEY UPDATE
  name = VALUES(name),
  icon = VALUES(icon),
  sort_order = VALUES(sort_order);

INSERT INTO ledger_entries (
  id, user_id, type, category_id, payment_method_id, amount, currency,
  occurred_at, note, merchant, location
)
VALUES
  (1, 1, 'EXPENSE', 1, 1, 28.00, 'CNY', '2026-01-26 09:10:00', '早餐拿铁', '瑞幸咖啡', '北京·望京'),
  (2, 1, 'EXPENSE', 2, 1, 8.00, 'CNY', '2026-01-26 08:20:00', '地铁通勤', '北京地铁', '北京'),
  (3, 1, 'EXPENSE', 3, 2, 198.00, 'CNY', '2026-01-25 19:40:00', '护肤补货', '屈臣氏', '北京·朝阳'),
  (4, 1, 'INCOME', 5, 1, 5200.00, 'CNY', '2026-01-25 09:00:00', '一月工资', '公司发薪', '北京'),
  (5, 2, 'EXPENSE', 1, 2, 42.50, 'CNY', '2026-01-24 12:10:00', '午餐', '外卖平台', '上海')
ON DUPLICATE KEY UPDATE
  amount = VALUES(amount),
  note = VALUES(note),
  merchant = VALUES(merchant),
  location = VALUES(location);

INSERT INTO tags (id, user_id, name)
VALUES
  (1, 1, '通勤'),
  (2, 1, '咖啡'),
  (3, 1, '护肤'),
  (4, 2, '外卖')
ON DUPLICATE KEY UPDATE
  name = VALUES(name);

INSERT INTO ledger_entry_tags (entry_id, tag_id)
VALUES
  (1, 2),
  (2, 1),
  (3, 3),
  (5, 4)
ON DUPLICATE KEY UPDATE
  entry_id = VALUES(entry_id),
  tag_id = VALUES(tag_id);

INSERT INTO ledger_attachments (id, entry_id, url, file_type)
VALUES
  (1, 3, 'https://example.com/receipt/3.png', 'image/png')
ON DUPLICATE KEY UPDATE
  url = VALUES(url),
  file_type = VALUES(file_type);
