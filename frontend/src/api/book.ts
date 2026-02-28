// 书籍相关接口
import request from '../utils/request'

export const bookApi = {
  // 获取书籍列表
  getBooks: (params: { page?: number; limit?: number; keyword?: string; category?: string }) => {
    return request.get('/books', { params })
  },
  // 获取书籍详情
  getBookDetail: (id: string) => {
    return request.get(`/books/${id}`)
  },
  // 搜索书籍
  searchBooks: (keyword: string) => {
    return request.get('/books/search', { params: { keyword } })
  },
  // 获取推荐书籍
  getRecommendedBooks: () => {
    return request.get('/books/recommended')
  },
  // 获取热门书籍
  getHotBooks: () => {
    return request.get('/books/hot')
  }
}

export default bookApi
