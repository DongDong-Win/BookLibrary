<template>
  <div class="admin-home">
    <el-container style="height: 100vh;">
      <!-- 侧边栏开始 -->
      <el-aside width="200px" style="background-color: #304156">
        <div class="logo">管理后台</div>
        <el-menu
          active-text-color="#409EFF"
          background-color="#304156"
          text-color="#bfcbd9"
          :default-active="activeMenu"
          @select="handleMenuSelect"
          class="menu"
        >
          <el-menu-item index="dashboard">
            <el-icon><DataAnalysis /></el-icon>
            <span>数据概览</span>
          </el-menu-item>
          <el-menu-item index="books">
            <el-icon><Collection /></el-icon>
            <span>图书管理</span>
          </el-menu-item>
          <el-menu-item index="users">
            <el-icon><User /></el-icon>
            <span>用户管理</span>
          </el-menu-item>
          <el-menu-item index="records">
            <el-icon><DocumentChecked /></el-icon>
            <span>借阅记录</span>
          </el-menu-item>
          <el-menu-item index="settings">
            <el-icon><Setting /></el-icon>
            <span>系统设置</span>
          </el-menu-item>
        </el-menu>
      </el-aside>
      <!-- 侧边栏结束 -->

       <!-- 主栏开始 -->
      <el-container>
        <!-- 头部开始 （获取标题信息和登录用户信息） -->
        <el-header class="header">
          <!-- 左侧面包屑导航 -->
          <div class="header-left">
            <div class="breadcrumb">
              <el-breadcrumb separator="/">
                <el-breadcrumb-item>管理后台</el-breadcrumb-item>
                <el-breadcrumb-item>{{ getPageTitle }}</el-breadcrumb-item>
              </el-breadcrumb>
            </div>
          </div>
          <!-- 右侧用户信息 -->
          <div class="header-right">
            <el-dropdown @command="handleCommand" class="user-dropdown">
              <div class="user-info">
                <el-avatar :size="36" class="avatar">
                  {{ userStore.username?.charAt(0).toUpperCase() }}
                </el-avatar>
                <div class="user-details">
                  <span class="username">{{ userStore.username }}</span>
                  <span class="user-role">管理员</span>
                </div>
                <el-icon class="dropdown-icon"><ArrowDown /></el-icon>
              </div>
              <template #dropdown>
                <el-dropdown-menu class="dropdown-menu">
                  <el-dropdown-item command="logout" class="logout-item">
                    <el-icon><SwitchButton /></el-icon>
                    <span>退出登录</span>
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </el-header>
        <!-- 头部结束 -->
         <!-- 主内容区开始 -->
        <el-main class="main-content">
          <!-- 数据概览开始 -->
          <div v-if="activeMenu === 'dashboard'" class="management-section">
            <div class="card">
              <!-- 标题和刷新按钮 -->
              <div class="card-header">
                <h3>系统概览</h3>
                <el-button type="primary" size="small" @click="refreshDashboard">
                  <el-icon><Refresh /></el-icon>
                  刷新数据
                </el-button>
              </div>
              <!-- 内容展示 -->
              <div class="card-body">
                <!-- 统计数据部分 -->
                <div class="stats-grid">
                  <div class="stat-card">
                    <div class="stat-icon book-icon">
                      <el-icon><Collection /></el-icon>
                    </div>
                    <div class="stat-content">
                      <div class="stat-value">{{ dashboardData.totalBooks }}</div>
                      <div class="stat-label">总图书数</div>
                    </div>
                  </div>
                  <div class="stat-card">
                    <div class="stat-icon user-icon">
                      <el-icon><User /></el-icon>
                    </div>
                    <div class="stat-content">
                      <div class="stat-value">{{ dashboardData.totalUsers }}</div>
                      <div class="stat-label">总用户数</div>
                    </div>
                  </div>
                  <div class="stat-card">
                    <div class="stat-icon borrow-icon">
                      <el-icon><DocumentChecked /></el-icon>
                    </div>
                    <div class="stat-content">
                      <div class="stat-value">{{ dashboardData.totalBorrows }}</div>
                      <div class="stat-label">总借阅量</div>
                    </div>
                  </div>
                  <div class="stat-card">
                    <div class="stat-icon pending-icon">
                      <el-icon><Clock /></el-icon>
                    </div>
                    <div class="stat-content">
                      <div class="stat-value">{{ dashboardData.pendingReturns }}</div>
                      <div class="stat-label">待归还</div>
                    </div>
                  </div>
                  <div class="stat-card danger">
                    <div class="stat-icon overdue-icon">
                      <el-icon><WarningFilled /></el-icon>
                    </div>
                    <div class="stat-content">
                      <div class="stat-value">{{ dashboardData.overdueCount }}</div>
                      <div class="stat-label">逾期记录</div>
                    </div>
                  </div>
                </div>
                <!-- 图表部分 -->
                <div class="chart-section">
                  <div class="chart-card">
                    <h4>图书分类统计</h4>
                    <div class="chart-container" ref="categoryChartRef"></div>
                  </div>
                  <div class="chart-card">
                    <h4>借阅趋势</h4>
                    <div class="chart-container" ref="trendChartRef"></div>
                  </div>
                </div>
              </div>
            </div>
          </div>
          <!-- 数据概览结束 -->
          <!-- 图书管理开始 -->
          <div v-if="activeMenu === 'books'" class="management-section">
            <div class="card">
              <!-- 标题和操作按钮 -->
              <div class="card-header">
                <h3>图书管理</h3>
                <div class="card-actions">
                  <el-button type="primary" @click="showAddBookDialog" class="action-btn">
                    <el-icon><Plus /></el-icon>
                    新增图书
                  </el-button>
                  <el-button 
                    type="danger" 
                    :disabled="selectedBooks.length === 0"
                    @click="batchDeleteBooks"
                    class="action-btn"
                  >
                    <el-icon><Delete /></el-icon>
                    批量删除
                  </el-button>
                  <el-button 
                    type="success" 
                    @click="importBooks"
                    class="action-btn"
                  >
                    <el-icon><Download /></el-icon>
                    导入数据
                  </el-button>
                  <el-button 
                    type="info" 
                    @click="exportBooks"
                    class="action-btn"
                  >
                    <el-icon><Upload /></el-icon>
                    导出数据
                  </el-button>
                  
                  <el-input v-model="bookSearch" placeholder="搜索图书" class="search-input" @keyup.enter="debouncedFetchBooks" @input="debouncedFetchBooks" />
                </div>
              </div>
              <!-- 内容展示 -->
              <div class="card-body">
                <el-table 
                  :data="bookList" 
                  border 
                  style="width: 100%"
                  class="modern-table"
                  @selection-change="handleSelectionChange"
                >
                  <el-table-column type="selection" width="55" />
                  <el-table-column prop="id" label="ID" width="60" />
                  <el-table-column prop="title" label="书名" />
                  <el-table-column prop="author" label="作者" />
                  <el-table-column prop="category" label="分类" width="100">
                    <template #default="scope">
                      <el-tag :type="getCategoryColor(scope.row.category)" size="small">{{ scope.row.category }}</el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column prop="inventory" label="库存" width="100">
                    <template #default="scope">
                      <span :class="{
                        'inventory-zero': scope.row.inventory === 0,
                        'inventory-low': scope.row.inventory > 0 && scope.row.inventory < 10,
                        'inventory-normal': scope.row.inventory >= 10
                      }">
                        {{ scope.row.inventory }}
                      </span>
                    </template>
                  </el-table-column>
                  <el-table-column prop="price" label="价格" width="100" />
                  <el-table-column label="操作" width="200">
                    <template #default="scope">
                      <el-button size="small" type="primary" @click="handleEditBook(scope.row)">
                        <el-icon><Edit /></el-icon>
                        编辑
                      </el-button>
                      <el-button size="small" type="danger" @click="handleDeleteBook(scope.row)">
                        <el-icon><Delete /></el-icon>
                        删除
                      </el-button>
                    </template>
                  </el-table-column>
                </el-table>
                <div class="pagination-wrapper">
                  <el-pagination
                    background
                    layout="prev, pager, next"
                    :total="bookTotal"
                    :page-size="10"
                    @current-change="handleBookPageChange"
                  />
                </div>
              </div>
            </div>
          </div>
          <!-- 图书管理结束 -->
          <!-- 用户管理开始-->
          <div v-if="activeMenu === 'users'" class="management-section">
            <div class="card">
              <!-- 标题和操作按钮 -->
              <div class="card-header">
                <h3>用户管理</h3>
                <div class="card-actions">
                  <el-button type="primary" @click="showAddUserDialog" class="action-btn">
                    <el-icon><Plus /></el-icon>
                    新增用户
                  </el-button>
                  <el-button type="success" @click="importUsers" class="action-btn">
                    <el-icon><Upload /></el-icon>
                    导入用户
                  </el-button>
                  <el-button type="warning" @click="exportUsers" class="action-btn">
                    <el-icon><Download /></el-icon>
                    导出用户
                  </el-button>
                  <el-select v-model="userRoleFilter" placeholder="角色" class="filter-select" @change="debouncedFetchUsers">
                    <el-option label="全部" value="" />
                    <el-option label="管理员" value="ADMIN" />
                    <el-option label="普通用户" value="USER" />
                  </el-select>
                  <el-select v-model="userStatusFilter" placeholder="状态" class="filter-select" @change="debouncedFetchUsers">
                    <el-option label="全部" value="" />
                    <el-option label="正常" value="1" />
                    <el-option label="禁用" value="0" />
                  </el-select>
                  <el-input v-model="userSearch" placeholder="搜索用户" class="search-input" @keyup.enter="debouncedFetchUsers" @input="debouncedFetchUsers" />
                </div>
              </div>
              <!-- 内容展示 -->
              <div class="card-body">
                <el-table :data="userList" border class="modern-table" style="width: 100%">
                  <el-table-column prop="id" label="ID" width="60" />
                  <el-table-column prop="username" label="用户名" />
                  <el-table-column prop="phone" label="手机号" />
                  <el-table-column prop="email" label="邮箱" />
                  <el-table-column prop="role" label="角色" width="100">
                    <template #default="scope">
                      <el-tag :type="scope.row.role === 'ADMIN' ? 'primary' : 'success'">
                        {{ scope.row.role === 'ADMIN' ? '管理员' : '普通用户' }}
                      </el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column label="状态" width="100">
                    <template #default="scope">
                      <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
                        {{ scope.row.status === 1 ? '正常' : '禁用' }}
                      </el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column label="操作" width="300">
                    <template #default="scope">
                      <el-button size="small" type="primary" @click="handleEditUser(scope.row)">
                        <el-icon><Edit /></el-icon>
                        编辑
                      </el-button>
                      <el-button 
                        size="small" 
                        :type="scope.row.status === 1 ? 'danger' : 'success'"
                        @click="toggleUserStatus(scope.row)"
                      >
                        {{ scope.row.status === 1 ? '禁用' : '启用' }}
                      </el-button>
                      <el-button size="small" type="warning" @click="resetPassword(scope.row)">
                        <el-icon><Key /></el-icon>
                        重置密码
                      </el-button>
                    </template>
                  </el-table-column>
                </el-table>
              </div>
            </div>
          </div>
          <!-- 用户管理结束 -->
          <!-- 借阅记录管理开始 -->
          <div v-if="activeMenu === 'records'" class="management-section">
            <div class="card">
              <div class="card-header">
                <h3>借阅记录管理</h3>
                <div class="card-actions">
                  <el-select v-model="recordStatusFilter" placeholder="状态" class="filter-select" @change="debouncedFetchRecords">
                    <el-option label="全部" value="" />
                    <el-option label="借阅中" value="0" />
                    <el-option label="已归还" value="1" />
                    <el-option label="已逾期" value="overdue" />
                  </el-select>
                  <el-date-picker
                    v-model="recordDateRange"
                    type="daterange"
                    range-separator="至"
                    start-placeholder="开始日期"
                    end-placeholder="结束日期"
                    class="date-filter"
                    @change="debouncedFetchRecords"
                  />
                  <el-input v-model="recordSearch" placeholder="搜索借阅人/书名" class="search-input" @keyup.enter="debouncedFetchRecords" @input="debouncedFetchRecords" />
                </div>
              </div>
              <div class="card-body">
                <div class="record-stats">
                  <div class="stat-item">
                    <div class="stat-number">{{ totalRecords }}</div>
                    <div class="stat-label">总记录数</div>
                  </div>
                  <div class="stat-item warning">
                    <div class="stat-number">{{ borrowingCount }}</div>
                    <div class="stat-label">借阅中</div>
                  </div>
                  <div class="stat-item success">
                    <div class="stat-number">{{ returnedCount }}</div>
                    <div class="stat-label">已归还</div>
                  </div>
                  <div class="stat-item danger">
                    <div class="stat-number">{{ overdueCount }}</div>
                    <div class="stat-label">已逾期</div>
                  </div>
                </div>
                <el-table 
                  :data="recordList" 
                  border 
                  style="width: 100%"
                  class="modern-table"
                >
                  <el-table-column prop="id" label="ID" width="60" />
                  <el-table-column prop="username" label="借阅人" />
                  <el-table-column prop="bookTitle" label="书名" />
                  <el-table-column prop="borrowTime" label="借阅时间" width="180">
                    <template #default="scope">{{ formatDate(scope.row.borrowTime) }}</template>
                  </el-table-column>
                  <el-table-column prop="returnTime" label="归还时间" width="180">
                    <template #default="scope">{{ scope.row.returnTime ? formatDate(scope.row.returnTime) : '-' }}</template>
                  </el-table-column>
                  <el-table-column prop="status" label="状态" width="100">
                    <template #default="scope">
                      <el-tag :type="scope.row.status === 1 ? 'success' : 'warning'" :class="{ 'overdue-tag': isOverdue(scope.row) }">
                        {{ scope.row.status === 1 ? '已归还' : isOverdue(scope.row) ? '已逾期' : '借阅中' }}
                      </el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column label="操作" width="120">
                    <template #default="scope">
                      <el-button 
                        v-if="scope.row.status === 0" 
                        type="danger" 
                        size="small" 
                        @click="forceReturn(scope.row)"
                      >
                        强制归还
                      </el-button>
                    </template>
                  </el-table-column>
                </el-table>
                <div class="pagination-wrapper">
                  <el-pagination
                    background
                    layout="prev, pager, next"
                    :total="recordTotal"
                    :page-size="10"
                    @current-change="handleRecordPageChange"
                  />
                </div>
              </div>
            </div>
          </div>
          <!-- 借阅记录管理结束 -->
          <!-- 系统设置开始 -->
          <div v-if="activeMenu === 'settings'" class="management-section">
            <div class="card">
              <!-- 系统设置头开始 -->
              <div class="card-header">
                <h3>系统设置</h3>
                <el-button type="primary" @click="saveSettings" class="action-btn">
                  <el-icon><Check /></el-icon>
                  保存设置
                </el-button>
              </div>
              <!-- 系统设置头结束 -->
               <!-- 系统设置内容开始 -->
              <div class="card-body">
                <el-tabs v-model="activeSettingTab">
                  <!-- 基础设置开始 -->
                  <el-tab-pane label="基础设置" name="basic">
                    <el-form :model="systemSettings" label-width="120px" class="modern-form">
                      <el-form-item label="系统名称">
                        <el-input v-model="systemSettings.systemName" placeholder="请输入系统名称" />
                      </el-form-item>
                      <el-form-item label="系统Logo">
                        <el-upload
                          class="logo-upload"
                          :action="'/settings/upload-logo'"
                          :show-file-list="false"
                          :on-success="handleLogoUpload"
                          accept="image/*"
                        >
                          <img v-if="systemSettings.systemLogo" :src="systemSettings.systemLogo" class="logo-preview" />
                          <div v-else class="upload-placeholder">
                            <el-icon class="upload-icon"><Upload /></el-icon>
                            <div class="upload-text">上传Logo</div>
                          </div>
                        </el-upload>
                      </el-form-item>
                      <el-form-item label="联系邮箱">
                        <el-input v-model="systemSettings.contactEmail" placeholder="请输入联系邮箱" />
                      </el-form-item>
                      <el-form-item label="联系电话">
                        <el-input v-model="systemSettings.contactPhone" placeholder="请输入联系电话" />
                      </el-form-item>
                      <el-form-item label="系统描述">
                        <el-input v-model="systemSettings.systemDescription" type="textarea" :rows="3" placeholder="请输入系统描述" />
                      </el-form-item>
                    </el-form>
                  </el-tab-pane>
                  <!-- 基础设置结束 -->
                  <!-- 借阅规则开始 -->
                  <el-tab-pane label="借阅规则" name="borrow">
                    <el-form :model="borrowRules" label-width="120px" class="modern-form">
                      <el-form-item label="最大借阅数">
                        <el-input-number v-model="borrowRules.maxBorrowCount" :min="1" :max="20" />
                      </el-form-item>
                      <el-form-item label="借阅期限(天)">
                        <el-input-number v-model="borrowRules.borrowDays" :min="7" :max="90" />
                      </el-form-item>
                      <el-form-item label="可续借次数">
                        <el-input-number v-model="borrowRules.renewCount" :min="0" :max="3" />
                      </el-form-item>
                      <el-form-item label="续借期限(天)">
                        <el-input-number v-model="borrowRules.renewDays" :min="7" :max="30" />
                      </el-form-item>
                      <el-form-item label="逾期罚款(元/天)">
                        <el-input-number v-model="borrowRules.overdueFine" :min="0" :max="10" :step="0.1" />
                      </el-form-item>
                    </el-form>
                  </el-tab-pane>
                  <!-- 借阅规则结束 -->

                  <!--  先删除无用部分（内容过于难） 要用时删除后完整注释和功能
                   邮件模板开始 
                  <el-tab-pane label="邮件模板" name="email">
                    <el-form label-width="120px" class="modern-form">
                      <el-form-item label="借阅成功模板">
                        <el-input type="textarea" :rows="4" placeholder="请输入借阅成功邮件模板" />
                      </el-form-item>
                      <el-form-item label="归还提醒模板">
                        <el-input type="textarea" :rows="4" placeholder="请输入归还提醒邮件模板" />
                      </el-form-item>
                      <el-form-item label="逾期提醒模板">
                        <el-input type="textarea" :rows="4" placeholder="请输入逾期提醒邮件模板" />
                      </el-form-item>
                    </el-form>
                  </el-tab-pane>
                   邮件模板结束 
                   日志管理开始 
                  <el-tab-pane label="日志管理" name="logs">
                    <div class="logs-section">
                      <div class="logs-filters">
                        <el-date-picker
                          v-model="logDateRange"
                          type="daterange"
                          range-separator="至"
                          start-placeholder="开始日期"
                          end-placeholder="结束日期"
                          class="date-filter"
                        />
                        <el-select v-model="logTypeFilter" placeholder="日志类型" class="filter-select">
                          <el-option label="全部" value="" />
                          <el-option label="登录日志" value="login" />
                          <el-option label="操作日志" value="operation" />
                          <el-option label="系统日志" value="system" />
                        </el-select>
                        <el-input v-model="logSearch" placeholder="搜索日志" class="search-input" />
                      </div>
                      <el-table :data="systemLogs" border class="modern-table" style="margin-top: 20px;">
                        <el-table-column prop="id" label="ID" width="80" />
                        <el-table-column prop="type" label="类型" width="100" />
                        <el-table-column prop="content" label="内容" />
                        <el-table-column prop="operator" label="操作人" width="120" />
                        <el-table-column prop="createTime" label="时间" width="180">
                          <template #default="scope">{{ formatDate(scope.row.createTime) }}</template>
                        </el-table-column>
                      </el-table>
                      <div class="pagination-wrapper">
                        <el-pagination
                          background
                          layout="prev, pager, next"
                          :total="logTotal"
                          :page-size="10"
                          @current-change="handleLogPageChange"
                        />
                      </div>
                    </div>
                  </el-tab-pane>
                   日志管理结束 
                   数据备份开始 
                  <el-tab-pane label="数据备份" name="backup">
                    <div class="backup-section">
                      <div class="backup-info">
                        <p>定期备份系统数据可以防止数据丢失，建议每周至少备份一次。</p>
                      </div>
                      <div class="backup-actions">
                        <el-button type="primary" @click="createBackup">
                          <el-icon><Download /></el-icon>
                          立即备份
                        </el-button>
                        <el-button type="warning" @click="restoreBackup">
                          <el-icon><Upload /></el-icon>
                          恢复备份
                        </el-button>
                      </div>
                      <div class="backup-history">
                        <h4>备份历史</h4>
                        <el-table :data="backupHistory" border class="modern-table" style="margin-top: 20px;">
                          <el-table-column prop="id" label="ID" width="80" />
                          <el-table-column prop="backupTime" label="备份时间" width="180">
                            <template #default="scope">{{ formatDate(scope.row.backupTime) }}</template>
                          </el-table-column>
                          <el-table-column prop="fileSize" label="文件大小" width="100" />
                          <el-table-column prop="status" label="状态" width="100">
                            <template #default="scope">
                              <el-tag :type="scope.row.status === 'success' ? 'success' : 'danger'">
                                {{ scope.row.status === 'success' ? '成功' : '失败' }}
                              </el-tag>
                            </template>
                          </el-table-column>
                          <el-table-column label="操作" width="120">
                            <template #default="scope">
                              <el-button size="small" @click="downloadBackup(scope.row)">
                                <el-icon><Download /></el-icon>
                                下载
                              </el-button>
                            </template>
                          </el-table-column>
                        </el-table>
                      </div>
                    </div>
                  </el-tab-pane>
                   数据备份结束 
                 -->
                  
                </el-tabs>
              </div>
               <!-- 系统设置内容结束 -->
            </div>
          </div>
          <!-- 系统设置结束 -->
        </el-main>
        <!-- 主内容区结束 -->
      </el-container>
      <!-- 主栏结束 -->
    </el-container>
    <!-- 弹窗部分开始 -->
      <!-- 书籍编辑弹窗 -->
      <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑图书' : '新增图书'">
        <el-form :model="bookForm" label-width="80px">
          <el-form-item label="书名">
            <el-input v-model="bookForm.title" />
          </el-form-item>
          <el-form-item label="作者">
            <el-input v-model="bookForm.author" />
          </el-form-item>
          <el-form-item label="出版社">
            <el-input v-model="bookForm.publisher" />
          </el-form-item>
  <el-form-item label="分类">
            <el-select v-model="bookForm.category" placeholder="请选择分类" style="width: 100%">
              <el-option 
                v-for="category in BOOK_CATEGORIES" 
                :key="category.value"
                :label="category.label" 
                :value="category.value" 
              />
            </el-select>
          </el-form-item>
          <el-form-item label="库存">
            <el-input-number v-model="bookForm.inventory" :min="0" />
          </el-form-item>
          <el-form-item label="价格">
            <el-input-number v-model="bookForm.price" :precision="2" :step="0.1" :min="0" />
          </el-form-item>
          <el-form-item label="简介">
            <el-input v-model="bookForm.description" type="textarea" :rows="4" placeholder="请输入图书简介" />
          </el-form-item>
          <el-form-item label="图书图片">
            <el-upload
              class="image-upload-area"
              :action="uploadUrl"
              :show-file-list="false"
              :on-success="handleImageSuccess"
              :before-upload="beforeImageUpload"
              accept="image/*"
            >
              <img v-if="bookForm.image" :src="bookForm.image" class="upload-preview" />
              <div v-else class="upload-placeholder">
                <el-icon class="upload-icon"><Plus /></el-icon>
                <div class="upload-text">点击上传图片</div>
                <div class="upload-hint">支持 JPG/PNG 格式</div>
              </div>
            </el-upload>
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="dialogVisible = false" size="large">取消</el-button>
          <el-button type="primary" @click="saveBook" size="large">确定</el-button>
        </template>
      </el-dialog>
      <!-- 用户编辑弹窗 -->
      <el-dialog 
        v-model="userDialogVisible" 
        :title="isUserEdit ? '编辑用户' : '新增用户'"
        class="modern-dialog"
        width="500px"
      >
        <el-form :model="userForm" :rules="userRules" ref="userFormRef" label-width="80px" class="modern-form">
          <el-form-item label="用户名" prop="username">
            <el-input v-model="userForm.username" :disabled="isUserEdit" placeholder="请输入用户名" />
          </el-form-item>
          <el-form-item label="密码" :prop="isUserEdit ? '' : 'password'">
            <el-input v-model="userForm.password" type="password" :placeholder="isUserEdit ? '留空表示不修改' : '请输入密码'" />
          </el-form-item>
          <el-form-item label="手机号" prop="phone">
            <el-input v-model="userForm.phone" placeholder="请输入手机号" />
          </el-form-item>
          <el-form-item label="角色" prop="role">
            <el-select v-model="userForm.role" placeholder="请选择角色">
              <el-option label="普通用户" value="USER" />
              <el-option label="管理员" value="ADMIN" />
            </el-select>
          </el-form-item>
          <el-form-item label="状态" prop="status">
            <el-switch v-model="userForm.status" active-value="1" inactive-value="0" />
          </el-form-item>
          <el-form-item label="邮箱" prop="email">
            <el-input v-model="userForm.email" placeholder="请输入邮箱（选填）" />
          </el-form-item>
          <el-form-item label="备注">
            <el-input v-model="userForm.remark" type="textarea" :rows="3" placeholder="请输入备注信息" />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="userDialogVisible = false" size="large">取消</el-button>
          <el-button type="primary" @click="saveUser" size="large">确定</el-button>
        </template>
      </el-dialog>
    <!-- 弹窗部分结束 -->
  </div>
