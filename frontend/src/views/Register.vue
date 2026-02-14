<template>
  <div class="register-container">
    <div class="register-content">
      <div class="register-brand">
        <div class="brand-icon">📚</div>
        <h1 class="brand-title">淘书馆</h1>
        <p class="brand-subtitle">发现知识的海洋</p>
      </div>
      <el-card class="register-card">
        <template #header>
          <h2 class="register-title">用户注册</h2>
        </template>
        <el-form :model="form" :rules="rules" ref="formRef" label-width="0" size="large">
          <el-form-item prop="username" class="input-item">
            <div class="input-wrapper">
              <el-icon class="input-icon"><User /></el-icon>
              <el-input v-model="form.username" placeholder="3-20个字符，支持字母、数字、下划线" :prefix-icon="User" />
            </div>
          </el-form-item>
          <el-form-item prop="phone" class="input-item">
            <div class="input-wrapper">
              <el-icon class="input-icon"><Message /></el-icon>
              <el-input v-model="form.phone" placeholder="请输入手机号" :prefix-icon="Message" />
            </div>
          </el-form-item>
          <el-form-item prop="email" class="input-item">
            <div class="input-wrapper">
              <el-icon class="input-icon"><Message /></el-icon>
              <el-input v-model="form.email" placeholder="请输入邮箱" :prefix-icon="Message" />
            </div>
          </el-form-item>
          <el-form-item prop="password" class="input-item">
            <div class="input-wrapper">
              <el-icon class="input-icon"><Lock /></el-icon>
              <el-input v-model="form.password" type="password" placeholder="6-20个字符" show-password :prefix-icon="Lock" />
            </div>
          </el-form-item>
          <el-form-item prop="confirmPassword" class="input-item">
            <div class="input-wrapper">
              <el-icon class="input-icon"><Lock /></el-icon>
              <el-input v-model="form.confirmPassword" type="password" placeholder="请再次输入密码" show-password :prefix-icon="Lock" />
            </div>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="loading" @click="handleRegister" class="register-btn">立即注册</el-button>
          </el-form-item>
          <div class="divider">
            <span>其他注册方式</span>
          </div>
          <div class="social-login">
            <el-button circle @click="handleSocialRegister('wechat')" class="social-btn wechat">
              <el-icon><ChatDotRound /></el-icon>
            </el-button>
            <el-button circle @click="handleSocialRegister('qq')" class="social-btn qq">
              <el-icon><Message /></el-icon>
            </el-button>
            <el-button circle @click="handleSocialRegister('weibo')" class="social-btn weibo">
              <el-icon><Reading /></el-icon>
            </el-button>
          </div>
        </el-form>
        <div class="login-link">
          已有账号？<el-link type="primary" @click="goToLogin">立即登录</el-link>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import request from '../utils/request'
import { ElMessage } from 'element-plus'
import { User, Lock, Message, ChatDotRound, Reading } from '@element-plus/icons-vue'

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

<style scoped>
.register-container {
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #FF7A2F 0%, #FFB84D 100%);
  position: relative;
  overflow: hidden;
}

.register-container::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: url('data:image/svg+xml,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1440 320"><path fill="%23ffffff" fill-opacity="0.1" d="M0,96L48,112C96,128,192,160,288,160C384,160,480,128,576,122.7C672,117,768,139,864,138.7C960,139,1056,117,1152,96C1248,75,1344,53,1392,42.7L1440,32L1440,320L1392,320C1344,320,1248,320,1152,320C1056,320,960,320,864,320C768,320,672,320,576,320C480,320,384,320,288,320C192,320,96,320,48,320L0,320Z"></path></svg>') no-repeat bottom;
  background-size: cover;
}

.register-content {
  display: flex;
  align-items: center;
  gap: 80px;
  position: relative;
  z-index: 1;
  max-width: 900px;
  width: 100%;
  padding: 0 40px;
}

.register-brand {
  flex: 1;
  text-align: center;
  color: #fff;
  animation: fadeInLeft 0.8s ease-out;
}

.brand-icon {
  font-size: 80px;
  margin-bottom: 20px;
  animation: bounce 2s ease-in-out infinite;
}

.brand-title {
  font-size: 42px;
  font-weight: 700;
  margin: 0 0 10px 0;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
}

.brand-subtitle {
  font-size: 18px;
  opacity: 0.9;
  margin: 0;
}

.register-card {
  width: 480px;
  border-radius: 20px;
  box-shadow: 0 25px 50px rgba(0, 0, 0, 0.15);
  backdrop-filter: blur(15px);
  background: rgba(255, 255, 255, 0.95);
  border: 1px solid rgba(255, 255, 255, 0.3);
  transition: all 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  animation: fadeInRight 0.8s ease-out;
}

