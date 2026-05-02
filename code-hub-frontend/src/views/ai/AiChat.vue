<template>
  <div class="ai-chat-page">
    <!-- 左侧会话列表 -->
    <div class="sessions-sidebar">
      <div class="sidebar-header">
        <h2 class="sidebar-title">
          <robot-outlined /> AI 助手
        </h2>
        <a-button
          type="primary"
          size="small"
          class="new-chat-btn"
          @click="newSession"
          :loading="creatingSession"
        >
          <plus-outlined /> 新对话
        </a-button>
      </div>

      <div class="session-list">
        <div v-if="sessions.length === 0" class="no-sessions">
          <a-empty :image="simpleImage" description="暂无对话记录" />
        </div>
        <div
          v-for="session in sessions"
          :key="session.id"
          :class="['session-item', { active: currentSessionId === session.id }]"
          @click="switchSession(session.id)"
        >
          <div class="session-icon">💬</div>
          <div class="session-info">
            <div class="session-title" :title="session.title">{{ session.title }}</div>
            <div class="session-time">{{ formatTime(session.updateTime) }}</div>
          </div>
          <a-dropdown trigger="click" @click.stop>
            <div class="session-more" @click.stop>
              <more-outlined />
            </div>
            <template #overlay>
              <a-menu>
                <a-menu-item @click="deleteSession(session.id)">
                  <delete-outlined /> 删除
                </a-menu-item>
              </a-menu>
            </template>
          </a-dropdown>
        </div>
      </div>

      <!-- 底部模型信息 -->
      <div class="model-info">
        <div class="model-badge">
          <span class="model-dot"></span>
          qwen2.5:3b (本地)
        </div>
      </div>
    </div>

    <!-- 右侧聊天区 -->
    <div class="chat-area">
      <!-- 未选择会话 -->
      <div v-if="!currentSessionId" class="chat-welcome">
        <div class="welcome-content">
          <div class="welcome-icon">🤖</div>
          <h2>欢迎使用 AI 助手</h2>
          <p>基于本地 Ollama qwen2.5:3b 模型，专注解答开发技术问题</p>
          <div class="feature-cards">
            <div class="feature-card">
              <span class="feature-icon">💡</span>
              <span>代码解释与调试</span>
            </div>
            <div class="feature-card">
              <span class="feature-icon">📝</span>
              <span>技术方案设计</span>
            </div>
            <div class="feature-card">
              <span class="feature-icon">🔍</span>
              <span>错误排查诊断</span>
            </div>
            <div class="feature-card">
              <span class="feature-icon">📚</span>
              <span>知识概念解答</span>
            </div>
          </div>
          <a-button type="primary" size="large" class="start-btn" @click="newSession">
            <plus-outlined /> 开始新对话
          </a-button>
        </div>
      </div>

      <!-- 聊天界面 -->
      <div v-else class="chat-main">
        <!-- 消息列表 -->
        <div class="messages-container" ref="messagesRef">
          <a-spin :spinning="loadingMessages" size="small">
            <div class="messages-list">
              <!-- 欢迎消息 -->
              <div class="message assistant-message" v-if="messages.length === 0 && !loadingMessages">
                <div class="avatar-wrap">
                  <div class="ai-avatar">🤖</div>
                </div>
                <div class="message-bubble">
                  <div class="message-content">你好！我是 Code Hub AI 助手，基于 Qwen2.5 模型。请问有什么技术问题需要帮助？</div>
                </div>
              </div>

              <div
                v-for="msg in messages"
                :key="msg.id"
                :class="['message', msg.role === 'user' ? 'user-message' : 'assistant-message']"
              >
                <div class="avatar-wrap">
                  <a-avatar v-if="msg.role === 'user'" :size="32" :src="userAvatar" class="user-avatar">
                    {{ userInitial }}
                  </a-avatar>
                  <div v-else class="ai-avatar">🤖</div>
                </div>
                <div class="message-bubble">
                  <div
                    v-if="msg.role === 'assistant'"
                    class="message-content markdown-body"
                    v-html="renderMd(msg.content)"
                  ></div>
                  <div v-else class="message-content user-text">{{ msg.content }}</div>
                  <div class="message-time">{{ formatDateTime(msg.createTime) }}</div>
                </div>
              </div>

              <!-- 正在生成 -->
              <div v-if="streaming" class="message assistant-message">
                <div class="avatar-wrap">
                  <div class="ai-avatar">🤖</div>
                </div>
                <div class="message-bubble">
                  <div
                    class="message-content markdown-body"
                    v-html="renderMd(streamingContent) + (streamingContent ? '' : '<span class=\'typing-cursor\'></span>')"
                  ></div>
                  <div v-if="!streamingContent" class="typing-dots">
                    <span></span><span></span><span></span>
                  </div>
                </div>
              </div>
            </div>
          </a-spin>
        </div>

        <!-- 输入区 -->
        <div class="input-area">
          <div class="input-wrapper">
            <a-textarea
              v-model:value="inputMessage"
              placeholder="输入你的问题... (Shift+Enter 换行，Enter 发送)"
              :auto-size="{ minRows: 1, maxRows: 6 }"
              :disabled="streaming"
              @keydown.enter.exact.prevent="sendMessage"
              @keydown.shift.enter="() => {}"
              class="chat-input"
            />
            <a-button
              type="primary"
              :disabled="!inputMessage.trim() || streaming"
              :loading="streaming"
              @click="sendMessage"
              class="send-btn"
            >
              <send-outlined v-if="!streaming" />
            </a-button>
          </div>
          <div class="input-hint">
            <span>基于本地 Ollama qwen2.5:3b</span>
            <span v-if="streaming" class="generating">正在生成...</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, nextTick, watch } from 'vue'
