import { createRouter, createWebHistory } from 'vue-router'
import Login from './views/Login.vue'
import Layout from './views/Layout.vue'
import UserList from './views/UserList.vue'
import ProductList from './views/ProductList.vue'
import OrderList from './views/OrderList.vue'
import ApprovalCreate from './views/approval/ApprovalCreate.vue'
import ApprovalMine from './views/approval/ApprovalMine.vue'
import ApprovalAdmin from './views/approval/ApprovalAdmin.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/login', component: Login },
    {
      path: '/',
      component: Layout,
      // 进入 / 下任何路由前检查是否已登录
      beforeEnter: (to, from, next) => {
        if (!localStorage.getItem('token')) {
          next('/login')
        } else {
          next()
        }
      },
      children: [
        { path: '', redirect: '/products' },
        { path: 'users', component: UserList },
        { path: 'products', component: ProductList },
        { path: 'orders', component: OrderList },
        { path: 'approvals/create', component: ApprovalCreate },
        { path: 'approvals/mine', component: ApprovalMine },
        { path: 'approvals/admin', component: ApprovalAdmin },
      ]
    }
  ]
})

export default router
