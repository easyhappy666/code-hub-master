<template>
  <div class="qa-detail-page">
    <div class="detail-container">
      <!-- 返回 -->
      <div class="breadcrumb">
        <a-button type="text" @click="$router.push('/qa')" class="back-link">
          <arrow-left-outlined /> 返回问答社区
        </a-button>
      </div>

      <a-spin :spinning="loading">
        <div v-if="question" class="detail-layout">
          <!-- 左侧主内容 -->
          <div class="main-col">
            <!-- 问题区 -->
            <div class="question-section">
              <div class="question-header">
                <div class="status-badges">
                  <a-tag v-if="question.status === 2" color="success">✅ 已解决</a-tag>
                  <a-tag v-else-if="question.status === 0" color="default">已关闭</a-tag>
                  <a-tag v-else color="processing">开放中</a-tag>
                  <a-tag v-if="question.bounty > 0" color="gold">🏆 {{ question.bounty }} 积分悬赏</a-tag>
                </div>
                <h1 class="question-title">{{ question.title }}</h1>
                <div class="question-meta">
                  <a-avatar :size="28" :src="question.user?.avatar" class="user-avatar">
                    {{ question.user?.nickname?.charAt(0) }}
                  </a-avatar>
                  <span class="user-name">{{ question.user?.nickname || question.user?.username }}</span>
                  <span class="divider">·</span>
                  <span>{{ formatTime(question.createTime) }}</span>
                  <span class="divider">·</span>
                  <eye-outlined />
                  <span>{{ question.views }} 浏览</span>
                  <span class="divider">·</span>
                  <message-outlined />
                  <span>{{ question.answerCount }} 回答</span>
                </div>
              </div>

              <!-- 问题内容 -->
              <div class="markdown-body" v-html="renderedContent"></div>

              <!-- 标签 -->
              <div class="question-tags" v-if="question.tags">
                <a-tag
                  v-for="tag in question.tags.split(',').filter((t: string) => t)"
                  :key="tag"
                  class="q-tag"
                >{{ tag }}</a-tag>
              </div>

              <!-- 问题点赞 -->
              <div class="question-like">
                <div class="like-btn" @click="likeQuestion">
                  <like-outlined :class="{ liked: questionLiked }" />
                  <span>{{ question.likes || 0 }}</span>
                </div>
              </div>

              <!-- 操作按钮（问题提问者） -->
              <div class="question-actions" v-if="isAuthor && question.status !== 2">
                <a-button size="small" @click="closeQuestion">关闭问题</a-button>
              </div>
            </div>

            <!-- 回答列表 -->
            <div class="answers-section">
              <h2 class="section-title">
                {{ answers.length }} 个回答
                <span v-if="question.status === 2" class="solved-hint">（已采纳最佳答案）</span>
              </h2>

              <div v-if="answers.length === 0" class="no-answers">
                <a-empty description="暂无回答，成为第一个回答者！" />
              </div>

              <div
                v-for="answer in answers"
                :key="answer.id"
                :class="['answer-card', { 'best-answer': answer.isBest === 1 }]"
              >
                <!-- 最佳答案标记 -->
                <div v-if="answer.isBest === 1" class="best-badge">
                  ✅ 最佳答案
                </div>

                <!-- 回答头部 -->
                <div class="answer-header">
                  <a-avatar :size="32" :src="answer.user?.avatar" class="user-avatar">
                    {{ answer.user?.nickname?.charAt(0) }}
                  </a-avatar>
                  <div class="answer-meta">
                    <span class="answerer-name">{{ answer.user?.nickname || answer.user?.username }}</span>
                    <span class="answer-time">{{ formatTime(answer.createTime) }}</span>
                  </div>
                </div>

                <!-- 回答内容 -->
                <div class="markdown-body" v-html="renderMd(answer.content)"></div>

                <!-- 回答操作 -->
                <div class="answer-actions">
                  <div class="like-btn" @click="likeAns(answer)">
                    <like-outlined :class="{ liked: answer.liked }" />
                    <span>{{ answer.likes }}</span>
                  </div>
                  <!-- 提问者可以采纳最佳答案 -->
                  <a-button
                    v-if="isAuthor && question.status !== 2 && answer.isBest !== 1"
                    type="primary"
                    size="small"
                    class="accept-btn"
                    @click="acceptAnswer(answer.id)"
                  >
                    ✅ 采纳为最佳答案
                  </a-button>
                </div>
              </div>
            </div>

            <!-- 写回答 -->
            <div class="write-answer" v-if="question.status === 1">
              <h2 class="section-title">写下你的回答</h2>
              <div v-if="!isLoggedIn" class="login-tip">
                <a-alert
                  type="info"
                  show-icon
                  message="请登录后回答问题"
                  :action="h('a', { onClick: () => $router.push('/auth/login') }, '去登录')"
                />
              </div>
              <div v-else class="answer-form">
                <a-textarea
                  v-model:value="answerContent"
                  :rows="8"
                  placeholder="在这里写下你的回答（支持 Markdown 格式）"
                  class="answer-textarea"
                />
                <div class="answer-form-actions">
                  <span class="markdown-tip">支持 Markdown 格式</span>
                  <a-button
                    type="primary"
                    :loading="submittingAnswer"
                    @click="submitAnswer"
                    class="submit-ans-btn"
                  >
                    提交回答
                  </a-button>
                </div>
              </div>
            </div>

            <div v-else-if="question.status === 2" class="solved-hint-box">
              <a-alert type="success" show-icon message="该问题已解决，无法再回答。如有新思路，可以参考已有回答或发布新问题。" />
            </div>
          </div>

          <!-- 右侧边栏 -->
          <div class="side-col">
            <div class="side-card">
              <h3 class="card-title">问题信息</h3>
              <div class="info-item">
                <span class="info-label">状态</span>
                <a-tag v-if="question.status === 2" color="success">已解决</a-tag>
                <a-tag v-else-if="question.status === 1" color="processing">开放中</a-tag>
                <a-tag v-else>已关闭</a-tag>
              </div>
              <div class="info-item" v-if="question.bounty > 0">
                <span class="info-label">悬赏</span>
                <span class="bounty-value">🏆 {{ question.bounty }} 积分</span>
              </div>
              <div class="info-item">
                <span class="info-label">浏览</span>
                <span class="info-value">{{ question.views }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">回答</span>
                <span class="info-value">{{ question.answerCount }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">发布于</span>
                <span class="info-value">{{ formatDate(question.createTime) }}</span>
              </div>
            </div>

            <!-- 提问者信息 -->
            <div class="side-card" v-if="question.user">
              <h3 class="card-title">提问者</h3>
              <div class="asker-info">
                <a-avatar :size="48" :src="question.user?.avatar">
                  {{ question.user?.nickname?.charAt(0) }}
                </a-avatar>
                <div class="asker-meta">
                  <div class="asker-name">{{ question.user?.nickname || question.user?.username }}</div>
                  <div class="asker-bio">{{ question.user?.bio || '暂无简介' }}</div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </a-spin>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, h } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ArrowLeftOutlined, EyeOutlined, MessageOutlined, LikeOutlined } from '@ant-design/icons-vue'
