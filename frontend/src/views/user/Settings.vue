<template>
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
      </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../../stores/user'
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
    router.push('/login')
    ElMessage.success('已退出登录')
  } else if (command === 'profile') {
    if (!userStore.isLoggedIn) {
      router.push('/login')
      return
    }
    router.push({
      path: '/layout/profile',
      query: {
        tab: '个人中心'
      }
    })
  } else if (command === 'settings') {
    if (!userStore.isLoggedIn) {
      router.push('/login')
      return
    }
    router.push({
      path: '/layout/settings',
      query: {
        tab: '账号设置'
      }
    })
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
.settings-view {
  min-height: 500px;
}

.settings-header {
  margin-bottom: 30px;
}

.section-title {
  font-size: 24px;
  font-weight: 700;
  color: #333;
  margin-bottom: 0;
  text-align: center;
  position: relative;
  padding-left: 12px;
}

.section-title::before {
  content: '';
  position: absolute;
  left: 50%;
  transform: translateX(-50%);
  bottom: -8px;
  width: 60px;
  height: 4px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 2px;
}

.settings-card {
  background: #fff;
  border-radius: 20px;
  padding: 40px;
  box-shadow: 0 2px 15px rgba(102, 126, 234, 0.08);
}

.settings-section {
  margin-bottom: 40px;
  padding-bottom: 30px;
  border-bottom: 1px solid rgba(0, 0, 0, 0.05);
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
  margin-bottom: 24px;
  position: relative;
  padding-left: 16px;
}

.settings-section-title::before {
  content: '';
  position: absolute;
  left: 0;
  top: 2px;
  bottom: 2px;
  width: 4px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 2px;
}

.settings-form {
  max-width: 600px;
}

.settings-form :deep(.el-input__wrapper) {
  border-radius: 12px;
}

.settings-form :deep(.el-form-item__label) {
  font-weight: 500;
  color: #555;
}

.settings-form :deep(.el-button--primary) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  border-radius: 12px;
  padding: 12px 28px;
  font-weight: 500;
}

.two-factor-setting {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px;
  background: rgba(102, 126, 234, 0.04);
  border-radius: 16px;
  margin-bottom: 20px;
}

.setting-info {
  max-width: 500px;
}

.setting-info p {
  color: #666;
  margin: 0;
  font-size: 14px;
  line-height: 1.6;
}

.two-factor-setup {
  padding: 20px 0;
}

.setup-step {
  margin-bottom: 30px;
  padding: 20px;
  background: rgba(102, 126, 234, 0.04);
  border-radius: 16px;
}

.setup-step h3 {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 15px;
  color: #333;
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
  background: rgba(102, 126, 234, 0.08);
  border-radius: 16px;
  border: 2px dashed rgba(102, 126, 234, 0.3);
}

.qr-icon {
  font-size: 48px;
  color: #667eea;
  margin-bottom: 10px;
}

.qr-code-placeholder p {
  margin: 0;
  color: #667eea;
  font-size: 14px;
}

.backup-codes {
  flex: 1;
}

.backup-codes h4 {
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 10px;
  color: #333;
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
  background: rgba(102, 126, 234, 0.08);
  color: #667eea;
  padding: 8px 16px;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 500;
  border: 1px solid rgba(102, 126, 234, 0.2);
}

:deep(.el-dialog) {
  border-radius: 20px;
  overflow: hidden;
}

:deep(.el-dialog__header) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px 24px;
  margin: 0;
}

:deep(.el-dialog__title) {
  color: #fff;
  font-weight: 600;
}

:deep(.el-dialog__headerbtn .el-dialog__close) {
  color: #fff;
}

:deep(.el-dialog__body) {
  padding: 24px;
}

:deep(.el-dialog__footer) {
  padding: 16px 24px;
  border-top: 1px solid rgba(0, 0, 0, 0.05);
}

:deep(.el-switch.is-checked .el-switch__core) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-color: #667eea;
}

@media (max-width: 768px) {
  .settings-card {
    padding: 24px;
  }
  
  .settings-form {
    max-width: 100%;
  }
  
  .qr-code-section {
    flex-direction: column;
    align-items: center;
  }
  
  .backup-codes {
    text-align: center;
  }
  
  .code-list {
    justify-content: center;
  }
}
</style>