import request from './request.js'

export const getRepairList = (params) => {
    return request.get('/repair-requests', { params })
}

export const createRepair = (data) => {
    return request.post('/repair-requests', data)
}

export const updateRepairStatus = (id, status) => {
    return request.put(`/repair-requests/${id}/status`, status)
}

export const deleteRepair = (id) => {
    return request.delete(`/repair-requests/${id}`)
}