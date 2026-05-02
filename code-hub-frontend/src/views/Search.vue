<template>
  <div class="search-page">
    <div class="search-header">
      <h2>搜索结果：{{ keyword }}</h2>
    </div>

    <a-tabs v-model:activeKey="activeTab" @change="handleTabChange">
      <a-tab-pane key="resources" tab="资源导航" />
      <a-tab-pane key="blogs" tab="技术博客" />
      <a-tab-pane key="questions" tab="问答社区" />
    </a-tabs>

    <!-- 资源列表 -->
    <div v-if="activeTab === 'resources'" class="result-list">
      <a-spin :spinning="loading">
        <a-list
          v-if="resources.length > 0"
          :data-source="resources"
          :pagination="{
            current: resourcePage,
            pageSize: 10,
            total: resourceTotal,
            onChange: (page) => loadResources(page)
          }"
        >
          <template #renderItem="{ item }">
            <a-list-item style="cursor: pointer" @click="$router.push(`/resource/${item.id}`)">
              <a-list-item-meta :title="item.title" :description="item.description">
                <template #avatar>
                  <a-avatar :src="item.icon" />
                </template>
              </a-list-item-meta>
              <template #actions>
                <a-tag>{{ item.tags || '' }}</a-tag>
                <a :href="item.url" target="_blank" @click.stop>访问</a>
              </template>
            </a-list-item>
          </template>
        </a-list>
        <a-empty v-else-if="!loading" description="暂无相关资源" />
      </a-spin>
    </div>

    <!-- 博客列表 -->
    <div v-if="activeTab === 'blogs'" class="result-list">
      <a-spin :spinning="loading">
        <a-list
          v-if="blogs.length > 0"
          :data-source="blogs"
          :pagination="{
            current: blogPage,
            pageSize: 10,
            total: blogTotal,
            onChange: (page) => loadBlogs(page)
          }"
        >
          <template #renderItem="{ item }">
            <a-list-item>
              <a-list-item-meta
                :title="item.title"
                :description="`${item.summary?.slice(0, 100)}...`"
              >
                <template #avatar>
                  <a-avatar src="https://api.dicebear.com/7.x/initials/svg?seed=blog" />
                </template>
              </a-list-item-meta>
              <template #actions>
                <span><EyeOutlined /> {{ item.views || 0 }}</span>
                <span><LikeOutlined /> {{ item.likes || 0 }}</span>
                <router-link :to="`/blog/detail/${item.id}`">查看</router-link>
              </template>
            </a-list-item>
          </template>
        </a-list>
        <a-empty v-else-if="!loading" description="暂无相关文章" />
      </a-spin>
    </div>

    <!-- 问答列表 -->
    <div v-if="activeTab === 'questions'" class="result-list">
      <a-spin :spinning="loading">
        <a-list
          v-if="questions.length > 0"
          :data-source="questions"
          :pagination="{
            current: questionPage,
            pageSize: 10,
            total: questionTotal,
            onChange: (page) => loadQuestions(page)
          }"
        >
          <template #renderItem="{ item }">
            <a-list-item>
              <a-list-item-meta :title="item.title" :description="`浏览: ${item.views || 0} | 回答: ${item.answerCount || 0}`">
                <template #avatar>
                  <a-avatar src="https://api.dicebear.com/7.x/initials/svg?seed=qa" />
                </template>
              </a-list-item-meta>
              <template #actions>
                <a-tag v-if="item.bestAnswerId" color="green">已解决</a-tag>
                <router-link :to="`/qa/detail/${item.id}`">查看</router-link>
              </template>
            </a-list-item>
          </template>
        </a-list>
        <a-empty v-else-if="!loading" description="暂无相关问题" />
      </a-spin>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, watch, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { EyeOutlined, LikeOutlined } from '@ant-design/icons-vue'
import { getResourceList } from '@/api/resource'
import { getArticleList } from '@/api/blog'
import { getQuestionList } from '@/api/qa'

const route = useRoute()

const keyword = ref('')
const activeTab = ref('resources')

// 资源
const resources = ref<any[]>([])
const resourcePage = ref(1)
const resourceTotal = ref(0)

// 博客
const blogs = ref<any[]>([])
const blogPage = ref(1)
const blogTotal = ref(0)

// 问答
const questions = ref<any[]>([])
const questionPage = ref(1)
const questionTotal = ref(0)

const loading = ref(false)

// 加载资源
const loadResources = async (page = 1) => {
  loading.value = true
  try {
    const res = await getResourceList({ keyword: keyword.value, page, size: 10 })
    if (res.code === 200) {
      resources.value = res.data?.records || []
      resourceTotal.value = res.data?.total || 0
      resourcePage.value = page
    }
  } finally {
    loading.value = false
  }
}

// 加载博客
const loadBlogs = async (page = 1) => {
  loading.value = true
  try {
    const res = await getArticleList({ keyword: keyword.value, page, size: 10 })
    if (res.code === 200) {
      // BlogArticleController 返回的是数组，不是 {list, total} 格式
      blogs.value = Array.isArray(res.data) ? res.data : []
      blogTotal.value = blogs.value.length
      blogPage.value = page
    }
  } finally {
    loading.value = false
  }
}

// 加载问答
const loadQuestions = async (page = 1) => {
  loading.value = true
  try {
    const res = await getQuestionList({ keyword: keyword.value, page, size: 10 })
    if (res.code === 200) {
      // QaQuestionController 返回的是 {list, total} 格式
      questions.value = res.data?.list || []
      questionTotal.value = res.data?.total || 0
      questionPage.value = page
    }
  } finally {
    loading.value = false
  }
}

const handleTabChange = (key: string) => {
  if (key === 'resources') loadResources()
  if (key === 'blogs') loadBlogs()
  if (key === 'questions') loadQuestions()
}

onMounted(() => {
  keyword.value = route.query.q as string || ''
  if (keyword.value) {
    loadResources()
  }
})

watch(() => route.query.q, (newVal) => {
  keyword.value = newVal as string || ''
  if (keyword.value) {
    loadResources()
  }
})
</script>

<style scoped lang="scss">
.search-page {
  padding: 24px;

  .search-header {
    margin-bottom: 24px;

    h2 {
      margin: 0;
    }
  }

  .result-list {
    min-height: 300px;
  }
}
</style>
