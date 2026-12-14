<template>
  <s-layout
    :title="navTitle"
    navbar="normal"
    :showHeaderButton="false"
    tabbar="/pages/index/index"
    :bgStyle="{ color: '#ffffff' }"
    :onShareAppMessage="shareInfo"
    @search="onSearch"
  >
    <!-- 加载态 -->
    <view v-if="state.loading" class="home-loading">
      <uni-load-more status="loading" :content-text="{ contentrefresh: '加载中…' }" />
    </view>

    <!-- 错误态（含重试，不允许静默失败） -->
    <s-empty
      v-else-if="state.error"
      icon="/static/internet-empty.png"
      :text="state.error"
      showAction
      actionText="重新加载"
      @clickAction="loadHome"
    />

    <view v-else class="home-page">
      <!-- 1. 品牌 Banner：有轮播图走轮播，无图走品牌首屏（真实品牌数据，不是假数据） -->
      <view class="home-banner-wrap">
        <swiper
          v-if="state.banners.length"
          class="home-banner-swiper"
          circular
          autoplay
          :interval="4000"
          indicator-dots
          indicator-color="rgba(255,255,255,0.5)"
          indicator-active-color="#ffffff"
        >
          <swiper-item v-for="(it, idx) in state.banners" :key="it.id || idx">
            <image
              class="home-banner-img"
              :src="it.imgUrl"
              mode="aspectFill"
              @tap="onBannerTap(it)"
            />
          </swiper-item>
        </swiper>
        <view v-else class="home-brand-hero">
          <image
            v-if="state.companyCard.brandLogo"
            class="home-brand-logo"
            :src="state.companyCard.brandLogo"
            mode="aspectFit"
          />
          <view class="home-brand-name">{{ state.companyCard.brandName || '威勒商城' }}</view>
          <view v-if="state.companyCard.brandSub" class="home-brand-sub">
            {{ state.companyCard.brandSub }}
          </view>
        </view>
      </view>

      <!-- 2. 功能宫格（中文大标题 + 英文副标双行） -->
      <view v-if="state.menus.length" class="home-section">
        <view class="home-menu-grid">
          <view
            class="home-menu-card wl-tap"
            v-for="(it, idx) in state.menus"
            :key="idx"
            @tap="goPath(it.url)"
          >
            <image v-if="it.icon" class="home-menu-icon" :src="it.icon" mode="aspectFit" />
            <view class="home-menu-title">{{ it.title }}</view>
            <view class="home-menu-sub">{{ it.subTitle }}</view>
          </view>
        </view>
      </view>

      <!-- 3. 视频/广告位（按配置展示；未配置则不占位） -->
      <view v-if="hasVideoPromo" class="home-section">
        <view class="home-video-promo wl-tap" @tap="onVideoPromoTap">
          <image
            v-if="state.videoPromo.cover"
            class="home-video-cover"
            :src="state.videoPromo.cover"
            mode="aspectFill"
          />
          <view class="home-video-mask">
            <view class="home-video-play">
              <text class="cicon-play-circle"></text>
            </view>
          </view>
        </view>
      </view>

      <!-- 4. 企业名片卡 -->
      <view v-if="hasCompanyCard" class="home-section">
        <view class="home-company wl-card">
          <view class="home-company-left">
            <image
              v-if="state.companyCard.brandLogo"
              class="home-company-logo"
              :src="state.companyCard.brandLogo"
              mode="aspectFit"
            />
            <view class="home-company-brand">{{ state.companyCard.brandName }}</view>
            <view class="home-company-sub">{{ state.companyCard.brandSub }}</view>
          </view>
          <view class="home-company-mid">
            <view class="home-company-name">{{ state.companyCard.companyName }}</view>
            <view class="home-company-row">
              <text v-if="state.companyCard.contactName">{{ state.companyCard.contactName }}</text>
              <text v-if="state.companyCard.contactTitle" class="home-company-title">
                {{ state.companyCard.contactTitle }}
              </text>
            </view>
            <view v-if="state.companyCard.phone" class="home-company-phone">
              {{ state.companyCard.phone }}
            </view>
            <view v-if="state.companyCard.entityName" class="home-company-entity">
              {{ state.companyCard.entityName }}
            </view>
          </view>
          <view class="home-company-actions">
            <view class="home-company-btn wl-tap" @tap="onWechat">
              <text class="cicon-chat-bubble-o"></text>
              <text class="btn-text">微信</text>
            </view>
            <view class="home-company-btn wl-tap" @tap="onPhone">
              <text class="cicon-phone"></text>
              <text class="btn-text">电话</text>
            </view>
            <view class="home-company-btn wl-tap" @tap="onNavigate">
              <text class="cicon-location-on"></text>
              <text class="btn-text">导航</text>
            </view>
          </view>
        </view>
      </view>

      <!-- 5. 品牌主张短句 -->
      <view v-if="state.slogan" class="home-section">
        <view class="home-slogan">{{ state.slogan }}</view>
      </view>

      <!-- 6. 品牌介绍横卡 -->
      <view v-if="hasIntroVideo" class="home-section">
        <view class="home-intro wl-card wl-tap" @tap="onIntroTap">
          <view class="home-intro-cover">
            <image
              v-if="state.introVideo.cover"
              class="home-intro-img"
              :src="state.introVideo.cover"
              mode="aspectFill"
            />
            <view class="home-intro-play">
              <text class="cicon-play-circle"></text>
            </view>
          </view>
          <view class="home-intro-right">
            <view class="home-intro-title">{{ state.introVideo.title || '品牌介绍' }}</view>
            <view v-if="state.introVideo.desc" class="home-intro-desc">
              {{ state.introVideo.desc }}
            </view>
          </view>
        </view>
      </view>
    </view>

    <!-- 联系号码弹窗（微信/电话共用） -->
    <su-popup :show="state.showContact" round="10" @close="state.showContact = false">
      <view class="contact-pop">
        <view class="contact-pop-title">{{ state.contactTitle }}</view>
        <view class="contact-pop-value">{{ state.contactValue }}</view>
        <button class="ss-reset-button contact-pop-btn ui-BG-Main" @tap="copyContact">
          复制
        </button>
      </view>
    </su-popup>
  </s-layout>
