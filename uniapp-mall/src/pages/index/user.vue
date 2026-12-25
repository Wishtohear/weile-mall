<template>
  <s-layout
    title="我的"
    tabbar="/pages/index/user"
    navbar="normal"
    :showHeaderButton="false"
    :bgStyle="{ color: '#F5F5F5' }"
    :onShareAppMessage="shareInfo"
  >
    <view class="user-page">
      <!-- 1. 顶部品牌区 -->
      <view class="brand-area">
        <image
          v-if="companyCard.brandLogo"
          class="brand-logo"
          :src="companyCard.brandLogo"
          mode="aspectFit"
        />
        <view v-else class="brand-name">{{ companyCard.brandName || '威勒商城' }}</view>
        <view v-if="companyCard.brandSub" class="brand-sub">{{ companyCard.brandSub }}</view>
      </view>

      <!-- 2. id 号 -->
      <view class="member-no" v-if="isLogin">
        id号：{{ memberInfo.id || '--' }}
      </view>
      <view class="member-no" v-else @tap="onLogin">
        <text class="login-tip">点击登录</text>
      </view>

      <!-- 3. 双列数据卡 -->
      <view class="data-card wl-card">
        <view class="data-item">
          <view class="data-label">已用点数/总点数</view>
          <view class="data-value">
            {{ formatNum(memberInfo.pointUsed) }}/{{ formatNum(memberInfo.pointTotal) }}
          </view>
        </view>
        <view class="data-divider"></view>
        <view class="data-item">
          <view class="data-label">剩余积分/总积分</view>
          <view class="data-value">
            {{ formatNum(memberInfo.integral) }}/{{ formatNum(memberInfo.integralTotal) }}
          </view>
        </view>
      </view>

      <!-- 4. 菜单列表（参考 S12：每行独立成一张白卡，卡与卡之间留灰底间隙） -->
      <view class="menu-card wl-card">
        <view class="menu-row wl-tap" @tap="go('/pages/user/qrcode/index')">
          <text class="menu-icon cicon-scan"></text>
          <text class="menu-text">我的二维码</text>
          <text class="menu-arrow cicon-forward"></text>
        </view>
      </view>
      <view class="menu-card wl-card">
        <view class="menu-row wl-tap" @tap="go('/pages/coupon/list')">
          <text class="menu-icon cicon-ticket-o"></text>
          <text class="menu-text">我的优惠券</text>
          <text class="menu-arrow cicon-forward"></text>
        </view>
      </view>
      <view class="menu-card wl-card">
        <view class="menu-row wl-tap" @tap="goApply(1)">
          <text class="menu-icon cicon-building-o"></text>
          <text class="menu-text">企业会员申请</text>
          <text class="menu-arrow cicon-forward"></text>
        </view>
      </view>
      <view class="menu-card wl-card">
        <view class="menu-row wl-tap" @tap="goApply(2)">
          <text class="menu-icon cicon-store-2-o"></text>
          <text class="menu-text">门店会员申请</text>
          <text class="menu-arrow cicon-forward"></text>
        </view>
      </view>
      <!-- 「联系我们 ｜ 成为代理」同一行左右两列 -->
      <view class="menu-card wl-card">
        <view class="menu-row menu-row-split">
          <view class="split-item wl-tap" @tap="onContact">
            <text class="menu-icon cicon-service-o"></text>
            <text class="menu-text">联系我们</text>
          </view>
          <view class="split-item wl-tap" @tap="go('/pages/commission/index')">
            <text class="menu-icon cicon-service-fill"></text>
            <text class="menu-text">成为代理</text>
          </view>
          <text class="menu-arrow cicon-forward"></text>
        </view>
      </view>
      <view class="menu-card wl-card">
        <view class="menu-row wl-tap" @tap="go('/pages/user/favorite/index')">
          <text class="menu-icon cicon-favorite-o"></text>
          <text class="menu-text">我的收藏</text>
          <text class="menu-arrow cicon-forward"></text>
        </view>
      </view>

      <!-- 我的预约记录入口（S5 新增：给 5.7 预约页一个查看入口） -->
      <view class="menu-card wl-card">
        <view class="menu-row wl-tap" @tap="go('/pages/appointment/my')">
          <text class="menu-icon cicon-order-o"></text>
          <text class="menu-text">我的预约</text>
          <text class="menu-arrow cicon-forward"></text>
        </view>
      </view>
    </view>

    <!-- 联系我们弹窗 -->
    <su-popup :show="state.showContact" round="10" @close="state.showContact = false">
      <view class="contact-pop">
        <view class="contact-row" v-if="companyCard.phone" @tap="callPhone">
          <text class="contact-label">电话</text>
          <text class="contact-value">{{ companyCard.phone }}</text>
        </view>
        <view class="contact-row" v-if="companyCard.wechat" @tap="copyWechat">
          <text class="contact-label">微信</text>
          <text class="contact-value">{{ companyCard.wechat }}</text>
        </view>
        <view class="contact-row" v-if="companyCard.address">
          <text class="contact-label">地址</text>
          <text class="contact-value">{{ companyCard.address }}</text>
        </view>
        <button
          v-if="!companyCard.phone && !companyCard.wechat && !companyCard.address"
          class="ss-reset-button contact-pop-btn ui-BG-Main"
          @tap="state.showContact = false"
        >
          暂未配置联系方式
        </button>
      </view>
    </su-popup>
  </s-layout>
