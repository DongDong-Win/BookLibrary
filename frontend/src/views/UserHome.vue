<template>
  <div class="app-container">
    <!-- 顶部导航栏 -->
    <header class="nav-header">
      <div class="nav-content">
        <!-- Logo -->
        <div class="logo" @click="switchView('home')">
          <span class="logo-icon">📚</span>
          <span class="logo-text">LOGO</span>
        </div>

        <!-- 右侧登录按钮 -->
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
        <!-- Banner轮播图 -->
        <div class="banner-section">
           <el-carousel height="200px" :interval="3000" arrow="hover" indicator-position="outside">
      <!-- 方式1：使用网络图片（推荐，无需额外配置） -->
      <el-carousel-item v-for="(img, index) in bannerImages" :key="index">
        <img 
          :src="img.url" 
          alt="图书馆Banner" 
          class="banner-img"
          @error="handleImgError($event)"  <!-- 图片加载失败兜底 -->
        >
      </el-carousel-item>
          </el-carousel>
        </div>
        
        <!-- 导航标签页 -->
        <div class="nav-tabs-section">
          <div class="nav-tabs-container">
            <div class="nav-tab" @click="router.push('/notice')">入馆须知</div>
            <div class="nav-tab">便民指引</div>
            <div class="nav-tab">公告</div>
            <div class="nav-tab">ai导航</div>
          </div>
        </div>
        
        <!-- 搜索栏 -->
        <div v-if="currentView === 'home'" class="search-section">
          <div class="search-container">
            <input 
              v-model="searchKeyword" 
              placeholder="搜索书名、作者或ISBN..." 
              class="search-input"
              @focus="isSearchFocused = true"
              @blur="isSearchFocused = false"
              @keyup.enter="fetchBooks"
              @input="handleSearchInput"
            />
            <button class="search-btn" @click="fetchBooks">
              搜索
            </button>
          </div>
        </div>
        
        <!-- 图书详情弹窗 -->
        <el-dialog v-model="showBookDetail" :title="selectedBook?.title" width="500px" class="book-detail-dialog">
          <div v-if="selectedBook" class="book-detail-content">
            <div class="detail-header">
              <div class="detail-cover" :style="{ background: getCoverGradient(selectedBook.id) }">
                <span class="detail-cover-text">{{ selectedBook.title.charAt(0) }}</span>
              </div>
              <div class="detail-info">
                <h3 class="detail-title">{{ selectedBook.title }}</h3>
                <p class="detail-meta">
                  <span class="meta-item"><el-icon><User /></el-icon>{{ selectedBook.author }}</span>
                  <span class="meta-item"><el-icon><OfficeBuilding /></el-icon>{{ selectedBook.publisher }}</span>
                  <span class="meta-item"><el-icon><Collection /></el-icon>{{ selectedBook.category }}</span>
                </p>
                <div class="detail-status" :class="{ 'status-available': selectedBook.inventory > 0, 'status-empty': selectedBook.inventory <= 0 }">
                  {{ selectedBook.inventory > 0 ? '可借阅' : '已借完' }}
                </div>
              </div>
            </div>
            <div class="detail-description" v-if="selectedBook.description">
              <h4><el-icon><Document /></el-icon>书籍简介</h4>
              <p>{{ selectedBook.description }}</p>
            </div>
          </div>
          <template #footer>
            <el-button @click="showBookDetail = false">关闭</el-button>
            <el-button type="primary" :disabled="selectedBook?.inventory <= 0" @click="handleBorrowFromDetail">
              {{ selectedBook?.inventory > 0 ? '立即借阅' : '暂时无法借阅' }}
            </el-button>
          </template>
        </el-dialog>

        <!-- 视图1: 首页 -->
      <div v-if="currentView === 'home'" class="home-view">
        <!-- 分类小标签 -->
        <div class="category-tags">
          <div 
            v-for="cat in categories"
            :key="cat.value"
            class="category-tag" 
            :class="{ active: selectedCategory === cat.value }"
            @click="handleCategoryClick(cat.value)"
          >
            {{ cat.label }}
          </div>
        </div>

        <!-- 图书列表 -->
        <div class="content-wrapper">
          <div class="book-grid">
            <div v-for="book in bookList" :key="book.id" class="book-card-wrapper">
              <div class="book-card" @click="handleCardClick(book)">
                <div class="book-cover" :style="{ background: getCoverGradient(book.id) }">
                  <span class="book-cover-text">{{ book.title.charAt(0) }}</span>
                </div>
                
                <div class="book-info">
                  <h3 class="book-title">{{ book.title }}</h3>
                  <div class="book-meta">
                    <span class="author">{{ book.author }}</span>
                  </div>
                  
                <div class="book-footer">
                      <el-tag :type="book.inventory > 0 ? 'success' : 'danger'" size="small">
                        {{ book.inventory > 0 ? '可借阅' : '已借完' }}
                      </el-tag>
                      <button 
                        class="borrow-btn" 
                        :class="{ disabled: book.inventory <= 0 }"
                        @click.stop="handleBorrow(book)"
                      >
                        {{ book.inventory > 0 ? '借阅' : '缺货中' }}
                      </button>
                    </div>
                </div>
              </div>
            </div>
          </div>

          <!-- 分页 -->
          <div class="pagination-container">
            <el-pagination
              background
              layout="prev, pager, next"
              :total="total"
              :page-size="pageSize"
              @current-change="handlePageChange"
            />
          </div>
        </div>
      </div>

      <!-- 视图2: 入馆须知 -->
      <div v-if="currentView === 'notice'" class="notice-view content-wrapper">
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
        </div>
      </div>

      <!-- 视图3: 个人中心 -->
      <div v-if="currentView === 'profile'" class="profile-view content-wrapper">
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
                <el-button type="primary" size="small" @click="changePassword = true">修改密码</el-button>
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
          
          <el-empty v-if="myBorrows.length === 0" description="您还没有借阅记录哦" />
          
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
              <el-button type="primary" plain @click="changePassword = true">修改密码</el-button>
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
import { Search, Reading, User, Setting, SwitchButton, ArrowDown, CircleCheck, CircleClose, OfficeBuilding, Collection, Document, InfoFilled, Coin, Clock, ChatDotRound, Trophy, Lock, Message, Monitor, Notebook, View, CirclePlus } from '@element-plus/icons-vue'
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
const bannerImages = [
  { url: "https://picsum.photos/id/24/1200/200" },  // 图书馆相关图片（可替换为你的图床链接）
  { url: "https://picsum.photos/id/25/1200/200" },
  { url: "https://picsum.photos/id/26/1200/200" },
  { url: "https://picsum.photos/id/27/1200/200" },
  { url: "https://picsum.photos/id/28/1200/200" },
];