import { useRouter } from 'vue-router'
import {
  RobotOutlined, PlusOutlined, MoreOutlined, DeleteOutlined, SendOutlined
} from '@ant-design/icons-vue'
import { Empty, message } from 'ant-design-vue'
import { getSessions, createSession, getMessages, deleteSession as deleteSessionApi, chatStream } from '@/api/ai'
import dayjs from 'dayjs'
import relativeTime from 'dayjs/plugin/relativeTime'
import 'dayjs/locale/zh-cn'
import MarkdownIt from 'markdown-it'

dayjs.extend(relativeTime)
dayjs.locale('zh-cn')

const md = new MarkdownIt({ html: false, linkify: true, typographer: true })
const simpleImage = Empty.PRESENTED_IMAGE_SIMPLE

const router = useRouter()
const sessions = ref<any[]>([])
const currentSessionId = ref<number | null>(null)
const messages = ref<any[]>([])
const inputMessage = ref('')
const streaming = ref(false)
const streamingContent = ref('')
const loadingMessages = ref(false)
const creatingSession = ref(false)
const messagesRef = ref<HTMLElement>()

const isLoggedIn = computed(() => !!localStorage.getItem('token'))
const userInitial = computed(() => {
  try {
    const u = JSON.parse(localStorage.getItem('userInfo') || '{}')
    return (u.nickname || u.username || 'U').charAt(0).toUpperCase()
  } catch { return 'U' }
})
const userAvatar = computed(() => {
  try {
    return JSON.parse(localStorage.getItem('userInfo') || '{}')?.avatar
  } catch { return '' }
})

async function loadSessions() {
  if (!isLoggedIn.value) return
  try {
    const res = await getSessions()
    if (res.code === 200) sessions.value = res.data || []
  } catch {}
}

async function newSession() {
  if (!isLoggedIn.value) {
    message.warning('请先登录')
    router.push('/auth/login')
    return
  }
  creatingSession.value = true
  try {
    const res = await createSession({})
    if (res.code === 200) {
      const session = res.data
      sessions.value.unshift(session)
      await switchSession(session.id)
    }
  } finally {
    creatingSession.value = false
  }
}

async function switchSession(id: number) {
  currentSessionId.value = id
  messages.value = []
  streamingContent.value = ''
  loadingMessages.value = true
  try {
    const res = await getMessages(id)
    if (res.code === 200) {
      messages.value = res.data || []
    }
  } finally {
    loadingMessages.value = false
    await scrollToBottom()
  }
}

async function deleteSession(id: number) {
  try {
    await deleteSessionApi(id)
    sessions.value = sessions.value.filter(s => s.id !== id)
    if (currentSessionId.value === id) {
      currentSessionId.value = null
      messages.value = []
    }
    message.success('会话已删除')
  } catch {}
}

