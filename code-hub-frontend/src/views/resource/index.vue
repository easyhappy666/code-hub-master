<template>
  <div class="resource-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1>资源导航</h1>
      <p>发现和分享优质编程资源</p>
    </div>

    <!-- 分类标签 -->
    <div class="category-tabs">
      <a-tabs v-model:activeKey="activeCategory" @change="onCategoryChange">
        <a-tab-pane key="0" tab="全部" />
        <a-tab-pane v-for="cat in categories" :key="String(cat.id)" :tab="cat.name" />
      </a-tabs>
    </div>

    <!-- 搜索和筛选 -->
    <div class="filter-bar">
      <a-input-search
        v-model:value="searchKey"
        placeholder="搜索资源..."
        style="width: 300px"
        @search="onSearch"
      />
      <div class="filter-actions">
        <a-select v-model:value="sortBy" style="width: 150px" @change="loadResources">
          <a-select-option value="latest">最新发布</a-select-option>
          <a-select-option value="stars">最多收藏</a-select-option>
          <a-select-option value="hot">最受欢迎</a-select-option>
        </a-select>
        <a-button type="primary" @click="showAddModal = true">
          <PlusOutlined /> 添加资源
        </a-button>
      </div>
    </div>

    <!-- 资源列表 -->
    <div class="resource-list">
      <a-row :gutter="[24, 24]">
        <a-col :xs="24" :sm="12" :lg="8" :xl="6" v-for="(item, index) in resources" :key="item.id">
          <div class="resource-card card" @click="goToDetail(item.id)">
            <div class="card-header">
              <div class="resource-icon" :style="{ background: getIconBg(item.categoryId) }">
                {{ getIcon(item.categoryId) }}
              </div>
              <div class="header-right">
                <a-tag v-if="item.type === 'tutorial'" color="purple">📖 教程</a-tag>
                <a-tag v-else color="blue">🔗 链接</a-tag>
                <a-tag :color="getCategoryColor(index)">{{ getCategoryName(item.categoryId) }}</a-tag>
              </div>
            </div>
            <h3 class="card-title">{{ item.title }}</h3>
            <p class="card-desc">{{ item.description }}</p>
            <div class="card-tags">
              <a-tag v-for="tag in (item.tags || '').split(',')" :key="tag" size="small" v-if="item.tags">{{ tag }}</a-tag>
            </div>
            <div class="card-footer">
              <div class="author">
                <a-avatar :size="24" :src="item.userAvatar">
                  <template #icon><UserOutlined /></template>
                </a-avatar>
                <span>{{ item.userName || '匿名' }}</span>
              </div>
              <div class="stats">
                <span><StarOutlined /> {{ item.stars || 0 }}</span>
                <span><EyeOutlined /> {{ item.views || 0 }}</span>
              </div>
            </div>
          </div>
        </a-col>
      </a-row>

      <!-- 加载更多 -->
      <div class="load-more" v-if="hasMore && !loading">
        <a-button type="dashed" size="large" @click="loadMore">
          加载更多 ({{ resources.length }}/{{ total }})
        </a-button>
      </div>

      <!-- 加载中 -->
      <div class="loading-more" v-if="loading">
        <a-spin />
      </div>

      <!-- 空状态 -->
      <a-empty v-if="!loading && resources.length === 0" description="暂无资源" />
    </div>

    <!-- 添加资源弹窗 -->
    <a-modal
      v-model:open="showAddModal"
      title="添加资源"
      width="700px"
      :footer="null"
    >
      <a-form :model="addForm" layout="vertical" @finish="onAddResource">
        <a-form-item label="资源类型" name="type">
          <a-radio-group v-model:value="addForm.type" button-style="solid">
            <a-radio-button value="link">🔗 链接型</a-radio-button>
            <a-radio-button value="tutorial">📖 教程型</a-radio-button>
          </a-radio-group>
          <div class="type-tip">
            <span v-if="addForm.type === 'link'">链接型：填写外部链接，用户点击后跳转到第三方网站</span>
            <span v-else>教程型：在站内展示 Markdown 内容，适合分享操作指南/教程卡片</span>
          </div>
        </a-form-item>

        <a-form-item label="资源标题" name="title" :rules="[{ required: true, message: '请输入资源标题' }]">
          <a-input v-model:value="addForm.title" placeholder="请输入资源标题" />
        </a-form-item>

        <a-form-item label="资源分类" name="category" :rules="[{ required: true, message: '请选择资源分类' }]">
          <a-select v-model:value="addForm.category" placeholder="请选择资源分类">
            <a-select-option v-for="cat in categories" :key="cat.id" :value="String(cat.id)">{{ cat.name }}</a-select-option>
          </a-select>
        </a-form-item>

        <!-- 链接型：显示URL输入 -->
        <a-form-item v-if="addForm.type === 'link'" label="资源链接" name="url" :rules="[{ required: true, message: '请输入资源链接' }, { type: 'url', message: '请输入有效的 URL' }]">
          <a-input v-model:value="addForm.url" placeholder="请输入资源链接，如 https://github.com/example/repo" />
        </a-form-item>

        <!-- 教程型：显示Markdown编辑器 -->
        <a-form-item v-if="addForm.type === 'tutorial'" label="教程内容" name="content" :rules="[{ required: true, message: '请输入教程内容' }]">
          <a-textarea
            v-model:value="addForm.content"
            :rows="10"
            placeholder="请输入 Markdown 格式的教程内容，支持 Markdown 语法..."
          />
          <div class="editor-tip">支持 Markdown 语法，可使用标题、列表、代码块、表格等格式</div>
        </a-form-item>

        <!-- 教程型：可选参考链接 -->
        <a-form-item v-if="addForm.type === 'tutorial'" label="参考链接" name="url">
          <a-input v-model:value="addForm.url" placeholder="可选，填写的链接会在教程底部显示为参考链接" />
        </a-form-item>

        <a-form-item label="资源描述" name="description" :rules="[{ required: true, message: '请输入资源描述' }]">
          <a-textarea v-model:value="addForm.description" :rows="3" placeholder="请输入资源描述，简洁明了地介绍这个资源" />
        </a-form-item>

        <a-form-item label="标签" name="tags">
          <a-select v-model:value="addForm.tags" mode="tags" placeholder="输入标签后按回车添加">
          </a-select>
        </a-form-item>

        <a-form-item>
          <a-space>
            <a-button type="primary" html-type="submit" :loading="submitting">提交</a-button>
            <a-button @click="showAddModal = false">取消</a-button>
          </a-space>
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import {
  PlusOutlined,
  StarOutlined,
  EyeOutlined,
  UserOutlined
} from '@ant-design/icons-vue'
import { getResourceList, getResourceCategories, createResource } from '@/api/resource'

