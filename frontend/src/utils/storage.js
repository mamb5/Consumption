const ACCESS_TOKEN_KEY = 'access_token'
const REFRESH_TOKEN_KEY = 'refresh_token'
const ACCESS_EXPIRE_KEY = 'access_expire_seconds'
const REFRESH_EXPIRE_KEY = 'refresh_expire_seconds'

export const setTokens = (payload) => {
  uni.setStorageSync(ACCESS_TOKEN_KEY, payload.accessToken || '')
  uni.setStorageSync(REFRESH_TOKEN_KEY, payload.refreshToken || '')
  uni.setStorageSync(ACCESS_EXPIRE_KEY, payload.accessExpireSeconds || 0)
  uni.setStorageSync(REFRESH_EXPIRE_KEY, payload.refreshExpireSeconds || 0)
}

export const clearTokens = () => {
  uni.removeStorageSync(ACCESS_TOKEN_KEY)
  uni.removeStorageSync(REFRESH_TOKEN_KEY)
  uni.removeStorageSync(ACCESS_EXPIRE_KEY)
  uni.removeStorageSync(REFRESH_EXPIRE_KEY)
}

export const getAccessToken = () => uni.getStorageSync(ACCESS_TOKEN_KEY)
export const getRefreshToken = () => uni.getStorageSync(REFRESH_TOKEN_KEY)
