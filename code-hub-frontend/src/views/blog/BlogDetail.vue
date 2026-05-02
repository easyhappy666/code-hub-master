<template>
  <div class="blog-detail-page">
    <a-spin :spinning="loading">
      <div class="article-container" v-if="article">
        <!-- 封面图 -->
        <div class="article-cover" v-if="article.coverImage">
          <img :src="article.coverImage" :alt="article.title" />
        </div>

        <!-- 文章头部 -->
        <div class="article-header">
          <h1 class="article-title">{{ article.title }}</h1>
          <div class="article-meta">
            <a-avatar :src="author?.avatar" :size="36">
              {{ author?.nickname?.charAt(0) || author?.username?.charAt(0) }}
            </a-avatar>
            <div class="meta-info">
              <span class="author-name">{{ author?.nickname || author?.username }}</span>
              <span class="meta-time">{{ formatDate(article.publishTime) }}</span>
            </div>
            <div class="article-actions">
              <a-button type="text" @click="handleLike" :class="{ active: liked, liked: liked }">
                <template #icon><LikeOutlined /></template>
                {{ article.likes }}
              </a-button>
              <a-button type="text" @click="handleCollect" :class="{ active: collected, collected: collected }">
                <template #icon><StarOutlined /></template>
                {{ article.collects }}
              </a-button>
              <a-button type="text">
                <template #icon><EyeOutlined /></template>
                {{ article.views }}
              </a-button>
            </div>
          </div>
          <div class="article-tags" v-if="article.tags">
            <a-tag v-for="tag in article.tags.split(',')" :key="tag" color="blue" size="small">
              {{ tag.trim() }}
            </a-tag>
          </div>
        </div>

        <!-- 文章内容 -->
        <div class="article-content markdown-body" v-html="renderMarkdown(article.content)">
        </div>

        <!-- 文章底部 -->
        <div class="article-footer">
          <div class="author-card">
            <a-avatar :src="author?.avatar" :size="64">
              {{ author?.nickname?.charAt(0) }}
            </a-avatar>
            <div class="author-info">
              <div class="author-name">{{ author?.nickname || author?.username }}</div>
              <div class="author-bio">{{ author?.bio || '暂无简介' }}</div>
            </div>
            <a-button v-if="!isSelf" @click="handleFollow">
              {{ isFollowing ? '已关注' : '关注' }}
            </a-button>
          </div>
        </div>

        <!-- 评论区域 -->
        <div class="comment-section">
          <h3 class="section-title">评论 ({{ article.comments }})</h3>
          
          <!-- 发表评论 -->
          <div class="comment-form" v-if="userStore.isLoggedIn">
            <a-textarea
              v-model:value="newComment"
              :rows="3"
              placeholder="写下你的评论..."
            />
            <a-button type="primary" @click="submitComment" :loading="commentLoading">
              发表评论
            </a-button>
          </div>
          <a-alert v-else message="登录后即可发表评论" type="info" show-icon />

          <!-- 评论列表 -->
          <div class="comment-list">
            <div class="comment-item" v-for="item in comments" :key="item.comment.id">
              <a-avatar :src="item.user?.avatar" :size="40">
                {{ item.user?.nickname?.charAt(0) }}
              </a-avatar>
              <div class="comment-content">
                <div class="comment-header">
                  <span class="comment-author">{{ item.user?.nickname || item.user?.username }}</span>
                  <span class="comment-time">{{ formatDate(item.comment.createTime) }}</span>
                </div>
                <div class="comment-text">{{ item.comment.content }}</div>
                <div class="comment-actions">
                  <a-button type="text" size="small" @click="handleCommentLike(item.comment.id)">
                    <LikeOutlined /> {{ item.comment.likes }}
                  </a-button>
                  <a-button type="text" size="small" @click="replyTo = item.comment.id">
                    回复
                  </a-button>
                </div>
                
                <!-- 回复表单 -->
                <div class="reply-form" v-if="replyTo === item.comment.id">
                  <a-textarea
                    v-model:value="replyContent"
                    :rows="2"
                    placeholder="写下你的回复..."
                  />
                  <a-space>
                    <a-button size="small" @click="submitReply(item.comment.id)">提交</a-button>
                    <a-button size="small" @click="replyTo = null">取消</a-button>
                  </a-space>
                </div>

                <!-- 子评论 -->
                <div class="child-comments" v-if="item.children && item.children.length > 0">
                  <div class="child-comment" v-for="child in item.children" :key="child.id">
                    <span class="child-author">{{ child.userId }}</span>
                    <span class="child-content">{{ child.content }}</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </a-spin>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import { useUserStore } from '@/stores'
