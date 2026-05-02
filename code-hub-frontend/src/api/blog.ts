import request from '@/api/axios'

// 博客分类相关API

export function getCategoryList() {
  return request({
    url: '/blog/category/list',
    method: 'get'
  })
}

export function getCategory(params: any) {
  return request({
    url: '/blog/category',
    method: 'get',
    params
  })
}

export function createCategory(data: any) {
  return request({
    url: '/blog/category',
    method: 'post',
    data
  })
}

export function updateCategory(id: number, data: any) {
  return request({
    url: `/blog/category/${id}`,
    method: 'put',
    data
  })
}

export function deleteCategory(id: number) {
  return request({
    url: `/blog/category/${id}`,
    method: 'delete'
  })
}

// 博客标签相关API

export function getTagList() {
  return request({
    url: '/blog/tag/list',
    method: 'get'
  })
}

export function getTag(params: any) {
  return request({
    url: '/blog/tag',
    method: 'get',
    params
  })
}

export function createTag(data: any) {
  return request({
    url: '/blog/tag',
    method: 'post',
    data
  })
}

export function updateTag(id: number, data: any) {
  return request({
    url: `/blog/tag/${id}`,
    method: 'put',
    data
  })
}

export function deleteTag(id: number) {
  return request({
    url: `/blog/tag/${id}`,
    method: 'delete'
  })
}

// 博客文章相关API

export function getArticleList(params: any) {
  return request({
    url: '/blog/article/list',
    method: 'get',
    params
  })
}

export function getRecommendArticles(limit: number = 10) {
  return request({
    url: '/blog/article/recommend',
    method: 'get',
    params: { limit }
  })
}

export function getArticleDetail(id: number) {
  return request({
    url: `/blog/article/${id}`,
    method: 'get'
  })
}

export function createArticle(data: any) {
  return request({
    url: '/blog/article',
    method: 'post',
    data
  })
}

export function updateArticle(id: number, data: any) {
  return request({
    url: `/blog/article/${id}`,
    method: 'put',
    data
  })
}

export function deleteArticle(id: number) {
  return request({
    url: `/blog/article/${id}`,
    method: 'delete'
  })
}

export function getUserArticles(userId: number, params: any) {
  return request({
    url: `/blog/article/user/${userId}`,
    method: 'get',
    params
  })
}

// 博客评论相关API

export function getArticleComments(articleId: number, params: any) {
  return request({
    url: `/blog/comment/article/${articleId}`,
    method: 'get',
    params
  })
}

export function createComment(data: any) {
  return request({
    url: '/blog/comment',
    method: 'post',
    data
  })
}

export function deleteComment(id: number) {
  return request({
    url: `/blog/comment/${id}`,
    method: 'delete'
  })
}

export function likeComment(id: number) {
  return request({
    url: `/blog/comment/${id}/like`,
    method: 'post'
  })
}

// 博客文章点赞/收藏API

export function likeArticle(id: number) {
  return request({
    url: `/blog/article/${id}/like`,
    method: 'post'
  })
}

export function collectArticle(id: number) {
  return request({
    url: `/blog/article/${id}/collect`,
    method: 'post'
  })
}

export function checkArticleLikeStatus(id: number) {
  return request({
    url: `/blog/article/${id}/like/status`,
    method: 'get'
  })
}

export function checkArticleCollectStatus(id: number) {
  return request({
    url: `/blog/article/${id}/collect/status`,
    method: 'get'
  })
}

export function getMyCollectedArticles() {
  return request({
    url: '/blog/article/collect',
    method: 'get'
  })
}