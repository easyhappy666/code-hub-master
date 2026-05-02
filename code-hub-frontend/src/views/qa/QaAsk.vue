<template>
  <div class="qa-ask-page">
    <div class="ask-container">
      <div class="page-header">
        <a-button @click="$router.back()" type="text" class="back-btn">
          <template #icon><arrow-left-outlined /></template>
          返回
        </a-button>
        <h1 class="page-title">发布问题</h1>
      </div>

      <div class="ask-content">
        <!-- 主表单 -->
        <div class="main-form">
          <a-form
            :model="form"
            :rules="rules"
            layout="vertical"
            ref="formRef"
          >
            <!-- 标题 -->
            <a-form-item label="问题标题" name="title">
              <a-input
                v-model:value="form.title"
                size="large"
                placeholder="请用简洁明确的语言描述你的问题（10-200字）"
                :maxlength="200"
                show-count
                class="title-input"
              />
            </a-form-item>

            <!-- 分类 -->
            <a-form-item label="所属分类" name="categoryId">
              <div class="category-select">
                <div
                  v-for="cat in categories"
                  :key="cat.id"
                  :class="['cat-option', { active: form.categoryId === cat.id }]"
                  @click="form.categoryId = cat.id"
                >
                  <span class="cat-icon">{{ cat.icon }}</span>
                  <span>{{ cat.name }}</span>
                </div>
              </div>
            </a-form-item>

            <!-- 标签 -->
            <a-form-item label="添加标签">
              <div class="tags-input">
                <a-tag
                  v-for="(tag, idx) in form.tagList"
                  :key="tag"
                  closable
                  @close="removeTag(idx)"
                  class="form-tag"
                >{{ tag }}</a-tag>
                <a-input
                  v-if="inputVisible"
                  ref="tagInputRef"
                  v-model:value="tagInput"
                  style="width: 100px"
                  size="small"
                  @blur="addTag"
                  @keyup.enter="addTag"
                />
                <a-tag
                  v-else-if="form.tagList.length < 5"
                  class="add-tag-btn"
                  @click="showTagInput"
                >
                  <plus-outlined /> 添加标签
                </a-tag>
              </div>
              <div class="tag-hint">最多添加5个标签，便于其他人找到你的问题</div>
            </a-form-item>

            <!-- 问题内容 -->
            <a-form-item label="问题详情" name="content">
              <a-textarea
                v-model:value="form.content"
                :rows="12"
                placeholder="详细描述你的问题，包括：&#10;1. 问题背景&#10;2. 错误信息或异常现象&#10;3. 已尝试的解决方案&#10;4. 相关代码片段（推荐使用 Markdown 格式）"
                :maxlength="10000"
                show-count
                class="content-textarea"
              />
            </a-form-item>

            <!-- 悬赏 -->
            <a-form-item label="积分悬赏（可选）">
              <div class="bounty-section">
                <a-slider
                  v-model:value="form.bounty"
                  :min="0"
                  :max="500"
                  :step="10"
                  :marks="bountyMarks"
                  class="bounty-slider"
                />
                <div class="bounty-display">
                  <span v-if="form.bounty === 0" class="no-bounty">不设悬赏</span>
                  <span v-else class="has-bounty">
                    🏆 悬赏 <strong>{{ form.bounty }}</strong> 积分
                  </span>
                </div>
              </div>
              <div class="bounty-hint">悬赏积分将在采纳最佳答案后转给回答者</div>
            </a-form-item>

            <!-- 提交按钮 -->
            <a-form-item>
              <div class="form-actions">
                <a-button size="large" @click="$router.back()">取消</a-button>
                <a-button
                  type="primary"
                  size="large"
                  :loading="submitting"
                  @click="submitQuestion"
                  class="submit-btn"
                >
                  发布问题
                </a-button>
              </div>
            </a-form-item>
          </a-form>
        </div>

        <!-- 右侧提示 -->
        <div class="ask-tips">
          <div class="tips-card">
            <h3>💡 好问题的标准</h3>
            <ul>
              <li>标题简洁，能概括问题核心</li>
              <li>提供完整的错误信息</li>
              <li>附上相关代码（使用代码块）</li>
              <li>说明开发环境和版本信息</li>
              <li>描述已尝试的解决方案</li>
            </ul>
          </div>
          <div class="tips-card">
            <h3>📝 Markdown 语法</h3>
            <div class="md-hints">
              <div class="md-item"><code>**粗体**</code></div>
              <div class="md-item"><code>*斜体*</code></div>
              <div class="md-item"><code>```代码块```</code></div>
              <div class="md-item"><code>> 引用</code></div>
              <div class="md-item"><code>- 列表</code></div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ArrowLeftOutlined, PlusOutlined } from '@ant-design/icons-vue'
import { message } from 'ant-design-vue'
import { createQuestion } from '@/api/qa'

const router = useRouter()
const formRef = ref()
const submitting = ref(false)
const inputVisible = ref(false)
const tagInput = ref('')
const tagInputRef = ref()

const form = ref({
  title: '',
  categoryId: null as number | null,
  tagList: [] as string[],
  content: '',
  bounty: 0
})

const rules = {
  title: [
    { required: true, message: '请输入问题标题', trigger: 'blur' },
    { min: 10, max: 200, message: '标题长度在10-200字之间', trigger: 'blur' }
  ],
  content: [
    { required: true, message: '请详细描述你的问题', trigger: 'blur' },
    { min: 20, message: '问题描述至少20个字', trigger: 'blur' }
  ]
}

