<!-- 分销商菜单栏 -->
<template>
  <view class="menu-box ss-flex-col">
    <view class="header-box">
      <view class="header-title">
        <view class="title">功能专区</view>
        <text class="cicon-forward"></text>
      </view>
    </view>
    <view class="menu-list ss-flex ss-flex-wrap">
      <view
        v-for="(item, index) in state.menuList"
        :key="index"
        class="item-box ss-flex-col ss-col-center"
        @tap="onMenuTap(item)"
      >
        <view class="menu-icon-wrap ss-m-b-10">
          <text class="menu-icon cicon" :class="item.iconClass"></text>
        </view>
        <view class="menu-item-title">{{ item.title }}</view>
      </view>
    </view>
  </view>
</template>

<script setup>
  import sheep from '@/sheep';
  import { onLoad } from '@dcloudio/uni-app';
  import { computed, reactive } from 'vue';

  const state = reactive({
    menuList: [
      {
        iconClass: 'cicon-avatars-o',
        title: '我的团队',
        path: '/pages/commission/team',
      },
      {
        iconClass: 'cicon-record-o',
        title: '佣金明细',
        path: '/pages/user/wallet/commission',
      },
      {
        iconClass: 'cicon-order-o',
        title: '分销订单',
        path: '/pages/commission/order',
      },
      {
        iconClass: 'cicon-ticket-o',
        title: '推广商品',
        path: '/pages/commission/goods',
      },
      {
        iconClass: 'cicon-avatar-o',
        title: '我的资料',
        path: '/pages/commission/apply',
        isAgentFrom: true,
      },
      {
        iconClass: 'cicon-share',
        title: '邀请海报',
        path: 'action:showShareModal',
      },
      {
        iconClass: 'cicon-file-text-o',
        title: '分享记录',
        path: '/pages/commission/share-log',
      },
      {
        iconClass: 'cicon-moneybag-o',
        title: '申请提现',
        path: '/pages/pay/withdraw',
      },
    ],
  });

  function onMenuTap(item) {
    if (!item || !item.path) return;
    sheep.$router.go(item.path);
  }
</script>

<style lang="scss" scoped>
  .menu-box {
    margin: 0 auto;
    width: 690rpx;
    margin-bottom: 20rpx;
    margin-top: 20rpx;
    border-radius: 12rpx;
    z-index: 3;
    position: relative;
  }
  .header-box {
    width: 690rpx;
    height: 76rpx;
    position: relative;
    /* S7 回归：原 title1.png 静态资源缺失，改用渐变标题条 */
    background: linear-gradient(90deg, #c98b3e 0%, #e3b56b 100%);
    border-radius: 12rpx 12rpx 0 0;
  }
  .header-title {
    position: absolute;
    left: 20rpx;
    top: 24rpx;
    display: flex;
    align-items: center;
  }
  .title {
    font-size: 28rpx;
    font-weight: 500;
    color: #ffffff;
    line-height: 30rpx;
  }
  .cicon-forward {
    font-size: 30rpx;
    font-weight: 400;
    color: #ffffff;
    line-height: 30rpx;
  }

  .menu-list {
    padding: 50rpx 0 10rpx 0;
    background: #fdfae9;
    border-radius: 0 0 12rpx 12rpx;
  }
  .item-box {
    width: 25%;
    margin-bottom: 40rpx;
  }

  .menu-icon-wrap {
    width: 68rpx;
    height: 68rpx;
    background: #ffffff;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    border: 1rpx solid #f0e2bf;
  }

  .menu-icon {
    font-size: 40rpx;
    color: #a17545;
    line-height: 40rpx;
  }

  .menu-item-title {
    font-size: 24rpx;
    font-weight: 500;
    color: #692e04;
  }
</style>
