# 企业级项目需求文档

## 项目名称：通用后台管理系统（Admin System）

> 覆盖国内企业最常见的业务场景：用户管理、商品管理、订单管理、审批流程。

---

## 一、项目目标

做一个前后端分离的后台管理系统，包含登录鉴权、增删改查、分页查询、审批流程。

**为什么选这些业务？**
- 表关系完整：一对多、多对多、自关联都有
- 审批流是企业内部系统最高频的场景
- 面试必考，每家公司都在做

---

## 二、功能模块

### 模块1：用户管理
- 注册 / 登录（JWT 签发）
- 查看用户列表（分页）
- 修改用户信息
- 禁用 / 启用用户

### 模块2：商品管理
- 新增 / 编辑 / 删除商品
- 商品分类（树形结构）
- 查询商品列表（分页 + 按分类筛选）

### 模块3：订单管理
- 用户下单（一个订单可包含多个商品）
- 查看订单列表（按用户、按状态筛选）
- 订单状态流转：待付款 → 已付款 → 已发货 → 已完成

### 模块4：审批流程管理
- 用户在前端填写表单发起申请
- 管理员在后台列表查看所有申请，执行通过 / 打回操作
- 打回后用户可修改重新提交
- 完整保留每次审批操作记录

### 模块5：权限控制
- 区分角色：管理员 / 普通用户
- 部分接口只有管理员能访问

---

## 三、表结构设计

> 后端开发的地基，先设计好表再写代码。

### 表1：用户表 `sys_user`

```sql
CREATE TABLE sys_user (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    username    VARCHAR(50) NOT NULL UNIQUE,         -- 登录账号，不能重复
    password    VARCHAR(100) NOT NULL,               -- 加密后的密码（不存明文）
    nickname    VARCHAR(50),
    role        VARCHAR(20) DEFAULT 'user',          -- 角色：admin / user
    status      TINYINT DEFAULT 1,                   -- 1=正常 0=禁用
    created_at  DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
```

> **经典设计点**：status 用 0/1 而非字符串，查询更快；密码永远不存明文。

---

### 表2：商品分类表 `category`

```sql
CREATE TABLE category (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    name        VARCHAR(50) NOT NULL,
    parent_id   BIGINT DEFAULT 0,   -- 父分类ID，0表示顶级分类（自关联）
    sort_order  INT DEFAULT 0        -- 排序权重，越大越靠前
);
```

> **经典设计点**：`parent_id` 自关联，一张表实现无限层级分类，国内最常见的树形结构设计。

---

### 表3：商品表 `product`

```sql
CREATE TABLE product (
    id           BIGINT PRIMARY KEY AUTO_INCREMENT,
    category_id  BIGINT NOT NULL,
    name         VARCHAR(100) NOT NULL,
    price        DECIMAL(10, 2) NOT NULL,  -- 金额用 DECIMAL，不用 FLOAT（有精度丢失）
    stock        INT DEFAULT 0,
    description  TEXT,
    status       TINYINT DEFAULT 1,
    created_at   DATETIME DEFAULT CURRENT_TIMESTAMP
);
```

> **经典设计点**：金额字段必须用 `DECIMAL`，`FLOAT` 存钱会丢精度。

---

### 表4：订单表 `order_info`

```sql
CREATE TABLE order_info (
    id           BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_no     VARCHAR(32) NOT NULL UNIQUE,  -- 订单号，对外展示，不直接暴露主键
    user_id      BIGINT NOT NULL,
    total_amount DECIMAL(10, 2) NOT NULL,
    status       TINYINT DEFAULT 0,            -- 0待付款 1已付款 2已发货 3已完成
    created_at   DATETIME DEFAULT CURRENT_TIMESTAMP
);
```

> **经典设计点**：订单号单独设计，不对外暴露主键 id（防止被猜测订单量）。

---

### 表5：订单商品表 `order_item`（中间表）

```sql
CREATE TABLE order_item (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id    BIGINT NOT NULL,
    product_id  BIGINT NOT NULL,
    quantity    INT NOT NULL,
    unit_price  DECIMAL(10, 2) NOT NULL  -- 下单时的价格快照，不跟随商品价格变动
);
```