</template>

<script setup>
  /**
   * 首页（S5 任务 5.1）
   *
   * 数据来源：GET /no-auth/home/index（S2 任务 2.11），6 个区块：
   *   轮播 / 功能宫格 / 视频位 / 企业名片 / 品牌主张 / 品牌介绍横卡
   *
   * 区块为空时隐藏该区块（不渲染空占位）；接口失败显示错误态 + 重试。
   */
  import { computed, reactive } from 'vue';
  import { onLoad, onShow, onPullDownRefresh } from '@dcloudio/uni-app';
  import sheep from '@/sheep';
  import $share from '@/sheep/platform/share';

  // 隐藏原生 tabBar（项目统一使用自定义 s-tabbar）
  uni.hideTabBar();

  const state = reactive({
    loading: true,
    error: '',
    banners: [],
    menus: [],
    videoPromo: {},
    companyCard: {},
    slogan: '',
    introVideo: {},
    showContact: false,
    contactTitle: '',
    contactValue: '',
  });

  const navTitle = computed(() => {
    const card = state.companyCard || {};
    return card.brandName ? `${card.brandName} · ${card.brandSub || '全空间饰面系统'}` : '威勒商城';
  });

  const hasVideoPromo = computed(() => {
    const v = state.videoPromo || {};
    return !!(v.cover || v.videoUrl || v.url);
  });

  const hasCompanyCard = computed(() => {
    const c = state.companyCard || {};
    return !!(c.companyName || c.contactName || c.phone || c.brandName);
  });

  const hasIntroVideo = computed(() => {
    const v = state.introVideo || {};
    return !!(v.cover || v.title || v.desc || v.url);
  });

  const shareInfo = computed(() =>
    sheep.$platform.share.getShareInfo(
      {
        title: navTitle.value,
        desc: state.slogan || '同色·同纹·同质，空间饰面一体化',
        image: sheep.$url.cdn(sheep.$store('app').info.logo || ''),
        params: { page: '1' },
      },
      { type: 'user' },
    ),
  );

  async function loadHome() {
    state.loading = true;
    state.error = '';
    try {
      const res = await sheep.$api.home.homeIndex();
      const { ok, data, msg } = sheep.$helper.unwrap(res);
      if (!ok || !data) {
        state.error = msg || '首页数据加载失败，请重试';
        return;
      }
      state.banners = Array.isArray(data.banners) ? data.banners : [];
      state.menus = Array.isArray(data.menus) ? data.menus : [];
      state.videoPromo = data.videoPromo || {};
      state.companyCard = data.companyCard || {};
      state.slogan = data.slogan || '';
      state.introVideo = data.introVideo || {};
    } catch (e) {
      state.error = '网络异常，请检查网络后重试';
    } finally {
      state.loading = false;
    }
  }

  function goPath(url) {
    if (!url) {
      sheep.$helper.toast('该入口尚未配置跳转地址');
      return;
    }
    if (url.startsWith('http')) {
      sheep.$router.go(url);
      return;
    }
    const path = url.split('?')[0];
    // 离开 tab 页时先让原生 tabBar 恢复显示（自定义 tabbar 只存在于 tab 页）
    if (!TABBAR.includes(path)) {
      uni.showTabBar({ fail: () => {} });
    }
    sheep.$router.go(url);
  }

  function onBannerTap(item) {
    if (item && item.linkUrl) goPath(item.linkUrl);
  }

  function onSearch(keyword) {
    if (!keyword) return;
    sheep.$router.go('/pages/product/index', { keyword });
  }

  function onVideoPromoTap() {
    const v = state.videoPromo || {};
    if (v.url) {
      goPath(v.url);
      return;
    }
    if (v.videoUrl) {
      openVideo(v.videoUrl);
      return;
    }
    sheep.$helper.toast('视频尚未配置');
  }

  function onIntroTap() {
    const v = state.introVideo || {};
    if (v.url) {
      goPath(v.url);
      return;
    }
    if (v.cover) {
      sheep.$helper.toast('介绍视频尚未配置');
    }
  }

  function openVideo(url) {
    // #ifdef MP-WEIXIN
    const ctx = uni.createVideoContext('homeVideo');
    if (ctx) ctx.requestFullScreen({ direction: 90 });
    // #endif
    sheep.$helper.toast('请在视频位中播放');
  }

  function onWechat() {
    const c = state.companyCard || {};
    if (c.wechat) {
      state.contactTitle = '微信号';
      state.contactValue = c.wechat;
      state.showContact = true;
      return;
    }
    if (c.phone) {
      state.contactTitle = '联系电话';
      state.contactValue = c.phone;
      state.showContact = true;
      return;
    }
    sheep.$helper.toast('暂未配置联系方式');
  }

  function onPhone() {
    const c = state.companyCard || {};
    if (!c.phone) {
      sheep.$helper.toast('暂未配置联系电话');
      return;
    }
    uni.makePhoneCall({
      phoneNumber: String(c.phone),
      fail: () => {},
    });
  }

  function onNavigate() {
    const c = state.companyCard || {};
    const lat = Number(c.latitude || 0);
    const lng = Number(c.longitude || 0);
    if (lat && lng) {
      uni.openLocation({
        latitude: lat,
        longitude: lng,
        name: c.companyName || c.brandName || '公司地址',
        address: c.address || '',
        fail: () => sheep.$helper.toast('导航打开失败'),
      });
      return;
    }
    if (c.address) {
      state.contactTitle = '公司地址';
      state.contactValue = c.address;
      state.showContact = true;
      return;
    }
    sheep.$helper.toast('暂未配置公司地址');
  }

  function copyContact() {
    sheep.$helper.copyText(state.contactValue);
    state.showContact = false;
  }

  // S6 任务 6.3：解析分享参数 spm（记录分享 + 绑定上下级 spread_uid）
  function handleSpm(options) {
    if (options && options.spm) {
      // 页面已带 spm 参数进入，这里只做埋点与绑定，不再二次跳转
      $share.decryptSpm(options.spm, { skipRedirect: true });
    }
  }

  onLoad((options) => {
    loadHome();
    handleSpm(options);
  });

  // 从商品详情返回时恢复原生 tabBar 隐藏状态
  onShow(() => {
    uni.hideTabBar({ fail: () => {} });
  });

  onPullDownRefresh(async () => {
    await loadHome();
    uni.stopPullDownRefresh();
  });
