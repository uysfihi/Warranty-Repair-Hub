import request from './request.js'

export const getProductList = (params) => {
    return request.get('/products', { params })
}

export const createProduct = (data) => {
    return request.post('/products', data)
}

export const updateProduct = (id, data) => {
    return request.put(`/products/${id}`, data)
}

export const deleteProduct = (id) => {
    return request.delete(`/products/${id}`)
}


export const getExpiringProducts = (params) => {
    return request.get('/products/expiring', { params })
}

export const getExpiredProducts = (params) => {
    return request.get('/products/expired', { params })
}