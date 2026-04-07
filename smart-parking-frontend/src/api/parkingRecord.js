import request from './request'

export function getParkingRecordPage(params) {
  return request.get('/parking-record/page', { params })
}

export function getParkingRecordDetail(id) {
  return request.get(`/parking-record/${id}`)
}

export function createParkingEntry(data) {
  return request.post('/parking-record/entry', data)
}

export function createParkingExit(id, data) {
  return request.put(`/parking-record/${id}/exit`, data)
}

export function getAvailableParkingSpaces() {
  return request.get('/parking-space/page', {
    params: {
      pageNum: 1,
      pageSize: 100,
      spaceStatus: 1,
      lockStatus: 0,
    },
  })
}