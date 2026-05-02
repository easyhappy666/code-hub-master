<template>
  <div class="admin-layout">
    <!-- 侧边栏 -->
    <div class="admin-sidebar">
      <div class="admin-logo">
        <span class="logo-icon">⚙️</span>
        <span>管理后台</span>
      </div>
      <div class="admin-menu">
        <div 
          v-for="item in menuItems" 
          :key="item.key"
          class="menu-item"
          :class="{ active: activeMenu === item.key }"
          @click="activeMenu = item.key"
        >
          {{ item.icon }} {{ item.label }}
        </div>
      </div>
      <div class="admin-footer">
        <button class="logout-btn" @click="handleLogout">退出登录</button>
      </div>
    </div>

    <!-- 主内容区 -->
    <div class="admin-main">
      <!-- 用户管理 -->
      <div v-if="activeMenu === 'users'" class="content-section">
        <div class="section-header">
          <h2>用户管理</h2>
        </div>
        <div class="search-bar">
          <input v-model="userSearch" placeholder="搜索用户..." @keyup.enter="loadUsers" />
          <select v-model="userStatus">
            <option :value="null">全部状态</option>
            <option :value="1">正常</option>
            <option :value="0">禁用</option>
          </select>
          <button @click="loadUsers">搜索</button>
        </div>
        <div class="data-table">
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>用户名</th>
                <th>昵称</th>
                <th>邮箱</th>
                <th>VIP</th>
                <th>积分</th>
                <th>状态</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="user in users" :key="user.id">
                <td>{{ user.id }}</td>
                <td>{{ user.username }}</td>
                <td>{{ user.nickname }}</td>
                <td>{{ user.email }}</td>
                <td>
                  <span v-if="user.isVip" class="vip-tag">VIP</span>
                  <span v-else>-</span>
                </td>
                <td>{{ user.score || 0 }}</td>
                <td>
                  <span :class="user.status === 1 ? 'status-active' : 'status-disabled'">
                    {{ user.status === 1 ? '正常' : '禁用' }}
                  </span>
                </td>
                <td>
                  <button @click="showUserDetail(user)">详情</button>
                  <button @click="toggleUserStatus(user)">
                    {{ user.status === 1 ? '禁用' : '启用' }}
                  </button>
                  <button @click="showScoreModal(user)">积分</button>
                </td>
              </tr>
            </tbody>
          </table>
          <div class="pagination">
            <button @click="userPage--" :disabled="userPage <= 1">上一页</button>
            <span>第 {{ userPage }} 页</span>
            <button @click="userPage++">下一页</button>
          </div>
        </div>
      </div>

      <!-- 内容审核 -->
      <div v-if="activeMenu === 'content'" class="content-section">
        <div class="section-header">
          <h2>内容审核</h2>
          <div class="tabs">
            <button :class="{ active: contentTab === 'reports' }" @click="contentTab = 'reports'">举报列表</button>
            <button :class="{ active: contentTab === 'questions' }" @click="contentTab = 'questions'">问题管理</button>
            <button :class="{ active: contentTab === 'answers' }" @click="contentTab = 'answers'">回答管理</button>
            <button :class="{ active: contentTab === 'articles' }" @click="contentTab = 'articles'">文章管理</button>
          </div>
        </div>

        <!-- 举报列表 -->
        <div v-if="contentTab === 'reports'" class="data-table">
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>举报类型</th>
                <th>目标ID</th>
                <th>原因</th>
                <th>状态</th>
                <th>时间</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="report in reports" :key="report.id">
                <td>{{ report.id }}</td>
                <td>{{ report.targetType }}</td>
                <td>{{ report.targetId }}</td>
                <td>{{ report.reason }}</td>
                <td>
                  <span :class="'status-' + report.status">
                    {{ ['待处理', '已处理', '已驳回'][report.status] }}
                  </span>
                </td>
                <td>{{ formatDate(report.createdAt) }}</td>
                <td>
                  <button v-if="report.status === 0" @click="handleReport(report, 1)">删除</button>
                  <button v-if="report.status === 0" @click="handleReport(report, 2)">忽略</button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>

        <!-- 问题管理 -->
        <div v-if="contentTab === 'questions'" class="data-table">
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>标题</th>
                <th>作者</th>
                <th>状态</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="q in questions" :key="q.id">
                <td>{{ q.id }}</td>
                <td>{{ q.title }}</td>
                <td>{{ q.nickname || q.username }}</td>
                <td>{{ q.status }}</td>
                <td>
                  <button @click="deleteContent('questions', q.id)">删除</button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>

        <!-- 回答管理 -->
        <div v-if="contentTab === 'answers'" class="data-table">
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>问题ID</th>
                <th>内容</th>
                <th>作者</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="a in answers" :key="a.id">
                <td>{{ a.id }}</td>
                <td>{{ a.questionId }}</td>
                <td>{{ a.content?.substring(0, 50) }}...</td>
                <td>{{ a.nickname || a.username }}</td>
                <td>
                  <button @click="deleteContent('answers', a.id)">删除</button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>

        <!-- 文章管理 -->
        <div v-if="contentTab === 'articles'" class="data-table">
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>标题</th>
                <th>作者</th>
                <th>分类</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="a in articles" :key="a.id">
                <td>{{ a.id }}</td>
                <td>{{ a.title }}</td>
                <td>{{ a.nickname || a.username }}</td>
                <td>{{ a.categoryName }}</td>
                <td>
                  <button @click="deleteContent('articles', a.id)">删除</button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>

      <!-- 数据统计 -->
      <div v-if="activeMenu === 'stats'" class="content-section">
        <div class="section-header">
          <h2>数据统计</h2>
        </div>
        <div class="stats-cards">
          <div class="stat-card">
            <div class="stat-label">用户总数</div>
            <div class="stat-value">{{ stats.userCount }}</div>
          </div>
          <div class="stat-card">
            <div class="stat-label">VIP用户</div>
            <div class="stat-value">{{ stats.vipCount }}</div>
          </div>
          <div class="stat-card">
            <div class="stat-label">问题总数</div>
            <div class="stat-value">{{ stats.questionCount }}</div>
          </div>
          <div class="stat-card">
            <div class="stat-label">回答总数</div>
            <div class="stat-value">{{ stats.answerCount }}</div>
          </div>
          <div class="stat-card">
            <div class="stat-label">文章总数</div>
            <div class="stat-value">{{ stats.articleCount }}</div>
          </div>
          <div class="stat-card">
            <div class="stat-label">今日新增</div>
            <div class="stat-value">{{ stats.todayNewUsers }}</div>
          </div>
        </div>

        <div class="ranking-section">
          <h3>积分排行榜</h3>
          <div class="ranking-list">
            <div v-for="(item, idx) in scoreRanking" :key="item.userId" class="ranking-item">
              <span class="rank-num">{{ idx + 1 }}</span>
              <img v-if="item.avatar" :src="item.avatar" class="rank-avatar" />
              <span class="rank-name">{{ item.nickname || item.username }}</span>
              <span class="rank-score">{{ item.score }} 积分</span>
              <span v-if="item.isVip" class="vip-tag">VIP</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 用户详情弹窗 -->
    <div v-if="showDetail" class="modal" @click.self="showDetail = false">
      <div class="modal-content">
        <h3>用户详情</h3>
        <div class="detail-info">
          <p><strong>ID:</strong> {{ currentUser.id }}</p>
          <p><strong>用户名:</strong> {{ currentUser.username }}</p>
          <p><strong>昵称:</strong> {{ currentUser.nickname }}</p>
          <p><strong>邮箱:</strong> {{ currentUser.email }}</p>
          <p><strong>手机:</strong> {{ currentUser.phone }}</p>
          <p><strong>VIP:</strong> {{ currentUser.isVip ? '是' : '否' }}</p>
          <p><strong>积分:</strong> {{ currentUser.score }}</p>
          <p><strong>状态:</strong> {{ currentUser.status === 1 ? '正常' : '禁用' }}</p>
          <p><strong>注册时间:</strong> {{ formatDate(currentUser.createdAt) }}</p>
        </div>
        <button class="close-btn" @click="showDetail = false">关闭</button>
      </div>
    </div>

    <!-- 积分修改弹窗 -->
    <div v-if="showScoreModal" class="modal" @click.self="showScoreModal = false">
      <div class="modal-content">
        <h3>修改积分</h3>
        <p>用户: {{ currentUser.nickname || currentUser.username }}</p>
        <p>当前积分: {{ currentUser.score }}</p>
        <input v-model.number="newScore" type="number" placeholder="新积分" />
        <div class="modal-actions">
          <button @click="updateScore">确定</button>
          <button class="cancel" @click="showScoreModal = false">取消</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import { message } from 'ant-design-vue'
