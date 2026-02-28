// 借阅相关接口
import request from '../utils/request'

export const borrowApi = {
  // 借阅书籍
  borrowBook: (bookId: string) => {
    return request.post(`/borrow/${bookId}`)
  },
  // 归还书籍
  returnBook: (borrowId: string) => {
    return request.post(`/borrow/return/${borrowId}`)
  },
  // 获取用户借阅记录
  getBorrowRecords: (params: { page?: number; limit?: number; status?: string }) => {
    return request.get('/borrow/my')
  },
  // 获取借阅详情
  getBorrowDetail: (id: string) => {
    return request.get(`/borrow/${id}`)
  },
  // 续借书籍
  renewBook: (borrowId: string) => {
    return request.post(`/borrow/renew/${borrowId}`)
  }
}

export default borrowApi
