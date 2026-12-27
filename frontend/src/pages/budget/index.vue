<template>
  <view class="page">
    <view class="bg-orb orb-1"></view>
    <view class="bg-orb orb-2"></view>
    <view class="bg-orb orb-3"></view>

    <view class="header">
      <view>
        <text class="title">预算周期</text>
        <text class="subtitle">周 / 月 / 自定义，一目了然</text>
      </view>
      <view class="pill">
        <text class="pill-text">{{ todayLabel }}</text>
      </view>
    </view>

    <view class="bento float-in">
      <view class="card card-overview">
        <text class="label">本期预算</text>
        <text class="amount">¥ {{ totalBudget }}</text>
        <view class="progress">
          <view class="progress-bar">
            <view class="progress-inner" :style="{ width: usedRate + '%' }"></view>
          </view>
          <text class="meta">已使用 {{ usedRate }}%</text>
        </view>
        <text class="meta">剩余 ¥ {{ remainingBudget }}</text>
      </view>
      <view class="card card-ring">
        <text class="label">使用率</text>
        <view class="ring" :style="{ '--rate': usedRate }">
          <view class="ring-core">
            <text class="ring-value">{{ usedRate }}%</text>
            <text class="ring-sub">已用</text>
          </view>
        </view>
        <text class="meta">预算健康度</text>
      </view>
    </view>

    <view class="card card-create float-in delay-1">
      <view class="section-head">
        <text class="section-title">新增预算</text>
        <text class="section-desc">可随时调整</text>
      </view>
      <view class="segment">
        <view class="segment-item" :class="{ active: periodType === 'WEEK' }" @tap="setPeriod('WEEK')">周预算</view>
        <view class="segment-item" :class="{ active: periodType === 'MONTH' }" @tap="setPeriod('MONTH')">月预算</view>
        <view class="segment-item" :class="{ active: periodType === 'CUSTOM' }" @tap="setPeriod('CUSTOM')">自定义</view>
      </view>

      <view v-if="periodType === 'CUSTOM'" class="date-row">
        <picker mode="date" :value="customStart" @change="onStartChange">
          <view class="picker-pill">开始：{{ customStart || '选择日期' }}</view>
        </picker>
        <picker mode="date" :value="customEnd" @change="onEndChange">
          <view class="picker-pill">结束：{{ customEnd || '选择日期' }}</view>
        </picker>
      </view>

      <picker mode="selector" :range="categoryOptions" @change="onCategoryChange">
        <view class="picker-pill">分类：{{ selectedCategoryLabel }}</view>
      </picker>

      <input class="input" v-model="amount" type="number" placeholder="预算金额" />
      <view class="save-row">
        <view class="jelly-btn" @tap="handleSaveBudget">{{ editingId ? '更新预算' : '创建预算' }}</view>
        <view v-if="editingId" class="ghost-btn" @tap="resetForm">取消</view>
      </view>
    </view>

    <view class="card card-list float-in delay-2">
      <view class="section-head">
        <text class="section-title">当前预算</text>
        <text class="section-desc">{{ todayLabel }}</text>
      </view>
      <view v-if="budgets.length === 0" class="empty">还没有预算</view>
      <view v-for="budget in budgets" :key="budget.id" class="budget-row">
        <view>
          <text class="budget-name">{{ resolveCategoryName(budget.categoryId) }}</text>
          <text class="budget-meta">{{ formatPeriod(budget) }}</text>
        </view>
        <view class="budget-right">
          <text class="budget-amount">¥ {{ formatMoney(budget.amount) }}</text>
          <text class="budget-used">已用 ¥ {{ formatMoney(budget.usedAmount) }}</text>
          <view class="budget-actions">
            <view class="ghost-btn small" @tap="editBudget(budget)">编辑</view>
            <view class="danger-btn small" @tap="deleteBudgetItem(budget)">删除</view>
          </view>
        </view>
      </view>
    </view>

    <text v-if="errorMessage" class="error-text">{{ errorMessage }}</text>
  </view>
</template>

<script setup>
import { onShow } from '@dcloudio/uni-app'
import { computed, ref } from 'vue'
import { createBudget, listBudgets, updateBudget, deleteBudget } from '@/services/budget'
import { listCategories } from '@/services/ledger'
import { getCache, setCache } from '@/utils/cache'

const budgets = ref([])
const categories = ref([])
const errorMessage = ref('')
const periodType = ref('MONTH')
const customStart = ref('')
const customEnd = ref('')
const amount = ref('')
const selectedCategoryIndex = ref(0)
const editingId = ref(null)

