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
          <div class="nav-item" :class="{ active: true }">个人中心</div>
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
      <div class="profile-view content-wrapper">
        <div class="profile-header">
          <div class="profile-info">
            <el-avatar :size="80" class="big-avatar" :style="{ backgroundColor: '#FF7A2F' }">
              {{ userStore.username.charAt(0).toUpperCase() }}
            </el-avatar>
            <div class="profile-text">
              <div class="profile-name">{{ userStore.username }}</div>
              <div class="profile-role">普通用户</div>
              <div class="profile-email" v-if="userStore.email">{{ userStore.email }}</div>
            </div>
          </div>
          <div class="profile-stats">
            <div class="stat-item">
              <div class="stat-num">{{ myBorrows.length }}</div>
              <div class="stat-label">当前借阅</div>
            </div>
            <div class="stat-item">
              <div class="stat-num">{{ overdueCount }}</div>
              <div class="stat-label">逾期记录</div>
            </div>
            <div class="stat-item">
              <div class="stat-num">{{ returnedCount }}</div>
              <div class="stat-label">已归还</div>
            </div>
          </div>
        </div>

        <div class="profile-tabs">
          <div class="tab-item" :class="{ active: activeProfileTab === 'borrow' }" @click="activeProfileTab = 'borrow'">我的借阅</div>
          <div class="tab-item" :class="{ active: activeProfileTab === 'history' }" @click="activeProfileTab = 'history'">借阅历史</div>
          <div class="tab-item" :class="{ active: activeProfileTab === 'stats' }" @click="activeProfileTab = 'stats'">阅读统计</div>
          <div class="tab-item" :class="{ active: activeProfileTab === 'info' }" @click="activeProfileTab = 'info'">个人信息</div>
          <div class="tab-item" :class="{ active: activeProfileTab === 'security' }" @click="activeProfileTab = 'security'">账号安全</div>
          <div class="tab-item" :class="{ active: activeProfileTab === 'privacy' }" @click="activeProfileTab = 'privacy'">隐私设置</div>
          <div class="tab-item" :class="{ active: activeProfileTab === 'preferences' }" @click="activeProfileTab = 'preferences'">阅读偏好</div>
        </div>

        <!-- 我的借阅 -->
        <div v-if="activeProfileTab === 'borrow'" class="shelf-section">
          <div class="section-header">
            <h2 class="section-title">我的书架</h2>
            <el-select v-model="borrowFilter" class="filter-select" placeholder="筛选状态">
              <el-option label="全部" value="all"></el-option>
              <el-option label="借阅中" value="borrowing"></el-option>
              <el-option label="已归还" value="returned"></el-option>
            </el-select>
          </div>
          
          <el-empty v-if="filteredBorrows.length === 0" description="您还没有借阅记录哦" />
          
          <div v-else class="shelf-grid">
             <div v-for="record in filteredBorrows" :key="record.id" class="shelf-card">
                <div class="shelf-status-bar" :class="{ returned: record.status === 1 }">
                  <span class="status-text">{{ record.status === 1 ? '已归还' : '借阅中' }}</span>
                  <div class="shelf-status-indicator"></div>
                </div>
                <div class="shelf-card-body">
                  <div class="shelf-book-cover" :style="{ background: getCoverGradient(record.bookId) }">
                    <el-icon><Reading /></el-icon>
                  </div>
                  <div class="shelf-book-info">
                    <div class="shelf-book-title">{{ record.bookTitle }}</div>
                    <div class="shelf-book-meta">
                      <div class="shelf-book-time">借阅：{{ formatDate(record.borrowTime) }}</div>
                      <div class="shelf-book-time" v-if="record.returnTime">归还：{{ formatDate(record.returnTime) }}</div>
                      <div class="shelf-book-time overdue" v-if="record.status === 0 && isOverdue(record.borrowTime)">逾期</div>
                    </div>
                  </div>
                </div>
                <div class="shelf-card-footer">
                   <el-button 
                    v-if="record.status === 0" 
                    type="primary" 
                    plain 
                    class="return-btn-full"
                    @click="handleReturn(record)"
                  >
                    归还图书
                  </el-button>
                  <el-button v-else disabled class="return-btn-full">已完成</el-button>
                </div>
             </div>
          </div>
        </div>

        <!-- 个人信息 -->
        <div v-if="activeProfileTab === 'info'" class="info-section">
          <div class="section-header">
            <h2 class="section-title">个人信息</h2>
            <div class="header-actions">
              <el-upload
                class="avatar-uploader"
                action="#"
                :show-file-list="false"
                :on-change="handleAvatarChange"
                :before-upload="beforeAvatarUpload"
              >
                <el-avatar :size="64" class="avatar" :src="userAvatar">
                  {{ userStore.username.charAt(0).toUpperCase() }}
                </el-avatar>
                <div class="avatar-upload-text">更换头像</div>
              </el-upload>
              <el-button type="primary" size="small" @click="editProfile = true">编辑信息</el-button>
            </div>
          </div>
          
          <div class="info-card">
            <div class="info-item">
              <div class="info-label">用户名</div>
              <div class="info-value">{{ userStore.username }}</div>
            </div>
            <div class="info-item">
              <div class="info-label">邮箱</div>
              <div class="info-value">{{ userStore.email || '未设置' }}</div>
            </div>
            <div class="info-item">
              <div class="info-label">注册时间</div>
              <div class="info-value">{{ formatDate(userStore.registerTime) }}</div>
            </div>
            <div class="info-item">
              <div class="info-label">借阅权限</div>
              <div class="info-value">正常</div>
            </div>
            <div class="info-item">
              <div class="info-label">头像</div>
              <div class="info-value">
                <el-avatar :size="40" :src="userAvatar">
                  {{ userStore.username.charAt(0).toUpperCase() }}
                </el-avatar>
              </div>
            </div>
            <div class="info-item action-item">
              <div class="info-label">账户安全</div>
              <div class="info-value">
                <el-button type="primary" size="small" @click="router.push('/settings')">修改密码</el-button>
              </div>
            </div>
          </div>
        </div>

        <!-- 借阅历史 -->
        <div v-if="activeProfileTab === 'history'" class="history-section">
          <div class="section-header">
            <h2 class="section-title">借阅历史</h2>
            <el-select v-model="historyFilter" class="filter-select" placeholder="筛选年份">
              <el-option label="全部" value="all"></el-option>
              <el-option label="2026" value="2026"></el-option>
              <el-option label="2025" value="2025"></el-option>
              <el-option label="2024" value="2024"></el-option>
            </el-select>
          </div>
          
          <el-empty v-if="sortedBorrowHistory.length === 0" description="您还没有借阅记录哦" />
          
          <div v-else class="shelf-grid">
             <div v-for="record in sortedBorrowHistory" :key="record.id" class="shelf-card">
                <div class="shelf-status-bar" :class="{ returned: record.status === 1 }">
                  <span class="status-text">{{ record.status === 1 ? '已归还' : '借阅中' }}</span>
                  <div class="shelf-status-indicator"></div>
                </div>
                <div class="shelf-card-body">
                  <div class="shelf-book-cover" :style="{ background: getCoverGradient(record.bookId) }">
                    <el-icon><Reading /></el-icon>
                  </div>
                  <div class="shelf-book-info">
                    <div class="shelf-book-title">{{ record.bookTitle }}</div>
                  </div>
                </div>
             </div>
          </div>
        </div>

        <!-- 阅读统计 -->
        <div v-if="activeProfileTab === 'stats'" class="stats-section">
          <div class="section-header">
            <h2 class="section-title">阅读统计</h2>
            <el-select v-model="statsPeriod" class="filter-select" placeholder="统计周期">
              <el-option label="最近30天" value="30days"></el-option>
              <el-option label="最近3个月" value="3months"></el-option>
              <el-option label="最近1年" value="1year"></el-option>
              <el-option label="全部" value="all"></el-option>
            </el-select>
          </div>
          
          <div class="stats-grid">
            <div class="stats-card">
              <div class="stats-card-icon"><el-icon><Reading /></el-icon></div>
              <div class="stats-card-content">
                <div class="stats-card-value">{{ totalBorrows }}</div>
                <div class="stats-card-label">总借阅量</div>
              </div>
            </div>
            <div class="stats-card">
              <div class="stats-card-icon"><el-icon><Clock /></el-icon></div>
              <div class="stats-card-content">
                <div class="stats-card-value">{{ avgBorrowDays }}天</div>
                <div class="stats-card-label">平均借阅时长</div>
              </div>
            </div>
            <div class="stats-card">
              <div class="stats-card-icon"><el-icon><Trophy /></el-icon></div>
              <div class="stats-card-content">
                <div class="stats-card-value">{{ readingLevel }}</div>
                <div class="stats-card-label">阅读等级</div>
              </div>
            </div>
            <div class="stats-card">
              <div class="stats-card-icon"><el-icon><Trophy /></el-icon></div>
              <div class="stats-card-content">
                <div class="stats-card-value">{{ borrowRank }}</div>
                <div class="stats-card-label">借阅排名</div>
              </div>
            </div>
          </div>
          
          <div class="chart-section">
            <div class="chart-card">
              <h3 class="chart-title">借阅趋势</h3>
              <div class="chart-container" ref="trendChartRef"></div>
            </div>
            <div class="chart-card">
              <h3 class="chart-title">图书分类占比</h3>
              <div class="chart-container" ref="categoryChartRef"></div>
            </div>
          </div>
        </div>

        <!-- 通知中心 -->
        <div v-if="activeProfileTab === 'notifications'" class="notifications-section">
          <div class="section-header">
            <h2 class="section-title">通知中心</h2>
            <el-button type="primary" size="small" @click="markAllAsRead">全部已读</el-button>
          </div>
          
          <el-empty v-if="notifications.length === 0" description="暂无通知" />
          
          <div v-else class="notifications-list">
            <div v-for="(notification, index) in notifications" :key="index" class="notification-item" :class="{ unread: !notification.read }">
              <div class="notification-icon" :class="notification.type">
                <el-icon><component :is="notification.icon" /></el-icon>
              </div>
              <div class="notification-content">
                <div class="notification-title">{{ notification.title }}</div>
                <div class="notification-desc">{{ notification.description }}</div>
                <div class="notification-time">{{ formatDate(notification.time) }}</div>
              </div>
              <div class="notification-actions">
                <el-button type="text" size="small" @click="markAsRead(index)">
                  {{ notification.read ? '已读' : '标记已读' }}
                </el-button>
              </div>
            </div>
          </div>
        </div>

        <!-- 编辑个人信息弹窗 -->
        <el-dialog v-model="editProfile" title="编辑个人信息" width="500px">
          <el-form :model="profileForm" label-width="100px" :rules="profileRules" ref="profileFormRef">
            <el-form-item label="用户名">
              <el-input v-model="profileForm.username" disabled></el-input>
            </el-form-item>
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="profileForm.email" placeholder="请输入邮箱"></el-input>
            </el-form-item>
            <el-form-item label="性别" prop="gender">
              <el-select v-model="profileForm.gender" placeholder="请选择性别">
                <el-option label="男" value="male"></el-option>
                <el-option label="女" value="female"></el-option>
                <el-option label="保密" value="other"></el-option>
              </el-select>
            </el-form-item>
            <el-form-item label="生日" prop="birthday">
              <el-date-picker
                v-model="profileForm.birthday"
                type="date"
                placeholder="选择日期"
                format="YYYY-MM-DD"
                value-format="YYYY-MM-DD"
              ></el-date-picker>
            </el-form-item>
            <el-form-item label="简介" prop="bio">
              <el-input
                v-model="profileForm.bio"
                type="textarea"
                placeholder="请输入个人简介"
                :rows="3"
              ></el-input>
            </el-form-item>
            <el-form-item label="所在地区" prop="location">
              <el-input v-model="profileForm.location" placeholder="请输入所在地区"></el-input>
            </el-form-item>
          </el-form>
          <template #footer>
            <el-button @click="editProfile = false">取消</el-button>
            <el-button type="primary" @click="saveProfile">保存</el-button>
          </template>
        </el-dialog>

        <!-- 账号安全 -->
        <div v-if="activeProfileTab === 'security'" class="security-section">
          <div class="section-header">
            <h2 class="section-title">账号安全</h2>
            <el-button type="primary" size="small" @click="generateSecurityReport">安全检测</el-button>
          </div>
          
          <div class="security-overview">
            <div class="security-score">
              <div class="score-circle">
                <div class="score-value">{{ securityScore }}</div>
                <div class="score-label">安全评分</div>
              </div>
              <div class="score-tips">
                <el-tag :type="securityLevel.type" size="small">{{ securityLevel.label }}</el-tag>
                <p>{{ securityLevel.description }}</p>
              </div>
            </div>
          </div>
          
          <div class="security-card">
            <div class="security-item">
              <div class="security-icon"><el-icon><Lock /></el-icon></div>
              <div class="security-content">
                <div class="security-title">密码修改</div>
                <div class="security-desc">定期修改密码可以提高账号安全性</div>
              </div>
              <el-button type="primary" plain @click="router.push('/settings')">修改密码</el-button>
            </div>
            
            <div class="security-item">
              <div class="security-icon"><el-icon><Message /></el-icon></div>
              <div class="security-content">
                <div class="security-title">邮箱绑定</div>
                <div class="security-desc">{{ userStore.email ? '已绑定邮箱' : '未绑定邮箱' }}</div>
              </div>
              <el-button type="primary" plain @click="bindEmail = true">{{ userStore.email ? '修改邮箱' : '绑定邮箱' }}</el-button>
            </div>
            
            <div class="security-item">
              <div class="security-icon"><el-icon><Message /></el-icon></div>
              <div class="security-content">
                <div class="security-title">手机号绑定</div>
                <div class="security-desc">{{ userStore.phone ? '已绑定手机号' : '未绑定手机号' }}</div>
              </div>
              <el-button type="primary" plain @click="bindPhone = true">{{ userStore.phone ? '修改手机号' : '绑定手机号' }}</el-button>
            </div>
            
            <div class="security-item">
              <div class="security-icon"><el-icon><Lock /></el-icon></div>
              <div class="security-content">
                <div class="security-title">两步验证</div>
                <div class="security-desc">{{ twoFactorEnabled ? '已开启两步验证' : '未开启两步验证' }}</div>
              </div>
              <el-button type="primary" plain @click="toggleTwoFactor">
                {{ twoFactorEnabled ? '关闭' : '开启' }}两步验证
              </el-button>
            </div>
            
            <div class="security-item">
              <div class="security-icon"><el-icon><Monitor /></el-icon></div>
              <div class="security-content">
                <div class="security-title">登录设备</div>
                <div class="security-desc">查看和管理登录设备</div>
              </div>
              <el-button type="primary" plain @click="manageDevices = true">管理设备</el-button>
            </div>
            
            <div class="security-item">
              <div class="security-icon"><el-icon><Notebook /></el-icon></div>
              <div class="security-content">
                <div class="security-title">安全日志</div>
                <div class="security-desc">查看账号的安全操作记录</div>
              </div>
              <el-button type="primary" plain @click="viewSecurityLog = true">查看日志</el-button>
            </div>
          </div>
        </div>

        <!-- 隐私设置 -->
        <div v-if="activeProfileTab === 'privacy'" class="privacy-section">
          <div class="section-header">
            <h2 class="section-title">隐私设置</h2>
          </div>
          
          <div class="privacy-card">
            <div class="privacy-item">
              <div class="privacy-content">
                <div class="privacy-title">个人信息可见性</div>
                <div class="privacy-desc">控制个人信息对其他用户的可见性</div>
              </div>
              <el-switch v-model="privacySettings.profileVisible" active-text="公开" inactive-text="私密"></el-switch>
            </div>
            
            <div class="privacy-item">
              <div class="privacy-content">
                <div class="privacy-title">借阅记录可见性</div>
                <div class="privacy-desc">控制借阅记录对其他用户的可见性</div>
              </div>
              <el-switch v-model="privacySettings.borrowVisible" active-text="公开" inactive-text="私密"></el-switch>
            </div>
            
            <div class="privacy-item">
              <div class="privacy-content">
                <div class="privacy-title">邮件通知</div>
                <div class="privacy-desc">接收系统邮件通知</div>
              </div>
              <el-switch v-model="privacySettings.emailNotifications" active-text="开启" inactive-text="关闭"></el-switch>
            </div>
            
            <div class="privacy-item">
              <div class="privacy-content">
                <div class="privacy-title">推送通知</div>
                <div class="privacy-desc">接收系统推送通知</div>
              </div>
              <el-switch v-model="privacySettings.pushNotifications" active-text="开启" inactive-text="关闭"></el-switch>
            </div>
            
            <div class="privacy-item">
              <div class="privacy-content">
                <div class="privacy-title">数据管理</div>
                <div class="privacy-desc">导出或删除个人数据</div>
              </div>
              <el-button type="primary" plain @click="manageData = true">管理数据</el-button>
            </div>
          </div>
        </div>

        <!-- 阅读偏好 -->
        <div v-if="activeProfileTab === 'preferences'" class="preferences-section">
          <div class="section-header">
            <h2 class="section-title">阅读偏好</h2>
          </div>
          
          <div class="preferences-card">
            <div class="preference-item">
              <div class="preference-title">喜欢的图书分类</div>
              <div class="preference-desc">选择您感兴趣的图书分类，我们会为您推荐相关图书</div>
              <div class="category-tags">
                <el-tag
                  v-for="category in selectedCategories"
                  :key="category"
                  closable
                  @close="removeCategory(category)"
                  class="category-tag"
                >
                  {{ category }}
                </el-tag>
                <el-button type="primary" plain size="small" @click="showCategorySelector = true">添加分类</el-button>
              </div>
            </div>
            
            <div class="preference-item">
              <div class="preference-title">阅读目标</div>
              <div class="preference-desc">设置您的阅读目标，我们会帮助您跟踪进度</div>
              <el-input-number v-model="readingGoal" :min="1" :max="100" :step="1" label="每月阅读本数"></el-input-number>
            </div>
            
            <div class="preference-item">
              <div class="preference-title">推荐偏好</div>
              <div class="preference-desc">设置您的推荐偏好，获得更精准的图书推荐</div>
              <el-select v-model="recommendationType" placeholder="选择推荐类型">
                <el-option label="热门图书" value="popular"></el-option>
                <el-option label="新书推荐" value="new"></el-option>
                <el-option label="个性化推荐" value="personalized"></el-option>
              </el-select>
            </div>
          </div>
        </div>

        <!-- 修改密码弹窗 -->
        <el-dialog v-model="changePassword" title="修改密码" width="400px">
          <el-form :model="passwordForm" label-width="80px" :rules="passwordRules" ref="passwordFormRef">
            <el-form-item label="旧密码" prop="oldPassword">
              <el-input v-model="passwordForm.oldPassword" type="password" placeholder="请输入旧密码"></el-input>
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input v-model="passwordForm.newPassword" type="password" placeholder="请输入新密码"></el-input>
            </el-form-item>
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input v-model="passwordForm.confirmPassword" type="password" placeholder="请确认新密码"></el-input>
            </el-form-item>
          </el-form>
          <template #footer>
            <el-button @click="changePassword = false">取消</el-button>
            <el-button type="primary" @click="savePassword">保存修改</el-button>
          </template>
        </el-dialog>

        <!-- 绑定邮箱弹窗 -->
        <el-dialog v-model="bindEmail" title="{{ userStore.email ? '修改邮箱' : '绑定邮箱' }}" width="400px">
          <el-form :model="emailForm" label-width="80px" :rules="emailRules" ref="emailFormRef">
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
          </el-form>
          <template #footer>
            <el-button @click="bindEmail = false">取消</el-button>
            <el-button type="primary" @click="saveEmail">保存</el-button>
          </template>
        </el-dialog>

        <!-- 绑定手机号弹窗 -->
        <el-dialog v-model="bindPhone" title="{{ userStore.phone ? '修改手机号' : '绑定手机号' }}" width="400px">
          <el-form :model="phoneForm" label-width="80px" :rules="phoneRules" ref="phoneFormRef">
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
          </el-form>
          <template #footer>
            <el-button @click="bindPhone = false">取消</el-button>
            <el-button type="primary" @click="savePhone">保存</el-button>
          </template>
        </el-dialog>

        <!-- 分类选择器弹窗 -->
        <el-dialog v-model="showCategorySelector" title="选择图书分类" width="400px">
          <el-select v-model="categoryForm.categories" multiple placeholder="请选择图书分类">
            <el-option v-for="cat in allCategories" :key="cat.value" :label="cat.label" :value="cat.label"></el-option>
          </el-select>
          <template #footer>
            <el-button @click="showCategorySelector = false">取消</el-button>
            <el-button type="primary" @click="addCategories">确定</el-button>
          </template>
        </el-dialog>

        <!-- 头像上传裁剪弹窗 -->
        <el-dialog v-model="avatarUploadDialog" title="上传头像" width="600px">
          <div class="avatar-crop-container">
            <div class="crop-preview">
              <img :src="cropperImage" alt="预览" class="crop-image" />
              <div class="crop-guide">
                <div class="crop-frame"></div>
                <p class="crop-tip">请调整头像位置和大小</p>
              </div>
            </div>
          </div>
          <template #footer>
            <el-button @click="handleCropCancel">取消</el-button>
            <el-button type="primary" @click="handleCropSuccess">确定上传</el-button>
          </template>
        </el-dialog>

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
    </main>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import request from '../utils/request'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Reading, User, Setting, SwitchButton, ArrowDown, CircleCheck, CircleClose, OfficeBuilding, Collection, Document, InfoFilled, Coin, Clock, ChatDotRound, Trophy, Lock, Message, Monitor, Notebook, View, CirclePlus, WarningFilled, CheckCircle } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { CATEGORIES_WITH_ALL } from '../constants/categories'

