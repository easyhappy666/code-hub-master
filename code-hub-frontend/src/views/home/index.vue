<template>
  <div class="home-page">
    <!-- Hero 区域 -->
    <section class="hero-section">
      <div class="hero-content">
        <h1 class="hero-title">
          发现优质编程资源<br>
          <span class="gradient-text">与开发者共同成长</span>
        </h1>
        <p class="hero-desc">
          Code Hub 是一个面向开发者的综合性社区平台，汇聚优质开源项目、<br>
          技术文章和开发工具，助力开发者提升效率
        </p>
        <div class="hero-actions">
          <a-button type="primary" size="large" class="hero-btn" @click="$router.push('/resource')">
            <AppstoreOutlined /> 探索资源
          </a-button>
          <a-button size="large" class="hero-btn" @click="$router.push('/auth/register')">
            加入社区
          </a-button>
        </div>
      </div>
    </section>

    <!-- 功能卡片 -->
    <section class="features-section">
      <div class="section-title">
        <h2>核心功能</h2>
        <p>为开发者打造的全面工具集</p>
      </div>
      <a-row :gutter="[24, 24]">
        <a-col :xs="24" :sm="12" :md="8" v-for="feature in features" :key="feature.title">
          <div class="feature-card card" @click="$router.push(feature.path)">
            <div class="feature-icon" :style="{ background: feature.gradient }">
              <component :is="feature.icon" />
            </div>
            <h3>{{ feature.title }}</h3>
            <p>{{ feature.desc }}</p>
          </div>
        </a-col>
      </a-row>
    </section>

    <!-- 推荐资源 -->
    <section class="resources-section">
      <div class="section-header">
        <h2>精选资源</h2>
        <a @click="$router.push('/resource')">查看更多 <ArrowRightOutlined /></a>
      </div>
      <a-row :gutter="[24, 24]">
        <a-col :xs="24" :sm="12" :md="8" v-for="item in resources" :key="item.id">
          <div class="resource-card card" @click="$router.push(`/resource/${item.id}`)" style="cursor: pointer;">
            <div class="resource-header">
              <div class="resource-icon" :style="{ background: item.iconBg }">
                {{ item.icon }}
              </div>
              <div class="resource-info">
                <h4>{{ item.title }}</h4>
                <span class="resource-category">{{ item.category }}</span>
              </div>
            </div>
            <p class="resource-desc">{{ item.desc }}</p>
            <div class="resource-footer">
              <span class="resource-author">
                <UserOutlined /> {{ item.author }}
              </span>
              <span class="resource-stats">
                <StarOutlined /> {{ item.stars }}
              </span>
            </div>
          </div>
        </a-col>
      </a-row>
    </section>
  </div>
</template>

<script setup lang="ts">
import {
  AppstoreOutlined,
  BookOutlined,
  QuestionCircleOutlined,
  RobotOutlined,
  ArrowRightOutlined,
  UserOutlined,
  StarOutlined
} from '@ant-design/icons-vue'

const features = [
  {
    icon: AppstoreOutlined,
    title: '资源导航',
    desc: '发现和分享优质编程资源，包括开源项目、工具库和学习资料',
    path: '/resource',
    gradient: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)'
  },
  {
    icon: BookOutlined,
    title: '技术博客',
    desc: '发布和阅读技术文章，支持 Markdown 编辑器，代码高亮显示',
    path: '/blog',
    gradient: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)'
  },
  {
    icon: QuestionCircleOutlined,
    title: '问答社区',
    desc: '提出问题、回答问题，采纳最佳答案，帮助他人解决问题',
    path: '/qa',
    gradient: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)'
  },
  {
    icon: RobotOutlined,
    title: 'AI 助手',
    desc: '集成大模型 API，智能问答，代码片段生成和优化建议',
    path: '/ai',
    gradient: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)'
  }
]

const resources = [
  {
    id: 1,
    icon: '⚡',
    title: 'Vue3 Admin',
    category: '前端框架',
    desc: '基于 Vue3 + Vite + TypeScript 的后台管理系统模板',
    author: 'admin',
    stars: 1280,
    iconBg: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)'
  },
  {
    id: 2,
    icon: '🔧',
    title: 'Spring Boot Plus',
    category: '后端框架',
    desc: 'Spring Boot 增强版 starter，开箱即用的企业级解决方案',
    author: 'admin',
    stars: 2560,
    iconBg: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)'
  },
  {
    id: 3,
    icon: '📦',
    title: 'MyBatis-Plus',
    category: 'ORM框架',
    desc: 'MyBatis-Plus 是 MyBatis 的增强工具，简化 CRUD 操作',
    author: 'admin',
    stars: 3200,
    iconBg: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)'
  }
]
</script>

<style lang="scss" scoped>
.home-page {
  padding-bottom: 48px;
}

.hero-section {
  text-align: center;
  padding: 80px 0;
  background: radial-gradient(ellipse at top, rgba(102, 126, 234, 0.15) 0%, transparent 60%);

  .hero-content {
    max-width: 800px;
    margin: 0 auto;
  }

  .hero-title {
    font-size: 48px;
    font-weight: 700;
    line-height: 1.3;
    color: var(--text-white);
    margin-bottom: 24px;

    .gradient-text {
      background: var(--primary-gradient);
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
    }
  }

  .hero-desc {
    font-size: 18px;
    color: var(--text-muted);
    line-height: 1.8;
    margin-bottom: 40px;
  }

  .hero-actions {
    display: flex;
    gap: 16px;
    justify-content: center;

    .hero-btn {
      padding: 0 32px;
      height: 48px;
      font-size: 16px;
      border-radius: 8px;
      
      &:first-child {
        background: var(--primary-gradient);
        border: none;
      }
    }
  }
}

.features-section {
  padding: 60px 0;

  .section-title {
    text-align: center;
    margin-bottom: 48px;

    h2 {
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

  .feature-card {
    cursor: pointer;
    transition: all 0.3s ease;

    &:hover {
      transform: translateY(-8px);
    }

    .feature-icon {
      width: 56px;
      height: 56px;
      border-radius: 12px;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 28px;
      color: white;
      margin-bottom: 20px;
    }

    h3 {
      font-size: 20px;
      color: var(--text-white);
      margin-bottom: 12px;
    }

    p {
      color: var(--text-muted);
      line-height: 1.6;
    }
  }
}

.resources-section {
  padding: 60px 0;

  .section-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 32px;

    h2 {
      font-size: 28px;
      font-weight: 600;
      color: var(--text-white);
    }

    a {
      display: flex;
      align-items: center;
      gap: 4px;
    }
  }

  .resource-card {
    height: 100%;

    .resource-header {
      display: flex;
      gap: 16px;
      margin-bottom: 16px;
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
      flex-shrink: 0;
    }

    .resource-info {
      h4 {
        font-size: 18px;
        color: var(--text-white);
        margin-bottom: 4px;
      }

      .resource-category {
        font-size: 13px;
        color: var(--primary-color);
      }
    }

    .resource-desc {
      color: var(--text-muted);
      line-height: 1.6;
      margin-bottom: 16px;
    }

    .resource-footer {
      display: flex;
      justify-content: space-between;
      align-items: center;
      font-size: 13px;
      color: var(--text-muted);

      .resource-stats {
        display: flex;
        align-items: center;
        gap: 4px;
        color: var(--warning-color);
      }
    }
  }
}
</style>
