import request from './request'
export const getRoutePage = (params) => request.get('/route/page', { params })
export const getRouteDetail = (id) => request.get(`/route/detail/${id}`)