.register-card:hover {
  transform: translateY(-8px) scale(1.02);
  box-shadow: 0 30px 60px rgba(0, 0, 0, 0.2);
}

.register-card :deep(.el-card__header) {
  background: linear-gradient(135deg, #FF7A2F 0%, #FFB84D 100%);
  border-radius: 20px 20px 0 0;
  border: none;
  padding: 35px 30px;
}

.register-title {
  text-align: center;
  margin: 0;
  color: #fff;
  font-size: 24px;
  font-weight: 600;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
}

.register-card :deep(.el-card__body) {
  padding: 45px 30px;
}

.input-item {
  margin-bottom: 20px;
}

.input-wrapper {
  position: relative;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
}

.input-wrapper:hover {
  box-shadow: 0 4px 12px rgba(255, 122, 47, 0.2);
}

.register-card :deep(.el-input__wrapper) {
  border-radius: 12px;
  border: none;
  box-shadow: none;
  background: rgba(255, 255, 255, 0.8);
}

.register-card :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 3px rgba(255, 122, 47, 0.2);
  background: #fff;
}

.input-icon {
  position: absolute;
  left: 15px;
  top: 50%;
  transform: translateY(-50%);
  color: #FF7A2F;
  z-index: 1;
}

.register-card :deep(.el-input__prefix-inner) {
  margin-right: 8px;
}

.register-card :deep(.el-input__prefix-inner .el-icon) {
  color: #FF7A2F;
}

.register-btn {
  width: 100%;
  height: 50px;
  border-radius: 12px;
  background: linear-gradient(135deg, #FF7A2F 0%, #FFB84D 100%);
  border: none;
  font-size: 18px;
  font-weight: 600;
  transition: all 0.4s ease;
  box-shadow: 0 6px 20px rgba(255, 122, 47, 0.4);
  color: #fff;
}

.register-btn:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 25px rgba(255, 122, 47, 0.5);
  background: linear-gradient(135deg, #FF6A1F 0%, #FFA83D 100%);
}

.register-btn:active {
  transform: translateY(0);
  box-shadow: 0 4px 15px rgba(255, 122, 47, 0.3);
}

.register-btn:loading {
  animation: pulse 1.5s ease-in-out infinite;
}

.divider {
  position: relative;
  text-align: center;
  margin: 30px 0;
  color: #999;
  font-size: 14px;
}

.divider::before,
.divider::after {
  content: '';
  position: absolute;
  top: 50%;
  width: 40%;
  height: 1px;
  background: linear-gradient(to right, transparent, #e0e0e0, transparent);
}

.divider::before {
  left: 0;
}

.divider::after {
  right: 0;
}

.social-login {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-top: 20px;
}

.social-btn {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  transition: all 0.3s ease;
  font-size: 20px;
}

.social-btn:hover {
  transform: translateY(-3px) scale(1.1);
}

.social-btn.wechat {
  background: #07C160;
  border-color: #07C160;
  color: #fff;
}

.social-btn.qq {
  background: #12B7F5;
  border-color: #12B7F5;
  color: #fff;
}

.social-btn.weibo {
  background: #E6162D;
  border-color: #E6162D;
  color: #fff;
}

.login-link {
  text-align: center;
  margin-top: 30px;
  color: #666;
  font-size: 14px;
}

.register-card :deep(.el-link) {
  color: #FF7A2F;
}

.register-card :deep(.el-link:hover) {
  color: #FF6A1F;
}

/* 动画效果 */
@keyframes fadeInLeft {
  from {
    opacity: 0;
    transform: translateX(-50px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

@keyframes fadeInRight {
  from {
    opacity: 0;
    transform: translateX(50px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

@keyframes bounce {
  0%, 20%, 50%, 80%, 100% {
    transform: translateY(0);
  }
  40% {
    transform: translateY(-10px);
  }
  60% {
    transform: translateY(-5px);
  }
}

@keyframes pulse {
  0% {
    opacity: 1;
  }
  50% {
    opacity: 0.7;
  }
  100% {
    opacity: 1;
  }
}

/* 响应式设计 */
@media (max-width: 768px) {
  .register-content {
    flex-direction: column;
    gap: 40px;
    padding: 0 20px;
  }
  
  .register-brand {
    animation: fadeInUp 0.8s ease-out;
  }
  
  .register-card {
    width: 100%;
    max-width: 400px;
    animation: fadeInUp 0.8s ease-out 0.2s both;
  }
  
  .brand-title {
    font-size: 32px;
  }
  
  .brand-icon {
    font-size: 60px;
  }
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
</style>
