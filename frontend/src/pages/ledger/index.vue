<template>
  <view class="page">
    <view class="bg-orb orb-1"></view>
    <view class="bg-orb orb-2"></view>
    <view class="bg-orb orb-3"></view>

    <view class="header">
      <view>
        <text class="title">账单目录</text>
        <text class="subtitle">本月 {{ monthLabel }} · 共 {{ list.length }} 笔</text>
      </view>
      <view class="pill">
        <text class="pill-text">筛选</text>
      </view>
    </view>

    <view class="filter-row float-in">
      <view class="chip" :class="activeType === 'ALL' ? 'active' : ''" @tap="setType('ALL')">全部</view>
      <view class="chip" :class="activeType === 'EXPENSE' ? 'active' : ''" @tap="setType('EXPENSE')">支出</view>
      <view class="chip" :class="activeType === 'INCOME' ? 'active' : ''" @tap="setType('INCOME')">收入</view>
    </view>

    <view class="bento float-in delay-1">
      <view class="card card-income">
        <text class="label">本月收入</text>
        <text class="value income">¥ {{ summary.income }}</text>
        <text class="meta">{{ incomeMeta }}</text>
      </view>
      <view class="card card-expense">
        <text class="label">本月支出</text>
        <text class="value expense">¥ {{ summary.expense }}</text>
        <text class="meta">{{ expenseMeta }}</text>
      </view>
    </view>

    <view class="card list-card float-in delay-2">
      <view v-for="group in groupedList" :key="group.date" class="group">
        <view class="group-head">
          <text class="group-title">{{ group.date }}</text>
          <text class="group-sub">共 {{ group.items.length }} 笔</text>
        </view>
        <view class="list-row" v-for="item in group.items" :key="item.id">
          <view class="icon-badge" :class="item.type">
            <text class="icon-text">{{ item.iconText }}</text>
          </view>
          <view class="list-main">
            <text class="list-title">{{ item.title }}</text>
            <text class="list-desc">{{ item.desc }}</text>
          </view>
          <view class="list-actions">
            <text class="list-amount" :class="item.type" @tap="editEntry(item.id)">{{ item.amount }}</text>
            <view class="delete-btn" @tap="confirmDelete(item.id)">删</view>
          </view>
        </view>
      </view>
      <text v-if="loadingList" class="empty-text">加载中...</text>
      <text v-else-if="list.length === 0 && !errorMessage" class="empty-text">暂无账单，先记一笔吧</text>
      <text v-else-if="loadingMore" class="empty-text">加载中...</text>
      <text v-else-if="finished" class="empty-text">没有更多了</text>
    </view>

    <text v-if="errorMessage" class="error-text">{{ errorMessage }}</text>

    <view class="fab" @tap="goAdd">
      <view class="fab-button">
        <text class="fab-plus">+</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { onPullDownRefresh, onReachBottom, onShow } from '@dcloudio/uni-app'
import { computed, ref } from 'vue'
import { deleteLedgerEntry, getLedgerSummary, listLedgerEntries } from '@/services/ledger'
import { getCache, setCache } from '@/utils/cache'

const now = new Date()
const monthLabel = `${now.getMonth() + 1} 月`

const activeType = ref('ALL')
const list = ref([])
const summary = ref({ income: '0.00', expense: '0.00', budgetRate: '', mood: '' })
const errorMessage = ref('')
const page = ref(1)
const size = 20
const loadingMore = ref(false)
const finished = ref(false)
const loadingList = ref(false)
const loadingSummary = ref(false)

const incomeMeta = computed(() => summary.value.mood || '—')
const expenseMeta = computed(() => {
  if (summary.value.budgetRate) return `预算占比 ${summary.value.budgetRate}`
  return '暂无预算'
})

const formatAmount = (type, value) => {
  const num = Number(value || 0).toFixed(2)
  return type === 'INCOME' ? `+${num}` : `-${num}`
}

const formatTime = (value) => {
  if (!value) return ''
  return String(value).includes('T') || String(value).includes(' ')
    ? String(value).slice(0, 16).replace('T', ' ')
    : value
}

