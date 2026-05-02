import { createRouter, createWebHistory, RouteRecordRaw } from 'vue-router'
import NProgress from 'nprogress'

// 路由配置
const routes: RouteRecordRaw[] = [
  {
    path: '/',
    component: () => import('@/layouts/MainLayout.vue'),
    redirect: '/home',
    children: [
      {
        path: 'home',
        name: 'Home',
        component: () => import('@/views/home/index.vue'),
        meta: { title: '首页' }
      },
      {
        path: 'resource',
        name: 'Resource',
        component: () => import('@/views/resource/index.vue'),
        meta: { title: '资源导航' }
      },
      {
        path: 'resource/:id',
        name: 'ResourceDetail',
        component: () => import('@/views/resource/ResourceDetail.vue'),
        meta: { title: '资源详情' }
      },
      {
        path: 'blog',
        name: 'BlogList',
        component: () => import('@/views/blog/BlogList.vue'),
        meta: { title: '技术博客' }
      },
      {
        path: 'blog/detail/:id',
        name: 'BlogDetail',
        component: () => import('@/views/blog/BlogDetail.vue'),
        meta: { title: '文章详情' }
      },
      {
        path: 'social',
        name: 'SocialCenter',
        component: () => import('@/views/social/SocialCenter.vue'),
        meta: { title: '社交中心', requiresAuth: true }
      },
      // ========== 第三期：问答社区 ==========
      {
        path: 'qa',
        name: 'QaList',
        component: () => import('@/views/qa/QaList.vue'),
        meta: { title: '问答社区' }
      },
      {
        path: 'qa/ask',
        name: 'QaAsk',
        component: () => import('@/views/qa/QaAsk.vue'),
        meta: { title: '发布问题', requiresAuth: true }
      },
      {
        path: 'qa/detail/:id',
        name: 'QaDetail',
        component: () => import('@/views/qa/QaDetail.vue'),
        meta: { title: '问题详情' }
      },
      // ========== 第三期：AI 问答 ==========
      {
        path: 'ai',
        name: 'AiChat',
        component: () => import('@/views/ai/AiChat.vue'),
        meta: { title: 'AI 助手', requiresAuth: true }
      },
      // ========== 第四期：VIP 会员 ==========
      {
        path: 'vip',
        name: 'VipCenter',
        component: () => import('@/views/vip/VipCenter.vue'),
        meta: { title: 'VIP 会员中心', requiresAuth: true }
      },
      {
        path: 'user/profile',
        name: 'UserProfile',
        component: () => import('@/views/user/Profile.vue'),
        meta: { title: '个人中心', requiresAuth: true }
      },
      {
        path: 'user/profile/:id',
        name: 'UserView',
        component: () => import('@/views/user/UserView.vue'),
        meta: { title: '用户主页' }
      },
      {
        path: 'search',
        name: 'Search',
        component: () => import('@/views/Search.vue'),
        meta: { title: '搜索结果' }
      }
    ]
  },
  {
    path: '/auth',
    component: () => import('@/layouts/AuthLayout.vue'),
    children: [
      {
        path: 'login',
        name: 'Login',
        component: () => import('@/views/auth/Login.vue'),
        meta: { title: '登录' }
      },
      {
        path: 'register',
        name: 'Register',
        component: () => import('@/views/auth/Register.vue'),
        meta: { title: '注册' }
      }
    ]
  },
  // ========== 第四期：管理后台 ==========
  {
    path: '/admin',
    component: () => import('@/layouts/AdminLayout.vue'),
    children: [
      {
        path: '',
        name: 'AdminDashboard',
        component: () => import('@/views/admin/AdminDashboard.vue'),
        meta: { title: '管理后台', requiresAdmin: true }
      }
    ]
  },
  {
    path: '/admin/login',
    name: 'AdminLogin',
    component: () => import('@/views/admin/AdminLogin.vue'),
    meta: { title: '管理员登录' }
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/NotFound.vue'),
    meta: { title: '页面不存在' }
  }
]

// 创建路由实例
const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior(to, from, savedPosition) {
    if (savedPosition) {
      return savedPosition
    } else {
      return { top: 0 }
    }
  }
})

// 路由前置守卫
router.beforeEach((to, from, next) => {
  NProgress.start()
  
  // 设置页面标题
  const title = to.meta.title as string
  document.title = title ? `${title} - Code Hub` : 'Code Hub - 开发者社区'
  
  // 检查是否需要管理员权限
  const requiresAdmin = to.matched.some(record => record.meta.requiresAdmin)
  const adminToken = localStorage.getItem('adminToken')
  
  if (requiresAdmin && !adminToken) {
    next({ name: 'AdminLogin', query: { redirect: to.fullPath } })
    return
  }
  
  // 检查是否需要登录
  const requiresAuth = to.matched.some(record => record.meta.requiresAuth)
  const token = localStorage.getItem('token')
  
  if (requiresAuth && !token) {
    next({ name: 'Login', query: { redirect: to.fullPath } })
  } else {
    next()
  }
})

// 路由后置守卫
router.afterEach(() => {
  NProgress.done()
})

export default router