// 图片加载失败兜底（显示默认图书封面）
const handleImgError = (e) => {
  e.target.src = "https://picsum.photos/id/1074/1200/200";  // 默认兜底图片
};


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
    } catch (error) {
    }
  })
}

const formatDate = (dateStr: string) => {
  if (!dateStr) return ''
  return new Date(dateStr).toLocaleDateString()
}

// 检查是否逾期
const isOverdue = (borrowTime: string) => {
  if (!borrowTime) return false
  const borrowDate = new Date(borrowTime)
  const now = new Date()
  const diffTime = now.getTime() - borrowDate.getTime()
  const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24))
  return diffDays > 30 // 30天为借阅期限
}

// 保存个人信息
const saveProfile = async () => {
  try {
    // 这里可以添加API调用逻辑
    ElMessage.success('个人信息更新成功')
    editProfile.value = false
    // 更新本地用户信息
    if (profileForm.value.email) {
      userStore.email = profileForm.value.email
    }
  } catch (error) {
    ElMessage.error('更新失败，请重试')
  }
}



// 头像上传相关
const avatarUploadDialog = ref(false)
const cropperImage = ref('')
const cropperVisible = ref(false)
const croppedImage = ref('')

const handleAvatarChange = (file: any) => {
  const isJpgOrPng = file.type === 'image/jpeg' || file.type === 'image/png'
  const isLt2M = file.size / 1024 / 1024 < 2
  
  if (!isJpgOrPng) {
    ElMessage.error('只能上传 JPG/PNG 图片!')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过 2MB!')
    return false
  }
  
  const reader = new FileReader()
  reader.onload = (e) => {
    cropperImage.value = e.target?.result as string
    avatarUploadDialog.value = true
  }
  reader.readAsDataURL(file.raw)
  return false // 阻止默认上传
}

const beforeAvatarUpload = (file: any) => {
  const isJpgOrPng = file.type === 'image/jpeg' || file.type === 'image/png'
  const isLt2M = file.size / 1024 / 1024 < 2
  
  if (!isJpgOrPng) {
    ElMessage.error('只能上传 JPG/PNG 图片!')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过 2MB!')
    return false
  }
  return true
}

const handleCropSuccess = () => {
  // 模拟裁剪功能
  userAvatar.value = cropperImage.value
  localStorage.setItem('avatar', userAvatar.value)
  avatarUploadDialog.value = false
  ElMessage.success('头像更新成功')
}

const handleCropCancel = () => {
  avatarUploadDialog.value = false
  cropperImage.value = ''
}

// 密码修改方法
const savePassword = async () => {
  // 这里可以添加表单验证
  if (!passwordForm.value.oldPassword || !passwordForm.value.newPassword || !passwordForm.value.confirmPassword) {
    ElMessage.error('请填写完整的密码信息')
    return
  }
  
  if (passwordForm.value.newPassword !== passwordForm.value.confirmPassword) {
    ElMessage.error('两次输入的密码不一致')
    return
  }
  
  try {
    // 这里可以添加API调用逻辑
    ElMessage.success('密码修改成功')
    changePassword.value = false
    // 重置表单
    passwordForm.value = {
      oldPassword: '',
      newPassword: '',
      confirmPassword: ''
    }
  } catch (error) {
    ElMessage.error('修改失败，请重试')
  }
}

// 账号安全相关方法
const sendEmailCode = () => {
  if (!emailForm.value.email) {
    ElMessage.error('请先输入邮箱')
    return
  }
  
  // 模拟发送验证码
  countdown.value = 60
  const timer = setInterval(() => {
    countdown.value--
    if (countdown.value <= 0) {
      clearInterval(timer)
    }
  }, 1000)
  
  ElMessage.success('验证码已发送')
}

const sendPhoneCode = () => {
  if (!phoneForm.value.phone) {
    ElMessage.error('请先输入手机号')
    return
  }
  
  // 模拟发送验证码
  phoneCountdown.value = 60
  const timer = setInterval(() => {
    phoneCountdown.value--
    if (phoneCountdown.value <= 0) {
      clearInterval(timer)
    }
  }, 1000)
  
  ElMessage.success('验证码已发送')
}

const saveEmail = async () => {
  try {
    // 这里可以添加API调用逻辑
    ElMessage.success('邮箱绑定成功')
    bindEmail.value = false
    // 更新本地用户信息
    userStore.email = emailForm.value.email
    // 重置表单
    emailForm.value = {
      email: '',
      code: ''
    }
  } catch (error) {
    ElMessage.error('绑定失败，请重试')
  }
}

