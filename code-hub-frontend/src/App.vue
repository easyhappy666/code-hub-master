<template>
  <a-config-provider :theme="{
    token: {
      colorPrimary: '#667eea',
      borderRadius: 6,
      fontFamily: 'Source Han Sans SC, Noto Sans SC, -apple-system, sans-serif',
    },
  }">
    <router-view />
  </a-config-provider>
</template>

<script setup lang="ts">
import { onMounted } from 'vue'

// 应用初始化
onMounted(() => {
  console.log('%c Code Hub Frontend ', 'background: #667eea; color: white; padding: 4px 8px; border-radius: 4px;')
})
</script>

<style>
#app {
  min-height: 100vh;
  background: #1a1a2e;
}
</style>
