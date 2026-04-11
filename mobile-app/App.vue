<template>
  <view>
    <slot />
  </view>
</template>

<style lang="scss">
page {
  background: linear-gradient(180deg, #fbfcfe 0%, #f2f5f9 100%);
  color: #111827;
  font-family: "PingFang SC", "Microsoft YaHei", sans-serif;
}

.mobile-page {
  min-height: 100vh;
  padding: 32rpx;
}

.glass-card {
  padding: 28rpx;
  border: 1rpx solid rgba(148, 163, 184, 0.18);
  border-radius: 28rpx;
  background: rgba(255, 255, 255, 0.82);
  box-shadow: 0 18rpx 48rpx rgba(15, 23, 42, 0.08);
}

.hero-title {
  font-size: 44rpx;
  font-weight: 700;
  line-height: 1.2;
  letter-spacing: -1rpx;
}

.hero-text {
  margin-top: 16rpx;
  color: #5b6472;
  font-size: 26rpx;
  line-height: 1.7;
}

.primary-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 88rpx;
  border-radius: 24rpx;
  color: #ffffff;
  background: linear-gradient(135deg, #1677ff, #125bd1);
}

.soft-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 84rpx;
  border: 1rpx solid rgba(148, 163, 184, 0.16);
  border-radius: 24rpx;
  background: rgba(255, 255, 255, 0.9);
}

.field-card {
  margin-top: 24rpx;
  padding: 24rpx;
  border-radius: 24rpx;
  background: rgba(255, 255, 255, 0.88);
}

.field-label {
  color: #6b7280;
  font-size: 24rpx;
}

.field-value {
  margin-top: 12rpx;
  font-size: 30rpx;
}
</style>
