<template>
  <div class="profile-view content-wrapper">
        <!-- 头部开始 -->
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
        <!-- 头部结束 -->
         <!-- 选项卡开始 -->
        <Tabs :tabs="tabs" :activeTab="activeProfileTab" @tabChange="handleTabChange" />
        <!-- 选项卡结束 -->
        <!-- 1.我的借阅 -->
        <div v-if="activeProfileTab === 'borrow'" class="shelf-section">
          <div class="section-header">
            <h2 class="section-title">我的书架</h2>
            <div class="header-actions">
              <div class="search-container" style="margin-right: 16px; width: 200px;">
                <el-input 
                  v-model="shelfSearchKeyword" 
                  placeholder="搜索书名..." 
                  class="shelf-search-input"
                  @keyup.enter="handleShelfSearch"
                  @input="handleShelfSearch"
                >
                  <template #prefix>
                    <el-icon><Search /></el-icon>
                  </template>
                </el-input>
              </div>
              <el-select v-model="borrowFilter" class="filter-select" placeholder="筛选状态">
                <el-option label="全部" value="all"></el-option>
                <el-option label="借阅中" value="borrowing"></el-option>
                <el-option label="已逾期" value="overdue"></el-option>
                <el-option label="已归还" value="returned"></el-option>
              </el-select>
            </div>
          </div>
          
          <div class="shelf-toolbar">
            <div class="sort-options">
              <span class="sort-label">排序方式：</span>
              <el-button 
                type="text" 
                :class="{ active: shelfSortBy === 'borrowTime' }"
                @click="handleShelfSort('borrowTime')"
              >
                借阅时间
                <el-icon v-if="shelfSortBy === 'borrowTime'">
                  <ArrowDown v-if="shelfSortOrder === 'desc'" />
                  <ArrowUp v-else />
                </el-icon>
              </el-button>
              <el-button 
                type="text" 
                :class="{ active: shelfSortBy === 'title' }"
                @click="handleShelfSort('title')"
              >
                书名
                <el-icon v-if="shelfSortBy === 'title'">
                  <ArrowDown v-if="shelfSortOrder === 'desc'" />
                  <ArrowUp v-else />
                </el-icon>
              </el-button>
            </div>
          </div>
          
          <el-empty v-if="filteredBorrows.length === 0" description="您还没有借阅记录哦" />
          
          <div v-else class="shelf-table">
            <el-table :data="filteredBorrows" style="width: 100%" border stripe>
              <el-table-column prop="bookTitle" label="书名" min-width="180">
                <template #default="scope">
                  <div class="book-info">
                    <div class="book-cover-small" :style="{ background: getCoverGradient(scope.row.id) }">
                      <span class="book-cover-text">{{ scope.row.bookTitle.charAt(0) }}</span>
                    </div>
                    <span class="book-title">{{ scope.row.bookTitle }}</span>
                  </div>
                </template>
              </el-table-column>
              <el-table-column label="借阅日期" min-width="120">
                <template #default="scope">
                  {{ formatDate(scope.row.borrow_time || scope.row.borrowTime) }}
                </template>
              </el-table-column>
              <el-table-column label="归还日期" min-width="120">
                <template #default="scope">
                  <span :class="{ overdue: scope.row.status === 0 && isOverdue(scope.row.borrow_time || scope.row.borrowTime) }">
                    {{ scope.row.return_time || scope.row.returnTime ? formatDate(scope.row.return_time || scope.row.returnTime) : '未归还' }}
                  </span>
                </template>
              </el-table-column>
              <el-table-column label="状态" min-width="100">
                <template #default="scope">
                  <el-tag :type="scope.row.status === 0 ? (isOverdue(scope.row.borrow_time || scope.row.borrowTime) ? 'danger' : 'warning') : 'success'">
                    {{ scope.row.status === 0 ? (isOverdue(scope.row.borrow_time || scope.row.borrowTime) ? '已逾期' : '借阅中') : '已归还' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" min-width="80" fixed="right">
                <template #default="scope">
                  <el-button 
                    type="primary" 
                    size="small" 
                    @click="handleReturn(scope.row)"
                    :disabled="scope.row.status === 1"
                  >
                    归还
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </div>

        <!-- 2.阅读统计 -->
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

        <!-- 3.个人信息 -->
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
                <el-button type="primary" size="small" @click="router.push({
                  path: '/layout/settings',
                  query: {
                    tab: '账号设置'
                  }
                })">修改密码</el-button>
               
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

        <!-- 4.账号安全 -->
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
              <el-button type="primary" plain @click="router.push({
                path: '/layout/settings',
                query: {
                  tab: '账号设置'
                }
              })">修改密码</el-button>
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

        <!-- 5.隐私设置 -->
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
            
          </div>
        </div>

        <!-- 6.阅读偏好 -->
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
        <el-dialog v-model="bindEmail" :title="userStore.email ? '修改邮箱' : '绑定邮箱'" width="400px">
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
        <el-dialog v-model="bindPhone" :title=" userStore.phone ? '修改手机号' : '绑定手机号' " width="400px">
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
</template>

