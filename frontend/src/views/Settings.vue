<template>
  <div class="app-container">
    <!-- 顶部导航栏 -->
    <header class="nav-header">
      <div class="nav-content">
        <div class="logo" @click="router.push('/')">
          <span class="logo-icon">📚</span>
          <span class="logo-text">LOGO</span>
        </div>
        <nav class="main-nav">
          <div class="nav-item" :class="{ active: true }">账号设置</div>
        </nav>
        <div class="user-actions">
          <template v-if="userStore.isLoggedIn">
            <el-dropdown trigger="click" @command="handleUserCommand">
              <div class="user-profile-trigger">
                <el-avatar :size="32" class="user-avatar" :style="{ backgroundColor: '#fff' }">
                  {{ userStore.username.charAt(0).toUpperCase() }}
                </el-avatar>
                <span class="username">{{ userStore.username }}</span>
                <el-icon class="el-icon--right"><ArrowDown /></el-icon>
              </div>
              <template #dropdown>
                <el-dropdown-menu class="custom-dropdown">
                  <el-dropdown-item command="profile">
                    <el-icon><User /></el-icon>个人中心
                  </el-dropdown-item>
                  <el-dropdown-item command="settings">
                    <el-icon><Setting /></el-icon>账号设置
                  </el-dropdown-item>
                  <el-dropdown-item divided command="logout">
                    <el-icon><SwitchButton /></el-icon>退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <div class="guest-actions">
              <button class="login-btn" @click="router.push('/login')">
                登录
              </button>
            </div>
          </template>
        </div>
      </div>
    </header>

    <!-- 主内容区 -->
    <main class="main-body">
      <div class="settings-view content-wrapper">
        <div class="settings-header">
          <h2 class="section-title">账号设置</h2>
        </div>

        <div class="settings-card">
          <!-- 密码修改 -->
          <div class="settings-section">
            <h3 class="settings-section-title">密码修改</h3>
            <el-form :model="passwordForm" label-width="120px" :rules="passwordRules" ref="passwordFormRef" class="settings-form">
              <el-form-item label="旧密码" prop="oldPassword">
                <el-input v-model="passwordForm.oldPassword" type="password" placeholder="请输入旧密码"></el-input>
              </el-form-item>
              <el-form-item label="新密码" prop="newPassword">
                <el-input v-model="passwordForm.newPassword" type="password" placeholder="请输入新密码"></el-input>
              </el-form-item>
              <el-form-item label="确认密码" prop="confirmPassword">
                <el-input v-model="passwordForm.confirmPassword" type="password" placeholder="请确认新密码"></el-input>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="savePassword">保存修改</el-button>
              </el-form-item>
            </el-form>
          </div>

          <!-- 邮箱设置 -->
          <div class="settings-section">
            <h3 class="settings-section-title">邮箱设置</h3>
            <el-form :model="emailForm" label-width="120px" :rules="emailRules" ref="emailFormRef" class="settings-form">
              <el-form-item label="邮箱" prop="email">
                <el-input v-model="emailForm.email" placeholder="请输入邮箱"></el-input>
              </el-form-item>
              <el-form-item label="验证码" prop="code">
                <el-row :gutter="10">
                  <el-col :span="16">
                    <el-input v-model="emailForm.code" placeholder="请输入验证码"></el-input>
                  </el-col>
                  <el-col :span="8">
                    <el-button type="primary" :disabled="countdown > 0" @click="sendEmailCode">
                      {{ countdown > 0 ? `${countdown}秒后重新发送` : '发送验证码' }}
                    </el-button>
                  </el-col>
                </el-row>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="saveEmail">保存修改</el-button>
              </el-form-item>
            </el-form>
          </div>

          <!-- 手机号设置 -->
          <div class="settings-section">
            <h3 class="settings-section-title">手机号设置</h3>
            <el-form :model="phoneForm" label-width="120px" :rules="phoneRules" ref="phoneFormRef" class="settings-form">
              <el-form-item label="手机号" prop="phone">
                <el-input v-model="phoneForm.phone" placeholder="请输入手机号"></el-input>
              </el-form-item>
              <el-form-item label="验证码" prop="code">
                <el-row :gutter="10">
                  <el-col :span="16">
                    <el-input v-model="phoneForm.code" placeholder="请输入验证码"></el-input>
                  </el-col>
                  <el-col :span="8">
                    <el-button type="primary" :disabled="phoneCountdown > 0" @click="sendPhoneCode">
                      {{ phoneCountdown > 0 ? `${phoneCountdown}秒后重新发送` : '发送验证码' }}
                    </el-button>
                  </el-col>
                </el-row>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="savePhone">保存修改</el-button>
              </el-form-item>
            </el-form>
          </div>

          <!-- 两步验证设置 -->
          <div class="settings-section">
            <h3 class="settings-section-title">两步验证</h3>
            <div class="two-factor-setting">
              <div class="setting-info">
                <p>开启两步验证可以提高账号安全性，登录时需要输入验证码。</p>
              </div>
              <el-switch v-model="twoFactorEnabled" @change="toggleTwoFactor"></el-switch>
            </div>
            <el-button v-if="twoFactorEnabled" type="primary" plain @click="twoFactorDialog = true">管理设置</el-button>
          </div>
        </div>
      </div>

      <!-- 两步验证设置弹窗 -->
      <el-dialog v-model="twoFactorDialog" title="开启两步验证" width="500px">
        <div class="two-factor-setup">
          <div class="setup-step">
            <h3>步骤 1: 验证身份</h3>
            <p>我们将向您的手机发送验证码，请输入以验证身份</p>
            <el-form :model="twoFactorForm" label-width="80px">
              <el-form-item label="验证码">
                <el-row :gutter="10">
                  <el-col :span="16">
                    <el-input v-model="twoFactorForm.code" placeholder="请输入验证码"></el-input>
                  </el-col>
                  <el-col :span="8">
                    <el-button type="primary" :disabled="twoFactorCountdown > 0" @click="sendTwoFactorCode">
                      {{ twoFactorCountdown > 0 ? `${twoFactorCountdown}秒后重新发送` : '发送验证码' }}
                    </el-button>
                  </el-col>
                </el-row>
              </el-form-item>
            </el-form>
          </div>
          <div class="setup-step">
            <h3>步骤 2: 完成设置</h3>
            <div class="qr-code-section">
              <div class="qr-code-placeholder">
                <el-icon class="qr-icon"><View /></el-icon>
                <p>扫码添加到验证器</p>
              </div>
              <div class="backup-codes">
                <h4>备份验证码</h4>
                <p class="backup-tip">请保存以下备份代码，用于无法接收短信时登录</p>
                <div class="code-list">
                  <el-tag v-for="code in backupCodes" :key="code" class="backup-code">{{ code }}</el-tag>
                </div>
              </div>
            </div>
          </div>
        </div>
        <template #footer>
          <el-button @click="twoFactorDialog = false">取消</el-button>
          <el-button type="primary" @click="handleTwoFactorSetup">完成设置</el-button>
        </template>
      </el-dialog>
    </main>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { ElMessage } from 'element-plus'