import { useRouter } from 'vue-router'
import { adminGetUsers, adminUpdateUserStatus, adminResetScore, adminGetReports, adminHandleReport, adminDeleteContent, adminGetStats, adminGetScoreRanking, adminLogin, adminGetQuestions, adminGetAnswers, adminGetArticles } from '@/api/admin'

const router = useRouter()

const activeMenu = ref('users')
const menuItems = [
  { key: 'users', label: '用户管理', icon: '👥' },
  { key: 'content', label: '内容审核', icon: '📝' },
  { key: 'stats', label: '数据统计', icon: '📊' },
]

// 用户管理
const users = ref<any[]>([])
const userSearch = ref('')
const userStatus = ref<number | null>(null)
const userPage = ref(1)
const showDetail = ref(false)
const currentUser = ref<any>({})
const showScoreModal = ref(false)
const newScore = ref(0)

// 内容审核
const contentTab = ref('reports')
const reports = ref<any[]>([])
const questions = ref<any[]>([])
const answers = ref<any[]>([])
const articles = ref<any[]>([])

// 统计
const stats = ref<any>({})
const scoreRanking = ref<any[]>([])

const formatDate = (date: string) => {
  if (!date) return '-'
  return new Date(date).toLocaleString('zh-CN')
}

const loadUsers = async () => {
  const res = await adminGetUsers({ 
    keyword: userSearch.value || undefined, 
    status: userStatus.value,
    page: userPage.value 
  })
  if (res.code === 200) users.value = res.data?.list || []
}

