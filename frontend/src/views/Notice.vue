<template>
  <div class="app-container">
    <!-- 顶部导航栏 -->
    <header class="nav-header">
      <div class="nav-content">
        <div class="logo" @click="router.push('/')">
          <span class="logo-icon">📚</span>
          <span class="logo-text">淘书馆</span>
        </div>
        <nav class="main-nav">
          <div class="nav-item" :class="{ active: true }">入馆须知</div>
        </nav>
        <div class="user-actions">
          <template v-if="userStore.isLoggedIn">
            <el-dropdown trigger="click" @command="handleUserCommand">
              <div class="user-profile-trigger">
                <el-avatar :size="32" class="user-avatar" :style="{ backgroundColor: '#FF7A2F' }">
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
                  <el-dropdown-item command="logout">
                    <el-icon><SwitchButton /></el-icon>退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <div class="guest-actions">
              <button class="login-text-btn" @click="router.push('/login')">亲，请登录</button>
              <button class="register-btn" @click="router.push('/register')">免费注册</button>
            </div>
          </template>
        </div>
      </div>
    </header>

    <!-- 主内容区 -->
    <main class="main-body">
      <div class="notice-wrapper">
        <div class="notice-card">
          <div class="notice-header">
            <el-icon class="notice-icon"><InfoFilled /></el-icon>
            <h2>入馆须知</h2>
          </div>
          <div class="notice-content">
            <div class="notice-section">
              <h3><el-icon><Reading /></el-icon>借阅规则</h3>
              <ul>
                <li>每位读者最多可借阅 <strong>3</strong> 本图书</li>
                <li>借阅期限为 <strong>30</strong> 天，到期前可续借一次</li>
                <li>借阅期满请准时归还，逾期将影响借阅权限</li>
              </ul>
            </div>
            <div class="notice-section">
              <h3><el-icon><Coin /></el-icon>损坏与丢失</h3>
              <ul>
                <li>请爱护图书，不得涂改、批注或撕页</li>
                <li>图书丢失或严重损坏，需按原价 <strong>2倍</strong> 赔偿</li>
                <li>轻微损坏需支付 <strong>5元</strong> 修补费用</li>
              </ul>
            </div>
            <div class="notice-section">
              <h3><el-icon><Clock /></el-icon>开放时间</h3>
              <ul>
                <li>周一至周五: <strong>9:00 - 21:00</strong></li>
                <li>周六至周日: <strong>10:00 - 18:00</strong></li>
                <li>法定节假日闭馆</li>
              </ul>
            </div>
            <div class="notice-section">
              <h3><el-icon><ChatDotRound /></el-icon>温馨提示</h3>
              <ul>
                <li>入馆时请保持安静，营造良好阅读环境</li>
                <li>请将手机调至静音或振动模式</li>
                <li>贵重物品请自行保管，如有丢失概不负责</li>
                <li>如有疑问，请咨询前台工作人员</li>
              </ul>
            </div>
          </div>
          <div class="notice-footer">
            <el-button type="primary" size="large" @click="router.push('/')">开始借阅</el-button>
          </div>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { ElMessage } from 'element-plus'
import { ArrowDown, User, SwitchButton, InfoFilled, Reading, Coin, Clock, ChatDotRound } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

const handleUserCommand = (command: string) => {
  if (command === 'logout') {
    userStore.logout()
    ElMessage.success('已退出登录')
  } else if (command === 'profile') {
    router.push('/')
  }
}
</script>

<style scoped>
.app-container {
  min-height: 100vh;
  background-color: #f5f7fa;
  font-family: 'Inter', system-ui, sans-serif;
  color: #333;
}

.nav-header {
  background: #fff;
  height: 64px;
  position: sticky;
  top: 0;
  z-index: 1000;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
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
  font-size: 24px;
  font-weight: 800;
  color: #FF7A2F;
}

.logo-icon { margin-right: 8px; }

.main-nav {
  display: flex;
  gap: 40px;
}

.nav-item {
  font-size: 16px;
  font-weight: 500;
  color: #FF7A2F;
  padding: 8px 0;
  position: relative;
}

.nav-item::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 20px;
  height: 3px;
  background: #FF7A2F;
  border-radius: 2px;
}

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

.login-text-btn {
  background: transparent;
  border: 1px solid #FF7A2F;
  color: #FF7A2F;
  cursor: pointer;
  font-size: 14px;
  padding: 12px 24px;
  border-radius: 24px;
  transition: all 0.4s ease;
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 500;
  margin-right: 16px;
  position: relative;
  overflow: hidden;
}

.login-text-btn:hover {
  background: rgba(255, 122, 47, 0.1);
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(255, 122, 47, 0.2);
  border-color: #FF6A1F;
}

.login-text-btn:active {
  transform: translateY(0);
  box-shadow: 0 3px 12px rgba(255, 122, 47, 0.3);
}

.register-btn {
  background: linear-gradient(135deg, #FF7A2F 0%, #FFB84D 100%);
  color: white;
  border: none;
  padding: 12px 24px;
  border-radius: 24px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.4s ease;
  box-shadow: 0 6px 20px rgba(255, 122, 47, 0.4);
  display: flex;
  align-items: center;
  gap: 8px;
  position: relative;
  overflow: hidden;
}

.register-btn:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 25px rgba(255, 122, 47, 0.5);
  background: linear-gradient(135deg, #FF6A1F 0%, #FFA83D 100%);
}

.register-btn:active {
  transform: translateY(0);
  box-shadow: 0 4px 15px rgba(255, 122, 47, 0.4);
}

.main-body {
  padding: 40px 20px;
}

.notice-wrapper {
  max-width: 800px;
  margin: 0 auto;
}

.notice-card {
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0,0,0,0.08);
  overflow: hidden;
}

.notice-header {
  background: linear-gradient(135deg, #FF7A2F 0%, #FF9A4D 100%);
  padding: 40px;
  text-align: center;
  color: #fff;
}

.notice-icon {
  font-size: 48px;
  margin-bottom: 12px;
}

.notice-header h2 {
  margin: 0;
  font-size: 28px;
  font-weight: 600;
}

.notice-content {
  padding: 40px;
}

.notice-section {
  margin-bottom: 32px;
}

.notice-section:last-child {
  margin-bottom: 0;
}

.notice-section h3 {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin: 0 0 16px;
  padding-bottom: 12px;
  border-bottom: 2px solid #FFF6E5;
}

.notice-section ul {
  margin: 0;
  padding-left: 24px;
}

.notice-section li {
  font-size: 15px;
  color: #666;
  line-height: 2;
}

.notice-section li strong {
  color: #FF7A2F;
  font-weight: 600;
}

.notice-footer {
  padding: 20px 40px 40px;
  text-align: center;
}

.notice-footer .el-button {
  padding: 12px 40px;
  font-size: 16px;
  border-radius: 24px;
  background: linear-gradient(135deg, #FF7A2F 0%, #FF9A4D 100%);
  border: none;
}

@media (max-width: 768px) {
  .notice-header { padding: 30px 20px; }
  .notice-content { padding: 24px 20px; }
  .notice-footer { padding: 20px 20px 30px; }
}
</style>