const router = useRouter()
const userStore = useUserStore()

// 视图状态控制
const currentView = ref('home') // home, rankings, profile

// 图书详情弹窗
const showBookDetail = ref(false)
const selectedBook = ref<any>(null)


const searchKeyword = ref('')
const selectedCategory = ref('')
const isSearchFocused = ref(false)
const bookList = ref<any[]>([])
const myBorrows = ref<any[]>([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)

// 个人中心相关
const activeProfileTab = ref('borrow')
const borrowFilter = ref('all')
const historyFilter = ref('all')
const statsPeriod = ref('30days')
const editProfile = ref(false)
const profileForm = ref({
  username: '',
  email: '',
  password: ''
})



// 头像相关
const userAvatar = ref(localStorage.getItem('avatar') || '')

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
const securityLevel = computed(() => {
  const score = securityScore.value
  if (score >= 90) {
    return { type: 'success', label: '安全', description: '您的账号安全状态良好' }
  } else if (score >= 70) {
    return { type: 'warning', label: '一般', description: '建议开启两步验证提高安全性' }
  } else {
    return { type: 'danger', label: '危险', description: '您的账号存在安全风险，请立即处理' }
  }
})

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

// 隐私设置相关
const privacySettings = ref({
  profileVisible: true,
  borrowVisible: false,
  emailNotifications: true,
  pushNotifications: true
})

const manageData = ref(false)

// 阅读偏好相关
const selectedCategories = ref<string[]>([])
const readingGoal = ref(5)
const recommendationType = ref('personalized')
const showCategorySelector = ref(false)
const categoryForm = ref({
  categories: []
})

const allCategories = ref(CATEGORIES_WITH_ALL.filter(cat => cat.value !== 'all'))

// 图表引用和实例
const trendChartRef = ref(null)
const categoryChartRef = ref(null)
let trendChartInstance = null
let categoryChartInstance = null

// 计算属性
const overdueCount = computed(() => {
  return myBorrows.value.filter(record => 
    record.status === 0 && isOverdue(record.borrowTime)
  ).length
})

const returnedCount = computed(() => {
  return myBorrows.value.filter(record => record.status === 1).length
})

const sortedBorrowHistory = computed(() => {
  return myBorrows.value.sort((a, b) => {
    // 首先按状态排序，借阅中（0）排在前面，已归还（1）排在后面
    if (a.status !== b.status) {
      return a.status - b.status
    }
    // 然后按借阅时间降序排序，最新的排在前面
    return new Date(b.borrowTime).getTime() - new Date(a.borrowTime).getTime()
  })
})

const filteredBorrows = computed(() => {
  let filtered = []
  if (borrowFilter.value === 'all') {
    filtered = myBorrows.value
  } else if (borrowFilter.value === 'borrowing') {
    filtered = myBorrows.value.filter(record => record.status === 0)
  } else if (borrowFilter.value === 'returned') {
    filtered = myBorrows.value.filter(record => record.status === 1)
  } else {
    filtered = myBorrows.value
  }
  
  // 排序：借阅中排在前面，已归还排在后面，然后按时间日期排序
  return filtered.sort((a, b) => {
    // 首先按状态排序，借阅中（0）排在前面，已归还（1）排在后面
    if (a.status !== b.status) {
      return a.status - b.status
    }
    // 然后按借阅时间降序排序，最新的排在前面
    return new Date(b.borrowTime).getTime() - new Date(a.borrowTime).getTime()
  })
})

const totalBorrows = computed(() => {
  return myBorrows.value.length
})

const avgBorrowDays = computed(() => {
  const returnedBorrows = myBorrows.value.filter(record => record.status === 1 && record.returnTime)
  if (returnedBorrows.length === 0) return 0
  
  const totalDays = returnedBorrows.reduce((sum, record) => {
    const borrowDate = new Date(record.borrowTime)
    const returnDate = new Date(record.returnTime)
    const diffDays = Math.ceil((returnDate.getTime() - borrowDate.getTime()) / (1000 * 60 * 60 * 24))
    return sum + diffDays
  }, 0)
  
  return Math.round(totalDays / returnedBorrows.length)
})

const readingLevel = computed(() => {
  const level = Math.min(Math.floor(totalBorrows.value / 5) + 1, 10)
  return `Lv.${level}`
})

const borrowRank = computed(() => {
  // 模拟排名
  return Math.floor(Math.random() * 100) + 1
})

// 图书分类
import { CATEGORIES_WITH_ALL } from '../constants/categories'
const categories = ref(CATEGORIES_WITH_ALL)

// 切换视图
const switchView = (view: string) => {
  currentView.value = view
  window.scrollTo({ top: 0, behavior: 'smooth' })
  if (view === 'home') {
    fetchBooks()
  } else if (view === 'profile') {
    fetchMyBorrows()
    // 初始化个人信息表单
    profileForm.value = {
      username: userStore.username,
      email: userStore.email || '',
      password: ''
    }
  }
}




// 用户菜单指令处理
const handleUserCommand = (command: string) => {
  if (command === 'logout') {
    userStore.logout()
    currentView.value = 'home'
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

// 快速搜索
const quickSearch = (keyword: string) => {
  searchKeyword.value = keyword
  fetchBooks()
}

// 处理搜索输入
const handleSearchInput = () => {
  if (searchKeyword.value === '') {
    fetchBooks()
  }
}

// 处理分类点击 - 在首页筛选
const handleCategoryClick = (category: string) => {
  selectedCategory.value = category
  currentPage.value = 1
  fetchBooks()
}

// 获取颜色
const getCoverGradient = (id: number) => {
  const gradients = [
    'linear-gradient(135deg, #FF9A9E 0%, #FECFEF 100%)',
    'linear-gradient(135deg, #a18cd1 0%, #fbc2eb 100%)',
    'linear-gradient(135deg, #84fab0 0%, #8fd3f4 100%)',
    'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)',
    'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)',
    'linear-gradient(135deg, #fa709a 0%, #fee140 100%)'
  ];
  return gradients[id % gradients.length];
}







const fetchBooks = async () => {
  try {
    const res: any = await request.get('/books', {
      params: {
        page: currentPage.value,
        size: pageSize.value,
        keyword: searchKeyword.value,
        category: selectedCategory.value
      }
    })
    bookList.value = res.data.records
    total.value = res.data.total
  } catch (error) {
    console.error(error)
  }
}

const fetchMyBorrows = async () => {
  if (!userStore.isLoggedIn) return
  try {
    const res: any = await request.get('/borrow/my')
    myBorrows.value = res.data
  } catch (error) {
    console.error(error)
  }
}

const handlePageChange = (page: number) => {
  currentPage.value = page
  fetchBooks()
}

const handleCardClick = (book: any) => {
  selectedBook.value = book
  showBookDetail.value = true
}

const handleBorrowFromDetail = () => {
  if (!selectedBook.value) return
  showBookDetail.value = false
  handleBorrow(selectedBook.value)
}

const handleBorrow = (book: any) => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('亲，请先登录后再进行借阅')
    router.push('/login')
    return
  }
  
  ElMessageBox.confirm(`确认借阅《${book.title}》吗？`, '借阅确认', {
    confirmButtonText: '确定借阅',
    cancelButtonText: '取消',
    type: 'warning',
    center: true
  }).then(async () => {
    try {
      await request.post(`/borrow/${book.id}`)
      ElMessage.success('借阅成功')
      fetchBooks()
      if (currentView.value === 'profile') fetchMyBorrows()
    } catch (error) {
    }
  })
}

const handleReturn = (record: any) => {
  ElMessageBox.confirm(`确认归还《${record.bookTitle}》吗？`, '归还确认', {
    confirmButtonText: '确定归还',
    cancelButtonText: '取消',
    type: 'success',
    center: true
  }).then(async () => {
    try {
      await request.post(`/borrow/return/${record.id}`)
      ElMessage.success('归还成功')
      fetchMyBorrows()
      fetchBooks()
    } catch (error) {
      ElMessage.error('归还失败，请稍后重试')
    }
  })
}

const isOverdue = (borrowTime: string) => {
  const borrowDate = new Date(borrowTime)
  const now = new Date()
  const diffDays = Math.floor((now.getTime() - borrowDate.getTime()) / (1000 * 60 * 60 * 24))
  return diffDays > 30
}

const formatDate = (date: string) => {
  if (!date || date === '未归还') return date
  const d = new Date(date)
  return d.toLocaleDateString()
}



// 个人信息相关
const saveProfile = () => {
  // 保存个人信息逻辑
  ElMessage.success('个人信息已更新')
  editProfile.value = false
}

// 密码修改相关
const savePassword = () => {
  // 保存密码逻辑
  ElMessage.success('密码已修改')
  changePassword.value = false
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
  bindEmail.value = false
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
  bindPhone.value = false
}

// 分类相关
const addCategories = () => {
  // 添加分类逻辑
  selectedCategories.value.push(...categoryForm.value.categories)
  selectedCategories.value = [...new Set(selectedCategories.value)]
  showCategorySelector.value = false
}

const removeCategory = (category: string) => {
  // 移除分类逻辑
  const index = selectedCategories.value.indexOf(category)
  if (index > -1) {
    selectedCategories.value.splice(index, 1)
  }
}

// 头像相关
const handleAvatarChange = () => {
  // 处理头像变化逻辑
  avatarUploadDialog.value = true
}

const beforeAvatarUpload = () => {
  // 头像上传前处理逻辑
  return true
}

const handleCropSuccess = () => {
  // 头像裁剪成功逻辑
  ElMessage.success('头像上传成功')
  avatarUploadDialog.value = false
}

const handleCropCancel = () => {
  // 取消头像裁剪逻辑
  avatarUploadDialog.value = false
}

// 安全相关
const generateSecurityReport = () => {
  // 生成安全报告逻辑
  ElMessage.success('安全报告已生成')
}

const toggleTwoFactor = () => {
  // 切换两步验证逻辑
  twoFactorEnabled.value = !twoFactorEnabled.value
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

// 初始化图表
const initCharts = () => {
  console.log('开始初始化图表')
  console.log('trendChartRef.value:', trendChartRef.value)
  console.log('categoryChartRef.value:', categoryChartRef.value)
  
  // 初始化借阅趋势图表
  if (trendChartRef.value) {
    try {
      trendChartInstance = echarts.init(trendChartRef.value)
      console.log('借阅趋势图表初始化成功')
      
      const trendOption = {
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            type: 'shadow'
          }
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          containLabel: true
        },
        xAxis: [
          {
            type: 'category',
            data: ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月', '9月', '10月', '11月', '12月'],
            axisLabel: {
              color: '#666'
            }
          }
        ],
        yAxis: [
          {
            type: 'value',
            axisLabel: {
              color: '#666'
            }
          }
        ],
        series: [
          {
            name: '借阅量',
            type: 'bar',
            data: [2, 3, 5, 4, 6, 8, 7, 9, 10, 8, 12, 15],
            itemStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                {
                  offset: 0,
                  color: '#FF7A2F'
                },
                {
                  offset: 1,
                  color: '#FFB77D'
                }
              ]),
              borderRadius: [4, 4, 0, 0]
            },
            emphasis: {
              itemStyle: {
                shadowBlur: 10,
                shadowOffsetX: 0,
                shadowColor: 'rgba(255, 122, 47, 0.5)'
              }
            }
          }
        ]
      }
      
      trendChartInstance.setOption(trendOption)
      console.log('借阅趋势图表配置成功')
    } catch (error) {
      console.error('借阅趋势图表初始化失败:', error)
    }
  }
  
  // 初始化图书分类占比图表
  if (categoryChartRef.value) {
    try {
      categoryChartInstance = echarts.init(categoryChartRef.value)
      console.log('图书分类占比图表初始化成功')
      
      const categoryOption = {
        tooltip: {
          trigger: 'item'
        },
        legend: {
          orient: 'vertical',
          left: 'left',
          textStyle: {
            color: '#666'
          }
        },
        series: [
          {
            name: '图书分类',
            type: 'pie',
            radius: '70%',
            center: ['60%', '50%'],
            data: [
              { value: 12, name: '文学' },
              { value: 8, name: '科技' },
              { value: 5, name: '历史' },
              { value: 6, name: '艺术' },
              { value: 4, name: '教育' },
              { value: 5, name: '其他' }
            ],
            emphasis: {
              itemStyle: {
                shadowBlur: 10,
                shadowOffsetX: 0,
                shadowColor: 'rgba(0, 0, 0, 0.5)'
              }
            },
            itemStyle: {
              borderRadius: 4,
              borderColor: '#fff',
              borderWidth: 2
            },
            color: [
              '#FF7A2F',
              '#FF9A4D',
              '#FFB77D',
              '#FFCEAA',
              '#FFE4C7',
              '#FFF6E5'
            ]
          }
        ]
      }
      
      categoryChartInstance.setOption(categoryOption)
      console.log('图书分类占比图表配置成功')
    } catch (error) {
      console.error('图书分类占比图表初始化失败:', error)
    }
  }
}

