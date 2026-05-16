<template>
  <div class="register-page">
    <div class="register-card">
      <div class="register-header">
        <h2>会员注册</h2>
        <p>注册成为YD Stadium会员，开启跳绳之旅</p>
      </div>

      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px" class="register-form">
        <el-form-item label="姓名" prop="name">
          <el-input v-model="form.name" placeholder="请输入姓名" />
        </el-form-item>

        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入手机号" />
        </el-form-item>

        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" show-password />
        </el-form-item>

        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="form.confirmPassword" type="password" placeholder="请再次输入密码" show-password />
        </el-form-item>

        <el-form-item label="性别" prop="gender">
          <el-radio-group v-model="form.gender">
            <el-radio :label="1">男</el-radio>
            <el-radio :label="2">女</el-radio>
            <el-radio :label="0">未设置</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" size="large" class="reg-btn" :loading="submitting" @click="handleRegister">
            注册
          </el-button>
        </el-form-item>
      </el-form>

      <div class="register-footer">
        已有账号？<router-link to="/login">立即登录</router-link>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { memberApi } from '@/api'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'

const router = useRouter()
const formRef = ref<FormInstance>()
const submitting = ref(false)

const form = reactive({
  name: '',
  phone: '',
  password: '',
  confirmPassword: '',
  gender: 0
})

const validateConfirm = (_rule: any, value: string, callback: (err?: Error) => void) => {
  if (value !== form.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const rules: FormRules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码至少6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    { validator: validateConfirm, trigger: 'blur' }
  ]
}

const handleRegister = async () => {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch { return }

  submitting.value = true
  try {
    const res: any = await memberApi.add({
      name: form.name,
      phone: form.phone,
      password: form.password,
      gender: form.gender
    })

    if ((res && res.code === 200) || res || res?.id) {
      ElMessage.success('注册成功！请登录')
      router.push('/login')
    } else {
      const msg = typeof res === 'string' ? res : (res?.message || res?.msg || '注册失败')
      ElMessage.warning(msg)
    }
  } catch (err: any) {
    const msg = err?.response?.data?.message || err?.response?.data?.msg || '注册失败，请稍后重试'
    ElMessage.error(msg)
  } finally {
    submitting.value = false
  }
}
</script>

<style lang="scss" scoped>
@use '@/styles/variables' as *;

.register-page {
  min-height: calc(100vh - 68px);
  background: linear-gradient(135deg, #f5f7fa 0%, #e8eef5 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px 24px;
}

.register-card {
  width: 100%;
  max-width: 440px;
  background: $bg-secondary;
  border-radius: $radius-lg;
  padding: 40px;
  box-shadow: $shadow;
}

.register-header {
  text-align: center;
  margin-bottom: 32px;

  h2 {
    font-size: 24px;
    font-weight: 700;
    color: $text-primary;
    margin-bottom: 8px;
  }

  p {
    font-size: 14px;
    color: $text-muted;
  }
}

.reg-btn {
  width: 100%;
  padding: 12px;
  font-size: 16px;
  border-radius: $radius;
  height: auto;
}

.register-footer {
  text-align: center;
  margin-top: 20px;
  font-size: 14px;
  color: $text-muted;

  a {
    color: $accent;
    text-decoration: none;
    font-weight: 500;
    &:hover { text-decoration: underline; }
  }
}
</style>