</script>

<style lang="scss" scoped>
  .home-page {
    background-color: var(--ui-BG);
    padding-bottom: 40rpx;
  }

  .home-loading {
    padding-top: 120rpx;
  }

  .home-section {
    padding: 0 $space-page;
    margin-bottom: 24rpx;
  }

  .home-banner-wrap {
    padding: 0 $space-page;
    margin-bottom: 24rpx;
  }

  .home-banner-swiper {
    width: 100%;
    height: 340rpx;
    border-radius: $radius-banner;
    overflow: hidden;
    background-color: #f5f5f5;
  }

  .home-banner-img {
    width: 100%;
    height: 100%;
    display: block;
  }

  /* 无轮播图时的品牌首屏（品牌名/副标来自接口） */
  .home-brand-hero {
    width: 100%;
    height: 340rpx;
    border-radius: $radius-banner;
    background-color: $color-brand-dark;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    color: #ffffff;
  }

  .home-brand-logo {
    width: 160rpx;
    height: 80rpx;
    margin-bottom: 16rpx;
  }

  .home-brand-name {
    font-size: 44rpx;
    font-weight: 600;
    letter-spacing: 4rpx;
  }

  .home-brand-sub {
    margin-top: 12rpx;
    font-size: 24rpx;
    color: rgba(255, 255, 255, 0.7);
    letter-spacing: 2rpx;
  }

  /* 功能宫格：2 列 */
  .home-menu-grid {
    display: flex;
    flex-wrap: wrap;
    justify-content: space-between;
  }

  .home-menu-card {
    width: calc(50% - 8rpx);
    height: 160rpx;
    margin-bottom: 16rpx;
    box-sizing: border-box;
    background-color: var(--ui-BG);
    border: 1rpx solid var(--ui-Border-card);
    border-radius: $radius-card;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
  }

  .home-menu-icon {
    width: 48rpx;
    height: 48rpx;
    margin-bottom: 8rpx;
  }

  .home-menu-title {
    font-size: 32rpx;
    font-weight: 600;
    color: var(--ui-TC);
    line-height: 44rpx;
  }

  .home-menu-sub {
    margin-top: 4rpx;
    font-size: 18rpx;
    color: var(--ui-TC-3);
    text-transform: uppercase;
    letter-spacing: 1rpx;
    line-height: 26rpx;
  }

  /* 视频广告位 */
  .home-video-promo {
    position: relative;
    width: 100%;
    height: 460rpx;
    border-radius: $radius-card;
    overflow: hidden;
    background-color: #111111;
  }

  .home-video-cover {
    width: 100%;
    height: 100%;
    display: block;
  }

  .home-video-mask {
    position: absolute;
    left: 0;
    top: 0;
    right: 0;
    bottom: 0;
    display: flex;
    align-items: center;
    justify-content: center;
    background-color: rgba(0, 0, 0, 0.25);
  }

  .home-video-play {
    width: 96rpx;
    height: 96rpx;
    border-radius: 50%;
    background-color: rgba(255, 255, 255, 0.9);
    display: flex;
    align-items: center;
    justify-content: center;
    color: #1a1a1a;
    font-size: 56rpx;
  }

  /* 企业名片卡 */
  .home-company {
    display: flex;
    align-items: center;
    padding: 24rpx;
  }

  .home-company-left {
    width: 150rpx;
    flex-shrink: 0;
    display: flex;
    flex-direction: column;
    align-items: flex-start;
  }

  .home-company-logo {
    width: 120rpx;
    height: 60rpx;
    margin-bottom: 8rpx;
  }

  .home-company-brand {
    font-size: 28rpx;
    font-weight: 600;
    color: var(--ui-TC);
  }

  .home-company-sub {
    font-size: 20rpx;
    color: var(--ui-TC-3);
    line-height: 28rpx;
  }

  .home-company-mid {
    flex: 1;
    min-width: 0;
    padding: 0 16rpx;
  }

  .home-company-name {
    font-size: 32rpx;
    font-weight: 600;
    color: var(--ui-TC);
    line-height: 44rpx;
  }

  .home-company-row {
    font-size: 26rpx;
    color: var(--ui-TC-2);
    line-height: 38rpx;
  }

  .home-company-title {
    margin-left: 12rpx;
  }

  .home-company-phone {
    font-size: 28rpx;
    color: var(--ui-TC);
    line-height: 40rpx;
  }

  .home-company-entity {
    font-size: 22rpx;
    color: var(--ui-TC-3);
    line-height: 32rpx;
  }

  .home-company-actions {
    display: flex;
    flex-direction: column;
    flex-shrink: 0;
  }

  .home-company-btn {
    width: 88rpx;
    height: 88rpx;
    margin-bottom: 12rpx;
    border-radius: $radius-card;
    background-color: #f5f5f5;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    color: var(--ui-TC-1);

    &:last-child {
      margin-bottom: 0;
    }

    text:first-child {
      font-size: 32rpx;
      line-height: 36rpx;
    }

    .btn-text {
      font-size: 18rpx;
      line-height: 24rpx;
    }
  }

  /* 品牌主张 */
  .home-slogan {
    text-align: center;
    font-size: 28rpx;
    color: var(--ui-TC-2);
    letter-spacing: 2rpx;
    padding: 8rpx 0;
  }

  /* 品牌介绍横卡 */
  .home-intro {
    display: flex;
    align-items: stretch;
    overflow: hidden;
  }

  .home-intro-cover {
    position: relative;
    width: 280rpx;
    height: 200rpx;
    flex-shrink: 0;
    background-color: #111111;
  }

  .home-intro-img {
    width: 100%;
    height: 100%;
    display: block;
  }

  .home-intro-play {
    position: absolute;
    left: 50%;
    top: 50%;
    transform: translate(-50%, -50%);
    color: #ffffff;
    font-size: 60rpx;
    opacity: 0.9;
  }

  .home-intro-right {
    flex: 1;
    min-width: 0;
    padding: 24rpx;
    display: flex;
    flex-direction: column;
    justify-content: center;
  }

  .home-intro-title {
    font-size: 32rpx;
    font-weight: 600;
    color: var(--ui-TC);
  }

  .home-intro-desc {
    margin-top: 12rpx;
    font-size: 24rpx;
    color: var(--ui-TC-3);
    line-height: 36rpx;
  }

  /* 联系号码弹窗 */
  .contact-pop {
    padding: 48rpx 40rpx 40rpx;
    text-align: center;
  }

  .contact-pop-title {
    font-size: 26rpx;
    color: var(--ui-TC-3);
  }

  .contact-pop-value {
    margin-top: 16rpx;
    font-size: 40rpx;
    font-weight: 600;
    color: var(--ui-TC);
  }

  .contact-pop-btn {
    margin-top: 36rpx;
    width: 100%;
    height: 80rpx;
    line-height: 80rpx;
    border-radius: $round-pill;
    font-size: 28rpx;
    color: #ffffff;
  }
</style>
