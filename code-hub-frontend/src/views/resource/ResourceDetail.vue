<template>
  <div class="resource-detail-page">
    <!-- 返回按钮 -->
    <div class="back-btn">
      <a-button @click="$router.back()">
        <LeftOutlined /> 返回
      </a-button>
    </div>

    <!-- 加载状态 -->
    <div class="loading-state" v-if="loading">
      <a-spin size="large" />
      <p>加载中...</p>
    </div>

    <!-- 资源详情 -->
    <div class="detail-content" v-else-if="resource">
      <div class="detail-main">
        <!-- 头部信息 -->
        <div class="detail-header card">
          <div class="resource-icon" :style="{ background: getIconBg(resource.categoryId) }">
            {{ getIcon(resource.categoryId) }}
          </div>
          <div class="resource-info">
            <h1>{{ resource.title }}</h1>
            <div class="resource-meta">
              <a-tag v-if="resource.type === 'tutorial'" color="purple">
                <BookOutlined /> 教程型
              </a-tag>
              <a-tag v-else color="blue">
                <LinkOutlined /> 链接型
              </a-tag>
              <a-tag :color="getCategoryColor(resource.categoryId)">{{ resource.categoryName || '未分类' }}</a-tag>
              <span class="author">
                <UserOutlined /> {{ resource.userName || '匿名' }}
              </span>
              <span class="date">
                <CalendarOutlined /> {{ resource.createTime }}
              </span>
            </div>
          </div>
          <div class="resource-actions">
            <a-button type="primary" @click="handleCollect">
              <StarOutlined :style="{ color: isCollected ? '#faad14' : 'inherit' }" />
              {{ isCollected ? '已收藏' : '收藏' }} ({{ resource.stars || 0 }})
            </a-button>
            <a-button @click="handleLike">
              <LikeOutlined :style="{ color: isLiked ? '#f5222d' : 'inherit' }" />
              {{ isLiked ? '已点赞' : '点赞' }} ({{ resource.likes || 0 }})
            </a-button>
            <a-button @click="handleShare">
              <ShareAltOutlined /> 分享
            </a-button>
          </div>
        </div>

        <!-- 资源描述 -->
        <div class="detail-section card">
          <h2>资源介绍</h2>
          <div class="description">
            {{ resource.description }}
          </div>
        </div>

        <!-- 资源标签 -->
        <div class="detail-section card">
          <h2>相关标签</h2>
          <div class="tags">
            <a-tag v-for="tag in (resource.tags || '').split(',')" :key="tag" size="large" v-if="resource.tags">{{ tag }}</a-tag>
            <span v-else class="no-tags">暂无标签</span>
          </div>
        </div>

        <!-- 访问链接 / 教程内容 -->
        <div class="detail-section card">
          <!-- 教程型：展示 Markdown 内容 -->
          <template v-if="resource.type === 'tutorial'">
            <h2><BookOutlined /> 教程内容</h2>
            <div class="tutorial-content" v-html="renderMarkdown(resource.content)"></div>
            <!-- 教程型：可选的参考链接 -->
            <div class="reference-link" v-if="resource.url">
              <h3><LinkOutlined /> 参考链接</h3>
              <a :href="resource.url" target="_blank" rel="noopener noreferrer">
                <LinkOutlined /> {{ resource.url }}
              </a>
            </div>
          </template>

          <!-- 链接型：展示外部链接 -->
          <template v-else>
            <h2><LinkOutlined /> 访问资源</h2>
            <div class="resource-link">
              <a :href="resource.url" target="_blank" rel="noopener noreferrer">
                <LinkOutlined /> {{ resource.url }}
              </a>
            <a-button type="primary" @click="openUrl(resource.url)">
              <LinkOutlined /> 访问
            </a-button>
            </div>
          </template>
        </div>

        <!-- 评论区域 -->
        <div class="detail-section card">
          <h2>评论 ({{ totalCommentCount }})</h2>
          <div class="comment-form">
            <a-textarea
              v-model:value="commentContent"
              placeholder="发表你的看法..."
              :rows="3"
            />
            <div class="comment-actions">
              <a-button type="primary" @click="submitComment" :disabled="!commentContent.trim()">
               发表评论
              </a-button>
            </div>
          </div>
          <div class="comment-list">
            <div v-for="comment in comments" :key="comment.id" class="comment-item">
              <a-avatar :src="comment.avatar" :size="40">
                <template #icon><UserOutlined /></template>
              </a-avatar>
              <div class="comment-content">
                <div class="comment-header">
                  <span class="comment-author">{{ comment.author }}</span>
                  <span class="comment-date">{{ comment.createTime }}</span>
                  <div class="comment-ops">
                    <a-button
                      type="text" size="small"
                      @click="startReply(comment)"
                    >回复</a-button>
                    <a-button
                      v-if="userStore.userInfo?.id === comment.userId"
                      type="text" size="small" danger
                      @click="handleDeleteComment(comment.id)"
                    >删除</a-button>
                  </div>
                </div>
                <p class="comment-text">{{ comment.content }}</p>

                <!-- 子评论（回复）列表 -->
                <div v-if="comment.children && comment.children.length > 0" class="reply-list">
                  <div v-for="child in comment.children" :key="child.id" class="reply-item">
                    <a-avatar :src="child.avatar" :size="28">
                      <template #icon><UserOutlined /></template>
                    </a-avatar>
                    <div class="reply-content">
                      <div class="comment-header">
                        <span class="comment-author">{{ child.author }}</span>
                        <span class="comment-date">{{ child.createTime }}</span>
                        <div class="comment-ops">
                          <a-button
                            type="text" size="small"
                            @click="startReply(comment, child.author)"
                          >回复</a-button>
                          <a-button
                            v-if="userStore.userInfo?.id === child.userId"
                            type="text" size="small" danger
                            @click="handleDeleteComment(child.id, comment.id)"
                          >删除</a-button>
                        </div>
                      </div>
                      <p class="comment-text">{{ child.content }}</p>
                    </div>
                  </div>
                </div>

                <!-- 回复输入框 -->
                <div v-if="replyTarget?.id === comment.id" class="reply-form">
                  <a-textarea
                    v-model:value="replyContent"
                    :placeholder="`回复 @${replyTarget.replyToName || replyTarget.author}...`"
                    :rows="2"
                    ref="replyInputRef"
                  />
                  <div class="reply-form-actions">
                    <a-button size="small" @click="cancelReply">取消</a-button>
                    <a-button type="primary" size="small" @click="submitReply(comment.id)" :disabled="!replyContent.trim()">回复</a-button>
                  </div>
                </div>
              </div>
            </div>
            <div v-if="comments.length === 0" style="text-align: center; color: var(--text-muted); padding: 24px 0">
              暂无评论，来抢沙发吧~
            </div>
          </div>
        </div>
      </div>

      <!-- 侧边栏 -->
      <div class="detail-sidebar">
        <div class="sidebar-card card">
          <h3>关于作者</h3>
          <div class="author-info">
            <a-avatar :src="resource.userAvatar" :size="64">
              <template #icon><UserOutlined /></template>
            </a-avatar>
            <div class="author-detail">
              <span class="author-name">{{ resource.userName || '匿名' }}</span>
              <span class="author-bio">{{ resource.userBio || '该用户很懒，没有简介' }}</span>
            </div>
          </div>
          <a-button block @click="handleFollow">
            <PlusOutlined /> {{ isFollowed ? '已关注' : '关注作者' }}
          </a-button>
        </div>

        <div class="sidebar-card card">
          <h3>相关推荐</h3>
          <div class="related-list" v-if="relatedResources.length > 0">
            <div v-for="item in relatedResources" :key="item.id" class="related-item" @click="goToDetail(item.id)">
              <div class="related-icon" :style="{ background: getIconBg(item.categoryId) }">
                {{ getIcon(item.categoryId) }}
              </div>
              <div class="related-info">
                <span class="related-title">{{ item.title }}</span>
                <span class="related-stars"><StarOutlined /> {{ item.stars || 0 }}</span>
              </div>
            </div>
          </div>
          <a-empty v-else description="暂无相关推荐" :image="Empty.PRESENTED_IMAGE_SIMPLE" />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { message, Empty } from 'ant-design-vue'