> **经典设计点**：`unit_price` 是价格快照——商品价格可能变，但历史订单金额不能变。

---

### 表6：审批申请表 `approval_apply`

```sql
CREATE TABLE approval_apply (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    apply_no    VARCHAR(32) NOT NULL UNIQUE,  -- 申请单号，对外展示用
    user_id     BIGINT NOT NULL,              -- 申请人
    title       VARCHAR(100) NOT NULL,        -- 申请标题
    content     TEXT NOT NULL,                -- 申请内容（表单正文）
    status      TINYINT DEFAULT 0,            -- 0=审批中 1=已通过 2=已打回
    created_at  DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
```

> **经典设计点**：只存当前状态，历史每次审批操作单独用日志表记录，不要把所有状态塞在一张表。

---

### 表7：审批日志表 `approval_log`

```sql
CREATE TABLE approval_log (
    id           BIGINT PRIMARY KEY AUTO_INCREMENT,
    apply_id     BIGINT NOT NULL,     -- 关联申请单
    operator_id  BIGINT NOT NULL,     -- 操作人（审批人的 user_id）
    action       VARCHAR(20) NOT NULL, -- SUBMIT / APPROVE / REJECT
    comment      VARCHAR(500),         -- 审批意见，打回时必填
    created_at   DATETIME DEFAULT CURRENT_TIMESTAMP
);
```

> **经典设计点**：日志表只追加、不修改，完整保留每次操作，支持展示"审批历史"。

---

## 四、表关系总结

```
sys_user ──(1对多)── order_info ──(1对多)── order_item ──(多对1)── product ──(多对1)── category

sys_user ──(1对多)── approval_apply ──(1对多)── approval_log
                                                      │
                                             operator_id 也关联 sys_user
```

---

## 五、接口清单（RESTful 风格）

### 认证

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/auth/register | 注册 |
| POST | /api/auth/login | 登录，返回 JWT |

### 用户管理（管理员）

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/users | 用户列表（分页） |
| PUT | /api/users/{id}/status | 禁用 / 启用 |

### 商品分类

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/categories | 分类树 |

### 商品管理

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/products | 商品列表（分页） |
| POST | /api/products | 新增商品 |
| PUT | /api/products/{id} | 编辑商品 |
| DELETE | /api/products/{id} | 删除商品 |

### 订单管理

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/orders | 下单 |
| GET | /api/orders | 订单列表（分页） |
| PUT | /api/orders/{id}/status | 更新订单状态 |

### 审批流程

| 角色 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 用户 | POST | /api/approvals | 发起申请 |
| 用户 | GET | /api/approvals/my | 我的申请列表（分页） |
| 用户 | GET | /api/approvals/{id}/logs | 查看审批历史记录 |
| 管理员 | GET | /api/approvals | 所有申请列表（分页+状态筛选） |
| 管理员 | PUT | /api/approvals/{id}/approve | 审批通过 |
| 管理员 | PUT | /api/approvals/{id}/reject | 打回（需填写原因） |

---

## 六、审批状态流转

```
用户提交
    ↓
  审批中(0)
    ↓         ↓
已通过(1)   已打回(2)
                ↓
           用户修改重新提交
                ↓
            审批中(0) → 循环
```

---

## 七、技术选型对应关系

| 需求 | 用什么 | 为什么 |
|------|--------|--------|
| 数据存储 | MySQL 8.0 | 主业务数据 |
| 登录状态 | JWT | 无状态，适合前后端分离 |
| 高频查询缓存 | Redis | 商品列表、分类树不用每次查库 |
| 接口权限 | Spring Security | 区分管理员 / 普通用户接口 |
| 部署 | Docker + Nginx | 容器化运行，Nginx 做反向代理 |

---

## 八、学习路径建议

```
第1步：把7张表建好，用 Navicat 验证能建成功
第2步：Spring Boot 跑通第一个接口 POST /api/auth/login
第3步：逐模块实现，每个模块跑通一个接口再继续
第4步：审批模块（状态流转是重点）
第5步：最后加 Redis 缓存和 Docker 部署
```
