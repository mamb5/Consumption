const now = () => Date.now()

export const setCache = (key, value) => {
  try {
    uni.setStorageSync(key, { value, ts: now() })
  } catch (e) {
    // ignore
  }
}

export const getCache = (key, maxAgeMs) => {
  try {
    const data = uni.getStorageSync(key)
    if (!data || !data.ts) return null
    if (maxAgeMs && now() - data.ts > maxAgeMs) return null
    return data.value
  } catch (e) {
    return null
  }
}
