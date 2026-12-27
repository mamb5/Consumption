const hasProcess = typeof process !== 'undefined' && process.env
const envBaseUrl = hasProcess ? process.env.UNI_APP_BASE_URL : ''
const isDevEnv = typeof __DEV__ !== 'undefined' ? __DEV__ : false
const isDevProcess = hasProcess && process.env.NODE_ENV === 'development'
let isDev = isDevEnv || isDevProcess

if (!isDev) {
  try {
    const info = uni.getSystemInfoSync()
    if (info && info.platform === 'devtools') {
      isDev = true
    }
  } catch (e) {
    // ignore
  }
}

const config = {
  baseUrl: envBaseUrl || (isDev ? 'http://localhost:9999' : 'https://api.yourdomain.com'),
  timeout: 15000,
  debug: isDev,
}

export default config
