import { request } from '@/utils/request'

export const getProfile = () => request({ url: '/user/profile' })
export const updateProfile = (data) =>
  request({ url: '/user/profile', method: 'PUT', data })
export const bindPhone = (code) =>
  request({ url: '/user/phone', method: 'POST', data: { code } })