<script setup lang="ts">
import { ref, onMounted, computed, onUnmounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../../stores/user'
import request from '../../utils/request'
import { formatDate, isOverdue, getCoverGradient } from '../../utils/common'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Reading, User, Setting, SwitchButton, ArrowDown, CircleCheck, CircleClose, OfficeBuilding, Collection, Document, InfoFilled, Coin, Clock, ChatDotRound, Trophy, Lock, Message, Monitor, Notebook, View, CirclePlus, WarningFilled, CheckCircle } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { CATEGORIES_WITH_ALL } from '../../constants/categories'
import Tabs from '../../components/Tabs.vue'
import BorrowCard from '../../components/BorrowCard.vue'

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

// 书架搜索和排序
const shelfSearchKeyword = ref('')
const shelfSortBy = ref('borrowTime') // borrowTime, title
const shelfSortOrder = ref('desc') // asc, desc

// 标签页配置
const tabs = [
  { label: '我的借阅', value: 'borrow' },
  { label: '阅读统计', value: 'stats' },
  { label: '个人信息', value: 'info' },
  { label: '账号安全', value: 'security' },
  { label: '隐私设置', value: 'privacy' },
  { label: '阅读偏好', value: 'preferences' }
]

// 处理标签页切换
const handleTabChange = (value: string) => {
  activeProfileTab.value = value
}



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
    record.status === 0 && isOverdue(record.borrow_time || record.borrowTime)
  ).length
})

const returnedCount = computed(() => {
  return myBorrows.value.filter(record => record.status === 1).length
})

const sortedBorrowHistory = computed(() => {
  return myBorrows.value.sort((a, b) => {
    if (a.status !== b.status) {
      return a.status - b.status
    }
    return new Date(b.borrow_time || b.borrowTime).getTime() - new Date(a.borrow_time || a.borrowTime).getTime()
  })
})

const filteredBorrows = computed(() => {
  let filtered = []
  if (borrowFilter.value === 'all') {
    filtered = myBorrows.value
  } else if (borrowFilter.value === 'borrowing') {
    filtered = myBorrows.value.filter(record => record.status === 0 && !isOverdue(record.borrow_time || record.borrowTime))
  } else if (borrowFilter.value === 'overdue') {
    filtered = myBorrows.value.filter(record => record.status === 0 && isOverdue(record.borrow_time || record.borrowTime))
  } else if (borrowFilter.value === 'returned') {
    filtered = myBorrows.value.filter(record => record.status === 1)
  } else {
    filtered = myBorrows.value
  }
  
  // 应用搜索
  if (shelfSearchKeyword.value) {
    const keyword = shelfSearchKeyword.value.toLowerCase()
    filtered = filtered.filter(record => 
      record.bookTitle.toLowerCase().includes(keyword)
    )
  }
  
  // 应用排序
  return filtered.sort((a, b) => {
    // 首先按状态排序，借阅中（0）排在前面，已归还（1）排在后面
    if (a.status !== b.status) {
      return a.status - b.status
    }
    
    // 然后按指定字段排序
    if (shelfSortBy.value === 'borrowTime') {
      const timeA = new Date(a.borrow_time || a.borrowTime).getTime()
      const timeB = new Date(b.borrow_time || b.borrowTime).getTime()
      return shelfSortOrder.value === 'asc' ? timeA - timeB : timeB - timeA
    } else if (shelfSortBy.value === 'title') {
      const titleCompare = a.bookTitle.localeCompare(b.bookTitle, 'zh-CN', { sensitivity: 'base' })
      return shelfSortOrder.value === 'asc' ? titleCompare : -titleCompare
    }
    
    return 0
  })
})

const totalBorrows = computed(() => {
  return myBorrows.value.length
})

