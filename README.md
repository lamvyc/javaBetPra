# 后台管理系统 - 全栈学习项目

一个用于学习"表结构设计 → 接口开发 → 前端页面 → 前后端联调"完整流程的项目。

## 技术栈

| 层级 | 技术 |
|------|------|
| 后端语言 | Java 21 + Spring Boot 3.3.5 |
| 持久层 | MyBatis-Plus 3.5.7 + MySQL 8.0 |
| 缓存 | Redis（Spring Cache @Cacheable） |
| 认证 | Spring Security + JWT（无状态） |
| 构建工具 | Maven |
| 前端框架 | Vue 3 + Vite |
| UI 组件库 | Element Plus |
| HTTP 客户端 | Axios |

---

## 项目结构

```
javaBetPra/
├── backend/                    # 后端 Spring Boot 项目
│   ├── src/main/java/com/admin/backend/
│   │   ├── common/             # 通用类
│   │   │   ├── Result.java         # 统一响应格式 {code, data, message}
│   │   │   └── GlobalExceptionHandler.java  # 全局异常处理
│   │   ├── config/             # 配置类
│   │   │   ├── SecurityConfig.java  # Spring Security：权限规则、无状态 session
│   │   │   ├── JwtAuthFilter.java   # JWT 过滤器：每次请求解析 token
│   │   │   ├── CorsConfig.java      # 跨域配置（允许 localhost:5173）
│   │   │   └── MybatisPlusConfig.java  # 分页插件
│   │   ├── controller/         # 接口层：接收请求、调 service、返回结果
│   │   ├── service/            # 业务层：核心逻辑在这里
│   │   ├── mapper/             # 数据库操作层（MyBatis-Plus BaseMapper）
│   │   ├── entity/             # 数据库表对应的 Java 类
│   │   ├── dto/                # 请求参数封装（login/register）
│   │   └── util/               # 工具类（JwtUtil）
│   ├── src/main/resources/
│   │   ├── application.yml     # 数据库、Redis、JWT 配置
│   │   └── init.sql            # 建表 SQL + 初始数据
│   └── pom.xml                 # Maven 依赖
│
├── frontend/                   # 前端 Vue 3 项目
│   ├── src/
│   │   ├── views/              # 页面组件
│   │   │   ├── Login.vue
│   │   │   ├── Layout.vue          # 整体布局（侧边栏 + 顶部）
│   │   │   ├── product/            # 商品管理
│   │   │   ├── order/              # 订单管理
│   │   │   ├── user/               # 用户管理（admin）
│   │   │   └── approval/           # 审批管理
│   │   ├── router.js           # 路由配置 + 登录守卫
│   │   ├── request.js          # Axios 封装（自动带 token、统一处理 401）
│   │   └── main.js             # 入口文件
│   └── vite.config.js          # Vite 配置（含 /api 代理）
│
├── requirements-backend.md    # 后端需求文档（表结构、接口清单）
├── requirements-frontend.md   # 前端需求文档（页面、交互说明）
└── rule.md                    # 代码规范（面向初学者）
```

---

## 数据库表结构（7张表）

```
sys_user        用户表（登录账号、角色 admin/user、状态）
category        商品分类（支持父子分类）
product         商品表（关联分类、价格、库存）
order_info      订单主表（关联用户、总价、状态）
order_item      订单明细（关联订单+商品，记录下单时价格快照）
approval_apply  审批申请（标题、内容、状态：待审/通过/打回）
approval_log    审批日志（每次审批动作的历史记录）
```

---

## 核心设计思路

**认证流程**
```
登录 → 后端生成 JWT → 前端存 localStorage
→ 每次请求 Axios 自动带 Authorization: Bearer <token>
→ JwtAuthFilter 解析 token → 设置 SecurityContext
→ Controller 通过 SecurityContextHolder 取当前用户
```

**分层职责**
- `Controller`：只做参数接收和结果返回，不写业务逻辑
- `Service`：所有业务逻辑在这里，多步骤操作加 `@Transactional`
- `Mapper`：只管数据库操作，用 MyBatis-Plus 自动 CRUD

**缓存策略**
- 商品列表、分类列表加 `@Cacheable` → 第一次查库，之后走 Redis
- 新增/修改/删除时加 `@CacheEvict` → 自动清除缓存保证数据一致

---

## 快速启动

详细步骤见各子项目 README：

- 后端：[backend/README.md](./backend/README.md)
- 前端：[frontend/README.md](./frontend/README.md)

**最简启动顺序：**
1. 启动 MySQL，执行 `backend/src/main/resources/init.sql`
2. 启动 Redis（`redis-server`）
3. 启动后端：`cd backend && JAVA_HOME=$(/usr/libexec/java_home -v 21) mvn spring-boot:run`
4. 启动前端：`cd frontend && npm run dev`
5. 浏览器访问 `http://localhost:5173`，用 `admin / admin123` 登录