const mapItem = (item) => {
  const categoryName = item.category?.name || (item.type === 'INCOME' ? '收入' : '支出')
  const title = item.title || item.merchant || item.category?.name || '记账'
  return {
    id: item.id,
    iconText: categoryName.slice(0, 1),
    title,
    desc: `${categoryName} · ${formatTime(item.occurredAt)}`,
    amount: formatAmount(item.type, item.amount),
    type: item.type === 'INCOME' ? 'income' : 'expense',
    dateKey: item.occurredAt ? item.occurredAt.slice(0, 10) : '未知日期',
  }
}

const fetchList = async ({ append } = {}) => {
  errorMessage.value = ''
  try {
    if (loadingMore.value) return
    if (!append) {
      loadingList.value = true
    }
    loadingMore.value = true
    const params = { page: page.value, size }
    if (activeType.value !== 'ALL') {
      params.type = activeType.value
    }
    const data = await listLedgerEntries(params)
    const records = Array.isArray(data?.records) ? data.records : data
    const mapped = (records || []).map(mapItem)
    list.value = append ? list.value.concat(mapped) : mapped
    const total = Number(data?.total || 0)
    if (list.value.length >= total || mapped.length < size) {
      finished.value = true
    }
    if (!append && page.value === 1) {
      setCache(`cache:ledger:${activeType.value}`, list.value)
    }
  } catch (e) {
    errorMessage.value = e?.message || '获取账单失败'
    if (!append && page.value === 1) {
      const cached = getCache(`cache:ledger:${activeType.value}`, 5 * 60_000)
      if (cached) list.value = cached
    }
  } finally {
    loadingMore.value = false
    loadingList.value = false
  }
}

const fetchSummary = async () => {
  loadingSummary.value = true
  try {
    const data = await getLedgerSummary({ month: 'current' })
    summary.value = {
      income: data?.incomeTotal || data?.income || '0.00',
      expense: data?.expenseTotal || data?.expense || '0.00',
      budgetRate: data?.budgetRate || '',
      mood: data?.mood || data?.saveTrend || '',
    }
    setCache('cache:ledger:summary', summary.value)
  } catch (e) {
    // ignore summary errors
    const cached = getCache('cache:ledger:summary', 5 * 60_000)
    if (cached) summary.value = cached
  } finally {
    loadingSummary.value = false
  }
}

const setType = (type) => {
  activeType.value = type
  page.value = 1
  finished.value = false
  fetchList()
}

const groupedList = computed(() => {
  const groups = []
  const map = new Map()
  list.value.forEach((item) => {
    const key = item.dateKey || '未知日期'
    if (!map.has(key)) {
      const group = { date: key, items: [] }
      map.set(key, group)
      groups.push(group)
    }
    map.get(key).items.push(item)
  })
  return groups
})

const editEntry = (id) => {
  uni.navigateTo({ url: `/pages/add/index?id=${id}` })
}

const goAdd = () => {
  uni.navigateTo({ url: '/pages/add/index' })
}

const confirmDelete = (id) => {
  uni.showModal({
    title: '确认删除',
    content: '删除后不可恢复，确定删除该记账？',
    success: async (res) => {
      if (!res.confirm) return
      try {
        await deleteLedgerEntry(id)
        uni.showToast({ title: '已删除', icon: 'success' })
        fetchList()
        fetchSummary()
      } catch (e) {
        errorMessage.value = e?.message || '删除失败'
      }
    },
  })
}

onShow(() => {
  page.value = 1
  finished.value = false
  fetchList()
  fetchSummary()
})

onPullDownRefresh(async () => {
  page.value = 1
  finished.value = false
  await Promise.allSettled([fetchList(), fetchSummary()])
  uni.stopPullDownRefresh()
})

onReachBottom(() => {
  if (finished.value) return
  page.value += 1
  fetchList({ append: true })
})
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
  bottom: 220rpx;
  background: radial-gradient(circle, rgba(196, 246, 228, 0.75) 0%, rgba(196, 246, 228, 0) 70%);
}