const avgBorrowDays = computed(() => {
  const returnedBorrows = myBorrows.value.filter(record => record.status === 1 && (record.return_time || record.returnTime))
  if (returnedBorrows.length === 0) return 0
  
  const totalDays = returnedBorrows.reduce((sum, record) => {
    const borrowDate = new Date(record.borrow_time || record.borrowTime)
    const returnDate = new Date(record.return_time || record.returnTime)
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
import { CATEGORIES_WITH_ALL } from '../../constants/categories'
const categories = ref(CATEGORIES_WITH_ALL)

// 书架搜索
const handleShelfSearch = () => {
  // 搜索逻辑会在filteredBorrows计算属性中处理
}

// 书架排序
const handleShelfSort = (sortBy: string) => {
  if (shelfSortBy.value === sortBy) {
    shelfSortOrder.value = shelfSortOrder.value === 'asc' ? 'desc' : 'asc'
  } else {
    shelfSortBy.value = sortBy
    shelfSortOrder.value = 'desc'
  }
}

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

// 获取颜色函数已移至下方，支持更灵活的参数类型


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
    console.log('My borrows raw data:', res.data)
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

// isOverdue、formatDate 和 getCoverGradient 函数已从 utils/common.ts 导入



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

// Dashboard Data
const dashboardData = ref({
  totalBooks: 0,
  totalUsers: 0,
  totalBorrows: 0,
  pendingReturns: 0,
  overdueCount: 0,
  categoryData: [],
  borrowTrend: []
})

const fetchDashboardData = async () => {
  try {
    const booksRes = await request.get('/books', { params: { page: 1, size: 1000 } })
    
    console.log('Books API Response:', booksRes);
    console.log('My Borrows:', myBorrows.value);
    
    const formattedBorrowData = myBorrows.value.map((item: any) => ({
      ...item,
      borrowTime: item.borrow_time || item.borrowTime,
      returnTime: item.return_time || item.returnTime,
      bookId: item.book_id || item.bookId
    }));
    
    const categoryMap: Record<string, number> = {};
    formattedBorrowData.forEach((item: any) => {
      const book = booksRes.data.records?.find((b: any) => b.id === item.bookId);
      const category = book?.category || '其他';
      categoryMap[category] = (categoryMap[category] || 0) + 1;
    });
    
    const categoryData = Object.entries(categoryMap).map(([name, count]) => ({
      name,
      count
    }));
    
    const borrowTrend = (() => {
      const months = ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月', '9月', '10月', '11月', '12月']
      const currentYear = new Date().getFullYear()
      const monthCounts = new Array(12).fill(0)
      
      formattedBorrowData.forEach((item: any) => {
        const borrowDate = new Date(item.borrowTime)
        if (borrowDate.getFullYear() === currentYear) {
          const month = borrowDate.getMonth()
          monthCounts[month]++
        }
      })
      
      return months.map((month, index) => ({
        date: month,
        count: monthCounts[index]
      }))
    })()
    
    console.log('Category Data:', categoryData);
    console.log('Borrow Trend:', borrowTrend);
    
    dashboardData.value = {
      totalBooks: booksRes.data.total || booksRes.data.records?.length || 0,
      totalUsers: 0,
      totalBorrows: formattedBorrowData.length,
      pendingReturns: formattedBorrowData.filter((item: any) => item.status === 0).length,
      overdueCount: formattedBorrowData.filter((item: any) => {
        if (item.status === 0) {
          const borrowDate = new Date(item.borrowTime);
          const now = new Date();
          const diffDays = Math.floor((now.getTime() - borrowDate.getTime()) / (1000 * 60 * 60 * 24));
          return diffDays > 30;
        }
        return false;
      }).length,
      categoryData,
      borrowTrend
    };
    
    setTimeout(() => {
      initCharts();
    }, 100);
  } catch (error) {
    console.error('获取仪表盘数据失败:', error);
    ElMessage.error('获取仪表盘数据失败');
  }
}

const refreshDashboard = () => {
  fetchDashboardData()
  ElMessage.success('数据已刷新')
}

const initCharts = () => {
  // 初始化图书分类图表
  if (categoryChartRef.value) {
    if (categoryChartInstance) {
      categoryChartInstance.dispose()
    }
    categoryChartInstance = echarts.init(categoryChartRef.value)
    const categoryOption = {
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
      xAxis: {
        type: 'category',
        data: dashboardData.value.categoryData.map(item => item.name),
        axisLabel: {
          interval: 0,
          rotate: 30
        }
      },
      yAxis: {
        type: 'value'
      },
      series: [
        {
          name: '图书数量',
          type: 'bar',
          data: dashboardData.value.categoryData.map(item => item.count),
          itemStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              {
                offset: 0,
                color: '#409EFF'
              },
              {
                offset: 1,
                color: '#69c0ff'
              }
            ])
          },
          barWidth: '60%'
        }
      ]
    }
    categoryChartInstance.setOption(categoryOption)
  }

  // 初始化趋势图表
  if (trendChartRef.value) {
    if (trendChartInstance) {
      trendChartInstance.dispose()
    }
    trendChartInstance = echarts.init(trendChartRef.value)
    const trendOption = {
      tooltip: {
        trigger: 'axis'
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '3%',
        containLabel: true
      },
        xAxis: {
          type: 'category',
          boundaryGap: false,
          data: dashboardData.value.borrowTrend.map(item => item.date)
        },
      yAxis: {
        type: 'value'
      },
      series: [
        {
          name: '借阅量',
          type: 'line',
          stack: 'Total',
          data: dashboardData.value.borrowTrend.map(item => item.count),
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              {
                offset: 0,
                color: 'rgba(64, 158, 255, 0.5)'
              },
              {
                offset: 1,
                color: 'rgba(64, 158, 255, 0.1)'
              }
            ])
          },
          lineStyle: {
            color: '#409EFF'
          },
          itemStyle: {
            color: '#409EFF'
          }
        }
      ]
    }
    trendChartInstance.setOption(trendOption)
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

