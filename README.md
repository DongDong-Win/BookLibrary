# 图书管理系统 (Library Management System)

## 项目简介

图书管理系统是一个基于前后端分离架构的现代化图书馆管理平台，提供图书管理、用户管理、借阅管理等核心功能，支持普通用户和管理员两种角色。

## 技术栈

### 后端技术
- **Spring Boot 3.2.0** - 现代化Java后端框架
- **MyBatis-Plus 3.5.5** - 增强型ORM框架，简化数据库操作
- **MySQL 8.0** - 关系型数据库
- **Spring Security** - 认证与授权框架
- **JWT** - 无状态身份验证

### 前端技术
- **Vue 3** - 渐进式JavaScript框架
- **TypeScript** - 类型安全的JavaScript超集
- **Element Plus** - 现代化UI组件库
- **ECharts** - 数据可视化图表库
- **Axios** - 基于Promise的HTTP客户端
- **Pinia** - Vue 3官方状态管理库
- **Vue Router** - Vue官方路由库

## 项目结构

```
library-system/
├── backend/              # 后端Spring Boot项目
│   ├── src/main/java/com/library/  # 后端Java源码
│   │   ├── controller/    # 控制器层
│   │   ├── config/        # 配置类
│   │   ├── entity/        # 实体类
│   │   ├── mapper/         # MyBatis Mapper
│   │   ├── service/        # 服务层
│   │   ├── utils/          # 工具类
│   │   └── LibraryApplication.java  # 应用启动类
│   └── src/main/resources/ # 资源文件
├── frontend/             # 前端Vue 3项目
│   ├── src/               # 前端源码
│   │   ├── views/          # 页面组件
│   │   ├── components/     # 通用组件
│   │   ├── utils/          # 工具函数
│   │   ├── router/         # 路由配置
│   │   ├── stores/         # Pinia状态管理
│   │   ├── constants/      # 常量定义
│   │   └── App.vue         # 根组件
│   ├── public/             # 静态资源
│   └── vite.config.ts      # Vite配置
├── sql/                   # 数据库脚本
│   ├── init.sql            # 原始初始化脚本
│   └── init_new.sql        # 最新初始化脚本
└── README.md              # 项目说明文档
```

## 1. 数据库初始化

1. 创建数据库 `library_db`：
   ```sql
   CREATE DATABASE IF NOT EXISTS `library_db` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```

2. 执行初始化脚本：
   - 推荐使用 `library-system/sql/init_new.sql` 脚本，包含完整的图书分类数据
   - 或者使用 `library-system/sql/init.sql` 脚本，包含基础测试数据

3. 默认账号：
   - **管理员账号**：`admin` / `123456`
   - **用户账号**：`user1` / `123456`
   - **用户账号**：`user2` / `123456`

## 2. 后端启动 (Spring Boot)

1. 进入 `library-system/backend` 目录

2. 修改数据库连接信息（如果需要）：
   - 编辑 `src/main/resources/application.yml` 文件
   - 修改数据库用户名和密码

3. 运行后端服务：
   ```bash
   mvn spring-boot:run
   ```
   或者在 IDE 中运行 `com.library.LibraryApplication` 类

4. 服务默认运行在 `http://localhost:8081`

## 3. 前端启动 (Vue 3)

1. 进入 `library-system/frontend` 目录

2. 安装依赖（首次运行时）：
   ```bash
   npm install
   ```

3. 启动开发服务器：
   ```bash
   npm run dev
   ```

4. 访问前端应用：
   - 默认地址：`http://localhost:3000`
   - 如果3000端口被占用，Vite会自动使用其他端口（如3001）

## 4. 核心功能

### 4.1 登录页
- 支持用户名密码登录
- 自动根据角色跳转不同页面（管理员/普通用户）
- 登录状态保持（JWT令牌）

### 4.2 普通用户功能
- **首页**：
  - 图书分类展示
  - 图书搜索（支持关键词和分类筛选）
  - 图书列表（每页10本，支持分页）
  - 图书详情查看
- **借阅功能**：
  - 借阅图书（库存不足时不可借）
  - 查看“我的借阅”记录
  - 归还已借阅图书
- **个人中心**：
  - 借阅统计
  - 阅读偏好设置
  - 通知中心
  - 账号设置（修改密码、邮箱、手机号）

### 4.3 管理员功能
- **仪表盘**：
  - 系统概览（总图书数、总用户数、总借阅数）
  - 图书分类统计（条形图）
  - 借阅趋势分析（折线图）
  - 待归还和逾期记录统计
- **图书管理**：
  - 图书列表（每页10本，支持分页）
  - 图书搜索和筛选
  - 新增图书
  - 编辑图书信息
  - 删除图书
- **用户管理**：
  - 用户列表
  - 禁用/启用用户
  - 重置用户密码
