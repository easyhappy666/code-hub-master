<template>
  <div class="vip-page">
    <div class="vip-header">
      <h1>开通 VIP 会员</h1>
      <p>解锁专属特权，提升社区体验</p>
    </div>

    <!-- VIP状态 -->
    <div v-if="isLoggedIn" class="vip-status-card">
      <div class="status-info">
        <span class="label">当前状态：</span>
        <span v-if="vipStatus.isVip" class="vip-badge">
          <span class="vip-icon">👑</span>
          VIP会员
          <span class="expire-time">有效期至：{{ formatDate(vipStatus.expireTime) }}</span>
        </span>
        <span v-else class="normal-badge">普通用户</span>
      </div>
      <div v-if="vipStatus.isVip && vipStatus.remainingDays > 0" class="remaining-days">
        剩余 {{ vipStatus.remainingDays }} 天
      </div>
    </div>

    <!-- VIP套餐列表 -->
    <div class="packages-grid">
      <div 
        v-for="pkg in packages" 
        :key="pkg.id" 
        class="package-card"
        :class="{ recommended: pkg.sortOrder === 2 }"
      >
        <div v-if="pkg.sortOrder === 2" class="recommended-badge">推荐</div>
        <div class="package-icon">{{ pkg.icon }}</div>
        <h3 class="package-name">{{ pkg.name }}</h3>
        <p class="package-desc">{{ pkg.description }}</p>
        <div class="package-price">
          <span class="price">¥{{ pkg.price }}</span>
          <span class="duration">/{{ pkg.durationDays }}天</span>
        </div>
        <ul class="benefits-list">
          <li v-for="(benefit, idx) in parseBenefits(pkg.benefits)" :key="idx">
            ✓ {{ benefit }}
          </li>
        </ul>
        <button class="buy-btn" @click="handlePurchase(pkg.id)">
          立即开通
        </button>
      </div>
    </div>

    <!-- 积分签到 -->
    <div class="score-section">
      <div class="score-card">
        <h3>💰 我的积分</h3>
        <div class="score-value">{{ userScore }}</div>
        <button class="signin-btn" @click="handleSignIn" :disabled="signedToday">
          {{ signedToday ? '今日已签到' : '签到领积分' }}
        </button>
      </div>
      <div class="score-records">
        <h3>积分记录</h3>
        <div class="records-list">
          <div 
            v-for="record in scoreRecords" 
            :key="record.id" 
            class="record-item"
          >
            <span class="record-reason">{{ record.reason }}</span>
            <span class="record-score" :class="{ gain: record.type === 1, consume: record.type === 2 }">
              {{ record.type === 1 ? '+' : '-' }}{{ record.score }}
            </span>
            <span class="record-time">{{ formatTime(record.createdAt) }}</span>
          </div>
          <div v-if="scoreRecords.length === 0" class="no-records">暂无记录</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { message } from 'ant-design-vue'
import { getVipPackages, getVipStatus, purchaseVip, getCurrentScore, getScoreRecords, signIn } from '@/api/vip'
import { useUserStore } from '@/stores'
import { useRouter } from 'vue-router'

const userStore = useUserStore()
const router = useRouter()

const isLoggedIn = computed(() => userStore.isLoggedIn)
const packages = ref<any[]>([])
const vipStatus = ref<any>({ isVip: false, isSuperVip: false, expireTime: null, remainingDays: 0 })
const userScore = ref(0)
const scoreRecords = ref<any[]>([])
const signedToday = ref(false)

const parseBenefits = (benefits: string) => {
  try {
    return JSON.parse(benefits)
  } catch {
    return []
  }
}

const formatDate = (date: string) => {
  if (!date) return ''
  return new Date(date).toLocaleDateString('zh-CN')
}

const formatTime = (time: string) => {
  if (!time) return ''
  return new Date(time).toLocaleString('zh-CN', { month: 'numeric', day: 'numeric', hour: '2-digit', minute: '2-digit' })
}

const loadPackages = async () => {
  const res = await getVipPackages()
  if (res.code === 200) packages.value = res.data || []
}

const loadVipStatus = async () => {
  try {
    const res = await getVipStatus()
    if (res.code === 200) vipStatus.value = res.data || {}
  } catch {}
}

const loadScore = async () => {
  try {
    const res = await getCurrentScore()
    if (res.code === 200) userScore.value = res.data?.score || 0
  } catch {}
}

const loadScoreRecords = async () => {
  try {
    const res = await getScoreRecords({ page: 1, size: 20 })
    if (res.code === 200) scoreRecords.value = res.data?.list || []
  } catch {}
}

const handlePurchase = async (packageId: number) => {
  if (!isLoggedIn.value) {
    message.warning('请先登录')
    router.push('/auth/login')
    return
  }
  try {
    const res = await purchaseVip(packageId)
    if (res.code === 200) {
      message.success('VIP开通成功！')
      await loadVipStatus()
    } else {
      message.error(res.message || '开通失败')
    }
  } catch {
    message.error('开通失败，请稍后重试')
  }
}