import MarkdownIt from 'markdown-it'
import {
  LeftOutlined,
  StarOutlined,
  LikeOutlined,
  ShareAltOutlined,
  LinkOutlined,
  UserOutlined,
  CalendarOutlined,
  PlusOutlined,
  BookOutlined
} from '@ant-design/icons-vue'
import { getResourceDetail, likeResource, collectResource, uncollectResource, checkLikeStatus, checkCollectStatus, getResourceComments, addResourceComment, deleteResourceComment } from '@/api/resource'
import { useUserStore } from '@/stores'

// 初始化 Markdown 渲染器
const md = new MarkdownIt({
  html: true,
  linkify: true,
  typographer: true
})

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const resource = ref<any>(null)
const isCollected = ref(false)
const isLiked = ref(false)
const isFollowed = ref(false)
const loading = ref(false)
const commentContent = ref('')
const comments = ref<any[]>([])
const relatedResources = ref<any[]>([])

// 回复功能
const replyTarget = ref<any>(null) // { id: 顶级评论id, author, replyToName? }
const replyContent = ref('')

// 评论总数（含子评论）
const totalCommentCount = computed(() => {
  return comments.value.reduce((acc, c) => acc + 1 + (c.children?.length || 0), 0)
})

const resourceId = computed(() => Number(route.params.id))

