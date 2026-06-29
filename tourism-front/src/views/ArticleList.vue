<template>
  <div class="page-container">
    <h2 class="page-title">旅游资讯</h2>
    <div class="type-tabs">
      <el-radio-group v-model="typeFilter" @change="fetchArticles">
        <el-radio-button value="">全部</el-radio-button>
        <el-radio-button value="notice">公告</el-radio-button>
        <el-radio-button value="strategy">攻略</el-radio-button>
        <el-radio-button value="news">资讯</el-radio-button>
      </el-radio-group>
    </div>
    <div class="article-list">
      <div v-for="article in articles" :key="article.id" class="article-item" @click="$router.push(`/article/${article.id}`)">
        <img :src="article.coverImage || 'https://picsum.photos/seed/photo-1504711434969-e33886168d6c/400/300'" alt="" class="article-cover" />
        <div class="article-body">
          <h3>{{ article.title }}</h3>
          <p class="article-summary">{{ article.summary }}</p>
          <div class="article-meta">
            <el-tag size="small" :type="article.type === 'notice' ? 'danger' : article.type === 'strategy' ? 'success' : ''">
              {{ article.type === 'notice' ? '公告' : article.type === 'strategy' ? '攻略' : '资讯' }}
            </el-tag>
            <span>{{ article.createTime }}</span>
            <span><el-icon><View /></el-icon> {{ article.viewCount || 0 }}</span>
          </div>
        </div>
      </div>
      <div v-if="articles.length === 0" style="text-align:center;padding:60px;color:#999">暂无资讯</div>
    </div>
    <el-pagination v-if="total > 0" background layout="prev,pager,next" :total="total" :page-size="pageSize" v-model:current-page="currentPage" @current-change="fetchArticles" style="justify-content:center;margin-top:20px" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { View } from '@element-plus/icons-vue'
import { getArticlePage } from '../api/article'

const articles = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = 10
const typeFilter = ref('')

const fetchArticles = async () => {
  try {
    const params = { pageNum: currentPage.value, pageSize }
    if (typeFilter.value) params.type = typeFilter.value
    const res = await getArticlePage(params)
    articles.value = res.data.records || res.data || []
    total.value = res.data.total || 0
  } catch (e) {}
}

onMounted(() => fetchArticles())
</script>

<style scoped>
.page-title { font-size: 24px; margin: 0 0 20px; }
.type-tabs { margin-bottom: 20px; }
.article-list { display: flex; flex-direction: column; gap: 16px; }
.article-item { display: flex; gap: 16px; background: #fff; border-radius: 8px; padding: 16px; cursor: pointer; box-shadow: 0 2px 6px rgba(0,0,0,0.04); }
.article-item:hover { box-shadow: 0 4px 12px rgba(0,0,0,0.1); }
.article-cover { width: 200px; height: 140px; object-fit: cover; border-radius: 4px; flex-shrink: 0; }
.article-body { flex: 1; display: flex; flex-direction: column; }
.article-body h3 { margin: 0 0 8px; font-size: 17px; }
.article-summary { color: #666; font-size: 14px; flex: 1; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; margin: 0; }
.article-meta { display: flex; align-items: center; gap: 12px; color: #999; font-size: 13px; margin-top: 8px; }
</style>
