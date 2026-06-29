import request from './request'
// Routes
export const addRoute = (data) => request.post('/route', data)
export const updateRoute = (data) => request.put('/route', data)
export const toggleRouteStatus = (id) => request.put(`/route/status/${id}`)
export const deleteRoute = (id) => request.delete(`/route/${id}`)
export const getRouteAllPage = (params) => request.get('/route/page', { params })
// Categories
export const addCategory = (data) => request.post('/category', data)
export const updateCategory = (data) => request.put('/category', data)
export const deleteCategory = (id) => request.delete(`/category/${id}`)
export const getCategoryPage = (params) => request.get('/category/page', { params })
export const getCategoryList = () => request.get('/category/list')
// Orders
export const getAllOrders = (params) => request.get('/order/all', { params })
export const updateOrderStatus = (data) => request.put('/order/status', data)
// Articles
export const addArticle = (data) => request.post('/article', data)
export const updateArticle = (data) => request.put('/article', data)
export const deleteArticle = (id) => request.delete(`/article/${id}`)
export const getArticlePage = (params) => request.get('/article/page', { params })
// Banners
export const addBanner = (data) => request.post('/banner', data)
export const updateBanner = (data) => request.put('/banner', data)
export const deleteBanner = (id) => request.delete(`/banner/${id}`)
export const getBannerPage = (params) => request.get('/banner/page', { params })
// Dashboard
export const getStats = () => request.get('/dashboard/stats')
export const getTrend = () => request.get('/dashboard/trend')
export const getHotRoutes = () => request.get('/dashboard/hot-routes')
// Upload
export const uploadFile = (file) => {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/upload', formData, { headers: { 'Content-Type': 'multipart/form-data' } })
}