import { message } from 'ant-design-vue'
import { getQuestionDetail, closeQuestion as closeQuestionApi, likeQuestion as likeQuestionApi, checkQuestionLikeStatus } from '@/api/qa'
import { getAnswersByQuestion, createAnswer, acceptBestAnswer, likeAnswer } from '@/api/qa'
import dayjs from 'dayjs'
import relativeTime from 'dayjs/plugin/relativeTime'
import 'dayjs/locale/zh-cn'
import MarkdownIt from 'markdown-it'

dayjs.extend(relativeTime)
dayjs.locale('zh-cn')

const md = new MarkdownIt({ html: false, linkify: true, typographer: true })

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const question = ref<any>(null)
const answers = ref<any[]>([])
const answerContent = ref('')
const submittingAnswer = ref(false)
const questionLiked = ref(false)

const isLoggedIn = computed(() => !!localStorage.getItem('token'))

const currentUserId = computed(() => {
  try {
    const userStr = localStorage.getItem('userInfo')
    return userStr ? JSON.parse(userStr)?.id : null
  } catch { return null }
})

const isAuthor = computed(() => {
  return question.value && currentUserId.value && question.value.user?.id === currentUserId.value
})

const renderedContent = computed(() => {
  return question.value?.content ? md.render(question.value.content) : ''
})

function renderMd(content: string) {
  return content ? md.render(content) : ''
}