// 图表 resize 方法
const handleResize = () => {
  trendChartInstance?.resize()
  categoryChartInstance?.resize()
}

// 销毁图表
const destroyCharts = () => {
  trendChartInstance?.dispose()
  categoryChartInstance?.dispose()
}

// 初始化
onMounted(() => {
  fetchBooks()
  if (userStore.isLoggedIn) {
    fetchMyBorrows()
  }
  
  // 延迟初始化图表，确保DOM已渲染
  setTimeout(() => {
    initCharts()
  }, 1000)
  
  // 监听窗口大小变化
  window.addEventListener('resize', handleResize)
})

// 销毁
onUnmounted(() => {
  // 移除事件监听
  window.removeEventListener('resize', handleResize)
  // 销毁图表
  destroyCharts()
})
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

/* 中间导航菜单已移除 */

/* Banner轮播图样式 */
.banner-section {
  max-width: 1200px;
  margin: 20px auto;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.banner-item {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 200px;
  background: #f0f2f5;
  font-size: 24px;
  font-weight: bold;
  color: #666;
}

/* 导航标签页样式 */
.nav-tab.active {
  background: #1890ff;
  color: #fff;
}

/* 搜索栏样式 */
.search-section {
  max-width: 1200px;
  margin: 20px auto;
}

.search-container {
  display: flex;
  gap: 0;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.search-input {
  flex: 1;
  padding: 12px 20px;
  border: none;
  font-size: 16px;
  outline: none;
  background: #fff;
}

.search-btn {
  padding: 12px 32px;
  background: #1890ff;
  color: #fff;
  border: none;
  font-size: 16px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s;
}

.search-btn:hover {
  background: #40a9ff;
  transform: translateY(-1px);
}

.nav-item.active::after {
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

.register-btn {
  background: #fff;
  color: #1890ff;
  border: none;
  cursor: pointer;
  font-size: 14px;
  padding: 8px 16px;
  border-radius: 20px;
  transition: all 0.3s;
}

.register-btn:hover {
  background: rgba(255, 255, 255, 0.9);
}

/* 热门搜索 */
.hot-searches {
  margin-top: 16px;
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 14px;
  color: #999;
}

.hot-tag {
  color: #1890ff;
  cursor: pointer;
  transition: all 0.2s;
}

.hot-tag:hover { color: #40a9ff; text-decoration: underline; }

/* 分类小标签 */
.category-tags {
  max-width: 1200px;
  margin: 20px auto;
  padding: 0 20px;
  display: flex;
  gap: 12px;
  justify-content: center;
  flex-wrap: wrap;
}

.category-tag {
  padding: 8px 20px;
  border-radius: 20px;
  background: #fff;
  color: #666;
  cursor: pointer;
  font-size: 14px;
  font-weight: 500;
  transition: all 0.3s ease;
  border: 1px solid #e0e0e0;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.category-tag:hover {
  background: #e6f7ff;
  border-color: #1890ff;
  color: #1890ff;
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(24, 144, 255, 0.15);
}

.category-tag.active {
  background: #1890ff;
  color: white;
  border-color: #1890ff;
  transform: translateY(-1px);
  box-shadow: 0 4px 16px rgba(24, 144, 255, 0.25);
}

/* 内容通用 */
.content-wrapper {
  max-width: 1200px;
  margin: 0 auto 40px;
  padding: 0 20px;
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 25px;
}

.section-title {
  font-size: 20px;
  font-weight: 700;
  color: #333;
  position: relative;
  padding-left: 12px;
}

.section-title::before {
  content: '';
  position: absolute;
  left: 0;
  top: 4px;
  bottom: 4px;
  width: 4px;
  background: #1890ff;
  border-radius: 2px;
}

/* 图书卡片 */
.book-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 20px;
}

/* 分页样式 */
.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 30px;
  padding: 20px 0;
}

.book-card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  transition: all 0.3s;
  cursor: pointer;
  border: 1px solid #f0f0f0;
  height: 100%;
  display: flex;
  flex-direction: column;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
}

.book-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 20px rgba(0,0,0,0.12);
}

