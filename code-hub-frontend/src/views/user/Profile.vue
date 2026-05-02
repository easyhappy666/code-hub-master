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
            <h2>{{ userInfo.username }}</h2>
            <p class="bio">{{ userInfo.bio || '这个人很懒，什么都没写' }}</p>
          </div>
          <div class="stats-section">
            <div class="stat-item">
              <span class="stat-value">{{ userInfo.resources }}</span>
              <span class="stat-label">资源</span>
            </div>
            <div class="stat-item">
              <span class="stat-value">{{ userInfo.followers }}</span>
              <span class="stat-label">粉丝</span>
            </div>
            <div class="stat-item">
              <span class="stat-value">{{ userInfo.following }}</span>
              <span class="stat-label">关注</span>
            </div>
          </div>
          <div class="actions-section">
            <a-button block @click="showEditModal = true">
              <EditOutlined /> 编辑资料
            </a-button>
          </div>
        </div>
      </a-col>

      <!-- 右侧内容区域 -->
      <a-col :xs="24" :lg="16">
        <div class="content-card card">
          <a-tabs v-model:activeKey="activeTab">
            <a-tab-pane key="resources" tab="我的资源">
              <div class="tab-content">
                <a-empty v-if="myResources.length === 0" description="暂无资源" />
                <div v-else class="resource-list">
                  <div v-for="item in myResources" :key="item.id" class="resource-item">
                    <div class="resource-info">
                      <h4>{{ item.title }}</h4>
                      <span class="resource-date">{{ item.createTime }}</span>
                    </div>
                    <div class="resource-actions">
                      <a-button type="text" @click="$router.push(`/resource/${item.id}`)">
                        <EyeOutlined /> 查看
                      </a-button>
                      <a-button type="text" @click="handleEditResource(item)">
                        <EditOutlined /> 编辑
                      </a-button>
                      <a-popconfirm
                        title="确定删除该资源吗？"
                        @confirm="handleDeleteResource(item.id)"
                      >
                        <a-button type="text" danger>
                          <DeleteOutlined /> 删除
                        </a-button>
                      </a-popconfirm>
                    </div>
                  </div>
                </div>
              </div>
            </a-tab-pane>
            <a-tab-pane key="collections" tab="资源收藏">
              <div class="tab-content">
                <a-empty v-if="myCollections.length === 0" description="暂无收藏" />
                <div v-else class="resource-list">
                  <div v-for="item in myCollections" :key="item.id" class="resource-item">
                    <div class="resource-info">
                      <h4>{{ item.title }}</h4>
                      <span class="resource-date">{{ item.collectTime }}</span>
                    </div>
                    <div class="resource-actions">
                      <a-button type="text" @click="$router.push(`/resource/${item.id}`)">
                        <EyeOutlined /> 查看
                      </a-button>
                      <a-popconfirm
                        title="确定取消收藏吗？"
                        @confirm="handleUncollect(item.id)"
                      >
                        <a-button type="text" danger>
                          <StarOutlined /> 取消收藏
                        </a-button>
                      </a-popconfirm>
                    </div>
                  </div>
                </div>
              </div>
            </a-tab-pane>
            <a-tab-pane key="blog-collections" tab="博客收藏">
              <div class="tab-content">
                <a-empty v-if="myBlogCollections.length === 0" description="暂无博客收藏" />
                <div v-else class="article-list">
                  <div v-for="item in myBlogCollections" :key="item.id" class="article-item">
                    <div class="article-cover" v-if="item.coverImage">
                      <img :src="item.coverImage" :alt="item.title" />
                    </div>
                    <div class="article-info">
                      <h4 @click="$router.push(`/blog/${item.id}`)">{{ item.title }}</h4>
                      <div class="article-meta">
                        <span><EyeOutlined /> {{ item.views }}</span>
                        <span><LikeOutlined /> {{ item.likes }}</span>
                        <span><CommentOutlined /> {{ item.comments }}</span>
                        <span class="collect-time">收藏于 {{ item.collectTime }}</span>
                      </div>
                    </div>
                    <div class="resource-actions">
                      <a-button type="text" @click="$router.push(`/blog/detail/${item.id}`)">
                        <EyeOutlined /> 查看
                      </a-button>
                      <a-popconfirm
                        title="确定取消收藏吗？"
                        @confirm="handleUncollectBlog(item.id)"
                      >
                        <a-button type="text" danger>
                          <StarOutlined /> 取消收藏
                        </a-button>
                      </a-popconfirm>
                    </div>
                  </div>
                </div>
              </div>
            </a-tab-pane>
            <a-tab-pane key="settings" tab="账号设置">
              <div class="settings-content">
                <a-form :model="settingsForm" layout="vertical" @finish="saveSettings">
                  <a-form-item label="邮箱" name="email">
                    <a-input v-model:value="settingsForm.email" />
                  </a-form-item>
                  <a-form-item label="个人简介" name="bio">
                    <a-textarea v-model:value="settingsForm.bio" :rows="4" />
                  </a-form-item>
                  <a-form-item label="技术栈" name="skills">
                    <a-select v-model:value="settingsForm.skills" mode="tags" placeholder="输入技术栈后按回车">
                    </a-select>
                  </a-form-item>
                  <a-form-item>
                    <a-button type="primary" html-type="submit">保存设置</a-button>
                  </a-form-item>
                </a-form>
              </div>
            </a-tab-pane>
          </a-tabs>
        </div>
      </a-col>
    </a-row>

    <!-- 编辑资料弹窗 -->
    <a-modal v-model:open="showEditModal" title="编辑资料" @ok="handleSaveProfile" :confirmLoading="saving">
      <a-form :model="editForm" layout="vertical">
        <a-form-item label="用户名" name="username">
          <a-input v-model:value="editForm.username" />
        </a-form-item>
        <a-form-item label="个人简介" name="bio">
          <a-textarea v-model:value="editForm.bio" :rows="4" />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import { useUserStore } from '@/stores'