import { getArticleDetail, getArticleComments, createComment, likeComment, likeArticle, collectArticle, checkArticleLikeStatus, checkArticleCollectStatus } from '@/api/blog'
import { followUser, unfollowUser, getFollowStatus } from '@/api/social'
import { LikeOutlined, StarOutlined, EyeOutlined } from '@ant-design/icons-vue'
import { message } from 'ant-design-vue'

const route = useRoute()
const userStore = useUserStore()

const loading = ref(false)
const article = ref<any>(null)
const author = ref<any>(null)
const comments = ref<any[]>([])
const newComment = ref('')
const commentLoading = ref(false)
const replyTo = ref<number | null>(null)
const replyContent = ref('')
const liked = ref(false)
const collected = ref(false)
const isFollowing = ref(false)

const isSelf = computed(() => {
  return userStore.userInfo?.id === author.value?.id
})

const articleId = computed(() => Number(route.params.id))

onMounted(async () => {
  await loadArticle()
  await loadComments()
})

async function loadArticle() {
  loading.value = true
  try {
    const res = await getArticleDetail(articleId.value)
    article.value = res.data.article
    author.value = res.data.author

    // 检查关注状态
    if (author.value && userStore.isLoggedIn && !isSelf.value) {
      try {
        const statusRes = await getFollowStatus(author.value.id)
        isFollowing.value = statusRes.data
      } catch (e) {
        // 忽略错误
      }
    }

    // 检查点赞/收藏状态
    if (userStore.isLoggedIn) {
      try {
        const likeRes = await checkArticleLikeStatus(articleId.value)
        liked.value = likeRes.data === true
      } catch (e) {
        // 忽略错误
      }
      try {
        const collectRes = await checkArticleCollectStatus(articleId.value)
        collected.value = collectRes.data === true
      } catch (e) {
        // 忽略错误
      }
    }
  } catch (e) {
    message.error('加载文章失败')
  } finally {
    loading.value = false
  }
}

async function loadComments() {
  try {
    const res = await getArticleComments(articleId.value, { page: 1, size: 50 })
    comments.value = res.data || []
  } catch (e) {
    console.error('加载评论失败', e)
  }
}

