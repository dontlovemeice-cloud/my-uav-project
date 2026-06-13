import request from './request'

export function getUavList(params) {
  return request.get('/uav/list', { params })
}

export function getUavById(id) {
  return request.get(`/uav/${id}`)
}

export function createUav(data) {
  return request.post('/uav', data)
}

export function updateUav(data) {
  return request.put('/uav', data)
}

export function deleteUav(id) {
  return request.delete(`/uav/${id}`)
}

export function aiGenerateUav(model) {
  return request.post('/uav/ai-generate', { model })
}
