import config from './config'
import { getAccessToken, getRefreshToken, setTokens, clearTokens } from './storage'

let refreshingPromise = null

const refreshAccessToken = () => {
  if (refreshingPromise) return refreshingPromise
  const refreshToken = getRefreshToken()
  if (!refreshToken) {
    return Promise.reject(new Error('缺少刷新令牌'))
  }
  refreshingPromise = new Promise((resolve, reject) => {
    uni.request({
      url: `${config.baseUrl}/auth/refresh`,
      method: 'POST',
      data: { refreshToken },
      header: { 'Content-Type': 'application/json' },
      timeout: config.timeout,
      success: (res) => {
        const { statusCode, data: body } = res
        if (statusCode === 200 && body && body.code === 0) {
          setTokens(body.data)
          return resolve(body.data)
        }
        return reject(new Error(body?.message || '刷新失败'))
      },
      fail: (err) => reject(err),
      complete: () => {
        refreshingPromise = null
      },
    })
  })
  return refreshingPromise
}

const handleHttpError = (statusCode) => {
  let message = '网络请求异常'
  switch (statusCode) {
    case 400:
      message = '请求参数错误'
      break
    case 401:
      message = '未授权，请登录'
      break
    case 403:
      message = '拒绝访问'
      break
    case 404:
      message = '请求的资源不存在'
      break
    case 409:
      message = '请勿重复提交'
      break
    case 429:
      message = '请求过于频繁，请稍后再试'
      break
    case 500:
      message = '服务器内部错误'
      break
    case 502:
      message = '网关错误'
      break
    case 503:
      message = '服务不可用'
      break
    case 504:
      message = '网关超时'
      break
    default:
      message = `网络请求错误(${statusCode})`
  }
  return new Error(message)
}

const handleRequestError = (error, defaultMessage) => {
  let message = defaultMessage
  if (error && error.errMsg) {
    if (error.errMsg.includes('timeout')) {
      message = '请求超时，请检查网络连接'
    } else if (error.errMsg.includes('fail')) {
      message = '网络连接失败，请检查网络设置'
    } else if (error.errMsg.includes('Network Authentication Required')) {
      message = '网络认证失败'
    }
  }
  if (config.debug && error) {
    console.log('请求错误详情:', { error, baseUrl: config.baseUrl })
    if (error.errMsg && error.errMsg.includes('Network Authentication Required')) {
      message = `开发环境：无法连接到后端服务，请检查地址: ${config.baseUrl}`
    }
  }
  return new Error(message)
}

export const request = (options) =>
  new Promise((resolve, reject) => {
    const {
      url,
      method = 'GET',
      data,
      header,
      responseType,
      raw = false,
      showLoading = true,
      loadingTitle = '加载中...',
      _retry = false,
    } = options || {}

    const defaultHeader = {
      'Content-Type': 'application/json',
    }

    const token = getAccessToken()
    if (token) {
      defaultHeader.Authorization = `Bearer ${token}`
    }

    const mergedHeader = Object.assign({}, defaultHeader, header || {})

    const normalizedMethod = String(method || 'GET').toUpperCase()
    if (normalizedMethod !== 'GET' && normalizedMethod !== 'OPTIONS') {
      if (!mergedHeader['Idempotency-Key']) {
        mergedHeader['Idempotency-Key'] = options?.idempotencyKey || `${Date.now()}-${Math.random().toString(36).slice(2, 10)}`
      }
    }

    if (showLoading) {
      uni.showLoading({ title: loadingTitle, mask: true })
    }

    uni.request({
      url: `${config.baseUrl}${url}`,
      method,
      data,
      header: mergedHeader,
      responseType,
      timeout: config.timeout,
      success: (res) => {
        if (config.debug) {
          console.log('[request]', url, res.statusCode, res.data)
        }
        const { statusCode, data: body } = res
        if (raw && statusCode >= 200 && statusCode < 300) {
          return resolve(res.data)
        }
        if (statusCode === 401 || (body && body.code === 401)) {
          if (!_retry) {
            return refreshAccessToken()
              .then(() => request({ ...options, _retry: true, showLoading: false }))
              .then(resolve)
              .catch((err) => {
                clearTokens()
                uni.reLaunch({ url: '/pages/index/index' })
                reject(new Error(err?.message || body?.message || '未登录或登录已过期'))
              })
          }
          clearTokens()
          uni.reLaunch({ url: '/pages/index/index' })
          return reject(new Error(body?.message || '未登录或登录已过期'))
        }
        if (statusCode === 200) {
          if (body && body.code === 0) {
            return resolve(body.data)
          }
          return reject(new Error(body?.message || '请求失败'))
        }
        return reject(handleHttpError(statusCode))
      },
      fail: (err) => {
        if (config.debug) {
          console.error('[request] fail', url, err)
        }
        reject(handleRequestError(err, '请求失败'))
      },
      complete: () => {
        if (showLoading) {
          uni.hideLoading()
        }
      },
    })
  })