.book-cover {
  height: 160px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: rgba(255,255,255,0.8);
  font-size: 40px;
  font-weight: bold;
  border-bottom: 1px solid #f0f0f0;
}

.book-info {
  padding: 15px;
  flex: 1;
  display: flex;
  flex-direction: column;
}

.book-title {
  font-size: 15px;
  margin: 0 0 8px;
  line-height: 1.4;
  height: 42px;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  color: #333;
}

.book-meta {
  font-size: 12px;
  color: #999;
  margin-bottom: 10px;
}

.book-footer {
  margin-top: auto;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.borrow-btn {
  padding: 6px 14px;
  background: #1890ff;
  color: white;
  border: none;
  border-radius: 14px;
  font-size: 12px;
  cursor: pointer;
  transition: all 0.3s;
}

.borrow-btn:hover {
  background: #40a9ff;
  transform: translateY(-1px);
}

.borrow-btn.disabled {
  background: #ccc;
  cursor: not-allowed;
  transform: none;
}

/* 个人中心视图 */
.profile-view {
  min-height: 500px;
}

.profile-header {
  background: #fff;
  padding: 30px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 25px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.03);
}

.big-avatar {
  margin-right: 20px;
}

.profile-info {
  display: flex;
  align-items: center;
}

.profile-text {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.profile-name {
  font-size: 24px;
  font-weight: 700;
  color: #333;
}

.profile-email {
  font-size: 14px;
  color: #666;
}

.profile-stats {
  display: flex;
  gap: 30px;
}

.stat-item {
  text-align: center;
}

.stat-number {
  font-size: 20px;
  font-weight: 600;
  color: #1890ff;
}

.stat-label {
  font-size: 12px;
  color: #999;
  margin-top: 4px;
}

/* 个人中心菜单 */
.profile-menu {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.03);
  margin-bottom: 25px;
}