</template>

<script setup>
  /**
   * 我的（S5 任务 5.6）
   *
   * 改造成参考图 #12 的结构：
   *   品牌区 → id号 → 双列点数/积分卡 → 7 项菜单（含「联系我们 ｜ 成为代理」同行两列）
   *
   * 数据来源（真实接口，无 mock）：
   *   - GET /h5/member/info（pointUsed/pointTotal/integral/integralTotal，S2 已补）
   *   - GET /no-auth/config/get?configKey=mall.companyCard（企业名片）
   */
  import { computed, reactive } from 'vue';
  import { onShow, onPullDownRefresh } from '@dcloudio/uni-app';
  import sheep from '@/sheep';
  import { showAuthModal } from '@/sheep/hooks/useModal';

  uni.hideTabBar();

  const state = reactive({
    companyCard: {},
    showContact: false,
  });

  const companyCard = computed(() => state.companyCard || {});
  const isLogin = computed(() => sheep.$store('user').isLogin);
  const memberInfo = computed(() => sheep.$store('user').userInfo || {});

  const shareInfo = computed(() =>
    sheep.$platform.share.getShareInfo(
      {
        title: '威勒商城',
        desc: state.companyCard.brandSub || '全空间·饰面系统',
        image: sheep.$url.cdn(sheep.$store('app').info.logo || ''),
        params: { page: '1' },
      },
      { type: 'user' },
    ),
  );

  function formatNum(v) {
    if (v === null || v === undefined || v === '') return '0';
    const n = Number(v);
    return Number.isInteger(n) ? String(n) : n.toFixed(2);
  }

  let contactErrorTipShown = false;

  function notifyContactError() {
    // 一次性提示：避免每次 onShow 重复弹 toast
    if (contactErrorTipShown) return;
    contactErrorTipShown = true;
    sheep.$helper.toast('联系方式加载失败，请下拉刷新重试');
  }

  async function loadCompanyCard() {
    try {
      const res = await sheep.$api.data.getSysConfig({ configKey: 'mall.companyCard' });
      // 网络异常时请求库返回 false（不抛错），需显式识别，避免静默失败
      if (res === false) {
        notifyContactError();
        return;
      }
      const { ok, data } = sheep.$helper.unwrap(res);
      if (ok && data) {
        state.companyCard = JSON.parse(data);
      }
    } catch (e) {
      // code !== 200 时响应拦截器已提示（reject 值为字符串），此处只处理其余异常
      if (typeof e !== 'string') notifyContactError();
    }
  }

  function onLogin() {
    // D11：H5 端没有微信小程序专属的 getPhoneNumber 按钮，
    // 固定弹 wechatMiniLogin 会让 H5 完全无法登录 → 按平台分流。
    if (sheep.$platform.name === 'WechatMiniProgram') {
      showAuthModal('wechatMiniLogin');
      return;
    }
    showAuthModal('smsLogin');
  }

  function go(path) {
    if (!path) return;
    if (!TABBAR.includes(path)) {
      uni.showTabBar({ fail: () => {} });
    }
    sheep.$router.go(path);
  }

  function goApply(applyType) {
    sheep.$router.go('/pages/user/memberApply/index', { applyType });
  }

  function onContact() {
    state.showContact = true;
  }

  function callPhone() {
    if (!companyCard.value.phone) return;
    uni.makePhoneCall({ phoneNumber: String(companyCard.value.phone), fail: () => {} });
  }

  function copyWechat() {
    if (!companyCard.value.wechat) return;
    sheep.$helper.copyText(companyCard.value.wechat);
  }

  onShow(() => {
    uni.hideTabBar({ fail: () => {} });
    loadCompanyCard();
    sheep.$store('user').updateUserData();
  });

  onPullDownRefresh(async () => {
    loadCompanyCard();
    await sheep.$store('user').updateUserData();
    uni.stopPullDownRefresh();
  });