const router = useRouter()

// 状态
const activeCategory = ref('0')
const searchKey = ref('')
const sortBy = ref('latest')
const loading = ref(false)
const hasMore = ref(true)
const page = ref(1)
const pageSize = ref(12)
const total = ref(0)
const showAddModal = ref(false)
const submitting = ref(false)
const categories = ref<any[]>([])

// 添加表单
const addForm = reactive({
  type: 'link',
  title: '',
  category: '',
  url: '',
  content: '',
  description: '',
  tags: [] as string[]
})

// 资源数据
const resources = ref<any[]>([])

// 方法
const getCategoryColor = (index: number) => {
  const colors = ['blue', 'green', 'orange', 'purple', 'red', 'cyan', 'magenta', 'gold']
  return colors[index % colors.length]
}

const getIcon = (categoryId: number) => {
  const icons: Record<number, string> = {
    1: '⚡', 2: '🔧', 3: '🛠️', 4: '📚',
    5: '🚀', 6: '💻', 7: '🔗', 8: '📦'
  }
  return icons[categoryId] || '📁'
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

const getCategoryName = (categoryId: number) => {
  const cat = categories.value.find(c => c.id === categoryId)
  return cat ? cat.name : '未分类'
}

const loadCategories = async () => {
  try {
    const res = await getResourceCategories()
    if (res.code === 200) {
      categories.value = res.data || []
    }
  } catch (e) {
    console.error('加载分类失败', e)
  }
}

const onCategoryChange = () => {
  page.value = 1
  resources.value = []
  loadResources()
}

const onSearch = () => {
  page.value = 1
  resources.value = []
  loadResources()
}

const loadResources = async () => {
  loading.value = true
  try {
    const categoryId = activeCategory.value === '0' ? undefined : Number(activeCategory.value)
    const res = await getResourceList({
      categoryId,
      keyword: searchKey.value || undefined,
      sortBy: sortBy.value,
      pageNum: page.value,
      pageSize: pageSize.value
    })
    if (res.code === 200) {
      const data = res.data || {}
      if (page.value === 1) {
        resources.value = data.records || []
      } else {
        resources.value = [...resources.value, ...(data.records || [])]
      }
      total.value = data.total || 0
      hasMore.value = resources.value.length < total.value
    }
  } catch (e) {
    console.error('加载资源失败', e)
  } finally {
    loading.value = false
  }
}

const loadMore = () => {
  page.value++
  loadResources()
}

const goToDetail = (id: number) => {
  router.push(`/resource/${id}`)
}

const onAddResource = async () => {
  submitting.value = true
  try {
    const res = await createResource({
      type: addForm.type,
      title: addForm.title,
      categoryId: Number(addForm.category),
      url: addForm.url || '',
      content: addForm.content || '',
      description: addForm.description,
      tags: addForm.tags.join(',')
    })
    if (res.code === 200) {
      message.success('资源提交成功，等待审核')
      showAddModal.value = false
      // 重置表单
      addForm.type = 'link'
      addForm.title = ''
      addForm.category = ''
      addForm.url = ''
      addForm.content = ''
      addForm.description = ''
      addForm.tags = []
      // 刷新列表
      loadResources()
    } else {
      message.error(res.message || '提交失败')
    }
  } catch (e) {
    console.error('提交失败', e)
    message.error('提交失败，请重试')
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  loadCategories()
  loadResources()
})
</script>

<style lang="scss" scoped>
.resource-page {
  .page-header {
    margin-bottom: 32px;

    h1 {
      font-size: 32px;
      font-weight: 600;
      color: var(--text-white);
      margin-bottom: 8px;
    }

    p {
      color: var(--text-muted);
      font-size: 16px;
    }
  }

  .category-tabs {
    margin-bottom: 24px;
  }

  .filter-bar {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 24px;

    .filter-actions {
      display: flex;
      gap: 12px;
    }
  }

  .resource-list {
    .resource-card {
      cursor: pointer;
      height: 100%;
      transition: all 0.3s ease;

      &:hover {
        transform: translateY(-4px);
        border-color: var(--primary-color);
      }

      .card-header {
        display: flex;
        justify-content: space-between;
        align-items: flex-start;
        margin-bottom: 16px;

        .header-right {
          display: flex;
          flex-direction: column;
          align-items: flex-end;
          gap: 4px;
        }
      }

      .resource-icon {
        width: 48px;
        height: 48px;
        border-radius: 10px;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 24px;
        color: white;
      }

      .card-title {
        font-size: 18px;
        font-weight: 600;
        color: var(--text-white);
        margin-bottom: 8px;
      }

      .card-desc {
        color: var(--text-muted);
        font-size: 14px;
        line-height: 1.6;
        margin-bottom: 12px;
        display: -webkit-box;
        -webkit-line-clamp: 2;
        -webkit-box-orient: vertical;
        overflow: hidden;
      }

      .card-tags {
        margin-bottom: 16px;
        min-height: 24px;
      }

      .card-footer {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding-top: 12px;
        border-top: 1px solid var(--bg-border);

        .author {
          display: flex;
          align-items: center;
          gap: 8px;
          font-size: 13px;
          color: var(--text-muted);
        }

        .stats {
          display: flex;
          gap: 16px;
          font-size: 13px;
          color: var(--text-muted);

          span {
            display: flex;
            align-items: center;
            gap: 4px;
          }

          span:first-child {
            color: var(--warning-color);
          }
        }
      }
    }

    .load-more {
      text-align: center;
      margin-top: 32px;
    }

    .loading-more {
      text-align: center;
      margin-top: 32px;
      padding: 20px;
    }
  }
}

.type-tip {
  margin-top: 8px;
  font-size: 12px;
  color: var(--text-muted);
}

.editor-tip {
  margin-top: 8px;
  font-size: 12px;
  color: var(--text-muted);
}
</style>
