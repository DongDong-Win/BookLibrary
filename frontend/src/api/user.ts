// 用户相关接口
import request from '../utils/request'

export const userApi = {
  // 登录
  login: (data: { username: string; password: string }) => {
    return request.post('/auth/login', data)
  },
  // 注册
  register: (data: { username: string; password: string; email: string; phone: string }) => {
    return request.post('/auth/register', data)
  },
  // 获取用户信息
  getUserInfo: () => {
    return request.get('/auth/login')
  },
// 修改密码
  changePassword: (data: { oldPassword: string; newPassword: string; confirmPassword: string }) => {
  return request.put('/users/password', {
    oldPassword: data.oldPassword,
    newPassword: data.newPassword,
    confirmPassword: data.confirmPassword
  })
},
  // 修改邮箱
  changeEmail: (data: { email: string; code: string }) => {
    return request.put('/users', {
      email: data.email
    })
  },
  // 修改手机号
  changePhone: (data: { phone: string; code: string }) => {
    return request.put('/users', {
      phone: data.phone
    })
  },
  // 发送邮箱验证码
  sendEmailCode: (email: string) => {
    return request.post('/auth/register', {
      email: email
    })
  },
  // 发送手机验证码
  sendPhoneCode: (phone: string) => {
    return request.post('/auth/register', {
      phone: phone
    })
  },
  // 开启两步验证
  enableTwoFactor: (data: { code: string }) => {
    return request.post('/auth/login', data)
  },
  // 关闭两步验证
  disableTwoFactor: (data: { code: string }) => {
    return request.post('/auth/login', data)
  }
}

export default userApi
