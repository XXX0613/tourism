import request from './request'
export const getDashboardStats = () => request.get('/dashboard/stats')
export const getTrend = () => request.get('/dashboard/trend')
export const getHotRoutes = () => request.get('/dashboard/hot-routes')
