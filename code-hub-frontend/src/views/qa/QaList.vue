<template>
  <div class="qa-list-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-content">
        <div class="header-left">
          <h1 class="page-title">
            <span class="title-icon">💬</span>
            问答社区
          </h1>
          <p class="page-subtitle">在这里提问、回答，一起解决技术难题</p>
        </div>
        <div class="header-right">
          <a-button type="primary" size="large" @click="goAsk" class="ask-btn">
            <template #icon><plus-outlined /></template>
            发布问题
          </a-button>
        </div>
      </div>
    </div>

    <div class="page-body">
      <!-- 左侧内容 -->
      <div class="main-content">
        <!-- 筛选工具栏 -->
        <div class="filter-bar">
          <div class="filter-tabs">
            <span
              v-for="tab in sortTabs"
              :key="tab.value"
              :class="['tab-item', { active: currentSort === tab.value }]"
              @click="currentSort = tab.value; loadList()"
            >
              {{ tab.label }}
            </span>
          </div>
          <div class="filter-right">
            <a-input-search
              v-model:value="searchKeyword"
              placeholder="搜索问题..."
              style="width: 220px"
              @search="loadList"
              allow-clear
            />
          </div>
        </div>

        <!-- 问题列表 -->
        <a-spin :spinning="loading">
          <div class="question-list">
            <div v-if="questions.length === 0 && !loading" class="empty-state">
              <a-empty description="暂无问题，来发布第一个问题吧！" />
            </div>
            <div
              v-for="q in questions"
              :key="q.id"
              class="question-card"
              @click="goDetail(q.id)"
            >
              <!-- 左侧统计 -->
              <div class="question-stats">
                <div class="stat-item" :class="{ 'has-answer': q.answerCount > 0, 'is-solved': q.status === 2 }">
                  <span class="stat-num">{{ q.answerCount }}</span>
                  <span class="stat-label">回答</span>
                </div>
                <div class="stat-item">
                  <span class="stat-num">{{ q.views }}</span>
                  <span class="stat-label">浏览</span>
                </div>
              </div>

              <!-- 右侧内容 -->
              <div class="question-body">
                <div class="question-title">
                  <a-tag v-if="q.status === 2" color="success" class="solved-tag">已解决</a-tag>
                  <a-tag v-if="q.isTop === 1" color="red" class="top-tag">置顶</a-tag>
                  <a-tag v-if="q.bounty > 0" color="gold" class="bounty-tag">
                    🏆 {{ q.bounty }}积分悬赏
                  </a-tag>
                  <span class="title-text">{{ q.title }}</span>
                </div>
                <div class="question-meta">
                  <!-- 标签 -->
                  <div class="tag-list">
                    <a-tag
                      v-for="tag in (q.tags || '').split(',').filter((t: string) => t)"
                      :key="tag"
                      size="small"
                      class="q-tag"
                      @click.stop="filterByTag(tag)"
                    >{{ tag }}</a-tag>
                  </div>
                  <!-- 用户和时间 -->
                  <div class="meta-right">
                    <a-avatar :size="20" :src="q.user?.avatar" class="user-avatar">
                      {{ q.user?.nickname?.charAt(0) || q.user?.username?.charAt(0) }}
                    </a-avatar>
                    <span class="user-name">{{ q.user?.nickname || q.user?.username }}</span>
                    <span class="post-time">{{ formatTime(q.createTime) }}</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </a-spin>

        <!-- 分页 -->
        <div class="pagination-wrap" v-if="total > 0">
          <a-pagination
            v-model:current="currentPage"
            :total="total"
            :page-size="pageSize"
            show-quick-jumper
            @change="onPageChange"
          />
        </div>
      </div>

      <!-- 右侧边栏 -->
      <div class="sidebar">
        <!-- 分类筛选 -->
        <div class="sidebar-card">
          <h3 class="card-title">分类</h3>
          <div class="category-list">
            <div
              :class="['category-item', { active: !currentCategory }]"
              @click="currentCategory = null; loadList()"
            >
              <span>全部</span>
            </div>
            <div
              v-for="cat in categories"
              :key="cat.id"
              :class="['category-item', { active: currentCategory === cat.id }]"
              @click="currentCategory = cat.id; loadList()"
            >
              <span class="cat-icon">{{ cat.icon }}</span>
              <span>{{ cat.name }}</span>
            </div>
          </div>
        </div>

        <!-- 热门标签 -->
        <div class="sidebar-card">
          <h3 class="card-title">热门标签</h3>
          <div class="hot-tags">
            <a-tag
              v-for="tag in hotTags"
              :key="tag"
              class="hot-tag"
              @click="filterByTag(tag)"
            >{{ tag }}</a-tag>
          </div>
        </div>

        <!-- 提问指南 -->
        <div class="sidebar-card guide-card">
          <h3 class="card-title">提问指南</h3>
          <ul class="guide-list">
            <li>描述清楚问题背景和错误信息</li>
            <li>提供相关代码片段</li>
            <li>说明已尝试过的解决方案</li>
            <li>合理使用悬赏吸引更多关注</li>
          </ul>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { PlusOutlined } from '@ant-design/icons-vue'
