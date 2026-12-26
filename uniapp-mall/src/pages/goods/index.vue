<template>
  <view>
    <s-layout :onShareAppMessage="shareInfo" title="商品详情" :bgStyle="{ color: '#ffffff' }">
      <!-- 骨架屏 -->
      <view v-if="state.skeletonLoading" class="detail-skeleton">
        <view class="sk-block sk-swiper"></view>
        <view class="sk-block sk-title"></view>
        <view class="sk-block sk-cell"></view>
      </view>

      <!-- 不存在 / 下架 -->
      <s-empty
        v-else-if="state.goodsInfo === null"
        text="商品不存在或已下架"
        icon="/static/soldout-empty.png"
        showAction
        actionText="再逛逛"
        actionUrl="/pages/product/index"
      />

      <block v-else>
        <!-- 1. 主图 swiper（支持视频） -->
        <su-swiper
          v-if="state.goodsSwiper.length"
          class="detail-swiper"
          isPreview
          :list="state.goodsSwiper"
          dotStyle="default"
          imageMode="aspectFill"
          :autoplay="false"
          :height="750"
        />

        <!-- 2. 价格 + 标题卡 -->
        <view class="detail-card detail-price-card">
          <!-- 双价行。D06：产品介绍（productType=2，无支付）没有销售价，
               这里不再渲染「优惠后 ¥0.00」，改为明确的「暂无销售价」提示；
               普通商城商品照常显示价格（0 元也照实显示）。 -->
          <view class="price-row" v-if="showPriceRow">
            <view class="price-after">
              <text class="price-label">优惠后：</text>
              <text class="price-symbol">¥</text>
              <text class="price-num">{{ formatAmount(product.price) }}</text>
              <text class="price-unit">{{ unitText }}</text>
            </view>
            <view
              v-if="hasOriginalPrice"
              class="price-before"
            >
              <text class="price-label">优惠前：</text>
              <text class="price-symbol">¥</text>
              <text class="price-num">{{ formatAmount(product.priceOriginal) }}</text>
              <text class="price-unit">{{ unitText }}</text>
            </view>
          </view>
          <view v-else class="price-none">产品介绍 · 暂无销售价</view>

          <!-- 标题行：型号 + 卖点 -->
          <view class="title-row">
            <text class="title-code" v-if="product.outProductId">{{ product.outProductId }}</text>
            <text class="title-name">{{ product.name }}</text>
            <text class="title-sell" v-if="product.summary">{{ product.summary }}</text>
          </view>
        </view>

        <!-- 3. 属性三列行 -->
        <view class="detail-card attr-card" v-if="attrRows.length">
          <view class="attr-item" v-for="(it, idx) in attrRows" :key="idx">
            <text class="attr-label">{{ it.name }}：</text>
            <text class="attr-value">{{ it.value }}</text>
          </view>
        </view>

        <!-- 3.1 服务保障（来自 sys_config.mall.productService，点击查看明细） -->
        <view class="detail-card service-card" v-if="serviceList.length">
          <detail-cell-service v-model="serviceList" />
        </view>

        <!-- 4. 规格选择（S7：下单入口已隐藏，原商城商品 SKU 链路保留代码但不再展示） -->
        <view
          v-if="SHOW_MALL_ORDER_ENTRY && isMallProduct && state.goodsInfo.skus && state.goodsInfo.skus.length"
          class="detail-card sku-card"
        >
          <detail-cell-sku
            v-model="state.selectedSkuPrice.spData"
            :skus="state.goodsInfo.skus"
            @tap="state.showSelectSku = true"
          />
        </view>

        <!-- 5. 产品介绍分区 -->
        <view class="intro-section" id="intro-section">
          <view class="section-head">
            <view class="section-line"></view>
            <view class="section-title">产品介绍</view>
          </view>
          <view class="intro-content" style="line-height: 0">
            <mp-html :content="detailHtml"></mp-html>
          </view>
        </view>

        <!-- 6. 右侧浮动按钮组（预约 / 客服 / 电话 / 更多，参考 S11）
             参考图为「透明白描边直接压在产品图右侧」；无产品图时改用深色描边，
             保证按钮在白底上依然可见（不出现看不见的死按钮）。 -->
        <view class="float-tools" :class="{ 'float-tools--light': !hasCoverImage }">
          <view class="float-btn float-btn--text wl-tap" @tap="goAppointment">
            <text class="float-text">预约</text>
          </view>
          <view class="float-btn wl-tap" @tap="onService">
            <text class="cicon-chat-bubble"></text>
          </view>
          <view class="float-btn wl-tap" @tap="onPhone">
            <text class="cicon-phone"></text>
          </view>
          <view class="float-btn float-btn--text wl-tap" @tap="state.showMore = true">
            <text class="float-text">更多</text>
          </view>
        </view>

        <!-- 规格弹框（S7：下单入口隐藏，原组件保留） -->
        <s-select-sku
          v-if="SHOW_MALL_ORDER_ENTRY && isMallProduct"
          :goodsInfo="state.goodsInfo"
          :show="state.showSelectSku"
          @addCart="onAddCart"
          @buy="onBuy"
          @change="onSkuChange"
          @close="state.showSelectSku = false"
        />

        <!-- 联系方式弹窗（S7 任务 7.5：客服入口改为微信/电话弹窗） -->
        <su-popup :show="state.showContact" round="10" @close="state.showContact = false">
          <view class="contact-pop">
            <view class="contact-pop-title">{{ state.contactTitle }}</view>
            <view class="contact-pop-value">{{ state.contactValue }}</view>
            <button class="ss-reset-button contact-pop-btn ui-BG-Main" @tap="copyContact">
              复制
            </button>
          </view>
        </su-popup>

        <!-- 更多操作（docs/18 D6：截图不可辨，暂定把「分享 + 首页」收进半屏弹层） -->
        <su-popup :show="state.showMore" round="10" @close="state.showMore = false">
          <view class="more-pop">
            <view class="more-item wl-tap" @tap="onShareFromMore">
              <text class="cicon-share more-icon"></text>
              <text class="more-text">分享给好友</text>
            </view>
            <view class="more-item wl-tap" @tap="goHomeFromMore">
              <text class="cicon-home-o more-icon"></text>
              <text class="more-text">返回首页</text>
            </view>
          </view>
        </su-popup>
      </block>
    </s-layout>
  </view>
