<template>
  <div class="social-page">
    <div class="page-header">
      <h1 class="page-title">社交中心</h1>
    </div>

    <a-tabs v-model:activeKey="activeTab" @change="onTabChange">
      <a-tab-pane key="following" tab="我的关注">
        <div class="user-list">
          <a-spin :spinning="loading">
            <div class="user-card" v-for="user in followingList" :key="user.id">
              <a-avatar :src="user.avatar" :size="60">
                {{ user.nickname?.charAt(0) || user.username?.charAt(0) }}
              </a-avatar>
              <div class="user-info">
                <div class="user-name">{{ user.nickname || user.username }}</div>
                <div class="user-bio">{{ user.bio || '暂无简介' }}</div>
                <div class="follow-time">关注于 {{ formatDate(user.followTime) }}</div>
              </div>
              <a-button @click="goToUserProfile(user.id)">查看主页</a-button>
            </div>
            <a-empty v-if="!loading && followingList.length === 0" description="暂无关注" />
          </a-spin>
        </div>
      </a-tab-pane>

      <a-tab-pane key="followers" tab="我的粉丝">
        <div class="user-list">
          <a-spin :spinning="loading">
            <div class="user-card" v-for="user in followerList" :key="user.id">
              <a-avatar :src="user.avatar" :size="60">
                {{ user.nickname?.charAt(0) || user.username?.charAt(0) }}
              </a-avatar>
              <div class="user-info">
                <div class="user-name">{{ user.nickname || user.username }}</div>
                <div class="user-bio">{{ user.bio || '暂无简介' }}</div>
                <div class="follow-time">关注于 {{ formatDate(user.followTime) }}</div>
              </div>
              <a-button @click="goToUserProfile(user.id)">查看主页</a-button>
            </div>
            <a-empty v-if="!loading && followerList.length === 0" description="暂无粉丝" />
          </a-spin>
        </div>
      </a-tab-pane>

      <a-tab-pane key="notifications" tab="消息通知">
        <div class="notification-list">
          <a-spin :spinning="loading">
            <div 
              class="notification-item" 
              :class="{ unread: !item.isRead }"
              v-for="item in notifications" 
              :key="item.id"
              @click="handleNotificationClick(item)"
            >
              <div class="notification-icon">
                <HeartOutlined v-if="item.type === 'like'" />
                <MessageOutlined v-if="item.type === 'comment'" />
                <UserAddOutlined v-if="item.type === 'follow'" />
                <BellOutlined v-else />
              </div>
              <div class="notification-content">
                <div class="notification-title">{{ item.title }}</div>
                <div class="notification-text">{{ item.content }}</div>
                <div class="notification-time">{{ formatDate(item.createTime) }}</div>
              </div>
              <a-button type="text" size="small" @click.stop="handleDeleteNotification(item.id)">
                <DeleteOutlined />
              </a-button>
            </div>
            <a-empty v-if="!loading && notifications.length === 0" description="暂无通知" />
          </a-spin>
          
          <div class="notification-actions" v-if="notifications.length > 0">
            <a-button @click="markAllAsRead" :loading="markingRead">
              全部标记为已读
            </a-button>
          </div>
        </div>
      </a-tab-pane>
    </a-tabs>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores'
import { getFollowingList, getFollowerList, getFollowStats } from '@/api/social'
import { getNotificationList, markAsRead, markAllAsRead as markAllReadApi, deleteNotification, getUnreadCount } from '@/api/social'
import { HeartOutlined, MessageOutlined, UserAddOutlined, BellOutlined, DeleteOutlined } from '@ant-design/icons-vue'
import { message } from 'ant-design-vue'

const router = useRouter()
const userStore = useUserStore()

const activeTab = ref('following')
const loading = ref(false)
const markingRead = ref(false)
const followingList = ref<any[]>([])
const followerList = ref<any[]>([])
const notifications = ref<any[]>([])

