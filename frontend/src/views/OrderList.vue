<template>
  <el-card>
    <template #header>订单管理</template>
    <el-radio-group v-model="filterStatus" style="margin-bottom:12px" @change="loadOrders(1)">
      <el-radio-button :value="null">全部</el-radio-button>
      <el-radio-button :value="0">待付款</el-radio-button>
      <el-radio-button :value="1">已付款</el-radio-button>
      <el-radio-button :value="2">已发货</el-radio-button>
      <el-radio-button :value="3">已完成</el-radio-button>
    </el-radio-group>

    <el-table :data="orders" stripe>
      <el-table-column prop="orderNo" label="订单号" />
      <el-table-column prop="totalAmount" label="金额" width="100" />
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="statusType[row.status]">{{ statusLabel[row.status] }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="下单时间" />
      <el-table-column label="操作" width="120">
        <template #default="{ row }">
          <!-- 根据当前状态显示下一步操作按钮 -->
          <el-button v-if="row.status < 3" size="small" type="primary"
            @click="nextStatus(row)">
            {{ nextLabel[row.status] }}
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination style="margin-top:16px" layout="prev,pager,next"
      :total="total" :page-size="pageSize" @current-change="loadOrders" />
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '../request'

const orders = ref([])
const total = ref(0)
const pageSize = 10
const filterStatus = ref(null)

const statusLabel = { 0: '待付款', 1: '已付款', 2: '已发货', 3: '已完成' }
const statusType  = { 0: 'warning', 1: 'primary', 2: '', 3: 'success' }
const nextLabel   = { 0: '确认付款', 1: '确认发货', 2: '确认收货' }

async function loadOrders(page = 1) {
  const params = { pageNum: page, pageSize }
  if (filterStatus.value !== null) params.status = filterStatus.value
  const res = await request.get('/api/orders', { params })
  orders.value = res.records
  total.value = res.total
}

async function nextStatus(row) {
  await request.put(`/api/orders/${row.id}/status`, { status: row.status + 1 })
  row.status++
}

onMounted(() => loadOrders())
</script>