.profile-menu-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
  margin-bottom: 8px;
}

.profile-menu-item:hover {
  background: #f5f7fa;
}

.profile-menu-item.active {
  background: #e6f7ff;
  color: #1890ff;
}

.profile-menu-item .el-icon {
  font-size: 18px;
}

/* 内容区域 */
.profile-content {
  background: #fff;
  border-radius: 12px;
  padding: 25px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.03);
}

/* 个人中心标签页 - 增加选择器优先级 */
.profile-view .profile-tabs {
  display: flex !important;
  background: #fff !important;
  border-radius: 16px !important;
  padding: 6px !important;
  margin: 20px 0 !important;
  box-shadow: 0 2px 12px rgba(0,0,0,0.08) !important;
  overflow-x: auto !important;
  scrollbar-width: none !important;
  -ms-overflow-style: none !important;
}

.profile-view .profile-tabs::-webkit-scrollbar {
  display: none !important;
}

.profile-view .profile-tabs .tab-item {
  flex: 1 !important;
  min-width: 100px !important;
  text-align: center !important;
  padding: 14px 20px !important;
  border-radius: 12px !important;
  cursor: pointer !important;
  font-weight: 500 !important;
  transition: all 0.4s cubic-bezier(0.25, 0.8, 0.25, 1) !important;
  color: #666 !important;
  position: relative !important;
  overflow: hidden !important;
  background: transparent !important;
  border: none !important;
  outline: none !important;
}

.profile-view .profile-tabs .tab-item:hover {
  background: #f5f7fa !important;
  color: #333 !important;
  transform: translateY(-1px) !important;
}

.profile-view .profile-tabs .tab-item.active {
  background: linear-gradient(135deg, #1890ff 0%, #40a9ff 100%) !important;
  color: #fff !important;
  box-shadow: 0 4px 12px rgba(24, 144, 255, 0.3) !important;
  transform: translateY(-1px) !important;
}

/* 筛选器样式 */
.filter-select {
  width: 120px;
  margin-left: 12px;
}

/* 书架部分 */
.shelf-section {
  background: #fff;
  border-radius: 12px;
  padding: 25px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.03);
}