import {
  UserOutlined,
  EditOutlined,
  EyeOutlined,
  DeleteOutlined,
  StarOutlined,
  LikeOutlined,
  CommentOutlined
} from '@ant-design/icons-vue'
import { getMyResources, getMyCollections, deleteResource, uncollectResource } from '@/api/resource'
import { getFollowStats } from '@/api/social'
import { getUserProfile, updateUserProfile } from '@/api/user'
import { getMyCollectedArticles, collectArticle } from '@/api/blog'

const userStore = useUserStore()
const activeTab = ref('resources')
const showEditModal = ref(false)
const saving = ref(false)
const loading = ref(false)

const userInfo = reactive({
  username: '',
  email: '',
  avatar: '',
  bio: '',
  resources: 0,
  followers: 0,
  following: 0,
  skills: [] as string[]
})

const editForm = reactive({
  username: '',
  bio: ''
})

const settingsForm = reactive({
  email: '',
  bio: '',
  skills: [] as string[]
})

const myResources = ref<any[]>([])
const myCollections = ref<any[]>([])
const myBlogCollections = ref<any[]>([])
const totalResources = ref(0)
const totalCollections = ref(0)

onMounted(async () => {
  // 从后端加载用户信息
  try {
    const res = await getUserProfile()
    if (res.code === 200 && res.data) {
      userInfo.username = res.data.username || '用户'
      userInfo.email = res.data.email || ''
      userInfo.avatar = res.data.avatar || ''
      userInfo.bio = res.data.bio || ''
      userInfo.skills = res.data.skills ? res.data.skills.split(',') : []
      
      // 加载关注统计
      try {
        const statsRes = await getFollowStats(res.data.id)
        if (statsRes.code === 200 && statsRes.data) {
          userInfo.followers = statsRes.data.followers || 0
          userInfo.following = statsRes.data.following || 0
        }
      } catch (e) {
        console.error('加载关注统计失败', e)
      }
      
      // 更新 localStorage
      localStorage.setItem('userInfo', JSON.stringify(res.data))
    }
  } catch (e) {
    console.error('加载用户信息失败', e)
    // fallback 到 localStorage
    const storedUserInfo = localStorage.getItem('userInfo')
    if (storedUserInfo) {
      try {
        const info = JSON.parse(storedUserInfo)
        userInfo.username = info.username || '用户'
        userInfo.email = info.email || ''
        userInfo.avatar = info.avatar || ''
      } catch (e) {
        console.error('解析用户信息失败', e)
      }
    }
  }
  
  // 加载资源列表和收藏列表
  await loadMyResources()
  await loadMyCollections()
  await loadMyBlogCollections()
  
  // 初始化表单
  editForm.username = userInfo.username
  editForm.bio = userInfo.bio || ''
  settingsForm.email = userInfo.email
  settingsForm.bio = userInfo.bio || ''
  settingsForm.skills = userInfo.skills || []
})

async function loadMyResources() {
  loading.value = true
  try {
    const res = await getMyResources({ page: 1, size: 50 })
    if (res.code === 200) {
      myResources.value = res.data?.records || []
      totalResources.value = res.data?.total || 0
      userInfo.resources = totalResources.value
    }
  } catch (e) {
    console.error('加载我的资源失败', e)
  } finally {
    loading.value = false
  }
}

async function loadMyCollections() {
  try {
    console.log('=== 当前用户信息 ===')
    console.log('userStore.userInfo:', userStore.userInfo)
    console.log('userStore.token:', userStore.token ? '有token' : '无token')
    const res = await getMyCollections({ page: 1, size: 50 })
    console.log('=== 我的收藏 API 响应 ===')
    console.log('code:', res.code)
    console.log('data:', res.data)
    console.log('records:', res.data?.records)
    if (res.code === 200) {
      myCollections.value = res.data?.records || []
      totalCollections.value = res.data?.total || 0
    } else {
      console.log('收藏加载失败:', res.message)
    }
  } catch (e) {
    console.error('加载我的收藏失败', e)
  }
}