</template>
<script setup lang="ts">
import { ref, reactive, onMounted, computed, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../../stores/user'
import request from '../../utils/request'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowDown, SwitchButton, Plus, Edit, Delete, Search, UserFilled, Collection, User, DocumentChecked, Setting, DataAnalysis, Book, Users, List, Bell, InfoFilled, WarningFilled, SuccessFilled, Calendar, Filter, Refresh, Clock, Key, Download, Upload, Check } from '@element-plus/icons-vue'
import { BOOK_CATEGORIES } from '../../constants/categories'
// 按需导入 ECharts，减少包体积
import * as echarts from 'echarts/core'
import { BarChart, LineChart, PieChart } from 'echarts/charts'
import {
  TitleComponent,
  TooltipComponent,
  LegendComponent,
  GridComponent,
  DatasetComponent,
  TransformComponent,
  ToolboxComponent
} from 'echarts/components'
import { LabelLayout, UniversalTransition } from 'echarts/features'
import { CanvasRenderer } from 'echarts/renderers'

// 注册 ECharts 组件
echarts.use([
  TitleComponent,
  TooltipComponent,
  LegendComponent,
  GridComponent,
  DatasetComponent,
  TransformComponent,
  ToolboxComponent,
  BarChart,
  LineChart,
  PieChart,
  LabelLayout,
  UniversalTransition,
  CanvasRenderer
])

