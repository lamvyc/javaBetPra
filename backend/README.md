# Admin Backend

通用后台管理系统 · 后端

技术栈：Java 21 + Spring Boot 3.3.5 + MyBatis-Plus 3.5.7 + MySQL 8.0 + Redis + JWT + Spring Security

---

## 一、环境要求

| 工具 | 版本 | 说明 |
|------|------|------|
| Java | 21 (Temurin) | 必须是 21，不能用 25 |
| Maven | 3.9+ | 项目构建工具 |
| MySQL | 8.0 | 主数据库 |
| Redis | 任意版本 | 缓存（可选，不启动也能跑） |

---

## 二、安装配置

### 第1步：确认 Java 21 生效

```bash
# 查看当前 Java 版本
java -version

# 如果不是 21，切换到 21
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
```

永久生效（加到 ~/.zshrc）：
```bash
echo 'export JAVA_HOME=$(/usr/libexec/java_home -v 21)' >> ~/.zshrc
source ~/.zshrc
```

### 第2步：创建数据库和表

```bash
mysql -u root -p < src/main/resources/init.sql
```

输入 MySQL 密码后自动建好数据库和 7 张表。

### 第3步：修改数据库配置

编辑 `src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    password: 你的MySQL密码  # 改这里
```

---

## 三、启动项目

```bash
# 每次启动前确保 JAVA_HOME 指向 21
export JAVA_HOME=$(/usr/libexec/java_home -v 21)

# 启动（首次会下载依赖，需要等待）
JAVA_HOME=$(/usr/libexec/java_home -v 21) mvn clean spring-boot:run
```

看到这行说明启动成功：
```
Started BackendApplication in x.xxx seconds
```

服务地址：`http://localhost:8080`

---

## 四、接口测试（Postman）

> **使用说明**：除注册/登录外，所有接口都需要在 Headers 里加 `Authorization: Bearer <token>`。
> 建议在 Postman 里设置一个 Collection Variable `token`，登录后自动填充。

---

### 认证模块

**注册**
```
POST http://localhost:8080/api/auth/register
Body (raw JSON):
{
  "username": "test",
  "password": "123456",
  "nickname": "测试用户"
}
```

**登录 → 复制返回的 token**
```
POST http://localhost:8080/api/auth/login
Body (raw JSON):
{
  "username": "test",
  "password": "123456"
}
返回: { "token": "eyJhbGci...", "message": "登录成功" }
```

后续所有接口 Headers 加：
```
Authorization: Bearer eyJhbGci...（你的token）
```

---

### 用户管理（需要 admin 角色）

**用户列表**
```
GET http://localhost:8080/api/users?pageNum=1&pageSize=10
Headers: Authorization: Bearer <token>
```

**禁用/启用用户**
```
PUT http://localhost:8080/api/users/1/status
Body: { "status": 0 }    // 0=禁用 1=启用
```

---

### 商品分类

**查询分类列表**
```
GET http://localhost:8080/api/categories
Headers: Authorization: Bearer <token>
```

---

### 商品管理

**商品列表（支持分页和按分类筛选）**
```
GET http://localhost:8080/api/products?pageNum=1&pageSize=10&categoryId=1
```

**新增商品**
```
POST http://localhost:8080/api/products
Body:
{
  "categoryId": 1,
  "name": "iPhone 16",
  "price": 7999.00,
  "stock": 100,
  "description": "苹果手机"
}
```

**编辑商品**
```
PUT http://localhost:8080/api/products/1
Body: { "name": "iPhone 16 Pro", "price": 9999.00, "stock": 50 }
```

**删除商品**
```
DELETE http://localhost:8080/api/products/1
```

---

### 订单管理

**下单**
```
POST http://localhost:8080/api/orders
Body:
{
  "items": [
    { "productId": 1, "quantity": 2 }
  ]
}
```

**订单列表（可按状态筛选）**
```
GET http://localhost:8080/api/orders?pageNum=1&pageSize=10&status=0
// status: 0待付款 1已付款 2已发货 3已完成，不传则查全部
```

**更新订单状态**
```
PUT http://localhost:8080/api/orders/1/status
Body: { "status": 1 }
```

---

### 审批流程

**发起申请（普通用户）**
```
POST http://localhost:8080/api/approvals
Body:
{
  "title": "申请采购设备",
  "content": "需要购买10台MacBook用于开发团队"
}
```

