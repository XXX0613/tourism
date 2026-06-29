import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'

const routes = [
  { path: '/admin/login', name: 'Login', component: () => import('../views/Login.vue') },
  { path: '/admin/dashboard', name: 'Dashboard', component: () => import('../views/Dashboard.vue'), meta: { requireAuth: true } },
  { path: '/admin/route', name: 'RouteManage', component: () => import('../views/RouteManage.vue'), meta: { requireAuth: true } },
  { path: '/admin/category', name: 'CategoryManage', component: () => import('../views/CategoryManage.vue'), meta: { requireAuth: true } },
  { path: '/admin/order', name: 'OrderManage', component: () => import('../views/OrderManage.vue'), meta: { requireAuth: true } },
  { path: '/admin/user', name: 'UserManage', component: () => import('../views/UserManage.vue'), meta: { requireAuth: true } },
  { path: '/admin/article', name: 'ArticleManage', component: () => import('../views/ArticleManage.vue'), meta: { requireAuth: true } },
  { path: '/admin/banner', name: 'BannerManage', component: () => import('../views/BannerManage.vue'), meta: { requireAuth: true } },
  { path: '/', redirect: '/admin/login' },
  { path: '/admin', redirect: '/admin/login' },
]

const router = createRouter({ history: createWebHistory(), routes })

router.beforeEach((to, from, next) => {
  if (to.meta.requireAuth && !localStorage.getItem('adminToken')) {
    ElMessage.warning('请先登录')
    next('/admin/login')
  } else {
    next()
  }
})

export default router
