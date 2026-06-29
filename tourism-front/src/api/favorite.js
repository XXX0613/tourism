import request from './request'
export const addFavorite = (routeId) => request.post(`/favorite/${routeId}`)
export const removeFavorite = (routeId) => request.delete(`/favorite/${routeId}`)
export const getFavorites = () => request.get('/favorite/list')
export const checkFavorite = (routeId) => request.get(`/favorite/check/${routeId}`)
