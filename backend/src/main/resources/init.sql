-- 项目数据库初始化脚本
-- 执行前先创建数据库：CREATE DATABASE admin_db CHARACTER SET utf8mb4;

CREATE DATABASE IF NOT EXISTS admin_db CHARACTER SET utf8mb4;
USE admin_db;

-- 表1：用户表
CREATE TABLE sys_user (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    username    VARCHAR(50) NOT NULL UNIQUE,
    password    VARCHAR(100) NOT NULL,               -- 存 BCrypt 加密后的密码，不存明文
    nickname    VARCHAR(50),
    role        VARCHAR(20) DEFAULT 'user',          -- admin / user
    status      TINYINT DEFAULT 1,                   -- 1=正常 0=禁用
    created_at  DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 表2：商品分类表（自关联，parent_id=0 表示顶级分类）
CREATE TABLE category (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    name        VARCHAR(50) NOT NULL,
    parent_id   BIGINT DEFAULT 0,
    sort_order  INT DEFAULT 0
);

-- 表3：商品表
CREATE TABLE product (
    id           BIGINT PRIMARY KEY AUTO_INCREMENT,
    category_id  BIGINT NOT NULL,
    name         VARCHAR(100) NOT NULL,
    price        DECIMAL(10, 2) NOT NULL,
    stock        INT DEFAULT 0,
    description  TEXT,
    status       TINYINT DEFAULT 1,
    created_at   DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 表4：订单表
CREATE TABLE order_info (
    id           BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_no     VARCHAR(32) NOT NULL UNIQUE,
    user_id      BIGINT NOT NULL,
    total_amount DECIMAL(10, 2) NOT NULL,
    status       TINYINT DEFAULT 0,   -- 0待付款 1已付款 2已发货 3已完成
    created_at   DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 表5：订单商品中间表（记录每个订单买了哪些商品、数量、当时的价格）
CREATE TABLE order_item (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id    BIGINT NOT NULL,
    product_id  BIGINT NOT NULL,
    quantity    INT NOT NULL,
    unit_price  DECIMAL(10, 2) NOT NULL
);

-- 表6：审批申请表
CREATE TABLE approval_apply (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    apply_no    VARCHAR(32) NOT NULL UNIQUE,
    user_id     BIGINT NOT NULL,
    title       VARCHAR(100) NOT NULL,
    content     TEXT NOT NULL,
    status      TINYINT DEFAULT 0,   -- 0=审批中 1=已通过 2=已打回
    created_at  DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 表7：审批日志表（只追加，不修改，记录每次操作历史）
CREATE TABLE approval_log (
    id           BIGINT PRIMARY KEY AUTO_INCREMENT,
    apply_id     BIGINT NOT NULL,
    operator_id  BIGINT NOT NULL,
    action       VARCHAR(20) NOT NULL,   -- SUBMIT / APPROVE / REJECT
    comment      VARCHAR(500),
    created_at   DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 初始化一个管理员账号（密码是 admin123 的 BCrypt 加密结果）
INSERT INTO sys_user (username, password, nickname, role)
VALUES ('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5lK', '管理员', 'admin');