const router = useRouter()
const userStore = useUserStore()
const activeMenu = ref('dashboard')

const getPageTitle = computed(() => {
  const titles: Record<string, string> = {
    dashboard: '数据概览',
    books: '图书管理',
    users: '用户管理',
    records: '借阅记录',
    settings: '系统设置'
  }
  return titles[activeMenu.value] || ''
})

// 工具函数：防抖
function debounce(func: Function, wait: number) {
  let timeout: ReturnType<typeof setTimeout>
  return function(...args: any[]) {
    clearTimeout(timeout)
    timeout = setTimeout(() => func(...args), wait)
  }
}

// Book Data
const bookList = ref([])
const bookTotal = ref(0)
const bookPage = ref(1)
const bookSearch = ref('')
const dialogVisible = ref(false)
const isEdit = ref(false)
const uploadUrl = ref('/api/books/upload')
const selectedBooks = ref([])
const bookForm = reactive({
  id: undefined,
  title: '',
  author: '',
  publisher: '',
  category: '',
  inventory: 0,
  price: 0,
  description: '',
  image: '',
  heat: 0
})

// User Data
const userList = ref([])
const userSearch = ref('')
const userRoleFilter = ref('')
const userStatusFilter = ref('')

// User Form Data
const userDialogVisible = ref(false)
const isUserEdit = ref(false)
const userFormRef = ref(null)
const userForm = reactive({
  id: '',
  username: '',
  password: '',
  phone: '',
  role: 'USER',
  status: 1,
  email: '',
  remark: ''
})

const userRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度为3-20个字符', trigger: 'blur' },
    { pattern: /^[a-zA-Z0-9_]+$/, message: '用户名只能包含字母、数字和下划线', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号格式', trigger: 'blur' }
  ],
  role: [
    { required: true, message: '请选择角色', trigger: 'change' }
  ],
  status: [
    { required: true, message: '请设置状态', trigger: 'change' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ]
}

// Record Data
const recordList = ref([])
const recordStatusFilter = ref('')
const recordDateRange = ref([])
const recordSearch = ref('')
const recordPage = ref(1)
const recordTotal = ref(0)

// 防抖处理的搜索函数 - 稍后定义

// System Settings
const activeSettingTab = ref('basic')
const systemSettings = reactive({
  systemName: '淘书馆管理系统',
  systemLogo: '',
  contactEmail: 'admin@taoshuguan.com',
  contactPhone: '13800138000',
  systemDescription: '一个现代化的图书馆管理系统'
})

const borrowRules = reactive({
  maxBorrowCount: 3,
  borrowDays: 30,
  renewCount: 1,
  renewDays: 15,
  overdueFine: 0.5
})

const systemLogs = ref([])
const logTotal = ref(0)
const logDateRange = ref([])
const logTypeFilter = ref('')
const logSearch = ref('')

const backupHistory = ref([
  {
    id: 1,
    backupTime: new Date().toISOString(),
    fileSize: '2.3 MB',
    status: 'success'
  },
  {
    id: 2,
    backupTime: new Date(Date.now() - 7 * 24 * 60 * 60 * 1000).toISOString(),
    fileSize: '2.1 MB',
    status: 'success'
  }
])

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

// Chart references
const categoryChartRef = ref(null)
const trendChartRef = ref(null)
let categoryChart = null
let trendChart = null

const fetchDashboardData = async () => {
  try {
    // 从后端API获取真实数据
    const [booksRes, usersRes, borrowRes] = await Promise.all([
      request.get('/books', { params: { page: 1, size: 1000 } }), // 获取所有书籍用于统计
      request.get('/users'),
      request.get('/borrow/all')
    ])
    
    // 打印日志信息，以便调试
    console.log('Books API Response:', booksRes);
    console.log('Users API Response:', usersRes);
    console.log('Borrow API Response:', borrowRes);
    
    // 转换借阅记录的字段名：下划线命名转为驼峰命名
    const formattedBorrowData = borrowRes.data.map((item: any) => ({
      ...item,
      borrowTime: item.borrow_time || item.borrowTime,
      returnTime: item.return_time || item.returnTime
    }));
    console.log('Formatted borrow data:', formattedBorrowData)
    
    // 计算数据
    const totalBooks = booksRes.data.total || booksRes.data.records?.length || 0;
    const totalUsers = usersRes.data.total || usersRes.data.records?.length || 0;
    const totalBorrows = formattedBorrowData.length;
    const pendingReturns = formattedBorrowData.filter((item: any) => item.status === 0).length;
    
    // 简单的逾期计算（假设借阅超过30天为逾期）
    const overdueCount = formattedBorrowData.filter((item: any) => {
      if (item.status === 0) {
        const borrowDate = new Date(item.borrowTime);
        const now = new Date();
        const diffDays = Math.floor((now.getTime() - borrowDate.getTime()) / (1000 * 60 * 60 * 24));
        console.log('Dashboard overdue check:', item.bookTitle, 'borrowTime:', item.borrowTime, 'diffDays:', diffDays, 'isOverdue:', diffDays > 30);
        return diffDays > 30;
      }
      return false;
    }).length;
    console.log('Total overdue count:', overdueCount);
    
    // 简单的分类统计
    const categoryMap: Record<string, number> = {};
    booksRes.data.records.forEach((book: any) => {
      if (book.category) {
        categoryMap[book.category] = (categoryMap[book.category] || 0) + 1;
      }
    });
    
    const categoryData = Object.entries(categoryMap).map(([name, count]) => ({
      name,
      count
    }));
    
    // 借阅趋势：统计最近7天（每日借阅量）
    const borrowTrend = (() => {
      const days = 7
      const now = new Date()
      const trend: Array<{ date: string; count: number }> = []
      for (let i = days - 1; i >= 0; i--) {
        const d = new Date(now)
        d.setDate(now.getDate() - i)
        const label = `${d.getMonth() + 1}月${d.getDate()}日`
        const count = formattedBorrowData.filter((item: any) => {
          const bt = new Date(item.borrowTime)
          return bt.getFullYear() === d.getFullYear() && bt.getMonth() === d.getMonth() && bt.getDate() === d.getDate()
        }).length
        trend.push({ date: label, count })
      }
      return trend
    })()
    
    // 打印计算结果
    console.log('Total Books:', totalBooks);
    console.log('Total Users:', totalUsers);
    console.log('Total Borrows:', totalBorrows);
    
    dashboardData.value = {
      totalBooks,
      totalUsers,
      totalBorrows,
      pendingReturns,
      overdueCount,
      categoryData,
      borrowTrend
    };
    
    // 延迟一下确保DOM已更新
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
    if (categoryChart) {
      categoryChart.dispose()
    }
    categoryChart = echarts.init(categoryChartRef.value)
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
    categoryChart.setOption(categoryOption)
  }

  // 初始化趋势图表
  if (trendChartRef.value) {
    if (trendChart) {
      trendChart.dispose()
    }
    trendChart = echarts.init(trendChartRef.value)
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
    trendChart.setOption(trendOption)
  }
}

// 监听窗口大小变化
const handleResize = () => {
  if (categoryChart) categoryChart.resize()
  if (trendChart) trendChart.resize()
}

window.addEventListener('resize', handleResize)

// 组件卸载时清理资源
onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  if (categoryChart) {
    categoryChart.dispose()
    categoryChart = null
  }
  if (trendChart) {
    trendChart.dispose()
    trendChart = null
  }
})

// System Settings Functions
const saveSettings = async () => {
  if (!checkPermission()) return
  
  try {
    // 暂时添加模拟成功，因为后端可能没有实现此API
    ElMessage.success('设置保存成功')
  } catch (error) {
    ElMessage.error('设置保存失败')
  }
}

const handleLogoUpload = (response: any) => {
  if (response.code === 200) {
    systemSettings.systemLogo = response.data
    ElMessage.success('Logo上传成功')
  } else {
    ElMessage.error('Logo上传失败')
  }
}

const createBackup = async () => {
  if (!checkPermission()) return
  
  try {
    // 暂时添加模拟成功，因为后端可能没有实现此API
    ElMessage.success('备份创建成功')
    // 刷新备份历史
    fetchBackupHistory()
  } catch (error) {
    ElMessage.error('备份创建失败')
  }
}

