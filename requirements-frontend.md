# 前端需求文档

## 项目名称：通用后台管理系统 · 前端

> 技术栈：Vue 3 + Vite + Element Plus + Axios

---

## 一、整体结构

```
登录页
└── 后台主布局（侧边栏 + 顶部栏 + 内容区）
    ├── 用户管理
    ├── 商品分类
    ├── 商品管理
    ├── 订单管理
    └── 审批管理
        ├── 我的申请（普通用户）
        └── 审批列表（管理员）
```

---

## 二、页面清单

### 页面1：登录页 `/login`

**功能：**
- 用户名 + 密码表单
- 点击登录，调用 `POST /api/auth/login`
- 登录成功后把 JWT token 存到 `localStorage`，跳转到首页

**关键点：**
- token 存好后，后续每个请求都要带上 `Authorization: Bearer <token>`（在 Axios 拦截器里统一处理，不用每个请求单独写）

---

### 页面2：用户管理 `/users`（仅管理员可见）

**功能：**
- 表格展示用户列表，支持分页
- 每行操作列：启用 / 禁用按钮
- 状态用 Tag 区分颜色：正常=绿色，禁用=灰色

---

### 页面3：商品分类 `/categories`

**功能：**
- 树形表格展示分类（Element Plus 的 `el-tree` 组件）
- 新增 / 编辑 / 删除分类
- 新增时可选择父分类（下拉树选择器）

---

### 页面4：商品管理 `/products`

**功能：**
- 顶部搜索栏：按分类筛选 + 关键词搜索
- 表格展示商品列表，支持分页
- 新增 / 编辑：弹窗表单（商品名、分类、价格、库存、描述）
- 删除：二次确认弹窗

---

### 页面5：订单管理 `/orders`

**功能：**
- 顶部筛选：按订单状态筛选（全部 / 待付款 / 已付款 / 已发货 / 已完成）
- 表格展示订单列表，支持分页
- 点击订单行展开：显示订单包含的商品明细
- 操作列：更新订单状态按钮（按当前状态决定下一步操作）

**状态对应按钮：**

| 当前状态 | 显示按钮 |
|------|------|
| 待付款 | 确认付款 |
| 已付款 | 确认发货 |
| 已发货 | 确认收货 |
| 已完成 | 无操作 |

---

### 页面6：发起申请 `/approvals/create`（普通用户）

**功能：**
- 表单：申请标题 + 申请内容（富文本或普通 textarea）
- 提交按钮，调用 `POST /api/approvals`
- 提交成功跳转到「我的申请」列表

---

### 页面7：我的申请 `/approvals/my`（普通用户）

**功能：**
- 表格展示本人的申请列表，支持分页
- 状态用 Tag 区分：审批中=蓝色，已通过=绿色，已打回=红色
- 操作列：
  - 「查看记录」→ 弹窗展示审批历史
  - 「重新提交」→ 仅在「已打回」状态下显示，跳转编辑页

---

### 页面8：审批列表 `/approvals`（仅管理员）

**功能：**
- 顶部筛选：按状态筛选（全部 / 审批中 / 已通过 / 已打回）
- 表格展示所有申请，支持分页
- 操作列（仅状态=审批中时显示）：
  - 「通过」按钮 → 直接通过
  - 「打回」按钮 → 弹窗填写打回原因，确认后提交

---

## 三、公共能力

### Axios 请求拦截器
```
每次请求自动带上 token：
请求头加 Authorization: Bearer <localStorage里的token>

响应拦截：
- 401 → 清除 token，跳转登录页（token 过期或未登录）
- 其他错误 → 弹出错误提示
```

> **为什么要拦截器**：避免每个接口都手动写 token，统一在一个地方处理。

### 路由权限控制
```
路由跳转前检查：
- 没有 token → 跳转登录页
- 有 token 但角色不是 admin → 访问管理员页面时跳转 403
```

---

## 四、页面与接口对应关系

| 页面 | 调用接口 |
|------|------|
| 登录 | POST /api/auth/login |
| 用户管理 | GET /api/users，PUT /api/users/{id}/status |
| 商品分类 | GET /api/categories |
| 商品管理 | GET /api/products，POST，PUT，DELETE |
| 订单管理 | GET /api/orders，PUT /api/orders/{id}/status |
| 发起申请 | POST /api/approvals |
| 我的申请 | GET /api/approvals/my，GET /api/approvals/{id}/logs |
| 审批列表 | GET /api/approvals，PUT approve/reject |

---

## 五、学习路径建议

```
第1步：用 Vite 创建项目（npm create vite@latest），安装 Vue Router、Element Plus、Axios
第2步：搭框架，跑通登录页 + token 存储 + 路由跳转
第3步：实现 Axios 拦截器（一次写好，后面全部受益）
第4步：按模块逐个实现，先做商品管理（最简单的增删改查）
第5步：最后做审批模块（状态判断最复杂）
```

---

## 六、Vite 说明

> **Vite 是什么**：前端构建工具，替代老一代的 Webpack。开发时启动极快（秒级），因为它不像 Webpack 那样一次打包所有文件，而是按需加载。

**创建项目命令：**
```bash
npm create vite@latest my-admin -- --template vue
cd my-admin
npm install
npm run dev   # 启动开发服务器，默认 http://localhost:5173
```

**安装依赖：**
```bash
npm install vue-router axios element-plus
```

**Vite 的开发 vs 生产：**

| 命令 | 作用 |
|------|------|
| `npm run dev` | 启动开发服务器，热更新，改代码自动刷新 |
| `npm run build` | 打包成静态文件，放到服务器上部署 |
| `npm run preview` | 预览打包结果（上线前本地验证用） |
