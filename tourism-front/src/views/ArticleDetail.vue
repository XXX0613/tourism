<template>
  <div class="page-container">
    <div v-if="article" class="article-detail">
      <el-button @click="$router.back()" style="margin-bottom:20px">← 返回列表</el-button>
      <h1 class="article-title">{{ article.title }}</h1>
      <div class="article-meta">
        <el-tag size="small" :type="article.type === 'notice' ? 'danger' : article.type === 'strategy' ? 'success' : ''">
          {{ article.type === 'notice' ? '公告' : article.type === 'strategy' ? '攻略' : '资讯' }}
        </el-tag>
        <span>{{ article.createTime }}</span>
        <span><el-icon><View /></el-icon> {{ article.viewCount || 0 }}</span>
      </div>
      <img v-if="article.coverImage" :src="article.coverImage" alt="" class="article-cover" />
      <div class="article-content" v-html="article.content || '暂无内容'"></div>
    </div>
    <div v-else style="text-align:center;padding:100px;color:#999">加载中...</div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { View } from '@element-plus/icons-vue'
import { getArticleDetail } from '../api/article'

const currentRoute = useRoute()
const article = ref(null)

onMounted(async () => {
  try {
    const res = await getArticleDetail(currentRoute.params.id)
    article.value = res.data
  } catch (e) {}
})
</script>

<style scoped>
.article-detail { max-width: 860px; margin: 0 auto; }
.article-title { font-size: 26px; margin: 0 0 12px; }
.article-meta { display: flex; align-items: center; gap: 12px; color: #999; font-size: 14px; margin-bottom: 20px; }
.article-cover { width: 100%; max-height: 400px; object-fit: cover; border-radius: 8px; margin-bottom: 20px; }
.article-content { line-height: 1.9; font-size: 15px; }
.article-content :deep(img) { max-width: 100%; }
</style>
