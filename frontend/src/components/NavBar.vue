<template>
  <header class="nav-header">
    <div class="nav-content">
      <!-- Logo -->
      <div class="logo" @click="switchView('home')">
        <span class="logo-icon">📚</span>
        <span class="logo-text">淘书馆</span>
      </div>

      <!-- 右侧登录按钮 -->
      <div class="user-actions">
        <!-- 已登录状态 -->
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
                <!-- 个人中心 -->
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>个人中心
                </el-dropdown-item>
                <!-- 账号设置 -->
                <el-dropdown-item command="settings">
                  <el-icon ><Setting /></el-icon>账号设置
                </el-dropdown-item>
                <!-- 退出登录 -->
                <el-dropdown-item divided command="logout">
                  <el-icon @click="router.push('/login')"><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
        <!-- 未登录状态 -->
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
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { ArrowDown, User, Setting, SwitchButton } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

const switchView = (view: string) => {
  switch (view) {
    case 'home':
      router.push('/home')
      break
    default:
      break
  }
}

const handleUserCommand = (command: string) => {
  switch (command) {
    case 'profile':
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
      break
    case 'settings':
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
      break
    case 'logout':
      userStore.logout()
      router.push('/login')
      break
    default:
      break
  }
}
</script>

<style scoped>
.nav-header {
  background: #fff;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
  position: sticky;
  top: 0;
  z-index: 1000;
}

.nav-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.logo {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  font-size: 18px;
  font-weight: 700;
  color: #333;
}

.logo-icon {
  font-size: 24px;
}

.logo-text {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.user-actions {
  display: flex;
  align-items: center;
  gap: 15px;
}

.user-profile-trigger {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.user-profile-trigger:hover {
  background: rgba(102, 126, 234, 0.1);
}

.user-avatar {
  border: 2px solid #667eea;
}

.username {
  font-size: 14px;
  font-weight: 500;
  color: #333;
}

.guest-actions {
  display: flex;
  gap: 10px;
}

.login-btn {
  padding: 8px 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  border: none;
  border-radius: 20px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
}

.login-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.3);
}

.custom-dropdown {
  border-radius: 12px;
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.15);
  overflow: hidden;
}

.custom-dropdown .el-dropdown-item {
  padding: 10px 16px;
  transition: all 0.3s ease;
}

.custom-dropdown .el-dropdown-item:hover {
  background: rgba(102, 126, 234, 0.1);
  color: #667eea;
}

@media (max-width: 768px) {
  .nav-content {
    padding: 0 15px;
  }
  
  .logo {
    font-size: 16px;
  }
  
  .username {
    display: none;
  }
  
  .login-btn {
    padding: 6px 16px;
    font-size: 13px;
  }
}
</style>