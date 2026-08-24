import axios from 'axios'
import { ElMessage } from 'element-plus'

const service = axios.create({
    baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
    timeout: 30000,
})

service.interceptors.request.use(
    config => {
        const token = localStorage.getItem('token')
        if (token) {
            config.headers['token'] = token
        }
        return config
    },
    error => {
        return Promise.reject(error)
    }
)

service.interceptors.response.use(
    response => {
        const { data } = response
        const hideError = response.config.hideError
        if (data.code == 200) {
            return data
        }
        if (data.code == 401) {
            ElMessage.error('登录过期，请重新登录')
            localStorage.removeItem('token')
            localStorage.removeItem('userInfo')
            window.location.href = '/auth/login'
            return Promise.reject('登录过期')
        }
        if (!hideError) {
            ElMessage.error(data.msg || '请求失败')
        }
        return Promise.reject(data.msg || '网络请求失败')
    },
    error => {
        const status = error.response?.status
        const msg = error.response?.data?.msg || error.message
        const hideError = error.config?.hideError
        if (status === 401 || status === 403) {
            ElMessage.error('登录已过期，请重新登录')
            localStorage.removeItem('token')
            localStorage.removeItem('userInfo')
            setTimeout(() => {
                window.location.href = '/auth/login'
            }, 1000)
        } else if (!hideError) {
            ElMessage.error(msg || '请求失败')
        }
        return Promise.reject(error)
    }
)

export default service
