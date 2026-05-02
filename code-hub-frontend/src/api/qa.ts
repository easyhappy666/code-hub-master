import request from '@/api/axios'

// ==================== 问题相关 API ====================

export function getQuestionList(params: any) {
  return request({
    url: '/qa/question/list',
    method: 'get',
    params
  })
}

export function getQuestionDetail(id: number) {
  return request({
    url: `/qa/question/${id}`,
    method: 'get'
  })
}

export function createQuestion(data: any) {
  return request({
    url: '/qa/question',
    method: 'post',
    data
  })
}

export function updateQuestion(id: number, data: any) {
  return request({
    url: `/qa/question/${id}`,
    method: 'put',
    data
  })
}

export function deleteQuestion(id: number) {
  return request({
    url: `/qa/question/${id}`,
    method: 'delete'
  })
}

export function closeQuestion(id: number) {
  return request({
    url: `/qa/question/${id}/close`,
    method: 'post'
  })
}

export function getUserQuestions(userId: number, params: any) {
  return request({
    url: `/qa/question/user/${userId}`,
    method: 'get',
    params
  })
}

// ==================== 回答相关 API ====================

export function getAnswersByQuestion(questionId: number) {
  return request({
    url: `/qa/answer/question/${questionId}`,
    method: 'get'
  })
}

export function createAnswer(data: any) {
  return request({
    url: '/qa/answer',
    method: 'post',
    data
  })
}

export function updateAnswer(id: number, data: any) {
  return request({
    url: `/qa/answer/${id}`,
    method: 'put',
    data
  })
}

export function deleteAnswer(id: number) {
  return request({
    url: `/qa/answer/${id}`,
    method: 'delete'
  })
}

export function acceptBestAnswer(questionId: number, answerId: number) {
  return request({
    url: '/qa/answer/accept',
    method: 'post',
    params: { questionId, answerId }
  })
}

export function likeAnswer(id: number) {
  return request({
    url: `/qa/answer/${id}/like`,
    method: 'post'
  })
}

export function unlikeAnswer(id: number) {
  return request({
    url: `/qa/answer/${id}/like`,
    method: 'delete'
  })
}

// 问题点赞API

export function likeQuestion(id: number) {
  return request({
    url: `/qa/question/${id}/like`,
    method: 'post'
  })
}

export function checkQuestionLikeStatus(id: number) {
  return request({
    url: `/qa/question/${id}/like/status`,
    method: 'get'
  })
}