const savePhone = async () => {
  try {
    // 这里可以添加API调用逻辑
    ElMessage.success('手机号绑定成功')
    bindPhone.value = false
    // 更新本地用户信息
    userStore.phone = phoneForm.value.phone
    // 重置表单
    phoneForm.value = {
      phone: '',
      code: ''
    }
  } catch (error) {
    ElMessage.error('绑定失败，请重试')
  }
}

const generateSecurityReport = () => {
  // 模拟安全检测
  securityScore.value = Math.floor(Math.random() * 15) + 85
  ElMessage.success('安全检测完成，账号安全状态良好')
}

const toggleTwoFactor = () => {
  if (twoFactorEnabled.value) {
    ElMessageBox.confirm('确定要关闭两步验证吗？这会降低账号安全性', '关闭两步验证', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      twoFactorEnabled.value = false
      securityScore.value -= 15
      ElMessage.success('两步验证已关闭')
    })
  } else {
    if (!userStore.phone) {
      ElMessage.warning('请先绑定手机号才能开启两步验证')
      bindPhone.value = true
      return
    }
    twoFactorDialog.value = true
  }
}

const handleTwoFactorSetup = () => {
  // 模拟两步验证设置
  twoFactorEnabled.value = true
  securityScore.value += 15
  twoFactorDialog.value = false
  ElMessage.success('两步验证已开启')
}

const handleViewSecurityLog = () => {
  ElMessage.info('安全日志功能开发中，敬请期待')
}

const handleManageDevices = () => {
  ElMessage.info('设备管理功能开发中，敬请期待')
}

const sendTwoFactorCode = () => {
  // 模拟发送验证码
  twoFactorCountdown.value = 60
  const timer = setInterval(() => {
    twoFactorCountdown.value--
    if (twoFactorCountdown.value <= 0) {
      clearInterval(timer)
    }
  }, 1000)
  ElMessage.success('验证码已发送到您的手机')
}

// 阅读偏好相关方法
const addCategories = () => {
  if (categoryForm.value.categories && categoryForm.value.categories.length > 0) {
    categoryForm.value.categories.forEach((category: string) => {
      if (!selectedCategories.value.includes(category)) {
        selectedCategories.value.push(category)
      }
    })
    showCategorySelector.value = false
    categoryForm.value.categories = []
    ElMessage.success('分类添加成功')
  }
}

const removeCategory = (category: string) => {
  selectedCategories.value = selectedCategories.value.filter(cat => cat !== category)
  ElMessage.success('分类移除成功')
}

