<template>
  <div class="login-form">
    <h2 class="form-title">登录账号</h2>
    <p class="form-subtitle">欢迎回来，开始探索 Code Hub</p>

    <a-form
      ref="formRef"
      :model="formState"
      :rules="rules"
      @finish="onSubmit"
      layout="vertical"
    >
      <a-form-item name="username" label="用户名">
        <a-input
          v-model:value="formState.username"
          placeholder="请输入用户名或邮箱"
          size="large"
        >
          <template #prefix>
            <UserOutlined />
          </template>
        </a-input>
      </a-form-item>

      <a-form-item name="password" label="密码">
        <a-input-password
          v-model:value="formState.password"
          placeholder="请输入密码"
          size="large"
        >
          <template #prefix>
            <LockOutlined />
          </template>
        </a-input-password>
      </a-form-item>

      <a-form-item>
        <div class="form-options">
          <a-checkbox v-model:checked="formState.remember">记住我</a-checkbox>
          <a href="#">忘记密码？</a>
        </div>
      </a-form-item>

      <a-form-item>
        <a-button
          type="primary"
          html-type="submit"
          size="large"
          block
          :loading="loading"
          class="submit-btn"
        >
          登录
        </a-button>
      </a-form-item>
    </a-form>

    <div class="form-footer">
      还没有账号？<a @click="$router.push('/auth/register')">立即注册</a>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { message } from 'ant-design-vue'
import { useUserStore } from '@/stores'
import { UserOutlined, LockOutlined } from '@ant-design/icons-vue'
import { login } from '@/api/auth'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const formRef = ref()
const loading = ref(false)

const formState = reactive({
  username: '',
  password: '',
  remember: false
})

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度为 3-20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码至少 6 个字符', trigger: 'blur' }
  ]
}

const onSubmit = async () => {
  try {
    await formRef.value.validate()
  } catch {
    return
  }

  loading.value = true
  try {
    const res = await login({
      username: formState.username,
      password: formState.password
    })

    if (res.code === 200) {
      const token = res.data?.token
      const userInfo = res.data?.userInfo || {
        id: res.data?.id,
        username: formState.username,
        role: res.data?.role || 'user'
      }

      // 存储 token 到 localStorage
      if (token) {
        localStorage.setItem('token', token)
      }
      userStore.setToken(token)
      userStore.setUserInfo(userInfo)
      localStorage.setItem('userInfo', JSON.stringify(userInfo))

      message.success('登录成功')

      const redirect = (route.query.redirect as string) || '/home'
      router.push(redirect)
    } else {
      message.error(res.message || '登录失败')
    }
  } catch (error: any) {
    message.error(error.response?.data?.message || '登录失败，请检查用户名和密码')
  } finally {
    loading.value = false
  }
}
</script>

<style lang="scss" scoped>
.login-form {
  width: 100%;
  max-width: 360px;
}

.form-title {
  font-size: 28px;
  font-weight: 600;
  color: var(--text-white);
  margin-bottom: 8px;
}

.form-subtitle {
  color: var(--text-muted);
  margin-bottom: 32px;
}

.form-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.submit-btn {
  background: var(--primary-gradient);
  border: none;
  height: 48px;
  font-size: 16px;
  
  &:hover {
    opacity: 0.9;
    transform: translateY(-1px);
  }
}

.form-footer {
  text-align: center;
  margin-top: 24px;
  color: var(--text-muted);
  
  a {
    color: var(--primary-color);
    font-weight: 500;
    cursor: pointer;
    
    &:hover {
      text-decoration: underline;
    }
  }
}
</style>
