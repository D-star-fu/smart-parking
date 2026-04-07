import request from './request'

export function getParkingSpacePage(params) {
  return request.get('/parking-space/page', { params })
}

export function getParkingSpaceDetail(id) {
  return request.get(`/parking-space/${id}`)
}

export function getRecommendParkingSpace(params) {
  return request.get('/parking-space/recommend', { params })
}

export function createParkingSpace(data) {
  return request.post('/parking-space', data)
}

export function updateParkingSpace(id, data) {
  return request.put(`/parking-space/${id}`, data)
}

export function updateParkingSpaceStatus(id, data) {
  return request.put(`/parking-space/${id}/status`, data)
}

export function deleteParkingSpace(id) {
  return request.delete(`/parking-space/${id}`)
}