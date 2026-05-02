<template>
  <div class="not-found-page">
    <div class="content">
      <div class="error-code">404</div>
      <h1>页面不存在</h1>
      <p>抱歉，您访问的页面不存在或已被删除</p>
      <div class="actions">
        <a-button type="primary" size="large" @click="$router.push('/')">
          返回首页
        </a-button>
        <a-button size="large" @click="$router.back()">
          返回上页
        </a-button>
      </div>
    </div>
  </div>
</template>

<style lang="scss" scoped>
.not-found-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--bg-dark);

  .content {
    text-align: center;

    .error-code {
      font-size: 160px;
      font-weight: 700;
      background: var(--primary-gradient);
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
      line-height: 1;
      margin-bottom: 24px;
    }

    h1 {
      font-size: 32px;
      color: var(--text-white);
      margin-bottom: 12px;
    }

    p {
      color: var(--text-muted);
      margin-bottom: 32px;
    }

    .actions {
      display: flex;
      gap: 16px;
      justify-content: center;

      .ant-btn-primary {
        background: var(--primary-gradient);
        border: none;
      }
    }
  }
}
</style>