// 监听标签页切换，重新初始化图表
watch(() => activeProfileTab.value, async (newTab) => {
  if (newTab === 'stats') {
    if (myBorrows.value.length === 0) {
      await fetchMyBorrows()
    }
    await fetchDashboardData()
    setTimeout(() => {
      initCharts()
    }, 500)
  }
})

// 初始化
onMounted(() => {
  fetchBooks()
  if (userStore.isLoggedIn) {
    fetchMyBorrows()
  }
  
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
.profile-view {
  min-height: 500px;
  position: relative;
}

.profile-view::before {
  content: '';
  position: absolute;
  top: 0;
  left: -20px;
  right: -20px;
  height: 180px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 0 0 40px 40px;
  z-index: 0;
}

.profile-header {
  background: #fff;
  padding: 30px;
  border-radius: 20px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 25px;
  box-shadow: 0 4px 20px rgba(102, 126, 234, 0.12);
  position: relative;
  z-index: 1;
}

.big-avatar {
  margin-right: 20px;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.25);
  border: 3px solid #fff;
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
  font-size: 26px;
  font-weight: 700;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.profile-role {
  display: inline-block;
  padding: 4px 12px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
  width: fit-content;
}

.profile-email {
  font-size: 14px;
  color: #666;
}

.profile-stats {
  display: flex;
  gap: 40px;
}

.stat-item {
  text-align: center;
  padding: 15px 25px;
  background: rgba(102, 126, 234, 0.06);
  border-radius: 16px;
}

.stat-num {
  font-size: 28px;
  font-weight: 700;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.stat-label {
  font-size: 13px;
  color: #666;
  margin-top: 6px;
  font-weight: 500;
}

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
  font-size: 22px;
  font-weight: 700;
  color: #333;
  position: relative;
  padding-left: 16px;
}

.section-title::before {
  content: '';
  position: absolute;
  left: 0;
  top: 4px;
  bottom: 4px;
  width: 4px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 2px;
}

.filter-select {
  width: 140px;
  margin-left: 12px;
}

.filter-select :deep(.el-input__wrapper) {
  border-radius: 12px;
}

.book-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 20px;
}

.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 30px;
  padding: 20px 0;
}

.book-card {
  background: #fff;
  border-radius: 16px;
  overflow: hidden;
  cursor: pointer;
  border: 1px solid #eee;
  height: 100%;
  display: flex;
  flex-direction: column;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.04);
}

.book-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 20px rgba(102, 126, 234, 0.12);
}

.book-cover {
  height: 160px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: rgba(255, 255, 255, 0.9);
  font-size: 40px;
  font-weight: bold;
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
  padding: 8px 18px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 14px;
  font-size: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  font-weight: 500;
}

.borrow-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.3);
}

.borrow-btn.disabled {
  background: #ccc;
  cursor: not-allowed;
  transform: none;
}

.profile-menu {
  background: #fff;
  border-radius: 20px;
  padding: 20px;
  box-shadow: 0 2px 15px rgba(102, 126, 234, 0.08);
  margin-bottom: 25px;
}

.profile-menu-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 18px;
  border-radius: 12px;
  cursor: pointer;
  margin-bottom: 8px;
  font-weight: 500;
}

.profile-menu-item:hover {
  background: rgba(102, 126, 234, 0.08);
}

.profile-menu-item.active {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
}

.profile-menu-item .el-icon {
  font-size: 18px;
}

.profile-content {
  background: #fff;
  border-radius: 20px;
  padding: 30px;
  box-shadow: 0 2px 15px rgba(102, 126, 234, 0.08);
}

/* Tabs组件已处理标签页样式 */

/* BorrowCard组件已处理借阅记录卡片样式 */

.profile-view .stats-section .chart-card {
  margin-bottom: 30px !important;
  background: #fff;
  border-radius: 16px;
  padding: 25px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.04);
}