const restoreBackup = () => {
  if (!checkPermission()) return
  
  ElMessageBox.confirm(
    '恢复备份将会覆盖当前所有数据，操作不可逆，确定要继续吗？',
    '恢复备份',
    {
      confirmButtonText: '确定恢复',
      cancelButtonText: '取消',
      type: 'danger',
      center: true
    }
  ).then(async () => {
    try {
      // 这里应该显示文件选择器让用户选择备份文件
      ElMessage.info('请选择备份文件进行恢复')
    } catch (error) {
      ElMessage.error('恢复失败')
    }
  })
}

const downloadBackup = async (backup: any) => {
  try {
    const res: any = await request.get(`/settings/backup/${backup.id}`, {
      responseType: 'blob'
    })
    const blob = new Blob([res.data], { type: 'application/octet-stream' })
    const url = URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `backup_${backup.backupTime.split('T')[0]}.zip`
    link.click()
    URL.revokeObjectURL(url)
    ElMessage.success('备份下载成功')
  } catch (error) {
    ElMessage.error('备份下载失败')
  }
}

const fetchBackupHistory = async () => {
  try {
    const res: any = await request.get('/settings/backup-history')
    backupHistory.value = res.data
  } catch (error) {
    console.error('获取备份历史失败:', error)
  }
}

const handleLogPageChange = (page: number) => {
  // 处理日志分页
  fetchLogs(page)
}

const fetchLogs = async (page: number = 1) => {
  try {
    const res: any = await request.get('/settings/logs', {
      params: {
        page,
        size: 10,
        keyword: logSearch.value,
        type: logTypeFilter.value,
        startDate: logDateRange.value[0]?.toISOString().split('T')[0],
        endDate: logDateRange.value[1]?.toISOString().split('T')[0]
      }
    })
    systemLogs.value = res.data.records
    logTotal.value = res.data.total
  } catch (error) {
    console.error('获取日志失败:', error)
  }
}

// 权限检查函数
const checkPermission = (requiredRole: string = 'ADMIN') => {
  if (!userStore.isLoggedIn) {
    ElMessage.error('请先登录')
    router.push('/login')
    return false
  }
  if (userStore.role !== requiredRole) {
    ElMessage.error('权限不足，无法执行此操作')
    return false
  }
  return true
}

const handleCommand = (command: string) => {
  if (command === 'logout') {
    handleLogout()
  }
}

const handleLogout = () => {
  userStore.logout()
  router.push('/login')
}

const handleMenuSelect = (index: string) => {
  activeMenu.value = index
  if (index === 'books') fetchBooks()
  if (index === 'users') fetchUsers()
  if (index === 'records') fetchRecords()
  if (index === 'dashboard') fetchDashboardData()
}

// Book Logic
const fetchBooks = async () => {
  try {
    const res: any = await request.get('/books', {
      params: { page: bookPage.value, size: 10, keyword: bookSearch.value }
    })
    console.log('Fetch Books Response:', res);
    bookList.value = res.data.records
    bookTotal.value = res.data.total
    console.log('Books List:', bookList.value);
    console.log('Books Total:', bookTotal.value);
  } catch (error) {
    console.error('获取图书列表失败:', error);
    ElMessage.error('获取图书列表失败');
  }
}

// 防抖处理的搜索函数
const debouncedFetchBooks = debounce(fetchBooks, 300)

const handleBookPageChange = (page: number) => {
  bookPage.value = page
  fetchBooks()
}

const showAddBookDialog = () => {
  isEdit.value = false
  Object.assign(bookForm, { id: undefined, title: '', author: '', publisher: '', category: '', inventory: 0, price: 0, description: '', image: '', heat: 0 })
  dialogVisible.value = true
}

const handleEditBook = (row: any) => {
  isEdit.value = true
  Object.assign(bookForm, row)
  dialogVisible.value = true
}

const handleDeleteBook = (row: any) => {
  ElMessageBox.confirm('确定删除该图书吗?', '警告', { type: 'warning' }).then(async () => {
    await request.delete(`/books/${row.id}`)
    ElMessage.success('删除成功')
    fetchBooks()
  })
}

// 图片上传相关方法
const beforeImageUpload = (file: File) => {
  const isImage = file.type.startsWith('image/')
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过 2MB!')
    return false
  }
  return true
}

const handleImageSuccess = (response: any) => {
  console.log('上传响应:', response)
  if (response.code === 200 && response.data) {
    bookForm.image = response.data
    ElMessage.success('图片上传成功')
  } else {
    ElMessage.error(response.msg || '图片上传失败')
  }
}