const getCategoryColor = (index: number) => {
  const colors = ['blue', 'green', 'orange', 'purple', 'red', 'cyan', 'magenta', 'gold']
  return colors[index % colors.length]
}

const getIconBg = (categoryId: number) => {
  const bgs = [
    'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
    'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)',
    'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)',
    'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)',
    'linear-gradient(135deg, #fa709a 0%, #fee140 100%)',
    'linear-gradient(135deg, #a8edea 0%, #fed6e3 100%)',
    'linear-gradient(135deg, #d299c2 0%, #fef9d7 100%)',
    'linear-gradient(135deg, #89f7fe 0%, #66a6ff 100%)'
  ]
  return bgs[(categoryId - 1) % bgs.length]
}

const getIcon = (categoryId: number) => {
  const icons: Record<number, string> = {
    1: '⚡', 2: '🔧', 3: '🛠️', 4: '📚',
    5: '🚀', 6: '💻', 7: '🔗', 8: '📦'
  }
  return icons[categoryId] || '📁'
}

const openUrl = (url: string) => {
  window.open(url, '_blank')
}

const renderMarkdown = (content: string) => {
  if (!content) return ''
  return md.render(content)
}

const loadResource = async () => {
  loading.value = true
  try {
    const res = await getResourceDetail(resourceId.value)
    if (res.code === 200) {
      resource.value = res.data
      // 检查点赞和收藏状态
      if (userStore.isLoggedIn) {
        try {
          const likeRes = await checkLikeStatus(resourceId.value)
          if (likeRes.code === 200) {
            isLiked.value = likeRes.data === true
          }
        } catch (e) {
          console.error('检查点赞状态失败', e)
        }
        try {
          const collectRes = await checkCollectStatus(resourceId.value)
          if (collectRes.code === 200) {
            isCollected.value = collectRes.data === true
          }
        } catch (e) {
          console.error('检查收藏状态失败', e)
        }
      }
    }
  } catch (e) {
    message.error('加载资源详情失败')
    console.error(e)
  } finally {
    loading.value = false
  }
}

const handleCollect = async () => {
  console.log('=== 收藏按钮点击 ===')
  console.log('isLoggedIn:', userStore.isLoggedIn)
  console.log('token:', userStore.token)
  console.log('resourceId:', resourceId.value)
  if (!userStore.isLoggedIn) {
    message.warning('请先登录')
    return
  }
  console.log('开始发送收藏请求...')
  try {
    if (isCollected.value) {
      const res = await uncollectResource(resourceId.value)
      console.log('取消收藏响应:', res)
      if (res.code === 200 && res.data) {
        if (resource.value) resource.value.stars = res.data.stars || 0
        isCollected.value = res.data.collected || false
      }
      message.success(res.message || '已取消收藏')
    } else {
      const res = await collectResource(resourceId.value)
      console.log('收藏响应:', res)
      if (res.code === 200 && res.data) {
        if (resource.value) resource.value.stars = res.data.stars || 0
        isCollected.value = res.data.collected || false
      }
      message.success(res.message || '收藏成功')
    }
  } catch (e: any) {
    console.error('收藏操作失败:', e)
    message.error(e.message || '操作失败')
  }
}

