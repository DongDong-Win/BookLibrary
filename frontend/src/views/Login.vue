<template>
  <div class="login-container">
    <!-- 左侧图片区域 -->
    <div class="login-left">
      <div class="login-banner">
        <div class="banner-content">
          <h1 class="banner-title">欢迎来到淘书馆</h1>
          <p class="banner-desc">探索知识的海洋，开启阅读之旅</p>
        </div>
      </div>
    </div>
    
    <!-- 右侧登录表单区域 -->
    <div class="login-right">
      <div class="login-form-wrapper">
        <div class="login-header">
          <h2 class="login-title">用户登录</h2>
          <p class="login-subtitle">请输入您的账号信息登录</p>
        </div>
        
        <!-- 登录方式标签页 -->
        <div class="login-tabs">
          <div class="tab-item" :class="{ active: loginType === 'account' }" @click="loginType = 'account'">
            <span class="tab-icon"><el-icon><User /></el-icon></span>
            <span class="tab-text">账号登录</span>
          </div>
          <div class="tab-item" :class="{ active: loginType === 'sms' }" @click="loginType = 'sms'">
            <span class="tab-icon"><el-icon><Message /></el-icon></span>
            <span class="tab-text">短信登录</span>
          </div>
        </div>
        
        <!-- 账号登录表单 -->
        <el-form v-if="loginType === 'account'" :model="accountForm" :rules="accountRules" ref="accountFormRef" label-width="0">
          <el-form-item prop="username" class="form-item">
            <el-input v-model="accountForm.username" placeholder="请输入您的账号" :prefix-icon="User" />
          </el-form-item>
          <el-form-item prop="password" class="form-item">
            <el-input v-model="accountForm.password" type="password" placeholder="请输入您的密码" show-password :prefix-icon="Lock" />
          </el-form-item>
          <div class="form-options">
            <el-checkbox v-model="accountForm.remember" class="remember-checkbox">记住密码</el-checkbox>
            <el-link type="primary" @click="handleForgotPassword" class="forgot-link">忘记密码？</el-link>
          </div>
          <el-form-item>
            <el-button type="primary" :loading="loading" @click="handleAccountLogin" class="login-btn">登录</el-button>
          </el-form-item>
        </el-form>
        
        <!-- 短信登录表单 -->
        <el-form v-else :model="smsForm" :rules="smsRules" ref="smsFormRef" label-width="0">
          <el-form-item prop="phone" class="form-item">
            <el-input v-model="smsForm.phone" placeholder="请输入您的手机号" :prefix-icon="Phone" />
          </el-form-item>
          <el-form-item prop="code" class="form-item">
            <div class="code-input-container">
              <el-input v-model="smsForm.code" placeholder="请输入验证码" :prefix-icon="Message" />
              <el-button type="primary" :disabled="countdown > 0" @click="sendCode" class="code-btn">
                {{ countdown > 0 ? `${countdown}s后重发` : '发送验证码' }}
              </el-button>
            </div>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="loading" @click="handleSmsLogin" class="login-btn">登录</el-button>
          </el-form-item>
        </el-form>
        
        <!-- 注册链接 -->
        <div class="register-link">
          <span>还没有账号？</span>
          <el-link type="primary" @click="goToRegister" class="register-btn">立即注册</el-link>
        </div>
        
        <!-- 第三方登录 -->
        <div class="third-party-login">
          <div class="third-party-divider">
            <span class="divider-text">其他登录方式</span>
          </div>
          <div class="third-party-icons">
            <el-button circle @click="handleSocialLogin('qq')" class="social-btn">
              <el-icon><Message /></el-icon>
            </el-button>
            <el-button circle @click="handleSocialLogin('wechat')" class="social-btn">
              <el-icon><ChatDotRound /></el-icon>
            </el-button>
            <el-button circle @click="handleSocialLogin('weibo')" class="social-btn">
              <el-icon><Reading /></el-icon>
            </el-button>
          </div>
        </div>
        
        <!-- 版权信息 -->
        <div class="copyright">
          <p>© 2024 淘书馆 All Rights Reserved</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import request from '../utils/request'
import { ElMessage, ElMessageBox } from 'element-plus'
import { User, Lock, ChatDotRound, Message, Reading, Phone } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)