.header {
  position: relative;
  z-index: 1;
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20rpx;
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

.filter-row {
  position: relative;
  z-index: 1;
  display: flex;
  gap: 12rpx;
  margin-bottom: 20rpx;
}

.chip {
  padding: 10rpx 20rpx;
  border-radius: 999rpx;
  background: rgba(255, 255, 255, 0.95);
  color: var(--ink-700);
  font-size: 22rpx;
  font-weight: 600;
  border: 1rpx solid rgba(255, 122, 90, 0.3);
}

.chip.active {
  background: linear-gradient(135deg, var(--jelly), var(--jelly-deep));
  color: #fff;
  box-shadow: 0 12rpx 24rpx rgba(255, 77, 58, 0.2);
  border-color: transparent;
}

.bento {
  position: relative;
  z-index: 1;
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 18rpx;
  margin-bottom: 22rpx;
}

.card {
  background: var(--card);
  border-radius: var(--radius);
  padding: 24rpx;
  box-shadow: var(--shadow);
}

.card-income {
  background: linear-gradient(150deg, rgba(196, 246, 228, 0.7), rgba(255, 255, 255, 0.95));
}

.card-expense {
  background: linear-gradient(150deg, rgba(255, 215, 194, 0.75), rgba(255, 255, 255, 0.95));
}

.label {
  font-size: 22rpx;
  color: var(--ink-500);
}

.value {
  margin-top: 10rpx;
  font-size: 32rpx;
  font-weight: 700;
}

.value.income {
  color: #10b981;
}

.value.expense {
  color: var(--jelly-deep);
}

.meta {
  margin-top: 6rpx;
  font-size: 20rpx;
  color: var(--ink-400);
}

.list-card {
  position: relative;
  z-index: 1;
  padding: 8rpx 22rpx;
}

.list-row {
  display: flex;
  align-items: center;
  gap: 16rpx;
  padding: 18rpx 0;
  border-top: 1rpx solid rgba(18, 18, 18, 0.06);
}

.list-row:first-of-type {
  border-top: none;
}

.icon-badge {
  width: 56rpx;
  height: 56rpx;
  border-radius: 18rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 26rpx;
  font-weight: 800;
  color: #fff;
  text-shadow: 0 2rpx 6rpx rgba(0, 0, 0, 0.25);
}

.icon-badge.expense {
  background: linear-gradient(135deg, #ff5a3f, #ff2d1c);
}

.icon-badge.income {
  background: linear-gradient(135deg, #22c55e, #0f9f6e);
}

.icon-text {
  font-size: 22rpx;
}

.list-main {
  flex: 1;
}

.list-title {
  font-size: 26rpx;
  color: #0f172a;
  font-weight: 700;
}

.list-desc {
  margin-top: 6rpx;
  font-size: 22rpx;
  color: #475569;
  font-weight: 600;
}

.list-actions {
  display: flex;
  align-items: center;
  gap: 10rpx;
}

.list-amount {
  font-size: 24rpx;
  font-weight: 700;
}

.list-amount.expense {
  color: var(--jelly-deep);
}

.list-amount.income {
  color: #10b981;
}

.delete-btn {
  width: 44rpx;
  height: 44rpx;
  line-height: 44rpx;
  text-align: center;
  border-radius: 14rpx;
  background: rgba(18, 18, 18, 0.06);
  color: var(--ink-700);
  font-size: 22rpx;
}

.error-text {
  margin-top: 20rpx;
  color: #c2410c;
  font-size: 24rpx;
}

.empty-text {
  padding: 18rpx 6rpx 8rpx;
  font-size: 22rpx;
  color: var(--ink-400);
  text-align: center;
}

.group {
  margin-bottom: 12rpx;
}

.group-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10rpx 0 6rpx;
}

.group-title {
  font-size: 24rpx;
  font-weight: 700;
  color: #0f172a;
}

.group-sub {
  font-size: 20rpx;
  color: #64748b;
}

.float-in {
  animation: floatIn var(--anim-duration) var(--anim-ease) both;
}

.delay-1 { animation-delay: 120ms; }
.delay-2 { animation-delay: 220ms; }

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
