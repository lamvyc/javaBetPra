<template>
  <el-card>
    <template #header>
      <div style="display:flex;justify-content:space-between;align-items:center">
        <span>审批列表</span>
        <el-select v-model="filterStatus" placeholder="全部" clearable style="width:120px" @change="load(1)">
          <el-option label="审批中" :value="0" />
          <el-option label="已通过" :value="1" />
          <el-option label="已打回" :value="2" />
        </el-select>
      </div>
    </template>

    <el-table :data="list" stripe>
      <el-table-column prop="applyNo" label="申请单号" />
      <el-table-column prop="title" label="标题" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="statusType[row.status]">{{ statusLabel[row.status] }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="提交时间" />
      <el-table-column label="操作" width="180">
        <template #default="{ row }">
          <!-- 只有审批中的才显示操作按钮 -->
          <template v-if="row.status === 0">
            <el-button size="small" type="success" @click="approve(row.id)">通过</el-button>
            <el-button size="small" type="danger" @click="openReject(row.id)">打回</el-button>
          </template>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination style="margin-top:16px" layout="prev,pager,next"
      :total="total" :page-size="10" @current-change="load" />

    <!-- 打回原因弹窗 -->
    <el-dialog v-model="rejectVisible" title="打回原因" width="400px">
      <el-input v-model="rejectComment" type="textarea" placeholder="请填写打回原因（必填）" :rows="4" />
      <template #footer>
        <el-button @click="rejectVisible = false">取消</el-button>
        <el-button type="danger" @click="confirmReject">确认打回</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '../../request'

const list = ref([])
const total = ref(0)
const filterStatus = ref(null)
const rejectVisible = ref(false)
const rejectComment = ref('')
const rejectId = ref(null)

const statusLabel = { 0: '审批中', 1: '已通过', 2: '已打回' }
const statusType  = { 0: 'primary', 1: 'success', 2: 'danger' }

async function load(page = 1) {
  const params = { pageNum: page, pageSize: 10 }
  if (filterStatus.value !== null) params.status = filterStatus.value
  const res = await request.get('/api/approvals', { params })
  list.value = res.records
  total.value = res.total
}

async function approve(id) {
  await request.put(`/api/approvals/${id}/approve`)
  ElMessage.success('已通过')
  load()
}

function openReject(id) {
  rejectId.value = id
  rejectComment.value = ''
  rejectVisible.value = true
}

async function confirmReject() {
  await request.put(`/api/approvals/${rejectId.value}/reject`, { comment: rejectComment.value })
  ElMessage.success('已打回')
  rejectVisible.value = false
  load()
}

onMounted(() => load())
</script>
