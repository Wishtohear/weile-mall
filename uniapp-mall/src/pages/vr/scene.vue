<template>
  <s-layout
    :title="sceneTitle"
    navbar="normal"
    :showHeaderButton="false"
    :bgStyle="{ color: '#0E0E0E' }"
  >
    <view class="vr-scene-page">
      <!-- 1. 全屏场景底图：有场景图用场景图，没有用占位（参考 S07「全屏场景图」） -->
      <image
        v-if="sceneImage"
        class="vr-scene-bg"
        :src="sceneImage"
        mode="aspectFill"
        @load="onBgLoad"
        @error="onBgError"
      />
      <view v-else class="vr-scene-placeholder">
        <text class="vr-scene-placeholder-icon">◻</text>
        <text class="vr-scene-placeholder-text">场景图暂未配置</text>
      </view>

      <!-- 2. 底部渐变遮罩：只压底部，保证场景图本身不被整体压暗（参考 S07 亮度） -->
      <view class="vr-scene-mask"></view>

      <!-- 3. 加载态：底部「努力加载中 ...」+ 进度条（参考 S07） -->
      <view v-if="state.loading" class="vr-scene-loading">
        <text class="vr-scene-loading-text">努力加载中 ...</text>
        <view class="vr-scene-progress">
          <view class="vr-scene-progress-bar"></view>
        </view>
      </view>

      <!-- 4. 错误 / 空态 -->
      <view v-else-if="state.error" class="vr-scene-error">
        <s-empty
          icon="/static/internet-empty.png"
          :text="state.error"
          showAction
          actionText="重新加载"
          @clickAction="loadScene"
        />
      </view>

      <!-- 5. 已加载：场景信息与操作（浮在场景图上，不遮挡整屏） -->
      <view v-else class="vr-scene-body">
        <view class="vr-scene-panel">
          <view class="vr-scene-name">{{ state.scene.title || 'VR 场景' }}</view>
          <view class="vr-scene-tags" v-if="tagText">
            <text class="vr-scene-tag">{{ tagText }}</text>
          </view>
          <view class="vr-scene-actions">
            <view v-if="panoUrl" class="vr-scene-btn wl-tap" @tap="onPano">查看全景</view>
            <view v-if="kujialeUrl" class="vr-scene-btn wl-tap" @tap="onKujiale">进入酷家乐 3D</view>
            <view class="vr-scene-btn vr-scene-btn--ghost wl-tap" @tap="goBack">返回 VR 演示厅</view>
          </view>
        </view>
      </view>
    </view>
  </s-layout>
</template>

