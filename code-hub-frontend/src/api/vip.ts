import request from './axios'

// 获取VIP套餐列表
export function getVipPackages() {
  return request.get('/vip/package/list')
}

// 获取套餐详情
export function getVipPackageDetail(id: number) {
  return request.get(`/vip/package/${id}`)
}

// 获取当前用户VIP状态
export function getVipStatus() {
  return request.get('/user/vip/status')
}

// 开通/续费VIP
export function purchaseVip(packageId: number) {
  return request.post('/user/vip/purchase', null, { params: { packageId } })
}

// 获取当前用户积分
export function getCurrentScore() {
  return request.get('/score/current')
}

// 获取积分记录
export function getScoreRecords(params?: { type?: number; page?: number; size?: number }) {
  return request.get('/score/records', { params })
}

// 签到
export function signIn() {
  return request.post('/score/signin')
}