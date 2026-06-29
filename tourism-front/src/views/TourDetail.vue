<template>
  <div class="page-container">
    <div v-if="detail" class="detail-layout">
      <!-- Left: Main Content -->
      <div class="detail-main">
        <!-- Image Gallery -->
        <div class="image-gallery" v-if="images.length > 0">
          <img :src="images[activeImgIdx]" alt="" class="main-image" />
          <div class="thumb-list" v-if="images.length > 1">
            <img v-for="(img, i) in images" :key="i" :src="img" class="thumb" :class="{ active: i === activeImgIdx }" @click="activeImgIdx = i" />
          </div>
        </div>

        <!-- Tabs: Description, Schedule, Notice -->
        <el-card class="detail-card">
          <el-tabs v-model="activeTab">
            <el-tab-pane label="线路详情" name="desc">
              <div v-html="formatContent(detail.description)" class="content-text"></div>
            </el-tab-pane>
            <el-tab-pane label="行程安排" name="schedule">
              <div v-html="formatContent(detail.schedule)" class="content-text"></div>
            </el-tab-pane>
            <el-tab-pane label="预订须知" name="notice">
              <div v-html="formatContent(detail.notice)" class="content-text"></div>
            </el-tab-pane>
          </el-tabs>
        </el-card>
      </div>

      <!-- Right Sidebar -->
      <div class="detail-sidebar">
        <el-card class="book-card">
          <h2 class="book-price">¥{{ detail.price }}</h2>
          <p class="book-original" v-if="detail.originalPrice">原价: ¥{{ detail.originalPrice }}</p>
          <el-divider />
          <div class="book-item">
            <span>出行日期</span>
            <el-date-picker v-model="travelDate" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" style="width:100%" />
          </div>
          <div class="book-item">
            <span>出行人数</span>
            <el-input-number v-model="peopleCount" :min="1" :max="50" style="width:100%" />
          </div>
          <el-divider />
          <div class="book-total">
            <span>合计: </span>
            <span class="total-price">¥{{ totalPrice }}</span>
          </div>
          <div class="book-actions">
            <el-button :type="isFavorited ? 'warning' : 'default'" @click="toggleFavorite" :icon="isFavorited ? 'StarFilled' : 'Star'">
              {{ isFavorited ? '已收藏' : '收藏' }}
            </el-button>
            <el-button type="primary" @click="bookNow">立即预订</el-button>
          </div>
        </el-card>
      </div>
    </div>

    <div v-else style="text-align:center;padding:100px 0;color:#999">加载中...</div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getRouteDetail } from '../api/route'
import { addFavorite, removeFavorite, checkFavorite } from '../api/favorite'

const currentRoute = useRoute()
const router = useRouter()
const detail = ref(null)
const images = ref([])
const activeImgIdx = ref(0)
const activeTab = ref('desc')
const travelDate = ref('')
const peopleCount = ref(1)
const isFavorited = ref(false)

const totalPrice = computed(() => (detail.value ? detail.value.price * peopleCount.value : 0))

const formatContent = (text) => {
  if (!text) return '<p style="color:#999">暂无内容</p>'
  return text.replace(/\n/g, '<br>')
}

const toggleFavorite = async () => {
  if (!localStorage.getItem('token')) {
    ElMessage.warning('请先登录')
    return
  }
  try {
    if (isFavorited.value) {
      await removeFavorite(detail.value.id)
      isFavorited.value = false
      ElMessage.success('已取消收藏')
    } else {
      await addFavorite(detail.value.id)
      isFavorited.value = true
      ElMessage.success('收藏成功')
    }
  } catch (e) {}
}

const bookNow = () => {
  if (!localStorage.getItem('token')) {
    ElMessage.warning('请先登录')
    return
  }
  if (!travelDate.value) {
    ElMessage.warning('请选择出行日期')
    return
  }
  router.push({
    path: '/order/confirm',
    query: {
      routeId: detail.value.id,
      travelDate: travelDate.value,
      peopleCount: peopleCount.value
    }
  })
}

onMounted(async () => {
  try {
    const res = await getRouteDetail(currentRoute.params.id)
    detail.value = res.data
    if (detail.value.images) {
      try {
        images.value = typeof detail.value.images === 'string' ? JSON.parse(detail.value.images) : detail.value.images
      } catch (e) {
        images.value = [detail.value.coverImage || 'https://picsum.photos/seed/photo-1506905925346-21bda4d32df4/800/500']
      }
    }
    if (images.value.length === 0 && detail.value.coverImage) {
      images.value = [detail.value.coverImage]
    }
    if (localStorage.getItem('token')) {
      try {
        const fRes = await checkFavorite(detail.value.id)
        isFavorited.value = fRes.data || false
      } catch (e) {}
    }
  } catch (e) {}
})
</script>

<style scoped>
.detail-layout { display: flex; gap: 20px; }
.detail-main { flex: 1; min-width: 0; }
.detail-sidebar { width: 340px; flex-shrink: 0; }
.image-gallery { margin-bottom: 20px; }
.main-image { width: 100%; height: 400px; object-fit: cover; border-radius: 8px; }
.thumb-list { display: flex; gap: 8px; margin-top: 10px; }
.thumb { width: 80px; height: 60px; object-fit: cover; border-radius: 4px; cursor: pointer; opacity: 0.6; border: 2px solid transparent; }
.thumb.active { opacity: 1; border-color: #409eff; }
.detail-card { margin-bottom: 20px; }
.content-text { line-height: 1.8; }
.book-card { position: sticky; top: 80px; }
.book-price { color: #f56c6c; font-size: 28px; margin: 0; }
.book-original { color: #999; text-decoration: line-through; font-size: 14px; margin: 5px 0 0; }
.book-item { margin-bottom: 12px; }
.book-item span { display: block; margin-bottom: 6px; color: #666; font-size: 14px; }
.book-total { font-size: 16px; margin-bottom: 15px; }
.total-price { color: #f56c6c; font-size: 22px; font-weight: bold; }
.book-actions { display: flex; gap: 10px; }
.book-actions .el-button { flex: 1; }
</style>
