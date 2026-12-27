<template>
  <view class="page">
    <view class="bg-orb orb-1"></view>
    <view class="bg-orb orb-2"></view>
    <view class="bg-orb orb-3"></view>

    <view class="header">
      <view>
        <text class="title">分类管理</text>
        <text class="subtitle">支出 / 收入 分类维护</text>
      </view>
      <view class="pill">
        <text class="pill-text">管理</text>
      </view>
    </view>

    <view class="segment">
      <view class="segment-item" :class="{ active: type === 'EXPENSE' }" @tap="setType('EXPENSE')">支出</view>
      <view class="segment-item" :class="{ active: type === 'INCOME' }" @tap="setType('INCOME')">收入</view>
    </view>

    <view class="card card-create">
      <view class="section-head">
        <text class="section-title">新增分类</text>
        <text class="section-desc">可随时调整</text>
      </view>
      <input class="input" v-model="name" placeholder="分类名称" />
      <view class="save-row">
        <view class="jelly-btn" @tap="handleSave">{{ editingId ? '更新分类' : '创建分类' }}</view>
        <view v-if="editingId" class="ghost-btn" @tap="resetForm">取消</view>
      </view>
    </view>

    <view class="card card-list">
      <view class="section-head">
        <text class="section-title">当前分类</text>
        <text class="section-desc">{{ type === 'EXPENSE' ? '支出' : '收入' }}</text>
      </view>
      <view v-if="list.length === 0" class="empty">还没有分类</view>
      <view v-for="item in list" :key="item.id" class="row">
        <view>
          <text class="row-title">{{ item.name }}</text>
          <text class="row-desc">{{ item.isSystem ? '系统分类' : '自定义分类' }}</text>
        </view>
        <view class="row-actions">
          <view class="ghost-btn small" @tap="editItem(item)">编辑</view>
          <view class="danger-btn small" @tap="deleteItem(item)">删除</view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { onShow } from '@dcloudio/uni-app'
import { ref } from 'vue'
import { createCategory, deleteCategory, listCategories, updateCategory } from '@/services/ledger'

const type = ref('EXPENSE')
const list = ref([])
const name = ref('')
const editingId = ref(null)

const fetchList = async () => {
  list.value = (await listCategories({ type: type.value })) || []
}

const setType = async (value) => {
  type.value = value
  resetForm()
  await fetchList()
}

const handleSave = async () => {
  if (!name.value.trim()) {
    uni.showToast({ title: '请输入分类名称', icon: 'none' })
    return
  }
  const payload = { name: name.value.trim(), type: type.value }
  try {
    if (editingId.value) {
      await updateCategory(editingId.value, payload)
    } else {
      await createCategory(payload)
    }
    resetForm()
    await fetchList()
    uni.showToast({ title: editingId.value ? '更新成功' : '创建成功', icon: 'success' })
  } catch (e) {
    uni.showToast({ title: e?.message || '操作失败', icon: 'none' })
  }
}

const editItem = (item) => {
  if (!item || item.isSystem) return
  editingId.value = item.id
  name.value = item.name
}

const deleteItem = (item) => {
  if (!item || item.isSystem) return
  uni.showModal({
    title: '确认删除',
    content: '删除后不可恢复，确定删除该分类？',
    success: async (res) => {
      if (!res.confirm) return
      try {
        await deleteCategory(item.id)
        await fetchList()
        uni.showToast({ title: '已删除', icon: 'success' })
      } catch (e) {
        uni.showToast({ title: e?.message || '删除失败', icon: 'none' })
      }
    },
  })
}

const resetForm = () => {
  editingId.value = null
  name.value = ''
}

onShow(() => {
  fetchList()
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
  top: 100rpx;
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

.segment {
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
  position: relative;
  z-index: 1;
  background: var(--card);
  border-radius: var(--radius);
  padding: 26rpx;
  box-shadow: var(--shadow);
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

.input {
  margin-top: 12rpx;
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

.card-list .row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14rpx 0;
  border-top: 1rpx solid rgba(18, 18, 18, 0.06);
}

.card-list .row:first-child {
  border-top: none;
}

.row-title {
  font-size: 26rpx;
  font-weight: 600;
}

.row-desc {
  font-size: 22rpx;
  color: var(--ink-400);
}

.row-actions {
  display: flex;
  gap: 10rpx;
}

.empty {
  padding: 24rpx 0;
  font-size: 24rpx;
  color: var(--ink-400);
}
</style>
