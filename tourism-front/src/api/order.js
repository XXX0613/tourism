import request from './request'
export const createOrder = (data) => request.post('/order', data)
export const getMyOrders = (params) => request.get('/order/page', { params })
export const getOrderDetail = (id) => request.get(`/order/detail/${id}`)
export const cancelOrder = (id) => request.put(`/order/cancel/${id}`)
