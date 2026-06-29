<template>
  <el-card>
    <template #header>
      <div style="display:flex;justify-content:space-between;align-items:center">
        <span>商品管理</span>
        <el-button type="primary" @click="openDialog()">新增商品</el-button>
      </div>
    </template>

    <!-- 筛选栏 -->
    <el-select v-model="filterCategory" placeholder="全部分类" clearable style="width:160px;margin-bottom:12px" @change="loadProducts(1)">
      <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
    </el-select>

    <el-table :data="products" stripe>
      <el-table-column prop="name" label="商品名" />
      <el-table-column prop="price" label="价格" width="100" />
      <el-table-column prop="stock" label="库存" width="80" />
      <el-table-column label="操作" width="150">
        <template #default="{ row }">
          <el-button size="small" @click="openDialog(row)">编辑</el-button>
          <el-popconfirm title="确认删除？" @confirm="deleteProduct(row.id)">
            <template #reference>
              <el-button size="small" type="danger">删除</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination style="margin-top:16px" layout="prev,pager,next"
      :total="total" :page-size="pageSize" @current-change="loadProducts" />

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="editId ? '编辑商品' : '新增商品'" width="480px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="分类">
          <el-select v-model="form.categoryId" placeholder="选择分类">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="商品名"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="价格"><el-input-number v-model="form.price" :precision="2" /></el-form-item>
        <el-form-item label="库存"><el-input-number v-model="form.stock" /></el-form-item>
        <el-form-item label="描述"><el-input v-model="form.description" type="textarea" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveProduct">保存</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '../request'

const products = ref([])
const categories = ref([])
const total = ref(0)
const pageSize = 10
const filterCategory = ref(null)
const dialogVisible = ref(false)
const editId = ref(null)
const form = ref({ categoryId: null, name: '', price: 0, stock: 0, description: '' })

async function loadProducts(page = 1) {
  const params = { pageNum: page, pageSize }
  if (filterCategory.value) params.categoryId = filterCategory.value
  const res = await request.get('/api/products', { params })
  products.value = res.records
  total.value = res.total
}

async function loadCategories() {
  categories.value = await request.get('/api/categories')
}

function openDialog(row = null) {
  editId.value = row?.id || null
  form.value = row ? { ...row } : { categoryId: null, name: '', price: 0, stock: 0, description: '' }
  dialogVisible.value = true
}

async function saveProduct() {
  if (editId.value) {
    await request.put(`/api/products/${editId.value}`, form.value)
  } else {
    await request.post('/api/products', form.value)
  }
  dialogVisible.value = false
  loadProducts()
}

async function deleteProduct(id) {
  await request.delete(`/api/products/${id}`)
  loadProducts()
}

onMounted(() => { loadProducts(); loadCategories() })
</script>
