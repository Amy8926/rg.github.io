import axios from 'axios'

// 四个微服务地址（与后端 application.yml 端口一致）
export const BASE = {
  user: 'http://localhost:8181',
  order: 'http://localhost:8182',
  ai: 'http://localhost:8183',
  stat: 'http://localhost:8184'
}

const http = axios.create({ timeout: 10000 })

http.interceptors.response.use(
  res => {
    const body = res.data
    if (body && body.code !== 200) {
      return Promise.reject(new Error(body.msg || '请求失败'))
    }
    return body
  },
  err => Promise.reject(new Error(err.message || '网络异常'))
)

/* ---------------- 用户服务 ---------------- */
export const login = data => http.post(`${BASE.user}/user/login`, data).then(r => r.data)
export const userList = () => http.get(`${BASE.user}/user/list`).then(r => r.data)
export const userSave = data => http.post(`${BASE.user}/user/save`, data)
export const userUpdate = data => http.put(`${BASE.user}/user/update`, data)
export const userDelete = id => http.delete(`${BASE.user}/user/delete/${id}`)
export const noticeList = userId => http.get(`${BASE.user}/notice/list`, { params: { userId } }).then(r => r.data)
export const noticeReadAll = userId => http.put(`${BASE.user}/notice/readAll`, null, { params: { userId } })

/* ---------------- 工单服务 ---------------- */
export const submitOrder = data => http.post(`${BASE.order}/workorder/submit`, data).then(r => r.data)
export const orderList = params => http.get(`${BASE.order}/workorder/list`, { params }).then(r => r.data)
export const orderAll = () => http.get(`${BASE.order}/workorder/all`).then(r => r.data)
export const orderDetail = id => http.get(`${BASE.order}/workorder/${id}`).then(r => r.data)
export const dispatchOrder = params => http.post(`${BASE.order}/workorder/dispatch`, null, { params })
export const acceptOrder = params => http.post(`${BASE.order}/workorder/accept`, null, { params })
export const finishOrder = data => http.post(`${BASE.order}/workorder/finish`, data)
export const evaluateOrder = data => http.post(`${BASE.order}/workorder/evaluate`, data)
export const cancelOrder = id => http.post(`${BASE.order}/workorder/cancel/${id}`)
export const repairUsers = () => http.get(`${BASE.order}/workorder/repairUsers`).then(r => r.data)

/* ---------------- 知识库 ---------------- */
export const knowledgeList = keyword => http.get(`${BASE.order}/knowledge/list`, { params: { keyword } }).then(r => r.data)
export const knowledgeSave = data => http.post(`${BASE.order}/knowledge/save`, data)
export const knowledgeDelete = id => http.delete(`${BASE.order}/knowledge/delete/${id}`)

/* ---------------- AI 服务 ---------------- */
export const aiAnalyze = text => http.post(`${BASE.ai}/ai/analyze`, { text }).then(r => r.data)

/* ---------------- 统计服务 ---------------- */
export const dashboard = () => http.get(`${BASE.stat}/stat/dashboard`).then(r => r.data)