const handleSignIn = async () => {
  if (!isLoggedIn.value) {
    message.warning('请先登录')
    router.push('/auth/login')
    return
  }
  try {
    const res = await signIn()
    if (res.code === 200) {
      message.success(res.data?.message || '签到成功！')
      userScore.value = res.data?.score || 0
      signedToday.value = true
      await loadScoreRecords()
    }
  } catch {}
}

onMounted(async () => {
  await loadPackages()
  if (isLoggedIn.value) {
    await Promise.all([loadVipStatus(), loadScore(), loadScoreRecords()])
    // 检查今天是否已签到
    const today = new Date().toDateString()
    signedToday.value = scoreRecords.value.some(r => 
      r.reason === '每日签到' && new Date(r.createdAt).toDateString() === today
    )
  }
})
</script>

<style scoped>
.vip-page {
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px;
}

.vip-header {
  text-align: center;
  margin-bottom: 40px;
}

.vip-header h1 {
  font-size: 32px;
  color: #fff;
  margin-bottom: 8px;
}

.vip-header p {
  color: #999;
  font-size: 16px;
}

.vip-status-card {
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 100%);
  border: 1px solid #ffd700;
  border-radius: 12px;
  padding: 20px 24px;
  margin-bottom: 32px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.status-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.label {
  color: #999;
}

.vip-badge {
  color: #ffd700;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 4px;
}

.vip-icon {
  font-size: 18px;
}

.expire-time {
  color: #888;
  font-size: 12px;
  font-weight: normal;
  margin-left: 8px;
}

.normal-badge {
  color: #666;
}

.remaining-days {
  color: #ffd700;
  font-size: 14px;
}

.packages-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
  margin-bottom: 40px;
}

.package-card {
  background: #1a1a2e;
  border: 1px solid #2a2a4a;
  border-radius: 16px;
  padding: 24px;
  text-align: center;
  position: relative;
  transition: transform 0.2s, box-shadow 0.2s;
}

.package-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.3);
}

.package-card.recommended {
  border-color: #ffd700;
  box-shadow: 0 0 20px rgba(255, 215, 0, 0.2);
}

.recommended-badge {
  position: absolute;
  top: -12px;
  left: 50%;
  transform: translateX(-50%);
  background: linear-gradient(135deg, #ffd700, #ffaa00);
  color: #000;
  padding: 4px 16px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 600;
}

.package-icon {
  font-size: 48px;
  margin-bottom: 12px;
}

.package-name {
  font-size: 20px;
  color: #fff;
  margin-bottom: 8px;
}

.package-desc {
  color: #888;
  font-size: 14px;
  margin-bottom: 16px;
}

.package-price {
  margin-bottom: 20px;
}

.price {
  font-size: 32px;
  color: #ffd700;
  font-weight: 700;
}

.duration {
  color: #666;
  font-size: 14px;
}

.benefits-list {
  list-style: none;
  padding: 0;
  margin: 0 0 24px 0;
  text-align: left;
}

.benefits-list li {
  color: #aaa;
  font-size: 14px;
  padding: 6px 0;
}

.buy-btn {
  width: 100%;
  padding: 12px;
  background: linear-gradient(135deg, #ffd700, #ffaa00);
  border: none;
  border-radius: 8px;
  color: #000;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: opacity 0.2s;
}

.buy-btn:hover {
  opacity: 0.9;
}

.score-section {
  display: grid;
  grid-template-columns: 300px 1fr;
  gap: 24px;
}

.score-card {
  background: #1a1a2e;
  border: 1px solid #2a2a4a;
  border-radius: 12px;
  padding: 24px;
  text-align: center;
}

.score-card h3 {
  color: #fff;
  margin-bottom: 16px;
}

.score-value {
  font-size: 48px;
  color: #ffd700;
  font-weight: 700;
  margin-bottom: 16px;
}

.signin-btn {
  padding: 10px 32px;
  background: #2a2a4a;
  border: 1px solid #ffd700;
  border-radius: 8px;
  color: #ffd700;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s;
}

.signin-btn:hover:not(:disabled) {
  background: #ffd700;
  color: #000;
}

.signin-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.score-records {
  background: #1a1a2e;
  border: 1px solid #2a2a4a;
  border-radius: 12px;
  padding: 24px;
}

.score-records h3 {
  color: #fff;
  margin-bottom: 16px;
}

.records-list {
  max-height: 300px;
  overflow-y: auto;
}

.record-item {
  display: flex;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #2a2a4a;
}

.record-reason {
  flex: 1;
  color: #aaa;
}

.record-score {
  font-weight: 600;
  margin-right: 16px;
}

.record-score.gain {
  color: #52c41a;
}

.record-score.consume {
  color: #ff4d4f;
}

.record-time {
  color: #666;
  font-size: 12px;
}

.no-records {
  color: #666;
  text-align: center;
  padding: 40px;
}

@media (max-width: 768px) {
  .packages-grid {
    grid-template-columns: 1fr;
  }
  
  .score-section {
    grid-template-columns: 1fr;
  }
}
</style>