import axios from 'axios'
import router from '../router'
import storage from './storage'

const http = axios.create({
    timeout: 1000 * 86400,
    withCredentials: true,
    baseURL: '/weixinxiaochengxushudian',
    headers: {
        'Content-Type': 'application/json; charset=utf-8'
    }
})

// 请求拦截
http.interceptors.request.use(config => {
    const token = storage.get('Token')
    if (token) {
        config.headers['Token'] = token
    }
    return config
}, error => {
    return Promise.reject(error)
})

// 响应拦截
http.interceptors.response.use(response => {
    if (response.data && response.data.code === 401) { // 401, token失效
        router.push({ name: 'Login' })
    }
    return response
}, error => {
    return Promise.reject(error)
})

export default http