</template>

<script setup>
  /**
   * 产品详情（S5 任务 5.3）
   *
   * 接口：GET /no-auth/product/detail/{id}
   * 数据：product / skus / brand / params / videoUrlFull / videoCoverFull
   *
   * 关键点：
   *   - **无「加入购物车」「立即购买」按钮**（参考图 #10/#11，R6 无支付）
   *   - product_type=1（商城商品）仍保留原 SKU 选择 / 下单链路（R2 原有功能保留），
   *     但主入口不暴露；product_type=2（产品介绍）完全无下单入口
   *   - 右侧浮动按钮：预约 / 客服(微信) / 电话 / 分享，全部有真实响应
   */
  import { computed, reactive } from 'vue';
  import { onLoad, onShow } from '@dcloudio/uni-app';
  import sheep from '@/sheep';
  import { formatGoodsSwiper } from '@/sheep/hooks/useGoods';
  import $share from '@/sheep/platform/share';
  import detailCellSku from './components/detail/detail-cell-sku.vue';
  import detailCellService from './components/detail/detail-cell-service.vue';
  import { showShareModal } from '@/sheep/hooks/useModal';
  import { isEmpty } from 'lodash';

  const state = reactive({
    goodsId: 0,
    skeletonLoading: true,
    goodsInfo: {},
    showSelectSku: false,
    goodsSwiper: [],
    selectedSkuPrice: {},
    showContact: false,
    showMore: false,
    contactTitle: '',
    contactValue: '',
    companyCard: {},
  });

  /**
   * S7 任务 7.2：下单入口隐藏开关。
   * 商城下单/SKU 弹框/购物车链路代码保留（R2），但不在产品详情页暴露入口。
   */
  const SHOW_MALL_ORDER_ENTRY = false;

  const product = computed(() => state.goodsInfo?.product || {});
  const detailHtml = computed(
    () => product.value.detailMobileHtml || product.value.detailHtml || '',
  );
  const isMallProduct = computed(() => Number(product.value.productType) === 1);
  /** 是否有销售价（值非空） */
  const hasPriceValue = computed(() => {
    const p = product.value.price;
    return p !== null && p !== undefined && p !== '';
  });
  /** 是否产品介绍（productType=2，无支付） */
  const isProductIntro = computed(() => Number(product.value.productType) === 2);
  /**
   * 是否渲染价格行：
   * - 普通商城商品（productType=1）：照常显示价格（0 元也照实显示）；
   * - 产品介绍（productType=2，无支付）：没有销售价时不显示价格行，改显「暂无销售价」（D06）。
   */
  const showPriceRow = computed(() => !isProductIntro.value || hasPriceValue.value);
  /** 「优惠前」价：只要后台填了就展示（参考图 S10 两价并列） */
  const hasOriginalPrice = computed(() => {
    const p = product.value.priceOriginal;
    return p !== null && p !== undefined && p !== '';
  });
  /** 有无主图（决定浮动按钮用压图样式还是白底描边样式） */
  const hasCoverImage = computed(() => state.goodsSwiper.length > 0);
  const unitText = computed(() => {
    const u = product.value.unit || '';
    return u ? `元 / ${u}` : '';
  });
  const attrRows = computed(() => {
    const params = state.goodsInfo?.params || [];
    return params
      .filter((it) => it && (it.paramName || it.title))
      .slice(0, 3)
      .map((it) => ({ name: it.paramName || it.title, value: it.paramValue || it.content || '' }));
  });
  const serviceList = computed(() => {
    const list = state.goodsInfo?.service || [];
    return Array.isArray(list)
      ? list.filter((it) => it && (it.name || it.description))
      : [];
  });

  function formatAmount(v) {
    if (v === null || v === undefined || v === '') return '0.00';
    return Number(v).toFixed(2);
  }

  const shareInfo = computed(() => {
    if (isEmpty(product.value)) return {};
    return sheep.$platform.share.getShareInfo(
      {
        title: product.value.name,
        image: sheep.$url.cdn(product.value.pic),
        desc: product.value.summary || '',
        params: { page: '2', query: product.value.id },
      },
      {
        type: 'goods',
        title: product.value.name,
        image: sheep.$url.cdn(product.value.pic),
        price: product.value.price,
        original_price: product.value.priceOriginal,
      },
    );
  });

  /**
   * 主图 / 视频轮播数据。
   *
   * 详情接口（GET /no-auth/product/detail/{id}）的商品字段在 res.product 下（pic / albumPics），
   * 视频地址在顶层（videoUrlFull / videoCoverFull）。
   * 原来直接用 res 读 res.pic → 永远取不到主图，
   * 导致「主图 swiper 不渲染」+「浮动按钮退回无主图的深色描边变体（不压图）」。
   */
  function buildSwiper(res) {
    const list = [];
    const p = (res && res.product) || {};
    if (res && res.videoUrlFull) {
      list.push({ src: res.videoUrlFull, type: 'video', poster: res.videoCoverFull || '' });
    }
    if (p.albumPics) {
      list.push(...formatGoodsSwiper(p.albumPics.split(',').filter((s) => s.trim())));
    } else if (p.pic) {
      list.push({ src: sheep.$url.cdn(p.pic), type: 'image' });
    }
    return list;
  }

  function onSkuChange(e) {
    state.selectedSkuPrice = e;
  }

  function onAddCart(e) {
    sheep.$store('cart')
      .add(e)
      .then(() => {
        state.showSelectSku = false;
      });
  }

  function onBuy(e) {
    sheep.$router.go('/pages/order/confirm', {
      data: JSON.stringify({
        order_type: 'goods',
        goods_list: [{ goods_id: e.productId, goods_num: e.buyNum, skuId: e.id }],
      }),
    });
    state.showSelectSku = false;
  }

  function goAppointment() {
    sheep.$router.go('/pages/appointment/index', {
      productId: product.value.id || '',
      productName: product.value.name || '',
    });
  }

  function onService() {
    // 在线客服：进入客服聊天页（REST + 轮询，消息同步外部平台）
    sheep.$router.go('/pages/chat/index');
  }

  function copyContact() {
    sheep.$helper.copyText(state.contactValue);
    state.showContact = false;
  }

  function onPhone() {
    const phone = state.companyCard.phone;
    if (!phone) {
      sheep.$helper.toast('暂未配置联系电话');
      return;
    }
    uni.makePhoneCall({ phoneNumber: String(phone), fail: () => {} });
  }

  function onShare() {
    showShareModal();
  }

  function goHome() {
    sheep.$router.go('/pages/index/index');
  }

  // 更多弹层内的动作：先关弹层再执行，避免弹层盖住分享海报
  function onShareFromMore() {
    state.showMore = false;
    onShare();
  }

  function goHomeFromMore() {
    state.showMore = false;
    goHome();
  }

  async function loadCompanyCard() {
    try {
      const res = await sheep.$api.data.getSysConfig({ configKey: 'mall.companyCard' });
      const { ok, data } = sheep.$helper.unwrap(res);
      if (ok && data) {
        state.companyCard = JSON.parse(data);
      }
    } catch (e) {
      // 企业名片读取失败不影响详情展示
    }
  }

  onLoad(async (options) => {
    // S6 任务 6.3：从分享链接进入商品详情时解析 spm（记录分享 + 绑定上下级）
    if (options && options.spm) {
      // 页面已带 id 与 spm 进入，这里只做埋点与绑定，不再二次跳转
      $share.decryptSpm(options.spm, { skipRedirect: true });
    }
    if (!options.id) {
      state.goodsInfo = null;
      state.skeletonLoading = false;
      return;
    }
    state.goodsId = options.id;
    loadCompanyCard();
    try {
      const res = await sheep.$api.goods.detail(options.id);
      state.goodsInfo = res || null;
      if (res && res.product) {
        state.goodsSwiper = buildSwiper(res);
        let totalStock = 0;
        (res.skus || []).forEach((it) => {
          totalStock += it.stock || 0;
        });
        res.totalStock = totalStock;
      }
    } catch (e) {
      state.goodsInfo = null;
    } finally {
      state.skeletonLoading = false;
    }
  });

  onShow(() => {
    uni.hideTabBar({ fail: () => {} });
  });