<script setup>
  /**
   * VR 独立场景加载页（参考截图 S07）
   *
   * 形态：顶部导航栏（返回箭头 + 居中标题）+ 全屏场景底图（有图用图、无图用占位）
   *      + 底部「努力加载中 ...」文案与进度条；加载完成后场景信息与操作浮在场景图上。
   *
   * 接口：GET /no-auth/vr/scene/{id}（免登录，仅返回已上架场景）
   * 入口：VR 演示厅空间场景模式下点主画布
   */
  import { computed, reactive } from 'vue';
  import { onLoad } from '@dcloudio/uni-app';
  import sheep from '@/sheep';

  /** 加载态最短展示时长（ms）：避免一闪而过看不到「努力加载中 ...」 */
  const MIN_LOAD_MS = 1200;
  /** 背景图加载最长等待（ms）：VR 场景图可能很大（几 MB 到几十 MB），
      加载态要一直显示到场景就绪；图片 404 / 报错走 @error 分支立即结束，
      只有「请求一直没回来」才会走到这个上限。 */
  const IMAGE_LOAD_TIMEOUT = 30000;

  const state = reactive({
    loading: true,
    error: '',
    id: null,
    scene: {},
  });

  /** 背景图就绪信号：每次加载重新 arm，避免复用到上一次已 resolve 的 promise */
  let bgReadyPromise = Promise.resolve();
  let markBgReady = null;

  /** 场景底图：优先主图，其次封面（参考 S07 是整屏场景图） */
  const sceneImage = computed(() => {
    const s = state.scene || {};
    return s.imageUrlFull || s.imageUrl || s.coverFullUrl || s.cover || '';
  });

  /** 全景图地址 */
  const panoUrl = computed(() => {
    const s = state.scene || {};
    return s.panoFullUrl || s.panoUrl || '';
  });

  const kujialeUrl = computed(() => {
    const s = state.scene || {};
    const u = String(s.kujialeUrl || '').trim();
    return /^https?:\/\//i.test(u) ? u : '';
  });

  /** 标题：场景名优先，参考图为「序号（风格）」形态 */
  const sceneTitle = computed(() => {
    const s = state.scene || {};
    if (s.title) return s.title;
    const style = (s.styleTagList && s.styleTagList[0]) || '';
    return style ? `VR场景（${style}）` : 'VR场景';
  });

  /** 标签行：风格 / 面积 / 配色 */
  const tagText = computed(() => {
    const s = state.scene || {};
    const parts = [];
    if (s.styleTagList && s.styleTagList.length) parts.push(s.styleTagList.join(' '));
    if (s.areaTagList && s.areaTagList.length) parts.push(s.areaTagList.join(' '));
    if (s.colorTagList && s.colorTagList.length) parts.push(s.colorTagList.join(' '));
    return parts.join(' · ');
  });

  function sleep(ms) {
    return new Promise((resolve) => setTimeout(resolve, ms));
  }

  function armBgReady() {
    bgReadyPromise = new Promise((resolve) => {
      markBgReady = resolve;
    });
  }

  function onBgLoad() {
    if (markBgReady) markBgReady();
  }

  function onBgError() {
    // 场景图加载失败：落到占位图，不卡在加载态
    if (markBgReady) markBgReady();
  }

  async function loadScene() {
    if (!state.id) return;
    state.loading = true;
    state.error = '';
    armBgReady();
    try {
      const res = await sheep.$api.vr.scene(state.id);
      const { ok, data } = sheep.$helper.unwrap(res);
      if (!ok || !data) {
        state.error = '场景不存在或已下架';
        state.loading = false;
        return;
      }
      state.scene = data;
    } catch (e) {
      state.error = '场景加载失败，请稍后重试';
      state.loading = false;
      return;
    }
    // 没有场景图时直接视为就绪（用占位底图）
    if (!sceneImage.value && markBgReady) markBgReady();
    // 等背景图就绪（最多 IMAGE_LOAD_TIMEOUT），并保证加载态至少展示一次
    await Promise.race([bgReadyPromise, sleep(IMAGE_LOAD_TIMEOUT)]);
    await sleep(MIN_LOAD_MS);
    state.loading = false;
  }

  function onPano() {
    if (!panoUrl.value) {
      sheep.$helper.toast('当前场景暂无全景图');
      return;
    }
    uni.previewImage({
      urls: [panoUrl.value],
      current: panoUrl.value,
      fail: () => sheep.$helper.toast('打开全景失败'),
    });
  }

  function onKujiale() {
    if (!kujialeUrl.value) {
      sheep.$helper.toast('当前场景暂未配置酷家乐3D链接');
      return;
    }
    sheep.$router.go(kujialeUrl.value);
  }

  function goBack() {
    sheep.$router.back();
  }

  onLoad((options) => {
    state.id = options && options.id ? options.id : null;
    if (!state.id) {
      state.loading = false;
      state.error = '缺少场景参数';
      return;
    }
    loadScene();
  });
</script>

