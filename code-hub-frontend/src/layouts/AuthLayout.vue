<template>
  <div class="auth-layout">
    <div class="auth-container">
      <!-- 左侧品牌区 -->
      <div class="auth-brand">
        <div class="brand-content">
          <div class="brand-logo">
            <span class="logo-icon">⚡</span>
            <span class="logo-text">Code Hub</span>
          </div>
          <h1 class="brand-title">欢迎来到开发者社区</h1>
          <p class="brand-desc">
            发现优质编程资源<br>
            分享技术心得<br>
            与开发者共同成长
          </p>
          <div class="brand-features">
            <div class="feature-item">
              <AppstoreOutlined class="feature-icon" />
              <span>资源导航</span>
            </div>
            <div class="feature-item">
              <BookOutlined class="feature-icon" />
              <span>技术博客</span>
            </div>
            <div class="feature-item">
              <RobotOutlined class="feature-icon" />
              <span>AI 助手</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧表单区 -->
      <div class="auth-form-wrapper">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { AppstoreOutlined, BookOutlined, RobotOutlined } from '@ant-design/icons-vue'
</script>

<style lang="scss" scoped>
.auth-layout {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--bg-dark);
}

.auth-container {
  display: flex;
  width: 100%;
  max-width: 1000px;
  min-height: 600px;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
}

.auth-brand {
  flex: 1;
  background: var(--primary-gradient);
  padding: 48px;
  display: flex;
  align-items: center;
  justify-content: center;

  .brand-content {
    color: white;
  }

  .brand-logo {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 48px;

    .logo-icon {
      font-size: 48px;
    }

    .logo-text {
      font-size: 36px;
      font-weight: 700;
    }
  }

  .brand-title {
    font-size: 28px;
    font-weight: 600;
    margin-bottom: 16px;
  }

  .brand-desc {
    font-size: 16px;
    line-height: 1.8;
    opacity: 0.9;
    margin-bottom: 48px;
  }

  .brand-features {
    display: flex;
    gap: 32px;

    .feature-item {
      display: flex;
      flex-direction: column;
      align-items: center;
      gap: 8px;

      .feature-icon {
        font-size: 32px;
      }

      span {
        font-size: 14px;
      }
    }
  }
}

.auth-form-wrapper {
  flex: 1;
  background: var(--bg-card);
  padding: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

@media (max-width: 768px) {
  .auth-container {
    flex-direction: column;
    max-width: 100%;
    min-height: 100vh;
    border-radius: 0;
  }

  .auth-brand {
    padding: 32px;

    .brand-logo {
      margin-bottom: 24px;
    }

    .brand-title {
      font-size: 22px;
    }

    .brand-desc {
      font-size: 14px;
    }
  }

  .auth-form-wrapper {
    padding: 32px;
  }
}
</style>
