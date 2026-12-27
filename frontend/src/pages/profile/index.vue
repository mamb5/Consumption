<template>
  <view class="page">
    <view class="bg-orb orb-1"></view>
    <view class="bg-orb orb-2"></view>
    <view class="bg-orb orb-3"></view>

    <view class="header">
      <view>
        <text class="title">我的日记页</text>
        <text class="subtitle">把账号打磨得更像你</text>
      </view>
      <view class="pill" @tap="goPremium">
        <text class="pill-text">高级版</text>
      </view>
    </view>

    <view class="card card-hero float-in">
      <view class="avatar-stack">
        <image class="avatar" :src="avatarUrl" mode="aspectFill" />
        <button class="avatar-btn" open-type="chooseAvatar" @chooseavatar="onChooseAvatar">更换头像</button>
      </view>
      <view class="hero-main">
        <text class="hero-label">昵称</text>
        <input class="hero-input" type="nickname" v-model="nicknameDraft" placeholder="输入你的昵称" />
        <text class="hero-note">头像与昵称会同步到你的记账日记</text>
        <view class="hero-actions">
          <view class="jelly-btn" @tap="saveProfileDraft">保存修改</view>
          <view v-if="!hasProfile" class="ghost-btn" @tap="handleGetUserProfile">一键授权</view>
        </view>
      </view>
    </view>

    <view class="bento float-in delay-1">
      <view class="card stat-card">
        <text class="stat-value">{{ streakDays }}</text>
        <text class="stat-label">记账天数</text>
      </view>
      <view class="card stat-card">
        <text class="stat-value">¥ {{ monthExpense }}</text>
        <text class="stat-label">本月支出</text>
      </view>
      <view class="card stat-card">
        <text class="stat-value">{{ saveTrend }}</text>
        <text class="stat-label">节省趋势</text>
      </view>
    </view>

    <view class="card menu-card float-in delay-2">
      <view class="menu-row" @tap="goBooks">
        <view>
          <text class="menu-title">账本管理</text>
          <text class="menu-desc">个人账本 / 共享账本切换</text>
        </view>
        <text class="menu-arrow">›</text>
      </view>
      <view class="menu-row" @tap="goBudget">
        <view>
          <text class="menu-title">预算周期</text>
          <text class="menu-desc">周 / 月 / 自定义预算</text>
        </view>
        <text class="menu-arrow">›</text>
      </view>
      <view class="menu-row" @tap="goCategory">
        <view>
          <text class="menu-title">分类管理</text>
          <text class="menu-desc">自定义消费分类</text>
        </view>
        <text class="menu-arrow">›</text>
      </view>
      <view class="menu-row" @tap="goPayment">
        <view>
          <text class="menu-title">支付方式</text>
          <text class="menu-desc">维护常用支付方式</text>
        </view>
        <text class="menu-arrow">›</text>
      </view>
      <view class="menu-row" @tap="goPrivacy">
        <view>
          <text class="menu-title">隐私政策</text>
          <text class="menu-desc">数据使用与权限说明</text>
        </view>
        <text class="menu-arrow">›</text>
      </view>
    </view>

    <view class="card premium-card float-in delay-3">
      <text class="premium-title">解锁高级版</text>
      <text class="premium-desc">自动识别账单 · 共享账本 · 年度报告</text>
      <view class="jelly-btn" @tap="goPremium">了解更多</view>
    </view>

    <button class="logout-btn" @tap="handleLogout">退出登录</button>

    <text v-if="errorMessage" class="error-text">{{ errorMessage }}</text>

    <view v-if="showAvatarSheet" class="sheet-mask">
      <view class="sheet">
        <text class="sheet-title">请选择头像</text>
        <button class="sheet-btn" open-type="chooseAvatar" @chooseavatar="onChooseAvatar">选择头像</button>
        <view class="sheet-cancel" @tap="showAvatarSheet = false">取消</view>
      </view>
    </view>

    <view class="fab" @tap="goAdd">
      <view class="fab-button">
        <text class="fab-plus">+</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { computed, ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { getProfile, updateProfile } from '@/services/user'
import { getLedgerSummary, listLedgerEntries } from '@/services/ledger'
import { clearTokens } from '@/utils/storage'

const profile = ref(null)
const errorMessage = ref('')
const defaultAvatar = '/static/logo.png'
const showAvatarSheet = ref(false)
const pendingNickname = ref('')
const nicknameDraft = ref('')
const streakDays = ref(0)
const monthExpense = ref('0.00')
const saveTrend = ref('0%')

const fetchProfile = async () => {
  errorMessage.value = ''
  try {
    profile.value = await getProfile()
    nicknameDraft.value = profile.value?.nickname || profile.value?.name || ''
  } catch (e) {
    errorMessage.value = e?.message || '获取用户信息失败'
  }
}

const avatarUrl = computed(() => {
  const data = profile.value || {}
  return data.avatarUrl || data.avatar || defaultAvatar
})

const hasProfile = computed(() => {
  const data = profile.value || {}
  return Boolean(data.nickname || data.name || data.avatarUrl || data.avatar)
})

onShow(() => {
  fetchProfile()
  fetchStats()
})

const handleLogout = () => {
  uni.showModal({
    title: '确认退出',
    content: '确定要退出登录吗？',
    success: (res) => {
      if (!res.confirm) return
      clearTokens()
      uni.reLaunch({ url: '/pages/index/index' })
    },
  })
}

const goPremium = () => {
  uni.navigateTo({ url: '/pages/premium/index' })
}

const goBooks = () => {
  uni.navigateTo({ url: '/pages/books/index' })
}

const goBudget = () => {
  uni.navigateTo({ url: '/pages/budget/index' })
}

const goCategory = () => {
  uni.navigateTo({ url: '/pages/category/index' })
}

const goPayment = () => {
  uni.navigateTo({ url: '/pages/payment/index' })
}

const goPrivacy = () => {
  uni.navigateTo({ url: '/pages/privacy/index' })
}

const goAdd = () => {
  uni.navigateTo({ url: '/pages/add/index' })
}


const handleGetUserProfile = () => {
  if (!uni.getUserProfile) {
    uni.showToast({ title: '请在微信小程序中使用', icon: 'none' })
    return
  }
  uni.getUserProfile({
    desc: '用于展示头像与昵称',
    success: async (res) => {
      const { nickName, avatarUrl } = res.userInfo || {}
      pendingNickname.value = nickName || ''
      showAvatarSheet.value = true
      if (!avatarUrl) return
      try {
        await updateProfile({ nickname: nickName, avatarUrl })
        fetchProfile()
        uni.showToast({ title: '已更新', icon: 'success' })
      } catch (err) {
        errorMessage.value = err?.message || '更新失败'
      }
    },
    fail: () => {
      uni.showToast({ title: '未授权', icon: 'none' })
    },
  })
}

const onChooseAvatar = async (e) => {
  const url = e?.detail?.avatarUrl
  showAvatarSheet.value = false
  if (!url) {
    uni.showToast({ title: '未选择头像', icon: 'none' })
    return
  }
  try {
    await updateProfile({ nickname: pendingNickname.value || undefined, avatarUrl: url })
    fetchProfile()
    uni.showToast({ title: '已更新', icon: 'success' })
  } catch (err) {
    errorMessage.value = err?.message || '更新失败'
  }
}

const saveProfileDraft = async () => {
  try {
    await updateProfile({ nickname: nicknameDraft.value || undefined })
    fetchProfile()
    uni.showToast({ title: '已保存', icon: 'success' })
  } catch (err) {
    errorMessage.value = err?.message || '保存失败'
  }
}

const fetchStats = async () => {
  try {
    const summary = await getLedgerSummary({ month: 'current' })
    monthExpense.value = Number(summary?.expenseTotal || 0).toFixed(2)
    saveTrend.value = summary?.saveTrend || '0%'
  } catch (err) {
    monthExpense.value = '0.00'
    saveTrend.value = '0%'
  }
  streakDays.value = await calculateStreak()
}

const calculateStreak = async () => {
  const end = new Date()
  const start = new Date()
  start.setDate(end.getDate() - 30)
  const pad = (n) => String(n).padStart(2, '0')
  const formatDateTime = (d) =>
    `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}:${pad(d.getSeconds())}`
  try {
    const data = await listLedgerEntries({
      page: 1,
      size: 200,
      startTime: formatDateTime(start),
      endTime: formatDateTime(end),
    })
    const records = Array.isArray(data?.records) ? data.records : data
    const days = new Set(
      (records || []).map((item) => String(item.occurredAt || '').slice(0, 10)).filter(Boolean)
    )
    return days.size
  } catch (err) {
    return 0
  }
}
</script>

<style>
.page {
  position: relative;
  min-height: 100vh;
  padding: 64rpx 40rpx 180rpx;
  background: var(--bg);
  color: var(--ink-900);
  font-family: "Outfit", "PingFang SC", "Hiragino Sans GB", "Microsoft YaHei", sans-serif;
  overflow: hidden;
}

.bg-orb {
  position: absolute;
  border-radius: 999rpx;
  opacity: 0.25;
  filter: blur(6rpx);
}

.orb-1 {
  width: 300rpx;
  height: 300rpx;
  left: -120rpx;
  top: 80rpx;
  background: radial-gradient(circle, rgba(255, 215, 194, 0.9) 0%, rgba(255, 215, 194, 0) 70%);
}

.orb-2 {
  width: 360rpx;
  height: 360rpx;
  right: -140rpx;
  top: 240rpx;
  background: radial-gradient(circle, rgba(126, 200, 255, 0.55) 0%, rgba(126, 200, 255, 0) 70%);
}

.orb-3 {
  width: 240rpx;
  height: 240rpx;
  left: 40rpx;
  bottom: 200rpx;
  background: radial-gradient(circle, rgba(196, 246, 228, 0.75) 0%, rgba(196, 246, 228, 0) 70%);
}

.header {
  position: relative;
  z-index: 1;
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 22rpx;
}

.title {
  font-size: 46rpx;
  font-weight: 700;
}

.subtitle {
  font-size: 24rpx;
  color: var(--ink-500);
  margin-top: 6rpx;
}

.pill {
  padding: 10rpx 20rpx;
  border-radius: 999rpx;
  background: linear-gradient(135deg, rgba(255, 122, 90, 0.18), rgba(255, 215, 194, 0.9));
  border: 1rpx solid rgba(255, 122, 90, 0.35);
  box-shadow: 0 10rpx 24rpx rgba(255, 122, 90, 0.18);
}

.pill-text {
  font-size: 22rpx;
  color: var(--jelly-deep);
  font-weight: 700;
}

.card {
  position: relative;
  z-index: 1;
  background: var(--card);
  border-radius: var(--radius);
  padding: 26rpx;
  box-shadow: var(--shadow);
  margin-bottom: 22rpx;
}

.card-hero {
  display: flex;
  gap: 24rpx;
  background: linear-gradient(150deg, rgba(255, 255, 255, 0.98), rgba(255, 245, 238, 0.9));
}

.avatar-stack {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12rpx;
}

.avatar {
  width: 128rpx;
  height: 128rpx;
  border-radius: 50%;
  border: 4rpx solid rgba(255, 255, 255, 0.9);
  box-shadow: 0 12rpx 24rpx rgba(18, 18, 18, 0.16);
}

.avatar-btn {
  font-size: 22rpx;
  color: var(--ink-700);
  background: rgba(18, 18, 18, 0.06);
  border-radius: 999rpx;
  padding: 6rpx 18rpx;
}

.hero-main {
  flex: 1;
}

.hero-label {
  font-size: 22rpx;
  color: var(--ink-500);
}

.hero-input {
  margin-top: 10rpx;
  padding: 16rpx 20rpx;
  border-radius: 20rpx;
  background: rgba(255, 255, 255, 0.9);
  font-size: 26rpx;
}

.hero-note {
  margin-top: 10rpx;
  font-size: 22rpx;
  color: var(--ink-400);
}

.hero-actions {
  display: flex;
  gap: 14rpx;
  margin-top: 16rpx;
}

.jelly-btn {
  flex: 1;
  text-align: center;
  padding: 12rpx 0;
  border-radius: 999rpx;
  background: linear-gradient(135deg, #ff5a3f, #ff2d1c);
  color: #fff;
  font-size: 24rpx;
  font-weight: 600;
  text-shadow: 0 2rpx 6rpx rgba(0, 0, 0, 0.18);
  border: 1rpx solid rgba(255, 255, 255, 0.35);
  box-shadow: 0 14rpx 30rpx rgba(255, 77, 58, 0.32);
}

.ghost-btn {
  flex: 1;
  text-align: center;
  padding: 12rpx 0;
  border-radius: 999rpx;
  background: rgba(18, 18, 18, 0.06);
  color: var(--ink-700);
  font-size: 24rpx;
}

.bento {
  position: relative;
  z-index: 1;
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16rpx;
  margin-bottom: 22rpx;
}

.stat-card {
  text-align: center;
  background: rgba(255, 255, 255, 0.96);
}

.stat-value {
  font-size: 26rpx;
  font-weight: 700;
}

.stat-label {
  font-size: 20rpx;
  color: var(--ink-400);
  margin-top: 6rpx;
  display: block;
}

.menu-card {
  padding: 10rpx 22rpx;
}

.menu-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 18rpx 0;
  border-top: 1rpx solid rgba(18, 18, 18, 0.06);
}

.menu-row:first-child {
  border-top: none;
}

.menu-title {
  font-size: 26rpx;
  font-weight: 600;
}

.menu-desc {
  font-size: 22rpx;
  color: var(--ink-400);
}

.menu-arrow {
  font-size: 30rpx;
  color: var(--ink-400);
}

.premium-card {
  background: linear-gradient(135deg, rgba(255, 122, 90, 0.18), rgba(255, 215, 194, 0.6));
}

.premium-title {
  font-size: 28rpx;
  font-weight: 600;
}

.premium-desc {
  font-size: 22rpx;
  color: var(--ink-700);
  margin-top: 6rpx;
}

.logout-btn {
  margin-top: 20rpx;
  border-radius: 999rpx;
  background: rgba(18, 18, 18, 0.06);
  color: var(--ink-700);
  border: none;
}

.error-text {
  color: #e11d48;
  font-size: 22rpx;
  margin-top: 12rpx;
}

.sheet-mask {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.35);
  display: flex;
  align-items: flex-end;
  justify-content: center;
  z-index: 9;
}

.sheet {
  width: 100%;
  background: #fff;
  border-radius: 32rpx 32rpx 0 0;
  padding: 36rpx 40rpx 60rpx;
  box-shadow: 0 -20rpx 40rpx rgba(18, 18, 18, 0.16);
}

.sheet-title {
  font-size: 30rpx;
  font-weight: 600;
}

.sheet-btn {
  margin-top: 20rpx;
  text-align: center;
  padding: 14rpx 0;
  background: linear-gradient(135deg, var(--jelly), var(--jelly-deep));
  color: #fff;
  border-radius: 999rpx;
}

.sheet-cancel {
  margin-top: 12rpx;
  text-align: center;
  color: var(--ink-700);
}

.float-in {
  animation: floatIn var(--anim-duration) var(--anim-ease) both;
}

.delay-1 { animation-delay: 120ms; }
.delay-2 { animation-delay: 240ms; }
.delay-3 { animation-delay: 360ms; }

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
