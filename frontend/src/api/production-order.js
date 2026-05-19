import axios from 'axios'

const api = axios.create({ baseURL: '/api/production-order', timeout: 10000 })

export function getOrderList(params) { return api.get('/list', { params }) }
export function getOrderDetail(id) { return api.get(`/${id}`) }
export function createOrder(data) { return api.post('/create', data) }
export function updateOrder(id, data) { return api.put(`/${id}`, data) }
export function submitOrder(id) { return api.put(`/${id}/submit`) }
export function confirmOrder(id) { return api.put(`/${id}/confirm`) }
export function rejectOrder(id) { return api.put(`/${id}/reject`) }
export function uploadFile(orderId, formData) {
  return api.post(`/${orderId}/upload`, formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}
