<template>
  <view class="page">
    <view class="bg-orb orb-1"></view>
    <view class="bg-orb orb-2"></view>
    <view class="bg-orb orb-3"></view>

    <view class="header">
      <view>
        <text class="title">消费统计</text>
        <text class="subtitle">趋势清晰 · 花得更安心</text>
      </view>
      <view class="pill">
        <text class="pill-text">{{ periodLabel }}</text>
      </view>
    </view>
    <text v-if="loading" class="loading-text">加载中...</text>

    <view class="segment float-in">
      <view class="segment-item" :class="{ active: periodType === 'week' }" @tap="setPeriod('week')">周</view>
      <view class="segment-item" :class="{ active: periodType === 'month' }" @tap="setPeriod('month')">月</view>
    </view>

    <view class="bento float-in">
      <view class="card card-income">
        <text class="label">收入</text>
        <text class="value income">¥ {{ formatMoney(summary.incomeTotal) }}</text>
        <text class="meta">{{ summary.mood || '—' }}</text>
      </view>
      <view class="card card-expense">
        <text class="label">支出</text>
        <text class="value expense">¥ {{ formatMoney(summary.expenseTotal) }}</text>
        <text class="meta">预算占比 {{ budgetRate }}%</text>
      </view>
      <view class="card card-balance">
        <text class="label">结余</text>
        <text class="value">¥ {{ formatMoney(balanceAmount) }}</text>
        <text class="meta">可自由支配</text>
      </view>
    </view>

    <view class="card chart-card float-in delay-1">
      <view class="section-head">
        <text class="section-title">趋势（{{ periodLabel }}）</text>
        <text class="section-desc">{{ trendDesc }}</text>
      </view>
      <view class="chart-wrap">
        <canvas
          class="line-canvas"
          canvas-id="trendCanvas"
          id="trendCanvas"
          :style="{ width: canvasWidthRpx + 'rpx', height: canvasHeightRpx + 'rpx' }"
          :width="canvasWidthPx"
          :height="canvasHeightPx"
        ></canvas>
        <view class="bars">
          <view v-for="(h, i) in trendHeights" :key="i" class="bar" :style="{ height: h + 'rpx' }"></view>
        </view>
      </view>
    </view>

    <view class="card category-card float-in delay-2">
      <view class="section-head">
        <text class="section-title">消费亮点</text>
        <text class="section-desc">本月</text>
      </view>
      <view class="category-row">
        <view>
          <text class="cat-name">TOP 分类</text>
          <text class="cat-rate">{{ summary.topCategory || '—' }}</text>
        </view>
        <view class="cat-pill">{{ summary.topCategoryRate || '—' }}</view>
      </view>
      <view class="category-row">
        <view>
          <text class="cat-name">最大支出</text>
          <text class="cat-rate">{{ formatMoney(summary.maxExpense) }}</text>
        </view>
        <view class="cat-pill light">{{ summary.maxExpenseLabel || '—' }}</view>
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
import { computed, onMounted, ref, watch } from 'vue'
import { onPullDownRefresh, onShow } from '@dcloudio/uni-app'
import { getLedgerSummary } from '@/services/ledger'
import { getCache, setCache } from '@/utils/cache'

const periodType = ref('month')
const periodLabel = computed(() => (periodType.value === 'week' ? '本周' : '本月'))

const summary = ref({
  incomeTotal: 0,
  expenseTotal: 0,
  budget: 0,
  weeklyTrend: [],
  topCategory: '',
  topCategoryRate: '',
  maxExpense: 0,
  maxExpenseLabel: '',
  mood: '',
})
const loading = ref(false)

const trendDesc = computed(() => {
  if (periodType.value === 'week') return '近 7 天'
  const now = new Date()
  const y = now.getFullYear()
  const m = String(now.getMonth() + 1).padStart(2, '0')
  const last = new Date(now.getFullYear(), now.getMonth() + 1, 0).getDate()
  return `${y}-${m}-01 ~ ${y}-${m}-${String(last).padStart(2, '0')}`
})
const trend = computed(() =>
  summary.value.weeklyTrend?.length ? summary.value.weeklyTrend : [32, 70, 54, 86, 46, 78, 62]
)
const trendHeights = computed(() => normalizeTrend(trend.value))
const formatMoney = (value) => Number(value || 0).toFixed(2)
const balanceAmount = computed(() =>
  Math.max(0, Number(summary.value.incomeTotal || 0) - Number(summary.value.expenseTotal || 0))
)
const budgetRate = computed(() => {
  const budget = Number(summary.value.budget || 0)
  if (!budget) return 0
  return Math.min(100, Math.round((Number(summary.value.expenseTotal || 0) / budget) * 100))
})

const canvasWidthRpx = 670
const canvasHeightRpx = 180
const canvasWidthPx = ref(0)
const canvasHeightPx = ref(0)

const toPx = (rpx, screenWidth) => (rpx / 750) * screenWidth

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