async function loadDetail() {
  loading.value = true
  try {
    const id = Number(route.params.id)
    const [qRes, aRes] = await Promise.all([
      getQuestionDetail(id),
      getAnswersByQuestion(id)
    ])
    if (qRes.code === 200) question.value = qRes.data
    if (aRes.code === 200) answers.value = aRes.data || []

    // 检查点赞状态
    if (isLoggedIn.value) {
      try {
        const likeRes = await checkQuestionLikeStatus(id)
        questionLiked.value = likeRes.data === true
      } catch (e) {
        // 忽略错误
      }
    }
  } finally {
    loading.value = false
  }
}

async function submitAnswer() {
  if (!answerContent.value.trim()) {
    message.warning('请输入回答内容')
    return
  }
  submittingAnswer.value = true
  try {
    const res = await createAnswer({
      questionId: question.value.id,
      content: answerContent.value
    })
    if (res.code === 200) {
      message.success('回答成功！')
      answerContent.value = ''
      await loadDetail()
    }
  } finally {
    submittingAnswer.value = false
  }
}

async function acceptAnswer(answerId: number) {
  try {
    await acceptBestAnswer(question.value.id, answerId)
    message.success('已采纳最佳答案！')
    await loadDetail()
  } catch {
    message.error('操作失败')
  }
}

async function likeAns(answer: any) {
  try {
    await likeAnswer(answer.id)
    answer.likes++
  } catch {}
}

async function likeQuestion() {
  if (!isLoggedIn.value) {
    message.warning('请先登录')
    return
  }
  try {
    const res = await likeQuestionApi(question.value.id)
    if (res.code === 200 && res.data) {
      questionLiked.value = res.data.liked
      if (question.value) {
        question.value.likes = res.data.likes
      }
      message.success(questionLiked.value ? '点赞成功' : '已取消点赞')
    }
  } catch (e: any) {
    message.error(e.message || '操作失败')
  }
}

async function closeQuestion() {
  try {
    await closeQuestionApi(question.value.id)
    message.success('问题已关闭')
    await loadDetail()
  } catch {}
}

function formatTime(time: string) {
  return dayjs(time).fromNow()
}

function formatDate(time: string) {
  return dayjs(time).format('YYYY-MM-DD')
}

onMounted(loadDetail)
</script>

<style scoped lang="scss">
.qa-detail-page {
  min-height: 100vh;
  background: #0f0f1a;
  padding: 24px;
}

.detail-container {
  max-width: 1100px;
  margin: 0 auto;
}

.breadcrumb {
  margin-bottom: 20px;
  .back-link { color: rgba(255,255,255,0.5); font-size: 14px; }
}

.detail-layout {
  display: flex;
  gap: 24px;
}

