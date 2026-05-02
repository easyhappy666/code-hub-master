import request from '@/api/axios'

// 获取用户资料
export function getUserProfile() {
  return request({
    url: '/user/profile',
    method: 'get'
  })
}

// 更新用户资料
export function updateUserProfile(data: {
  nickname?: string
  bio?: string
  skills?: string
  email?: string
  avatar?: string
}) {
  return request({
    url: '/user/profile',
    method: 'put',
    data
  })
}

// 获取用户统计数据
export function getUserStats() {
  return request({
    url: '/user/stats',
    method: 'get'
  })
}

// 获取公开用户信息（by userId）
export function getUserPublicInfo(userId: number) {
  return request({
    url: `/user/public/${userId}`,
    method: 'get'
  })
}

// 获取用户的资源列表
export function getUserResources(params: { userId: number; page: number; size: number }) {
  return request({
    url: `/resource/user/${params.userId}`,
    method: 'get',
    params: { pageNum: params.page, pageSize: params.size }
  })
}

// 获取用户的文章列表
export function getUserArticles(params: { userId: number; page: number; size: number }) {
  return request({
    url: `/blog/article/user/${params.userId}`,
    method: 'get',
    params: { page: params.page, size: params.size }
  })
}