<template>
  <div class="user-profile-page">
    <a-row :gutter="[24, 24]">
      <!-- 左侧个人信息卡片 -->
      <a-col :xs="24" :lg="8">
        <div class="profile-card card">
          <div class="avatar-section">
            <a-avatar :src="userInfo.avatar" :size="120">
              <template #icon><UserOutlined /></template>
            </a-avatar>
            <h2>{{ userInfo.nickname || userInfo.username }}</h2>
            <p class="bio">{{ userInfo.bio || '这个人很懒，什么都没写' }}</p>
          </div>
          <div class="stats-section">
            <div class="stat-item">
              <span class="stat-value">{{ stats.resources }}</span>
              <span class="stat-label">资源</span>
            </div>
            <div class="stat-item clickable" @click="switchTab('followers')">
              <span class="stat-value">{{ stats.followers }}</span>
              <span class="stat-label">粉丝</span>
            </div>
            <div class="stat-item clickable" @click="switchTab('following')">
              <span class="stat-value">{{ stats.following }}</span>
              <span class="stat-label">关注</span>
            </div>
          </div>
          <div class="actions-section" v-if="!isOwnProfile">
            <a-button
              v-if="!isFollowing"
              type="primary"
              block
              @click="handleFollow"
              :loading="followLoading"
            >
              <PlusOutlined /> 关注
            </a-button>
            <a-button
              v-else
              block
              @click="handleUnfollow"
              :loading="followLoading"
            >
              已关注
            </a-button>
          </div>
        </div>
      </a-col>

      <!-- 右侧内容区域 -->
      <a-col :xs="24" :lg="16">
        <div class="content-section">
          <!-- 标签页 -->
          <a-tabs v-model:activeKey="activeTab" @change="onTabChange">
            <a-tab-pane key="resources" tab="Ta 的资源" />
            <a-tab-pane key="articles" tab="Ta 的文章" />
            <a-tab-pane key="following" tab="关注" />
            <a-tab-pane key="followers" tab="粉丝" />
          </a-tabs>

          <!-- 资源列表 -->
          <div v-if="activeTab === 'resources'" class="resource-list">
            <div v-if="resources.length === 0" class="empty-tip">
              <InboxOutlined style="font-size: 48px; color: var(--text-muted);" />
              <p>暂无资源</p>
            </div>
            <a-list
              v-else
              :data-source="resources"
              :loading="resourcesLoading"
              item-layout="horizontal"
            >
              <template #renderItem="{ item }">
                <a-list-item>
                  <template #actions>
                    <span><LikeOutlined /> {{ item.likes || 0 }}</span>
                    <span><StarOutlined /> {{ item.collects || 0 }}</span>
                  </template>
                  <a-list-item-meta>
                    <template #title>
                      <a :href="`/resource/${item.id}`" @click.prevent="goResource(item.id)">
                        {{ item.title }}
                      </a>
                    </template>
                    <template #description>
                      <span>{{ item.description || '暂无描述' }}</span>
                    </template>
                  </a-list-item-meta>
                </a-list-item>
              </template>
            </a-list>
          </div>

          <!-- 文章列表 -->
          <div v-if="activeTab === 'articles'" class="article-list">
            <div v-if="articles.length === 0" class="empty-tip">
              <InboxOutlined style="font-size: 48px; color: var(--text-muted);" />
              <p>暂无文章</p>
            </div>
            <div v-else class="article-grid">
              <div
                v-for="item in articles"
                :key="item.id"
                class="article-item card"
                @click="goArticle(item.id)"
              >
                <h3>{{ item.title }}</h3>
                <p class="article-summary">{{ item.summary || item.content?.substring(0, 100) || '暂无摘要' }}</p>
                <div class="article-meta">
                  <span><CalendarOutlined /> {{ formatDate(item.createTime) }}</span>
                  <span><EyeOutlined /> {{ item.views || 0 }}</span>
                  <span><LikeOutlined /> {{ item.likes || 0 }}</span>
                </div>
              </div>
            </div>
          </div>

          <!-- 关注/粉丝列表 -->
          <div v-if="activeTab === 'following' || activeTab === 'followers'" class="user-list">
            <div v-if="userList.length === 0" class="empty-tip">
              <InboxOutlined style="font-size: 48px; color: var(--text-muted);" />
              <p>暂无数据</p>
            </div>
            <div v-else class="user-grid">
              <div
                v-for="item in userList"
                :key="item.id"
                class="user-item card"
                @click="goUser(item.id)"
              >
                <a-avatar :src="item.avatar" :size="64">
                  <template #icon><UserOutlined /></template>
                </a-avatar>
                <div class="user-info">
                  <h4>{{ item.nickname || item.username }}</h4>
                  <p>{{ item.bio || '这个人很懒，什么都没写' }}</p>
                </div>
              </div>
            </div>
          </div>
        </div>
      </a-col>
    </a-row>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import {
  UserOutlined,
  EditOutlined,
  PlusOutlined,
  InboxOutlined,
  CalendarOutlined,
  EyeOutlined,
  LikeOutlined,
  StarOutlined
} from '@ant-design/icons-vue'
import { getUserPublicInfo, getUserResources, getUserArticles } from '@/api/user'
import { getFollowingList, getFollowerList, followUser, unfollowUser, getFollowStatus } from '@/api/social'
import { useUserStore } from '@/stores'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const userId = ref<number>(Number(route.params.id))
const isOwnProfile = computed(() => userStore.userInfo?.id === userId.value)