async function sendMessage() {
  const text = inputMessage.value.trim()
  if (!text || streaming.value) return
  if (!currentSessionId.value) {
    await newSession()
    if (!currentSessionId.value) return
  }

  // 先添加用户消息到界面
  const userMsg = { id: Date.now(), role: 'user', content: text, createTime: new Date().toISOString() }
  messages.value.push(userMsg)
  inputMessage.value = ''
  await scrollToBottom()

  // 开始流式生成
  streaming.value = true
  streamingContent.value = ''

  chatStream(
    currentSessionId.value!,
    text,
    (chunk) => {
      streamingContent.value += chunk
      scrollToBottom()
    },
    async () => {
      // 完成：将流内容转为正式消息
      const aiMsg = {
        id: Date.now() + 1,
        role: 'assistant',
        content: streamingContent.value,
        createTime: new Date().toISOString()
      }
      messages.value.push(aiMsg)
      streaming.value = false
      streamingContent.value = ''
      // 刷新会话列表（更新标题和时间）
      await loadSessions()
      await scrollToBottom()
    },
    (err) => {
      console.error('AI 请求失败', err)
      streaming.value = false
      streamingContent.value = ''
      message.error('AI 响应失败，请检查 Ollama 服务是否运行')
    }
  )
}

function renderMd(content: string) {
  return content ? md.render(content) : ''
}

async function scrollToBottom() {
  await nextTick()
  if (messagesRef.value) {
    messagesRef.value.scrollTop = messagesRef.value.scrollHeight
  }
}

function formatTime(t: string) {
  return dayjs(t).fromNow()
}

function formatDateTime(t: string) {
  return dayjs(t).format('HH:mm')
}

onMounted(async () => {
  if (!isLoggedIn.value) return
  await loadSessions()
})
</script>

<style scoped lang="scss">
.ai-chat-page {
  display: flex;
  height: calc(100vh - 64px);
  background: #0f0f1a;
  overflow: hidden;
}

// 左侧会话列表
.sessions-sidebar {
  width: 240px;
  flex-shrink: 0;
  background: rgba(22, 33, 62, 0.9);
  border-right: 1px solid rgba(102, 126, 234, 0.15);
  display: flex;
  flex-direction: column;
}

.sidebar-header {
  padding: 16px;
  border-bottom: 1px solid rgba(102, 126, 234, 0.1);
  display: flex;
  justify-content: space-between;
  align-items: center;

  .sidebar-title {
    font-size: 16px;
    font-weight: 700;
    color: #fff;
    margin: 0;
    display: flex;
    align-items: center;
    gap: 6px;
  }

  .new-chat-btn {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    border: none;
    font-size: 12px;
    height: 30px;
  }
}

.session-list {
  flex: 1;
  overflow-y: auto;
  padding: 8px;

  &::-webkit-scrollbar { width: 4px; }
  &::-webkit-scrollbar-thumb { background: rgba(102, 126, 234, 0.2); border-radius: 2px; }
}

.no-sessions {
  padding: 40px 0;
  :deep(.ant-empty-description) { color: rgba(255,255,255,0.3); }
}

.session-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 10px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;

  &:hover { background: rgba(102, 126, 234, 0.1); }
  &.active { background: rgba(102, 126, 234, 0.2); }

  .session-icon { font-size: 16px; }

  .session-info {
    flex: 1;
    min-width: 0;
    .session-title {
      font-size: 13px;
      color: rgba(255,255,255,0.8);
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }
    .session-time { font-size: 11px; color: rgba(255,255,255,0.3); margin-top: 2px; }
  }

  .session-more {
    color: rgba(255,255,255,0.3);
    padding: 2px;
    border-radius: 4px;
    &:hover { background: rgba(255,255,255,0.1); color: #fff; }
  }
}

.model-info {
  padding: 12px 16px;
  border-top: 1px solid rgba(102, 126, 234, 0.1);

  .model-badge {
    display: flex;
    align-items: center;
    gap: 6px;
    font-size: 12px;
    color: rgba(255,255,255,0.4);

    .model-dot {
      width: 6px;
      height: 6px;
      background: #52c41a;
      border-radius: 50%;
      animation: pulse 2s infinite;
    }
  }
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.4; }
}

