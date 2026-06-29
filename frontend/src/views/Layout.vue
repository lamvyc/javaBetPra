<template>
  <el-container style="height:100vh">
    <!-- 侧边栏 -->
    <el-aside width="200px" style="background:#001529">
      <div style="color:#fff;font-size:16px;padding:20px;font-weight:bold">Admin System</div>
      <el-menu router background-color="#001529" text-color="#ccc" active-text-color="#fff" :default-active="route.path">
        <el-menu-item index="/products">
          <el-icon><Goods /></el-icon>商品管理
        </el-menu-item>
        <el-menu-item index="/orders">
          <el-icon><List /></el-icon>订单管理
        </el-menu-item>
        <el-sub-menu index="approval">
          <template #title>
            <el-icon><Document /></el-icon>审批管理
          </template>
          <el-menu-item index="/approvals/create">发起申请</el-menu-item>
          <el-menu-item index="/approvals/mine">我的申请</el-menu-item>
          <!-- 管理员才显示 -->
          <el-menu-item v-if="isAdmin" index="/approvals/admin">审批列表</el-menu-item>
        </el-sub-menu>
        <el-menu-item v-if="isAdmin" index="/users">
          <el-icon><User /></el-icon>用户管理
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <!-- 顶部栏 -->
      <el-header style="background:#fff;display:flex;align-items:center;justify-content:flex-end;border-bottom:1px solid #eee">
        <span style="margin-right:12px">{{ username }}</span>
        <el-button type="danger" size="small" @click="logout">退出</el-button>
      </el-header>

      <!-- 内容区 -->
      <el-main style="background:#f0f2f5">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { jwtDecode } from 'jwt-decode'

const route = useRoute()
const router = useRouter()

// 从 token 解析用户名（jwt-decode 库，或直接解析 base64）
function parseToken() {
  try {
    const token = localStorage.getItem('token')
    if (!token) return {}
    // JWT 格式：header.payload.signature，取中间 payload 解码
    const payload = JSON.parse(atob(token.split('.')[1]))
    return payload
  } catch {
    return {}
  }
}

const username = computed(() => parseToken().sub || '用户')
// 简单用 username 判断是否管理员（实际项目应后端返回角色）
const isAdmin = computed(() => username.value === 'admin')

function logout() {
  localStorage.removeItem('token')
  router.push('/login')
}
</script>
