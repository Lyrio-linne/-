-- 在线记账系统数据库初始化脚本
-- 创建数据库
CREATE DATABASE IF NOT EXISTS accounting_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE accounting_system;

-- 用户表
CREATE TABLE IF NOT EXISTS users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(50) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'USER', -- ADMIN 或 USER
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING', -- PENDING(待审核), ACTIVE(正常), DISABLED(停用)
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_username (username),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 收入类型表
CREATE TABLE IF NOT EXISTS income_types (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    type_name VARCHAR(50) NOT NULL,
    description VARCHAR(200),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 支出类型表
CREATE TABLE IF NOT EXISTS expense_types (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    type_name VARCHAR(50) NOT NULL,
    description VARCHAR(200),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 收入记录表
CREATE TABLE IF NOT EXISTS incomes (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    type_id INT NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    income_date DATE NOT NULL,
    description VARCHAR(200),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (type_id) REFERENCES income_types(id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_income_date (income_date),
    INDEX idx_type_id (type_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 支出记录表
CREATE TABLE IF NOT EXISTS expenses (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    type_id INT NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    expense_date DATE NOT NULL,
    description VARCHAR(200),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (type_id) REFERENCES expense_types(id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_expense_date (expense_date),
    INDEX idx_type_id (type_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 插入初始管理员账号 (用户名: admin, 密码: admin123)
INSERT INTO users (username, password, role, status) VALUES ('admin', 'admin123', 'ADMIN', 'ACTIVE');

-- 插入测试用户 (用户名: user1, 密码: user123, 状态: 已激活)
INSERT INTO users (username, password, role, status) VALUES ('user1', 'user123', 'USER', 'ACTIVE');

-- 插入测试用户的收入类型
INSERT INTO income_types (user_id, type_name, description) VALUES 
(2, '工资收入', '每月工资'),
(2, '奖金收入', '年终奖、绩效奖等'),
(2, '兼职收入', '副业收入'),
(2, '投资收益', '理财、股票等收益');

-- 插入测试用户的支出类型
INSERT INTO expense_types (user_id, type_name, description) VALUES 
(2, '吃饭', '日常餐饮'),
(2, '日常用品', '生活必需品'),
(2, '小吃', '零食、饮料等'),
(2, '交通', '公交、地铁、打车等'),
(2, '娱乐', '电影、游戏等'),
(2, '房租', '每月房租');

-- 插入测试收入数据
INSERT INTO incomes (user_id, type_id, amount, income_date, description) VALUES 
(2, 1, 8000.00, '2026-06-01', '6月工资'),
(2, 1, 8000.00, '2026-05-01', '5月工资'),
(2, 2, 3000.00, '2026-05-15', '季度奖金'),
(2, 3, 1500.00, '2026-06-10', '兼职项目收入');

-- 插入测试支出数据
INSERT INTO expenses (user_id, type_id, amount, expense_date, description) VALUES 
(2, 1, 25.50, '2026-07-05', '午餐'),
(2, 1, 30.00, '2026-07-06', '晚餐'),
(2, 2, 85.00, '2026-07-03', '购买洗发水、牙膏'),
(2, 3, 15.00, '2026-07-05', '奶茶'),
(2, 4, 50.00, '2026-07-01', '本月交通卡充值'),
(2, 6, 2500.00, '2026-07-01', '7月房租'),
(2, 1, 28.00, '2026-06-30', '午餐'),
(2, 5, 80.00, '2026-06-25', '电影票');