.profile-view .stats-section .chart-title {
  font-size: 18px !important;
  font-weight: 600 !important;
  color: #333 !important;
  margin-bottom: 20px !important;
  position: relative;
  padding-left: 12px;
}

.profile-view .stats-section .chart-title::before {
  content: '';
  position: absolute;
  left: 0;
  top: 4px;
  bottom: 4px;
  width: 4px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 2px;
}

.profile-view .stats-section .chart-container {
  width: 100% !important;
  height: 400px !important;
  margin-top: 20px !important;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.02) 0%, rgba(118, 75, 162, 0.02) 100%) !important;
  border-radius: 12px !important;
  padding: 20px !important;
}

.profile-view .history-section .shelf-grid {
  display: grid !important;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr)) !important;
  gap: 24px !important;
  margin-top: 25px !important;
}

.profile-view .history-section .shelf-card {
  background: rgba(255, 255, 255, 0.98) !important;
  border-radius: 16px !important;
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.06) !important;
  overflow: hidden !important;
  transition: all 0.3s ease !important;
  border: 1px solid rgba(255, 255, 255, 0.8) !important;
  margin: 0 !important;
}

.profile-view .history-section .shelf-card:hover {
  transform: translateY(-3px) !important;
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.1) !important;
}

.profile-view .history-section .shelf-card .shelf-status-bar {
  display: flex !important;
  justify-content: space-between !important;
  align-items: center !important;
  padding: 12px 18px !important;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%) !important;
  color: #fff !important;
  margin: 0 !important;
}

.profile-view .history-section .shelf-card .shelf-status-bar.returned {
  background: linear-gradient(135deg, #52c41a 0%, #73d13d 100%) !important;
}

.profile-view .history-section .shelf-card .shelf-status-bar.overdue {
  background: linear-gradient(135deg, #ff4d4f 0%, #ff7875 100%) !important;
}

.profile-view .history-section .shelf-card .status-text {
  font-size: 14px !important;
  font-weight: 600 !important;
  margin: 0 !important;
}

.profile-view .history-section .shelf-card .shelf-status-indicator {
  width: 12px !important;
  height: 12px !important;
  border-radius: 50% !important;
  background: rgba(255, 255, 255, 0.8) !important;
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
  border-radius: 10px !important;
  display: flex !important;
  align-items: center !important;
  justify-content: center !important;
  flex-shrink: 0 !important;
  margin: 0 !important;
}

.profile-view .history-section .shelf-card .shelf-book-cover .shelf-book-cover-text {
  font-size: 32px !important;
  font-weight: bold !important;
  color: rgba(255, 255, 255, 0.9) !important;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.2) !important;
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
  border-radius: 10px !important;
  padding: 10px 18px !important;
  font-weight: 500 !important;
  margin: 0 !important;
}

.profile-view .shelf-section .shelf-card .shelf-card-body {
  padding: 20px !important;
  display: flex !important;
  gap: 16px !important;
  margin: 0 !important;
}

.profile-view .shelf-section .shelf-card .shelf-book-cover {
  width: 80px !important;
  height: 100px !important;
  border-radius: 10px !important;
  display: flex !important;
  align-items: center !important;
  justify-content: center !important;
  flex-shrink: 0 !important;
  margin: 0 !important;
}

.profile-view .shelf-section .shelf-card .shelf-book-cover .shelf-book-cover-text {
  font-size: 32px !important;
  font-weight: bold !important;
  color: rgba(255, 255, 255, 0.9) !important;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.2) !important;
}

.profile-view .shelf-section .shelf-card .shelf-book-info {
  flex: 1 !important;
  display: flex !important;
  flex-direction: column !important;
  gap: 10px !important;
  margin: 0 !important;
}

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

.profile-view .shelf-section .shelf-card .shelf-book-meta {
  display: flex !important;
  flex-direction: column !important;
  gap: 6px !important;
  margin: 0 !important;
}

.profile-view .shelf-section .shelf-card .shelf-book-time {
  font-size: 12px !important;
  color: #666 !important;
  margin: 0 !important;
}

.profile-view .shelf-section .shelf-card .shelf-book-time.overdue {
  color: #f56c6c !important;
  font-weight: 500 !important;
}

.profile-view .shelf-section .shelf-card .shelf-card-footer {
  padding: 0 20px 20px !important;
  margin: 0 !important;
}

.profile-view .shelf-section .shelf-card .return-btn-full {
  width: 100% !important;
  border-radius: 10px !important;
  padding: 10px 18px !important;
  font-weight: 500 !important;
  margin: 0 !important;
}

