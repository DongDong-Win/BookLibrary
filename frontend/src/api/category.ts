// 分类相关接口
import request from '../utils/request'

export const categoryApi = {
  // 获取所有分类
  getCategories: () => {
    return request.get('/categories')
  },
  // 添加分类
  addCategory: (data: { name: string; description: string }) => {
    return request.post('/admin/categories', data)
  },
  // 更新分类
  updateCategory: (id: string, data: { name?: string; description?: string }) => {
    return request.put(`/admin/categories/${id}`, data)
  },
  // 删除分类
  deleteCategory: (id: string) => {
    return request.delete(`/admin/categories/${id}`)
  }
}

export default categoryApi
