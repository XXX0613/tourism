<template>
  <AdminLayout>
    <div class="manage-page">
      <div class="toolbar">
        <el-input v-model="keyword" placeholder="搜索线路名称" clearable style="width:240px" @keyup.enter="fetchData" />
        <el-button type="primary" @click="search" style="margin-left:10px">搜索</el-button>
        <el-button type="success" @click="openDialog()">新增线路</el-button>
      </div>
      <el-table :data="tableData" border stripe v-loading="loading" style="width:100%;margin-top:15px">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column label="封面" width="100">
          <template #default="{ row }">
            <img :src="row.coverImage || 'https://images.unsplash.com/photo-1506905925346-21bda4d32df4?w=100'" style="width:80px;height:50px;object-fit:cover;border-radius:4px" />
          </template>
        </el-table-column>
        <el-table-column prop="title" label="标题" />
        <el-table-column prop="destination" label="目的地" width="100" />
        <el-table-column prop="price" label="价格" width="80">
          <template #default="{ row }">¥{{ row.price }}</template>
        </el-table-column>
        <el-table-column prop="days" label="天数" width="60" />
        <el-table-column prop="sales" label="销量" width="60" />
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">{{ row.status === 1 ? '上架' : '下架' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="240">
          <template #default="{ row }">
            <el-button size="small" @click="openDialog(row)">编辑</el-button>
            <el-button size="small" :type="row.status === 1 ? 'warning' : 'success'" @click="toggleStatus(row)">
              {{ row.status === 1 ? '下架' : '上架' }}
            </el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination v-if="total > 0" background layout="prev,pager,next" :total="total" :page-size="pageSize" v-model:current-page="currentPage" @current-change="fetchData" style="justify-content:center;margin-top:20px" />

      <!-- Add/Edit Dialog -->
      <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑线路' : '新增线路'" width="700px" top="5vh">
        <el-form :model="form" ref="formRef" label-width="90px">
          <el-row :gutter="16">
            <el-col :span="12">
              <el-form-item label="标题" prop="title">
                <el-input v-model="form.title" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="封面图片">
                <el-input v-model="form.coverImage" placeholder="图片URL" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="16">
            <el-col :span="12">
              <el-form-item label="分类">
                <el-select v-model="form.categoryId" placeholder="选择分类" style="width:100%">
                  <el-option v-for="cat in categories" :key="cat.id" :label="cat.name" :value="cat.id" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="6">
              <el-form-item label="价格">
                <el-input-number v-model="form.price" :min="0" style="width:100%" />
              </el-form-item>
            </el-col>
            <el-col :span="6">
              <el-form-item label="原价">
                <el-input-number v-model="form.originalPrice" :min="0" style="width:100%" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="16">
            <el-col :span="8">
              <el-form-item label="天数">
                <el-input-number v-model="form.days" :min="1" style="width:100%" />
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="目的地">
                <el-input v-model="form.destination" />
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="标签">
                <el-input v-model="form.tags" placeholder="逗号分隔" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-form-item label="线路详情">
            <el-input v-model="form.description" type="textarea" :rows="3" />
          </el-form-item>
          <el-form-item label="行程安排">
            <el-input v-model="form.schedule" type="textarea" :rows="3" />
          </el-form-item>
          <el-form-item label="预订须知">
            <el-input v-model="form.notice" type="textarea" :rows="3" />
          </el-form-item>
          <el-form-item label="图片列表">
            <el-input v-model="form.images" placeholder='JSON数组, 如: ["url1","url2"]' />
          </el-form-item>
          <el-row :gutter="16">
            <el-col :span="12">
              <el-form-item label="热门推荐">
                <el-switch v-model="form.isHot" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="首页推荐">
                <el-switch v-model="form.isRecommend" />
              </el-form-item>
            </el-col>
          </el-row>
        </el-form>
        <template #footer>
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSave" :loading="saving">保存</el-button>
        </template>
      </el-dialog>
    </div>
  </AdminLayout>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import AdminLayout from '../components/AdminLayout.vue'
import { getRouteAllPage, addRoute, updateRoute, toggleRouteStatus, deleteRoute } from '../api/admin'
import { getCategoryList } from '../api/admin'

const loading = ref(false)
const saving = ref(false)
const tableData = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = 10
const keyword = ref('')
const dialogVisible = ref(false)
const isEdit = ref(false)
const form = ref({})
const formRef = ref(null)
const categories = ref([])

const search = () => { currentPage.value = 1; fetchData() }

const fetchData = async () => {
  loading.value = true
  try {
    const params = { pageNum: currentPage.value, pageSize }
    if (keyword.value) params.keyword = keyword.value
    const res = await getRouteAllPage(params)
    tableData.value = res.data.records || res.data || []
    total.value = res.data.total || 0
  } catch (e) {}
  loading.value = false
}

const openDialog = (row) => {
  isEdit.value = !!row
  if (row) {
    form.value = { ...row, isHot: !!row.isHot, isRecommend: !!row.isRecommend }
  } else {
    form.value = { title: '', coverImage: '', categoryId: null, price: 0, originalPrice: 0, days: 1, destination: '', tags: '', description: '', schedule: '', notice: '', images: '', isHot: false, isRecommend: false, status: 1 }
  }
  dialogVisible.value = true
}

const handleSave = async () => {
  saving.value = true
  try {
    if (isEdit.value) {
      await updateRoute(form.value)
    } else {
      await addRoute(form.value)
    }
    ElMessage.success(isEdit.value ? '编辑成功' : '新增成功')
    dialogVisible.value = false
    fetchData()
  } catch (e) {}
  saving.value = false
}

const toggleStatus = async (row) => {
  try {
    await toggleRouteStatus(row.id)
    ElMessage.success('状态已更新')
    fetchData()
  } catch (e) {}
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该线路吗?', '提示', { type: 'warning' })
    await deleteRoute(row.id)
    ElMessage.success('删除成功')
    fetchData()
  } catch (e) {}
}

onMounted(async () => {
  try { const res = await getCategoryList(); categories.value = res.data || [] } catch (e) {}
  fetchData()
})
</script>

<style scoped>
.manage-page {  }
.toolbar { display: flex; align-items: center; }
</style>
