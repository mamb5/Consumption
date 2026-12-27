<template>
  <view class="page">
    <view class="bg-orb orb-1"></view>
    <view class="bg-orb orb-2"></view>
    <view class="bg-orb orb-3"></view>

    <view class="header">
      <view>
        <text class="title">记一笔</text>
        <text class="subtitle">快速记下今天的花费</text>
      </view>
      <view class="pill">
        <text class="pill-text">{{ date }}</text>
      </view>
    </view>

    <view class="segment float-in">
      <view class="segment-item" :class="{ active: type === 'EXPENSE' }" @tap="setType('EXPENSE')">支出</view>
      <view class="segment-item" :class="{ active: type === 'INCOME' }" @tap="setType('INCOME')">收入</view>
    </view>

    <view class="card card-amount float-in delay-1">
      <text class="label">金额</text>
      <view class="amount-row">
        <text class="currency">¥</text>
        <input v-model="amount" class="amount-input" type="digit" placeholder="0.00" @blur="formatAmountInput" />
      </view>
      <text class="hint">轻触输入 · 自动保存格式</text>
    </view>

    <view class="card card-category float-in delay-2">
      <view class="section-head">
        <text class="section-title">分类</text>
        <picker mode="selector" :range="categoryOptions" @change="onCategoryChange">
          <view class="picker-pill">{{ selectedCategoryLabel }}</view>
        </picker>
      </view>
      <view class="chip-grid">
        <view
          v-for="(item, index) in categories"
          :key="item.id || item.name || index"
          class="chip"
          :class="{ active: index === categoryIndex }"
          @tap="selectCategory(index)"
        >
          {{ item.name || item }}
        </view>
      </view>
    </view>

    <view class="card card-form float-in delay-3">
      <view class="form-row">
        <text class="form-label">支付方式</text>
        <picker mode="selector" :range="paymentOptions" @change="onPaymentChange">
          <view class="picker-pill">{{ selectedPaymentLabel }}</view>
        </picker>
      </view>
      <view class="form-row">
        <text class="form-label">时间</text>
        <picker mode="date" :value="date" @change="onDateChange">
          <view class="picker-pill">{{ date }}</view>
        </picker>
      </view>
      <view class="form-row column">
        <text class="form-label">备注</text>
        <textarea class="note" v-model="note" placeholder="写点备注" auto-height />
      </view>
    </view>

    <view class="save-bar float-in delay-4">
      <view class="jelly-btn" @tap="handleSave">保存记账</view>
      <view class="ghost-btn" @tap="resetForm">清空</view>
    </view>

    <view v-if="entryId" class="danger-btn float-in delay-4" @tap="handleDelete">删除此记录</view>
  </view>
</template>

<script setup>
import { computed, ref } from 'vue'
import { onLoad, onShow } from '@dcloudio/uni-app'
import {
  createLedgerEntry,
  updateLedgerEntry,
  getLedgerEntry,
  deleteLedgerEntry,
  listCategories,
  listPaymentMethods,
} from '@/services/ledger'
import { getCache, setCache } from '@/utils/cache'

const type = ref('EXPENSE')
const amount = ref('')
const note = ref('')
const now = new Date()
const date = ref(now.toISOString().slice(0, 10))
const timePart = ref(now.toTimeString().slice(0, 8))
const entryId = ref(null)
const saving = ref(false)

const categories = ref([])
const payments = ref([])

const categoryIndex = ref(0)
const paymentIndex = ref(0)

const categoryOptions = computed(() => categories.value.map((item) => item.name))
const paymentOptions = computed(() => payments.value.map((item) => item.name))
const selectedCategoryLabel = computed(() => categoryOptions.value[categoryIndex.value] || '请选择')
const selectedPaymentLabel = computed(() => paymentOptions.value[paymentIndex.value] || '请选择')

const setType = async (value) => {
  type.value = value
  categoryIndex.value = 0
  await fetchCategories()
}

const selectCategory = (index) => {
  categoryIndex.value = index
}

const onCategoryChange = (e) => {
  categoryIndex.value = Number(e.detail.value || 0)
}

const onPaymentChange = (e) => {
  paymentIndex.value = Number(e.detail.value || 0)
}

const onDateChange = (e) => {
  date.value = e.detail.value
}

