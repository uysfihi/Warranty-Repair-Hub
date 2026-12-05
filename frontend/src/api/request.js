import axios from 'axios';
import router from '../router'
import { ElMessage } from "element-plus";

const request = axios.create({
    baseURL: '/api/v1',
    timeout: 10000,
})

request.interceptors.request.use(
    (config) => {
        const token = localStorage.getItem('token')

        if (token) {
            config.headers.Authorization = `Bearer ${token}`
        }

        return config
    },
    (error) => {
        return Promise.reject(error)
    },
);

request.interceptors.response.use(
    (response) => {
        return response.data
    },
    error => {
        if (error.response) {
            if (error.response.status === 401) {
                if (router.currentRoute.value.path !== '/login') {
                    ElMessage.error('Your session has expired. Please log in again.')
                    localStorage.removeItem('token')
                    router.push('/login')
                }
            }
        }
        return Promise.reject(error)
    },
);

export default request;