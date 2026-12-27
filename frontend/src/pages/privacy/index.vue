<template>
  <view class="page">
    <view class="header">
      <text class="title">隐私政策</text>
      <text class="subtitle">我们如何使用你的数据</text>
    </view>

    <view class="card">
      <text class="section-title">数据收集</text>
      <text class="section-text">仅用于记账功能的必要数据，不做与功能无关的用途。</text>
    </view>

    <view class="card">
      <text class="section-title">数据使用</text>
      <text class="section-text">用于展示账单、统计与个人资料，不对外共享或出售。</text>
    </view>

    <view class="card">
      <text class="section-title">数据存储与删除</text>
      <text class="section-text">你可在“我的”页面联系客服或反馈要求删除数据。</text>
    </view>
  </view>
</template>

<script setup>
</script>

<style>
.page {
  min-height: 100vh;
  padding: 64rpx 40rpx 120rpx;
  background: #f8fafc;
  color: #0f172a;
  font-family: "Outfit", "PingFang SC", "Hiragino Sans GB", "Microsoft YaHei", sans-serif;
}

.header {
  margin-bottom: 28rpx;
}

.title {
  font-size: 44rpx;
  font-weight: 700;
}

.subtitle {
  margin-top: 8rpx;
  font-size: 24rpx;
  color: #64748b;
}

.card {
  background: #ffffff;
  border-radius: 24rpx;
  padding: 28rpx;
  box-shadow: 0 16rpx 36rpx rgba(15, 23, 42, 0.08);
  margin-bottom: 18rpx;
}

.section-title {
  font-size: 28rpx;
  font-weight: 700;
}

.section-text {
  margin-top: 10rpx;
  font-size: 24rpx;
  color: #475569;
  line-height: 1.6;
}
</style>
