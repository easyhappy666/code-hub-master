import request from '@/api/axios'

// 关注相关API

export function followUser(userId: number) {
  return request({
    url: `/social/follow/${userId}`,
    method: 'post'
  })
}

export function unfollowUser(userId: number) {
  return request({
    url: `/social/follow/${userId}`,
    method: 'delete'
  })
}

export function getFollowStatus(userId: number) {
  return request({
    url: `/social/follow/status/${userId}`,
    method: 'get'
  })
}

export function getFollowingList(userId: number, params: any) {
  return request({
    url: `/social/follow/following/${userId}`,
    method: 'get',
    params
  })
}

export function getFollowerList(userId: number, params: any) {
  return request({
    url: `/social/follow/followers/${userId}`,
    method: 'get',
    params
  })
}

export function getFollowStats(userId: number) {
  return request({
    url: `/social/follow/stats/${userId}`,
    method: 'get'
  })
}

// 通知相关API

export function getNotificationList(params: any) {
  return request({
    url: '/social/notification',
    method: 'get',
    params
  })
}

export function markAsRead(id: number) {
  return request({
    url: `/social/notification/${id}/read`,
    method: 'put'
  })
}

export function markAllAsRead() {
  return request({
    url: '/social/notification/read-all',
    method: 'put'
  })
}

export function getUnreadCount() {
  return request({
    url: '/social/notification/unread-count',
    method: 'get'
  })
}

export function deleteNotification(id: number) {
  return request({
    url: `/social/notification/${id}`,
    method: 'delete'
  })
}