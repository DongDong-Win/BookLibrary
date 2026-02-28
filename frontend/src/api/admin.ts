// 管理员相关接口
import request from '../utils/request'

export const adminApi = {
  // 获取用户列表
  getUsers: (params: { page?: number; limit?: number; keyword?: string; role?: string; status?: string }) => {
    return request.get('/admin/users', { params })
  },
  // 创建用户
  createUser: (data: { username: string; password: string; email: string; phone: string; role: string }) => {
    return request.post('/admin/users', data)
  },
  // 更新用户
  updateUser: (id: string, data: { email?: string; phone?: string; role?: string; status?: string }) => {
    return request.put(`/admin/users/${id}`, data)
  },
  // 删除用户
  deleteUser: (id: string) => {
    return request.delete(`/admin/users/${id}`)
  },
  // 添加书籍
  addBook: (data: FormData) => {
    return request.post('/admin/books', data, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
  },
  // 更新书籍
  updateBook: (id: string, data: FormData) => {
    return request.put(`/admin/books/${id}`, data, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
  },
  // 删除书籍
  deleteBook: (id: string) => {
    return request.delete(`/admin/books/${id}`)
  },
  // 获取所有借阅记录
  getAllBorrowRecords: (params: { page?: number; limit?: number; userId?: string; bookId?: string; status?: string }) => {
    return request.get('/admin/borrow/records', { params })
  },
  // 统计数据
  getStatistics: () => {
    return request.get('/admin/statistics')
  }
}

export default adminApi