.profile-view .history-section {
  background: #fff !important;
  border-radius: 20px !important;
  padding: 30px !important;
  box-shadow: 0 2px 15px rgba(102, 126, 234, 0.08) !important;
  margin: 0 !important;
  position: relative;
  z-index: 1;
}

.profile-view .history-section .history-grid {
  display: grid !important;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr)) !important;
  gap: 24px !important;
  margin-top: 25px !important;
  margin: 0 !important;
}

.profile-view .history-section .history-card {
  background: #fff !important;
  border-radius: 16px !important;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.04) !important;
  overflow: hidden !important;
  border: 1px solid #eee !important;
  margin: 0 !important;
}

.profile-view .history-section .history-card:hover {
  transform: translateY(-3px) !important;
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.1) !important;
}

.profile-view .history-section .history-card .history-card-body {
  padding: 20px !important;
  display: flex !important;
  gap: 16px !important;
  margin: 0 !important;
}

.profile-view .history-section .history-card .history-book-cover {
  width: 80px !important;
  height: 100px !important;
  border-radius: 10px !important;
  display: flex !important;
  align-items: center !important;
  justify-content: center !important;
  color: rgba(255, 255, 255, 0.9) !important;
  font-size: 32px !important;
  flex-shrink: 0 !important;
  margin: 0 !important;
}

.profile-view .history-section .history-card .history-book-info {
  flex: 1 !important;
  display: flex !important;
  flex-direction: column !important;
  gap: 10px !important;
  margin: 0 !important;
}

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

.profile-view .history-section .history-card .history-book-time {
  font-size: 12px !important;
  color: #666 !important;
  margin: 0 !important;
}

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
  background: rgba(102, 126, 234, 0.1) !important;
  color: #667eea !important;
}

.profile-view .history-section .history-card .history-book-status:not(.returned) {
  background: rgba(82, 196, 26, 0.1) !important;
  color: #52c41a !important;
}

.el-table {
  border-radius: 16px;
  overflow: hidden;
}

.el-table__header-wrapper {
  background: rgba(102, 126, 234, 0.05);
  font-weight: 600;
}

.el-table__body-wrapper {
  background: #fff;
}

.stats-section {
  background: #fff;
  border-radius: 20px;
  padding: 30px;
  box-shadow: 0 2px 15px rgba(102, 126, 234, 0.08);
  position: relative;
  z-index: 1;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 24px;
  margin-bottom: 30px;
}

.stats-card {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.04);
  text-align: center;
  border: 1px solid #eee;
  display: flex;
  align-items: center;
  gap: 16px;
}

.stats-card-icon {
  font-size: 32px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  width: 56px;
  height: 56px;
  border-radius: 50%;
  background: rgba(102, 126, 234, 0.1);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stats-card-icon :deep(.el-icon) {
  color: #667eea;
  font-size: 24px;
}

.stats-card-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.stats-card-value {
  font-size: 28px;
  font-weight: 700;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.stats-card-label {
  font-size: 14px;
  color: #666;
  font-weight: 500;
}

.stats-chart {
  background: #fff;
  border-radius: 16px;
  padding: 25px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.04);
  height: 300px;
  margin-top: 25px;
}

.notifications-section {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 20px;
  padding: 30px;
  box-shadow: 0 10px 40px rgba(102, 126, 234, 0.1);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.8);
  position: relative;
  z-index: 1;
}

.notifications-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
  margin-top: 25px;
}

.notification-item {
  display: flex;
  align-items: flex-start;
  gap: 16px;
  padding: 20px;
  border-radius: 14px;
  border: 1px solid #eee;
  position: relative;
  background: #fff;
}

.notification-item.unread {
  background: rgba(102, 126, 234, 0.06);
  border-color: rgba(102, 126, 234, 0.15);
}

.notification-icon {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  margin-top: 2px;
}

.notification-icon.warning {
  background: rgba(250, 140, 22, 0.1);
  color: #fa8c16;
}

.notification-icon.success {
  background: rgba(82, 196, 26, 0.1);
  color: #52c41a;
}

.notification-icon.info {
  background: rgba(102, 126, 234, 0.1);
  color: #667eea;
}

.notification-icon.error {
  background: rgba(245, 34, 45, 0.1);
  color: #f5222d;
}

.notification-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.notification-title {
  font-weight: 600;
  color: #333;
  font-size: 15px;
}

.notification-desc {
  font-size: 13px;
  color: #666;
  line-height: 1.4;
}

.notification-time {
  font-size: 12px;
  color: #999;
}

.notification-actions {
  display: flex;
  align-items: flex-start;
  gap: 8px;
}

.security-section {
  background: #fff;
  border-radius: 20px;
  padding: 30px;
  box-shadow: 0 2px 15px rgba(102, 126, 234, 0.08);
  position: relative;
  z-index: 1;
}