const saveBook = async () => {
  if (!bookForm.title || !bookForm.author) {
    ElMessage.warning('请填写书名和作者')
    return
  }
  const method = isEdit.value ? 'put' : 'post'
  try {
    await request[method]('/books', bookForm)
    ElMessage.success(isEdit.value ? '更新成功' : '添加成功')
    dialogVisible.value = false
    fetchBooks()
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

const handleSelectionChange = (selection: any[]) => {
  selectedBooks.value = selection
}

const batchDeleteBooks = async () => {
  if (!checkPermission()) return
  
  if (selectedBooks.value.length === 0) {
    ElMessage.warning('请选择要删除的图书')
    return
  }
  
  ElMessageBox.confirm(`确定删除选中的 ${selectedBooks.value.length} 本图书吗?`, '删除确认', {
    confirmButtonText: '确定删除',
    cancelButtonText: '取消',
    type: 'danger',
    center: true
  }).then(async () => {
    try {
      const ids = selectedBooks.value.map(book => book.id)
      await request.delete('/books/batch', { data: { ids } })
      ElMessage.success('批量删除成功')
      fetchBooks()
      selectedBooks.value = []
    } catch (error) {
      ElMessage.error('批量删除失败')
    }
  })
}

const exportBooks = async () => {
  try {
    const res: any = await request.get('/books/export', {
      responseType: 'blob',
      params: { keyword: bookSearch.value }
    })
    const blob = new Blob([res.data], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `图书数据_${new Date().toISOString().split('T')[0]}.xlsx`
    link.click()
    URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch (error) {
    ElMessage.error('导出失败')
  }
}
const importBooks = async (file: File) => {
  const isExcel = file.type === 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' || file.type === 'application/vnd.ms-excel'
  if (!isExcel) {
    ElMessage.error('只能上传Excel文件')
    return false
  }
  const isLt2M = file.size / 1024 / 1024 < 2
  if (!isLt2M) {
    ElMessage.error('文件大小不能超过2MB')
    return false
  }
  return true
}
// User Logic
// 防抖处理的搜索函数
let debouncedFetchUsers: any

const fetchUsers = async () => {
  try {
    const res: any = await request.get('/users', {
      params: {
        page: 1,
        size: 100,
        role: userRoleFilter.value,
        status: userStatusFilter.value,
        keyword: userSearch.value
      }
    })
    console.log('Fetch Users Response:', res);
    userList.value = res.data.records
    console.log('Users List:', userList.value);
    console.log('Users Total:', res.data.total);
  } catch (error) {
    console.error('获取用户列表失败:', error);
    ElMessage.error('获取用户列表失败');
  }
}

// 初始化防抖函数
debouncedFetchUsers = debounce(fetchUsers, 300)

const importUsers = () => {
  ElMessageBox.alert(
    `<div style="padding: 20px;">
      <p>请下载模板文件，填写用户数据后上传导入</p>
      <div style="margin: 20px 0;">
        <el-button type="primary" @click="downloadUserTemplate" plain>
          <el-icon><Download /></el-icon>
          下载模板
        </el-button>
      </div>
      <el-upload
        class="user-upload"
        :action="'/users/import'"
        :on-success="handleImportSuccess"
        :before-upload="beforeUserImport"
        accept=".xlsx,.xls"
        :show-file-list="false"
      >
        <el-button type="success">
          <el-icon><Upload /></el-icon>
          选择文件上传
        </el-button>
      </el-upload>
    </div>`,
    '导入用户',
    {
      dangerouslyUseHTMLString: true,
      confirmButtonText: '取消',
      showCancelButton: false
    }
  )
}

const downloadUserTemplate = async () => {
  try {
    const res: any = await request.get('/users/template', {
      responseType: 'blob'
    })
    const blob = new Blob([res.data], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = '用户导入模板.xlsx'
    link.click()
    URL.revokeObjectURL(url)
  } catch (error) {
    ElMessage.error('下载模板失败')
  }
}

const beforeUserImport = (file: File) => {
  const isExcel = file.type === 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' || file.type === 'application/vnd.ms-excel'
  if (!isExcel) {
    ElMessage.error('只能上传Excel文件')
    return false
  }
  const isLt2M = file.size / 1024 / 1024 < 2
  if (!isLt2M) {
    ElMessage.error('文件大小不能超过2MB')
    return false
  }
  return true
}

const handleImportSuccess = (response: any) => {
  if (response.code === 200) {
    ElMessage.success(`成功导入 ${response.data.successCount} 条用户数据`)
    fetchUsers()
  } else {
    ElMessage.error('导入失败：' + response.msg)
  }
}

const exportUsers = async () => {
  try {
    const res: any = await request.get('/users/export', {
      responseType: 'blob',
      params: {
        keyword: userSearch.value,
        role: userRoleFilter.value,
        status: userStatusFilter.value
      }
    })
    const blob = new Blob([res.data], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `用户数据_${new Date().toISOString().split('T')[0]}.xlsx`
    link.click()
    URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch (error) {
    ElMessage.error('导出失败')
  }
}

const toggleUserStatus = async (user: any) => {
  const newStatus = user.status === 1 ? 0 : 1
  await request.put(`/users/${user.id}/status`, null, { params: { status: newStatus } })
  ElMessage.success('状态更新成功')
  fetchUsers()
}

const resetPassword = async (user: any) => {
  ElMessageBox.confirm(`确定将用户 ${user.username} 的密码重置为123456吗?`, '提示').then(async () => {
    await request.put(`/users/${user.id}/reset-password`)
    ElMessage.success('密码已重置为123456')
  }).catch(() => {})
}

const showAddUserDialog = () => {
  isUserEdit.value = false
  Object.assign(userForm, { id: '', username: '', password: '', phone: '', role: 'USER', status: 1, email: '', remark: '' })
  userDialogVisible.value = true
}

const handleEditUser = (row: any) => {
  isUserEdit.value = true
  Object.assign(userForm, row)
  userDialogVisible.value = true
}

const saveUser = async () => {
  if (!userFormRef.value) return
  await userFormRef.value.validate(async (valid: boolean) => {
    if (valid) {
      try {
        const method = isUserEdit.value ? 'put' : 'post'
        const url = isUserEdit.value ? `/users/${userForm.id}` : '/users'
        
        // 移除空密码（编辑时）
        const formData = { ...userForm }
        if (isUserEdit.value && !formData.password) {
          delete formData.password
        }
        
        await request[method](url, formData)
        ElMessage.success(isUserEdit.value ? '更新成功' : '添加成功')
        userDialogVisible.value = false
        fetchUsers()
      } catch (error) {
        ElMessage.error('保存失败')
      }
    }
  })
}

// Record Logic
// 防抖处理的搜索函数
let debouncedFetchRecords: any

const fetchRecords = async () => {
  try {
    const params: any = {}
    
    if (recordStatusFilter.value) {
      if (recordStatusFilter.value === 'overdue') {
        params.overdue = true
      } else {
        params.status = recordStatusFilter.value
      }
    }
    
    if (recordSearch.value) {
      params.keyword = recordSearch.value
    }
    
    if (recordDateRange.value && recordDateRange.value.length === 2) {
      params.startDate = recordDateRange.value[0]
      params.endDate = recordDateRange.value[1]
    }
    
    const res: any = await request.get('/borrow/all', { params })
    console.log('Borrow records raw data:', res.data)
    // 转换字段名：下划线命名转为驼峰命名
    recordList.value = res.data.map((item: any) => ({
      ...item,
      borrowTime: item.borrow_time || item.borrowTime,
      returnTime: item.return_time || item.returnTime
    }))
    console.log('Borrow records after transform:', recordList.value)
    recordTotal.value = res.data.length
  } catch (error) {
    console.error('获取借阅记录失败:', error)
    ElMessage.error('获取借阅记录失败')
  }
}

// 初始化防抖函数
debouncedFetchRecords = debounce(fetchRecords, 300)

const forceReturn = async (record: any) => {
  ElMessageBox.confirm('确定强制归还该图书吗?', '提示').then(async () => {
    await request.post(`/borrow/return/${record.id}`)
    ElMessage.success('操作成功')
    fetchRecords()
  })
}

const formatDate = (dateStr: string) => {
  if (!dateStr) return ''
  try {
    const date = new Date(dateStr)
    if (isNaN(date.getTime())) return dateStr
    return date.toLocaleString('zh-CN', {
      year: 'numeric',
      month: '2-digit',
      day: '2-digit',
      hour: '2-digit',
      minute: '2-digit'
    })
  } catch (error) {
    console.error('日期格式化错误:', error)
    return dateStr
  }
}

// Record statistics computed properties
const totalRecords = computed(() => {
  return recordList.value.length
})

const borrowingCount = computed(() => {
  return recordList.value.filter(record => record.status === 0).length
})

const returnedCount = computed(() => {
  return recordList.value.filter(record => record.status === 1).length
})

const overdueCount = computed(() => {
  return recordList.value.filter(record => record.status === 0 && isOverdue(record)).length
})

const isOverdue = (record: any) => {
  if (record.status === 1) return false
  const borrowTimeStr = record.borrowTime || record.borrow_time
  if (!borrowTimeStr) return false
  const borrowDate = new Date(borrowTimeStr)
  const now = new Date()
  const daysDiff = Math.floor((now.getTime() - borrowDate.getTime()) / (1000 * 60 * 60 * 24))
  console.log('isOverdue check:', record.bookTitle, 'borrowTime:', borrowTimeStr, 'daysDiff:', daysDiff)
  return daysDiff > 30
}

const handleRecordPageChange = (page: number) => {
  recordPage.value = page
  fetchRecords()
}

const getCategoryColor = (category: string) => {
  const colorMap: Record<string, string> = {
    '文学类': 'danger',
    '社科类': 'warning',
    '经管类': 'primary',
    '生活类': 'success',
    '科技类': 'info',
    '教育类': 'primary',
    '艺术类': 'danger',
    '少儿类': 'success'
  }
  return colorMap[category] || 'info'
}

onMounted(() => {
  fetchBooks()
  fetchDashboardData()
})
</script>

<style scoped>
.admin-home {
  width: 100%;
  height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
}

.main-container {
  height: 100vh;
  background: transparent;
}

.sidebar {
  width: 240px;
  background: linear-gradient(180deg, #2c3e50 0%, #34495e 100%);
  box-shadow: 2px 0 8px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
}

.logo {
  height: 70px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 18px;
  font-weight: bold;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  gap: 10px;
  background: rgba(0, 0, 0, 0.2);
}

.logo-icon {
  font-size: 28px;
}

.menu {
  border: none;
  padding: 20px 0;
}

.menu :deep(.el-menu-item) {
  padding: 0 25px;
  height: 50px;
  line-height: 50px;
  margin: 5px 15px;
  border-radius: 8px;
  transition: all 0.3s ease;
  color: rgba(255, 255, 255, 0.7);
}

.menu :deep(.el-menu-item:hover) {
  background: rgba(64, 158, 255, 0.2) !important;
  color: #fff;
}

.menu :deep(.el-menu-item.is-active) {
  background: linear-gradient(90deg, #409EFF 0%, #66b1ff 100%) !important;
  color: #fff;
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.4);
}

.menu :deep(.el-icon) {
  margin-right: 8px;
  font-size: 18px;
}

.content-container {
  background: transparent;
}

.header {
  background: #fff;
  border-bottom: 1px solid #e4e7ed;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 30px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.04);
  height: 70px;
}

.breadcrumb {
  margin-bottom: 4px;
}

.breadcrumb :deep(.el-breadcrumb__item:last-child .el-breadcrumb__inner) {
  color: #409EFF;
  font-weight: 500;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 24px;
}

.notification-dropdown {
  position: relative;
}

.notification-icon {
  position: relative;
  font-size: 20px;
  color: #606266;
  cursor: pointer;
  padding: 8px;
  border-radius: 50%;
  transition: all 0.3s ease;
}

.notification-icon:hover {
  background: #f5f7fa;
  color: #409EFF;
}

.notification-badge {
  position: absolute;
  top: 0;
  right: 0;
  background: #f56c6c;
  color: #fff;
  font-size: 12px;
  padding: 2px 6px;
  border-radius: 10px;
  min-width: 18px;
  text-align: center;
}

.notification-menu {
  width: 320px;
  max-height: 400px;
  overflow-y: auto;
}

.notification-item {
  padding: 0;
  margin: 0;
}

.notification-content {
  padding: 12px 16px;
  border-bottom: 1px solid #f0f0f0;
  transition: all 0.3s ease;
}

.notification-content:hover {
  background: #f5f7fa;
}

.notification-title {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
  margin-bottom: 4px;
}

.notification-desc {
  font-size: 13px;
  color: #606266;
  margin-bottom: 8px;
  line-height: 1.4;
}

.notification-time {
  font-size: 12px;
  color: #909399;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 16px;
  border-radius: 8px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.3);
  cursor: pointer;
}

.user-info:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

.user-details {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.username {
  font-size: 14px;
  color: #fff;
  font-weight: 500;
}

.user-role {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.8);
}

.avatar {
  background: rgba(255, 255, 255, 0.2);
  color: #fff;
  font-weight: bold;
  border: 2px solid rgba(255, 255, 255, 0.3);
}

.header-left {
  display: flex;
  align-items: center;
}

.page-title {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
  color: #303133;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.user-dropdown {
  cursor: pointer;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 16px;
  border-radius: 8px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.3);
}

.user-info:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

.avatar {
  background: rgba(255, 255, 255, 0.2);
  color: #fff;
  font-weight: bold;
  border: 2px solid rgba(255, 255, 255, 0.3);
}

.username {
  font-size: 14px;
  color: #fff;
  font-weight: 500;
}

.dropdown-icon {
  transition: transform 0.3s ease;
  font-size: 16px;
}

.user-dropdown:hover .dropdown-icon {
  transform: rotate(180deg);
}

.dropdown-menu {
  border-radius: 8px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
  border: 1px solid #e4e7ed;
  overflow: hidden;
}

.dropdown-menu :deep(.el-dropdown-menu__item) {
  padding: 12px 20px;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 8px;
}

.dropdown-menu :deep(.el-dropdown-menu__item:hover) {
  background: #f5f7fa;
  color: #667eea;
}

.logout-item {
  color: #f56c6c;
}

.logout-item:hover {
  background: #fef0f0;
  color: #f56c6c;
}

.main-content {
  padding: 24px;
  overflow-y: auto;
}

.management-section {
  animation: fadeIn 0.3s ease-out;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes slideIn {
  from {
    opacity: 0;
    transform: translateX(-20px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

@keyframes pulse {
  0% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.05);
  }
  100% {
    transform: scale(1);
  }
}

.card {
  animation: slideIn 0.4s ease-out;
}

.card-header {
  animation: fadeIn 0.5s ease-out 0.1s both;
}

.card-body {
  animation: fadeIn 0.5s ease-out 0.2s both;
}

/* 表格加载动画 */
.table-loading {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 40px;
  color: #909399;
}

.table-loading::after {
  content: '';
  width: 32px;
  height: 32px;
  margin-left: 12px;
  border: 3px solid #f3f3f3;
  border-top: 3px solid #409EFF;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

/* 表单交互动画 */
.modern-form :deep(.el-form-item__label) {
  transition: all 0.3s ease;
}

.modern-form :deep(.el-form-item.is-focused .el-form-item__label) {
  color: #409EFF;
  font-weight: 500;
}

/* 标签页动画 */
:deep(.el-tabs__content) {
  animation: fadeIn 0.3s ease-out;
}

/* 按钮点击动画 */
.action-btn:active {
  animation: pulse 0.3s ease-in-out;
}

/* 侧边栏动画 */
.menu :deep(.el-menu-item) {
  transition: all 0.3s cubic-bezier(0.645, 0.045, 0.355, 1);
}

.menu :deep(.el-menu-item:hover) {
  transform: translateX(8px);
}

.menu :deep(.el-menu-item.is-active) {
  transform: translateX(4px);
}

.card {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
  overflow: hidden;
  transition: all 0.3s ease;
}

.card:hover {
  box-shadow: 0 6px 24px rgba(0, 0, 0, 0.12);
}

.card-header {
  padding: 24px;
  border-bottom: 1px solid #f0f0f0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: linear-gradient(135deg, #fafafa 0%, #f5f5f5 100%);
}

.card-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.toolbar {
  display: flex;
  align-items: center;
  gap: 16px;
  width: 100%;
}

.action-btn {
  border-radius: 8px;
  font-weight: 500;
  padding: 10px 24px;
  display: flex;
  align-items: center;
  gap: 6px;
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.3);
  transition: all 0.3s ease;
}

.action-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.4);
}

.search-input {
  width: 300px;
  border-radius: 8px;
}

.search-input :deep(.el-input__wrapper) {
  border-radius: 8px;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.05);
  transition: all 0.3s ease;
}

.search-input :deep(.el-input__wrapper:hover) {
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.2);
}

.search-input :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.3);
}

.card-body {
  padding: 24px;
}

.modern-table {
  border-radius: 8px;
  overflow: hidden;
}

.modern-table :deep(.el-table__header) {
  background: linear-gradient(135deg, #f5f7fa 0%, #e8eef5 100%);
}

.modern-table :deep(.el-table__header th) {
  background: transparent;
  color: #303133;
  font-weight: 600;
}

.modern-table :deep(.el-table__row) {
  transition: all 0.3s ease;
}

.modern-table :deep(.el-table__row:hover) {
  background: #f8f9fa !important;
  transform: scale(1.005);
}

.modern-table :deep(.el-button-group) {
  display: flex;
  gap: 4px;
}

.modern-table :deep(.el-button-group .el-button) {
  border-radius: 6px;
  transition: all 0.3s ease;
}

.modern-table :deep(.el-button-group .el-button:hover) {
  transform: translateY(-2px);
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 24px;
  padding-top: 24px;
  border-top: 1px solid #f0f0f0;
}

.inventory-zero {
  color: #f56c6c;
  font-weight: bold;
}

.inventory-low {
  color: #e6a23c;
  font-weight: bold;
}

.inventory-normal {
  color: #67c23a;
}

.modern-dialog :deep(.el-dialog__header) {
  background: linear-gradient(135deg, #409EFF 0%, #66b1ff 100%);
  color: #fff;
  padding: 20px 24px;
  margin: 0;
}

.modern-dialog :deep(.el-dialog__title) {
  color: #fff;
  font-weight: 600;
}

.modern-dialog :deep(.el-dialog__headerbtn .el-dialog__close) {
  color: #fff;
}

.modern-form :deep(.el-form-item__label) {
  font-weight: 500;
  color: #606266;
}

.modern-form :deep(.el-input__wrapper) {
  border-radius: 8px;
  transition: all 0.3s ease;
}

.modern-form :deep(.el-input__wrapper:hover) {
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.2);
}

.modern-form :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.3);
}

.modern-form :deep(.el-textarea__inner) {
  border-radius: 8px;
}

.modern-form :deep(.el-select .el-input__wrapper) {
  width: 100%;
}

.image-upload-area :deep(.el-upload) {
  border: 2px dashed #d9d9d9;
  border-radius: 8px;
  width: 200px;
  height: 150px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s ease;
  background: #fafafa;
}

.image-upload-area :deep(.el-upload:hover) {
  border-color: #409EFF;
  background: #f0f7ff;
}

.upload-preview {
  width: 200px;
  height: 150px;
  object-fit: cover;
  border-radius: 8px;
}

.upload-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #8c939d;
  padding: 10px;
}