const categoryOptions = computed(() => ['总预算'].concat(categories.value.map((c) => c.name)))
const selectedCategoryLabel = computed(() => categoryOptions.value[selectedCategoryIndex.value] || '总预算')

const fetchBudgets = async () => {
  errorMessage.value = ''
  try {
    budgets.value = (await listBudgets({ date: todayLabel.value })) || []
    setCache('cache:budgets', budgets.value)
  } catch (err) {
    errorMessage.value = err?.message || '获取预算失败'
    const cached = getCache('cache:budgets', 5 * 60_000)
    if (cached) budgets.value = cached
  }
}

const fetchCategories = async () => {
  try {
    categories.value = (await listCategories({ type: 'EXPENSE' })) || []
    setCache('cache:categories:EXPENSE', categories.value)
  } catch (err) {
    errorMessage.value = err?.message || '获取分类失败'
    const cached = getCache('cache:categories:EXPENSE', 10 * 60_000)
    if (cached) categories.value = cached
  }
}

onShow(() => {
  fetchCategories()
  fetchBudgets()
})

const setPeriod = (type) => {
  periodType.value = type
}

const onStartChange = (e) => {
  customStart.value = e.detail.value
}

const onEndChange = (e) => {
  customEnd.value = e.detail.value
}

const onCategoryChange = (e) => {
  selectedCategoryIndex.value = Number(e.detail.value || 0)
}

const handleSaveBudget = async () => {
  if (!amount.value) {
    uni.showToast({ title: '请输入预算金额', icon: 'none' })
    return
  }
  if (periodType.value === 'CUSTOM' && (!customStart.value || !customEnd.value)) {
    uni.showToast({ title: '请选择日期', icon: 'none' })
    return
  }
  const categoryId = selectedCategoryIndex.value === 0 ? null : categories.value[selectedCategoryIndex.value - 1]?.id
  try {
    const payload = {
      categoryId,
      periodType: periodType.value,
      periodStart: periodType.value === 'CUSTOM' ? customStart.value : undefined,
      periodEnd: periodType.value === 'CUSTOM' ? customEnd.value : undefined,
      amount: Number(amount.value),
    }
    if (editingId.value) {
      await updateBudget(editingId.value, payload)
    } else {
      await createBudget(payload)
    }
    resetForm()
    await fetchBudgets()
    uni.showToast({ title: editingId.value ? '更新成功' : '创建成功', icon: 'success' })
  } catch (err) {
    errorMessage.value = err?.message || '创建失败'
  }
}

const editBudget = (budget) => {
  if (!budget) return
  editingId.value = budget.id
  periodType.value = budget.periodType || 'MONTH'
  customStart.value = budget.periodStart || ''
  customEnd.value = budget.periodEnd || ''
  amount.value = String(budget.amount || '')
  const idx = categories.value.findIndex((c) => String(c.id) === String(budget.categoryId))
  selectedCategoryIndex.value = idx >= 0 ? idx + 1 : 0
}

const deleteBudgetItem = (budget) => {
  if (!budget) return
  uni.showModal({
    title: '确认删除',
    content: '删除后不可恢复，确定删除该预算？',
    success: async (res) => {
      if (!res.confirm) return
      try {
        await deleteBudget(budget.id)
        await fetchBudgets()
        uni.showToast({ title: '已删除', icon: 'success' })
      } catch (err) {
        uni.showToast({ title: err?.message || '删除失败', icon: 'none' })
      }
    },
  })
}

const resetForm = () => {
  editingId.value = null
  amount.value = ''
  customStart.value = ''
  customEnd.value = ''
  selectedCategoryIndex.value = 0
}

const resolveCategoryName = (categoryId) => {
  if (!categoryId) return '总预算'
  const found = categories.value.find((c) => c.id === categoryId)
  return found ? found.name : '分类预算'
}

const formatPeriod = (budget) => {
  if (!budget) return ''
  if (budget.periodType === 'WEEK') return `周预算 · ${budget.periodStart} ~ ${budget.periodEnd}`
  if (budget.periodType === 'MONTH') return `月预算 · ${budget.periodStart} ~ ${budget.periodEnd}`
  return `自定义 · ${budget.periodStart} ~ ${budget.periodEnd}`
}

const formatMoney = (value) => {
  if (value === null || value === undefined) return '0.00'
  return Number(value).toFixed(2)
}

const totalBudget = computed(() => {
  const sum = budgets.value.reduce((acc, b) => acc + Number(b.amount || 0), 0)
  return sum.toFixed(2)
})

const usedRate = computed(() => {
  const total = budgets.value.reduce((acc, b) => acc + Number(b.amount || 0), 0)
  const used = budgets.value.reduce((acc, b) => acc + Number(b.usedAmount || 0), 0)
  if (total === 0) return 0
  return Math.min(100, Math.round((used / total) * 100))
})

