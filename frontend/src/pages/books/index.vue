<template>
  <view class="page">
    <view class="bg-orb orb-1"></view>
    <view class="bg-orb orb-2"></view>
    <view class="bg-orb orb-3"></view>

    <view class="header">
      <view>
        <text class="title">账本管理</text>
        <text class="subtitle">选择与你最相关的账本</text>
      </view>
      <view class="pill" @tap="handleCreateInvite">
        <text class="pill-text">邀请</text>
      </view>
    </view>

    <view class="card card-current float-in">
      <view class="section-head">
        <text class="section-title">当前账本</text>
        <text class="section-desc">正在使用</text>
      </view>
      <view class="current-main">
        <view>
          <text class="current-name">{{ currentBook?.name || '未设置' }}</text>
          <text class="current-meta">{{ formatBookType(currentBook?.type) }} · {{ currentBook?.role || '—' }}</text>
        </view>
        <view class="badge">ACTIVE</view>
      </view>
      <text class="current-note">记账会默认进入这个账本</text>
    </view>

    <view class="card card-list float-in delay-1">
      <view class="section-head">
        <text class="section-title">可用账本</text>
        <text class="section-desc">点击切换</text>
      </view>
      <view v-if="books.length === 0" class="empty">还没有其他账本</view>
      <view v-for="book in books" :key="book.id" class="book-row" @tap="switchBook(book)">
        <view class="book-left">
          <view class="book-dot" :class="badgeClass(book)"></view>
          <view>
            <text class="book-name">{{ book.name }}</text>
            <text class="book-meta">{{ formatBookType(book.type) }} · {{ book.role }}</text>
          </view>
        </view>
        <view class="book-action" :class="{ active: book.id === currentBook?.id }">
          {{ book.id === currentBook?.id ? '当前' : '切换' }}
        </view>
      </view>
    </view>

    <view class="card card-create float-in delay-2">
      <view class="section-head">
        <text class="section-title">创建共享账本</text>
        <text class="section-desc">与家人/朋友一起记账</text>
      </view>
      <view class="input-wrap">
        <text class="input-label">账本名称</text>
        <input class="input" v-model="newBookName" placeholder="例如：我们的小家" />
      </view>
      <view class="jelly-btn" @tap="handleCreateBook">创建账本</view>
      <text class="hint">共享账本支持成员协作与预算跟踪</text>
    </view>

    <view class="card card-join float-in delay-3">
      <view class="section-head">
        <text class="section-title">加入共享账本</text>
        <text class="section-desc">填写邀请码</text>
      </view>
      <view class="join-wrap">
        <input class="join-input" v-model="joinCode" placeholder="例如：ABCD89" />
        <view class="ghost-btn" @tap="handleAcceptInvite">加入账本</view>
      </view>
      <text class="join-tip">邀请人可在账本页生成邀请码</text>
    </view>

    <text v-if="errorMessage" class="error-text">{{ errorMessage }}</text>

    <view v-if="showInviteSheet" class="sheet-mask">
      <view class="sheet">
        <text class="sheet-title">邀请已生成</text>
        <text class="sheet-code">{{ inviteCode }}</text>
        <text class="sheet-sub">有效期至 {{ inviteExpires }}</text>
        <view class="sheet-actions">
          <view class="sheet-btn" @tap="copyInviteCode">复制邀请码</view>
          <view class="sheet-btn ghost" @tap="showInviteSheet = false">关闭</view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { onShow } from '@dcloudio/uni-app'
import { ref } from 'vue'
import { acceptBookInvite, createBook, createBookInvite, getCurrentBook, listBooks, setCurrentBook } from '@/services/book'

const books = ref([])
const currentBook = ref(null)
const newBookName = ref('')
const errorMessage = ref('')
const showInviteSheet = ref(false)
const inviteCode = ref('')
const inviteExpires = ref('')
const joinCode = ref('')

const fetchBooks = async () => {
  errorMessage.value = ''
  try {
    currentBook.value = await getCurrentBook()
    books.value = (await listBooks()) || []
  } catch (err) {
    errorMessage.value = err?.message || '获取账本失败'
  }
}

onShow(() => {
  fetchBooks()
})

const switchBook = async (book) => {
  if (!book || book.id === currentBook.value?.id) return
  try {
    await setCurrentBook(book.id)
    await fetchBooks()
    uni.showToast({ title: '已切换', icon: 'success' })
  } catch (err) {
    errorMessage.value = err?.message || '切换失败'
  }
}

const handleCreateBook = async () => {
  if (!newBookName.value.trim()) {
    uni.showToast({ title: '请输入账本名称', icon: 'none' })
    return
  }
  try {
    await createBook({ name: newBookName.value.trim(), type: 'SHARED' })
    newBookName.value = ''
    await fetchBooks()
    uni.showToast({ title: '创建成功', icon: 'success' })
  } catch (err) {
    errorMessage.value = err?.message || '创建失败'
  }
}

const handleCreateInvite = async () => {
  const bookId = currentBook.value?.id
  if (!bookId) {
    uni.showToast({ title: '请先选择账本', icon: 'none' })
    return
  }
  try {
    const resp = await createBookInvite(bookId)
    inviteCode.value = resp?.code || ''
    inviteExpires.value = resp?.expiresAt || ''
    showInviteSheet.value = true
  } catch (err) {
    errorMessage.value = err?.message || '生成邀请失败'
  }
}

const copyInviteCode = () => {
  if (!inviteCode.value) return
  uni.setClipboardData({
    data: inviteCode.value,
    success: () => {
      uni.showToast({ title: '已复制', icon: 'success' })
    },
  })
}