const categories = [
  { id: 1, icon: '🎨', name: '前端开发' },
  { id: 2, icon: '⚙️', name: '后端开发' },
  { id: 3, icon: '🗄️', name: '数据库' },
  { id: 4, icon: '🚀', name: 'DevOps' },
  { id: 5, icon: '📱', name: '移动开发' },
  { id: 6, icon: '🧮', name: '算法' },
  { id: 7, icon: '🤖', name: '人工智能' }
]

const bountyMarks = { 0: '0', 50: '50', 100: '100', 200: '200', 500: '500' }

function showTagInput() {
  inputVisible.value = true
  nextTick(() => tagInputRef.value?.focus())
}

function addTag() {
  const tag = tagInput.value.trim()
  if (tag && !form.value.tagList.includes(tag)) {
    form.value.tagList.push(tag)
  }
  inputVisible.value = false
  tagInput.value = ''
}

function removeTag(idx: number) {
  form.value.tagList.splice(idx, 1)
}

async function submitQuestion() {
  try {
    await formRef.value?.validate()
  } catch {
    return
  }

  submitting.value = true
  try {
    const data = {
      title: form.value.title,
      categoryId: form.value.categoryId,
      tags: form.value.tagList.join(','),
      content: form.value.content,
      bounty: form.value.bounty
    }
    const res = await createQuestion(data)
    if (res.code === 200) {
      message.success('问题发布成功！')
      const id = res.data?.id
      router.push(id ? `/qa/detail/${id}` : '/qa')
    } else {
      message.error(res.message || '发布失败')
    }
  } catch (e: any) {
    if (e?.response?.status === 401) {
      message.warning('请先登录')
      router.push('/auth/login')
    } else {
      message.error('发布失败，请稍后重试')
    }
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped lang="scss">
.qa-ask-page {
  min-height: 100vh;
  background: #0f0f1a;
  padding: 24px;
}

.ask-container {
  max-width: 1100px;
  margin: 0 auto;
}

.page-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 24px;

  .back-btn { color: rgba(255,255,255,0.5); }
  .page-title {
    font-size: 22px;
    font-weight: 700;
    color: #fff;
    margin: 0;
  }
}

.ask-content {
  display: flex;
  gap: 24px;
}

.main-form {
  flex: 1;
  background: rgba(22, 33, 62, 0.8);
  border: 1px solid rgba(102, 126, 234, 0.15);
  border-radius: 16px;
  padding: 28px;

  :deep(.ant-form-item-label > label) {
    color: #e0e0e0;
    font-weight: 600;
    font-size: 15px;
  }
}

.title-input {
  background: rgba(15, 15, 26, 0.8) !important;
  border-color: rgba(102, 126, 234, 0.3) !important;
  color: #fff !important;
  font-size: 16px;

  &:focus { border-color: #667eea !important; }
}

.category-select {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;

  .cat-option {
    display: flex;
    align-items: center;
    gap: 6px;
    padding: 8px 14px;
    border: 1px solid rgba(102, 126, 234, 0.2);
    border-radius: 8px;
    cursor: pointer;
    color: rgba(255,255,255,0.6);
    font-size: 14px;
    transition: all 0.2s;

    &:hover { border-color: rgba(102, 126, 234, 0.5); color: #e0e0e0; }
    &.active {
      background: rgba(102, 126, 234, 0.2);
      border-color: #667eea;
      color: #667eea;
      font-weight: 600;
    }
    .cat-icon { font-size: 18px; }
  }
}

.tags-input {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  align-items: center;
  padding: 8px;
  border: 1px solid rgba(102, 126, 234, 0.3);
  border-radius: 8px;
  background: rgba(15, 15, 26, 0.8);

  .form-tag {
    background: rgba(102, 126, 234, 0.2);
    border-color: rgba(102, 126, 234, 0.4);
    color: #667eea;
  }

  .add-tag-btn {
    cursor: pointer;
    background: transparent;
    border: 1px dashed rgba(102, 126, 234, 0.4);
    color: rgba(255,255,255,0.4);
    &:hover { border-color: #667eea; color: #667eea; }
  }
}

.tag-hint, .bounty-hint {
  font-size: 12px;
  color: rgba(255,255,255,0.35);
  margin-top: 4px;
}

.content-textarea {
  background: rgba(15, 15, 26, 0.8) !important;
  border-color: rgba(102, 126, 234, 0.3) !important;
  color: #e0e0e0 !important;
  font-family: 'JetBrains Mono', monospace;
  font-size: 14px;
  &:focus { border-color: #667eea !important; }
}

.bounty-section {
  padding: 8px 16px;

  .bounty-slider { margin-bottom: 16px; }

  .bounty-display {
    text-align: center;
    font-size: 14px;
    color: rgba(255,255,255,0.5);
    .has-bounty { color: #faad14; font-size: 16px; }
  }
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 8px;

  .submit-btn {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    border: none;
    padding: 0 32px;
    height: 42px;
    font-size: 15px;
    font-weight: 600;
    border-radius: 8px;
  }
}

// 右侧提示
.ask-tips {
  width: 240px;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  gap: 16px;

  .tips-card {
    background: rgba(22, 33, 62, 0.8);
    border: 1px solid rgba(102, 126, 234, 0.15);
    border-radius: 12px;
    padding: 16px;

    h3 {
      font-size: 14px;
      font-weight: 600;
      color: #e0e0e0;
      margin: 0 0 10px;
    }

    ul {
      padding-left: 16px;
      margin: 0;
      color: rgba(255,255,255,0.45);
      font-size: 13px;
      line-height: 2;
    }

    .md-hints {
      display: flex;
      flex-direction: column;
      gap: 4px;

      .md-item code {
        background: rgba(102, 126, 234, 0.1);
        border: 1px solid rgba(102, 126, 234, 0.2);
        border-radius: 4px;
        padding: 2px 6px;
        font-size: 12px;
        color: #667eea;
      }
    }
  }
}
</style>
