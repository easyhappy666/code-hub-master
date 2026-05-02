import request from '@/api/axios'

// 获取资源列表
export function getResourceList(params: any) {
  return request({
    url: '/resource',
    method: 'get',
    params
  })
}

// 获取资源详情
export function getResourceDetail(id: number) {
  return request({
    url: `/resource/${id}`,
    method: 'get'
  })
}

// 获取分类列表
export function getResourceCategories() {
  return request({
    url: '/resource/category',
    method: 'get'
  })
}

// 创建资源
export function createResource(data: any) {
  return request({
    url: '/resource',
    method: 'post',
    data
  })
}

// 更新资源
export function updateResource(id: number, data: any) {
  return request({
    url: `/resource/${id}`,
    method: 'put',
    data
  })
}

// 删除资源
export function deleteResource(id: number) {
  return request({
    url: `/resource/${id}`,
    method: 'delete'
  })
}

// 获取我的资源列表
export function getMyResources(params: any) {
  return request({
    url: '/resource/my',
    method: 'get',
    params
  })
}

// 收藏资源
export function collectResource(id: number) {
  return request({
    url: `/resource/${id}/collect`,
    method: 'post'
  })
}

// 取消收藏
export function uncollectResource(id: number) {
  return request({
    url: `/resource/${id}/collect`,
    method: 'delete'
  })
}

// 获取我的收藏列表
export function getMyCollections(params: any) {
  return request({
    url: '/resource/collect',
    method: 'get',
    params
  })
}

// 点赞资源
export function likeResource(id: number) {
  return request({
    url: `/resource/${id}/like`,
    method: 'post'
  })
}

// 取消点赞
export function unlikeResource(id: number) {
  return request({
    url: `/resource/${id}/like`,
    method: 'delete'
  })
}

// 检查资源点赞状态
export function checkLikeStatus(id: number) {
  return request({
    url: `/resource/${id}/like/status`,
    method: 'get'
  })
}

// 检查资源收藏状态
export function checkCollectStatus(id: number) {
  return request({
    url: `/resource/${id}/collect/status`,
    method: 'get'
  })
}

// 获取资源评论列表
export function getResourceComments(id: number, params?: any) {
  return request({
    url: `/resource/${id}/comment`,
    method: 'get',
    params
  })
}

// 发表资源评论
export function addResourceComment(id: number, data: { content: string; parentId?: number }) {
  return request({
    url: `/resource/${id}/comment`,
    method: 'post',
    data
  })
}

// 删除资源评论
export function deleteResourceComment(commentId: number) {
  return request({
    url: `/resource/comment/${commentId}`,
    method: 'delete'
  })
}