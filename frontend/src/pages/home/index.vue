<template>
  <view class="page">
    <view class="bg-orb orb-1"></view>
    <view class="bg-orb orb-2"></view>
    <view class="bg-orb orb-3"></view>

    <view class="header">
      <view class="header-left">
        <text class="title">本月概览</text>
        <text class="subtitle">{{ monthLabel }} · 继续保持记录</text>
      </view>
      <view class="pill">
        <text class="pill-text">{{ yearLabel }}</text>
      </view>
    </view>

    <view class="bento">
      <view class="card card-hero float-in">
        <text class="label">本月支出</text>
        <text class="amount">¥ {{ formatMoney(summary.expenseTotal) }}</text>
        <view class="meta-row">
          <view class="tag tag-up">{{ summary.saveTrend || '—' }}</view>
          <text class="meta">较上月</text>
        </view>
        <view class="card-actions">
          <view class="jelly-btn" @tap="goAdd">
            <text>记一笔</text>
          </view>
          <view class="ghost-btn" @tap="goLedger">
            <text>账单</text>
          </view>
        </view>
      </view>

      <view class="card card-budget float-in delay-1">
        <text class="label">预算进度</text>
        <view class="ring" :style="{ '--rate': budgetRate }">
          <view class="ring-core">
            <text class="ring-value">{{ budgetRate }}%</text>
            <text class="ring-sub">已用</text>
          </view>
        </view>
        <text class="meta">{{ budgetLabel }}</text>
      </view>

      <view class="card card-income float-in delay-2">
        <text class="label">本月收入</text>
        <text class="amount small">¥ {{ formatMoney(summary.incomeTotal) }}</text>
        <text class="meta">{{ summary.mood || '—' }}</text>
      </view>

      <view class="card card-balance float-in delay-2">
        <text class="label">结余</text>
        <text class="amount small">¥ {{ formatMoney(balanceAmount) }}</text>
        <text class="meta">可自由支配</text>
      </view>
    </view>

    <view class="tool-row float-in delay-3">
      <view class="tool-card" @tap="goBooks">
        <text class="tool-title">账本</text>
        <text class="tool-desc">个人 / 共享</text>
      </view>
      <view class="tool-card" @tap="goBudget">
        <text class="tool-title">预算</text>
        <text class="tool-desc">周期管理</text>
      </view>
      <view class="tool-card" @tap="goStats">
        <text class="tool-title">统计</text>
        <text class="tool-desc">趋势分析</text>
      </view>
    </view>

    <view class="card card-trend float-in delay-4">
      <view class="section-head">
        <text class="section-title">一周趋势</text>
        <text class="section-sub">最近 7 天支出</text>
      </view>
      <view class="bars">
        <view v-for="(h, i) in trendHeights" :key="i" class="bar" :style="{ height: h + 'rpx' }"></view>
      </view>
    </view>

    <view class="card card-list float-in delay-5">
      <view class="section-head">
        <text class="section-title">最近记录</text>
        <text class="section-sub">今天 {{ todayLabel }}</text>
      </view>
      <view class="list">
        <view v-for="item in recent" :key="item.id" class="list-item">
          <view class="list-left">
            <view class="dot" :class="item.type"></view>
            <view>
              <text class="list-title">{{ item.title }}</text>
              <text class="list-sub">{{ item.category }} · {{ item.time }}</text>
            </view>
          </view>
          <text class="list-amount" :class="item.type">{{ item.amount }}</text>
        </view>
        <text v-if="recent.length === 0" class="empty-text">还没有记录，先记一笔吧</text>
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
import { onPullDownRefresh, onShow } from '@dcloudio/uni-app'
import { getLedgerSummary, listLedgerEntries } from '@/services/ledger'
import { getCache, setCache } from '@/utils/cache'

const now = new Date()
const monthLabel = `${now.getMonth() + 1} 月`
const yearLabel = `${now.getFullYear()}`
const todayLabel = now.toISOString().slice(5, 10)

const summary = ref({
  incomeTotal: 0,
  expenseTotal: 0,
  budget: 0,
  saveTrend: '',
  weeklyTrend: [],
  mood: '',
})
const trend = computed(() => (summary.value.weeklyTrend?.length ? summary.value.weeklyTrend : [48, 72, 56, 92, 62, 80, 68]))
const trendHeights = computed(() => normalizeTrend(trend.value))
const recent = ref([])

const formatMoney = (value) => {
  const num = Number(value || 0)
  return num.toFixed(2)
}

const balanceAmount = computed(() => {
  const income = Number(summary.value.incomeTotal || 0)
  const expense = Number(summary.value.expenseTotal || 0)
  return Math.max(0, income - expense).toFixed(2)
})

const budgetRate = computed(() => {
  const budget = Number(summary.value.budget || 0)
  if (!budget) return 0
  const expense = Number(summary.value.expenseTotal || 0)
  return Math.min(100, Math.round((expense / budget) * 100))
})

