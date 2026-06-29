# Admin Frontend

通用后台管理系统 · 前端

技术栈：Vue 3 + Vite + Element Plus + Axios + Vue Router

---

## 一、环境要求

| 工具 | 版本 | 说明 |
|------|------|------|
| Node.js | 18+ | 运行环境 |
| npm | 9+ | 包管理器 |

检查版本：
```bash
node -v
npm -v
```

---

## 二、安装配置

### 第1步：安装依赖

```bash
cd /Users/unravel/javaBetPra/frontend
npm install
```

### 第2步：确认后端地址

前端请求默认指向 `http://localhost:8080`（后端服务地址）。

如果后端端口不同，修改 `src/request.js`：
```js
const request = axios.create({
  baseURL: 'http://localhost:8080',  // 改成你的后端地址
})
```

---

## 三、启动项目

### 开发模式（热更新，改代码自动刷新）

```bash
npm run dev
```

启动成功后访问：`http://localhost:5173`

### 生产打包

```bash
npm run build
```

打包产物在 `dist/` 目录，部署到 Nginx 静态目录即可。

---

## 四、使用说明

### 登录账号

| 账号 | 密码 | 角色 |
|------|------|------|
| admin | admin123 | 管理员（可审批、管理用户） |
| test | 123456 | 普通用户 |

> admin 密码在后端 `init.sql` 里初始化，如果修改过请用新密码。

### 页面说明

| 路径 | 页面 | 权限 |
|------|------|------|
| /login | 登录页 | 无需登录 |
| /products | 商品管理 | 登录即可 |
| /orders | 订单管理 | 登录即可 |
| /approvals/create | 发起申请 | 登录即可 |
| /approvals/mine | 我的申请 | 登录即可 |
| /approvals/admin | 审批列表 | 管理员 |
| /users | 用户管理 | 管理员 |

---

## 五、项目结构

```
src/
├── main.js              # 入口：注册 Element Plus、Router
├── App.vue              # 根组件（只有 <router-view />）
├── router.js            # 路由表（含登录守卫）
├── request.js           # Axios 封装（自动带 token，统一处理 401）
└── views/
    ├── Login.vue         # 登录页
    ├── Layout.vue        # 主布局（侧边栏 + 顶栏 + 内容区）
    ├── UserList.vue      # 用户管理
    ├── ProductList.vue   # 商品管理（增删改查 + 分类筛选）
    ├── OrderList.vue     # 订单管理（状态流转）
    └── approval/
        ├── ApprovalCreate.vue  # 发起申请
        ├── ApprovalMine.vue    # 我的申请 + 审批记录
        └── ApprovalAdmin.vue   # 管理员审批列表（通过/打回）
```

---

## 六、常见问题

**Q: 登录后页面空白**
检查后端是否启动，控制台是否有跨域报错（CORS）。

**Q: 请求报 401**
token 过期，重新登录即可。

**Q: 端口 5173 被占用**
```bash
# 指定其他端口启动
npm run dev -- --port 3000
```

**Q: 跨域问题（本地开发）**
在 `vite.config.js` 加代理：
```js
server: {
  proxy: {
    '/api': 'http://localhost:8080'
  }
}
```
同时把 `request.js` 里的 `baseURL` 改为空字符串 `''`。