// 右侧聊天区
.chat-area {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

// 欢迎页
.chat-welcome {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;

  .welcome-content {
    text-align: center;
    max-width: 520px;
    padding: 40px;

    .welcome-icon { font-size: 64px; margin-bottom: 16px; }

    h2 {
      font-size: 24px;
      font-weight: 700;
      color: #fff;
      margin: 0 0 10px;
    }

    p { color: rgba(255,255,255,0.5); margin-bottom: 28px; font-size: 15px; }

    .feature-cards {
      display: grid;
      grid-template-columns: 1fr 1fr;
      gap: 12px;
      margin-bottom: 28px;

      .feature-card {
        background: rgba(22, 33, 62, 0.8);
        border: 1px solid rgba(102, 126, 234, 0.2);
        border-radius: 10px;
        padding: 14px;
        display: flex;
        flex-direction: column;
        align-items: center;
        gap: 6px;
        color: rgba(255,255,255,0.6);
        font-size: 14px;
        .feature-icon { font-size: 24px; }
      }
    }

    .start-btn {
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      border: none;
      height: 44px;
      padding: 0 32px;
      font-size: 16px;
      font-weight: 600;
      border-radius: 10px;
    }
  }
}

// 聊天主界面
.chat-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.messages-container {
  flex: 1;
  overflow-y: auto;
  padding: 24px;

  &::-webkit-scrollbar { width: 6px; }
  &::-webkit-scrollbar-thumb { background: rgba(102, 126, 234, 0.2); border-radius: 3px; }
}

.message {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;

  &.user-message {
    flex-direction: row-reverse;

    .message-bubble {
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      border-radius: 16px 4px 16px 16px;
      align-items: flex-end;
    }
    .user-text { color: #fff; }
    .message-time { color: rgba(255,255,255,0.5); text-align: right; }
  }

  &.assistant-message {
    .message-bubble {
      background: rgba(22, 33, 62, 0.9);
      border: 1px solid rgba(102, 126, 234, 0.15);
      border-radius: 4px 16px 16px 16px;
    }
  }
}

.avatar-wrap {
  flex-shrink: 0;
  .ai-avatar {
    width: 32px;
    height: 32px;
    border-radius: 50%;
    background: linear-gradient(135deg, #667eea, #764ba2);
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 18px;
  }
  .user-avatar { background: #667eea; }
}

.message-bubble {
  max-width: 75%;
  padding: 12px 16px;
  display: flex;
  flex-direction: column;

  .message-content {
    font-size: 14px;
    line-height: 1.7;
    color: #e0e0e0;
    word-break: break-word;
  }

  .message-time {
    font-size: 11px;
    color: rgba(255,255,255,0.3);
    margin-top: 4px;
  }
}

.typing-dots {
  display: flex;
  gap: 4px;
  padding: 4px 0;
  span {
    width: 6px;
    height: 6px;
    background: rgba(102, 126, 234, 0.6);
    border-radius: 50%;
    animation: bounce 1.2s infinite;
    &:nth-child(2) { animation-delay: 0.2s; }
    &:nth-child(3) { animation-delay: 0.4s; }
  }
}

@keyframes bounce {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-4px); }
}

// 输入区
.input-area {
  padding: 16px 24px 20px;
  border-top: 1px solid rgba(102, 126, 234, 0.1);
  background: rgba(15, 15, 26, 0.8);
}

.input-wrapper {
  display: flex;
  gap: 10px;
  align-items: flex-end;
}

.chat-input {
  flex: 1;
  background: rgba(22, 33, 62, 0.8) !important;
  border-color: rgba(102, 126, 234, 0.3) !important;
  color: #e0e0e0 !important;
  border-radius: 12px !important;
  resize: none;
  font-size: 14px;
  &:focus { border-color: #667eea !important; }
}

.send-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  width: 44px;
  height: 44px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  font-size: 18px;
}

.input-hint {
  display: flex;
  justify-content: space-between;
  margin-top: 6px;
  font-size: 12px;
  color: rgba(255,255,255,0.25);

  .generating { color: #667eea; }
}

// Markdown 渲染
:deep(.markdown-body) {
  color: #d0d0d0;
  line-height: 1.7;
  font-size: 14px;

  h1, h2, h3 { color: #fff; margin: 12px 0 6px; font-size: 1em; }
  p { margin: 6px 0; }
  code {
    background: rgba(102, 126, 234, 0.15);
    border: 1px solid rgba(102, 126, 234, 0.2);
    border-radius: 4px;
    padding: 1px 5px;
    color: #a78bfa;
    font-family: 'JetBrains Mono', monospace;
    font-size: 12px;
  }
  pre {
    background: rgba(15, 15, 26, 0.9);
    border: 1px solid rgba(102, 126, 234, 0.2);
    border-radius: 8px;
    padding: 12px;
    overflow-x: auto;
    margin: 8px 0;
    code { background: none; border: none; color: #e0e0e0; padding: 0; font-size: 13px; }
  }
  ul, ol { padding-left: 18px; margin: 4px 0; }
  blockquote {
    border-left: 2px solid #667eea;
    padding-left: 10px;
    color: rgba(255,255,255,0.45);
    margin: 4px 0;
  }
  a { color: #667eea; }

  .typing-cursor {
    display: inline-block;
    width: 2px;
    height: 14px;
    background: #667eea;
    animation: blink 1s infinite;
    vertical-align: middle;
    margin-left: 2px;
  }
}

@keyframes blink {
  0%, 100% { opacity: 1; }
  50% { opacity: 0; }
}
</style>
