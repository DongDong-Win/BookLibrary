<template>
  <div class="auth-container">
    <!-- 左侧图片区域 -->
    <div class="auth-left">
      <div class="auth-banner">
        <div class="banner-content">
          <h1 class="banner-title">欢迎来到淘书馆</h1>
          <p class="banner-desc">探索知识的海洋，开启阅读之旅</p>
        </div>
      </div>
    </div>
    
    <!-- 右侧登录表单区域 -->
    <div class="auth-right">
      <div class="auth-form-wrapper">
        <div class="auth-header">
          <h2 class="auth-title">用户登录</h2>
          <p class="auth-subtitle">请输入您的账号信息登录</p>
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
            <el-button type="primary" :loading="loading" @click="handleAccountLogin" class="auth-btn">登录</el-button>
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
            <el-button type="primary" :loading="loading" @click="handleSmsLogin" class="auth-btn">登录</el-button>
          </el-form-item>
        </el-form>
        
        <!-- 注册链接 -->
        <div class="auth-switch-link">
          <span>还没有账号？</span>
          <el-link type="primary" @click="goToRegister" class="auth-switch-btn">立即注册</el-link>
        </div>
        
        <!-- 第三方登录 -->
        <div class="third-party-auth">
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
import { userApi } from '../api'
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
        const res: any = await userApi.login(accountForm)
        // 打印登录响应，查看是否包含用户 ID
        console.log('Login response:', res)
        userStore.setUser(res.data)

        if (accountForm.remember) {
          // 记住密码：存储状态+账号+加密后的密码
          localStorage.setItem('remember', 'true')
          localStorage.setItem('username', accountForm.username)
          localStorage.setItem('password', accountForm.password) // 加密密码
        } else {
          localStorage.setItem('username', accountForm.username)
          localStorage.removeItem('remember')
          localStorage.removeItem('password')
        }


        ElMessage.success('登录成功')
        if (res.data.role === 'ADMIN') {
          router.push('/admin')
        } else {
          router.push('/home')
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
const handleSmsLogin = () => {
  ElMessage.info('短信登录功能开发中，敬请期待')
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
  const savedPassword = localStorage.getItem('password') 
  const savedRemember = localStorage.getItem('remember') === 'true'
  if (savedRemember && savedUsername && savedPassword) {
    accountForm.username = savedUsername
    accountForm.remember = savedRemember
    accountForm.password = savedPassword
  }
}

// 页面加载时初始化
onMounted(() => {
  initForm()
})
</script>

<style scoped lang="scss">
@import '../components/common/styles/auth.scss';
</style>