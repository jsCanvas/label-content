import axios from 'axios'
import { Message } from 'element-ui'

// 创建axios实例
const api = axios.create({
  baseURL: '/api',
  timeout: 15000,
  withCredentials: true
})

// 响应拦截器
api.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code !== 200) {
      if (!response.config?.skipErrorMessage) {
        Message.error(res.message || '请求失败')
      }
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    return res
  },
  error => {
    console.error('API Error:', error)
    const status = error.response?.status
    if (status === 401 || status === 403) {
      localStorage.removeItem('user')
      localStorage.removeItem('creator')
    }
    if (!error.config?.skipErrorMessage) {
      Message.error(error.response?.data?.message || '网络错误，请稍后重试')
    }
    return Promise.reject(error)
  }
)

// 用户相关API
export const userApi = {
  login: (data) => api.post('/users/login', data),
  me: () => api.get('/users/me', { skipErrorMessage: true }),
  logout: () => api.post('/users/logout', null, { skipErrorMessage: true }),
  register: (data) => api.post('/users/register', data),
  getById: (id) => api.get(`/users/${id}`),
  list: (params) => api.get('/users', { params }),
  update: (id, data) => api.put(`/users/${id}`, data),
  recharge: (id, amount) => api.post(`/users/${id}/recharge`, { amount }),
  delete: (id) => api.delete(`/users/${id}`)
}

// 创作者相关API
export const creatorApi = {
  getById: (id) => api.get(`/creators/${id}`),
  getByUserId: (userId) => api.get(`/creators/user/${userId}`),
  list: (params) => api.get('/creators', { params }),
  popular: (limit = 10) => api.get('/creators/popular', { params: { limit } }),
  apply: (data) => api.post('/creators/apply', data),
  approve: (id) => api.post(`/creators/${id}/approve`),
  reject: (id, reason) => api.post(`/creators/${id}/reject`, { reason }),
  update: (id, data) => api.put(`/creators/${id}`, data)
}

// 作品相关API
export const workApi = {
  getById: (id) => api.get(`/works/${id}`),
  list: (params) => api.get('/works', { params }),
  popular: (limit = 10) => api.get('/works/popular', { params: { limit } }),
  latest: (limit = 10) => api.get('/works/latest', { params: { limit } }),
  create: (data) => api.post('/works', data),
  update: (id, data) => api.put(`/works/${id}`, data),
  updateStatus: (id, status) => api.put(`/works/${id}/status`, { status }),
  delete: (id) => api.delete(`/works/${id}`)
}

// 关注相关API
export const followApi = {
  check: (creatorId) => api.get('/follows/check', { params: { creatorId } }),
  listByUser: (userId, params) => api.get(`/follows/user/${userId}`, { params }),
  listByCreator: (creatorId, params) => api.get(`/follows/creator/${creatorId}`, { params }),
  follow: (creatorId) => api.post('/follows', { creatorId }),
  unfollow: (creatorId) => api.delete('/follows', { params: { creatorId } })
}

// 打赏相关API
export const tipApi = {
  listByCreator: (creatorId, params) => api.get(`/tips/creator/${creatorId}`, { params }),
  listByUser: (userId, params) => api.get(`/tips/user/${userId}`, { params }),
  totalByCreator: (creatorId) => api.get(`/tips/creator/${creatorId}/total`),
  stats: (creatorId, days = 30) => api.get(`/tips/creator/${creatorId}/stats`, { params: { days } }),
  tip: (data) => api.post('/tips', data)
}

// 评论相关API
export const commentApi = {
  listByWork: (workId, params) => api.get(`/comments/work/${workId}`, { params }),
  create: (data) => api.post('/comments', data),
  delete: (id) => api.delete(`/comments/${id}`)
}

// 购买相关API
export const purchaseApi = {
  check: (workId) => api.get('/purchases/check', { params: { workId } }),
  listByUser: (userId, params) => api.get(`/purchases/user/${userId}`, { params }),
  totalByCreator: (creatorId) => api.get(`/purchases/creator/${creatorId}/total`),
  stats: (creatorId, days = 30) => api.get(`/purchases/creator/${creatorId}/stats`, { params: { days } }),
  purchase: (workId) => api.post('/purchases', { workId })
}

// 点赞相关API
export const likeApi = {
  check: (targetId, targetType) => api.get('/likes/check', { params: { targetId, targetType } }),
  like: (targetId, targetType) => api.post('/likes', { targetId, targetType }),
  unlike: (targetId, targetType) => api.delete('/likes', { params: { targetId, targetType } }),
  toggle: (targetId, targetType) => api.post('/likes/toggle', { targetId, targetType })
}

// 数据看板API
export const dashboardApi = {
  creatorData: (creatorId) => api.get(`/dashboard/creator/${creatorId}`),
  incomeTrend: (creatorId, days = 30) => api.get(`/dashboard/creator/${creatorId}/income-trend`, { params: { days } }),
  adminData: () => api.get('/dashboard/admin')
}

export default api