import { getQuestionList } from '@/api/qa'
import dayjs from 'dayjs'
import relativeTime from 'dayjs/plugin/relativeTime'
import 'dayjs/locale/zh-cn'

dayjs.extend(relativeTime)
dayjs.locale('zh-cn')

const router = useRouter()
const loading = ref(false)
const questions = ref<any[]>([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(15)
const currentSort = ref('latest')
const searchKeyword = ref('')
const currentCategory = ref<number | null>(null)
const currentTag = ref('')

const sortTabs = [
  { label: '最新', value: 'latest' },
  { label: '热门', value: 'hot' },
  { label: '悬赏', value: 'bounty' },
  { label: '未回答', value: 'unanswered' }
]

// 模拟分类数据（实际从接口取）
const categories = ref([
  { id: 1, icon: '🎨', name: '前端开发' },
  { id: 2, icon: '⚙️', name: '后端开发' },
  { id: 3, icon: '🗄️', name: '数据库' },
  { id: 4, icon: '🚀', name: 'DevOps' },
  { id: 5, icon: '📱', name: '移动开发' },
  { id: 6, icon: '🧮', name: '算法' },
  { id: 7, icon: '🤖', name: '人工智能' }
])

const hotTags = ref(['Vue', 'React', 'Spring Boot', 'MySQL', 'Docker', 'Python', 'TypeScript', 'Go'])

async function loadList() {
  loading.value = true
  try {
    const res = await getQuestionList({
      page: currentPage.value,
      size: pageSize.value,
      categoryId: currentCategory.value,
      tag: currentTag.value || undefined,
      keyword: searchKeyword.value || undefined,
      sort: currentSort.value
    })
    if (res.code === 200) {
      questions.value = res.data?.list || []
      total.value = res.data?.total || 0
    }
  } catch (e) {
    console.error('加载问题列表失败', e)
  } finally {
    loading.value = false
  }
}

function onPageChange(page: number) {
  currentPage.value = page
  loadList()
}

function filterByTag(tag: string) {
  currentTag.value = tag
  currentPage.value = 1
  loadList()
}

function goAsk() {
  const token = localStorage.getItem('token')
  if (!token) {
    router.push('/auth/login')
    return
  }
  router.push('/qa/ask')
}

function goDetail(id: number) {
  router.push(`/qa/detail/${id}`)
}

function formatTime(time: string) {
  return dayjs(time).fromNow()
}

onMounted(() => {
  loadList()
})
</script>

<style scoped lang="scss">
.qa-list-page {
  min-height: 100vh;
  background: #0f0f1a;
}

.page-header {
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 100%);
  border-bottom: 1px solid rgba(102, 126, 234, 0.2);
  padding: 32px 0;

  .header-content {
    max-width: 1200px;
    margin: 0 auto;
    padding: 0 24px;
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .page-title {
    font-size: 28px;
    font-weight: 700;
    color: #fff;
    margin: 0;
    .title-icon { margin-right: 8px; }
  }

  .page-subtitle {
    color: rgba(255,255,255,0.5);
    margin: 6px 0 0;
    font-size: 14px;
  }

  .ask-btn {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    border: none;
    height: 42px;
    padding: 0 24px;
    font-size: 15px;
    font-weight: 600;
    border-radius: 8px;
  }
}

.page-body {
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px;
  display: flex;
  gap: 24px;
}

.main-content {
  flex: 1;
  min-width: 0;
}

.filter-bar {
  background: rgba(22, 33, 62, 0.8);
  border: 1px solid rgba(102, 126, 234, 0.15);
  border-radius: 12px;
  padding: 12px 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;

  .filter-tabs {
    display: flex;
    gap: 4px;
  }

  .tab-item {
    padding: 6px 16px;
    border-radius: 6px;
    cursor: pointer;
    color: rgba(255,255,255,0.6);
    font-size: 14px;
    transition: all 0.2s;

    &:hover { color: #fff; background: rgba(102, 126, 234, 0.15); }

    &.active {
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      color: #fff;
    }
  }
}

.question-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.question-card {
  background: rgba(22, 33, 62, 0.8);
  border: 1px solid rgba(102, 126, 234, 0.15);
  border-radius: 12px;
  padding: 16px 20px;
  display: flex;
  gap: 20px;
  cursor: pointer;
  transition: all 0.2s;

  &:hover {
    border-color: rgba(102, 126, 234, 0.5);
    transform: translateY(-1px);
    box-shadow: 0 4px 20px rgba(102, 126, 234, 0.1);
  }
}

.question-stats {
  display: flex;
  flex-direction: column;
  gap: 8px;
  align-items: center;
  min-width: 60px;

  .stat-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: 4px 10px;
    border-radius: 6px;
    border: 1px solid rgba(255,255,255,0.1);

    &.has-answer {
      border-color: rgba(82, 196, 26, 0.4);
      background: rgba(82, 196, 26, 0.1);
    }

    &.is-solved {
      border-color: rgba(82, 196, 26, 0.8);
      background: rgba(82, 196, 26, 0.2);
    }
  }

  .stat-num {
    font-size: 16px;
    font-weight: 700;
    color: #fff;
    line-height: 1;
  }

  .stat-label {
    font-size: 11px;
    color: rgba(255,255,255,0.4);
    margin-top: 2px;
  }
}

.question-body {
  flex: 1;
  min-width: 0;
}

.question-title {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 6px;
  margin-bottom: 8px;

  .title-text {
    font-size: 16px;
    font-weight: 600;
    color: #e0e0e0;
    flex: 1;
    &:hover { color: #667eea; }
  }

  .solved-tag, .top-tag, .bounty-tag {
    font-size: 12px;
    border-radius: 4px;
  }
}

.question-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 8px;

  .tag-list {
    display: flex;
    flex-wrap: wrap;
    gap: 4px;
  }

  .q-tag {
    background: rgba(102, 126, 234, 0.15);
    border: 1px solid rgba(102, 126, 234, 0.3);
    color: #667eea;
    cursor: pointer;
    &:hover { background: rgba(102, 126, 234, 0.25); }
  }

  .meta-right {
    display: flex;
    align-items: center;
    gap: 6px;
    font-size: 13px;
    color: rgba(255,255,255,0.4);
  }

  .user-avatar { background: #667eea; }
  .user-name { color: rgba(255,255,255,0.6); }
  .post-time { font-size: 12px; }
}

.pagination-wrap {
  margin-top: 24px;
  display: flex;
  justify-content: center;
}

// 侧边栏
.sidebar {
  width: 260px;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.sidebar-card {
  background: rgba(22, 33, 62, 0.8);
  border: 1px solid rgba(102, 126, 234, 0.15);
  border-radius: 12px;
  padding: 16px;

  .card-title {
    font-size: 15px;
    font-weight: 600;
    color: #e0e0e0;
    margin: 0 0 12px;
    padding-bottom: 8px;
    border-bottom: 1px solid rgba(102, 126, 234, 0.15);
  }
}

.category-list {
  display: flex;
  flex-direction: column;
  gap: 4px;

  .category-item {
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 7px 10px;
    border-radius: 8px;
    cursor: pointer;
    color: rgba(255,255,255,0.6);
    font-size: 14px;
    transition: all 0.2s;

    &:hover { background: rgba(102, 126, 234, 0.1); color: #e0e0e0; }
    &.active { background: rgba(102, 126, 234, 0.2); color: #667eea; font-weight: 600; }

    .cat-icon { font-size: 16px; }
  }
}

.hot-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;

  .hot-tag {
    background: rgba(102, 126, 234, 0.1);
    border: 1px solid rgba(102, 126, 234, 0.2);
    color: rgba(255,255,255,0.6);
    cursor: pointer;
    border-radius: 4px;
    &:hover { background: rgba(102, 126, 234, 0.25); color: #667eea; }
  }
}

.guide-card {
  .guide-list {
    padding-left: 16px;
    margin: 0;
    color: rgba(255,255,255,0.5);
    font-size: 13px;
    line-height: 2;
  }
}

.empty-state {
  padding: 60px 0;
  text-align: center;
  color: rgba(255,255,255,0.4);
}
</style>