// 初始化图表
const initCharts = () => {
  // 初始化借阅趋势图表
  if (trendChartRef.value) {
    trendChartInstance = echarts.init(trendChartRef.value)
    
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
  }
  
  // 初始化图书分类占比图表
  if (categoryChartRef.value) {
    categoryChartInstance = echarts.init(categoryChartRef.value)
    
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

onMounted(() => {
  fetchBooks()
  if (userStore.isLoggedIn) {
    fetchMyBorrows()
  }
  
  // 延迟初始化图表，确保DOM已渲染
  setTimeout(() => {
    initCharts()
  }, 500)
  
  // 监听窗口大小变化
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  // 移除事件监听
  window.removeEventListener('resize', handleResize)
  // 销毁图表
  destroyCharts()
})
</script>

<style scoped>
/* 基础布局 */
.app-container {
  min-height: 100vh;
  background-color: #f5f7fa;
  font-family: 'Inter', system-ui, sans-serif;
  color: #333;
}
.banner-section {
  width: 100%;
  margin: 0 auto;
}

.banner-img {
  width: 100%;
  height: 200px;  /* 与轮播图高度一致 */
  object-fit: cover;  /* 保持图片比例，填满容器（不拉伸） */
  border-radius: 4px;  /* 可选：圆角优化 */
}
/* 导航栏 */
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

.nav-item.active::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 50%;
}

/* 导航标签页样式 */
.nav-tabs-section {
  max-width: 1200px;
  margin: 20px auto;
}

.nav-tabs-container {
  display: flex;
  background: #fff;
  border-radius: 12px;
  padding: 10px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.nav-tab {
  flex: 1;
  text-align: center;
  padding: 12px 0;
  margin: 0 5px;
  border-radius: 8px;
  cursor: pointer;
  font-size: 16px;
  font-weight: 500;
  color: #666;
  transition: all 0.3s;
}

.nav-tab:hover {
  background: #f0f2f5;
  color: #1890ff;
}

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
  margin-right: 0;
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

.guest-actions {
  display: flex;
  align-items: center;
  gap: 16px;
}

/* Hero Section & Search */
.hero-section {
  background: linear-gradient(135deg, #FFF6E5 0%, #FFFFFF 100%);
  padding: 60px 0;
  text-align: center;
  margin-bottom: 40px;
}

.hero-title {
  font-size: 32px;
  font-weight: 800;
  color: #333;
  margin-bottom: 10px;
}

.hero-subtitle {
  font-size: 16px;
  color: #666;
  margin-bottom: 30px;
}

.hero-search-wrapper {
  max-width: 800px;
  margin: 0 auto;
  position: relative;
  display: flex;
  background: #fff;
  border: 2px solid #FF7A2F;
  border-radius: 30px;
  padding: 4px;
  box-shadow: 0 8px 20px rgba(255, 122, 47, 0.15);
  transition: transform 0.2s;
}

.hero-search-wrapper.is-focus {
  transform: scale(1.02);
}

.hero-search-input {
  flex: 1;
  border: none;
  outline: none;
  padding: 0 20px;
  font-size: 16px;
  background: transparent;
}

.hero-search-btn {
  background: #FF7A2F;
  color: white;
  border: none;
  padding: 0 30px;
  border-radius: 24px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
}

.hot-searches {
  margin-top: 15px;
  font-size: 13px;
  color: #999;
}

.hot-tag {
  color: #666;
  margin: 0 8px;
  cursor: pointer;
  transition: color 0.2s;
}

.hot-tag:hover { color: #FF7A2F; text-decoration: underline; }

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
  background: #FF7A2F;
  border-radius: 2px;
}





/* 图书卡片 */
.book-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 24px;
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
}

.book-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 20px rgba(0,0,0,0.08);
}

.book-cover {
  height: 180px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: rgba(255,255,255,0.8);
  font-size: 48px;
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

.profile-info {
  display: flex;
  align-items: center;
  gap: 20px;
}

.profile-name { font-size: 24px; font-weight: bold; margin-bottom: 5px; }
.profile-role { color: #999; font-size: 14px; background: #f5f5f5; padding: 2px 8px; border-radius: 4px; display: inline-block; }

.profile-stats {
  display: flex;
  gap: 40px;
  text-align: center;
}

.stat-num { font-size: 24px; font-weight: bold; color: #333; }
.stat-label { font-size: 12px; color: #999; margin-top: 5px; }

/* 书架 - 卡片式 */
.shelf-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 24px;
  margin-top: 20px;
}

.shelf-card {
  background: #fff;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 4px 16px rgba(0,0,0,0.08);
  position: relative;
  transition: all 0.4s cubic-bezier(0.25, 0.8, 0.25, 1);
  border: 1px solid #f0f0f0;
}

.shelf-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 12px 32px rgba(0,0,0,0.12);
}

.shelf-status-bar {
  padding: 12px 16px;
  background: linear-gradient(90deg, #faad14 0%, #ffd666 100%); /* 借阅中 */
  position: relative;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: space-between;
  color: white;
  font-weight: 600;
  font-size: 14px;
  text-shadow: 0 1px 2px rgba(0,0,0,0.2);
}

.shelf-status-bar::after {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: rgba(255, 255, 255, 0.3);
  animation: shine 2s infinite;
}

.shelf-status-bar.returned {
  background: linear-gradient(90deg, #52c41a 0%, #95de64 100%);
}

.shelf-status-indicator {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.8);
  box-shadow: 0 2px 4px rgba(0,0,0,0.2);
  animation: pulse 2s infinite;
}

.status-text {
  flex: 1;
  text-align: center;
  letter-spacing: 1px;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .shelf-status-bar {
    padding: 10px 14px;
    font-size: 13px;
  }
  
  .shelf-status-indicator {
    width: 10px;
    height: 10px;
  }
}

.shelf-card-body {
  padding: 20px;
  display: flex;
  gap: 20px;
  position: relative;
}

.shelf-book-cover {
  width: 80px;
  height: 110px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  flex-shrink: 0;
  box-shadow: 0 6px 16px rgba(0,0,0,0.12);
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
}

.shelf-book-cover::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 8px;
}

.shelf-card:hover .shelf-book-cover {
  transform: scale(1.05) rotate(2deg);
  box-shadow: 0 8px 20px rgba(0,0,0,0.15);
}

.shelf-book-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.shelf-book-title {
  font-weight: 600;
  margin-bottom: 12px;
  font-size: 18px;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  color: #333;
}

.shelf-book-meta {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-bottom: 12px;
}

.shelf-book-time {
  font-size: 14px;
  color: #666;
  display: flex;
  align-items: center;
  gap: 8px;
  transition: all 0.3s;
}

.shelf-book-time::before {
  content: '';
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #ccc;
  flex-shrink: 0;
  transition: all 0.3s;
}

.shelf-book-time.overdue {
  color: #ff4d4f;
  font-weight: 600;
  animation: pulse 2s infinite;
}

.shelf-book-time.overdue::before {
  background: #ff4d4f;
  box-shadow: 0 0 10px rgba(255, 77, 79, 0.5);
}

.shelf-card-footer {
  padding: 16px 20px;
  border-top: 1px solid #f5f5f5;
  background: linear-gradient(135deg, #fafafa 0%, #f5f5f5 100%);
  transition: all 0.3s;
}

.shelf-card:hover .shelf-card-footer {
  background: linear-gradient(135deg, #f5f5f5 0%, #e8e8e8 100%);
}

.return-btn-full {
  width: 100%;
  padding: 12px;
  font-size: 14px;
  font-weight: 500;
  border-radius: 8px;
  transition: all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1);
}

.return-btn-full:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(255, 122, 47, 0.3);
}

/* 动画效果 */
@keyframes shine {
  0% {
    left: -100%;
  }
  100% {
    left: 100%;
  }
}

@keyframes pulse {
  0%, 100% {
    opacity: 1;
  }
  50% {
    opacity: 0.7;
  }
}

/* 响应式调整 */
@media (max-width: 768px) {
  .shelf-grid {
    grid-template-columns: 1fr;
    gap: 16px;
  }
  
  .shelf-card {
    padding: 0;
  }
  
  .shelf-card-body {
    padding: 16px;
    gap: 16px;
  }
  
  .shelf-book-cover {
    width: 70px;
    height: 90px;
  }
  
  .shelf-book-title {
    font-size: 16px;
  }
  
  .shelf-book-time {
    font-size: 13px;
  }
  
  .shelf-card-footer {
    padding: 14px 16px;
  }
  
  .return-btn-full {
    padding: 10px;
    font-size: 13px;
  }
}

@media (max-width: 480px) {
  .shelf-card-body {
    flex-direction: column;
    align-items: center;
    text-align: center;
  }
  
  .shelf-book-cover {
    margin-bottom: 16px;
  }
  
  .shelf-book-time {
    justify-content: center;
  }
}

/* 个人中心标签页 */
.profile-tabs {
  display: flex;
  background: #fff;
  border-radius: 16px;
  padding: 6px;
  margin: 20px 0;
  box-shadow: 0 2px 12px rgba(0,0,0,0.08);
  overflow-x: auto;
  scrollbar-width: none;
  -ms-overflow-style: none;
}

.profile-tabs::-webkit-scrollbar {
  display: none;
}

.tab-item {
  flex: 1;
  min-width: 100px;
  text-align: center;
  padding: 14px 20px;
  border-radius: 12px;
  cursor: pointer;
  font-weight: 500;
  transition: all 0.4s cubic-bezier(0.25, 0.8, 0.25, 1);
  color: #666;
  position: relative;
  overflow: hidden;
  z-index: 1;
}

.tab-item:hover {
  color: #FF7A2F;
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(255, 122, 47, 0.15);
}

.tab-item.active {
  background: linear-gradient(135deg, #FF7A2F 0%, #FF9A4D 100%);
  color: white;
  box-shadow: 0 4px 16px rgba(255, 122, 47, 0.3);
  transform: translateY(-2px);
}

.tab-item.active::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  z-index: -1;
}

.tab-item.active::after {
  content: '';
  position: absolute;
  top: 50%;
  left: 50%;
  width: 0;
  height: 0;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 50%;
  transform: translate(-50%, -50%);
  transition: all 0.6s;
  z-index: -1;
}

.tab-item.active:hover::after {
  width: 200px;
  height: 200px;
}

/* 标签页滚动提示 */
@media (max-width: 768px) {
  .profile-tabs {
    justify-content: flex-start;
  }
  
  .tab-item {
    flex: none;
    margin-right: 8px;
  }
  
  .tab-item:last-child {
    margin-right: 0;
  }
}

/* 筛选器样式 */
.filter-select {
  width: 120px;
}

/* 信息卡片 */
.info-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
}

.info-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #f5f5f5;
}

.info-item:last-child {
  border-bottom: none;
}

.info-label {
  font-size: 14px;
  color: #999;
  font-weight: 500;
}

.info-value {
  font-size: 14px;
  color: #333;
}

/* 逾期样式 */
.shelf-book-time.overdue {
  color: #ff4d4f;
  font-weight: 600;
}

/* 个人中心邮箱样式 */
.profile-email {
  font-size: 14px;
  color: #999;
  margin-top: 4px;
}

/* 借阅历史样式 */
.history-section {
  margin-top: 20px;
}

.history-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 24px;
}

