<template>
  <AdminLayout>
    <div class="manage-page">
      <div class="toolbar">
        <el-button type="success" @click="openDialog()">新增资讯</el-button>
      </div>
      <el-table :data="tableData" border stripe v-loading="loading" style="width:100%;margin-top:15px">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="title" label="标题" />
        <el-table-column label="类型" width="80">
          <template #default="{ row }">
            <el-tag :type="row.type === 'notice' ? 'danger' : row.type === 'strategy' ? 'success' : ''" size="small">
              {{ row.type === 'notice' ? '公告' : row.type === 'strategy' ? '攻略' : '资讯' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">{{ row.status === 1 ? '发布' : '草稿' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160" />
        <el-table-column label="操作" width="160">
          <template #default="{ row }">
            <el-button size="small" @click="openDialog(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination v-if="total > 0" background layout="prev,pager,next" :total="total" :page-size="pageSize" v-model:current-page="currentPage" @current-change="fetchData" style="justify-content:center;margin-top:20px" />

      <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑资讯' : '新增资讯'" width="650px" top="5vh">
        <el-form :model="form" ref="formRef" label-width="80px">
          <el-form-item label="标题" prop="title">
            <el-input v-model="form.title" />
          </el-form-item>
          <el-form-item label="封面图片">
            <el-input v-model="form.coverImage" placeholder="图片URL" />
          </el-form-item>
          <el-row :gutter="16">
            <el-col :span="12">
              <el-form-item label="类型">
                <el-select v-model="form.type" style="width:100%">
                  <el-option label="公告" value="notice" />
                  <el-option label="攻略" value="strategy" />
                  <el-option label="资讯" value="news" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="发布状态">
                <el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="发布" inactive-text="草稿" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-form-item label="摘要">
            <el-input v-model="form.summary" type="textarea" :rows="2" />
          </el-form-item>
          <el-form-item label="内容">
            <el-input v-model="form.content" type="textarea" :rows="6" />
          </el-form-item>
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
import { getArticlePage, addArticle, updateArticle, deleteArticle } from '../api/admin'

const loading = ref(false)
const saving = ref(false)
const tableData = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = 10
const dialogVisible = ref(false)
const isEdit = ref(false)
const form = ref({})
const formRef = ref(null)

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getArticlePage({ pageNum: currentPage.value, pageSize })
    tableData.value = res.data.records || res.data || []
    total.value = res.data.total || 0
  } catch (e) {}
  loading.value = false
}

const openDialog = (row) => {
  isEdit.value = !!row
  form.value = row ? { ...row } : { title: '', coverImage: '', type: 'news', status: 1, summary: '', content: '' }
  dialogVisible.value = true
}

const handleSave = async () => {
  saving.value = true
  try {
    if (isEdit.value) {
      await updateArticle(form.value)
    } else {
      await addArticle(form.value)
    }
    ElMessage.success(isEdit.value ? '编辑成功' : '新增成功')
    dialogVisible.value = false
    fetchData()
  } catch (e) {}
  saving.value = false
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该资讯吗?', '提示', { type: 'warning' })
    await deleteArticle(row.id)
    ElMessage.success('删除成功')
    fetchData()
  } catch (e) {}
}

onMounted(() => fetchData())
</script>

<style scoped>
.toolbar { display: flex; align-items: center; }
</style>