const handleAcceptInvite = async () => {
  if (!joinCode.value.trim()) {
    uni.showToast({ title: '请输入邀请码', icon: 'none' })
    return
  }
  try {
    await acceptBookInvite(joinCode.value.trim())
    joinCode.value = ''
    await fetchBooks()
    uni.showToast({ title: '已加入', icon: 'success' })
  } catch (err) {
    errorMessage.value = err?.message || '加入失败'
  }
}

const formatBookType = (type) => {
  if (type === 'PERSONAL') return '个人账本'
  if (type === 'SHARED') return '共享账本'
  return '账本'
}

const badgeClass = (book) => {
  if (book?.type === 'SHARED') return 'dot-shared'
  return 'dot-personal'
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
  width: 280rpx;
  height: 280rpx;
  left: -120rpx;
  top: 100rpx;
  background: radial-gradient(circle, rgba(255, 215, 194, 0.9) 0%, rgba(255, 215, 194, 0) 70%);
}

.orb-2 {
  width: 360rpx;
  height: 360rpx;
  right: -140rpx;
  top: 260rpx;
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

.card-current {
  background: linear-gradient(155deg, rgba(255, 255, 255, 0.98), rgba(255, 245, 238, 0.9));
}

.section-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16rpx;
}

.section-title {
  font-size: 26rpx;
  font-weight: 600;
}

.section-desc {
  font-size: 22rpx;
  color: var(--ink-400);
}

.current-main {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 10rpx;
}

.current-name {
  font-size: 32rpx;
  font-weight: 700;
}

.current-meta {
  font-size: 22rpx;
  color: var(--ink-400);
}

.badge {
  padding: 8rpx 18rpx;
  border-radius: 999rpx;
  background: #111827;
  color: #fff;
  font-size: 20rpx;
  letter-spacing: 1rpx;
}

.current-note {
  margin-top: 12rpx;
  font-size: 22rpx;
  color: var(--ink-400);
}

.book-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16rpx 0;
  border-top: 1rpx solid rgba(18, 18, 18, 0.06);
}

.book-row:first-of-type {
  border-top: none;
}

.book-left {
  display: flex;
  align-items: center;
  gap: 16rpx;
}

.book-dot {
  width: 18rpx;
  height: 18rpx;
  border-radius: 999rpx;
}

.dot-personal {
  background: var(--jelly);
  box-shadow: 0 0 0 6rpx rgba(255, 122, 90, 0.18);
}

.dot-shared {
  background: #10b981;
  box-shadow: 0 0 0 6rpx rgba(16, 185, 129, 0.18);
}

.book-name {
  font-size: 26rpx;
  font-weight: 600;
}

.book-meta {
  font-size: 22rpx;
  color: var(--ink-400);
}

.book-action {
  padding: 8rpx 18rpx;
  border-radius: 999rpx;
  background: rgba(18, 18, 18, 0.06);
  color: var(--ink-700);
  font-size: 22rpx;
}

.book-action.active {
  background: #111827;
  color: #fff;
}

.input-wrap {
  margin-top: 10rpx;
}

.input-label {
  font-size: 22rpx;
  color: var(--ink-400);
}

.input {
  margin-top: 12rpx;
  background: rgba(255, 255, 255, 0.9);
  border-radius: 20rpx;
  padding: 18rpx 20rpx;
  font-size: 26rpx;
  border: 1rpx solid rgba(18, 18, 18, 0.08);
}

.jelly-btn {
  margin-top: 18rpx;
  text-align: center;
  padding: 18rpx 0;
  border-radius: 999rpx;
  background: linear-gradient(135deg, #ff5a3f, #ff2d1c);
  color: #fff;
  font-size: 26rpx;
  font-weight: 600;
  text-shadow: 0 2rpx 6rpx rgba(0, 0, 0, 0.18);
  border: 1rpx solid rgba(255, 255, 255, 0.35);
  box-shadow: 0 14rpx 30rpx rgba(255, 77, 58, 0.32);
}

.hint {
  margin-top: 12rpx;
  font-size: 22rpx;
  color: var(--ink-400);
}

.join-wrap {
  margin-top: 8rpx;
}

.join-input {
  background: rgba(255, 255, 255, 0.9);
  border-radius: 20rpx;
  padding: 18rpx 20rpx;
  font-size: 28rpx;
  letter-spacing: 4rpx;
  border: 1rpx solid rgba(18, 18, 18, 0.08);
}

.ghost-btn {
  margin-top: 18rpx;
  text-align: center;
  padding: 16rpx 0;
  border-radius: 999rpx;
  background: rgba(18, 18, 18, 0.06);
  color: var(--ink-700);
  font-size: 24rpx;
}

.join-tip {
  margin-top: 12rpx;
  font-size: 22rpx;
  color: var(--ink-400);
}

.empty {
  padding: 24rpx 0;
  font-size: 24rpx;
  color: var(--ink-400);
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

.sheet-code {
  font-size: 44rpx;
  letter-spacing: 6rpx;
  margin-top: 20rpx;
  display: block;
}

.sheet-sub {
  font-size: 22rpx;
  color: var(--ink-400);
  margin-top: 8rpx;
  display: block;
}

.sheet-actions {
  margin-top: 26rpx;
  display: flex;
  gap: 16rpx;
}

.sheet-btn {
  flex: 1;
  text-align: center;
  padding: 16rpx 0;
  border-radius: 999rpx;
  background: linear-gradient(135deg, var(--jelly), var(--jelly-deep));
  color: #fff;
  font-size: 24rpx;
  font-weight: 600;
}

.sheet-btn.ghost {
  background: rgba(18, 18, 18, 0.06);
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