const userInfo = ref<any>({
  username: '',
  nickname: '',
  avatar: '',
  bio: ''
})

const stats = ref({
  resources: 0,
  followers: 0,
  following: 0
})

const activeTab = ref('resources')
const resources = ref<any[]>([])
const articles = ref<any[]>([])
const userList = ref<any[]>([])

const resourcesLoading = ref(false)
const followLoading = ref(false)
const isFollowing = ref(false)

// 加载用户信息
async function loadUserInfo() {
  try {
    const res = await getUserPublicInfo(userId.value)
    if (res.code === 200) {
      userInfo.value = res.data || {}
      stats.value = {
        resources: userInfo.value.resources || 0,
        followers: userInfo.value.followers || 0,
        following: userInfo.value.following || 0
      }
    }
  } catch (e) {
    console.error('加载用户信息失败', e)
  }
}

// 加载用户资源
async function loadResources() {
  resourcesLoading.value = true
  try {
    const res = await getUserResources({ userId: userId.value, page: 1, size: 20 })
    if (res.code === 200) {
      resources.value = res.data?.records || []
    }
  } catch (e) {
    console.error('加载资源失败', e)
  } finally {
    resourcesLoading.value = false
  }
}

// 加载用户文章
async function loadArticles() {
  try {
    const res = await getUserArticles({ userId: userId.value, page: 1, size: 20 })
    if (res.code === 200) {
      articles.value = res.data?.records || []
    }
  } catch (e) {
    console.error('加载文章失败', e)
  }
}

// 加载关注列表
async function loadFollowing() {
  try {
    const res = await getFollowingList(userId.value, { page: 1, size: 20 })
    if (res.code === 200) {
      userList.value = (res.data?.records || []).map((item: any) => ({
        id: item.followUserId,
        username: item.followUsername,
        nickname: item.followNickname,
        avatar: item.followAvatar,
        bio: item.followBio
      }))
    }
  } catch (e) {
    console.error('加载关注列表失败', e)
  }
}

// 加载粉丝列表
async function loadFollowers() {
  try {
    const res = await getFollowerList({ userId: userId.value, page: 1, size: 20 })
    if (res.code === 200) {
      userList.value = (res.data?.records || []).map((item: any) => ({
        id: item.userId,
        username: item.username,
        nickname: item.nickname,
        avatar: item.avatar,
        bio: item.bio
      }))
    }
  } catch (e) {
    console.error('加载粉丝列表失败', e)
  }
}

// 切换标签页
function onTabChange(key: string) {
  if (key === 'resources') loadResources()
  else if (key === 'articles') loadArticles()
  else if (key === 'following') loadFollowing()
  else if (key === 'followers') loadFollowers()
}

function switchTab(key: string) {
  activeTab.value = key
  onTabChange(key)
}

// 关注
async function handleFollow() {
  if (!userStore.isLoggedIn) {
    message.warning('请先登录')
    router.push('/auth/login')
    return
  }
  followLoading.value = true
  try {
    const res = await followUser(userId.value)
    if (res.code === 200) {
      isFollowing.value = true
      stats.value.followers++
      message.success('关注成功')
    }
  } catch (e) {
    console.error('关注失败', e)
  } finally {
    followLoading.value = false
  }
}

