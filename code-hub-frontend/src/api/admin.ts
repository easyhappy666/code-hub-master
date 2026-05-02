import request from './axios'

// 管理员登录
export function adminLogin(username: string, password: string) {
  return request.post('/admin/auth/login', { username, password })
}

// 获取管理员信息
export function getAdminInfo() {
  return request.get('/admin/auth/info')
}

// 用户管理
export function adminGetUsers(params?: { keyword?: string; status?: number; page?: number; size?: number }) {
  return request.get('/admin/user/list', { params })
}

export function adminGetUserDetail(id: number) {
  return request.get(`/admin/user/${id}`)
}

export function adminUpdateUserStatus(id: number, status: number) {
  return request.put(`/admin/user/${id}/status`, null, { params: { status } })
}

export function adminUpdateUserVip(id: number, isVip: number) {
  return request.put(`/admin/user/${id}/vip`, null, { params: { isVip } })
}

export function adminResetScore(id: number, score: number) {
  return request.put(`/admin/user/${id}/score`, null, { params: { score } })
}

export function adminDeleteUser(id: number) {
  return request.delete(`/admin/user/${id}`)
}

// 内容审核 - 举报
export function adminGetReports(params?: { status?: number; page?: number; size?: number }) {
  return request.get('/admin/content/reports', { params })
}

export function adminHandleReport(id: number, result: number) {
  return request.post(`/admin/content/reports/${id}/handle`, null, { params: { result } })
}

// 内容审核 - 问题列表
export function adminGetQuestions(params?: { page?: number; size?: number }) {
  return request.get('/admin/content/questions', { params })
}

// 内容审核 - 回答列表
export function adminGetAnswers(params?: { page?: number; size?: number }) {
  return request.get('/admin/content/answers', { params })
}

// 内容审核 - 文章列表
export function adminGetArticles(params?: { page?: number; size?: number }) {
  return request.get('/admin/content/articles', { params })
}

// 内容审核 - 删除内容
export function adminDeleteContent(type: string, id: number) {
  const endpoint = {
    questions: `/admin/content/questions/${id}`,
    answers: `/admin/content/answers/${id}`,
    articles: `/admin/content/articles/${id}`,
    comments: `/admin/content/comments/${id}`,
  }[type]
  return request.delete(endpoint)
}

// 数据统计
export function adminGetStats() {
  return request.get('/admin/stats/overview')
}

export function adminGetScoreRanking(limit?: number) {
  return request.get('/admin/stats/scoreRanking', { params: { limit } })
}

export function adminGetActiveUsers(limit?: number) {
  return request.get('/admin/stats/activeUsers', { params: { limit } })
}