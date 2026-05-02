<template>
  <div class="main-layout">
    <!-- 顶部导航 -->
    <header class="header">
      <div class="header-content">
        <!-- Logo -->
        <div class="logo" @click="$router.push('/')">
          <span class="logo-icon">⚡</span>
          <span class="logo-text">Code Hub</span>
        </div>

        <!-- 导航菜单 -->
        <nav class="nav-menu">
          <router-link
            v-for="item in navItems"
            :key="item.path"
            :to="item.path"
            class="nav-item"
            :class="{ active: isActive(item.path) }"
          >
            <component :is="item.icon" />
            <span>{{ item.title }}</span>
          </router-link>
        </nav>

        <!-- 搜索框 -->
        <div class="search-box">
          <a-input-search
            v-model:value="searchKey"
            placeholder="搜索资源、文章..."
            style="width: 280px"
            @search="onSearch"
          />
        </div>

        <!-- 用户信息 -->
        <div class="user-section">
          <template v-if="userStore.isLoggedIn">
            <!-- 通知图标 -->
            <a-badge :count="unreadCount" :offset="[-2, 2]">
              <a-button type="text" @click="$router.push('/social')">
                <template #icon><BellOutlined /></template>
              </a-button>
            </a-badge>
            <!-- 社交中心入口 -->
            <a-button type="text" @click="$router.push('/social')">
              <template #icon><TeamOutlined /></template>
              社交
            </a-button>
            <a-dropdown>
              <div class="user-avatar">
                <a-avatar :src="userStore.userInfo?.avatar" :size="36">
                  <template #icon><UserOutlined /></template>
                </a-avatar>
              </div>
              <template #overlay>
                <a-menu>
                  <a-menu-item key="profile" @click="$router.push('/user/profile')">
                    <UserOutlined /> 个人中心
                  </a-menu-item>
                  <a-menu-divider />
                  <a-menu-item key="logout" @click="handleLogout">
                    <LogoutOutlined /> 退出登录
                  </a-menu-item>
                </a-menu>
              </template>
            </a-dropdown>
          </template>
          <template v-else>
            <a-button type="primary" @click="$router.push('/auth/login')">
              登录
            </a-button>
            <a-button @click="$router.push('/auth/register')">注册</a-button>
          </template>
        </div>
      </div>
    </header>

    <!-- 主内容区 -->
    <main class="main-content">
      <router-view v-slot="{ Component }">
        <transition name="fade" mode="out-in">
          <component :is="Component" />
        </transition>
      </router-view>
    </main>

    <!-- 页脚 -->
    <footer class="footer">
      <div class="footer-content">
        <div class="footer-links">
          <a href="#">关于我们</a>
          <a href="#">帮助中心</a>
          <a href="#">用户协议</a>
          <a href="#">联系方式</a>
        </div>
        <div class="footer-copyright">
          © 2024 Code Hub. All rights reserved.
        </div>
      </div>
    </footer>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores'
import { message } from 'ant-design-vue'
import {
  HomeOutlined,
  AppstoreOutlined,
  BookOutlined,
  QuestionCircleOutlined,
  RobotOutlined,
  UserOutlined,
  LogoutOutlined,
  BellOutlined,
  TeamOutlined,
  CrownOutlined
} from '@ant-design/icons-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const searchKey = ref('')
const unreadCount = ref(0)

// 获取未读消息数量
const loadUnreadCount = async () => {
  if (!userStore.isLoggedIn) return
  try {
    const { getUnreadCount } = await import('@/api/social')
    const res = await getUnreadCount()
    unreadCount.value = res.data || 0
  } catch (e) {
    console.error('获取未读消息数失败', e)
  }
}

// 页面加载时获取未读消息数
import { onMounted } from 'vue'
onMounted(() => {
  loadUnreadCount()
})

const navItems = [
  { path: '/home', title: '首页', icon: HomeOutlined },
  { path: '/resource', title: '资源导航', icon: AppstoreOutlined },
  { path: '/blog', title: '技术博客', icon: BookOutlined },
  { path: '/qa', title: '问答社区', icon: QuestionCircleOutlined },
  { path: '/ai', title: 'AI 助手', icon: RobotOutlined },
  { path: '/vip', title: 'VIP', icon: CrownOutlined }
]

const isActive = (path: string) => {
  return route.path.startsWith(path)
}

const onSearch = (value: string) => {
  if (value.trim()) {
    router.push({ path: '/search', query: { q: value } })
  }
}

const handleLogout = () => {
  userStore.logout()
  message.success('已退出登录')
  router.push('/')
}
</script>

<style lang="scss" scoped>
.main-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.header {
  background: var(--bg-card);
  border-bottom: 1px solid var(--bg-border);
  position: sticky;
  top: 0;
  z-index: 1000;

  .header-content {
    max-width: 1400px;
    margin: 0 auto;
    padding: 0 24px;
    height: 64px;
    display: flex;
    align-items: center;
    gap: 40px;
  }

  .logo {
    display: flex;
    align-items: center;
    gap: 8px;
    cursor: pointer;
    
    .logo-icon {
      font-size: 28px;
    }
    
    .logo-text {
      font-size: 22px;
      font-weight: 700;
      background: var(--primary-gradient);
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
    }
  }

  .nav-menu {
    display: flex;
    gap: 8px;
    
    .nav-item {
      display: flex;
      align-items: center;
      gap: 6px;
      padding: 8px 16px;
      border-radius: 6px;
      color: var(--text-gray);
      transition: all 0.3s;
      
      &:hover {
        background: rgba(102, 126, 234, 0.1);
        color: var(--primary-color);
      }
      
      &.active {
        background: var(--primary-gradient);
        color: white;
      }
    }
  }

  .search-box {
    flex: 1;
    max-width: 400px;
  }

  .user-section {
    display: flex;
    gap: 12px;
    align-items: center;
    
    .user-avatar {
      cursor: pointer;
      padding: 4px;
      border-radius: 50%;
      transition: all 0.3s;
      
      &:hover {
        background: rgba(102, 126, 234, 0.1);
      }
    }
  }
}

.main-content {
  flex: 1;
  max-width: 1400px;
  width: 100%;
  margin: 0 auto;
  padding: 0;
}

.footer {
  background: var(--bg-card);
  border-top: 1px solid var(--bg-border);
  margin-top: auto;

  .footer-content {
    max-width: 1400px;
    margin: 0 auto;
    padding: 24px;
    text-align: center;
  }

  .footer-links {
    display: flex;
    justify-content: center;
    gap: 24px;
    margin-bottom: 12px;
    
    a {
      color: var(--text-muted);
      
      &:hover {
        color: var(--primary-color);
      }
    }
  }

  .footer-copyright {
    color: var(--text-muted);
    font-size: 13px;
  }
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