const budgetLabel = computed(() => {
  const budget = Number(summary.value.budget || 0)
  if (!budget) return '暂无预算'
  return `已用 ¥ ${formatMoney(summary.value.expenseTotal)} / ¥ ${formatMoney(budget)}`
})

const mapRecent = (entry) => {
  const category = entry.category?.name || (entry.type === 'INCOME' ? '收入' : '支出')
  const time = entry.occurredAt ? entry.occurredAt.slice(11, 16) : '--:--'
  return {
    id: entry.id,
    title: entry.title || entry.merchant || entry.note || category,
    category,
    time,
    amount: entry.type === 'INCOME' ? `+¥ ${formatMoney(entry.amount)}` : `-¥ ${formatMoney(entry.amount)}`,
    type: entry.type === 'INCOME' ? 'income' : 'expense',
  }
}

const normalizeTrend = (values) => {
  if (!Array.isArray(values) || values.length === 0) return [40, 40, 40, 40, 40, 40, 40]
  const max = Math.max(...values, 1)
  const minHeight = 36
  const maxHeight = 140
  return values.map((v) => {
    const ratio = v / max
    return Math.round(minHeight + ratio * (maxHeight - minHeight))
  })
}

const fetchSummary = async () => {
  try {
    const data = await getLedgerSummary({ month: 'current' })
    summary.value = data || summary.value
    setCache('cache:home:summary', summary.value)
  } catch (e) {
    const cached = getCache('cache:home:summary', 5 * 60_000)
    if (cached) summary.value = cached
  }
}

const fetchRecent = async () => {
  try {
    const data = await listLedgerEntries({ page: 1, size: 3 })
    const records = Array.isArray(data?.records) ? data.records : data
    recent.value = (records || []).map(mapRecent)
    setCache('cache:home:recent', recent.value)
  } catch (e) {
    const cached = getCache('cache:home:recent', 5 * 60_000)
    if (cached) recent.value = cached
  }
}

onShow(async () => {
  await Promise.allSettled([fetchSummary(), fetchRecent()])
})

onPullDownRefresh(async () => {
  await Promise.allSettled([fetchSummary(), fetchRecent()])
  uni.stopPullDownRefresh()
})

const goAdd = () => uni.navigateTo({ url: '/pages/add/index' })
const goLedger = () => uni.switchTab({ url: '/pages/ledger/index' })
const goBudget = () => uni.navigateTo({ url: '/pages/budget/index' })
const goBooks = () => uni.navigateTo({ url: '/pages/books/index' })
const goStats = () => uni.switchTab({ url: '/pages/stats/index' })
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
  filter: blur(6rpx);
  opacity: 0.25;
}

.orb-1 {
  width: 320rpx;
  height: 320rpx;
  left: -120rpx;
  top: 80rpx;
  background: radial-gradient(circle, rgba(255, 215, 194, 0.9) 0%, rgba(255, 215, 194, 0) 70%);
}

.orb-2 {
  width: 360rpx;
  height: 360rpx;
  right: -140rpx;
  top: 220rpx;
  background: radial-gradient(circle, rgba(126, 200, 255, 0.55) 0%, rgba(126, 200, 255, 0) 70%);
}

.orb-3 {
  width: 260rpx;
  height: 260rpx;
  left: 40rpx;
  bottom: 180rpx;
  background: radial-gradient(circle, rgba(196, 246, 228, 0.75) 0%, rgba(196, 246, 228, 0) 70%);
}

.header {
  position: relative;
  z-index: 1;
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 28rpx;
}

.title {
  font-size: 48rpx;
  font-weight: 700;
  letter-spacing: 1rpx;
}

.subtitle {
  font-size: 24rpx;
  color: var(--ink-500);
  margin-top: 6rpx;
}