import { ArrowDown, User, Setting, SwitchButton, View } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

// 密码修改相关
const changePassword = ref(false)
const passwordForm = ref({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})
const passwordFormRef = ref(null)
const passwordRules = {
  oldPassword: [
    { required: true, message: '请输入旧密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '新密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    {
      validator: (rule: any, value: string, callback: any) => {
        if (value !== passwordForm.value.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

// 账号安全相关
const bindEmail = ref(false)
const bindPhone = ref(false)
const manageDevices = ref(false)
const viewSecurityLog = ref(false)
const securityReportDialog = ref(false)
const countdown = ref(0)
const phoneCountdown = ref(0)
const twoFactorEnabled = ref(false)
const twoFactorDialog = ref(false)
const securityScore = ref(85)
const twoFactorCountdown = ref(0)
const twoFactorForm = ref({
  code: ''
})
const backupCodes = ref([
  '123456',
  '234567',
  '345678',
  '456789',
  '567890'
])

const emailForm = ref({
  email: '',
  code: ''
})

const phoneForm = ref({
  phone: '',
  code: ''
})

const emailRules = {
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入验证码', trigger: 'blur' }
  ]
}

const phoneRules = {
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号格式', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入验证码', trigger: 'blur' }
  ]
}

const emailFormRef = ref(null)
const phoneFormRef = ref(null)

// 用户菜单指令处理
const handleUserCommand = (command: string) => {
  if (command === 'logout') {
    userStore.logout()
    router.push('/')
    ElMessage.success('已退出登录')
  } else if (command === 'profile') {
    if (!userStore.isLoggedIn) {
      router.push('/login')
      return
    }
    router.push('/profile')
  } else if (command === 'settings') {
    if (!userStore.isLoggedIn) {
      router.push('/login')
      return
    }
    router.push('/settings')
  }
}

// 密码修改相关
const savePassword = () => {
  // 保存密码逻辑
  ElMessage.success('密码已修改')
}

// 邮箱相关
const sendEmailCode = () => {
  // 发送邮箱验证码逻辑
  countdown.value = 60
  const timer = setInterval(() => {
    countdown.value--
    if (countdown.value <= 0) {
      clearInterval(timer)
    }
  }, 1000)
  ElMessage.success('验证码已发送')
}

const saveEmail = () => {
  // 保存邮箱逻辑
  ElMessage.success('邮箱已更新')
}

// 手机号相关
const sendPhoneCode = () => {
  // 发送手机号验证码逻辑
  phoneCountdown.value = 60
  const timer = setInterval(() => {
    phoneCountdown.value--
    if (phoneCountdown.value <= 0) {
      clearInterval(timer)
    }
  }, 1000)
  ElMessage.success('验证码已发送')
}

const savePhone = () => {
  // 保存手机号逻辑
  ElMessage.success('手机号已更新')
}

// 安全相关
const toggleTwoFactor = () => {
  // 切换两步验证逻辑
  ElMessage.success(twoFactorEnabled.value ? '两步验证已开启' : '两步验证已关闭')
}

const sendTwoFactorCode = () => {
  // 发送两步验证验证码逻辑
  twoFactorCountdown.value = 60
  const timer = setInterval(() => {
    twoFactorCountdown.value--
    if (twoFactorCountdown.value <= 0) {
      clearInterval(timer)
    }
  }, 1000)
  ElMessage.success('验证码已发送')
}

const handleTwoFactorSetup = () => {
  // 完成两步验证设置逻辑
  twoFactorEnabled.value = true
  ElMessage.success('两步验证已开启')
  twoFactorDialog.value = false
}
</script>

<style scoped>
/* 全局样式重置 */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: 'Inter', system-ui, -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
  background-color: #f5f7fa;
  color: #333;
  line-height: 1.6;
}

/* 应用容器 */
.app-container {
  min-height: 100vh;
  background-color: #f5f7fa;
}

/* 顶部导航栏 */
.nav-header {
  background: #1890ff;
  height: 80px;
  position: sticky;
  top: 0;
  z-index: 1000;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
  border-radius: 0 0 20px 20px;
}

.nav-content {
  max-width: 1200px;
  margin: 0 auto;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
}

.logo {
  display: flex;
  align-items: center;
  cursor: pointer;
  font-size: 36px;
  font-weight: 800;
  color: #fff;
}

.logo-icon { margin-right: 12px; }

/* 登录按钮样式 */
.login-btn {
  background: #fff;
  color: #1890ff;
  border: none;
  padding: 8px 24px;
  border-radius: 20px;
  font-size: 16px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s;
}

.login-btn:hover {
  background: rgba(255, 255, 255, 0.9);
  transform: translateY(-2px);
}

.user-profile-trigger {
  color: #fff;
}

.username {
  color: #fff;
  margin-right: 8px;
}

/* 用户区域 */
.user-profile-trigger {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 20px;
  transition: background 0.2s;
}

.user-profile-trigger:hover {
  background: #f0f0f0;
}

.username {
  font-size: 14px;
  font-weight: 500;
  color: #333;
}

.guest-actions {
  display: flex;
  gap: 12px;
}

.login-text-btn {
  background: transparent;
  border: 1px solid #1890ff;
  color: #fff;
  cursor: pointer;
  font-size: 14px;
  padding: 8px 16px;
  border-radius: 20px;
  transition: all 0.3s;
}

.login-text-btn:hover {
  background: rgba(255, 255, 255, 0.1);
}

/* 内容通用 */
.content-wrapper {
  max-width: 1200px;
  margin: 0 auto 40px;
  padding: 0 20px;
}

.section-title {
  font-size: 24px;
  font-weight: 700;
  color: #333;
  margin-bottom: 30px;
  text-align: center;
}

/* 设置页面样式 */
.settings-view {
  min-height: 500px;
}

.settings-card {
  background: #fff;
  border-radius: 12px;
  padding: 30px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.03);
}

.settings-section {
  margin-bottom: 40px;
  padding-bottom: 30px;
  border-bottom: 1px solid #f0f0f0;
}

.settings-section:last-child {
  margin-bottom: 0;
  padding-bottom: 0;
  border-bottom: none;
}

.settings-section-title {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin-bottom: 20px;
}

.settings-form {
  max-width: 600px;
}

.two-factor-setting {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
}

.setting-info {
  max-width: 500px;
}

.setting-info p {
  color: #666;
  margin: 0;
}

/* 两步验证设置弹窗 */
.two-factor-setup {
  padding: 20px 0;
}

.setup-step {
  margin-bottom: 30px;
}

.setup-step h3 {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 15px;
}

.setup-step p {
  margin-bottom: 20px;
  color: #666;
}

.qr-code-section {
  display: flex;
  gap: 30px;
  margin-top: 20px;
}

.qr-code-placeholder {
  width: 200px;
  height: 200px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: #f5f7fa;
  border-radius: 8px;
}

.qr-icon {
  font-size: 48px;
  color: #999;
  margin-bottom: 10px;
}

.qr-code-placeholder p {
  margin: 0;
  color: #999;
  font-size: 14px;
}

.backup-codes {
  flex: 1;
}

.backup-codes h4 {
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 10px;
}

.backup-tip {
  font-size: 12px;
  color: #999;
  margin-bottom: 15px;
}

.code-list {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.backup-code {
  background: #f0f0f0;
  color: #333;
  padding: 6px 12px;
  border-radius: 4px;
  font-size: 14px;
}
</style>