const remainingBudget = computed(() => {
  const total = budgets.value.reduce((acc, b) => acc + Number(b.amount || 0), 0)
  const used = budgets.value.reduce((acc, b) => acc + Number(b.usedAmount || 0), 0)
  return Math.max(0, total - used).toFixed(2)
})

const todayLabel = computed(() => {
  const now = new Date()
  const y = now.getFullYear()
  const m = String(now.getMonth() + 1).padStart(2, '0')
  const d = String(now.getDate()).padStart(2, '0')
  return `${y}-${m}-${d}`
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
  width: 300rpx;
  height: 300rpx;
  left: -120rpx;
  top: 90rpx;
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
  font-size: 20rpx;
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

.card {
  background: var(--card);
  border-radius: var(--radius);
  padding: 26rpx;
  box-shadow: var(--shadow);
}

.card-overview {
  background: linear-gradient(150deg, rgba(255, 245, 238, 0.9), rgba(255, 255, 255, 0.98));
}

.card-ring {
  background: linear-gradient(150deg, rgba(196, 246, 228, 0.7), rgba(255, 255, 255, 0.98));
}

.label {
  font-size: 22rpx;
  color: var(--ink-500);
}

.amount {
  margin-top: 10rpx;
  font-size: 34rpx;
  font-weight: 700;
}

.progress {
  margin-top: 16rpx;
}

.progress-bar {
  height: 10rpx;
  border-radius: 999rpx;
  background: rgba(18, 18, 18, 0.1);
  overflow: hidden;
}

.progress-inner {
  height: 100%;
  border-radius: 999rpx;
  background: linear-gradient(90deg, var(--jelly), rgba(255, 215, 194, 0.9));
}

.meta {
  margin-top: 10rpx;
  font-size: 22rpx;
  color: var(--ink-400);
}

.ring {
  width: 140rpx;
  height: 140rpx;
  border-radius: 999rpx;
  background: conic-gradient(var(--jelly) calc(1% * var(--rate)), rgba(18, 18, 18, 0.1) 0);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-top: 14rpx;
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

.card-create,
.card-list {
  position: relative;
  z-index: 1;
  margin-bottom: 22rpx;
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

.segment {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12rpx;
  margin-bottom: 16rpx;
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

.date-row {
  margin-bottom: 16rpx;
  display: flex;
  gap: 12rpx;
}

.picker-pill {
  padding: 12rpx 20rpx;
  border-radius: 999rpx;
  background: rgba(255, 255, 255, 0.92);
  font-size: 22rpx;
  color: var(--ink-700);
  border: 1rpx solid rgba(18, 18, 18, 0.12);
  font-weight: 600;
}

.input {
  margin-top: 14rpx;
  background: rgba(255, 255, 255, 0.9);
  border-radius: 20rpx;
  padding: 18rpx 20rpx;
  font-size: 26rpx;
  border: 1rpx solid rgba(18, 18, 18, 0.08);
}

.save-row {
  margin-top: 18rpx;
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 14rpx;
}

.jelly-btn {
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
}

.ghost-btn {
  text-align: center;
  padding: 18rpx 0;
  border-radius: 999rpx;
  background: #ffffff;
  color: var(--ink-900);
  font-size: 24rpx;
  font-weight: 700;
  border: 1rpx solid rgba(255, 122, 90, 0.35);
  box-shadow: 0 10rpx 22rpx rgba(18, 18, 18, 0.08);
}

.ghost-btn.small,
.danger-btn.small {
  padding: 10rpx 0;
  font-size: 20rpx;
}

.danger-btn {
  text-align: center;
  padding: 18rpx 0;
  border-radius: 999rpx;
  background: rgba(239, 68, 68, 0.12);
  color: #dc2626;
  font-size: 24rpx;
  font-weight: 700;
  border: 1rpx solid rgba(239, 68, 68, 0.35);
}

.budget-actions {
  margin-top: 10rpx;
  display: flex;
  gap: 10rpx;
  justify-content: flex-end;
}

.budget-row {
  padding: 16rpx 0;
  border-top: 1rpx solid rgba(18, 18, 18, 0.06);
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.budget-row:first-child {
  border-top: none;
}

.budget-name {
  font-size: 26rpx;
  font-weight: 600;
}

.budget-meta {
  font-size: 22rpx;
  color: var(--ink-400);
}

.budget-right {
  text-align: right;
}

.budget-amount {
  font-size: 26rpx;
  font-weight: 600;
}

.budget-used {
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