.main-col {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

// 问题区
.question-section {
  background: rgba(22, 33, 62, 0.8);
  border: 1px solid rgba(102, 126, 234, 0.15);
  border-radius: 16px;
  padding: 28px;
}

.question-header {
  margin-bottom: 20px;

  .status-badges { margin-bottom: 12px; }

  .question-title {
    font-size: 22px;
    font-weight: 700;
    color: #fff;
    margin: 0 0 12px;
    line-height: 1.4;
  }

  .question-meta {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 13px;
    color: rgba(255,255,255,0.45);

    .divider { color: rgba(255,255,255,0.2); }
    .user-name { color: rgba(255,255,255,0.7); }
    .user-avatar { background: #667eea; }
  }
}

.question-tags {
  margin-top: 16px;
  display: flex;
  flex-wrap: wrap;
  gap: 8px;

  .q-tag {
    background: rgba(102, 126, 234, 0.15);
    border-color: rgba(102, 126, 234, 0.3);
    color: #667eea;
  }
}

.question-like {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;

  .like-btn {
    display: flex;
    align-items: center;
    gap: 4px;
    color: rgba(255,255,255,0.4);
    cursor: pointer;
    font-size: 14px;
    padding: 4px 12px;
    border-radius: 20px;
    background: rgba(102, 126, 234, 0.1);
    transition: all 0.3s;
    &:hover {
      color: #f5222d;
      background: rgba(245, 34, 45, 0.1);
    }
    .liked {
      color: #f5222d;
    }
  }
}

.question-actions {
  margin-top: 12px;
  display: flex;
  justify-content: flex-end;
}

// 回答区
.answers-section {
  background: rgba(22, 33, 62, 0.8);
  border: 1px solid rgba(102, 126, 234, 0.15);
  border-radius: 16px;
  padding: 28px;
}

.section-title {
  font-size: 18px;
  font-weight: 700;
  color: #e0e0e0;
  margin: 0 0 20px;
  .solved-hint { font-size: 14px; color: rgba(255,255,255,0.4); font-weight: 400; }
}

.answer-card {
  border: 1px solid rgba(102, 126, 234, 0.1);
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 16px;
  position: relative;

  &.best-answer {
    border-color: rgba(82, 196, 26, 0.5);
    background: rgba(82, 196, 26, 0.05);
  }
}

.best-badge {
  position: absolute;
  top: -1px;
  right: 20px;
  background: linear-gradient(135deg, #52c41a, #389e0d);
  color: #fff;
  padding: 2px 12px;
  border-radius: 0 0 8px 8px;
  font-size: 13px;
  font-weight: 600;
}

.answer-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 12px;

  .user-avatar { background: #667eea; }
  .answer-meta {
    display: flex;
    flex-direction: column;
    .answerer-name { font-size: 14px; color: #e0e0e0; font-weight: 600; }
    .answer-time { font-size: 12px; color: rgba(255,255,255,0.4); }
  }
}

.answer-actions {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-top: 12px;

  .like-btn {
    display: flex;
    align-items: center;
    gap: 4px;
    color: rgba(255,255,255,0.4);
    cursor: pointer;
    font-size: 14px;
    &:hover { color: #667eea; }
    .liked { color: #667eea; }
  }

  .accept-btn {
    background: linear-gradient(135deg, #52c41a, #389e0d);
    border: none;
    font-size: 13px;
  }
}

// 写回答
.write-answer, .solved-hint-box {
  background: rgba(22, 33, 62, 0.8);
  border: 1px solid rgba(102, 126, 234, 0.15);
  border-radius: 16px;
  padding: 28px;
}

.answer-textarea {
  background: rgba(15, 15, 26, 0.8) !important;
  border-color: rgba(102, 126, 234, 0.3) !important;
  color: #e0e0e0 !important;
  font-family: 'JetBrains Mono', monospace;
  &:focus { border-color: #667eea !important; }
}

.answer-form-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 12px;

  .markdown-tip { color: rgba(255,255,255,0.35); font-size: 13px; }
  .submit-ans-btn {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    border: none;
    padding: 0 24px;
    font-weight: 600;
  }
}

// 右侧边栏
.side-col {
  width: 240px;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.side-card {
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

.info-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 6px 0;
  font-size: 13px;

  .info-label { color: rgba(255,255,255,0.4); }
  .info-value { color: rgba(255,255,255,0.7); }
  .bounty-value { color: #faad14; font-weight: 600; }
}

.asker-info {
  display: flex;
  gap: 10px;
  align-items: center;

  .asker-meta {
    .asker-name { color: #e0e0e0; font-weight: 600; font-size: 14px; }
    .asker-bio { color: rgba(255,255,255,0.4); font-size: 12px; margin-top: 2px; }
  }
}

// Markdown 渲染样式
:deep(.markdown-body) {
  color: #d0d0d0;
  line-height: 1.7;
  font-size: 15px;

  h1, h2, h3, h4 { color: #fff; margin: 16px 0 8px; }
  p { margin: 8px 0; }
  code {
    background: rgba(102, 126, 234, 0.15);
    border: 1px solid rgba(102, 126, 234, 0.2);
    border-radius: 4px;
    padding: 1px 6px;
    color: #a78bfa;
    font-family: 'JetBrains Mono', monospace;
    font-size: 13px;
  }
  pre {
    background: rgba(15, 15, 26, 0.9);
    border: 1px solid rgba(102, 126, 234, 0.2);
    border-radius: 8px;
    padding: 16px;
    overflow-x: auto;
    code {
      background: none;
      border: none;
      padding: 0;
      color: #e0e0e0;
    }
  }
  blockquote {
    border-left: 3px solid #667eea;
    padding-left: 12px;
    color: rgba(255,255,255,0.5);
    margin: 8px 0;
  }
  a { color: #667eea; }
  ul, ol { padding-left: 20px; }
  table {
    width: 100%;
    border-collapse: collapse;
    td, th {
      border: 1px solid rgba(102, 126, 234, 0.2);
      padding: 8px 12px;
    }
    th { background: rgba(102, 126, 234, 0.1); color: #e0e0e0; }
  }
}
</style>
