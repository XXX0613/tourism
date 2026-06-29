import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'

const routes = [
  { path: '/', name: 'Home', component: () => import('../views/Home.vue') },
  { path: '/tour', name: 'TourList', component: () => import('../views/TourList.vue') },
  { path: '/tour/:id', name: 'TourDetail', component: () => import('../views/TourDetail.vue') },
  { path: '/order/confirm', name: 'OrderConfirm', component: () => import('../views/OrderConfirm.vue'), meta: { requireAuth: true } },
  { path: '/user', name: 'UserCenter', component: () => import('../views/UserCenter.vue'), meta: { requireAuth: true } },
  { path: '/article', name: 'ArticleList', component: () => import('../views/ArticleList.vue') },
  { path: '/article/:id', name: 'ArticleDetail', component: () => import('../views/ArticleDetail.vue') },
]

const router = createRouter({ history: createWebHistory(), routes })

router.beforeEach((to, from, next) => {
  if (to.meta.requireAuth && !localStorage.getItem('token')) {
    ElMessage.warning('请先登录')
    next('/')
  } else {
    next()
  }
})

export default router
