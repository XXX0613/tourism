<template>
  <div class="page-container">
    <div class="tour-list-layout">
      <!-- Sidebar -->
      <div class="sidebar">
        <el-card>
          <h4>线路分类</h4>
          <el-radio-group v-model="filters.categoryId" class="category-group" @change="fetchRoutes">
            <el-radio :value="null">全部</el-radio>
            <el-radio v-for="cat in categories" :key="cat.id" :value="cat.id">{{ cat.name }}</el-radio>
          </el-radio-group>
          <el-divider />
          <h4>价格范围</h4>
          <el-radio-group v-model="filters.priceRange" class="category-group" @change="fetchRoutes">
            <el-radio value="">全部</el-radio>
            <el-radio value="0-1000">1000以下</el-radio>
            <el-radio value="1000-3000">1000-3000</el-radio>
            <el-radio value="3000-5000">3000-5000</el-radio>
            <el-radio value="5000-0">5000以上</el-radio>
          </el-radio-group>
          <el-divider />
          <h4>行程天数</h4>
          <el-radio-group v-model="filters.days" class="category-group" @change="fetchRoutes">
            <el-radio value="">全部</el-radio>
            <el-radio value="1-3">1-3天</el-radio>
            <el-radio value="4-7">4-7天</el-radio>
            <el-radio value="7-0">7天以上</el-radio>
          </el-radio-group>
        </el-card>
      </div>

      <!-- Main Content -->
      <div class="main-content">
        <div class="search-bar">
          <el-input v-model="filters.keyword" placeholder="搜索线路名称或目的地" clearable @clear="fetchRoutes" @keyup.enter="fetchRoutes" style="width:300px">
            <template #prefix><el-icon><Search /></el-icon></template>
          </el-input>
          <el-select v-model="filters.sortBy" placeholder="排序方式" @change="fetchRoutes" style="width:140px;margin-left:10px">
            <el-option label="默认排序" value="" />
            <el-option label="价格从低到高" value="price_asc" />
            <el-option label="价格从高到低" value="price_desc" />
            <el-option label="销量最多" value="sales_desc" />
          </el-select>
        </div>

        <el-row :gutter="20">
          <el-col :span="8" v-for="route in routeList" :key="route.id" style="margin-bottom:20px">
            <el-card shadow="hover" class="tour-card" @click="$router.push(`/tour/${route.id}`)">
              <img :src="route.coverImage || 'https://picsum.photos/seed/photo-1506905925346-21bda4d32df4/400/300'" alt="" class="card-img" />
              <div class="card-body">
                <h4>{{ route.title }}</h4>
                <p class="card-dest"><el-icon><Location /></el-icon> {{ route.destination }}</p>
                <p class="card-meta">{{ route.days }}天 | 已售{{ route.sales || 0 }}</p>
                <div class="card-footer">
                  <span class="card-price">¥{{ route.price }}</span>
                  <span class="card-original" v-if="route.originalPrice">¥{{ route.originalPrice }}</span>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>

        <div v-if="routeList.length === 0" style="text-align:center;padding:60px 0;color:#999">暂无线路数据</div>

        <el-pagination
          v-if="total > 0"
          background
          layout="prev, pager, next"
          :total="total"
          :page-size="pageSize"
          v-model:current-page="currentPage"
          @current-change="fetchRoutes"
          style="justify-content:center;margin-top:20px"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { Search, Location } from '@element-plus/icons-vue'
import { getRoutePage } from '../api/route'
import { getCategoryList } from '../api/category'

const categories = ref([])
const routeList = ref([])
const total = ref(0)
const pageSize = 9
const currentPage = ref(1)
const filters = reactive({
  keyword: '',
  categoryId: null,
  priceRange: '',
  days: '',
  sortBy: ''
})

const fetchRoutes = async () => {
  try {
    const params = { pageNum: currentPage.value, pageSize }
    if (filters.keyword) params.keyword = filters.keyword
    if (filters.categoryId) params.categoryId = filters.categoryId
    if (filters.priceRange) {
      const [min, max] = filters.priceRange.split('-').map(Number)
      if (min) params.minPrice = min
      if (max) params.maxPrice = max
    }
    if (filters.days) {
      const [min, max] = filters.days.split('-').map(Number)
      if (min) params.minDays = min
      if (max) params.maxDays = max
    }
    if (filters.sortBy) {
      const [field, order] = filters.sortBy.split('_')
      params.sortField = field
      params.sortOrder = order
    }
    const res = await getRoutePage(params)
    routeList.value = res.data.records || res.data || []
    total.value = res.data.total || 0
  } catch (e) {}
}

onMounted(async () => {
  try {
    const res = await getCategoryList()
    categories.value = res.data || []
  } catch (e) {}
  fetchRoutes()
})
</script>

<style scoped>
.tour-list-layout { display: flex; gap: 20px; }
.sidebar { width: 220px; flex-shrink: 0; }
.sidebar h4 { margin: 0 0 12px; font-size: 15px; color: #333; }
.category-group { display: flex; flex-direction: column; gap: 8px; }
.main-content { flex: 1; }
.search-bar { display: flex; margin-bottom: 20px; }
.tour-card { cursor: pointer; }
.card-img { width: 100%; height: 180px; object-fit: cover; border-radius: 4px; }
.card-body { padding: 10px 0 0; }
.card-body h4 { margin: 0 0 6px; font-size: 15px; }
.card-dest { color: #999; font-size: 13px; margin: 0 0 4px; display: flex; align-items: center; gap: 4px; }
.card-meta { color: #999; font-size: 12px; margin: 0 0 8px; }
.card-footer { display: flex; align-items: baseline; gap: 8px; }
.card-price { color: #f56c6c; font-size: 18px; font-weight: bold; }
.card-original { color: #ccc; font-size: 13px; text-decoration: line-through; }
</style>