.history-card {
  background: #fff;
  border-radius: 16px;
  padding: 20px;
  box-shadow: 0 4px 16px rgba(0,0,0,0.08);
  transition: all 0.4s cubic-bezier(0.25, 0.8, 0.25, 1);
  position: relative;
  overflow: hidden;
}

.history-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 4px;
  height: 100%;
  background: linear-gradient(135deg, #FF7A2F 0%, #FF9A4D 100%);
  border-radius: 4px 0 0 4px;
}

.history-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0,0,0,0.12);
}

.history-card-body {
  display: flex;
  gap: 20px;
  position: relative;
  z-index: 1;
}

.history-book-cover {
  width: 70px;
  height: 90px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  flex-shrink: 0;
  box-shadow: 0 4px 12px rgba(0,0,0,0.1);
  transition: all 0.3s;
}

.history-card:hover .history-book-cover {
  transform: scale(1.05);
  box-shadow: 0 6px 16px rgba(0,0,0,0.15);
}

.history-book-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.history-book-title {
  font-weight: 600;
  margin-bottom: 10px;
  font-size: 16px;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.history-book-time {
  font-size: 13px;
  color: #888;
  margin-bottom: 6px;
  display: flex;
  align-items: center;
  gap: 6px;
}

.history-book-time::before {
  content: '';
  width: 4px;
  height: 4px;
  border-radius: 50%;
  background: #ccc;
  flex-shrink: 0;
}

.history-book-status {
  display: inline-block;
  padding: 6px 16px;
  border-radius: 16px;
  font-size: 12px;
  font-weight: 500;
  margin-top: 10px;
  background: linear-gradient(135deg, #faad14 0%, #ffd666 100%);
  color: #fff;
  box-shadow: 0 2px 8px rgba(250, 173, 20, 0.2);
  transition: all 0.3s;
}

.history-book-status.returned {
  background: linear-gradient(135deg, #52c41a 0%, #95de64 100%);
  box-shadow: 0 2px 8px rgba(82, 196, 26, 0.2);
}

.history-card:hover .history-book-status {
  transform: scale(1.05);
  box-shadow: 0 4px 12px rgba(0,0,0,0.15);
}

/* 阅读统计样式 */
.stats-section {
  margin-top: 20px;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.stats-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
  transition: all 0.3s;
  display: flex;
  align-items: center;
  gap: 16px;
}

.stats-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0,0,0,0.1);
}

.stats-card-icon {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  background: linear-gradient(135deg, #FF7A2F 0%, #FF9A4D 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 24px;
}

.stats-card-content {
  flex: 1;
}

.stats-card-value {
  font-size: 24px;
  font-weight: 700;
  color: #333;
  margin-bottom: 4px;
}

.stats-card-label {
  font-size: 14px;
  color: #888;
}

.chart-section {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(400px, 1fr));
  gap: 20px;
}

.chart-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
}

.chart-title {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 16px;
  color: #333;
}

.chart-container {
  height: 300px;
  background: #fafafa;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #999;
}

/* 通知中心样式 */
.notifications-section {
  margin-top: 20px;
}

