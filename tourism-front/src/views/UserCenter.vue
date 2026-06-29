<template>
  <div class="page-container">
    <el-card>
      <h2>个人中心</h2>
      <el-tabs v-model="activeTab">
        <!-- My Orders -->
        <el-tab-pane label="我的订单" name="orders">
          <div class="order-filters">
            <el-radio-group v-model="orderStatus" @change="fetchOrders">
              <el-radio-button value="">全部</el-radio-button>
              <el-radio-button value="pending">待支付</el-radio-button>
              <el-radio-button value="paid">已完成</el-radio-button>
              <el-radio-button value="cancelled">已取消</el-radio-button>
            </el-radio-group>
          </div>
          <el-table :data="orders" style="width:100%;margin-top:15px" v-loading="orderLoading">
            <el-table-column prop="orderNo" label="订单编号" width="160" />
            <el-table-column prop="routeTitle" label="线路名称" />
            <el-table-column prop="travelDate" label="出行日期" width="120" />
            <el-table-column prop="peopleCount" label="人数" width="60" />
            <el-table-column prop="totalPrice" label="金额" width="100">
              <template #default="{ row }">¥{{ row.totalPrice }}</template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="80">
              <template #default="{ row }">
                <el-tag :type="row.status === 'paid' ? 'success' : row.status === 'cancelled' ? 'info' : 'warning'" size="small">
                  {{ row.status === 'pending' ? '待支付' : row.status === 'paid' ? '已完成' : '已取消' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="下单时间" width="160" />
            <el-table-column label="操作" width="100">
              <template #default="{ row }">
                <el-button v-if="row.status === 'pending'" type="danger" size="small" @click="cancelOrder(row)">取消订单</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-pagination v-if="orderTotal > 0" background layout="prev,pager,next" :total="orderTotal" :page-size="10" v-model:current-page="orderPage" @current-change="fetchOrders" style="justify-content:center;margin-top:20px" />
        </el-tab-pane>

        <!-- My Favorites -->
        <el-tab-pane label="我的收藏" name="favorites">
          <el-row :gutter="20" v-loading="favLoading">
            <el-col :span="8" v-for="fav in favorites" :key="fav.id" style="margin-bottom:20px">
              <el-card shadow="hover" class="fav-card">
                <img :src="fav.coverImage || 'https://picsum.photos/seed/photo-1506905925346-21bda4d32df4/400/300'" alt="" class="fav-img" @click="$router.push(`/tour/${fav.routeId}`)" />
                <h4 @click="$router.push(`/tour/${fav.routeId}`)" style="cursor:pointer">{{ fav.title || '未知线路' }}</h4>
                <div class="fav-footer">
                  <span class="fav-price">¥{{ fav.price || 0 }}</span>
                  <el-button type="danger" size="small" @click="removeFav(fav)">取消收藏</el-button>
                </div>
              </el-card>
            </el-col>
          </el-row>
          <div v-if="favorites.length === 0 && !favLoading" style="text-align:center;padding:40px;color:#999">暂无收藏</div>
        </el-tab-pane>

        <!-- Profile -->
        <el-tab-pane label="个人信息" name="profile">
          <el-form :model="profile" label-width="80px" style="max-width:500px">
            <el-form-item label="昵称">
              <el-input v-model="profile.nickname" />
            </el-form-item>
            <el-form-item label="手机号">
              <el-input v-model="profile.phone" />
            </el-form-item>
            <el-form-item label="邮箱">
              <el-input v-model="profile.email" />
            </el-form-item>
            <el-form-item label="头像">
              <el-input v-model="profile.avatar" placeholder="头像URL" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="saveProfile" :loading="profileLoading">保存</el-button>
              <el-button @click="showPwdDialog = true">修改密码</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- Change Password Dialog -->
    <el-dialog v-model="showPwdDialog" title="修改密码" width="400px">
      <el-form :model="pwdForm" ref="pwdFormRef" label-width="80px">
        <el-form-item label="旧密码" prop="oldPassword">
          <el-input v-model="pwdForm.oldPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="pwdForm.newPassword" type="password" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showPwdDialog = false">取消</el-button>
        <el-button type="primary" @click="changePwd">确认修改</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMyOrders, cancelOrder as cancelOrderApi } from '../api/order'
import { getFavorites, removeFavorite } from '../api/favorite'
import { getUserInfo, updateUserInfo } from '../api/auth'

const activeTab = ref('orders')
// Orders
const orders = ref([])
const orderTotal = ref(0)
const orderPage = ref(1)
const orderStatus = ref('')
const orderLoading = ref(false)
// Favorites
const favorites = ref([])
const favLoading = ref(false)
// Profile
const profile = ref({ nickname: '', phone: '', email: '', avatar: '' })
const profileLoading = ref(false)
const showPwdDialog = ref(false)
const pwdForm = ref({ oldPassword: '', newPassword: '' })

const fetchOrders = async () => {
  orderLoading.value = true
  try {
    const params = { pageNum: orderPage.value, pageSize: 10 }
    if (orderStatus.value) params.status = orderStatus.value
    const res = await getMyOrders(params)
    orders.value = res.data.records || res.data || []
    orderTotal.value = res.data.total || 0
  } catch (e) {}
  orderLoading.value = false
}

const cancelOrder = async (row) => {
  try {
    await ElMessageBox.confirm('确定要取消该订单吗?', '提示', { type: 'warning' })
    await cancelOrderApi(row.id)
    ElMessage.success('订单已取消')
    fetchOrders()
  } catch (e) {}
}

const fetchFavs = async () => {
  favLoading.value = true
  try {
    const res = await getFavorites()
    favorites.value = res.data || []
  } catch (e) {}
  favLoading.value = false
}

const removeFav = async (fav) => {
  try {
    await removeFavorite(fav.routeId)
    ElMessage.success('已取消收藏')
    fetchFavs()
  } catch (e) {}
}

const saveProfile = async () => {
  profileLoading.value = true
  try {
    await updateUserInfo(profile.value)
    ElMessage.success('个人信息已更新')
  } catch (e) {}
  profileLoading.value = false
}

const changePwd = async () => {
  // Password change - depends on backend API
  ElMessage.info('密码修改功能开发中')
  showPwdDialog.value = false
}

onMounted(async () => {
  fetchOrders()
  fetchFavs()
  try {
    const res = await getUserInfo()
    const d = res.data
    profile.value = { nickname: d.nickname || '', phone: d.phone || '', email: d.email || '', avatar: d.avatar || '' }
  } catch (e) {}
})
</script>

<style scoped>
h2 { margin: 0 0 20px; }
.order-filters { margin-bottom: 10px; }
.fav-card { cursor: default; }
.fav-img { width: 100%; height: 180px; object-fit: cover; border-radius: 4px; cursor: pointer; }
.fav-card h4 { margin: 10px 0; font-size: 15px; }
.fav-footer { display: flex; justify-content: space-between; align-items: center; }
.fav-price { color: #f56c6c; font-size: 16px; font-weight: bold; }
</style>