.pill {
  padding: 10rpx 22rpx;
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

.bento {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 18rpx;
  position: relative;
  z-index: 1;
  margin-bottom: 24rpx;
}

.card {
  background: var(--card);
  border-radius: var(--radius);
  padding: 26rpx;
  box-shadow: var(--shadow);
  backdrop-filter: blur(8rpx);
}

.card-hero {
  grid-column: span 2;
  background: linear-gradient(145deg, rgba(255, 255, 255, 0.96), rgba(255, 245, 238, 0.9));
}

.card-budget {
  background: linear-gradient(155deg, rgba(196, 246, 228, 0.7), rgba(255, 255, 255, 0.9));
}

.card-income {
  background: linear-gradient(160deg, rgba(126, 200, 255, 0.5), rgba(255, 255, 255, 0.92));
}

.card-balance {
  background: linear-gradient(165deg, rgba(255, 215, 194, 0.7), rgba(255, 255, 255, 0.92));
}

.label {
  font-size: 22rpx;
  color: var(--ink-500);
}

.amount {
  font-size: 44rpx;
  font-weight: 700;
  margin-top: 8rpx;
}

.amount.small {
  font-size: 36rpx;
}

.meta-row {
  display: flex;
  align-items: center;
  gap: 10rpx;
  margin-top: 10rpx;
}

.meta {
  font-size: 22rpx;
  color: var(--ink-400);
  display: block;
  margin-top: 10rpx;
}

.tag {
  padding: 4rpx 12rpx;
  border-radius: 999rpx;
  font-size: 20rpx;
  font-weight: 700;
  border: 1rpx solid rgba(255, 77, 58, 0.35);
}

.tag-up {
  background: linear-gradient(135deg, rgba(255, 122, 90, 0.25), rgba(255, 215, 194, 0.9));
  color: var(--jelly-deep);
}

.card-actions {
  display: flex;
  gap: 16rpx;
  margin-top: 18rpx;
}

.jelly-btn {
  flex: 1;
  text-align: center;
  padding: 18rpx 0;
  border-radius: 999rpx;
  background: linear-gradient(135deg, #ff5a3f, #ff2d1c);
  color: #fff;
  font-size: 26rpx;
  font-weight: 700;
  text-shadow: 0 2rpx 6rpx rgba(0, 0, 0, 0.18);
  border: 1rpx solid rgba(255, 255, 255, 0.35);
  box-shadow: 0 14rpx 30rpx rgba(255, 77, 58, 0.32);
  transition: transform 160ms ease, filter 160ms ease;
}

.jelly-btn:active {
  transform: scale(0.96);
  filter: brightness(0.95);
}

.ghost-btn {
  flex: 1;
  text-align: center;
  padding: 18rpx 0;
  border-radius: 999rpx;
  background: #ffffff;
  color: var(--ink-900);
  font-size: 26rpx;
  font-weight: 700;
  border: 1rpx solid rgba(255, 122, 90, 0.35);
  box-shadow: 0 10rpx 22rpx rgba(18, 18, 18, 0.08);
}

.ring {
  width: 140rpx;
  height: 140rpx;
  border-radius: 999rpx;
  background: conic-gradient(var(--jelly) calc(1% * var(--rate)), rgba(18, 18, 18, 0.08) 0);
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 16rpx 0 8rpx;
}

.ring-core {
  width: 104rpx;
  height: 104rpx;
  border-radius: 999rpx;
  background: #fff;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.ring-value {
  font-size: 26rpx;
  font-weight: 700;
}

.ring-sub {
  font-size: 20rpx;
  color: var(--ink-400);
}

.tool-row {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 14rpx;
  margin-bottom: 24rpx;
  position: relative;
  z-index: 1;
}

.tool-card {
  background: rgba(255, 255, 255, 0.92);
  border-radius: 22rpx;
  padding: 20rpx 16rpx;
  box-shadow: 0 14rpx 28rpx rgba(18, 18, 18, 0.08);
}

.tool-title {
  font-size: 24rpx;
  font-weight: 600;
}

.tool-desc {
  font-size: 20rpx;
  color: var(--ink-400);
}

.card-trend,
.card-list {
  margin-bottom: 24rpx;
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

.section-sub {
  font-size: 20rpx;
  color: var(--ink-400);
}

.bars {
  display: flex;
  gap: 12rpx;
  align-items: flex-end;
  height: 140rpx;
}

.bar {
  width: 18rpx;
  border-radius: 999rpx;
  background: linear-gradient(180deg, rgba(255, 122, 90, 0.9), rgba(255, 215, 194, 0.8));
}

.list {
  display: flex;
  flex-direction: column;
  gap: 14rpx;
}

.list-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 14rpx 16rpx;
  background: rgba(255, 255, 255, 0.8);
  border-radius: 18rpx;
}

.list-left {
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.dot {
  width: 14rpx;
  height: 14rpx;
  border-radius: 999rpx;
}

.dot.expense {
  background: var(--jelly-deep);
}

.dot.income {
  background: #22c55e;
}

.list-title {
  font-size: 24rpx;
  font-weight: 600;
  display: block;
}

.list-sub {
  font-size: 20rpx;
  color: var(--ink-400);
}

.list-amount {
  font-size: 24rpx;
  font-weight: 700;
}

.list-amount.expense {
  color: var(--jelly-deep);
}

.list-amount.income {
  color: #22c55e;
}

.empty-text {
  padding: 18rpx 6rpx 8rpx;
  font-size: 22rpx;
  color: var(--ink-400);
  text-align: center;
}

.float-in {
  animation: floatIn var(--anim-duration) var(--anim-ease) both;
}

.delay-1 {
  animation-delay: 120ms;
}

.delay-2 {
  animation-delay: 220ms;
}

.delay-3 {
  animation-delay: 320ms;
}

.delay-4 {
  animation-delay: 420ms;
}

.delay-5 {
  animation-delay: 520ms;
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
