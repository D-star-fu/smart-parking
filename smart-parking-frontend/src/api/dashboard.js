import request from './request'

export function getParkingOverview() {
  return request.get('/dashboard/overview')
}

export function getRecordOverview() {
  return request.get('/dashboard/record-overview')
}

export function getAreaDistribution() {
  return request.get('/dashboard/area-distribution')
}

export function getFloorDistribution() {
  return request.get('/dashboard/floor-distribution')
}