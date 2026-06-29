<template>
  <el-card>
    <template #header>发起申请</template>
    <el-form :model="form" label-width="80px" style="max-width:600px">
      <el-form-item label="标题">
        <el-input v-model="form.title" />
      </el-form-item>
      <el-form-item label="申请内容">
        <el-input v-model="form.content" type="textarea" :rows="6" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="submit">提交申请</el-button>
      </el-form-item>
    </el-form>
  </el-card>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import request from '../../request'

const router = useRouter()
const form = ref({ title: '', content: '' })

async function submit() {
  await request.post('/api/approvals', form.value)
  ElMessage.success('申请提交成功')
  router.push('/approvals/mine')
}
</script>
