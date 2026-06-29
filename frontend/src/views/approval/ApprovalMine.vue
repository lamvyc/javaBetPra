<template>
  <el-card>
    <template #header>我的申请</template>
    <el-table :data="list" stripe>
      <el-table-column prop="applyNo" label="申请单号" />
      <el-table-column prop="title" label="标题" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="statusType[row.status]">{{ statusLabel[row.status] }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="提交时间" />
      <el-table-column label="操作" width="160">
        <template #default="{ row }">
          <el-button size="small" @click="showLogs(row.id)">审批记录</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination style="margin-top:16px" layout="prev,pager,next"
      :total="total" :page-size="10" @current-change="load" />

    <!-- 审批历史弹窗 -->
    <el-dialog v-model="logVisible" title="审批记录" width="480px">
      <el-timeline>
        <el-timeline-item v-for="log in logs" :key="log.id"
          :timestamp="log.createdAt" placement="top">
          <el-card>
            <strong>{{ actionLabel[log.action] }}</strong>
            <p v-if="log.comment" style="color:#f56c6c">打回原因：{{ log.comment }}</p>
          </el-card>
        </el-timeline-item>
      </el-timeline>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '../../request'

const list = ref([])
const total = ref(0)
const logVisible = ref(false)
const logs = ref([])

const statusLabel = { 0: '审批中', 1: '已通过', 2: '已打回' }
const statusType  = { 0: 'primary', 1: 'success', 2: 'danger' }
const actionLabel = { SUBMIT: '提交申请', APPROVE: '审批通过', REJECT: '已打回' }

async function load(page = 1) {
  const res = await request.get('/api/approvals/my', { params: { pageNum: page, pageSize: 10 } })
  list.value = res.records
  total.value = res.total
}

async function showLogs(id) {
  logs.value = await request.get(`/api/approvals/${id}/logs`)
  logVisible.value = true
}

onMounted(() => load())
</script>
