<template>
  <div class="page-container">
    <el-card class="confirm-card">
      <h2>订单确认</h2>
      <div v-if="routeInfo" class="confirm-layout">
        <!-- Route Info -->
        <div class="confirm-section">
          <h4>线路信息</h4>
          <div class="route-info-box">
            <img :src="routeInfo.coverImage || 'https://picsum.photos/seed/photo-1506905925346-21bda4d32df4/400/300'" alt="" class="route-thumb" />
            <div class="route-text">
              <h3>{{ routeInfo.title }}</h3>
              <p>{{ routeInfo.destination }} | {{ routeInfo.days }}天</p>
              <p class="route-unit-price">单价: ¥{{ routeInfo.price }}/人</p>
            </div>
          </div>
        </div>

        <!-- Order Form -->
        <div class="confirm-section">
          <h4>订单信息</h4>
          <el-form :model="orderForm" :rules="rules" ref="formRef" label-width="100px">
            <el-form-item label="出行日期" prop="travelDate">
              <el-date-picker v-model="orderForm.travelDate" type="date" placeholder="选择出行日期" value-format="YYYY-MM-DD" style="width:300px" />
            </el-form-item>
            <el-form-item label="出行人数">
              <el-input-number v-model="orderForm.peopleCount" :min="1" :max="50" @change="calcTotal" />
            </el-form-item>
            <el-form-item label="联系人" prop="contactName">
              <el-input v-model="orderForm.contactName" placeholder="请输入联系人姓名" style="width:300px" />
            </el-form-item>
            <el-form-item label="联系电话" prop="contactPhone">
              <el-input v-model="orderForm.contactPhone" placeholder="请输入联系电话" style="width:300px" />
            </el-form-item>
          </el-form>
        </div>

        <!-- Total & Submit -->
        <div class="confirm-total">
          <span>应付金额: </span>
          <span class="total-amount">¥{{ totalAmount }}</span>
          <el-button type="primary" size="large" @click="submitOrder" :loading="submitting" style="margin-left:20px">提交订单</el-button>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getRouteDetail } from '../api/route'
import { createOrder } from '../api/order'

const currentRoute = useRoute()
const router = useRouter()
const routeInfo = ref(null)
const submitting = ref(false)
const formRef = ref(null)

const orderForm = reactive({
  travelDate: currentRoute.query.travelDate || '',
  peopleCount: Number(currentRoute.query.peopleCount) || 1,
  contactName: '',
  contactPhone: ''
})

const rules = {
  travelDate: [{ required: true, message: '请选择出行日期', trigger: 'change' }],
  contactName: [{ required: true, message: '请输入联系人姓名', trigger: 'blur' }],
  contactPhone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ]
}

const totalAmount = ref(0)
const calcTotal = () => {
  if (routeInfo.value) {
    totalAmount.value = routeInfo.value.price * orderForm.peopleCount
  }
}

const submitOrder = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    submitting.value = true
    try {
      const res = await createOrder({
        routeId: Number(currentRoute.query.routeId),
        travelDate: orderForm.travelDate,
        peopleCount: orderForm.peopleCount,
        contactName: orderForm.contactName,
        contactPhone: orderForm.contactPhone
      })
      ElMessage.success(`订单提交成功！订单号: ${res.data.orderNo || res.data}`)
      router.push('/user')
    } catch (e) {}
    submitting.value = false
  })
}

onMounted(async () => {
  try {
    const res = await getRouteDetail(currentRoute.query.routeId)
    routeInfo.value = res.data
    calcTotal()
  } catch (e) {}
})
</script>

<style scoped>
.confirm-card { max-width: 800px; }
.confirm-card h2 { margin: 0 0 20px; }
.confirm-section { margin-bottom: 24px; }
.confirm-section h4 { margin: 0 0 12px; font-size: 15px; padding-left: 10px; border-left: 3px solid #409eff; }
.route-info-box { display: flex; gap: 16px; padding: 12px; background: #f9fafc; border-radius: 6px; }
.route-thumb { width: 180px; height: 120px; object-fit: cover; border-radius: 4px; }
.route-text h3 { margin: 0 0 6px; font-size: 16px; }
.route-text p { color: #666; margin: 0 0 4px; font-size: 14px; }
.route-unit-price { color: #f56c6c; font-weight: bold; }
.confirm-total { text-align: right; padding-top: 20px; border-top: 1px solid #eee; font-size: 16px; }
.total-amount { color: #f56c6c; font-size: 24px; font-weight: bold; }
</style>
