<template>
  <s-layout title="我的二维码" :bgStyle="{ color: '#ffffff' }">
    <view class="qrcode-page">
      <view v-if="state.loading" class="loading">
        <uni-load-more status="loading" :content-text="{ contentrefresh: '加载中…' }" />
      </view>
      <s-empty
        v-else-if="state.error"
        icon="/static/internet-empty.png"
        :text="state.error"
        showAction
        actionText="重新加载"
        @clickAction="loadQrcode"
      />
      <view v-else class="qrcode-card wl-card">
        <view class="qrcode-title">我的会员二维码</view>
        <view class="qrcode-box">
          <image
            v-if="state.qrcode"
            class="qrcode-img"
            :src="state.qrcode"
            mode="aspectFit"
            show-menu-by-longpress
          />
          <view v-else class="qrcode-empty">暂无二维码</view>
        </view>
        <view class="qrcode-tip">向门店出示此二维码，用于会员身份核验</view>
      </view>
    </view>
  </s-layout>
</template>

<script setup>
  /**
   * 我的二维码（S5 任务 5.8）
   *
   * 接口：GET /h5/member/wechat/code（现有接口，返回 base64 字符串的 data 字段）
   * 说明：真实二维码依赖微信 getwxacodeunlimit 接口，未配置微信凭证时返回空 → 显示空态。
   */
  import { reactive } from 'vue';
  import { onLoad } from '@dcloudio/uni-app';
  import sheep from '@/sheep';

  const state = reactive({
    loading: true,
    error: '',
    qrcode: '',
  });

  async function loadQrcode() {
    state.loading = true;
    state.error = '';
    try {
      const res = await sheep.$api.memberExtra.qrcode({ scene: '1' });
      const { ok, data, msg } = sheep.$helper.unwrap(res);
      if (!ok) {
        state.error = msg || '二维码获取失败';
        return;
      }
      if (data) {
        state.qrcode = data.startsWith('data:') ? data : 'data:image/png;base64,' + data;
      }
    } catch (e) {
      state.error = '二维码获取失败，请重试';
    } finally {
      state.loading = false;
    }
  }

  onLoad(() => loadQrcode());
</script>

<style lang="scss" scoped>
  .qrcode-page {
    background-color: var(--ui-BG);
    min-height: 100vh;
    padding: 60rpx $space-page;
    box-sizing: border-box;
  }

  .loading {
    padding-top: 120rpx;
  }

  .qrcode-card {
    padding: 48rpx 32rpx;
    display: flex;
    flex-direction: column;
    align-items: center;
  }

  .qrcode-title {
    font-size: 32rpx;
    font-weight: 600;
    color: var(--ui-TC);
  }

  .qrcode-box {
    margin-top: 36rpx;
    width: 440rpx;
    height: 440rpx;
    display: flex;
    align-items: center;
    justify-content: center;
  }

  .qrcode-img {
    width: 440rpx;
    height: 440rpx;
  }

  .qrcode-empty {
    font-size: 26rpx;
    color: var(--ui-TC-3);
  }

  .qrcode-tip {
    margin-top: 32rpx;
    font-size: 24rpx;
    color: var(--ui-TC-3);
    text-align: center;
  }
</style>
