<template>
  <div class="home">
    <!-- Carousel -->
    <el-carousel height="400px" class="home-carousel">
      <el-carousel-item v-for="item in 3" :key="item">
        <div class="carousel-slide" :style="{ backgroundImage: `url(https://picsum.photos/seed/photo-${item === 1 ? '1506905925346-21bda4d32df4' : item === 2 ? '1528127269322-539801943592' : '1500531277313-e216427a5a53'}/1200/500&h=400&fit=crop)` }">
          <div class="carousel-text">
            <h2>{{ item === 1 ? '探索世界之美' : item === 2 ? '享受旅程每一刻' : '发现未知的风景' }}</h2>
            <p>{{ item === 1 ? '精心打造旅游线路，带您领略各地风光' : item === 2 ? '专业的服务团队，为您量身定制完美旅程' : '从山川到大海，总有您心仪的旅行目的地' }}</p>
          </div>
        </div>
      </el-carousel-item>
    </el-carousel>

    <!-- Stats -->
    <div class="page-container">
      <el-row :gutter="20" class="stats-row">
        <el-col :span="6" v-for="(item, idx) in statCards" :key="idx">
          <el-card shadow="hover">
            <div class="stat-card">
              <div class="stat-num">{{ stats[item.key] || 0 }}</div>
              <div class="stat-label">{{ item.label }}</div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <!-- Hot Destinations -->
      <h2 class="section-title">热门目的地</h2>
      <el-row :gutter="20">
        <el-col :span="6" v-for="(dest, idx) in destinations" :key="idx">
          <el-card shadow="hover" class="dest-card" @click="$router.push('/tour')">
            <img :src="dest.img" :alt="dest.name" class="dest-img" />
            <div class="dest-info">
              <h4>{{ dest.name }}</h4>
              <p>{{ dest.count }}条线路</p>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <!-- Recommended Routes -->
      <h2 class="section-title">推荐线路</h2>
      <el-row :gutter="20">
        <el-col :span="8" v-for="route in recommendRoutes" :key="route.id">
          <el-card shadow="hover" class="route-card" @click="$router.push(`/tour/${route.id}`)">
            <img :src="route.coverImage || 'https://picsum.photos/seed/photo-1506905925346-21bda4d32df4/400/300'" alt="" class="route-img" />
            <div class="route-info">
              <h4>{{ route.title }}</h4>
              <p class="route-dest">{{ route.destination }}</p>
              <div class="route-footer">
                <span class="route-price">¥{{ route.price }}</span>
                <span class="route-days">{{ route.days }}天</span>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <!-- Latest Articles -->
      <h2 class="section-title">最新资讯</h2>
      <el-row :gutter="20">
        <el-col :span="8" v-for="article in articles" :key="article.id">
          <el-card shadow="hover" class="article-card" @click="$router.push(`/article/${article.id}`)">
            <img :src="article.coverImage || 'https://picsum.photos/seed/photo-1504711434969-e33886168d6c/400/300'" alt="" class="article-img" />
            <h4>{{ article.title }}</h4>
            <p class="article-summary">{{ article.summary }}</p>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getDashboardStats } from '../api/dashboard'
import { getRoutePage } from '../api/route'
import { getArticlePage } from '../api/article'

const stats = ref({ userCount: 0, routeCount: 0, orderCount: 0, totalAmount: 0 })
const statCards = [
  { key: 'userCount', label: '用户总数' },
  { key: 'routeCount', label: '线路总数' },
  { key: 'orderCount', label: '订单数量' },
  { key: 'totalAmount', label: '交易金额' }
]
const destinations = [
  { name: '云南', count: 12, img: 'https://picsum.photos/seed/photo-1559827291-cb5e79802ae9/400/300' },
  { name: '海南', count: 8, img: 'https://picsum.photos/seed/photo-1540202404-a2f29016b523/400/300' },
  { name: '西藏', count: 6, img: 'https://picsum.photos/seed/photo-1569411032431-07598b0012c2/400/300' },
  { name: '四川', count: 10, img: 'https://picsum.photos/seed/photo-1528164344705-47542687000d/400/300' }
]
const recommendRoutes = ref([])
const articles = ref([])

onMounted(async () => {
  try {
    const s = await getDashboardStats()
    stats.value = s.data
  } catch (e) {}
  try {
    const res = await getRoutePage({ pageNum: 1, pageSize: 6, isRecommend: true })
    recommendRoutes.value = res.data.records || res.data || []
  } catch (e) {}
  try {
    const res = await getArticlePage({ pageNum: 1, pageSize: 3 })
    articles.value = res.data.records || res.data || []
  } catch (e) {}
})
</script>

<style scoped>
.home-carousel { margin-bottom: 0; }
.carousel-slide { height: 100%; background-size: cover; background-position: center; display: flex; align-items: center; justify-content: center; }
.carousel-text { text-align: center; color: #fff; text-shadow: 0 2px 4px rgba(0,0,0,0.6); }
.carousel-text h2 { font-size: 36px; margin-bottom: 10px; }
.carousel-text p { font-size: 16px; }
.stats-row { margin-bottom: 30px; }
.stat-card { text-align: center; padding: 10px; }
.stat-num { font-size: 28px; font-weight: bold; color: #409eff; }
.stat-label { color: #666; margin-top: 5px; }
.section-title { font-size: 22px; font-weight: bold; margin: 30px 0 15px; padding-left: 10px; border-left: 4px solid #409eff; }
.dest-card { cursor: pointer; }
.dest-img { width: 100%; height: 140px; object-fit: cover; border-radius: 4px; }
.dest-info { text-align: center; margin-top: 8px; }
.dest-info h4 { margin: 0 0 4px; }
.dest-info p { color: #999; font-size: 13px; margin: 0; }
.route-card { cursor: pointer; }
.route-img { width: 100%; height: 180px; object-fit: cover; border-radius: 4px; }
.route-info { padding: 10px 0 0; }
.route-info h4 { margin: 0 0 4px; }
.route-dest { color: #999; font-size: 13px; margin: 0 0 8px; }
.route-footer { display: flex; justify-content: space-between; align-items: center; }
.route-price { color: #f56c6c; font-size: 18px; font-weight: bold; }
.route-days { color: #999; font-size: 13px; }
.article-card { cursor: pointer; margin-bottom: 20px; }
.article-img { width: 100%; height: 160px; object-fit: cover; border-radius: 4px; }
.article-card h4 { margin: 10px 0 6px; font-size: 15px; }
.article-summary { color: #666; font-size: 13px; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; margin: 0; }
</style>