// 登录方式切换变量
const loginType = ref('account')

// 账号登录表单
const accountFormRef = ref()
const accountForm = reactive({
  username: '',
  password: '',
  remember: false
})

const accountRules = {
  username: [{ required: true, message: '请输入您的账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入您的密码', trigger: 'blur' }]
}

// 短信登录表单
const smsFormRef = ref()
const smsForm = reactive({
  phone: '',
  code: ''
})

const smsRules = {
  phone: [
    { required: true, message: '请输入您的手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { min: 6, max: 6, message: '验证码长度为6位', trigger: 'blur' }
  ]
}

// 验证码倒计时
const countdown = ref(0)
let countdownTimer: number | null = null

// 发送验证码
const sendCode = () => {
  if (!smsFormRef.value) return
  smsFormRef.value.validateField('phone', (error: string) => {
    if (!error) {
      // 模拟发送验证码
      countdown.value = 60
      ElMessage.success('验证码发送成功')
      
      // 开始倒计时
      if (countdownTimer) {
        clearInterval(countdownTimer)
      }
      countdownTimer = window.setInterval(() => {
        countdown.value--
        if (countdown.value <= 0) {
          if (countdownTimer) {
            clearInterval(countdownTimer)
            countdownTimer = null
          }
        }
      }, 1000)
    }
  })
}

// 账号登录
const handleAccountLogin = async () => {
  if (!accountFormRef.value) return
  await accountFormRef.value.validate(async (valid: boolean) => {
    if (valid) {
      loading.value = true
      try {
        const res: any = await request.post('/auth/login', accountForm)
        userStore.setUser(res.data)
        // 保存记住密码状态
        if (accountForm.remember) {
          localStorage.setItem('username', accountForm.username)
          localStorage.setItem('remember', 'true')
        } else {
          localStorage.removeItem('username')
          localStorage.removeItem('remember')
        }
        ElMessage.success('登录成功')
        if (res.data.role === 'ADMIN') {
          router.push('/admin')
        } else {
          router.push('/')
        }
      } catch (error) {
        // Error handled in interceptor
      } finally {
        loading.value = false
      }
    }
  })
}

// 短信登录
const handleSmsLogin = async () => {
  if (!smsFormRef.value) return
  await smsFormRef.value.validate(async (valid: boolean) => {
    if (valid) {
      loading.value = true
      try {
        // 这里需要实现短信登录的API调用
        const res: any = await request.post('/auth/login/sms', smsForm)
        userStore.setUser(res.data)
        ElMessage.success('登录成功')
        if (res.data.role === 'ADMIN') {
          router.push('/admin')
        } else {
          router.push('/')
        }
      } catch (error) {
        // Error handled in interceptor
      } finally {
        loading.value = false
      }
    }
  })
}

// 跳转到注册页面
const goToRegister = () => {
  router.push('/register')
}

// 忘记密码
const handleForgotPassword = () => {
  ElMessageBox.alert('请联系管理员重置密码', '忘记密码', {
    confirmButtonText: '确定',
    type: 'info'
  })
}

// 第三方登录
const handleSocialLogin = (platform: string) => {
  ElMessage.info(`${platform}登录功能开发中，敬请期待`)  
}

// 初始化表单数据
const initForm = () => {
  const savedUsername = localStorage.getItem('username')
  const savedRemember = localStorage.getItem('remember') === 'true'
  if (savedRemember && savedUsername) {
    accountForm.username = savedUsername
    accountForm.remember = savedRemember
  }
}

// 页面加载时初始化
onMounted(() => {
  initForm()
})
</script>

<style scoped>
/* 背景样式 */
.login-container {
  height: 100vh;
  display: flex;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  position: relative;
  overflow: hidden;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
}

/* 左侧图片区域 */
.login-left {
  flex: 1;
  display: flex;
  justify-content: center;
  align-items: center;
  position: relative;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  opacity: 0.9;
}

.login-banner {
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

/* 右侧登录表单区域 */
.login-right {
  flex: 1;
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 40px;
  background: #fff;
  position: relative;
}

.login-form-wrapper {
  width: 100%;
  max-width: 420px;
  padding: 50px 40px;
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.1);
  animation: fadeInRight 1s ease-out;
}

/* 登录头部 */
.login-header {
  margin-bottom: 40px;
  text-align: center;
}

.login-title {
  font-size: 28px;
  font-weight: 700;
  color: #333;
  margin-bottom: 10px;
}

.login-subtitle {
  font-size: 14px;
  color: #666;
  opacity: 0.8;
}

/* 登录方式标签页 */
.login-tabs {
  display: flex;
  justify-content: center;
  margin-bottom: 35px;
  gap: 40px;
  border-bottom: 1px solid #f0f0f0;
  padding-bottom: 15px;
}

.tab-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 0 15px;
  font-size: 16px;
  font-weight: 500;
  color: #666;
  cursor: pointer;
  transition: all 0.3s ease;
  border-radius: 8px;
  padding: 8px 20px;
}