<style lang="scss" scoped>
  /* 填满 s-layout 的内容区（.page-body 已是 position:relative），
     不用 100vh，避免加上导航栏后整页多出一屏高度、底部内容被推到折叠线以下 */
  .vr-scene-page {
    position: absolute;
    left: 0;
    top: 0;
    right: 0;
    bottom: 0;
    background-color: #0e0e0e;
    overflow: hidden;
  }

  .vr-scene-bg {
    position: absolute;
    left: 0;
    top: 0;
    width: 100%;
    height: 100%;
  }

  /* 无场景图时的占位底图 */
  .vr-scene-placeholder {
    position: absolute;
    left: 0;
    top: 0;
    width: 100%;
    height: 100%;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    background: linear-gradient(160deg, #1b1b1b 0%, #2a2a2a 60%, #131313 100%);
  }

  .vr-scene-placeholder-icon {
    font-size: 96rpx;
    line-height: 120rpx;
    color: rgba(255, 255, 255, 0.22);
  }

  .vr-scene-placeholder-text {
    margin-top: 16rpx;
    font-size: 26rpx;
    color: rgba(255, 255, 255, 0.45);
  }

  /* 底部渐变遮罩：只压底部，场景图主体保持原亮度（参考 S07） */
  .vr-scene-mask {
    position: absolute;
    left: 0;
    bottom: 0;
    width: 100%;
    height: 46%;
    background: linear-gradient(180deg, rgba(0, 0, 0, 0) 0%, rgba(0, 0, 0, 0.45) 60%, rgba(0, 0, 0, 0.65) 100%);
  }

  /* 参考 S07：加载文案在底部约 22% 处，水平居中，下方一条进度条 */
  .vr-scene-loading {
    position: absolute;
    left: 0;
    right: 0;
    bottom: 22%;
    z-index: 3;
    display: flex;
    flex-direction: column;
    align-items: center;
  }

  .vr-scene-loading-text {
    color: #ffffff;
    font-size: 32rpx;
    line-height: 44rpx;
    letter-spacing: 2rpx;
    text-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.45);
  }

  .vr-scene-progress {
    margin-top: 28rpx;
    width: 420rpx;
    height: 6rpx;
    border-radius: 3rpx;
    background-color: rgba(255, 255, 255, 0.25);
    overflow: hidden;
  }

  .vr-scene-progress-bar {
    width: 40%;
    height: 100%;
    border-radius: 3rpx;
    background-color: #0e0e0e;
    animation: vr-scene-progress 1.2s linear infinite;
  }

  @keyframes vr-scene-progress {
    0% {
      transform: translateX(-100%);
    }
    100% {
      transform: translateX(250%);
    }
  }

  .vr-scene-error {
    position: absolute;
    left: 0;
    top: 0;
    right: 0;
    bottom: 0;
    z-index: 4;
    background-color: #ffffff;
    padding-top: 200rpx;
  }

  /* 已加载：底部信息面板浮在场景图上 */
  .vr-scene-body {
    position: absolute;
    left: 0;
    right: 0;
    bottom: 0;
    z-index: 2;
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: 0 40rpx 120rpx;
  }

  .vr-scene-panel {
    width: 100%;
    display: flex;
    flex-direction: column;
    align-items: center;
  }

  .vr-scene-name {
    color: #ffffff;
    font-size: 32rpx;
    font-weight: 600;
    text-align: center;
    text-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.5);
  }

  .vr-scene-tags {
    margin-top: 12rpx;
  }

  .vr-scene-tag {
    color: rgba(255, 255, 255, 0.75);
    font-size: 24rpx;
  }

  .vr-scene-actions {
    margin-top: 32rpx;
    display: flex;
    flex-direction: column;
    align-items: center;
  }

  .vr-scene-btn {
    margin-top: 20rpx;
    padding: 0 48rpx;
    height: 76rpx;
    line-height: 76rpx;
    border-radius: 999rpx;
    font-size: 28rpx;
    color: #ffffff;
    background: rgba(0, 0, 0, 0.55);
    border: 1rpx solid rgba(255, 255, 255, 0.6);
  }

  .vr-scene-btn--ghost {
    background: transparent;
  }
</style>