onMounted(async () => {
  if (!userStore.isLoggedIn) {
    message.warning('请先登录')
    return
  }
  await loadFollowing()
})

async function onTabChange(key: string) {
  if (key === 'following') {
    await loadFollowing()
  } else if (key === 'followers') {
    await loadFollowers()
  } else if (key === 'notifications') {
    await loadNotifications()
  }
}

async function loadFollowing() {
  if (!userStore.userInfo?.id) {
    message.warning('请先登录')
    return
  }
  loading.value = true
  try {
    const res = await getFollowingList(userStore.userInfo.id, { page: 1, size: 50 })
    followingList.value = res.data || []
  } catch (e) {
    console.error('加载关注列表失败', e)
  } finally {
    loading.value = false
  }
}

async function loadFollowers() {
  if (!userStore.userInfo?.id) {
    message.warning('请先登录')
    return
  }
  loading.value = true
  try {
    const res = await getFollowerList(userStore.userInfo.id, { page: 1, size: 50 })
    followerList.value = res.data || []
  } catch (e) {
    console.error('加载粉丝列表失败', e)
  } finally {
    loading.value = false
  }
}

async function loadNotifications() {
  loading.value = true
  try {
    const res = await getNotificationList({ page: 1, size: 50 })
    notifications.value = res.data || []
  } catch (e) {
    console.error('加载通知列表失败', e)
  } finally {
    loading.value = false
  }
}

function formatDate(date: string) {
  if (!date) return ''
  return new Date(date).toLocaleDateString('zh-CN')
}

function goToUserProfile(userId: number) {
  router.push(`/user/profile/${userId}`)
}

async function handleNotificationClick(item: any) {
  if (!item.isRead) {
    try {
      await markAsRead(item.id)
      item.isRead = 1
    } catch (e) {
      console.error('标记已读失败', e)
    }
  }
}

async function handleDeleteNotification(id: number) {
  try {
    await deleteNotification(id)
    message.success('删除成功')
    notifications.value = notifications.value.filter(n => n.id !== id)
  } catch (e: any) {
    message.error(e.message || '删除失败')
  }
}

async function markAllAsRead() {
  markingRead.value = true
  try {
    await markAllReadApi()
    message.success('已全部标记为已读')
    notifications.value.forEach(n => n.isRead = 1)
  } catch (e: any) {
    message.error(e.message || '操作失败')
  } finally {
    markingRead.value = false
  }
}
</script>

<style scoped>
.social-page {
  max-width: 900px;
  margin: 0 auto;
  padding: 24px;
}

.page-header {
  margin-bottom: 24px;
}

.page-title {
  font-size: 28px;
  font-weight: 600;
  color: #fff;
  margin: 0;
}

.user-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.user-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  background: #1e1e2e;
  border-radius: 12px;
}

.user-info {
  flex: 1;
}

.user-name {
  font-size: 16px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 4px;
}

.user-bio {
  color: #8b8b9a;
  font-size: 14px;
  margin-bottom: 4px;
}

.follow-time {
  color: #6b6b7b;
  font-size: 12px;
}

.notification-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.notification-item {
  display: flex;
  align-items: flex-start;
  gap: 16px;
  padding: 16px;
  background: #1e1e2e;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s;
}

.notification-item:hover {
  background: #252536;
}

.notification-item.unread {
  border-left: 3px solid #4facfe;
}

.notification-icon {
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #2d2d3d;
  border-radius: 50%;
  color: #4facfe;
  font-size: 18px;
}

.notification-content {
  flex: 1;
}

.notification-title {
  font-size: 15px;
  font-weight: 500;
  color: #fff;
  margin-bottom: 4px;
}

.notification-text {
  color: #8b8b9a;
  font-size: 14px;
  margin-bottom: 4px;
}

.notification-time {
  color: #6b6b7b;
  font-size: 12px;
}

.notification-actions {
  margin-top: 16px;
  display: flex;
  justify-content: center;
}
</style>