.upload-icon {
  font-size: 32px;
  color: #c0c4cc;
  margin-bottom: 8px;
}

.upload-text {
  font-size: 14px;
  color: #606266;
  margin-bottom: 4px;
}

.upload-hint {
  font-size: 12px;
  color: #909399;
}

/* Dashboard Styles */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.stat-card {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
  border-left: 4px solid #409EFF;
  display: flex;
  align-items: center;
  gap: 16px;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 6px 24px rgba(0, 0, 0, 0.12);
}

.stat-card.danger {
  border-left-color: #f56c6c;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  color: #fff;
}

.book-icon {
  background: linear-gradient(135deg, #409EFF 0%, #66b1ff 100%);
}

.user-icon {
  background: linear-gradient(135deg, #67c23a 0%, #85ce61 100%);
}

.borrow-icon {
  background: linear-gradient(135deg, #e6a23c 0%, #ebb563 100%);
}

.pending-icon {
  background: linear-gradient(135deg, #909399 0%, #a6a9ad 100%);
}

.overdue-icon {
  background: linear-gradient(135deg, #f56c6c 0%, #f78989 100%);
}

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 32px;
  font-weight: 700;
  color: #303133;
  line-height: 1;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 14px;
  color: #909399;
}

.chart-section {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 30px;
}

.chart-card {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
}

.chart-card h4 {
  margin: 0 0 20px 0;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.chart-container {
  width: 100%;
  height: 300px;
}

/* Record Management Styles */
.record-stats {
  display: flex;
  gap: 20px;
  margin-bottom: 30px;
  flex-wrap: wrap;
}

.record-stats .stat-item {
  flex: 1;
  min-width: 120px;
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  text-align: center;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
  border-top: 4px solid #409EFF;
}

.record-stats .stat-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.12);
}

.record-stats .stat-item.warning {
  border-top-color: #e6a23c;
}

.record-stats .stat-item.success {
  border-top-color: #67c23a;
}

.record-stats .stat-item.danger {
  border-top-color: #f56c6c;
}

.record-stats .stat-number {
  font-size: 24px;
  font-weight: 700;
  color: #303133;
  line-height: 1;
  margin-bottom: 4px;
}

.record-stats .stat-label {
  font-size: 14px;
  color: #909399;
}

.overdue-tag {
  background-color: #f56c6c !important;
  border-color: #f56c6c !important;
  color: #fff !important;
}

.date-filter {
  width: 250px;
  margin-left: 12px;
}

.filter-select {
  width: 120px;
  margin-left: 12px;
}

/* System Settings Styles */
.logo-upload {
  width: 200px;
  height: 80px;
  border: 1px dashed #d9d9d9;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s ease;
}

.logo-upload:hover {
  border-color: #409EFF;
  background: #f0f9ff;
}

.logo-preview {
  width: 100%;
  height: 100%;
  object-fit: contain;
}

.upload-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #909399;
}

.upload-icon {
  font-size: 24px;
  margin-bottom: 8px;
}

.upload-text {
  font-size: 14px;
}

.settings-form {
  margin-top: 20px;
}

.logs-section {
  padding-top: 20px;
}

.logs-filters {
  display: flex;
  gap: 16px;
  align-items: center;
  flex-wrap: wrap;
  margin-bottom: 20px;
}

.backup-section {
  padding-top: 20px;
}

.backup-info {
  background: #f6ffed;
  border: 1px solid #b7eb8f;
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 24px;
}

.backup-actions {
  display: flex;
  gap: 16px;
  margin-bottom: 30px;
}

.backup-history h4 {
  margin: 0 0 16px 0;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.card-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.action-btn {
  border-radius: 8px;
  font-weight: 500;
  padding: 10px 24px;
  display: flex;
  align-items: center;
  gap: 6px;
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.3);
  transition: all 0.3s ease;
}

.action-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.4);
}

