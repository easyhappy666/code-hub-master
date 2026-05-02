<template>
  <div class="blog-list-page">
    <div class="page-header">
      <h1 class="page-title">技术博客</h1>
      <a-button type="primary" @click="showEditor = true" v-if="userStore.isLoggedIn">
        <template #icon><EditOutlined /></template>
        写文章
      </a-button>
    </div>

    <!-- 分类筛选 -->
    <div class="category-filter">
      <a-tag 
        :class="{ active: !selectedCategory }" 
        @click="selectedCategory = null"
      >
        全部
      </a-tag>
      <a-tag 
        v-for="cat in categories" 
        :key="cat.id"
        :class="{ active: selectedCategory === cat.id }"
        :color="selectedCategory === cat.id ? 'blue' : undefined"
        @click="selectedCategory = cat.id"
      >
        {{ cat.name }}
      </a-tag>
    </div>

    <!-- 文章列表 -->
    <div class="article-list">
      <a-spin :spinning="loading">
        <div class="article-card" v-for="article in articles" :key="article.id" @click="goToDetail(article.id)">
          <div class="article-cover" v-if="article.coverImage">
            <img :src="article.coverImage" :alt="article.title" />
          </div>
          <div class="article-content">
            <h2 class="article-title">{{ article.title }}</h2>
            <p class="article-summary">{{ article.summary }}</p>
            <div class="article-meta">
              <a-avatar :src="article.author?.avatar" :size="24">
                {{ article.author?.nickname?.charAt(0) }}
              </a-avatar>
              <span class="author-name">{{ article.author?.nickname || article.author?.username }}</span>
              <span class="meta-divider">|</span>
              <CalendarOutlined />
              <span>{{ formatDate(article.publishTime) }}</span>
              <span class="meta-divider">|</span>
              <EyeOutlined />
              <span>{{ article.views }}</span>
              <span class="meta-divider">|</span>
              <MessageOutlined />
              <span>{{ article.comments }}</span>
            </div>
            <div class="article-tags" v-if="article.tags">
              <a-tag v-for="tag in article.tags.split(',')" :key="tag" color="blue" size="small">
                {{ tag.trim() }}
              </a-tag>
            </div>
          </div>
        </div>

        <a-empty v-if="!loading && articles.length === 0" description="暂无文章" />
      </a-spin>
    </div>

    <!-- 分页 -->
    <div class="pagination" v-if="total > pageSize">
      <a-pagination
        v-model:current="currentPage"
        :total="total"
        :pageSize="pageSize"
        @change="loadArticles"
      />
    </div>

    <!-- 文章编辑器弹窗 -->
    <a-modal
      v-model:open="showEditor"
      title="写文章"
      :width="900"
      :footer="null"
    >
      <a-form :model="editorForm" layout="vertical">
        <a-form-item label="标题" required>
          <a-input v-model:value="editorForm.title" placeholder="请输入文章标题" />
        </a-form-item>
        <a-form-item label="分类">
          <a-select v-model:value="editorForm.categoryId" placeholder="选择分类">
            <a-select-option v-for="cat in categories" :key="cat.id" :value="cat.id">
              {{ cat.name }}
            </a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="摘要">
          <a-textarea v-model:value="editorForm.summary" :rows="2" placeholder="请输入文章摘要" />
        </a-form-item>
        <a-form-item label="封面图片">
          <a-input v-model:value="editorForm.coverImage" placeholder="请输入封面图片URL" />
        </a-form-item>
        <a-form-item label="标签">
          <a-input v-model:value="editorForm.tags" placeholder="多个标签用逗号分隔" />
        </a-form-item>
        <a-form-item label="内容" required>
          <a-textarea v-model:value="editorForm.content" :rows="15" placeholder="请输入文章内容（Markdown格式）" />
        </a-form-item>
        <a-form-item>
          <a-space>
            <a-button type="primary" @click="submitArticle(1)">发布</a-button>
            <a-button @click="submitArticle(0)">保存草稿</a-button>
          </a-space>
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores'
import { getCategoryList, getArticleList, createArticle } from '@/api/blog'
import { CalendarOutlined, EyeOutlined, MessageOutlined, EditOutlined } from '@ant-design/icons-vue'
import { message } from 'ant-design-vue'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const articles = ref<any[]>([])
const categories = ref<any[]>([])
const selectedCategory = ref<number | null>(null)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const showEditor = ref(false)
const editorForm = ref({
  title: '',
  categoryId: null as number | null,
  summary: '',
  coverImage: '',
  tags: '',
  content: ''
})

onMounted(async () => {
  await loadCategories()
  await loadArticles()
})

watch(selectedCategory, () => {
  currentPage.value = 1
  loadArticles()
})

async function loadCategories() {
  try {
    const res = await getCategoryList()
    categories.value = res.data || []
  } catch (e) {
    console.error('加载分类失败', e)
  }
}

async function loadArticles() {
  loading.value = true
  try {
    const res = await getArticleList({
      page: currentPage.value,
      size: pageSize.value,
      categoryId: selectedCategory.value,
      status: 1
    })
    if (res.code === 200) {
      articles.value = res.data?.records || []
      total.value = res.data?.total || 0
    }
  } catch (e) {
    console.error('加载文章失败', e)
  } finally {
    loading.value = false
  }
}

function goToDetail(id: number) {
  router.push(`/blog/detail/${id}`)
}

function formatDate(date: string) {
  if (!date) return ''
  return new Date(date).toLocaleDateString('zh-CN')
}

async function submitArticle(status: number) {
  if (!editorForm.value.title || !editorForm.value.content) {
    message.warning('标题和内容不能为空')
    return
  }
  try {
    await createArticle({
      ...editorForm.value,
      status
    })
    message.success(status === 1 ? '发布成功' : '保存草稿成功')
    showEditor.value = false
    editorForm.value = {
      title: '',
      categoryId: null,
      summary: '',
      coverImage: '',
      tags: '',
      content: ''
    }
    loadArticles()
  } catch (e: any) {
    message.error(e.message || '操作失败')
  }
}
</script>

<style scoped>
.blog-list-page {
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.page-title {
  font-size: 28px;
  font-weight: 600;
  color: #fff;
  margin: 0;
}

.category-filter {
  margin-bottom: 24px;
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.category-filter .ant-tag {
  cursor: pointer;
  transition: all 0.3s;
}

.category-filter .ant-tag.active {
  transform: scale(1.05);
}

.article-list {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.article-card {
  display: flex;
  background: #1e1e2e;
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s;
}

.article-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.4);
}

.article-cover {
  width: 280px;
  min-height: 180px;
  overflow: hidden;
}

.article-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.article-content {
  flex: 1;
  padding: 20px;
  display: flex;
  flex-direction: column;
}

.article-title {
  font-size: 20px;
  font-weight: 600;
  color: #fff;
  margin: 0 0 12px;
  line-height: 1.4;
}

.article-summary {
  color: #8b8b9a;
  font-size: 14px;
  line-height: 1.6;
  margin: 0 0 16px;
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.article-meta {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #6b6b7b;
  font-size: 13px;
  margin-bottom: 12px;
}

.author-name {
  color: #4facfe;
}

.meta-divider {
  color: #3d3d4d;
}

.article-tags {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.pagination {
  margin-top: 32px;
  display: flex;
  justify-content: center;
}

@media (max-width: 768px) {
  .article-card {
    flex-direction: column;
  }
  
  .article-cover {
    width: 100%;
    height: 180px;
  }
}
</style>