function renderMarkdown(content: string) {
  // 简单的Markdown渲染（实际项目中建议使用marked或markdown-it）
  if (!content) return ''
  return content
    .replace(/^### (.*$)/gim, '<h3>$1</h3>')
    .replace(/^## (.*$)/gim, '<h2>$1</h2>')
    .replace(/^# (.*$)/gim, '<h1>$1</h1>')
    .replace(/\n/g, '<br>')
}

function formatDate(date: string) {
  if (!date) return ''
  return new Date(date).toLocaleDateString('zh-CN')
}

async function handleLike() {
  if (!userStore.isLoggedIn) {
    message.warning('请先登录')
    return
  }
  try {
    const res = await likeArticle(articleId.value)
    if (res.code === 200 && res.data) {
      liked.value = res.data.liked
      if (article.value) {
        article.value.likes = res.data.likes
      }
      message.success(liked.value ? '点赞成功' : '已取消点赞')
    }
  } catch (e: any) {
    message.error(e.message || '操作失败')
  }
}

async function handleCollect() {
  if (!userStore.isLoggedIn) {
    message.warning('请先登录')
    return
  }
  try {
    const res = await collectArticle(articleId.value)
    if (res.code === 200 && res.data) {
      collected.value = res.data.collected
      if (article.value) {
        article.value.collects = res.data.collects
      }
      message.success(collected.value ? '收藏成功' : '已取消收藏')
    }
  } catch (e: any) {
    message.error(e.message || '操作失败')
  }
}

async function handleFollow() {
  if (!userStore.isLoggedIn) {
    message.warning('请先登录')
    return
  }
  try {
    if (isFollowing.value) {
      await unfollowUser(author.value.id)
      isFollowing.value = false
      message.success('已取消关注')
    } else {
      await followUser(author.value.id)
      isFollowing.value = true
      message.success('关注成功')
    }
  } catch (e: any) {
    message.error(e.message || '操作失败')
  }
}

async function submitComment() {
  if (!newComment.value.trim()) {
    message.warning('评论内容不能为空')
    return
  }
  commentLoading.value = true
  try {
    await createComment({
      articleId: articleId.value,
      content: newComment.value,
      parentId: 0
    })
    message.success('评论成功')
    newComment.value = ''
    await loadComments()
  } catch (e: any) {
    message.error(e.message || '评论失败')
  } finally {
    commentLoading.value = false
  }
}

async function submitReply(parentId: number) {
  if (!replyContent.value.trim()) {
    message.warning('回复内容不能为空')
    return
  }
  try {
    await createComment({
      articleId: articleId.value,
      content: replyContent.value,
      parentId
    })
    message.success('回复成功')
    replyContent.value = ''
    replyTo.value = null
    await loadComments()
  } catch (e: any) {
    message.error(e.message || '回复失败')
  }
}

async function handleCommentLike(commentId: number) {
  try {
    await likeComment(commentId)
    message.success('点赞成功')
    await loadComments()
  } catch (e: any) {
    message.error(e.message || '操作失败')
  }
}
</script>

<style scoped>
.blog-detail-page {
  max-width: 900px;
  margin: 0 auto;
  padding: 24px;
}

.article-cover {
  width: 100%;
  height: 400px;
  border-radius: 12px;
  overflow: hidden;
  margin-bottom: 24px;
}

.article-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.article-header {
  margin-bottom: 32px;
}

.article-title {
  font-size: 32px;
  font-weight: 700;
  color: #fff;
  margin: 0 0 16px;
  line-height: 1.4;
}

.article-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  padding-bottom: 16px;
  border-bottom: 1px solid #3d3d4d;
}

.meta-info {
  display: flex;
  flex-direction: column;
}

.author-name {
  color: #4facfe;
  font-weight: 500;
}

.meta-time {
  color: #6b6b7b;
  font-size: 13px;
}

.article-actions {
  margin-left: auto;
  display: flex;
  gap: 8px;
}

.article-actions .ant-btn.active {
  color: #4facfe;
}

.article-actions .ant-btn.active.liked {
  color: #f5222d;
}

.article-actions .ant-btn.active.collected {
  color: #faad14;
}

.article-tags {
  margin-top: 16px;
  display: flex;
  gap: 8px;
}

.article-content {
  color: #e0e0e0;
  font-size: 16px;
  line-height: 1.8;
  padding: 24px 0;
  border-bottom: 1px solid #3d3d4d;
}

.article-content :deep(h1),
.article-content :deep(h2),
.article-content :deep(h3) {
  color: #fff;
  margin: 24px 0 16px;
}

.article-footer {
  padding: 24px 0;
}

.author-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  background: #1e1e2e;
  border-radius: 12px;
}

.author-info {
  flex: 1;
}

.author-info .author-name {
  font-size: 18px;
  font-weight: 600;
}

.author-bio {
  color: #8b8b9a;
  font-size: 14px;
  margin-top: 4px;
}

.comment-section {
  margin-top: 32px;
}

.section-title {
  font-size: 20px;
  color: #fff;
  margin-bottom: 24px;
}

.comment-form {
  margin-bottom: 24px;
}

.comment-form .ant-btn {
  margin-top: 12px;
}

.comment-list {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.comment-item {
  display: flex;
  gap: 12px;
}

.comment-content {
  flex: 1;
}

.comment-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.comment-author {
  color: #4facfe;
  font-weight: 500;
}

.comment-time {
  color: #6b6b7b;
  font-size: 13px;
}

.comment-text {
  color: #e0e0e0;
  line-height: 1.6;
}

.comment-actions {
  margin-top: 8px;
}

.reply-form {
  margin-top: 12px;
  padding: 12px;
  background: #1e1e2e;
  border-radius: 8px;
}

.child-comments {
  margin-top: 12px;
  padding-left: 16px;
  border-left: 2px solid #3d3d4d;
}

.child-comment {
  padding: 8px 0;
  font-size: 14px;
}

.child-author {
  color: #4facfe;
  margin-right: 8px;
}

.child-content {
  color: #8b8b9a;
}
</style>