const handleLike = async () => {
  console.log('=== 点赞按钮点击 ===')
  console.log('isLoggedIn:', userStore.isLoggedIn)
  console.log('token:', userStore.token)
  console.log('resourceId:', resourceId.value)
  if (!userStore.isLoggedIn) {
    message.warning('请先登录')
    return
  }
  console.log('开始发送点赞请求...')
  try {
    const res = await likeResource(resourceId.value)
    console.log('点赞响应:', res)
    if (res.code === 200 && res.data) {
      // 使用后端返回的真实点赞数
      if (resource.value) {
        resource.value.likes = res.data.likes || 0
      }
      isLiked.value = res.data.liked || false
      message.success(res.message || (isLiked.value ? '点赞成功' : '已取消点赞'))
    }
  } catch (e: any) {
    console.error('点赞操作失败:', e)
    message.error(e.message || '操作失败')
  }
}

const handleShare = () => {
  const url = window.location.href
  navigator.clipboard.writeText(url).then(() => {
    message.success('链接已复制到剪贴板')
  }).catch(() => {
    message.info('请手动复制链接')
  })
}

const handleFollow = () => {
  if (!userStore.isLoggedIn) {
    message.warning('请先登录')
    return
  }
  isFollowed.value = !isFollowed.value
  message.success(isFollowed.value ? '已关注' : '已取消关注')
}

const submitComment = async () => {
  if (!userStore.isLoggedIn) {
    message.warning('请先登录')
    return
  }
  if (!commentContent.value.trim()) return
  try {
    const res = await addResourceComment(resourceId.value, { content: commentContent.value.trim() })
    if (res.code === 200) {
      comments.value.unshift(res.data)
      commentContent.value = ''
      message.success('评论成功')
    } else {
      message.error(res.message || '评论失败')
    }
  } catch (e) {
    message.error('评论失败，请重试')
    console.error(e)
  }
}

const loadComments = async () => {
  try {
    const res = await getResourceComments(resourceId.value, { pageNum: 1, pageSize: 50 })
    if (res.code === 200) {
      comments.value = res.data?.records || []
    }
  } catch (e) {
    console.error('加载评论失败', e)
  }
}

const handleDeleteComment = async (commentId: number, parentId?: number) => {
  try {
    const res = await deleteResourceComment(commentId)
    if (res.code === 200) {
      if (parentId) {
        // 删除子评论
        const parent = comments.value.find((c: any) => c.id === parentId)
        if (parent) {
          parent.children = parent.children.filter((c: any) => c.id !== commentId)
        }
      } else {
        // 删除顶级评论
        comments.value = comments.value.filter((c: any) => c.id !== commentId)
      }
      message.success('删除成功')
    }
  } catch (e) {
    message.error('删除失败')
  }
}

// ── 回复功能 ────────────────────────────────────
const startReply = (topComment: any, replyToName?: string) => {
  replyTarget.value = { ...topComment, replyToName: replyToName || null }
  replyContent.value = ''
}

const cancelReply = () => {
  replyTarget.value = null
  replyContent.value = ''
}

const submitReply = async (parentId: number) => {
  if (!userStore.isLoggedIn) {
    message.warning('请先登录')
    return
  }
  if (!replyContent.value.trim()) return
  try {
    const res = await addResourceComment(resourceId.value, {
      content: replyContent.value.trim(),
      parentId
    })
    if (res.code === 200) {
      // 把回复插入对应顶级评论的 children
      const parent = comments.value.find((c: any) => c.id === parentId)
      if (parent) {
        if (!parent.children) parent.children = []
        parent.children.push(res.data)
      }
      replyContent.value = ''
      replyTarget.value = null
      message.success('回复成功')
    } else {
      message.error(res.message || '回复失败')
    }
  } catch (e) {
    message.error('回复失败，请重试')
  }
}



