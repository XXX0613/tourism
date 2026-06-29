<template>
  <AdminLayout>
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6"><el-card><div class="stat-card"><div class="stat-num">{{ stats.userCount }}</div><div>用户总数</div></div></el-card></el-col>
      <el-col :span="6"><el-card><div class="stat-card"><div class="stat-num">{{ stats.routeCount }}</div><div>线路总数</div></div></el-card></el-col>
      <el-col :span="6"><el-card><div class="stat-card"><div class="stat-num">{{ stats.orderCount }}</div><div>订单数量</div></div></el-card></el-col>
      <el-col :span="6"><el-card><div class="stat-card"><div class="stat-num">¥{{ stats.totalAmount }}</div><div>交易金额</div></div></el-card></el-col>
    </el-row>
    <el-row :gutter="20" style="margin-top:20px">
      <el-col :span="14"><el-card title="近30天订单趋势"><div ref="trendChart" style="height:350px"></div></el-card></el-col>
      <el-col :span="10"><el-card title="热门线路 Top10"><el-table :data="hotRoutes" style="width:100%"><el-table-column prop="title" label="线路" /><el-table-column prop="sales" label="销量" width="80" /></el-table></el-card></el-col>
    </el-row>
  </AdminLayout>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import * as echarts from 'echarts'
import AdminLayout from '../components/AdminLayout.vue'
import { getStats, getTrend, getHotRoutes } from '../api/admin'

const stats = ref({ userCount: 0, routeCount: 0, orderCount: 0, totalAmount: 0 })
const hotRoutes = ref([])
const trendChart = ref(null)

onMounted(async () => {
  try {
    const s = await getStats(); stats.value = s.data
    const h = await getHotRoutes(); hotRoutes.value = h.data
    const t = await getTrend()
    if (trendChart.value) {
      const chart = echarts.init(trendChart.value)
      chart.setOption({
        tooltip: { trigger: 'axis' },
        xAxis: { type: 'category', data: t.data.map(i => i.date.slice(5)) },
        yAxis: { type: 'value' },
        series: [{ data: t.data.map(i => i.count), type: 'line', smooth: true, areaStyle: {} }],
        grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true }
      })
    }
  } catch (e) {}
})
</script>

<style scoped>
.stat-card { text-align: center; padding: 10px; }
.stat-num { font-size: 28px; font-weight: bold; color: #409eff; }
</style>