const fetchCategories = async () => {
  try {
    categories.value = (await listCategories({ type: type.value })) || []
    setCache(`cache:categories:${type.value}`, categories.value)
  } catch (e) {
    const cached = getCache(`cache:categories:${type.value}`, 10 * 60_000)
    categories.value = cached || []
    uni.showToast({ title: e?.message || '获取分类失败', icon: 'none' })
  }
}

const fetchPayments = async () => {
  try {
    payments.value = (await listPaymentMethods()) || []
    setCache('cache:payments', payments.value)
  } catch (e) {
    const cached = getCache('cache:payments', 10 * 60_000)
    payments.value = cached || []
    uni.showToast({ title: e?.message || '获取支付方式失败', icon: 'none' })
  }
}

const applyEntryToForm = (entry) => {
  if (!entry) return
  type.value = entry.type || 'EXPENSE'
  amount.value = entry.amount != null ? String(entry.amount) : ''
  note.value = entry.note || ''
  if (entry.occurredAt) {
    const normalized = entry.occurredAt.replace('T', ' ')
    const [d, t] = normalized.split(' ')
    if (d) date.value = d
    if (t) timePart.value = t
  }
}

const syncIndexById = (list, id) => {
  if (!id || !Array.isArray(list)) return 0
  const idx = list.findIndex((item) => String(item.id) === String(id))
  return idx >= 0 ? idx : 0
}

const loadEntry = async () => {
  if (!entryId.value) return
  try {
    const entry = await getLedgerEntry(entryId.value)
    applyEntryToForm(entry)
    await fetchCategories()
    categoryIndex.value = syncIndexById(categories.value, entry.categoryId)
    paymentIndex.value = syncIndexById(payments.value, entry.paymentMethodId)
  } catch (e) {
    uni.showToast({ title: e?.message || '加载记账失败', icon: 'none' })
  }
}

const formatAmountInput = () => {
  if (!amount.value) return
  const num = Number(amount.value)
  if (Number.isNaN(num)) return
  amount.value = num.toFixed(2)
}

const resetForm = () => {
  amount.value = ''
  note.value = ''
  categoryIndex.value = 0
  paymentIndex.value = 0
  uni.showToast({ title: '已清空', icon: 'none' })
}

const buildOccurredAt = () => `${date.value} ${timePart.value || '00:00:00'}`

const handleSave = async () => {
  if (saving.value) return
  if (!amount.value) {
    uni.showToast({ title: '请输入金额', icon: 'none' })
    return
  }
  const parsed = Number(amount.value)
  if (Number.isNaN(parsed) || parsed <= 0) {
    uni.showToast({ title: '金额无效', icon: 'none' })
    return
  }
  if (categories.value.length === 0) {
    uni.showToast({ title: '暂无分类，请先创建分类', icon: 'none' })
    return
  }
  if (payments.value.length === 0) {
    uni.showToast({ title: '暂无支付方式，请先创建', icon: 'none' })
    return
  }
  const payload = {
    type: type.value,
    amount: parsed,
    categoryId: categories.value[categoryIndex.value]?.id || null,
    paymentMethodId: payments.value[paymentIndex.value]?.id || null,
    occurredAt: buildOccurredAt(),
    note: note.value || '',
  }
  try {
    saving.value = true
    if (entryId.value) {
      await updateLedgerEntry(entryId.value, payload)
      uni.showToast({ title: '已更新', icon: 'success' })
    } else {
      await createLedgerEntry(payload)
      uni.showToast({ title: '已保存', icon: 'success' })
    }
    uni.navigateBack({ delta: 1 })
  } catch (e) {
    uni.showToast({ title: e?.message || '保存失败', icon: 'none' })
  } finally {
    saving.value = false
  }
}

const handleDelete = () => {
  if (!entryId.value) return
  if (saving.value) return
  uni.showModal({
    title: '确认删除',
    content: '删除后不可恢复，确定删除该记账？',
    success: async (res) => {
      if (!res.confirm) return
      try {
        saving.value = true
        await deleteLedgerEntry(entryId.value)
        uni.showToast({ title: '已删除', icon: 'success' })
        uni.navigateBack({ delta: 1 })
      } catch (e) {
        uni.showToast({ title: e?.message || '删除失败', icon: 'none' })
      } finally {
        saving.value = false
      }
    },
  })
}

onLoad((options) => {
  if (options?.id) {
    entryId.value = options.id
  }
})