.notifications-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.notification-item {
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
  transition: all 0.3s;
  display: flex;
  gap: 16px;
  position: relative;
  overflow: hidden;
}

.notification-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0,0,0,0.1);
}

.notification-item.unread {
  border-left: 4px solid #FF7A2F;
}

.notification-item.unread::before {
  content: '';
  position: absolute;
  top: 16px;
  right: 16px;
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #FF7A2F;
}

.notification-icon {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  flex-shrink: 0;
}

.notification-icon.info {
  background: #1890ff;
}

.notification-icon.success {
  background: #52c41a;
}

.notification-icon.warning {
  background: #faad14;
}

.notification-icon.error {
  background: #ff4d4f;
}

.notification-content {
  flex: 1;
}

.notification-title {
  font-weight: 600;
  margin-bottom: 4px;
  font-size: 16px;
}

.notification-desc {
  font-size: 14px;
  color: #666;
  margin-bottom: 8px;
  line-height: 1.4;
}

.notification-time {
  font-size: 12px;
  color: #999;
}

.notification-actions {
  display: flex;
  align-items: flex-start;
  padding-top: 4px;
}

/* 头像上传样式 */
.header-actions {
  display: flex;
  align-items: center;
  gap: 16px;
}

.avatar-uploader {
  position: relative;
  cursor: pointer;
}

.avatar {
  transition: all 0.3s;
  border: 3px solid #fff;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.avatar-uploader:hover .avatar {
  transform: scale(1.05);
  box-shadow: 0 4px 12px rgba(0,0,0,0.15);
}

.avatar-upload-text {
  position: absolute;
  bottom: -24px;
  left: 50%;
  transform: translateX(-50%);
  font-size: 12px;
  color: #666;
  opacity: 0;
  transition: all 0.3s;
  white-space: nowrap;
}

.avatar-uploader:hover .avatar-upload-text {
  opacity: 1;
  bottom: -20px;
}

/* 个人信息标签页头像样式 */
.info-item .el-avatar {
  border: 2px solid #f0f0f0;
}

/* 响应式调整 */
@media (max-width: 1200px) {
  .content-wrapper {
    padding: 0 16px;
  }
  
  .stats-grid {
    grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
  }
  
  .chart-section {
    grid-template-columns: repeat(auto-fit, minmax(350px, 1fr));
  }
}

@media (max-width: 768px) {
  .profile-header {
    flex-direction: column;
    text-align: center;
    gap: 20px;
    padding: 20px;
  }
  
  .profile-stats {
    justify-content: center;
    gap: 30px;
  }
  
  .stat-item {
    text-align: center;
  }
  
  .profile-tabs {
    flex-direction: column;
    padding: 4px;
  }
  
  .tab-item {
    margin: 2px 0;
    padding: 12px 16px;
  }
  
  .header-actions {
    flex-direction: column;
    align-items: center;
    gap: 12px;
  }
  
  .section-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  
  .filter-select {
    width: 100%;
    max-width: 200px;
  }
  
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 16px;
  }
  
  .stats-card {
    padding: 16px;
    gap: 12px;
  }
  
  .stats-card-icon {
    width: 40px;
    height: 40px;
    font-size: 20px;
  }
  
  .chart-section {
    grid-template-columns: 1fr;
    gap: 16px;
  }
  
  .chart-container {
    height: 220px;
  }
  
  .shelf-grid {
    grid-template-columns: 1fr;
    gap: 16px;
  }
  
  .shelf-card {
    padding: 0;
  }
  
  .shelf-card-body {
    padding: 16px;
    gap: 16px;
  }
  
  .shelf-book-cover {
    width: 60px;
    height: 80px;
  }
  
  .history-grid {
    grid-template-columns: 1fr;
    gap: 16px;
  }
  
  .history-card {
    padding: 16px;
  }
  
  .history-card-body {
    gap: 16px;
  }
  
  .history-book-cover {
    width: 60px;
    height: 80px;
  }
  
  .notifications-list {
    gap: 10px;
  }
  
  .notification-item {
    padding: 14px;
    gap: 12px;
  }
  
  .notification-icon {
    width: 40px;
    height: 40px;
  }
}

@media (max-width: 480px) {
  .nav-content {
    padding: 0 16px;
  }
  
  .main-nav {
    gap: 20px;
  }
  
  .hero-title {
    font-size: 24px;
  }
  
  .hero-search-wrapper {
    margin: 0 16px;
  }
  
  .category-tags {
    padding: 0 16px;
    flex-wrap: wrap;
  }
  
  .profile-name {
    font-size: 20px;
  }
  
  .stats-grid {
    grid-template-columns: 1fr;
  }
  
  .chart-container {
    height: 200px;
  }
  
  .info-card {
    padding: 16px;
  }
  
  .info-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }
  
  .info-value {
    width: 100%;
  }
}

/* 细节优化 */
/* 加载状态 */
.loading {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
  color: #666;
}

/* 空状态优化 */
.el-empty {
  padding: 60px 0;
}

.el-empty__description {
  font-size: 16px;
  color: #999;
  margin-top: 16px;
}

/* 按钮悬停效果 */
.el-button:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(0,0,0,0.15);
}

.el-button {
  transition: all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1);
}

/* 输入框聚焦效果 */
.el-input__wrapper:focus-within {
  box-shadow: 0 0 0 2px rgba(255, 122, 47, 0.2) !important;
}

/* 动画效果 */
@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.profile-view > * {
  animation: fadeInUp 0.5s ease-out;
}

.profile-view > *:nth-child(1) {
  animation-delay: 0s;
}

.profile-view > *:nth-child(2) {
  animation-delay: 0.1s;
}

.profile-view > *:nth-child(3) {
  animation-delay: 0.2s;
}