- **借阅管理**：
  - 所有借阅记录查看
  - 强制归还图书
  - 借阅记录筛选

## 5. 系统特性

### 5.1 性能优化
- **数据库索引**：关键字段添加索引，提升查询性能
- **分页查询**：所有列表页面支持分页，减少数据传输
- **缓存机制**：登录状态使用JWT令牌，减少服务器压力

### 5.2 用户体验
- **响应式设计**：适配不同屏幕尺寸
- **动画效果**：平滑的过渡动画和交互反馈
- **错误处理**：友好的错误提示
- **加载状态**：数据加载过程中显示加载动画

### 5.3 安全特性
- **密码验证**：用户密码明文存储和验证
- **角色权限**：基于角色的访问控制
- **API保护**：敏感接口需要认证和授权
- **防SQL注入**：使用MyBatis-Plus参数化查询

## 6. 接口说明

### 6.1 图书相关接口
- `GET /api/books` - 分页查询图书
- `GET /api/books/categories` - 获取所有图书分类
- `POST /api/books` - 新增图书
- `PUT /api/books` - 更新图书
- `DELETE /api/books/{id}` - 删除图书

### 6.2 用户相关接口
- `POST /api/auth/login` - 用户登录
- `POST /api/auth/register` - 用户注册
- `GET /api/users` - 获取用户列表（管理员）
- `PUT /api/users` - 更新用户信息（修改邮箱、手机号）
- `PUT /api/users/password` - 修改用户密码
- `PUT /api/users/{id}/status` - 禁用/启用用户
- `PUT /api/users/{id}/reset-password` - 重置用户密码

### 6.3 借阅相关接口
- `POST /api/borrow` - 借阅图书
- `POST /api/borrow/return` - 归还图书
- `GET /api/borrow/my` - 获取我的借阅记录
- `GET /api/borrow/all` - 获取所有借阅记录（管理员）

## 7. 注意事项

1. **端口配置**：
   - 后端默认端口：8081
   - 前端默认端口：3000
   - 如果端口被占用，需要修改配置文件

2. **数据库连接**：
   - 默认数据库：library_db
   - 默认用户名：root
   - 默认密码：123456
   - 需要根据实际环境修改

3. **CORS配置**：
   - 前端通过Vite代理访问后端API
   - 代理配置在 `frontend/vite.config.ts` 文件中

4. **图书分类**：
   - 系统支持8个图书分类：文学类、社科类、经管类、生活类、科技类、教育类、艺术类、少儿类
   - 分类配置在 `frontend/src/constants/categories.ts` 文件中

5. **分页配置**：
   - 所有列表页面默认每页显示10条记录
   - 分页参数可在API调用时自定义

## 8. 开发环境要求

- **Java**：JDK 17+
- **Maven**：3.6+
- **Node.js**：14.18+ 或 16+
- **MySQL**：8.0+
- **IDE**：推荐 IntelliJ IDEA 或 VS Code

## 9. 部署说明

### 后端部署
1. 构建生产包：
   ```bash
   mvn clean package -DskipTests
   ```

2. 运行jar包：
   ```bash
   java -jar target/backend-0.0.1-SNAPSHOT.jar
   ```

### 前端部署
1. 构建生产包：
   ```bash
   npm run build
   ```

2. 部署dist目录到Web服务器（如Nginx、Apache）

## 10. 常见问题

### 10.1 后端启动失败
- 检查数据库连接是否正确
- 检查端口是否被占用
- 查看控制台错误信息

### 10.2 前端无法访问后端API
- 检查后端服务器是否启动
- 检查Vite代理配置是否正确
- 检查CORS配置是否允许跨域请求

### 10.3 分页功能不工作
- 确保MyBatis-Plus分页插件已正确配置
- 检查前端分页参数传递是否正确

### 10.4 图书分类统计不显示
- 确保已使用新的初始化脚本（init_new.sql）
- 检查前端图表配置是否正确

## 11. 版本历史

### v1.0.0
- 初始版本
- 实现核心功能：用户登录、图书管理、借阅管理
- 支持普通用户和管理员角色
- 前后端分离架构

### v1.1.0
- 优化分页功能（每页10条记录）
- 完善图书分类统计图表
- 改进用户体验和界面设计
- 修复已知bug

### v1.2.0
- 添加用户邮箱字段
- 完善账号设置功能
- 优化登录和注册流程
- 修复安全相关问题

## 12. 贡献指南

1. Fork 项目
2. 创建功能分支
3. 提交代码
4. 推送分支
5. 开启Pull Request

## 13. 许可证

本项目采用 MIT 许可证 - 详见 LICENSE 文件

---

**项目维护**：library-system开发团队
**最后更新**：2026-04-08