/* 书架网格 - 增加选择器优先级 */
.profile-view .shelf-section .shelf-grid {
  display: grid !important;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr)) !important;
  gap: 20px !important;
  margin-top: 20px !important;
}

/* 书架卡片 - 增加选择器优先级 */
.profile-view .shelf-section .shelf-card {
  background: #fff !important;
  border-radius: 12px !important;
  box-shadow: 0 4px 12px rgba(0,0,0,0.05) !important;
  overflow: hidden !important;
  transition: all 0.3s !important;
  border: 1px solid #f0f0f0 !important;
  margin: 0 !important;
}

.profile-view .shelf-section .shelf-card:hover {
  transform: translateY(-3px) !important;
  box-shadow: 0 8px 20px rgba(0,0,0,0.1) !important;
}

/* 书架状态条 - 增加选择器优先级 */
.profile-view .shelf-section .shelf-card .shelf-status-bar {
  display: flex !important;
  justify-content: space-between !important;
  align-items: center !important;
  padding: 10px 16px !important;
  background: linear-gradient(135deg, #1890ff 0%, #40a9ff 100%) !important;
  color: #fff !important;
  margin: 0 !important;
}

.profile-view .shelf-section .shelf-card .shelf-status-bar.returned {
  background: linear-gradient(135deg, #52c41a 0%, #73d13d 100%) !important;
}

.profile-view .shelf-section .shelf-card .status-text {
  font-size: 14px !important;
  font-weight: 500 !important;
  margin: 0 !important;
}

.profile-view .shelf-section .shelf-card .shelf-status-indicator {
  width: 12px !important;
  height: 12px !important;
  border-radius: 50% !important;
  background: rgba(255, 255, 255, 0.8) !important;
  animation: pulse 2s infinite !important;
}

@keyframes pulse {
  0% {
    transform: scale(0.8) !important;
    opacity: 0.7 !important;
  }
  50% {
    transform: scale(1.2) !important;
    opacity: 1 !important;
  }
  100% {
    transform: scale(0.8) !important;
    opacity: 0.7 !important;
  }
}

/* 图表容器样式 */
.profile-view .stats-section .chart-card {
  margin-bottom: 30px !important;
}

.profile-view .stats-section .chart-title {
  font-size: 18px !important;
  font-weight: 600 !important;
  color: #333 !important;
  margin-bottom: 20px !important;
}

.profile-view .stats-section .chart-container {
  width: 100% !important;
  height: 400px !important;
  margin-top: 20px !important;
  background-color: #fafafa !important;
  border-radius: 8px !important;
  padding: 20px !important;
}

/* 借阅历史网格和卡片样式 */
.profile-view .history-section .shelf-grid {
  display: grid !important;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr)) !important;
  gap: 20px !important;
  margin-top: 20px !important;
}

.profile-view .history-section .shelf-card {
  background: #fff !important;
  border-radius: 12px !important;
  box-shadow: 0 4px 12px rgba(0,0,0,0.05) !important;
  overflow: hidden !important;
  transition: all 0.3s !important;
  border: 1px solid #f0f0f0 !important;
  margin: 0 !important;
}

.profile-view .history-section .shelf-card:hover {
  transform: translateY(-3px) !important;
  box-shadow: 0 8px 20px rgba(0,0,0,0.1) !important;
}

.profile-view .history-section .shelf-card .shelf-status-bar {
  display: flex !important;
  justify-content: space-between !important;
  align-items: center !important;
  padding: 10px 16px !important;
  background: linear-gradient(135deg, #1890ff 0%, #40a9ff 100%) !important;
  color: #fff !important;
  margin: 0 !important;
}

.profile-view .history-section .shelf-card .shelf-status-bar.returned {
  background: linear-gradient(135deg, #52c41a 0%, #73d13d 100%) !important;
}

.profile-view .history-section .shelf-card .status-text {
  font-size: 14px !important;
  font-weight: 500 !important;
  margin: 0 !important;
}

.profile-view .history-section .shelf-card .shelf-status-indicator {
  width: 12px !important;
  height: 12px !important;
  border-radius: 50% !important;
  background: rgba(255, 255, 255, 0.8) !important;
  animation: pulse 2s infinite !important;
}

.profile-view .history-section .shelf-card .shelf-card-body {
  padding: 20px !important;
  display: flex !important;
  gap: 16px !important;
  margin: 0 !important;
}

.profile-view .history-section .shelf-card .shelf-book-cover {
  width: 80px !important;
  height: 100px !important;
  border-radius: 8px !important;
  display: flex !important;
  align-items: center !important;
  justify-content: center !important;
  color: rgba(255, 255, 255, 0.9) !important;
  font-size: 32px !important;
  flex-shrink: 0 !important;
  margin: 0 !important;
}

.profile-view .history-section .shelf-card .shelf-book-info {
  flex: 1 !important;
  display: flex !important;
  flex-direction: column !important;
  gap: 10px !important;
  margin: 0 !important;
}

.profile-view .history-section .shelf-card .shelf-book-title {
  font-size: 16px !important;
  font-weight: 600 !important;
  color: #333 !important;
  line-height: 1.4 !important;
  overflow: hidden !important;
  display: -webkit-box !important;
  -webkit-line-clamp: 2 !important;
  -webkit-box-orient: vertical !important;
  margin: 0 !important;
}

.profile-view .history-section .shelf-card .shelf-book-meta {
  display: flex !important;
  flex-direction: column !important;
  gap: 6px !important;
  margin: 0 !important;
}

.profile-view .history-section .shelf-card .shelf-book-time {
  font-size: 12px !important;
  color: #666 !important;
  margin: 0 !important;
}

.profile-view .history-section .shelf-card .shelf-book-time.overdue {
  color: #f56c6c !important;
  font-weight: 500 !important;
}

.profile-view .history-section .shelf-card .shelf-card-footer {
  padding: 0 20px 20px !important;
  margin: 0 !important;
}

.profile-view .history-section .shelf-card .return-btn-full {
  width: 100% !important;
  border-radius: 8px !important;
  padding: 8px 16px !important;
  font-weight: 500 !important;
  transition: all 0.3s !important;
  margin: 0 !important;
}

/* 书架卡片内容 - 增加选择器优先级 */
.profile-view .shelf-section .shelf-card .shelf-card-body {
  padding: 20px !important;
  display: flex !important;
  gap: 16px !important;
  margin: 0 !important;
}

/* 书架图书封面 - 增加选择器优先级 */
.profile-view .shelf-section .shelf-card .shelf-book-cover {
  width: 80px !important;
  height: 100px !important;
  border-radius: 8px !important;
  display: flex !important;
  align-items: center !important;
  justify-content: center !important;
  color: rgba(255, 255, 255, 0.9) !important;
  font-size: 32px !important;
  flex-shrink: 0 !important;
  margin: 0 !important;
}

/* 书架图书信息 - 增加选择器优先级 */
.profile-view .shelf-section .shelf-card .shelf-book-info {
  flex: 1 !important;
  display: flex !important;
  flex-direction: column !important;
  gap: 10px !important;
  margin: 0 !important;
}

/* 书架图书标题 - 增加选择器优先级 */
.profile-view .shelf-section .shelf-card .shelf-book-title {
  font-size: 16px !important;
  font-weight: 600 !important;
  color: #333 !important;
  line-height: 1.4 !important;
  overflow: hidden !important;
  display: -webkit-box !important;
  -webkit-line-clamp: 2 !important;
  -webkit-box-orient: vertical !important;
  margin: 0 !important;
}

/* 书架图书元信息 - 增加选择器优先级 */
.profile-view .shelf-section .shelf-card .shelf-book-meta {
  display: flex !important;
  flex-direction: column !important;
  gap: 6px !important;
  margin: 0 !important;
}

/* 书架图书时间 - 增加选择器优先级 */
.profile-view .shelf-section .shelf-card .shelf-book-time {
  font-size: 12px !important;
  color: #666 !important;
  margin: 0 !important;
}

/* 逾期样式 - 增加选择器优先级 */
.profile-view .shelf-section .shelf-card .shelf-book-time.overdue {
  color: #f56c6c !important;
  font-weight: 500 !important;
}

/* 书架卡片底部 - 增加选择器优先级 */
.profile-view .shelf-section .shelf-card .shelf-card-footer {
  padding: 0 20px 20px !important;
  margin: 0 !important;
}

/* 归还按钮 - 增加选择器优先级 */
.profile-view .shelf-section .shelf-card .return-btn-full {
  width: 100% !important;
  border-radius: 8px !important;
  padding: 8px 16px !important;
  font-weight: 500 !important;
  transition: all 0.3s !important;
  margin: 0 !important;
}

.profile-view .shelf-section .shelf-card .return-btn-full:hover:not(.el-button--disabled) {
  transform: translateY(-1px) !important;
  box-shadow: 0 4px 12px rgba(0,0,0,0.15) !important;
}

/* 借阅历史部分 - 增加选择器优先级 */
.profile-view .history-section {
  background: #fff !important;
  border-radius: 12px !important;
  padding: 25px !important;
  box-shadow: 0 4px 12px rgba(0,0,0,0.03) !important;
  margin: 0 !important;
}

/* 借阅历史网格 - 增加选择器优先级 */
.profile-view .history-section .history-grid {
  display: grid !important;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr)) !important;
  gap: 20px !important;
  margin-top: 20px !important;
  margin: 0 !important;
}

