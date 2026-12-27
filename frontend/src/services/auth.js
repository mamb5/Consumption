import { request } from '@/utils/request'

const loginWithCode = (code) =>
  request({
    url: '/auth/wechat-login',
    method: 'POST',
    data: { code },
  })

export const wechatLogin = async () => {
  const loginRes = await new Promise((resolve, reject) => {
    uni.login({
      provider: 'weixin', // 指定微信登录提供商
      success: resolve,
      fail: (err) => {
        console.error('[wx.login] fail', err)
        reject(new Error(err?.errMsg || 'wx.login 失败'))
      },
    })
  })
  if (!loginRes || !loginRes.code) {
    throw new Error('wx.login 未返回有效 code')
  }

  return loginWithCode(loginRes.code)
}
