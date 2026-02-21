<template>
  <div class="register-container">
    <div class="register-left">
      <div class="register-banner">
        <div class="banner-content">
          <h1 class="banner-title">欢迎来到淘书馆</h1>
          <p class="banner-desc">开启您的阅读之旅</p>
        </div>
      </div>
    </div>
    
    <div class="register-right">
      <div class="register-form-wrapper">
        <div class="register-header">
          <h2 class="register-title">用户注册</h2>
          <p class="register-subtitle">创建您的账号，开始探索</p>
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
            <el-button type="primary" :loading="loading" @click="handleRegister" class="register-btn">立即注册</el-button>
          </el-form-item>
        </el-form>
        
        <div class="login-link">
          <span>已有账号？</span>
          <el-link type="primary" @click="goToLogin" class="login-btn">立即登录</el-link>
        </div>
        
        <div class="third-party-register">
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

<style scoped>
.register-container {
  height: 100vh;
  display: flex;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  position: relative;
  overflow: hidden;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
}

.register-left {
  flex: 1;
  display: flex;
  justify-content: center;
  align-items: center;
  position: relative;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  opacity: 0.9;
}

.register-banner {
  width: 100%;
  height: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
  background: rgba(0, 0, 0, 0.4);
  backdrop-filter: blur(5px);
}

.banner-content {
  text-align: center;
  color: #fff;
  padding: 40px;
}

.banner-title {
  font-size: 48px;
  font-weight: 700;
  margin-bottom: 20px;
  text-shadow: 0 2px 10px rgba(0, 0, 0, 0.3);
  animation: fadeInDown 1s ease-out;
}

.banner-desc {
  font-size: 20px;
  opacity: 0.9;
  text-shadow: 0 1px 5px rgba(0, 0, 0, 0.3);
  animation: fadeInUp 1s ease-out 0.3s both;
}

.register-right {
  flex: 1;
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 40px;
  background: #fff;
  position: relative;
}

.register-form-wrapper {
  width: 100%;
  max-width: 420px;
  padding: 50px 40px;
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.1);
  animation: fadeInRight 1s ease-out;
}

.register-header {
  margin-bottom: 40px;
  text-align: center;
}

.register-title {
  font-size: 28px;
  font-weight: 700;
  color: #333;
  margin-bottom: 10px;
}

.register-subtitle {
  font-size: 14px;
  color: #666;
  opacity: 0.8;
}

.form-item {
  margin-bottom: 25px;
}

.form-item .el-input {
  width: 100%;
  border-radius: 10px;
  border: 1px solid #e5e5e5;
  transition: all 0.3s ease;
}

.form-item .el-input:hover {
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
}

.form-item .el-input:focus-within {
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.15);
}

.form-item .el-input__inner {
  height: 50px;
  border-radius: 10px;
  padding: 0 20px;
  font-size: 15px;
  color: #333;
  border: none;
}

.form-item .el-input__prefix {
  color: #999;
  font-size: 16px;
}

.register-btn {
  width: 100%;
  height: 50px;
  font-size: 16px;
  font-weight: 600;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  border-radius: 10px;
  transition: all 0.3s ease;
  color: #fff;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.3);
}

.register-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(102, 126, 234, 0.4);
  background: linear-gradient(135deg, #764ba2 0%, #667eea 100%);
}

.register-btn:active {
  transform: translateY(0);
}

.login-link {
  text-align: center;
  margin: 30px 0;
  font-size: 14px;
  color: #666;
}

.login-btn {
  font-weight: 600;
  color: #667eea;
  margin-left: 8px;
}

.login-btn:hover {
  color: #764ba2;
}

.third-party-register {
  margin-top: 30px;
}

.third-party-divider {
  display: flex;
  align-items: center;
  margin-bottom: 25px;
}

.third-party-divider::before,
.third-party-divider::after {
  content: '';
  flex: 1;
  height: 1px;
  background: #f0f0f0;
}

.divider-text {
  padding: 0 20px;
  font-size: 13px;
  color: #999;
  font-weight: 500;
}

.third-party-icons {
  display: flex;
  justify-content: center;
  gap: 20px;
}

.social-btn {
  width: 48px;
  height: 48px;
  font-size: 22px;
  border: 1px solid #e5e5e5;
  background: #fff;
  color: #666;
  transition: all 0.3s ease;
  border-radius: 50%;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.social-btn:hover {
  color: #667eea;
  border-color: #667eea;
  transform: translateY(-3px);
  box-shadow: 0 6px 15px rgba(102, 126, 234, 0.3);
}

.copyright {
  text-align: center;
  font-size: 12px;
  color: #999;
  margin-top: 40px;
  opacity: 0.8;
}

@keyframes fadeInDown {
  from {
    opacity: 0;
    transform: translateY(-30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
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

@media (max-width: 992px) {
  .register-container {
    flex-direction: column;
  }
  
  .register-left {
    flex: none;
    width: 100%;
    height: 40vh;
    min-height: 300px;
  }
  
  .register-right {
    flex: none;
    width: 100%;
    height: auto;
    padding: 40px 20px;
  }
  
  .register-form-wrapper {
    max-width: 100%;
    padding: 40px 30px;
  }
  
  .banner-title {
    font-size: 36px;
  }
  
  .banner-desc {
    font-size: 18px;
  }
}

@media (max-width: 576px) {
  .register-left {
    height: 35vh;
    min-height: 250px;
  }
  
  .register-right {
    padding: 30px 15px;
  }
  
  .register-form-wrapper {
    padding: 30px 20px;
    box-shadow: none;
  }
  
  .register-title {
    font-size: 24px;
  }
  
  .form-item {
    margin-bottom: 20px;
  }
  
  .form-item .el-input__inner {
    height: 46px;
    font-size: 14px;
  }
  
  .register-btn {
    height: 46px;
    font-size: 15px;
  }
  
  .login-link {
    margin: 25px 0;
  }
  
  .third-party-register {
    margin-top: 25px;
  }
  
  .copyright {
    margin-top: 30px;
  }
}
</style>
