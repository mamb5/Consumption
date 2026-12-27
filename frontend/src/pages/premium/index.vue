<template>
  <view class="page">
    <view class="bg-orb orb-1"></view>
    <view class="bg-orb orb-2"></view>
    <view class="bg-orb orb-3"></view>

    <view class="header">
      <view>
        <text class="title">剁手日记 PRO</text>
        <text class="subtitle">把记账变成更聪明的习惯</text>
      </view>
      <view class="pill">
        <text class="pill-text">会员</text>
      </view>
    </view>

    <view class="card hero-card float-in">
      <text class="hero-title">智能识别 + 深度洞察</text>
      <text class="hero-desc">自动识别账单、异常提醒、年度报告，一键提升管理效率。</text>
      <view class="hero-price">
        <text class="price">¥ 12</text>
        <text class="per">/ 月</text>
      </view>
      <view class="hero-actions">
        <view class="jelly-btn">立即开通</view>
        <view class="ghost-btn">体验 7 天</view>
      </view>
    </view>

    <view class="bento float-in delay-1">
      <view class="card feature-card">
        <text class="feature-title">账单自动识别</text>
        <text class="feature-desc">微信账单/短信自动解析，分类更准确。</text>
      </view>
      <view class="card feature-card">
        <text class="feature-title">预算策略与预测</text>
        <text class="feature-desc">分类预算、超支预测、滚动预算更安心。</text>
      </view>
      <view class="card feature-card">
        <text class="feature-title">年度可视化报告</text>
        <text class="feature-desc">年度消费画像、情绪曲线、成长回顾。</text>
      </view>
      <view class="card feature-card">
        <text class="feature-title">共享账本</text>
        <text class="feature-desc">情侣/家庭协作记账，自动分账更省心。</text>
      </view>
    </view>
  </view>
</template>

<script setup></script>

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
  top: 200rpx;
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
  margin-top: 6rpx;
  font-size: 24rpx;
  color: var(--ink-500);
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
  margin-bottom: 18rpx;
}

.hero-card {
  background: linear-gradient(150deg, rgba(255, 255, 255, 0.98), rgba(255, 245, 238, 0.9));
}

.hero-title {
  font-size: 30rpx;
  font-weight: 700;
}

.hero-desc {
  margin-top: 10rpx;
  font-size: 22rpx;
  color: var(--ink-500);
}

.hero-price {
  margin-top: 16rpx;
  display: flex;
  align-items: baseline;
  gap: 8rpx;
}

.price {
  font-size: 44rpx;
  font-weight: 700;
  color: var(--jelly-deep);
}

.per {
  font-size: 22rpx;
  color: var(--ink-400);
}

.hero-actions {
  margin-top: 18rpx;
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 14rpx;
}

.jelly-btn {
  text-align: center;
  padding: 16rpx 0;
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
  text-align: center;
  padding: 16rpx 0;
  border-radius: 999rpx;
  background: rgba(18, 18, 18, 0.06);
  color: var(--ink-700);
  font-size: 24rpx;
  font-weight: 600;
}

.bento {
  position: relative;
  z-index: 1;
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16rpx;
}

.feature-card {
  background: rgba(255, 255, 255, 0.96);
}

.feature-title {
  font-size: 24rpx;
  font-weight: 700;
}

.feature-desc {
  margin-top: 6rpx;
  font-size: 22rpx;
  color: var(--ink-500);
}

.float-in {
  animation: floatIn var(--anim-duration, 520ms) var(--anim-ease, ease-out) both;
}

.delay-1 { animation-delay: 120ms; }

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
