<template>
  <view class="page">
    <view class="bg-orb orb-1"></view>
    <view class="bg-orb orb-2"></view>
    <view class="bg-orb orb-3"></view>

    <view class="hero">
      <view class="brand">
        <view class="brand-mark">
          <text class="brand-mark-text">手</text>
        </view>
        <view class="brand-text">
          <text class="brand-title">剁手日记</text>
          <text class="brand-subtitle">把每一笔消费都写成故事</text>
        </view>
      </view>

      <view class="card float-in">
        <view class="card-header">
          <text class="card-title">微信一键登录</text>
          <text class="card-tag">安全 · 快速</text>
        </view>
        <text class="card-desc">登录后自动同步你的消费日记</text>

        <button class="jelly-btn" :loading="loading" @tap="handleLogin">立即登录</button>

        <text v-if="errorMessage" class="error-text">{{ errorMessage }}</text>
      </view>

      <view class="note">
        <text>“愿每次消费都值得被记录。”</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { onLoad } from '@dcloudio/uni-app'
import { ref } from 'vue'
import { wechatLogin } from '@/services/auth'
import { getAccessToken, setTokens } from '@/utils/storage'

const loading = ref(false)
const errorMessage = ref('')

const handleLogin = async () => {
  loading.value = true
  errorMessage.value = ''
  try {
    const data = await wechatLogin()
    setTokens(data)
    uni.switchTab({ url: '/pages/home/index' })
  } catch (e) {
    errorMessage.value = e?.message || '登录失败，请重试'
  } finally {
    loading.value = false
  }
}

onLoad(() => {
  if (getAccessToken()) {
    uni.switchTab({ url: '/pages/home/index' })
  }
})
</script>

<style>
.page {
  position: relative;
  min-height: 100vh;
  padding: 100rpx 44rpx 160rpx;
  background: var(--bg);
  overflow: hidden;
  font-family: "Outfit", "PingFang SC", "Hiragino Sans GB", "Microsoft YaHei", sans-serif;
  color: var(--ink-900);
}

.bg-orb {
  position: absolute;
  border-radius: 999rpx;
  opacity: 0.25;
  filter: blur(6rpx);
}

.orb-1 {
  width: 320rpx;
  height: 320rpx;
  left: -140rpx;
  top: 80rpx;
  background: radial-gradient(circle, rgba(255, 215, 194, 0.9) 0%, rgba(255, 215, 194, 0) 70%);
}

.orb-2 {
  width: 360rpx;
  height: 360rpx;
  right: -150rpx;
  top: 120rpx;
  background: radial-gradient(circle, rgba(126, 200, 255, 0.55) 0%, rgba(126, 200, 255, 0) 70%);
}

.orb-3 {
  width: 240rpx;
  height: 240rpx;
  left: 40rpx;
  bottom: 140rpx;
  background: radial-gradient(circle, rgba(196, 246, 228, 0.75) 0%, rgba(196, 246, 228, 0) 70%);
}

.hero {
  position: relative;
  z-index: 1;
  display: flex;
  flex-direction: column;
  gap: 36rpx;
}

.brand {
  display: flex;
  align-items: center;
  gap: 22rpx;
}

.brand-mark {
  width: 76rpx;
  height: 76rpx;
  border-radius: 24rpx;
  background: linear-gradient(135deg, var(--jelly), var(--jelly-deep));
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 24rpx 60rpx rgba(255, 77, 58, 0.3);
}

.brand-mark-text {
  color: #fff;
  font-size: 34rpx;
  font-weight: 700;
}

.brand-text {
  display: flex;
  flex-direction: column;
}

.brand-title {
  font-size: 46rpx;
  font-weight: 700;
  letter-spacing: 2rpx;
}

.brand-subtitle {
  margin-top: 6rpx;
  font-size: 24rpx;
  color: var(--ink-500);
}

.card {
  position: relative;
  background: var(--card);
  border-radius: var(--radius);
  padding: 36rpx;
  box-shadow: var(--shadow);
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12rpx;
}

.card-title {
  font-size: 32rpx;
  font-weight: 700;
}

.card-tag {
  font-size: 20rpx;
  color: var(--jelly-deep);
  padding: 6rpx 18rpx;
  border-radius: 999rpx;
  background: rgba(255, 122, 90, 0.22);
  border: 1rpx solid rgba(255, 122, 90, 0.35);
  font-weight: 700;
}

.card-desc {
  margin-top: 12rpx;
  font-size: 24rpx;
  color: var(--ink-500);
}

.jelly-btn {
  margin-top: 28rpx;
  height: 88rpx;
  line-height: 88rpx;
  border-radius: 999rpx;
  background: linear-gradient(135deg, #ff5a3f, #ff2d1c);
  color: #ffffff;
  font-size: 30rpx;
  font-weight: 700;
  text-shadow: 0 2rpx 6rpx rgba(0, 0, 0, 0.18);
  border: 1rpx solid rgba(255, 255, 255, 0.35);
  box-shadow: 0 18rpx 36rpx rgba(255, 77, 58, 0.3);
}

.error-text {
  margin-top: 16rpx;
  color: #c2410c;
  font-size: 24rpx;
}

.note {
  text-align: center;
  font-size: 22rpx;
  color: var(--ink-500);
}

.float-in {
  animation: floatIn var(--anim-duration, 520ms) var(--anim-ease, ease-out) both;
}

@keyframes floatIn {
  from {
    opacity: 0;
    transform: translateY(18rpx);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
</style>
