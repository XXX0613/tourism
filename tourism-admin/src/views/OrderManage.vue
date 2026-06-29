<template>
  <AdminLayout>
    <div class="manage-page">
      <div class="toolbar">
        <el-input v-model="searchOrderNo" placeholder="搜索订单编号" clearable style="width:220px" @keyup.enter="search" />
        <el-select v-model="searchStatus" placeholder="订单状态" clearable style="width:140px;margin-left:10px">
          <el-option label="待支付" value="pending" />
          <el-option label="已完成" value="paid" />
          <el-option label="已取消" value="cancelled" />
        </el-select>
        <el-button type="primary" @click="search" style="margin-left:10px">搜索</el-button>
      </div>
      <el-table :data="tableData" border stripe v-loading="loading" style="width:100%;margin-top:15px">
        <el-table-column prop="orderNo" label="订单编号" width="160" />
        <el-table-column prop="routeTitle" label="线路名称" />
        <el-table-column prop="contactName" label="联系人" width="90" />
        <el-table-column prop="contactPhone" label="联系电话" width="120" />
        <el-table-column prop="travelDate" label="出行日期" width="110" />
        <el-table-column prop="peopleCount" label="人数" width="60" />
        <el-table-column prop="totalPrice" label="金额" width="80">
          <template #default="{ row }">¥{{ row.totalPrice }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 'paid' ? 'success' : row.status === 'cancelled' ? 'info' : 'warning'" size="small">
              {{ row.status === 'pending' ? '待支付' : row.status === 'paid' ? '已完成' : '已取消' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="下单时间" width="160" />
        <el-table-column label="操作" width="160">
          <template #default="{ row }">
            <el-dropdown @command="(cmd) => handleStatus(row, cmd)" v-if="row.status !== 'cancelled'">
              <el-button size="small">更新状态<el-icon><ArrowDown /></el-icon></el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item v-if="row.status === 'pending'" command="paid">标记已支付</el-dropdown-item>
                  <el-dropdown-item v-if="row.status === 'paid'" command="completed">标记已完成</el-dropdown-item>
                  <el-dropdown-item command="cancelled">取消订单</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
            <span v-else>-</span>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination v-if="total > 0" background layout="prev,pager,next" :total="total" :page-size="pageSize" v-model:current-page="currentPage" @current-change="fetchData" style="justify-content:center;margin-top:20px" />
    </div>
  </AdminLayout>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowDown } from '@element-plus/icons-vue'
import AdminLayout from '../components/AdminLayout.vue'
import { getAllOrders, updateOrderStatus } from '../api/admin'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = 10
const searchOrderNo = ref('')
const searchStatus = ref('')

const search = () => { currentPage.value = 1; fetchData() }

const fetchData = async () => {
  loading.value = true
  try {
    const params = { pageNum: currentPage.value, pageSize }
    if (searchOrderNo.value) params.orderNo = searchOrderNo.value
    if (searchStatus.value) params.status = searchStatus.value
    const res = await getAllOrders(params)
    tableData.value = res.data.records || res.data || []
    total.value = res.data.total || 0
  } catch (e) {}
  loading.value = false
}

const handleStatus = async (row, status) => {
  try {
    await updateOrderStatus({ id: row.id, status })
    ElMessage.success('状态更新成功')
    fetchData()
  } catch (e) {}
}

onMounted(() => fetchData())
</script>

<style scoped>
.toolbar { display: flex; align-items: center; }
</style>