**我的申请列表**
```
GET http://localhost:8080/api/approvals/my?pageNum=1&pageSize=10
```

**查看审批历史**
```
GET http://localhost:8080/api/approvals/1/logs
```

**所有申请列表（管理员）**
```
GET http://localhost:8080/api/approvals?pageNum=1&pageSize=10&status=0
// status: 0审批中 1已通过 2已打回
```

**审批通过（管理员）**
```
PUT http://localhost:8080/api/approvals/1/approve
```

**打回（管理员）**
```
PUT http://localhost:8080/api/approvals/1/reject
Body: { "comment": "材料不齐，请补充" }
```

---

## 五、开发调试说明

### 查看 SQL 日志

`application.yml` 已开启 SQL 打印，启动后终端会输出每次查询的 SQL：
```
==>  Preparing: SELECT * FROM product WHERE category_id = ?
==>  Parameters: 1(Long)
<==  Total: 3
```

这是调试数据库问题最直接的方式。

### 热重载（改代码不用重启）

在 `pom.xml` 加入 devtools 依赖：
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-devtools</artifactId>
    <scope>runtime</scope>
    <optional>true</optional>
</dependency>
```

改代码后 `Ctrl+F9`（IDEA Build）即可自动重载，不需要重启服务。

### 常用调试技巧

**在 Service 里加日志输出：**
```java
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

private static final Logger log = LoggerFactory.getLogger(AuthService.class);

// 在方法里：
log.info("用户登录: {}", dto.getUsername());
log.error("登录失败: {}", e.getMessage());
```

**接口报错排查步骤：**
```
1. 看 HTTP 状态码：401=没token，403=权限不够，500=代码报错
2. 看终端日志：找 ERROR 行，通常有具体报错信息
3. 看 SQL 日志：确认查询参数是否正确
4. 在 Service 方法入口加 log.info 打印入参
```

**端口被占用（启动报 Address already in use）：**
```bash
lsof -ti:8080 | xargs kill -9
```

---

## 六、代码结构阅读指南

```
src/main/java/com/admin/backend/
├── BackendApplication.java      ← 启动入口
├── config/
│   ├── SecurityConfig.java      ← 权限配置（哪些接口要登录/要管理员）
│   ├── JwtAuthFilter.java       ← 每次请求验证 token
│   └── MybatisPlusConfig.java   ← 分页插件配置
├── controller/                  ← 接口层（接收请求，调 Service）
│   ├── AuthController.java
│   ├── UserController.java
│   ├── CategoryController.java
│   ├── ProductController.java
│   ├── OrderController.java
│   └── ApprovalController.java
├── service/                     ← 业务逻辑层
│   ├── AuthService.java
│   ├── UserService.java
│   ├── CategoryService.java
│   ├── ProductService.java
│   ├── OrderService.java
│   └── ApprovalService.java
├── mapper/                      ← 数据库操作层（继承 BaseMapper 自动有增删改查）
├── entity/                      ← 数据库表对应的 Java 类
├── dto/                         ← 接口接收前端参数的类
└── util/
    └── JwtUtil.java             ← JWT 工具类
```

**读代码的顺序：**
```
1. entity/      → 理解有哪些数据（表结构）
2. controller/  → 理解有哪些接口（入口）
3. service/     → 理解每个接口的业务逻辑
4. mapper/      → 理解怎么查数据库
5. config/      → 理解安全和权限配置
```

**三层架构一句话总结：**
```
请求 → Controller（接参数）→ Service（处理逻辑）→ Mapper（查数据库）→ 返回结果
```

---

## 七、常见问题

**Q: 端口 8080 被占用**
```bash
lsof -ti:8080 | xargs kill -9
```

**Q: 403 Forbidden**
请求的接口需要管理员权限。用 `admin` 账号登录拿 token 再请求。

**Q: Redis 连接失败导致启动报错**
用 Docker 启动 Redis：
```bash
docker run -d -p 6379:6379 redis
```

**Q: 每次都要 export JAVA_HOME**
加到 `~/.zshrc` 永久生效：
```bash
echo 'export JAVA_HOME=$(/usr/libexec/java_home -v 21)' >> ~/.zshrc && source ~/.zshrc
```