const showUserDetail = (user: any) => {
  currentUser.value = user
  showDetail.value = true
}

const toggleUserStatus = async (user: any) => {
  const newStatus = user.status === 1 ? 0 : 1
  await adminUpdateUserStatus(user.id, newStatus)
  message.success(newStatus === 1 ? '已启用' : '已禁用')
  loadUsers()
}

const showScoreModalFn = (user: any) => {
  currentUser.value = user
  newScore.value = user.score || 0
  showScoreModal.value = true
}

const updateScore = async () => {
  await adminResetScore(currentUser.value.id, newScore.value)
  message.success('积分修改成功')
  showScoreModal.value = false
  loadUsers()
}

const loadReports = async () => {
  const res = await adminGetReports()
  if (res.code === 200) reports.value = res.data?.list || []
}

const loadQuestions = async () => {
  const res = await adminGetQuestions()
  if (res.code === 200) questions.value = res.data?.list || []
}

const loadAnswers = async () => {
  const res = await adminGetAnswers()
  if (res.code === 200) answers.value = res.data?.list || []
}

const loadArticles = async () => {
  const res = await adminGetArticles()
  if (res.code === 200) articles.value = res.data?.list || []
}

const handleReport = async (report: any, result: number) => {
  await adminHandleReport(report.id, result)
  message.success(result === 1 ? '已删除内容' : '已忽略')
  loadReports()
}

const loadStats = async () => {
  const res = await adminGetStats()
  if (res.code === 200) stats.value = res.data || {}
}

const loadRanking = async () => {
  const res = await adminGetScoreRanking()
  if (res.code === 200) scoreRanking.value = res.data || []
}

const deleteContent = async (type: string, id: number) => {
  if (!confirm('确定删除？')) return
  await adminDeleteContent(type, id)
  message.success('删除成功')
}

const handleLogout = () => {
  localStorage.removeItem('adminToken')
  router.push('/admin/login')
}

watch(activeMenu, async (val) => {
  if (val === 'users') loadUsers()
  if (val === 'content') loadReports()
  if (val === 'stats') { loadStats(); loadRanking() }
})

watch(contentTab, async (val) => {
  if (val === 'reports') loadReports()
  if (val === 'questions') loadQuestions()
  if (val === 'answers') loadAnswers()
  if (val === 'articles') loadArticles()
})

onMounted(() => {
  // 检查登录
  const token = localStorage.getItem('adminToken')
  if (!token) {
    router.push('/admin/login')
    return
  }
  loadUsers()
})
</script>

<style scoped>
.admin-layout {
  display: flex;
  min-height: 100vh;
  background: #0a0a1a;
}

.admin-sidebar {
  width: 220px;
  background: #12122a;
  border-right: 1px solid #2a2a4a;
  display: flex;
  flex-direction: column;
}

.admin-logo {
  padding: 20px;
  font-size: 18px;
  color: #fff;
  border-bottom: 1px solid #2a2a4a;
  display: flex;
  align-items: center;
  gap: 8px;
}

.logo-icon {
  font-size: 24px;
}

.admin-menu {
  flex: 1;
  padding: 20px 0;
}

.menu-item {
  padding: 14px 20px;
  color: #aaa;
  cursor: pointer;
  transition: all 0.2s;
}

.menu-item:hover {
  background: #1a1a2e;
  color: #fff;
}

.menu-item.active {
  background: #1a1a2e;
  color: #ffd700;
  border-left: 3px solid #ffd700;
}

.admin-footer {
  padding: 20px;
  border-top: 1px solid #2a2a4a;
}