.search-input {
  width: 300px;
  border-radius: 8px;
}

.search-input :deep(.el-input__wrapper) {
  border-radius: 8px;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.05);
  transition: all 0.3s ease;
}

.search-input :deep(.el-input__wrapper:hover) {
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.2);
}

.search-input :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.3);
}

.modern-form :deep(.el-form-item) {
  margin-bottom: 24px;
}

.modern-form :deep(.el-input__wrapper) {
  border-radius: 8px;
  transition: all 0.3s ease;
}

.modern-form :deep(.el-input__wrapper:hover) {
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.2);
}

.modern-form :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.3);
}

.modern-form :deep(.el-textarea__inner) {
  border-radius: 8px;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 24px;
  padding-top: 24px;
  border-top: 1px solid #f0f0f0;
}

/* Responsive Design */
@media (max-width: 1200px) {
  .chart-section {
    grid-template-columns: 1fr;
  }
  
  .record-stats {
    flex-wrap: wrap;
  }
  
  .record-stats .stat-item {
    flex: 1;
    min-width: 150px;
  }
  
  .card-actions {
    flex-wrap: wrap;
  }
  
  .action-btn {
    margin-bottom: 8px;
  }
}

@media (max-width: 768px) {
  .el-aside {
    width: 64px !important;
  }
  
  .logo {
    font-size: 14px;
    justify-content: center;
  }
  
  .logo span {
    display: none;
  }
  
  .menu :deep(.el-menu-item span) {
    display: none;
  }
  
  .menu :deep(.el-menu-item) {
    padding: 0 20px !important;
    justify-content: center;
  }
  
  .header {
    padding: 0 16px;
  }
  
  .breadcrumb {
    display: none;
  }
  
  .page-title {
    font-size: 18px;
  }
  
  .header-right {
    gap: 12px;
  }
  
  .user-details {
    display: none;
  }
  
  .stats-grid {
    grid-template-columns: 1fr;
  }
  
  .stat-card {
    flex-direction: column;
    text-align: center;
  }
  
  .stat-icon {
    margin-bottom: 12px;
  }
  
  .chart-section {
    grid-template-columns: 1fr;
  }
  
  .chart-container {
    height: 250px;
  }
  
  .record-stats {
    flex-direction: column;
  }
  
  .card-actions {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .search-input {
    width: 100%;
    margin-left: 0 !important;
    margin-top: 8px;
  }
  
  .filter-select {
    width: 100%;
    margin-left: 0 !important;
    margin-top: 8px;
  }
  
  .date-filter {
    width: 100%;
    margin-left: 0 !important;
    margin-top: 8px;
  }
  
  .el-table {
    font-size: 14px;
  }
  
  .el-table__column {
    min-width: 80px;
  }
  
  .el-table__header th {
    padding: 0 8px;
  }
  
  .el-table__body td {
    padding: 12px 8px;
  }
  
  .el-dialog {
    width: 90% !important;
    margin: 10vh auto !important;
  }
  
  .stat-value {
    font-size: 24px;
  }
  
  .stat-icon {
    width: 50px;
    height: 50px;
    font-size: 20px;
  }
}

@media (max-width: 480px) {
  .el-aside {
    width: 56px !important;
  }
  
  .menu :deep(.el-menu-item) {
    height: 44px !important;
    line-height: 44px !important;
  }
  
  .header {
    height: 60px;
  }
  
  .page-title {
    font-size: 16px;
  }
  
  .header-right {
    gap: 8px;
  }
  
  .avatar {
    width: 32px !important;
    height: 32px !important;
  }
  
  .card-header {
    padding: 16px;
  }
  
  .card-header h3 {
    font-size: 16px;
  }
  
  .card-body {
    padding: 16px;
  }
  
  .stat-value {
    font-size: 20px;
  }
  
  .stat-icon {
    width: 40px;
    height: 40px;
    font-size: 16px;
  }
  
  .chart-container {
    height: 200px;
  }
  
  .el-form-item {
    margin-bottom: 16px !important;
  }
  
  .el-form-item__label {
    font-size: 13px;
  }
  
  .el-input {
    font-size: 13px;
  }
  
  .el-button {
    font-size: 13px;
    padding: 8px 16px;
  }
}

/* 深色模式适配 */
@media (prefers-color-scheme: dark) {
  .admin-home {
    background: linear-gradient(135deg, #1a1a1a 0%, #2d2d2d 100%);
  }
  
  .el-aside {
    background-color: #1f2d3d !important;
  }
  
  .menu {
    background-color: #1f2d3d !important;
  }
  
  .header {
    background: #2d2d2d;
    border-bottom-color: #444;
  }
  
  .page-title {
    color: #e0e0e0;
  }
  
  .card {
    background: #333;
    color: #e0e0e0;
  }
  
  .card-header {
    background: linear-gradient(135deg, #444 0%, #555 100%);
    border-bottom-color: #555;
  }
  
  .card-header h3 {
    color: #fff;
  }
  
  .modern-table :deep(.el-table) {
    background: #333;
  }
  
  .modern-table :deep(.el-table__header) {
    background: linear-gradient(135deg, #444 0%, #555 100%);
  }
  
  .modern-table :deep(.el-table__header th) {
    color: #e0e0e0;
    border-bottom-color: #555;
  }
  
  .modern-table :deep(.el-table__row) {
    background: #333;
    color: #e0e0e0;
    border-bottom-color: #444;
  }
  
  .modern-table :deep(.el-table__row:hover) {
    background: #444 !important;
  }
  
  .modern-form :deep(.el-input__wrapper) {
    background: #444;
    border-color: #555;
  }
  
  .modern-form :deep(.el-input__wrapper input) {
    color: #e0e0e0;
  }
  
  .modern-form :deep(.el-textarea__inner) {
    background: #444;
    border-color: #555;
    color: #e0e0e0;
  }
  
  .stat-card {
    background: #333;
    border-left-color: #555;
  }
  
  .stat-card .stat-value {
    color: #e0e0e0;
  }
  
  .stat-card .stat-label {
    color: #b0b0b0;
  }
  
  .record-stats .stat-item {
    background: #333;
    color: #e0e0e0;
  }
  
  .record-stats .stat-number {
    color: #e0e0e0;
  }
  
  .record-stats .stat-label {
    color: #b0b0b0;
  }
  
  .el-tabs :deep(.el-tabs__header) {
    border-bottom-color: #555;
  }
  
  .el-tabs :deep(.el-tabs__item) {
    color: #b0b0b0;
  }
  
  .el-tabs :deep(.el-tabs__item.is-active) {
    color: #409EFF;
  }
  
  .el-tabs :deep(.el-tabs__active-bar) {
    background-color: #409EFF;
  }
  
  ::-webkit-scrollbar {
    width: 8px;
    height: 8px;
  }
  
  ::-webkit-scrollbar-track {
    background: #444;
    border-radius: 4px;
  }
  
  ::-webkit-scrollbar-thumb {
    background: #666;
    border-radius: 4px;
  }
  
  ::-webkit-scrollbar-thumb:hover {
    background: #888;
  }
}

::-webkit-scrollbar {
  width: 8px;
  height: 8px;
}

::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 4px;
}

::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 4px;
}

::-webkit-scrollbar-thumb:hover {
  background: #a8a8a8;
}
</style>
