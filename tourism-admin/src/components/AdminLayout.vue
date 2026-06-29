<template>
  <el-container class="admin-container">
    <el-aside width="220px" class="admin-sidebar">
      <div class="sidebar-logo" @click="$router.push('/admin/dashboard')">
        <h2>乐游管理后台</h2>
      </div>
      <el-menu :default-active="activeMenu" router background-color="#304156" text-color="#bfcbd9" active-text-color="#409eff">
        <el-menu-item index="/admin/dashboard"><el-icon><DataAnalysis /></el-icon><span>数据仪表盘</span></el-menu-item>
        <el-menu-item index="/admin/route"><el-icon><MapLocation /></el-icon><span>线路管理</span></el-menu-item>
        <el-menu-item index="/admin/category"><el-icon><Menu /></el-icon><span>分类管理</span></el-menu-item>
        <el-menu-item index="/admin/order"><el-icon><Document /></el-icon><span>订单管理</span></el-menu-item>
        <el-menu-item index="/admin/user"><el-icon><User /></el-icon><span>用户管理</span></el-menu-item>
        <el-menu-item index="/admin/article"><el-icon><Notebook /></el-icon><span>资讯管理</span></el-menu-item>
        <el-menu-item index="/admin/banner"><el-icon><Picture /></el-icon><span>轮播图管理</span></el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="admin-header">
        <span>欢迎，管理员</span>
        <el-button type="danger" size="small" @click="logout">退出登录</el-button>
      </el-header>
      <el-main class="admin-main"><router-view /></el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { DataAnalysis, MapLocation, Menu, Document, User, Notebook, Picture } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const activeMenu = computed(() => route.path)

const logout = () => {
  localStorage.removeItem('adminToken')
  ElMessage.success('已退出登录')
  router.push('/admin/login')
}
</script>

<style scoped>
.admin-container { height: 100vh; }
.admin-sidebar { background: #304156; overflow-y: auto; }
.sidebar-logo { padding: 20px; text-align: center; cursor: pointer; }
.sidebar-logo h2 { color: #fff; font-size: 18px; margin: 0; }
.admin-header { background: #fff; display: flex; align-items: center; justify-content: space-between; border-bottom: 1px solid #e6e6e6; }
.admin-main { background: #f0f2f5; padding: 20px; }
</style>
