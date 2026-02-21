<template>
  <div class="common-layout">
    <el-container>
      <!-- 头部分开始 -->
      <el-header class="nav-header">
        <div class="nav-content">
          <!-- logo部分开始 -->
          <div class="logo" @click="router.push('/home')">
            <span class="logo-icon">📚</span>
            <span class="logo-text">淘书馆</span>
          </div>
          <!-- logo部分结束 -->
            <nav class="main-nav">
              <div class="nav-item" :class="{ active: true }">{{ pageTitle }}</div>
            </nav>
           <!-- 用户操作部分开始 -->
          <div class="user-actions">
            <template v-if="userStore.isLoggedIn">
              <el-dropdown trigger="click" @command="handleUserCommand">
                <div class="user-profile-trigger">
                  <el-avatar :size="32" class="user-avatar" :style="{ backgroundColor: '#667eea' }">
                    {{ userStore.username ? userStore.username.charAt(0).toUpperCase() : 'U' }}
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
          <!-- 用户操作部分结束 -->
        </div>
      </el-header>
      <!-- 头部分结束 -->
       <!-- 主内容部分（父路由） -->
      <el-main>
        <router-view />
      </el-main>    
    </el-container>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '../stores/user'
import { ElMessage } from 'element-plus'
import { ArrowDown, User, Setting, SwitchButton } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const currentView = ref('home')
const pageTitle = computed(() => route.query.tab || '默认标题')

const handleUserCommand = (command: string) => {
  if (command === 'logout') {
    userStore.logout()
    router.push('/login')
    ElMessage.success('已退出登录')
  } else if (command === 'profile') {
    router.push({
      path: '/layout/profile',
      query: {
        tab: '个人中心'
      }
    })
  } else if (command === 'settings') {
    router.push({
      path: '/layout/settings',
      query: {
        tab: '账号设置'
      }
    })
  }
}
</script>

<style scoped>
.nav-header {
  background: #fff;
  height: 64px;
  position: sticky;
  top: 0;
  z-index: 1000;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
  padding: 0;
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
  color: #667eea;
}

.logo-icon {
  margin-right: 8px;
}

.main-nav {
  display: flex;
  gap: 40px;
}

.nav-item {
  font-size: 16px;
  font-weight: 500;
  color: #333;
  padding: 8px 0;
  position: relative;
  cursor: pointer;
  transition: color 0.3s ease;
}

.nav-item:hover {
  color: #667eea;
}

.nav-item.active {
  color: #667eea;
}

.nav-item.active::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 20px;
  height: 3px;
  background: #667eea;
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

.login-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  padding: 8px 20px;
  border-radius: 20px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.3);
}

.login-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

.el-header {
  padding: 0;
}

.common-layout {
  min-height: 100vh;
  background-color: #f5f7fa;
}
</style>