const goToDetail = (id: number) => {
  router.push(`/resource/${id}`)
}

onMounted(() => {
  loadResource()
  loadComments()
})
</script>

<style lang="scss" scoped>
.resource-detail-page {
  .back-btn {
    margin-bottom: 24px;
  }

  .loading-state {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    min-height: 400px;
    gap: 16px;

    p {
      color: var(--text-muted);
    }
  }

  .detail-content {
    display: grid;
    grid-template-columns: 1fr 320px;
    gap: 24px;

    @media (max-width: 992px) {
      grid-template-columns: 1fr;
    }
  }

  .detail-main {
    display: flex;
    flex-direction: column;
    gap: 24px;
  }

  .detail-header {
    display: flex;
    align-items: flex-start;
    gap: 24px;

    .resource-icon {
      width: 80px;
      height: 80px;
      border-radius: 16px;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 40px;
      color: white;
      flex-shrink: 0;
    }

    .resource-info {
      flex: 1;

      h1 {
        font-size: 28px;
        font-weight: 600;
        color: var(--text-white);
        margin-bottom: 12px;
      }

      .resource-meta {
        display: flex;
        align-items: center;
        gap: 16px;
        color: var(--text-muted);

        .author, .date {
          display: flex;
          align-items: center;
          gap: 4px;
        }
      }
    }

    .resource-actions {
      display: flex;
      gap: 12px;
      flex-shrink: 0;
    }
  }

  .detail-section {
    h2 {
      font-size: 20px;
      font-weight: 600;
      color: var(--text-white);
      margin-bottom: 16px;
      padding-bottom: 12px;
      border-bottom: 1px solid var(--bg-border);
    }

    .description {
      color: var(--text-gray);
      line-height: 1.8;
      white-space: pre-wrap;
    }

    .tags {
      display: flex;
      flex-wrap: wrap;
      gap: 8px;

      .no-tags {
        color: var(--text-muted);
        font-size: 14px;
      }
    }

    .resource-link {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 16px;
      background: var(--bg-dark);
      border-radius: 8px;

      a {
        color: var(--primary-color);
        word-break: break-all;
      }
    }

    .tutorial-content {
      color: var(--text-gray);
      line-height: 1.8;

      :deep(h1) {
        font-size: 24px;
        font-weight: 600;
        color: var(--text-white);
        margin: 24px 0 16px;
        padding-bottom: 8px;
        border-bottom: 1px solid var(--bg-border);
      }

      :deep(h2) {
        font-size: 20px;
        font-weight: 600;
        color: var(--text-white);
        margin: 20px 0 12px;
      }

      :deep(h3) {
        font-size: 16px;
        font-weight: 600;
        color: var(--text-white);
        margin: 16px 0 8px;
      }

      :deep(p) {
        margin-bottom: 12px;
      }

      :deep(code) {
        background: var(--bg-dark);
        padding: 2px 6px;
        border-radius: 4px;
        font-family: 'Courier New', monospace;
        font-size: 14px;
        color: var(--primary-color);
      }

      :deep(pre) {
        background: var(--bg-dark);
        padding: 16px;
        border-radius: 8px;
        overflow-x: auto;
        margin: 16px 0;

        code {
          background: none;
          padding: 0;
          color: var(--text-gray);
        }
      }

      :deep(table) {
        width: 100%;
        border-collapse: collapse;
        margin: 16px 0;

        th, td {
          border: 1px solid var(--bg-border);
          padding: 8px 12px;
          text-align: left;
        }

        th {
          background: var(--bg-dark);
          font-weight: 600;
          color: var(--text-white);
        }

        td {
          color: var(--text-gray);
        }
      }

      :deep(blockquote) {
        border-left: 4px solid var(--primary-color);
        padding-left: 16px;
        margin: 16px 0;
        color: var(--text-muted);
        background: var(--bg-dark);
        padding: 12px 16px;
        border-radius: 0 8px 8px 0;
      }

      :deep(ul), :deep(ol) {
        padding-left: 24px;
        margin-bottom: 12px;

        li {
          margin-bottom: 8px;
        }
      }

      :deep(a) {
        color: var(--primary-color);
        text-decoration: none;

        &:hover {
          text-decoration: underline;
        }
      }
    }

    .reference-link {
      margin-top: 24px;
      padding-top: 24px;
      border-top: 1px solid var(--bg-border);

      h3 {
        font-size: 16px;
        font-weight: 600;
        color: var(--text-white);
        margin-bottom: 12px;
      }

      a {
        color: var(--primary-color);
        word-break: break-all;
      }
    }
  }

  .comment-form {
    margin-bottom: 24px;

    .comment-actions {
      display: flex;
      justify-content: flex-end;
      margin-top: 12px;
    }
  }

  .comment-list {
    .comment-item {
      display: flex;
      gap: 12px;
      padding: 16px 0;
      border-bottom: 1px solid var(--bg-border);

      &:last-child {
        border-bottom: none;
      }

      .comment-content {
        flex: 1;

        .comment-header {
          display: flex;
          align-items: center;
          gap: 12px;
          margin-bottom: 8px;

          .comment-author {
            color: var(--text-white);
            font-weight: 500;
          }

          .comment-date {
            color: var(--text-muted);
            font-size: 13px;
          }

          .comment-ops {
            margin-left: auto;
            display: flex;
            gap: 4px;
          }
        }

        .comment-text {
          color: var(--text-gray);
          line-height: 1.6;
          margin-bottom: 8px;
        }

        // 子评论（回复）区域
        .reply-list {
          background: var(--bg-dark);
          border-radius: 8px;
          padding: 8px 12px;
          margin-top: 8px;

          .reply-item {
            display: flex;
            gap: 10px;
            padding: 8px 0;
            border-bottom: 1px solid rgba(255,255,255,0.05);

            &:last-child {
              border-bottom: none;
            }

            .reply-content {
              flex: 1;

              .comment-text {
                margin-bottom: 0;
                font-size: 14px;
              }
            }
          }
        }

        // 回复输入框
        .reply-form {
          margin-top: 10px;
          background: var(--bg-dark);
          border-radius: 8px;
          padding: 10px 12px;

          .reply-form-actions {
            display: flex;
            justify-content: flex-end;
            gap: 8px;
            margin-top: 8px;
          }
        }
      }
    }
  }



  .detail-sidebar {
    display: flex;
    flex-direction: column;
    gap: 24px;

    @media (max-width: 992px) {
      flex-direction: row;
      flex-wrap: wrap;
    }
  }

  .sidebar-card {
    h3 {
      font-size: 18px;
      font-weight: 600;
      color: var(--text-white);
      margin-bottom: 16px;
    }

    &.card:first-child {
      .author-info {
        display: flex;
        align-items: center;
        gap: 12px;
        margin-bottom: 16px;

        .author-detail {
          display: flex;
          flex-direction: column;

          .author-name {
            color: var(--text-white);
            font-weight: 500;
          }

          .author-bio {
            color: var(--text-muted);
            font-size: 13px;
          }
        }
      }
    }
  }

  .related-list {
    .related-item {
      display: flex;
      align-items: center;
      gap: 12px;
      padding: 12px 0;
      cursor: pointer;
      transition: all 0.3s;

      &:hover {
        .related-title {
          color: var(--primary-color);
        }
      }

      .related-icon {
        width: 40px;
        height: 40px;
        border-radius: 8px;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 20px;
        color: white;
        flex-shrink: 0;
      }

      .related-info {
        flex: 1;
        display: flex;
        flex-direction: column;
        gap: 4px;

        .related-title {
          color: var(--text-white);
          font-size: 14px;
          transition: color 0.3s;
        }

        .related-stars {
          color: var(--text-muted);
          font-size: 12px;
          display: flex;
          align-items: center;
          gap: 4px;

          :deep(.anticon) {
            color: var(--warning-color);
          }
        }
      }
    }
  }
}
</style>