onShow(async () => {
  await fetchPayments()
  if (entryId.value) {
    await loadEntry()
  } else {
    await fetchCategories()
  }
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
  top: 120rpx;
  background: radial-gradient(circle, rgba(255, 215, 194, 0.9) 0%, rgba(255, 215, 194, 0) 70%);
}

.orb-2 {
  width: 340rpx;
  height: 340rpx;
  right: -140rpx;
  top: 260rpx;
  background: radial-gradient(circle, rgba(126, 200, 255, 0.55) 0%, rgba(126, 200, 255, 0) 70%);
}

.orb-3 {
  width: 240rpx;
  height: 240rpx;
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
  margin-bottom: 24rpx;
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

.segment {
  position: relative;
  z-index: 1;
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12rpx;
  margin-bottom: 20rpx;
}

.segment-item {
  padding: 14rpx 0;
  text-align: center;
  border-radius: 999rpx;
  background: rgba(18, 18, 18, 0.06);
  color: var(--ink-700);
  font-size: 24rpx;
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
  padding: 26rpx;
  box-shadow: var(--shadow);
  position: relative;
  z-index: 1;
  margin-bottom: 22rpx;
}

.card-amount {
  background: linear-gradient(145deg, rgba(255, 255, 255, 0.96), rgba(255, 245, 238, 0.9));
}

.label {
  font-size: 22rpx;
  color: var(--ink-500);
}

.amount-row {
  display: flex;
  align-items: center;
  gap: 10rpx;
  margin-top: 16rpx;
}

.currency {
  font-size: 36rpx;
  color: var(--ink-700);
}

.amount-input {
  flex: 1;
  font-size: 46rpx;
  font-weight: 700;
  color: var(--ink-900);
}

.hint {
  margin-top: 12rpx;
  font-size: 22rpx;
  color: var(--ink-400);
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

.picker-pill {
  padding: 8rpx 20rpx;
  border-radius: 999rpx;
  background: rgba(255, 255, 255, 0.92);
  font-size: 22rpx;
  color: var(--ink-700);
  border: 1rpx solid rgba(18, 18, 18, 0.12);
  font-weight: 600;
}

.chip-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12rpx;
}

.chip {
  padding: 10rpx 0;
  text-align: center;
  border-radius: 18rpx;
  background: rgba(255, 255, 255, 0.95);
  border: 1rpx solid rgba(255, 122, 90, 0.25);
  font-size: 22rpx;
  color: var(--ink-700);
  font-weight: 600;
}

.chip.active {
  background: linear-gradient(135deg, rgba(255, 122, 90, 0.25), rgba(255, 215, 194, 0.9));
  border-color: rgba(255, 122, 90, 0.45);
  color: var(--jelly-deep);
  font-weight: 700;
}

.card-form {
  background: rgba(255, 255, 255, 0.95);
}

.form-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14rpx 0;
  border-bottom: 1rpx solid rgba(18, 18, 18, 0.06);
}

.form-row:last-child {
  border-bottom: none;
}

.form-row.column {
  flex-direction: column;
  align-items: flex-start;
}

.form-label {
  font-size: 24rpx;
  color: var(--ink-700);
}

.note {
  width: 100%;
  margin-top: 12rpx;
  background: rgba(255, 255, 255, 0.9);
  border-radius: 20rpx;
  padding: 16rpx;
  min-height: 120rpx;
  font-size: 24rpx;
}

.save-bar {
  position: relative;
  z-index: 1;
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 16rpx;
}

.jelly-btn {
  text-align: center;
  padding: 20rpx 0;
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
  text-align: center;
  padding: 20rpx 0;
  border-radius: 999rpx;
  background: #ffffff;
  color: var(--ink-900);
  font-size: 24rpx;
  font-weight: 700;
  border: 1rpx solid rgba(255, 122, 90, 0.35);
  box-shadow: 0 10rpx 22rpx rgba(18, 18, 18, 0.08);
}

.danger-btn {
  margin-top: 18rpx;
  text-align: center;
  padding: 18rpx 0;
  border-radius: 999rpx;
  background: rgba(239, 68, 68, 0.12);
  color: #dc2626;
  font-size: 24rpx;
  font-weight: 700;
  border: 1rpx solid rgba(239, 68, 68, 0.35);
}

.float-in {
  animation: floatIn var(--anim-duration) var(--anim-ease) both;
}

.delay-1 { animation-delay: 120ms; }
.delay-2 { animation-delay: 220ms; }
.delay-3 { animation-delay: 320ms; }
.delay-4 { animation-delay: 420ms; }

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