async function loadMyBlogCollections() {
  try {
    const res = await getMyCollectedArticles()
    if (res.code === 200) {
      myBlogCollections.value = res.data || []
    }
  } catch (e) {
    console.error('加载博客收藏失败', e)
  }
}

const handleEditResource = (item: any) => {
  message.info('编辑资源功能开发中')
}

const handleDeleteResource = async (id: number) => {
  try {
    await deleteResource(id)
    myResources.value = myResources.value.filter(item => item.id !== id)
    message.success('删除成功')
  } catch (e: any) {
    message.error(e.message || '删除失败')
  }
}

const handleUncollect = async (id: number) => {
  try {
    await uncollectResource(id)
    myCollections.value = myCollections.value.filter(item => item.id !== id)
    message.success('已取消收藏')
  } catch (e: any) {
    message.error(e.message || '取消收藏失败')
  }
}

const handleUncollectBlog = async (id: number) => {
  try {
    await collectArticle(id)
    myBlogCollections.value = myBlogCollections.value.filter(item => item.id !== id)
    message.success('已取消收藏')
  } catch (e: any) {
    message.error(e.message || '取消收藏失败')
  }
}

const handleSaveProfile = async () => {
  saving.value = true
  try {
    await updateUserProfile({
      nickname: editForm.username,
      bio: editForm.bio
    })
    userInfo.username = editForm.username
    userInfo.bio = editForm.bio
    showEditModal.value = false
    message.success('资料更新成功')
  } catch (e: any) {
    message.error(e.message || '保存失败')
  } finally {
    saving.value = false
  }
}

const saveSettings = async () => {
  try {
    await updateUserProfile({
      email: settingsForm.email,
      bio: settingsForm.bio,
      skills: Array.isArray(settingsForm.skills) ? settingsForm.skills.join(',') : settingsForm.skills
    })
    userInfo.bio = settingsForm.bio
    userInfo.email = settingsForm.email
    message.success('设置已保存')
  } catch (e: any) {
    message.error(e.message || '保存失败')
  }
}
</script>

<style lang="scss" scoped>
.user-profile-page {
  .profile-card {
    text-align: center;

    .avatar-section {
      padding-bottom: 24px;
      border-bottom: 1px solid var(--bg-border);
      margin-bottom: 24px;

      h2 {
        font-size: 24px;
        color: var(--text-white);
        margin: 16px 0 8px;
      }

      .bio {
        color: var(--text-muted);
      }
    }

    .stats-section {
      display: flex;
      justify-content: space-around;
      padding-bottom: 24px;
      border-bottom: 1px solid var(--bg-border);
      margin-bottom: 24px;

      .stat-item {
        display: flex;
        flex-direction: column;
        align-items: center;

        .stat-value {
          font-size: 24px;
          font-weight: 600;
          color: var(--primary-color);
        }

        .stat-label {
          color: var(--text-muted);
          font-size: 13px;
        }
      }
    }
  }

  .content-card {
    min-height: 400px;

    .resource-list {
      .resource-item {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding: 16px;
        border-bottom: 1px solid var(--bg-border);
        transition: background 0.3s;

        &:hover {
          background: rgba(102, 126, 234, 0.05);
        }

        &:last-child {
          border-bottom: none;
        }

        .resource-info {
          h4 {
            color: var(--text-white);
            margin-bottom: 4px;
          }

          .resource-date {
            color: var(--text-muted);
            font-size: 13px;
          }
        }

        .resource-actions {
          display: flex;
          gap: 8px;
        }
      }
    }

    .article-list {
      .article-item {
        display: flex;
        gap: 16px;
        padding: 16px;
        border-bottom: 1px solid var(--bg-border);
        transition: background 0.3s;

        &:hover {
          background: rgba(102, 126, 234, 0.05);
        }

        &:last-child {
          border-bottom: none;
        }

        .article-cover {
          width: 120px;
          height: 80px;
          flex-shrink: 0;
          border-radius: 8px;
          overflow: hidden;

          img {
            width: 100%;
            height: 100%;
            object-fit: cover;
          }
        }

        .article-info {
          flex: 1;
          display: flex;
          flex-direction: column;
          justify-content: center;

          h4 {
            color: var(--text-white);
            margin-bottom: 8px;
            cursor: pointer;

            &:hover {
              color: var(--primary-color);
            }
          }

          .article-meta {
            display: flex;
            gap: 16px;
            color: var(--text-muted);
            font-size: 13px;

            .collect-time {
              margin-left: auto;
            }
          }
        }

        .resource-actions {
          display: flex;
          align-items: center;
          gap: 8px;
        }
      }
    }

    .settings-content {
      max-width: 500px;
    }
  }
}
</style>