// 取消关注
async function handleUnfollow() {
  followLoading.value = true
  try {
    const res = await unfollowUser(userId.value)
    if (res.code === 200) {
      isFollowing.value = false
      stats.value.followers--
      message.success('已取消关注')
    }
  } catch (e) {
    console.error('取消关注失败', e)
  } finally {
    followLoading.value = false
  }
}

// 检查关注状态
async function checkFollow() {
  if (!userStore.isLoggedIn || isOwnProfile.value) return
  try {
    const res = await getFollowStatus(userId.value)
    if (res.code === 200) {
      isFollowing.value = res.data || false
    }
  } catch (e) {
    console.error('检查关注状态失败', e)
  }
}

function goResource(id: number) {
  router.push({ name: 'ResourceDetail', params: { id } })
}

function goArticle(id: number) {
  router.push({ name: 'BlogDetail', params: { id } })
}

function goUser(id: number) {
  router.push(`/user/${id}`)
}

function formatDate(date: string) {
  if (!date) return ''
  return date.substring(0, 10)
}

onMounted(async () => {
  await loadUserInfo()
  loadResources()
  checkFollow()
})

watch(() => route.params.id, async (newId) => {
  if (newId) {
    userId.value = Number(newId)
    activeTab.value = 'resources'
    resources.value = []
    articles.value = []
    userList.value = []
    await loadUserInfo()
    loadResources()
    checkFollow()
  }
})
</script>

<style scoped lang="scss">
.user-profile-page {
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px;
}

.card {
  background: var(--bg-card);
  border-radius: 12px;
  padding: 24px;
  border: 1px solid var(--bg-border);
}

.profile-card {
  .avatar-section {
    text-align: center;
    padding-bottom: 20px;
    border-bottom: 1px solid var(--bg-border);

    h2 {
      margin-top: 16px;
      font-size: 20px;
      color: var(--text-white);
    }

    .bio {
      color: var(--text-muted);
      font-size: 14px;
      margin-top: 8px;
    }
  }

  .stats-section {
    display: flex;
    justify-content: space-around;
    padding: 20px 0;
    border-bottom: 1px solid var(--bg-border);

    .stat-item {
      text-align: center;
      cursor: default;

      &.clickable {
        cursor: pointer;
        transition: color 0.2s;

        &:hover {
          color: var(--primary-color);
        }
      }

      .stat-value {
        display: block;
        font-size: 20px;
        font-weight: 600;
        color: var(--text-white);
      }

      .stat-label {
        font-size: 13px;
        color: var(--text-muted);
      }
    }
  }

  .actions-section {
    padding-top: 20px;
  }
}

.content-section {
  .resource-list,
  .article-list,
  .user-list {
    min-height: 200px;
  }
}

.empty-tip {
  text-align: center;
  padding: 48px 0;
  color: var(--text-muted);

  p {
    margin-top: 12px;
  }
}

.article-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 16px;

  .article-item {
    cursor: pointer;
    transition: transform 0.2s, box-shadow 0.2s;

    &:hover {
      transform: translateY(-4px);
      box-shadow: 0 8px 24px rgba(0, 0, 0, 0.3);
    }

    h3 {
      color: var(--text-white);
      font-size: 16px;
      margin-bottom: 8px;
    }

    .article-summary {
      color: var(--text-muted);
      font-size: 14px;
      line-height: 1.6;
      margin-bottom: 12px;
    }

    .article-meta {
      display: flex;
      gap: 16px;
      color: var(--text-muted);
      font-size: 13px;

      span {
        display: flex;
        align-items: center;
        gap: 4px;
      }
    }
  }
}

.user-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 16px;

  .user-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    cursor: pointer;
    text-align: center;
    transition: transform 0.2s;

    &:hover {
      transform: translateY(-4px);
    }

    .user-info {
      margin-top: 12px;

      h4 {
        color: var(--text-white);
        font-size: 15px;
        margin-bottom: 4px;
      }

      p {
        color: var(--text-muted);
        font-size: 13px;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
        max-width: 160px;
      }
    }
  }
}
</style>
