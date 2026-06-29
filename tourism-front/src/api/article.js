import request from './request'
export const getArticlePage = (params) => request.get('/article/page', { params })
export const getArticleDetail = (id) => request.get(`/article/detail/${id}`)
