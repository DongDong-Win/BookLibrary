// API 统一导出入口
import { userApi } from './user'
import { bookApi } from './book'
import { borrowApi } from './borrow'
import { adminApi } from './admin'
import { announcementApi } from './announcement'
import { categoryApi } from './category'

// 导出单个 API 模块
export {
  userApi,
  bookApi,
  borrowApi,
  adminApi,
  announcementApi,
  categoryApi
}

// 导出统一 API 对象
export default {
  user: userApi,
  book: bookApi,
  borrow: borrowApi,
  admin: adminApi,
  announcement: announcementApi,
  category: categoryApi
}