.tab-item:hover {
  color: #667eea;
  background: rgba(102, 126, 234, 0.1);
}

.tab-item.active {
  color: #667eea;
  background: rgba(102, 126, 234, 0.1);
  font-weight: 600;
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.2);
}

.tab-icon {
  font-size: 18px;
}

/* 表单样式 */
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

/* 表单选项 */
.form-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
  font-size: 14px;
}

.remember-checkbox {
  color: #666;
  cursor: pointer;
}

.remember-checkbox .el-checkbox__label {
  cursor: pointer;
}

.forgot-link {
  color: #667eea;
  font-weight: 500;
}

.forgot-link:hover {
  color: #764ba2;
}

/* 登录按钮 */
.login-btn {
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

.login-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(102, 126, 234, 0.4);
  background: linear-gradient(135deg, #764ba2 0%, #667eea 100%);
}

.login-btn:active {
  transform: translateY(0);
}

/* 验证码输入容器 */
.code-input-container {
  display: flex;
  gap: 15px;
}

.code-input-container .el-input {
  flex: 1;
}

.code-btn {
  width: 130px;
  height: 50px;
  font-size: 14px;
  border-radius: 10px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  transition: all 0.3s ease;
  color: #fff;
  box-shadow: 0 2px 10px rgba(102, 126, 234, 0.2);
}

.code-btn:hover:not(.is-disabled) {
  transform: translateY(-1px);
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.3);
}

.code-btn.is-disabled {
  background: #f5f5f5;
  color: #999;
  box-shadow: none;
  cursor: not-allowed;
}

/* 注册链接 */
.register-link {
  text-align: center;
  margin: 30px 0;
  font-size: 14px;
  color: #666;
}

.register-btn {
  font-weight: 600;
  color: #667eea;
  margin-left: 8px;
}

.register-btn:hover {
  color: #764ba2;
}

/* 第三方登录 */
.third-party-login {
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

/* 版权信息 */
.copyright {
  text-align: center;
  font-size: 12px;
  color: #999;
  margin-top: 40px;
  opacity: 0.8;
}

/* 动画效果 */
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

/* 响应式设计 */
@media (max-width: 992px) {
  .login-container {
    flex-direction: column;
  }
  
  .login-left {
    flex: none;
    width: 100%;
    height: 40vh;
    min-height: 300px;
  }
  
  .login-right {
    flex: none;
    width: 100%;
    height: auto;
    padding: 40px 20px;
  }
  
  .login-form-wrapper {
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
  .login-left {
    height: 35vh;
    min-height: 250px;
  }
  
  .login-right {
    padding: 30px 15px;
  }
  
  .login-form-wrapper {
    padding: 30px 20px;
    box-shadow: none;
  }
  
  .login-title {
    font-size: 24px;
  }
  
  .login-tabs {
    gap: 20px;
    margin-bottom: 25px;
  }
  
  .tab-item {
    font-size: 14px;
    padding: 6px 16px;
  }
  
  .form-item {
    margin-bottom: 20px;
  }
  
  .form-item .el-input__inner {
    height: 46px;
    font-size: 14px;
  }
  
  .form-options {
    margin-bottom: 25px;
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .login-btn {
    height: 46px;
    font-size: 15px;
  }
  
  .code-btn {
    width: 110px;
    height: 46px;
    font-size: 13px;
  }
  
  .register-link {
    margin: 25px 0;
  }
  
  .third-party-login {
    margin-top: 25px;
  }
  
  .copyright {
    margin-top: 30px;
  }
}
</style>