/* 借阅历史卡片 - 增加选择器优先级 */
.profile-view .history-section .history-card {
  background: #fff !important;
  border-radius: 12px !important;
  box-shadow: 0 4px 12px rgba(0,0,0,0.05) !important;
  overflow: hidden !important;
  transition: all 0.3s !important;
  border: 1px solid #f0f0f0 !important;
  margin: 0 !important;
}

.profile-view .history-section .history-card:hover {
  transform: translateY(-3px) !important;
  box-shadow: 0 8px 20px rgba(0,0,0,0.1) !important;
}

/* 借阅历史卡片内容 - 增加选择器优先级 */
.profile-view .history-section .history-card .history-card-body {
  padding: 20px !important;
  display: flex !important;
  gap: 16px !important;
  margin: 0 !important;
}

/* 借阅历史图书封面 - 增加选择器优先级 */
.profile-view .history-section .history-card .history-book-cover {
  width: 80px !important;
  height: 100px !important;
  border-radius: 8px !important;
  display: flex !important;
  align-items: center !important;
  justify-content: center !important;
  color: rgba(255, 255, 255, 0.9) !important;
  font-size: 32px !important;
  flex-shrink: 0 !important;
  margin: 0 !important;
}

/* 借阅历史图书信息 - 增加选择器优先级 */
.profile-view .history-section .history-card .history-book-info {
  flex: 1 !important;
  display: flex !important;
  flex-direction: column !important;
  gap: 10px !important;
  margin: 0 !important;
}

/* 借阅历史图书标题 - 增加选择器优先级 */
.profile-view .history-section .history-card .history-book-title {
  font-size: 16px !important;
  font-weight: 600 !important;
  color: #333 !important;
  line-height: 1.4 !important;
  overflow: hidden !important;
  display: -webkit-box !important;
  -webkit-line-clamp: 2 !important;
  -webkit-box-orient: vertical !important;
  margin: 0 !important;
}

/* 借阅历史图书时间 - 增加选择器优先级 */
.profile-view .history-section .history-card .history-book-time {
  font-size: 12px !important;
  color: #666 !important;
  margin: 0 !important;
}

/* 借阅历史图书状态 - 增加选择器优先级 */
.profile-view .history-section .history-card .history-book-status {
  font-size: 12px !important;
  font-weight: 500 !important;
  padding: 4px 12px !important;
  border-radius: 12px !important;
  align-self: flex-start !important;
  margin-top: 4px !important;
  margin: 0 !important;
}

.profile-view .history-section .history-card .history-book-status.returned {
  background: #f0f9ff !important;
  color: #1890ff !important;
}

.profile-view .history-section .history-card .history-book-status:not(.returned) {
  background: #f6ffed !important;
  color: #52c41a !important;
}

/* 表格样式 */
.el-table {
  border-radius: 12px;
  overflow: hidden;
}

.el-table__header-wrapper {
  background: #f5f7fa;
  font-weight: 600;
}

.el-table__body-wrapper {
  background: #fff;
}

/* 阅读统计部分 */
.stats-section {
  background: #fff;
  border-radius: 12px;
  padding: 25px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.03);
}

/* 统计网格 */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
  margin-bottom: 25px;
}

/* 统计卡片 */
.stats-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.03);
  text-align: center;
  transition: all 0.3s;
  border: 1px solid #f0f0f0;
  display: flex;
  align-items: center;
  gap: 16px;
}

.stats-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 20px rgba(0,0,0,0.08);
}

/* 统计卡片图标 */
.stats-card-icon {
  font-size: 32px;
  color: #1890ff;
  width: 50px;
  height: 50px;
  border-radius: 50%;
  background: #e6f7ff;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

/* 统计卡片内容 */
.stats-card-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

/* 统计卡片数值 */
.stats-card-value {
  font-size: 28px;
  font-weight: 700;
  color: #333;
}

/* 统计卡片标签 */
.stats-card-label {
  font-size: 14px;
  color: #666;
}

/* 统计图表 */
.stats-chart {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.03);
  height: 300px;
  margin-top: 20px;
}

/* 通知中心部分 */
.notifications-section {
  background: #fff;
  border-radius: 12px;
  padding: 25px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.03);
}

/* 通知列表 */
.notifications-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-top: 20px;
}

/* 通知项 */
.notification-item {
  display: flex;
  align-items: flex-start;
  gap: 16px;
  padding: 16px;
  border-radius: 8px;
  transition: all 0.3s;
  border: 1px solid #f0f0f0;
  position: relative;
}

.notification-item:hover {
  background: #fafafa;
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(0,0,0,0.05);
}

/* 未读通知 */
.notification-item.unread {
  background: #e6f7ff;
  border-color: #91d5ff;
}

/* 通知图标 */
.notification-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  margin-top: 2px;
}

.notification-icon.warning {
  background: #fff2e8;
  color: #fa8c16;
}

.notification-icon.success {
  background: #f6ffed;
  color: #52c41a;
}

.notification-icon.info {
  background: #e6f7ff;
  color: #1890ff;
}

.notification-icon.error {
  background: #fff2f0;
  color: #f5222d;
}

/* 通知内容 */
.notification-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

/* 通知标题 */
.notification-title {
  font-weight: 600;
  color: #333;
  font-size: 15px;
}

/* 通知描述 */
.notification-desc {
  font-size: 13px;
  color: #666;
  line-height: 1.4;
}

/* 通知时间 */
.notification-time {
  font-size: 12px;
  color: #999;
}

/* 通知操作 */
.notification-actions {
  display: flex;
  align-items: flex-start;
  gap: 8px;
}

/* 账号安全部分 */
.security-section {
  background: #fff;
  border-radius: 12px;
  padding: 25px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.03);
}

/* 安全概览 */
.security-overview {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  padding: 30px;
  color: #fff;
  margin-bottom: 25px;
}

/* 安全评分 */
.security-score {
  display: flex;
  align-items: center;
  gap: 30px;
  flex-wrap: wrap;
}

/* 评分圆圈 */
.score-circle {
  width: 120px;
  height: 120px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.2);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  backdrop-filter: blur(10px);
  border: 2px solid rgba(255, 255, 255, 0.3);
}

/* 评分数值 */
.score-value {
  font-size: 36px;
  font-weight: 700;
  color: #fff;
}

/* 评分标签 */
.score-label {
  font-size: 14px;
  opacity: 0.9;
  margin-top: 4px;
}

/* 评分提示 */
.score-tips {
  flex: 1;
  min-width: 200px;
}

/* 安全卡片 */
.security-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.03);
  border: 1px solid #f0f0f0;
}

/* 安全项 */
.security-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 0;
  border-bottom: 1px solid #f0f0f0;
}

.security-item:last-child {
  border-bottom: none;
}

/* 安全图标 */
.security-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: #f0f9ff;
  color: #1890ff;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  margin-right: 16px;
}

/* 安全内容 */
.security-content {
  flex: 1;
  display: flex;
  align-items: center;
}

/* 安全标题 */
.security-title {
  font-weight: 500;
  color: #333;
  margin-bottom: 4px;
}

/* 安全描述 */
.security-desc {
  font-size: 12px;
  color: #999;
}

/* 按钮样式 */
.el-button {
  border-radius: 8px;
  padding: 6px 16px;
  transition: all 0.3s;
}

.el-button:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(0,0,0,0.15);
}

/* 卡片样式 */
.card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.03);
  margin-bottom: 20px;
  transition: all 0.3s;
}

.card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(0,0,0,0.08);
}

/* 标签页内容区域 */
.info-section,
.history-section,
.stats-section,
.notifications-section,
.security-section,
.privacy-section,
.preferences-section {
  background: #fff;
  border-radius: 12px;
  padding: 25px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.03);
}

/* 列表项样式 */
.list-item {
  padding: 15px 0;
  border-bottom: 1px solid #f0f0f0;
  transition: all 0.2s;
}