.profile-view > *:nth-child(4) {
  animation-delay: 0.3s;
}

/* 滚动条样式 */
::-webkit-scrollbar {
  width: 8px;
  height: 8px;
}

::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 4px;
}

::-webkit-scrollbar-thumb {
  background: #ccc;
  border-radius: 4px;
}

::-webkit-scrollbar-thumb:hover {
  background: #999;
}

/* 账号安全样式 */
.security-section {
  margin-top: 20px;
}

.security-overview {
  background: linear-gradient(135deg, #FF7A2F 0%, #FFB84D 100%);
  border-radius: 16px;
  padding: 30px;
  margin-bottom: 24px;
  box-shadow: 0 8px 24px rgba(255, 122, 47, 0.2);
  color: white;
}

.security-score {
  display: flex;
  align-items: center;
  gap: 30px;
}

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

.score-value {
  font-size: 36px;
  font-weight: 700;
  line-height: 1;
}

.score-label {
  font-size: 14px;
  opacity: 0.9;
  margin-top: 8px;
}

.score-tips {
  flex: 1;
}

.score-tips p {
  margin: 8px 0 0 0;
  font-size: 14px;
  opacity: 0.9;
}

.security-card {
  background: #fff;
  border-radius: 16px;
  padding: 20px;
  box-shadow: 0 4px 16px rgba(0,0,0,0.08);
}

.security-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  border-radius: 12px;
  transition: all 0.3s;
  border: 1px solid #f0f0f0;
  margin-bottom: 16px;
}

.security-item:last-child {
  margin-bottom: 0;
}

.security-item:hover {
  background: #f8f9fa;
  box-shadow: 0 4px 12px rgba(0,0,0,0.05);
  transform: translateY(-2px);
}

.security-icon {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  background: linear-gradient(135deg, #FF7A2F 0%, #FF9A4D 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  flex-shrink: 0;
  box-shadow: 0 4px 12px rgba(255, 122, 47, 0.2);
}

.security-content {
  flex: 1;
}

.security-title {
  font-weight: 600;
  margin-bottom: 4px;
  font-size: 16px;
  color: #333;
}

.security-desc {
  font-size: 14px;
  color: #666;
  line-height: 1.4;
}

/* 两步验证弹窗样式 */
.two-factor-setup {
  padding: 20px 0;
}

.setup-step {
  margin-bottom: 30px;
}

.setup-step:last-child {
  margin-bottom: 0;
}

.setup-step h3 {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin: 0 0 12px 0;
}

.setup-step p {
  color: #666;
  margin: 0 0 20px 0;
  line-height: 1.4;
}

.qr-code-section {
  display: flex;
  gap: 30px;
  align-items: flex-start;
}

.qr-code-placeholder {
  width: 160px;
  height: 160px;
  background: #f5f5f5;
  border-radius: 12px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  border: 2px dashed #ddd;
}

.qr-icon {
  font-size: 48px;
  color: #999;
  margin-bottom: 12px;
}

.qr-code-placeholder p {
  font-size: 14px;
  color: #666;
  margin: 0;
  text-align: center;
}

.backup-codes {
  flex: 1;
}

.backup-codes h4 {
  font-size: 14px;
  font-weight: 600;
  color: #333;
  margin: 0 0 8px 0;
}

.backup-tip {
  font-size: 12px;
  color: #999;
  margin: 0 0 16px 0;
}

.code-list {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.backup-code {
  background: #f8f9fa;
  border-color: #e9ecef;
  color: #495057;
  font-family: monospace;
  font-size: 12px;
  padding: 6px 12px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .security-score {
    flex-direction: column;
    text-align: center;
    gap: 20px;
  }
  
  .qr-code-section {
    flex-direction: column;
    align-items: center;
    text-align: center;
  }
  
  .qr-code-placeholder {
    width: 140px;
    height: 140px;
  }
  
  .code-list {
    justify-content: center;
  }
}

/* 隐私设置样式 */
.privacy-section {
  margin-top: 20px;
}

.privacy-card {
  background: #fff;
  border-radius: 16px;
  padding: 20px;
  box-shadow: 0 4px 16px rgba(0,0,0,0.08);
}

.privacy-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px;
  border-radius: 12px;
  transition: all 0.3s;
  border: 1px solid #f0f0f0;
  margin-bottom: 16px;
}

.privacy-item:last-child {
  margin-bottom: 0;
}

.privacy-item:hover {
  background: #f8f9fa;
  box-shadow: 0 4px 12px rgba(0,0,0,0.05);
}

.privacy-content {
  flex: 1;
}

.privacy-title {
  font-weight: 600;
  margin-bottom: 4px;
  font-size: 16px;
  color: #333;
}

.privacy-desc {
  font-size: 14px;
  color: #666;
  line-height: 1.4;
}

/* 阅读偏好样式 */
.preferences-section {
  margin-top: 20px;
}

.preferences-card {
  background: #fff;
  border-radius: 16px;
  padding: 20px;
  box-shadow: 0 4px 16px rgba(0,0,0,0.08);
}

.preference-item {
  padding: 20px;
  border-radius: 12px;
  border: 1px solid #f0f0f0;
  margin-bottom: 20px;
  transition: all 0.3s;
}

.preference-item:last-child {
  margin-bottom: 0;
}

.preference-item:hover {
  background: #f8f9fa;
  box-shadow: 0 4px 12px rgba(0,0,0,0.05);
}

.preference-title {
  font-weight: 600;
  margin-bottom: 8px;
  font-size: 16px;
  color: #333;
}

.preference-desc {
  font-size: 14px;
  color: #666;
  margin-bottom: 16px;
  line-height: 1.4;
}

.category-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 12px;
}