const drawTrend = () => {
  const width = canvasWidthPx.value
  const height = canvasHeightPx.value
  if (!width || !height) return
  const ctx = uni.createCanvasContext('trendCanvas')
  const padding = 16
  const values = trend.value
  const maxVal = Math.max(...values, 1)
  const step = (width - padding * 2) / (values.length - 1)

  ctx.clearRect(0, 0, width, height)
  ctx.setStrokeStyle('rgba(255, 122, 90, 0.55)')
  ctx.setLineWidth(4)
  ctx.beginPath()

  values.forEach((val, index) => {
    const x = padding + step * index
    const y = height - padding - (val / maxVal) * (height - padding * 2)
    if (index === 0) ctx.moveTo(x, y)
    else ctx.lineTo(x, y)
  })

  ctx.stroke()

  values.forEach((val, index) => {
    const x = padding + step * index
    const y = height - padding - (val / maxVal) * (height - padding * 2)
    ctx.setFillStyle('#ff4d3a')
    ctx.beginPath()
    ctx.arc(x, y, 5, 0, Math.PI * 2)
    ctx.fill()
  })

  ctx.draw()
}

const fetchSummary = async () => {
  const params = periodType.value === 'week' ? { period: 'week' } : { month: 'current' }
  const cacheKey = periodType.value === 'week' ? 'cache:stats:week' : 'cache:stats:month'
  try {
    loading.value = true
    summary.value = (await getLedgerSummary(params)) || summary.value
    setCache(cacheKey, summary.value)
  } catch (e) {
    const cached = getCache(cacheKey, 5 * 60_000)
    if (cached) summary.value = cached
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  const { windowWidth } = uni.getSystemInfoSync()
  canvasWidthPx.value = Math.floor(windowWidth - toPx(80, windowWidth))
  canvasHeightPx.value = Math.floor(toPx(canvasHeightRpx, windowWidth))
  drawTrend()
})

onShow(async () => {
  await fetchSummary()
  drawTrend()
})

watch(trend, () => {
  drawTrend()
})

onPullDownRefresh(async () => {
  await fetchSummary()
  drawTrend()
  uni.stopPullDownRefresh()
})

const setPeriod = async (type) => {
  if (periodType.value === type) return
  periodType.value = type
  await fetchSummary()
  drawTrend()
}

const goAdd = () => {
  uni.navigateTo({ url: '/pages/add/index' })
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
  top: 220rpx;
  background: radial-gradient(circle, rgba(126, 200, 255, 0.55) 0%, rgba(126, 200, 255, 0) 70%);
}

.orb-3 {
  width: 240rpx;
  height: 240rpx;
  left: 40rpx;
  bottom: 200rpx;
  background: radial-gradient(circle, rgba(196, 246, 228, 0.75) 0%, rgba(196, 246, 228, 0) 70%);
}

.loading-text {
  margin: 8rpx 0 20rpx;
  font-size: 22rpx;
  color: var(--ink-400);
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

.bento {
  position: relative;
  z-index: 1;
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 18rpx;
  margin-bottom: 22rpx;
}

.segment {
  position: relative;
  z-index: 1;
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12rpx;
  margin-bottom: 18rpx;
}

.segment-item {
  padding: 12rpx 0;
  text-align: center;
  border-radius: 999rpx;
  background: rgba(18, 18, 18, 0.06);
  color: var(--ink-700);
  font-size: 22rpx;
  font-weight: 600;
}

.segment-item.active {
  background: linear-gradient(135deg, #ff5a3f, #ff2d1c);
  color: #fff;
  box-shadow: 0 12rpx 24rpx rgba(255, 45, 28, 0.28);
  border: 1rpx solid rgba(255, 255, 255, 0.35);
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

.card-balance {
  grid-column: span 2;
  background: linear-gradient(150deg, rgba(126, 200, 255, 0.45), rgba(255, 255, 255, 0.95));
}

.label {
  font-size: 22rpx;
  color: var(--ink-500);
}

.value {
  margin-top: 10rpx;
  font-size: 34rpx;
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

.chart-card,
.category-card {
  position: relative;
  z-index: 1;
  margin-bottom: 22rpx;
}

.section-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 14rpx;
}

.section-title {
  font-size: 26rpx;
  font-weight: 600;
}

.section-desc {
  font-size: 22rpx;
  color: var(--ink-400);
}

.chart-wrap {
  position: relative;
  height: 180rpx;
  margin-top: 8rpx;
}

.line-canvas {
  position: absolute;
  left: 0;
  top: 0;
  z-index: 2;
}

.bars {
  position: absolute;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  gap: 12rpx;
  align-items: flex-end;
  height: 160rpx;
  z-index: 1;
}

.bar {
  width: 18rpx;
  border-radius: 999rpx;
  background: linear-gradient(180deg, rgba(255, 122, 90, 0.9), rgba(255, 215, 194, 0.8));
}

.category-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12rpx 0;
}

.cat-name {
  font-size: 24rpx;
  color: var(--ink-900);
  display: block;
}

.cat-rate {
  font-size: 22rpx;
  color: var(--ink-400);
}

.cat-pill {
  padding: 6rpx 16rpx;
  border-radius: 999rpx;
  background: rgba(255, 122, 90, 0.18);
  color: var(--jelly-deep);
  font-size: 20rpx;
  font-weight: 700;
  border: 1rpx solid rgba(255, 122, 90, 0.35);
}

.cat-pill.light {
  background: rgba(18, 18, 18, 0.06);
  color: var(--ink-700);
  border-color: rgba(18, 18, 18, 0.12);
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
