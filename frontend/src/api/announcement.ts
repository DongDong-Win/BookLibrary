// 公告相关接口
import request from '../utils/request'

export const announcementApi = {
  // 获取公告列表
  getAnnouncements: (params: { page?: number; limit?: number }) => {
    return request.get('/announcements', { params })
  },
  // 获取公告详情
  getAnnouncementDetail: (id: string) => {
    return request.get(`/announcements/${id}`)
  },
  // 创建公告
  createAnnouncement: (data: { title: string; content: string; type: string }) => {
    return request.post('/admin/announcements', data)
  },
  // 更新公告
  updateAnnouncement: (id: string, data: { title?: string; content?: string; type?: string }) => {
    return request.put(`/admin/announcements/${id}`, data)
  },
  // 删除公告
  deleteAnnouncement: (id: string) => {
    return request.delete(`/admin/announcements/${id}`)
  }
}

export default announcementApi