.category-tag {
  margin-right: 8px;
  margin-bottom: 8px;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .security-item {
    flex-direction: column;
    text-align: center;
    gap: 12px;
  }
  
  .security-content {
    width: 100%;
  }
  
  .privacy-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  
  .preference-item {
    padding: 16px;
  }
  
  .category-tags {
    justify-content: center;
  }
}

/* 高对比度模式 */
@media (prefers-contrast: high) {
  .shelf-card {
    border: 2px solid #333;
  }
  
  .history-card {
    border: 2px solid #333;
  }
  
  .stats-card {
    border: 2px solid #333;
  }
  
  .security-item {
    border: 2px solid #333;
  }
  
  .privacy-item {
    border: 2px solid #333;
  }
  
  .preference-item {
    border: 2px solid #333;
  }
}

/* 入馆须知 */
.notice-view {
  min-height: 500px;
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

@media (max-width: 768px) {
  .hero-title { font-size: 24px; }
  .book-grid { grid-template-columns: repeat(2, 1fr); }
  .profile-header { flex-direction: column; text-align: center; gap: 20px; }
  .notice-header { padding: 30px 20px; }
  .notice-content { padding: 24px 20px; }
  
  /* Banner响应式 */
  .banner-section { margin: 10px auto; }
  .banner-item { font-size: 18px; }
  
  /* 导航标签页响应式 */
  .nav-tabs-section { margin: 10px auto; }
  .nav-tabs-container { flex-wrap: wrap; }
  .nav-tab { flex: 1 1 auto; min-width: 120px; }
  
  /* 搜索栏响应式 */
  .search-section { margin: 10px auto; }
  .search-container { flex-direction: column; }
  .search-input { border-radius: 8px 8px 0 0; }
  .search-btn { border-radius: 0 0 8px 8px; width: 100%; }
  
  /* 分类标签响应式 */
  .category-tags { gap: 8px; }
  .category-tag { padding: 6px 16px; font-size: 13px; }
  
  /* 头部导航响应式 */
  .nav-header { height: 70px; }
  .logo { font-size: 28px; }
  
  /* 内容区域响应式 */
  .content-wrapper { padding: 0 15px; }
}

/* 超小屏幕设备响应式 */
@media (max-width: 480px) {
  .book-grid { grid-template-columns: 1fr; }
  .banner-item { font-size: 16px; }
  .nav-tab { min-width: 100px; }
  .logo { font-size: 24px; }
}

/* 图书详情弹窗 */
.book-detail-dialog :deep(.el-dialog__body) {
  padding: 20px 30px;
}

.book-detail-content {
  .detail-header {
    display: flex;
    gap: 24px;
    margin-bottom: 20px;
  }

  .detail-cover {
    width: 120px;
    height: 160px;
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    color: rgba(255,255,255,0.9);
    font-size: 48px;
    font-weight: bold;
    flex-shrink: 0;
    box-shadow: 0 8px 20px rgba(0,0,0,0.15);
  }

  .detail-info {
    flex: 1;
    display: flex;
    flex-direction: column;
    justify-content: center;
  }

  .detail-title {
    font-size: 22px;
    font-weight: 700;
    color: #333;
    margin: 0 0 12px;
    line-height: 1.4;
  }

  .detail-meta {
    display: flex;
    flex-direction: column;
    gap: 8px;
    margin-bottom: 16px;
  }

  .meta-item {
    display: flex;
    align-items: center;
    gap: 6px;
    color: #666;
    font-size: 14px;
  }

  .detail-status {
    display: inline-flex;
    align-items: center;
    gap: 6px;
    padding: 8px 16px;
    border-radius: 20px;
    font-size: 14px;
    font-weight: 500;
    margin-bottom: 12px;
    width: fit-content;

    &.status-available {
      background: #f6ffed;
      color: #52c41a;
      border: 1px solid #b7eb8f;
    }

    &.status-empty {
      background: #fff2f0;
      color: #ff4d4f;
      border: 1px solid #ffccc7;
    }
  }
}

.detail-description {
  padding-top: 16px;
  border-top: 1px solid #f0f0f0;

  h4 {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 16px;
    font-weight: 600;
    color: #333;
    margin: 0 0 12px;
  }

  p {
    font-size: 14px;
    line-height: 1.8;
    color: #666;
    margin: 0;
  }
}

/* 头像上传裁剪样式 */
.avatar-crop-container {
  width: 100%;
  padding: 20px 0;
}

.crop-preview {
  position: relative;
  width: 100%;
  height: 400px;
  display: flex;
  justify-content: center;
  align-items: center;
  background: #f5f5f5;
  border-radius: 8px;
  overflow: hidden;
}

.crop-image {
  max-width: 100%;
  max-height: 100%;
  object-fit: contain;
  transition: transform 0.2s ease;
}

.crop-guide {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 200px;
  height: 200px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  pointer-events: none;
}

.crop-frame {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  border: 2px dashed #FF7A2F;
  border-radius: 50%;
  animation: pulse 2s infinite;
}

.crop-tip {
  position: absolute;
  bottom: -40px;
  color: #666;
  font-size: 14px;
  text-align: center;
}

@keyframes pulse {
  0% {
    opacity: 1;
    transform: scale(1);
  }
  50% {
    opacity: 0.7;
    transform: scale(1.05);
  }
  100% {
    opacity: 1;
    transform: scale(1);
  }
}

/* 响应式设计 */
@media (max-width: 768px) {
  .crop-preview {
    height: 300px;
  }
  
  .crop-guide {
    width: 150px;
    height: 150px;
  }
  
  .crop-tip {
    font-size: 12px;
    bottom: -30px;
  }
}
</style>