</script>

<style lang="scss" scoped>
  .detail-skeleton {
    padding: 24rpx;

    .sk-block {
      background-color: #f5f5f5;
      border-radius: $radius-card;
      margin-bottom: 20rpx;
    }

    .sk-swiper {
      height: 600rpx;
    }

    .sk-title {
      height: 140rpx;
    }

    .sk-cell {
      height: 200rpx;
    }
  }

  .detail-swiper {
    margin-bottom: 20rpx;
  }

  .detail-card {
    background-color: var(--ui-BG);
    margin: 0 20rpx 20rpx;
    padding: 24rpx;
    border: 1rpx solid var(--ui-Border-card);
    border-radius: $radius-card;
  }

  /* 双价行 */
  .price-row {
    display: flex;
    align-items: baseline;
    justify-content: space-between;
    flex-wrap: wrap;
  }

  /* D06：产品介绍（无支付、无销售价）时的提示 */
  .price-none {
    font-size: 26rpx;
    color: var(--ui-TC-3);
    line-height: 40rpx;
  }

  .price-after {
    color: $color-accent-price;
    display: flex;
    align-items: baseline;

    .price-label {
      font-size: 24rpx;
    }

    .price-symbol {
      font-size: 24rpx;
    }

    .price-num {
      font-size: 44rpx;
      font-weight: 600;
      line-height: 48rpx;
    }

    .price-unit {
      font-size: 24rpx;
      margin-left: 4rpx;
    }
  }

  .price-before {
    color: var(--ui-TC-3);
    display: flex;
    align-items: baseline;

    .price-label {
      font-size: 24rpx;
    }

    .price-num {
      font-size: 28rpx;
      text-decoration: line-through;
    }

    .price-unit {
      font-size: 22rpx;
      margin-left: 4rpx;
    }
  }

  /* 标题行 */
  .title-row {
    margin-top: 20rpx;
    display: flex;
    flex-wrap: wrap;
    align-items: baseline;
  }

  .title-code {
    font-size: 32rpx;
    font-weight: 600;
    color: var(--ui-TC);
    margin-right: 16rpx;
  }

  .title-name {
    font-size: 32rpx;
    font-weight: 600;
    color: var(--ui-TC);
    line-height: 46rpx;
  }

  .title-sell {
    /* 参考图 S10：型号 + 名称 + 卖点同一行，不强制换行 */
    margin-left: 12rpx;
    font-size: 26rpx;
    color: var(--ui-TC-2);
    line-height: 38rpx;
  }

  /* 属性三列 */
  .attr-card {
    display: flex;
    justify-content: space-between;
    gap: 12rpx;
  }

  .attr-item {
    flex: 1;
    min-width: 0;
    font-size: 24rpx;
    line-height: 36rpx;
  }

  .attr-label {
    color: var(--ui-TC-3);
  }

  .attr-value {
    color: var(--ui-TC);
  }

  /* 服务保障 */
  .service-card {
    padding: 12rpx 4rpx;
  }

  /* 产品介绍 */
  .intro-section {
    margin: 0 20rpx 40rpx;
    padding: 24rpx;
    border: 1rpx solid var(--ui-Border-card);
    border-radius: $radius-card;
    background-color: var(--ui-BG);
  }

  .section-head {
    display: flex;
    align-items: center;
    margin-bottom: 20rpx;

    .section-line {
      width: 6rpx;
      height: 30rpx;
      background-color: var(--ui-TC);
      border-radius: 3rpx;
    }

    .section-title {
      margin-left: 16rpx;
      font-size: 32rpx;
      font-weight: 600;
      color: var(--ui-TC);
    }
  }

  .intro-content {
    width: 100%;
    overflow: hidden;
  }

  /* 右侧浮动按钮组（参考 S11：透明描边圆钮，直接压在产品图右侧）
     S11 订正：参考图是「透明底 + 细白描边」的圆钮，图标/文字在圈内；
     原来「预约 / 更多」也被 `> text:first-child` 的 36rpx 图标字号命中，
     两字撑出圆外，视觉上变成实心白块，这里单独收窄圈内文字字号。 */
  .float-tools {
    position: fixed;
    right: 16rpx;
    top: 160rpx;
    z-index: 90;
    display: flex;
    flex-direction: column;
    align-items: center;
  }

  .float-btn {
    box-sizing: border-box;
    width: 76rpx;
    height: 76rpx;
    margin-bottom: 20rpx;
    border-radius: 50%;
    border: 1rpx solid rgba(255, 255, 255, 0.92);
    background-color: transparent;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    color: #ffffff;

    > text:first-child {
      font-size: 36rpx;
      line-height: 40rpx;
    }

    .float-text {
      font-size: 22rpx;
      line-height: 28rpx;
    }
  }

  /* 参考图：预约 / 更多 为「圈内文字」，字号不能跟图标一样大，否则溢出圆外 */
  .float-btn--text {
    > text:first-child {
      font-size: 24rpx;
      line-height: 30rpx;
      white-space: nowrap;
    }

    .float-text {
      font-size: 24rpx;
      line-height: 30rpx;
      font-weight: 500;
    }
  }

  /* 无主图时（产品图素材缺失）浮动按钮改为深色描边，并下移到页面下方空白区，
     避免压住标题行右端（无图时顶部就是标题/价格，浮层会盖住文字） */
  .float-tools--light {
    top: auto;
    bottom: 140rpx;

    .float-btn {
      border-color: rgba(0, 0, 0, 0.18);
      color: var(--ui-TC);
    }
  }

  /* 更多弹层（分享 / 返回首页） */
  .more-pop {
    padding: 20rpx 0 40rpx;
  }

  .more-item {
    display: flex;
    align-items: center;
    padding: 32rpx 40rpx;
    color: var(--ui-TC-1);

    & + .more-item {
      border-top: 1rpx solid var(--ui-Line);
    }
  }

  .more-icon {
    font-size: 40rpx;
    margin-right: 24rpx;
  }

  .more-text {
    font-size: 30rpx;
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