.logout-btn {
  width: 100%;
  padding: 10px;
  background: #2a2a4a;
  border: none;
  border-radius: 6px;
  color: #fff;
  cursor: pointer;
}

.admin-main {
  flex: 1;
  padding: 24px;
  overflow-y: auto;
}

.section-header {
  margin-bottom: 24px;
}

.section-header h2 {
  color: #fff;
  font-size: 24px;
}

.search-bar {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
}

.search-bar input, .search-bar select {
  padding: 8px 12px;
  background: #1a1a2e;
  border: 1px solid #2a2a4a;
  border-radius: 6px;
  color: #fff;
}

.search-bar button {
  padding: 8px 20px;
  background: #ffd700;
  border: none;
  border-radius: 6px;
  color: #000;
  cursor: pointer;
}

.data-table {
  background: #1a1a2e;
  border-radius: 12px;
  overflow: hidden;
}

table {
  width: 100%;
  border-collapse: collapse;
}

th, td {
  padding: 14px 16px;
  text-align: left;
  border-bottom: 1px solid #2a2a4a;
}

th {
  background: #12122a;
  color: #aaa;
  font-weight: 500;
}

td {
  color: #ccc;
}

table button {
  padding: 4px 12px;
  background: #2a2a4a;
  border: none;
  border-radius: 4px;
  color: #fff;
  cursor: pointer;
  margin-right: 8px;
}

table button:hover {
  background: #3a3a5a;
}

.pagination {
  padding: 16px;
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 16px;
}

.pagination button {
  padding: 8px 16px;
  background: #2a2a4a;
  border: none;
  border-radius: 6px;
  color: #fff;
  cursor: pointer;
}

.status-active { color: #52c41a; }
.status-disabled { color: #ff4d4f; }
.status-0 { color: #faad14; }
.status-1 { color: #52c41a; }
.status-2 { color: #666; }

.vip-tag {
  background: linear-gradient(135deg, #ffd700, #ffaa00);
  color: #000;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.tabs {
  display: flex;
  gap: 12px;
  margin-top: 16px;
}

.tabs button {
  padding: 8px 16px;
  background: #1a1a2e;
  border: 1px solid #2a2a4a;
  border-radius: 6px;
  color: #aaa;
  cursor: pointer;
}

.tabs button.active {
  background: #ffd700;
  color: #000;
  border-color: #ffd700;
}

.stats-cards {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
  margin-bottom: 32px;
}

.stat-card {
  background: #1a1a2e;
  border: 1px solid #2a2a4a;
  border-radius: 12px;
  padding: 24px;
  text-align: center;
}

.stat-label {
  color: #888;
  font-size: 14px;
  margin-bottom: 8px;
}

.stat-value {
  color: #ffd700;
  font-size: 32px;
  font-weight: 700;
}

.ranking-section {
  background: #1a1a2e;
  border: 1px solid #2a2a4a;
  border-radius: 12px;
  padding: 24px;
}

.ranking-section h3 {
  color: #fff;
  margin-bottom: 16px;
}

.ranking-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.ranking-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: #12122a;
  border-radius: 8px;
}

.rank-num {
  width: 28px;
  height: 28px;
  background: #ffd700;
  color: #000;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  font-size: 14px;
}

.rank-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
}

.rank-name {
  flex: 1;
  color: #fff;
}

.rank-score {
  color: #ffd700;
  font-weight: 600;
}

.modal {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.7);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 100;
}

.modal-content {
  background: #1a1a2e;
  border: 1px solid #2a2a4a;
  border-radius: 12px;
  padding: 24px;
  min-width: 400px;
  color: #fff;
}

.modal-content h3 {
  margin-bottom: 16px;
}

.modal-content p {
  margin: 8px 0;
  color: #aaa;
}

.modal-content input {
  width: 100%;
  padding: 10px;
  margin: 16px 0;
  background: #12122a;
  border: 1px solid #2a2a4a;
  border-radius: 6px;
  color: #fff;
}

.modal-actions {
  display: flex;
  gap: 12px;
  margin-top: 16px;
}

.modal-actions button {
  flex: 1;
  padding: 10px;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  background: #ffd700;
  color: #000;
}

.modal-actions button.cancel {
  background: #2a2a4a;
  color: #fff;
}

.close-btn {
  margin-top: 16px;
  width: 100%;
  padding: 10px;
  background: #2a2a4a;
  border: none;
  border-radius: 6px;
  color: #fff;
  cursor: pointer;
}

.detail-info p {
  margin: 8px 0;
  color: #ccc;
}

.detail-info strong {
  color: #888;
}
</style>