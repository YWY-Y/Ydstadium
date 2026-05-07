<template>
  <div class="login-page">
    <div class="login-bg">
      <svg class="rope-deco rope-1" viewBox="0 0 200 40" fill="none">
        <path d="M0 20 Q25 5 50 20 Q75 35 100 20 Q125 5 150 20 Q175 35 200 20" stroke="rgba(58,143,212,0.1)" stroke-width="3" fill="none"/>
      </svg>
      <svg class="rope-deco rope-2" viewBox="0 0 200 40" fill="none">
        <path d="M0 20 Q25 35 50 20 Q75 5 100 20 Q125 35 150 20 Q175 5 200 20" stroke="rgba(58,143,212,0.07)" stroke-width="2" fill="none"/>
      </svg>
      <svg class="rope-deco rope-3" viewBox="0 0 200 40" fill="none">
        <path d="M0 20 Q50 0 100 20 Q150 40 200 20" stroke="rgba(58,143,212,0.05)" stroke-width="4" fill="none"/>
      </svg>
    </div>

    <div class="login-card">
      <div class="login-header">
        <svg class="logo-icon" viewBox="0 0 40 40" fill="none">
          <circle cx="20" cy="12" r="4" fill="#3a8fd4"/>
          <path d="M12 16 C12 16 14 28 20 28 C26 28 28 16 28 16" stroke="#3a8fd4" stroke-width="2" fill="none" stroke-linecap="round"/>
          <line x1="10" y1="16" x2="10" y2="34" stroke="#3a8fd4" stroke-width="2" stroke-linecap="round"/>
          <line x1="30" y1="16" x2="30" y2="34" stroke="#3a8fd4" stroke-width="2" stroke-linecap="round"/>
          <path d="M10 16 C10 16 20 22 30 16" stroke="#3a8fd4" stroke-width="2" fill="none" stroke-linecap="round"/>
        </svg>
        <h1 class="login-title">YD Stadium</h1>
        <p class="login-subtitle">运动场馆管理系统</p>
      </div>

      <el-form :model="loginForm" class="login-form" @keyup.enter="handleLogin">
        <el-form-item>
          <el-input v-model="loginForm.phone" placeholder="请输入手机号" size="large" :prefix-icon="Iphone" />
        </el-form-item>
        <el-form-item>
          <el-input v-model="loginForm.password" type="password" placeholder="请输入密码" size="large" :prefix-icon="Lock" show-password />
        </el-form-item>
        <el-form-item>
          <el-radio-group v-model="loginForm.role" size="large" class="role-select">
            <el-radio-button label="admin">管理员</el-radio-button>
            <el-radio-button label="user">普通用户</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" size="large" class="login-btn" @click="handleLogin" :loading="loading">登 录</el-button>
        </el-form-item>
      </el-form>

      <div class="login-footer">
        <span>管理员: 13800138000 / admin123 | 普通用户: 13800138001 / 123456</span>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { memberApi } from '@/api'
import { ElMessage } from 'element-plus'
import { Iphone, Lock } from '@element-plus/icons-vue'
import { useAppStore } from '@/stores'

const router = useRouter()
const store = useAppStore()
const loading = ref(false)

const loginForm = reactive({
  phone: '',
  password: '',
  role: 'admin'
})

const handleLogin = async () => {
  if (!loginForm.phone) { ElMessage.warning('请输入手机号'); return }
  loading.value = true
  try {
    const res: any = await memberApi.login(loginForm)
    const data = res.data
    store.setToken(data.token)
    store.setUserInfo(data.userInfo)
    store.setRole(data.role)
    ElMessage.success('登录成功')
    router.push('/dashboard')
  } catch (e: any) {
    console.error(e)
  } finally {
    loading.value = false
  }
}
</script>

<style lang="scss" scoped>
.login-page {
  width: 100vw;
  height: 100vh;
  background: linear-gradient(135deg, #d6e8f7 0%, #eef2f7 40%, #e3f0fc 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
}

.login-bg {
  position: absolute;
  inset: 0;
  pointer-events: none;
}

.rope-deco {
  position: absolute;
  width: 600px;
  opacity: 0.3;

  &.rope-1 { top: 10%; left: -5%; }
  &.rope-2 { bottom: 15%; right: -5%; }
  &.rope-3 { top: 50%; left: 30%; transform: translateY(-50%); }
}

.login-card {
  width: 420px;
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(58, 143, 212, 0.15);
  border-radius: 16px;
  padding: 48px 40px 32px;
  position: relative;
  z-index: 1;
  box-shadow: 0 8px 32px rgba(58, 143, 212, 0.1);
}

.login-header {
  text-align: center;
  margin-bottom: 36px;
}

.logo-icon {
  width: 48px;
  height: 48px;
  margin-bottom: 16px;
}

.login-title {
  font-size: 28px;
  font-weight: 700;
  color: #1a2a3a;
  letter-spacing: 4px;
  margin: 0 0 8px;
  text-transform: uppercase;
}

.login-subtitle {
  font-size: 14px;
  color: #5a6a7a;
  letter-spacing: 2px;
  margin: 0;
}

.login-form {
  :deep(.el-input__wrapper) {
    background: rgba(255, 255, 255, 0.8);
    border: 1px solid #d8e0e8;
    box-shadow: none;
    &:hover { border-color: #3a8fd4; }
    &.is-focus { border-color: #3a8fd4; box-shadow: 0 0 0 2px rgba(58,143,212,0.15); }
  }
  :deep(.el-input__inner) {
    color: #1a2a3a;
    &::placeholder { color: #9aa8b8; }
  }
  :deep(.el-input__prefix .el-icon) { color: #5a6a7a; }
}

.role-select {
  width: 100%;
  display: flex;
  justify-content: center;
  :deep(.el-radio-button) {
    flex: 1;
  }
  :deep(.el-radio-button__inner) {
    background: rgba(255, 255, 255, 0.6);
    border-color: #d8e0e8;
    color: #5a6a7a;
    width: 100%;
    text-align: center;
  }
  :deep(.el-radio-button__original-radio:checked + .el-radio-button__inner) {
    background: #3a8fd4;
    border-color: #3a8fd4;
    color: #fff;
  }
}

.login-btn {
  width: 100%;
  background: #3a8fd4;
  border-color: #3a8fd4;
  color: #fff;
  font-weight: 600;
  letter-spacing: 4px;
  font-size: 16px;
  &:hover { background: #2d7bc0; border-color: #2d7bc0; }
}

.login-footer {
  text-align: center;
  margin-top: 20px;
  span {
    font-size: 12px;
    color: #9aa8b8;
  }
}
</style>
