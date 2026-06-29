<template>
  <el-card>
    <template #header>用户管理</template>
    <el-table :data="users" stripe>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="username" label="用户名" />
      <el-table-column prop="nickname" label="昵称" />
      <el-table-column prop="role" label="角色" />
      <el-table-column label="状态">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">
            {{ row.status === 1 ? '正常' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="120">
        <template #default="{ row }">
          <el-button size="small" :type="row.status === 1 ? 'danger' : 'primary'"
            @click="toggleStatus(row)">
            {{ row.status === 1 ? '禁用' : '启用' }}
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination style="margin-top:16px" layout="prev,pager,next"
      :total="total" :page-size="pageSize" @current-change="loadUsers" />
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '../request'

const users = ref([])
const total = ref(0)
const pageSize = 10

async function loadUsers(page = 1) {
  const res = await request.get('/api/users', { params: { pageNum: page, pageSize } })
  users.value = res.records
  total.value = res.total
}

async function toggleStatus(row) {
  const newStatus = row.status === 1 ? 0 : 1
  await request.put(`/api/users/${row.id}/status`, { status: newStatus })
  row.status = newStatus
}

onMounted(() => loadUsers())
</script>