.security-overview {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 16px;
  padding: 35px;
  color: #fff;
  margin-bottom: 30px;
}

.security-score {
  display: flex;
  align-items: center;
  gap: 35px;
  flex-wrap: wrap;
}

.score-circle {
  width: 130px;
  height: 130px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.2);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  border: 3px solid rgba(255, 255, 255, 0.3);
}

.score-value {
  font-size: 40px;
  font-weight: 700;
  color: #fff;
}

.score-label {
  font-size: 14px;
  opacity: 0.9;
  margin-top: 4px;
}

.score-tips {
  flex: 1;
  min-width: 200px;
}

.security-card {
  background: #fff;
  border-radius: 16px;
  padding: 25px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.04);
  border: 1px solid #eee;
}

.security-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px 0;
  border-bottom: 1px solid rgba(0, 0, 0, 0.05);
}

.security-item:last-child {
  border-bottom: none;
}

.security-icon {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  background: rgba(102, 126, 234, 0.1);
  color: #667eea;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  margin-right: 16px;
}

.security-content {
  flex: 1;
  display: flex;
  align-items: center;
}

.security-title {
  font-weight: 600;
  color: #333;
  margin-bottom: 4px;
}

.security-desc {
  font-size: 12px;
  color: #999;
}

.el-button {
  border-radius: 10px;
  padding: 8px 18px;
}

.el-button--primary {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
}

.el-button--primary:hover {
  background: linear-gradient(135deg, #5a6fd6 0%, #6a4190 100%);
}

.card {
  background: #fff;
  border-radius: 16px;
  padding: 25px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.04);
  margin-bottom: 20px;
  border: 1px solid #eee;
}

.info-section,
.history-section,
.stats-section,
.notifications-section,
.security-section,
.privacy-section,
.preferences-section {
  background: #fff;
  border-radius: 20px;
  padding: 30px;
  box-shadow: 0 2px 15px rgba(102, 126, 234, 0.08);
  position: relative;
  z-index: 1;
}

.list-item {
  padding: 16px 0;
  border-bottom: 1px solid rgba(0, 0, 0, 0.05);
}

.section-title {
  font-size: 22px;
  font-weight: 700;
  color: #333;
  margin-bottom: 25px;
  position: relative;
  padding-left: 16px;
}

.section-title::before {
  content: '';
  position: absolute;
  left: 0;
  top: 4px;
  bottom: 4px;
  width: 4px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 2px;
}

.form-row {
  margin-bottom: 24px;
}

.form-label {
  display: block;
  font-weight: 600;
  color: #333;
  margin-bottom: 10px;
  font-size: 14px;
}

.form-input {
  width: 100%;
  padding: 12px 16px;
  border: 1px solid rgba(0, 0, 0, 0.1);
  border-radius: 12px;
  font-size: 14px;
}

.form-input:focus {
  outline: none;
  border-color: #667eea;
}

.stats-card-title {
  font-size: 14px;
  color: #666;
  margin-bottom: 12px;
}

.stats-card-value {
  font-size: 28px;
  font-weight: 700;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.notification-item.unread {
  background: rgba(102, 126, 234, 0.06);
  border-left: 4px solid #667eea;
}

.security-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

/* 书架搜索和排序样式 */
.shelf-section .header-actions {
  display: flex;
  align-items: center;
  gap: 16px;
}

.shelf-search-input {
  border-radius: 8px !important;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1) !important;
  transition: all 0.3s ease !important;
}

.shelf-search-input:focus {
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.2) !important;
}

.filter-select {
  min-width: 120px !important;
  border-radius: 8px !important;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1) !important;
}

/* 书架工具栏样式 */
.shelf-toolbar {
  display: flex !important;
  justify-content: space-between !important;
  align-items: center !important;
  margin-bottom: 20px !important;
  padding: 12px 16px !important;
  background-color: #f9f9f9 !important;
  border-radius: 8px !important;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1) !important;
}

.sort-options {
  display: flex !important;
  align-items: center !important;
  gap: 12px !important;
}

.sort-label {
  font-size: 14px !important;
  color: #666 !important;
  font-weight: 500 !important;
}

.sort-options .el-button {
  font-size: 14px !important;
  color: #666 !important;
  padding: 4px 8px !important;
  border-radius: 4px !important;
  transition: all 0.3s ease !important;
}

.sort-options .el-button:hover {
  color: #409EFF !important;
  background-color: rgba(64, 158, 255, 0.1) !important;
}

.sort-options .el-button.active {
  color: #409EFF !important;
  font-weight: 600 !important;
}