.list-item:hover {
  background: #fafafa;
  padding-left: 10px;
  border-radius: 8px;
}

/* 标题样式 */
.section-title {
  font-size: 20px;
  font-weight: 700;
  color: #333;
  margin-bottom: 20px;
  position: relative;
  padding-left: 12px;
}

.section-title::before {
  content: '';
  position: absolute;
  left: 0;
  top: 4px;
  bottom: 4px;
  width: 4px;
  background: #1890ff;
  border-radius: 2px;
}

/* 表单样式 */
.form-row {
  margin-bottom: 20px;
}

.form-label {
  display: block;
  font-weight: 500;
  color: #333;
  margin-bottom: 8px;
  font-size: 14px;
}

.form-input {
  width: 100%;
  padding: 10px 12px;
  border: 1px solid #dcdfe6;
  border-radius: 6px;
  font-size: 14px;
  transition: border-color 0.2s;
}

.form-input:focus {
  outline: none;
  border-color: #1890ff;
  box-shadow: 0 0 0 2px rgba(24, 144, 255, 0.2);
}

/* 统计卡片 */
.stats-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.03);
  text-align: center;
  transition: all 0.3s;
  border: 1px solid #f0f0f0;
}

.stats-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 20px rgba(0,0,0,0.08);
}

.stats-card-title {
  font-size: 14px;
  color: #666;
  margin-bottom: 12px;
}

.stats-card-value {
  font-size: 28px;
  font-weight: 700;
  color: #1890ff;
}

/* 通知项 */
.notification-item {
  padding: 16px;
  border-bottom: 1px solid #f0f0f0;
  transition: all 0.2s;
  border-radius: 8px;
  margin-bottom: 8px;
}

.notification-item:hover {
  background: #fafafa;
  transform: translateY(-1px);
}

.notification-item.unread {
  background: #e6f7ff;
  border-left: 4px solid #1890ff;
}

/* 安全设置项 */
.security-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  border-bottom: 1px solid #f0f0f0;
}

.security-item:last-child {
  border-bottom: none;
}

.security-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.security-title {
  font-weight: 500;
  color: #333;
}

.security-desc {
  font-size: 12px;
  color: #999;
}

/* 隐私设置项 */
.privacy-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 0;
  border-bottom: 1px solid #f0f0f0;
}

.privacy-item:last-child {
  border-bottom: none;
}

/* 阅读偏好项 */
.preference-item {
  margin-bottom: 20px;
}

.preference-label {
  font-weight: 500;
  color: #333;
  margin-bottom: 10px;
  display: block;
}

/* 头像上传 */
.avatar-uploader {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 20px;
}

.avatar-uploader .el-avatar {
  cursor: pointer;
  transition: all 0.3s;
}

.avatar-uploader .el-avatar:hover {
  transform: scale(1.05);
  box-shadow: 0 4px 12px rgba(0,0,0,0.15);
}

/* 信息项 */
.info-item {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
  padding: 12px;
  border-radius: 8px;
  background: #f5f7fa;
}

.info-item .el-icon {
  color: #1890ff;
  font-size: 18px;
  width: 24px;
  text-align: center;
}

.info-label {
  font-weight: 500;
  color: #666;
  width: 80px;
}

.info-value {
  color: #333;
  flex: 1;
}

/* 头部操作按钮 */
.header-actions {
  display: flex;
  gap: 12px;
  align-items: center;
}

/* 头像上传 */
.avatar-uploader {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.avatar-uploader:hover .avatar {
  transform: scale(1.05);
  box-shadow: 0 4px 12px rgba(0,0,0,0.15);
}

.avatar {
  border: 3px solid #fff;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
  transition: all 0.3s;
}

.avatar-upload-text {
  font-size: 12px;
  color: #666;
  margin-top: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.avatar-upload-text:hover {
  color: #1890ff;
}

/* 信息卡片 */
.info-card {
  background: #f5f7fa;
  border-radius: 12px;
  padding: 25px;
  margin-top: 20px;
}

/* 隐私设置部分 */
.privacy-section {
  background: #fff;
  border-radius: 12px;
  padding: 25px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.03);
}

/* 隐私设置卡片 */
.privacy-card {
  background: #f5f7fa;
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 20px;
}

/* 隐私设置标题 */
.privacy-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin-bottom: 16px;
}

/* 阅读偏好部分 */
.preferences-section {
  background: #fff;
  border-radius: 12px;
  padding: 25px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.03);
}

/* 阅读偏好卡片 */
.preferences-card {
  background: #f5f7fa;
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 20px;
}

/* 阅读偏好标题 */
.preferences-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin-bottom: 16px;
}

/* 阅读偏好项 */
.preference-item {
  margin-bottom: 20px;
}

/* 阅读偏好标签 */
.preference-label {
  font-weight: 500;
  color: #333;
  margin-bottom: 10px;
  display: block;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .profile-tabs {
    justify-content: flex-start;
  }
  
  .tab-item {
    flex: none;
    margin-right: 8px;
    min-width: auto;
    padding: 10px 16px;
  }
  
  .tab-item:last-child {
    margin-right: 0;
  }
  
  .shelf-section,
  .info-section,
  .history-section,
  .stats-section,
  .notifications-section,
  .security-section,
  .privacy-section,
  .preferences-section {
    padding: 15px;
  }
  
  .section-title {
    font-size: 18px;
  }
  
  .filter-select {
    width: 100%;
    margin-left: 0;
    margin-top: 12px;
  }
  
  .security-item,
  .privacy-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
    text-align: left;
  }
}

/* 借阅记录表格 */
.borrow-table {
  width: 100%;
}

.borrow-table .el-table__header-wrapper {
  font-weight: 600;
}

/* 统计卡片 */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
  margin-bottom: 25px;
}

.stat-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.03);
  text-align: center;
  border: 1px solid #f0f0f0;
}

.stat-card-icon {
  font-size: 32px;
  margin-bottom: 12px;
}

.stat-card-title {
  font-size: 14px;
  color: #666;
  margin-bottom: 8px;
}

.stat-card-value {
  font-size: 28px;
  font-weight: 700;
  color: #1890ff;
}

/* 通知列表 */
.notification-item {
  padding: 16px;
  border-bottom: 1px solid #f0f0f0;
  transition: all 0.2s;
}

.notification-item:hover {
  background: #fafafa;
}

.notification-item.unread {
  background: #f0f9ff;
  border-left: 4px solid #1890ff;
}

.notification-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.notification-title {
  font-weight: 600;
  color: #333;
}

.notification-time {
  font-size: 12px;
  color: #999;
}

.notification-content {
  font-size: 14px;
  color: #666;
  line-height: 1.5;
}

/* 个人信息表单 */
.profile-form {
  max-width: 600px;
}

.form-row {
  margin-bottom: 20px;
}

.form-label {
  display: block;
  font-weight: 500;
  color: #333;
  margin-bottom: 8px;
  font-size: 14px;
}

.form-input {
  width: 100%;
  padding: 10px 12px;
  border: 1px solid #dcdfe6;
  border-radius: 6px;
  font-size: 14px;
  transition: border-color 0.2s;
}

.form-input:focus {
  outline: none;
  border-color: #1890ff;
}

.form-textarea {
  width: 100%;
  padding: 10px 12px;
  border: 1px solid #dcdfe6;
  border-radius: 6px;
  font-size: 14px;
  resize: vertical;
  min-height: 100px;
  transition: border-color 0.2s;
}

.form-textarea:focus {
  outline: none;
  border-color: #1890ff;
}

/* 按钮样式 */
.save-btn {
  background: #1890ff;
  color: #fff;
  border: none;
  padding: 10px 24px;
  border-radius: 6px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s;
}

.save-btn:hover {
  background: #40a9ff;
}

.cancel-btn {
  background: #f5f7fa;
  color: #606266;
  border: 1px solid #dcdfe6;
  padding: 10px 24px;
  border-radius: 6px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s;
  margin-left: 12px;
}

.cancel-btn:hover {
  background: #e9eef3;
}

/* 安全设置 */
.security-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  border-bottom: 1px solid #f0f0f0;
}

.security-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.security-title {
  font-weight: 500;
  color: #333;
}

.security-desc {
  font-size: 12px;
  color: #999;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .profile-header {
    flex-direction: column;
    gap: 20px;
    text-align: center;
  }
  
  .profile-info {
    flex-direction: column;
    gap: 15px;
  }
  
  .profile-stats {
    justify-content: center;
  }
  
  .stats-grid {
    grid-template-columns: 1fr;
  }
  
  .profile-menu {
    padding: 15px;
  }
  
  .profile-content {
    padding: 15px;
  }
}
</style>
