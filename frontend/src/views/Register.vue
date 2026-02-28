<template>
  <div class="auth-container">
    <div class="auth-left">
      <div class="auth-banner">
        <div class="banner-content">
          <h1 class="banner-title">欢迎来到淘书馆</h1>
          <p class="banner-desc">开启您的阅读之旅</p>
        </div>
      </div>
    </div>
    
    <div class="auth-right">
      <div class="auth-form-wrapper">
        <div class="auth-header">
          <h2 class="auth-title">用户注册</h2>
          <p class="auth-subtitle">创建您的账号，开始探索</p>
        </div>
        
        <el-form :model="form" :rules="rules" ref="formRef" label-width="0">
          <el-form-item prop="username" class="form-item">
            <el-input v-model="form.username" placeholder="请输入用户名（3-20个字符）" :prefix-icon="User" />
          </el-form-item>
          <el-form-item prop="phone" class="form-item">
            <el-input v-model="form.phone" placeholder="请输入手机号" :prefix-icon="Phone" />
          </el-form-item>
          <el-form-item prop="email" class="form-item">
            <el-input v-model="form.email" placeholder="请输入邮箱" :prefix-icon="Message" />
          </el-form-item>
          <el-form-item prop="password" class="form-item">
            <el-input v-model="form.password" type="password" placeholder="请输入密码（6-20个字符）" show-password :prefix-icon="Lock" />
          </el-form-item>
          <el-form-item prop="confirmPassword" class="form-item">
            <el-input v-model="form.confirmPassword" type="password" placeholder="请再次输入密码" show-password :prefix-icon="Lock" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="loading" @click="handleRegister" class="auth-btn">立即注册</el-button>
          </el-form-item>
        </el-form>
        
        <div class="auth-switch-link">
          <span>已有账号？</span>
          <el-link type="primary" @click="goToLogin" class="auth-switch-btn">立即登录</el-link>
        </div>
        
        <div class="third-party-auth">
          <div class="third-party-divider">
            <span class="divider-text">其他注册方式</span>
          </div>
          <div class="third-party-icons">
            <el-button circle @click="handleSocialRegister('qq')" class="social-btn">
              <el-icon><Message /></el-icon>
            </el-button>
            <el-button circle @click="handleSocialRegister('wechat')" class="social-btn">
              <el-icon><ChatDotRound /></el-icon>
            </el-button>
            <el-button circle @click="handleSocialRegister('weibo')" class="social-btn">
              <el-icon><Reading /></el-icon>
            </el-button>
          </div>
        </div>
        
        <div class="copyright">
          <p>© 2024 淘书馆 All Rights Reserved</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import request from '../utils/request'
import { ElMessage } from 'element-plus'
import { User, Lock, Message, ChatDotRound, Reading, Phone } from '@element-plus/icons-vue'

const router = useRouter()
const formRef = ref()
const loading = ref(false)

const form = reactive({
  username: '',
  phone: '',
  email: '',
  password: '',
  confirmPassword: ''
})

const validateUsername = (rule: any, value: string, callback: Function) => {
  if (!value) {
    callback(new Error('请输入用户名'))
  } else if (value.length < 3 || value.length > 20) {
    callback(new Error('用户名长度需为3-20个字符'))
  } else if (!/^[a-zA-Z0-9_]+$/.test(value)) {
    callback(new Error('用户名只能包含字母、数字、下划线'))
  } else {
    callback()
  }
}

const validatePhone = (rule: any, value: string, callback: Function) => {
  if (!value) {
    callback(new Error('请输入手机号'))
  } else if (!/^1[3-9]\d{9}$/.test(value)) {
    callback(new Error('请输入正确的手机号'))
  } else {
    callback()
  }
}

const validateEmail = (rule: any, value: string, callback: Function) => {
  if (!value) {
    callback(new Error('请输入邮箱'))
  } else if (!/^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/.test(value)) {
    callback(new Error('请输入正确的邮箱格式'))
  } else {
    callback()
  }
}

const validateConfirmPassword = (rule: any, value: string, callback: Function) => {
  if (!value) {
    callback(new Error('请确认密码'))
  } else if (value !== form.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const rules = {
  username: [
    { required: true, validator: validateUsername, trigger: 'blur' }
  ],
  phone: [
    { required: true, validator: validatePhone, trigger: 'blur' }
  ],
  email: [
    { required: true, validator: validateEmail, trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度需为6-20个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

const handleRegister = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid: boolean) => {
    if (valid) {
      loading.value = true
      try {
        await request.post('/auth/register', {
          username: form.username,
          password: form.password,
          phone: form.phone,
          email: form.email
        })
        ElMessage.success('注册成功，请登录')
        router.push('/login')
      } catch (error) {
      } finally {
        loading.value = false
      }
    }
  })
}

const goToLogin = () => {
  router.push('/login')
}

const handleSocialRegister = (platform: string) => {
  ElMessage.info(`${platform}注册功能开发中，敬请期待`)
}
</script>

<style scoped lang="scss">
@import '../components/common/styles/auth.scss';
</style>