/* 书架表格样式 */
.shelf-table {
  margin-top: 20px !important;
  padding-bottom: 40px !important;
}

.shelf-table .el-table {
  border-radius: 8px !important;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1) !important;
  overflow: hidden !important;
}

.shelf-table .el-table__header-wrapper th {
  background-color: #f9f9f9 !important;
  font-weight: 600 !important;
  color: #333 !important;
}

.shelf-table .el-table__body-wrapper tr:hover {
  background-color: #f5f7fa !important;
}

/* 书籍信息样式 */
.book-info {
  display: flex !important;
  align-items: center !important;
  gap: 12px !important;
}

.book-cover-small {
  width: 32px !important;
  height: 40px !important;
  border-radius: 4px !important;
  display: flex !important;
  align-items: center !important;
  justify-content: center !important;
  color: white !important;
  font-weight: 600 !important;
  font-size: 16px !important;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1) !important;
}

.book-title {
  font-size: 14px !important;
  font-weight: 500 !important;
  color: #333 !important;
  line-height: 1.4 !important;
  max-width: 120px !important;
  overflow: hidden !important;
  text-overflow: ellipsis !important;
  white-space: nowrap !important;
}

/* 逾期样式 */
.overdue {
  color: #F56C6C !important;
  font-weight: 500 !important;
}

.privacy-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 18px 0;
  border-bottom: 1px solid rgba(0, 0, 0, 0.05);
}

.privacy-item:last-child {
  border-bottom: none;
}

.preference-item {
  margin-bottom: 24px;
}

.preference-label {
  font-weight: 600;
  color: #333;
  margin-bottom: 12px;
  display: block;
}

.avatar-uploader {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 24px;
}

.avatar-uploader .el-avatar {
  cursor: pointer;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
  padding: 14px 16px;
  border-radius: 12px;
  background: rgba(102, 126, 234, 0.04);
}

.info-item .el-icon {
  color: #667eea;
  font-size: 18px;
  width: 24px;
  text-align: center;
}

.info-label {
  font-weight: 600;
  color: #666;
  width: 80px;
}

.info-value {
  color: #333;
  flex: 1;
}

.header-actions {
  display: flex;
  gap: 12px;
  align-items: center;
}

.avatar-uploader {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}

.avatar {
  border: 3px solid #fff;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.2);
}

.avatar-upload-text {
  font-size: 12px;
  color: #666;
  margin-top: 8px;
  cursor: pointer;
}

.avatar-upload-text:hover {
  color: #667eea;
}

.info-card {
  background: rgba(102, 126, 234, 0.04);
  border-radius: 16px;
  padding: 25px;
  margin-top: 25px;
}

.privacy-card {
  background: rgba(102, 126, 234, 0.04);
  border-radius: 16px;
  padding: 24px;
  margin-bottom: 24px;
}

.privacy-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin-bottom: 16px;
}

.preferences-card {
  background: rgba(102, 126, 234, 0.04);
  border-radius: 16px;
  padding: 24px;
  margin-bottom: 24px;
}

.preferences-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin-bottom: 16px;
}

.chart-section {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(400px, 1fr));
  gap: 24px;
  margin-top: 25px;
}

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
    padding: 20px;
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
    flex-wrap: wrap;
    gap: 20px;
  }
  
  .stats-grid {
    grid-template-columns: 1fr;
  }
  
  .chart-section {
    grid-template-columns: 1fr;
  }
  
  .profile-view::before {
    height: 140px;
  }
}

.borrow-table {
  width: 100%;
}

.borrow-table .el-table__header-wrapper {
  font-weight: 600;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 24px;
  margin-bottom: 30px;
}

.stat-card {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.04);
  text-align: center;
  border: 1px solid #eee;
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
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.notification-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.notification-time {
  font-size: 12px;
  color: #999;
}

.profile-form {
  max-width: 600px;
}

.form-textarea {
  width: 100%;
  padding: 12px 16px;
  border: 1px solid rgba(0, 0, 0, 0.1);
  border-radius: 12px;
  font-size: 14px;
  resize: vertical;
  min-height: 100px;
}

.form-textarea:focus {
  outline: none;
  border-color: #667eea;
}

.save-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  border: none;
  padding: 12px 28px;
  border-radius: 12px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
}

.cancel-btn {
  background: #fff;
  color: #606266;
  border: 1px solid rgba(0, 0, 0, 0.1);
  padding: 12px 28px;
  border-radius: 12px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  margin-left: 12px;
}

.cancel-btn:hover {
  background: rgba(102, 126, 234, 0.05);
}

.category-tag {
  margin-right: 8px;
  margin-bottom: 8px;
  border-radius: 12px;
}
</style>