</script>

<style lang="scss" scoped>
  .user-page {
    background-color: #f5f5f5;
    min-height: 100vh;
    padding: 24rpx $space-page 60rpx;
    box-sizing: border-box;
  }

  .brand-area {
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: 30rpx 0 24rpx;
  }

  .brand-logo {
    width: 200rpx;
    height: 100rpx;
  }

  .brand-name {
    font-size: 36rpx;
    font-weight: 600;
    color: var(--ui-TC);
  }

  .brand-sub {
    margin-top: 8rpx;
    font-size: 20rpx;
    color: var(--ui-TC-3);
  }

  .member-no {
    text-align: center;
    font-size: 36rpx;
    font-weight: 600;
    color: var(--ui-TC);
    margin-bottom: 24rpx;

    .login-tip {
      color: var(--ui-BG-Main);
    }
  }

  .data-card {
    display: flex;
    align-items: center;
    padding: 32rpx 0;
    margin-bottom: 24rpx;
  }

  .data-item {
    flex: 1;
    display: flex;
    flex-direction: column;
    align-items: center;
  }

  .data-divider {
    width: 1rpx;
    height: 60rpx;
    background-color: #eeeeee;
  }

  .data-label {
    font-size: 24rpx;
    color: var(--ui-TC-3);
  }

  .data-value {
    margin-top: 12rpx;
    font-size: 36rpx;
    font-weight: 600;
    color: var(--ui-TC);
  }

  .menu-card {
    margin-bottom: 20rpx;
    padding: 0 24rpx;
  }

  .menu-row {
    display: flex;
    align-items: center;
    height: 104rpx;
    border-bottom: 1rpx solid #f5f5f5;

    &:last-child {
      border-bottom: none;
    }

    .menu-icon {
      font-size: 40rpx;
      color: var(--ui-TC);
      margin-right: 20rpx;
    }

    .menu-text {
      flex: 1;
      font-size: 30rpx;
      color: var(--ui-TC);
    }

    .menu-arrow {
      font-size: 24rpx;
      color: #cccccc;
    }
  }

  .menu-row-split {
    .split-item {
      flex: 1;
      display: flex;
      align-items: center;
    }
  }

  .contact-pop {
    padding: 40rpx;
  }

  .contact-row {
    display: flex;
    align-items: center;
    padding: 20rpx 0;
    border-bottom: 1rpx solid #f5f5f5;

    .contact-label {
      width: 120rpx;
      font-size: 26rpx;
      color: var(--ui-TC-3);
    }

    .contact-value {
      flex: 1;
      font-size: 28rpx;
      color: var(--ui-TC);
    }
  }

  .contact-pop-btn {
    margin-top: 24rpx;
    width: 100%;
    height: 80rpx;
    line-height: 80rpx;
    border-radius: $round-pill;
    color: #ffffff;
  }
</style>
