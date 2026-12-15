<template>
  <s-layout
    title="VR演示厅"
    navbar="normal"
    :showHeaderButton="false"
    :bgStyle="{ color: '#0E0E0E' }"
    tabbar=""
  >
    <view class="vr-page">
      <!-- 加载态 -->
      <view v-if="state.loading" class="vr-loading">
        <image
          v-if="state.currentScene && (state.currentScene.coverFullUrl || state.currentScene.imageUrlFull)"
          class="vr-loading-bg"
          :src="state.currentScene.coverFullUrl || state.currentScene.imageUrlFull"
          mode="aspectFill"
        />
        <view class="vr-loading-mask"></view>
        <view class="vr-loading-text">努力加载中...</view>
      </view>

      <!-- 错误态 -->
      <view v-else-if="state.error" class="vr-error">
        <s-empty
          icon="/static/internet-empty.png"
          :text="state.error"
          showAction
          actionText="重新加载"
          @clickAction="reloadAll"
        />
      </view>

      <block v-else>
        <!-- 主画布 -->
        <view class="vr-canvas">
          <image
            v-if="mainImage"
            class="vr-canvas-img"
            :src="mainImage"
            mode="aspectFill"
            @tap="onCanvasTap"
          />
          <view v-else class="vr-canvas-empty" @tap="onEmptyTap">
            <view class="vr-empty-badge">{{ kujialeUrl ? '3D' : 'VR' }}</view>
            <view class="vr-empty-title">
              {{ kujialeUrl ? '酷家乐3D全景' : (state.mode === 1 ? '花色选样' : '空间场景') }}
            </view>
            <view class="vr-empty-desc">
              {{ kujialeUrl ? '点击进入酷家乐3D漫游' : '场景素材整理中，敬请期待' }}
            </view>
          </view>
        </view>

        <!-- 当前选中材质 / 户型标签（左上角） -->
        <view class="vr-current" v-if="currentLabel">
          <view class="vr-current-thumb">
            <image
              v-if="currentThumb"
              class="vr-current-img"
              :src="currentThumb"
              mode="aspectFill"
            />
          </view>
          <view class="vr-current-tag">{{ currentLabel }}</view>
        </view>

        <!-- 左侧竖排：花色模式为材质分组缩略图，空间模式为户型缩略图 -->
        <view class="vr-left">
          <template v-if="state.mode === 1">
            <view
              v-for="it in state.materials"
              :key="it.id"
              class="vr-thumb wl-tap"
              :class="{ active: state.materialId === it.id }"
              @tap="onMaterialTap(it)"
            >
              <image
                v-if="it.thumbFull || it.thumb"
                class="vr-thumb-img"
                :src="it.thumbFull || it.thumb"
                mode="aspectFill"
              />
              <view v-else class="vr-thumb-text">{{ (it.name || '材').slice(0, 1) }}</view>
              <view class="vr-thumb-badge">{{ it.groupName || (it.groupId === 2 ? '哑光' : '高光') }}</view>
            </view>
          </template>
          <template v-else>
            <view
              v-for="it in state.spaces"
              :key="it.id"
              class="vr-space wl-tap"
              :class="{ active: state.spaceId === it.id }"
              @tap="onSpaceTap(it)"
            >
              <image
                v-if="it.thumbFull || it.thumb"
                class="vr-space-img"
                :src="it.thumbFull || it.thumb"
                mode="aspectFill"
              />
              <view v-else class="vr-space-thumb-text">{{ (it.name || '空').slice(0, 1) }}</view>
              <view class="vr-space-name">{{ it.area || it.name }}</view>
            </view>
          </template>
        </view>

        <!-- 左下角计数 + 左右翻页 -->
        <view class="vr-counter">
          <view class="vr-arrow wl-tap" @tap="prevScene">‹</view>
          <view class="vr-counter-text">{{ state.currentIndex + 1 }}/{{ state.scenes.length || 0 }}</view>
          <view class="vr-arrow wl-tap" @tap="nextScene">›</view>
        </view>

        <!-- 底部筛选：一级维度 + 二级取值 -->
        <view class="vr-bottom">
          <scroll-view class="vr-dim-row" scroll-x :show-scrollbar="false">
            <view
              v-for="(dim, idx) in state.filters"
              :key="dim.code"
              class="vr-dim"
              :class="{ active: state.activeDim === idx }"
              @tap="state.activeDim = idx"
            >
              {{ dim.name }}
            </view>
          </scroll-view>
          <scroll-view
            v-if="activeDimOptions.length"
            class="vr-option-row"
            scroll-x
            :show-scrollbar="false"
          >
            <view
              class="vr-option"
              :class="{ active: !state.activeOption }"
              @tap="onOptionTap(null)"
            >
              全部
            </view>
            <view
              v-for="opt in activeDimOptions"
              :key="opt.value"
              class="vr-option"
              :class="{ active: state.activeOption === opt.value }"
              @tap="onOptionTap(opt)"
            >
              {{ opt.label || opt.value }}
            </view>
          </scroll-view>
        </view>

        <!-- 右侧竖排按钮 -->
        <view class="vr-right">
          <view class="vr-right-btn wl-tap" @tap="toggleMode">
            <text class="vr-right-text">{{ state.mode === 1 ? '空间场景' : '花色选样' }}</text>
          </view>
          <view class="vr-right-btn wl-tap" :class="{ active: !!kujialeUrl }" @tap="onKujiale">
            <text class="vr-right-text">酷家乐</text>
          </view>
          <view class="vr-right-btn wl-tap" :class="{ active: canPano }" @tap="onPano">
            <text class="vr-right-text">VR全景</text>
          </view>
          <view class="vr-right-btn vr-back wl-tap" @tap="goHome">
            <text class="vr-right-text">返回首页</text>
          </view>
        </view>

        <!-- 右下角辅助工具：调色盘（配色）+ 背景音乐开关 -->
        <view class="vr-tools">
          <view class="vr-tool-btn wl-tap" :class="{ active: state.paletteOpen }" @tap="togglePalette">
            <text class="vr-tool-icon" :class="state.paletteColor ? 'cicon-palette' : 'cicon-palette-o'"></text>
          </view>
          <view class="vr-tool-btn wl-tap" :class="{ active: state.bgmPlaying }" @tap="toggleBgm">
            <text class="vr-tool-icon" :class="state.bgmPlaying ? 'cicon-music' : 'cicon-music-off'"></text>
          </view>
        </view>

        <!-- 调色盘面板 -->
        <view v-if="state.paletteOpen" class="vr-palette">
          <view class="vr-palette-title">调色盘</view>
          <view class="vr-palette-list">
            <view
              v-for="(c, idx) in state.palette"
              :key="idx"
              class="vr-palette-item wl-tap"
              :class="{ active: state.paletteColor === (c.color || '') }"
              @tap="onPickPalette(c)"
            >
              <view
                class="vr-palette-swatch"
                :style="{ background: c.color || 'transparent', border: c.color ? 'none' : '1rpx dashed #ffffff' }"
              ></view>
              <text class="vr-palette-name">{{ c.name || '原色' }}</text>
            </view>
          </view>
        </view>

        <!-- 选中色板后的整体色调叠加 -->
        <view
          v-if="state.paletteColor"
          class="vr-tint"
          :style="{ background: state.paletteColor }"
        ></view>
      </block>
    </view>
  </s-layout>
</template>

<script setup>
  /**
   * VR 演示厅（S2 任务 2.6 / S5 任务 5.11）
   *
   * 技术方案：docs/11 D1 决策 —— 首期落「图片切换」方案（预渲染合成图），不引入 3D 引擎。
   *
   * 两类模式：
   *   - 模式 A 花色模式（mode=1）：左侧材质色卡缩略图，主画布展示当前材质/场景图，底部维度筛选 + 材质名称色卡行
   *   - 模式 B 空间场景（mode=2）：左侧户型缩略图，主画布展示场景效果图，底部风格/面积筛选
   *
   * 接口（免登录）：
   *   - GET  /no-auth/vr/filter?mode=
   *   - GET  /no-auth/vr/material/list
   *   - GET  /no-auth/vr/space/list
   *   - POST /no-auth/vr/scene/page
   *
   * 按 R8：不实现「Ai 设计」入口；右侧保留 模式切换 / VR全景 / 返回首页。
   */
  import { computed, reactive } from 'vue';
  import { onLoad, onShow, onHide, onUnload } from '@dcloudio/uni-app';
  import sheep from '@/sheep';

  uni.hideTabBar({ fail: () => {} });

  const state = reactive({
    loading: true,
    error: '',
    mode: 1,
    filters: [],
    activeDim: 0,
    activeOption: '',
    materials: [],
    spaces: [],
    scenes: [],
    currentIndex: 0,
    materialId: null,
    spaceId: null,
    // 右下角工具：调色盘 + 背景音乐（配置来自 sys_config.mall.vr）
    palette: [],
    paletteOpen: false,
    paletteColor: '',
    bgmUrl: '',
    bgmName: '',
    bgmPlaying: false,
    bgmReady: false,
  });

  let bgmCtx = null;

  // 维度编码 -> 场景查询参数
  const dimParamMap = {
    pattern: 'materialId',
    style: 'style',
    color: 'color',
    door: 'door',
    soft: 'soft',
    position: 'position',
    area: 'areaRange',
  };

  const activeDim = computed(() => state.filters[state.activeDim] || null);
  const activeDimOptions = computed(() =>
    activeDim.value && Array.isArray(activeDim.value.options) ? activeDim.value.options : [],
  );

  const currentScene = computed(() => state.scenes[state.currentIndex] || null);

  // 主画布：优先当前场景合成图；无场景时花色模式回退到选中材质的纹理图
  const mainImage = computed(() => {
    const s = currentScene.value;
    if (s && (s.imageUrlFull || s.imageUrl)) return s.imageUrlFull || s.imageUrl;
    if (state.mode === 1) {
      const m = state.materials.find((it) => it.id === state.materialId);
      if (m && (m.textureFull || m.textureUrl)) return m.textureFull || m.textureUrl;
    }
    return '';
  });

  const canPano = computed(() => {
    const s = currentScene.value;
    return !!(s && (s.panoFullUrl || s.panoUrl));
  });

  // 当前场景的酷家乐 3D/全景链接（仅接受 http(s)，避免非法协议）
  const kujialeUrl = computed(() => {
    const s = currentScene.value;
    if (!s) return '';
    const u = String(s.kujialeUrl || '').trim();
    return /^https?:\/\//i.test(u) ? u : '';
  });

  const currentLabel = computed(() => {
    if (state.mode === 1) {
      const m = state.materials.find((it) => it.id === state.materialId);
      if (m) return m.name || m.code || '材质';
      const s = currentScene.value;
      return s && s.materialName ? s.materialName : '';
    }
    const sp = state.spaces.find((it) => it.id === state.spaceId);
    if (sp) return sp.name || sp.area || '空间';
    const s = currentScene.value;
    return s && s.spaceName ? s.spaceName : '';
  });

  const currentThumb = computed(() => {
    if (state.mode === 1) {
      const m = state.materials.find((it) => it.id === state.materialId);
      if (m) return m.thumbFull || m.thumb || m.textureFull || '';
    } else {
      const sp = state.spaces.find((it) => it.id === state.spaceId);
      if (sp) return sp.thumbFull || sp.thumb || '';
    }
    return '';
  });

  function buildQuery() {
    const q = { mode: state.mode };
    if (state.mode === 1 && state.materialId) q.materialId = state.materialId;
    if (state.mode === 2 && state.spaceId) q.spaceId = state.spaceId;
    const dim = activeDim.value;
    if (dim && state.activeOption) {
      const key = dimParamMap[dim.code];
      if (key && key !== 'materialId') q[key] = state.activeOption;
    }
    return q;
  }

  async function loadFilters() {
    try {
      const res = await sheep.$api.vr.filter(state.mode);
      const { ok, data } = sheep.$helper.unwrap(res);
      state.filters = ok && Array.isArray(data) ? data : [];
      state.activeDim = 0;
      state.activeOption = '';
    } catch (e) {
      // 维度加载失败不阻塞画布
      state.filters = [];
    }
  }

  async function loadMaterials() {
    try {
      const res = await sheep.$api.vr.materialList();
      const { ok, data } = sheep.$helper.unwrap(res);
      state.materials = ok && Array.isArray(data) ? data : [];
    } catch (e) {
      state.materials = [];
    }
  }

  async function loadSpaces() {
    try {
      const res = await sheep.$api.vr.spaceList();
      const { ok, data } = sheep.$helper.unwrap(res);
      state.spaces = ok && Array.isArray(data) ? data : [];
    } catch (e) {
      state.spaces = [];
    }
  }

  async function loadScenes() {
    try {
      const res = await sheep.$api.vr.scenePage(buildQuery(), { page: 0, size: 50 });
      const { content } = res || {};
      state.scenes = Array.isArray(content) ? content : [];
      state.currentIndex = 0;
    } catch (e) {
      state.scenes = [];
    }
  }

  async function reloadAll() {
    state.loading = true;
    state.error = '';
    try {
      await Promise.all([loadFilters(), loadMaterials(), loadSpaces()]);
      await loadScenes();
    } catch (e) {
      state.error = 'VR 数据加载失败，请稍后重试';
    } finally {
      state.loading = false;
    }
  }

  async function switchMode(mode) {
    state.mode = mode;
    state.materialId = null;
    state.spaceId = null;
    state.activeDim = 0;
    state.activeOption = '';
    await loadFilters();
    await loadScenes();
  }

  function toggleMode() {
    if (state.loading) return;
    switchMode(state.mode === 1 ? 2 : 1);
  }

  async function onMaterialTap(it) {
    state.materialId = state.materialId === it.id ? null : it.id;
    await loadScenes();
  }

  async function onSpaceTap(it) {
    state.spaceId = state.spaceId === it.id ? null : it.id;
    await loadScenes();
  }

  async function onOptionTap(opt) {
    state.activeOption = opt ? opt.value : '';
    await loadScenes();
  }

  function prevScene() {
    if (!state.scenes.length) return;
    state.currentIndex = (state.currentIndex - 1 + state.scenes.length) % state.scenes.length;
  }

  function nextScene() {
    if (!state.scenes.length) return;
    state.currentIndex = (state.currentIndex + 1) % state.scenes.length;
  }

  function onCanvasTap() {
    // 点击画布切换到下一张（与参考图沉浸浏览一致）
    if (state.scenes.length > 1) nextScene();
  }

  function onPano() {
    const s = currentScene.value;
    const url = s && (s.panoFullUrl || s.panoUrl);
    if (!url) {
      sheep.$helper.toast('当前场景暂无全景图');
      return;
    }
    uni.previewImage({ urls: [url], current: url, fail: () => sheep.$helper.toast('打开全景失败') });
  }

  /**
   * 打开当前场景的酷家乐 3D/全景链接。
   * 小程序内由 sheep.$router 跳转 /pages/public/webview（微信内嵌网页需在公众平台
   * 把 yun.kujiale.com 配置为业务域名），H5 直接跳转到外部链接。
   */
  function onKujiale() {
    const url = kujialeUrl.value;
    if (!url) {
      sheep.$helper.toast('当前场景暂未配置酷家乐3D链接');
      return;
    }
    if (bgmCtx && state.bgmPlaying) {
      bgmCtx.pause();
    }
    sheep.$router.go(url);
  }

  function goHome() {
    sheep.$router.go('/pages/index/index');
  }

  // 空画布点击：仅当配置了酷家乐链接时可进入 3D，否则不响应
  function onEmptyTap() {
    if (kujialeUrl.value) {
      onKujiale();
    }
  }

  /**
   * 读取 VR 工具配置（sys_config.mall.vr）：背景音乐 + 调色盘色板。
   * 配置缺失/非法时降级为空，不影响主流程。
   */
  async function loadVrConfig() {
    try {
      const res = await sheep.$api.data.getSysConfig({ configKey: 'mall.vr' });
      const { ok, data } = sheep.$helper.unwrap(res);
      if (!ok || !data) return;
      const cfg = typeof data === 'string' ? JSON.parse(data) : data;
      if (!cfg || typeof cfg !== 'object') return;
      state.bgmUrl = cfg.bgmUrl || '';
      state.bgmName = cfg.bgmName || '';
      state.palette = Array.isArray(cfg.palette) ? cfg.palette : [];
    } catch (e) {
      // 配置缺失/坏 JSON 降级
      state.palette = [];
    }
  }

  function togglePalette() {
    if (!state.palette.length) {
      sheep.$helper.toast('暂未配置配色色板');
      return;
    }
    state.paletteOpen = !state.paletteOpen;
  }

  function onPickPalette(c) {
    const color = c && c.color ? c.color : '';
    state.paletteColor = state.paletteColor === color ? '' : color;
    if (!state.paletteColor) {
      sheep.$helper.toast('已恢复原色');
    } else {
      sheep.$helper.toast(`已切换配色：${c.name || '自定义'}`);
    }
  }

  function ensureBgmContext() {
    if (bgmCtx) return bgmCtx;
    if (typeof uni.createInnerAudioContext !== 'function') return null;
    bgmCtx = uni.createInnerAudioContext();
    bgmCtx.src = state.bgmUrl;
    bgmCtx.loop = true;
    bgmCtx.onPlay(() => {
      state.bgmPlaying = true;
    });
    bgmCtx.onPause(() => {
      state.bgmPlaying = false;
    });
    bgmCtx.onStop(() => {
      state.bgmPlaying = false;
    });
    bgmCtx.onEnded(() => {
      state.bgmPlaying = false;
    });
    bgmCtx.onError(() => {
      state.bgmPlaying = false;
      sheep.$helper.toast('背景音乐播放失败，请检查音乐地址');
    });
    return bgmCtx;
  }

  function toggleBgm() {
    if (!state.bgmUrl) {
      sheep.$helper.toast('暂未配置背景音乐');
      return;
    }
    const ctx = ensureBgmContext();
    if (!ctx) {
      sheep.$helper.toast('当前环境不支持背景音乐播放');
      return;
    }
    if (state.bgmPlaying) {
      ctx.pause();
    } else {
      ctx.play();
    }
  }

  onLoad(() => {
    reloadAll();
    loadVrConfig();
  });

  onShow(() => {
    uni.hideTabBar({ fail: () => {} });
  });

  onHide(() => {
    if (bgmCtx && state.bgmPlaying) {
      bgmCtx.pause();
    }
  });

  onUnload(() => {
    if (bgmCtx) {
      bgmCtx.destroy();
      bgmCtx = null;
    }
  });
</script>

<style lang="scss" scoped>
  .vr-page {
    position: relative;
    width: 100vw;
    height: calc(100vh - 50px);
    background-color: #0e0e0e;
    overflow: hidden;
  }

  /* 加载态 */
  .vr-loading {
    position: relative;
    width: 100%;
    height: 100%;
  }

  .vr-loading-bg {
    width: 100%;
    height: 100%;
  }

  .vr-loading-mask {
    position: absolute;
    inset: 0;
    background: rgba(0, 0, 0, 0.45);
  }

  .vr-loading-text {
    position: absolute;
    left: 0;
    right: 0;
    bottom: 160rpx;
    text-align: center;
    color: #ffffff;
    font-size: 28rpx;
    letter-spacing: 2rpx;
  }

  .vr-error {
    padding-top: 200rpx;
    background-color: #ffffff;
    min-height: 100%;
  }

  /* 主画布 */
  .vr-canvas {
    position: absolute;
    inset: 0;
  }

  .vr-canvas-img {
    width: 100%;
    height: 100%;
    display: block;
  }

  .vr-canvas-empty {
    width: 100%;
    height: 100%;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    color: #ffffff;
  }

  .vr-empty-badge {
    width: 160rpx;
    height: 160rpx;
    line-height: 160rpx;
    margin-bottom: 32rpx;
    border-radius: 50%;
    border: 2rpx solid rgba(255, 255, 255, 0.35);
    font-size: 64rpx;
    font-weight: 600;
    text-align: center;
    letter-spacing: 2rpx;
  }

  .vr-empty-title {
    font-size: 36rpx;
    font-weight: 600;
  }

  .vr-empty-desc {
    margin-top: 16rpx;
    font-size: 26rpx;
    color: rgba(255, 255, 255, 0.55);
  }

  /* 左上角当前选中 */
  .vr-current {
    position: absolute;
    left: 24rpx;
    top: 24rpx;
    z-index: 20;
    display: flex;
    flex-direction: column;
    align-items: center;
  }

  .vr-current-thumb {
    width: 120rpx;
    height: 120rpx;
    border-radius: 16rpx;
    overflow: hidden;
    border: 2rpx solid rgba(255, 255, 255, 0.7);
    background: rgba(0, 0, 0, 0.35);
  }

  .vr-current-img {
    width: 100%;
    height: 100%;
  }

  .vr-current-tag {
    margin-top: 10rpx;
    padding: 0 16rpx;
    height: 40rpx;
    line-height: 40rpx;
    border-radius: 20rpx;
    background: rgba(0, 0, 0, 0.5);
    color: #ffffff;
    font-size: 22rpx;
  }

  /* 左侧竖排 */
  .vr-left {
    position: absolute;
    left: 24rpx;
    top: 200rpx;
    bottom: 280rpx;
    z-index: 20;
    width: 132rpx;
    display: flex;
    flex-direction: column;
    overflow-y: auto;
  }

  .vr-thumb {
    position: relative;
    width: 120rpx;
    height: 120rpx;
    border-radius: 16rpx;
    overflow: hidden;
    margin-bottom: 18rpx;
    border: 2rpx solid rgba(255, 255, 255, 0.35);
    background: rgba(0, 0, 0, 0.35);
    flex-shrink: 0;

    &.active {
      border-color: #ffffff;
      box-shadow: 0 0 0 2rpx rgba(255, 255, 255, 0.6);
    }
  }

  .vr-thumb-img {
    width: 100%;
    height: 100%;
  }

  .vr-thumb-text {
    width: 100%;
    height: 100%;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #ffffff;
    font-size: 40rpx;
    font-weight: 600;
  }

  .vr-thumb-badge {
    position: absolute;
    left: 0;
    bottom: 0;
    right: 0;
    height: 34rpx;
    line-height: 34rpx;
    text-align: center;
    font-size: 18rpx;
    color: #ffffff;
    background: rgba(0, 0, 0, 0.5);
  }

  .vr-space {
    width: 120rpx;
    margin-bottom: 18rpx;
    display: flex;
    flex-direction: column;
    align-items: center;
    flex-shrink: 0;
    padding: 8rpx;
    border-radius: 16rpx;
    background: rgba(0, 0, 0, 0.35);
    border: 2rpx solid transparent;

    &.active {
      border-color: #ffffff;
      background: rgba(255, 255, 255, 0.16);
    }
  }

  .vr-space-img {
    width: 104rpx;
    height: 104rpx;
    border-radius: 12rpx;
  }

  .vr-space-thumb-text {
    width: 104rpx;
    height: 104rpx;
    line-height: 104rpx;
    text-align: center;
    border-radius: 12rpx;
    background: rgba(255, 255, 255, 0.14);
    color: #ffffff;
    font-size: 36rpx;
    font-weight: 600;
  }

  .vr-space-name {
    margin-top: 8rpx;
    font-size: 20rpx;
    color: #ffffff;
    text-align: center;
  }

  /* 左下角计数 */
  .vr-counter {
    position: absolute;
    left: 24rpx;
    bottom: 190rpx;
    z-index: 20;
    display: flex;
    align-items: center;
  }

  .vr-arrow {
    width: 56rpx;
    height: 56rpx;
    line-height: 52rpx;
    text-align: center;
    border-radius: 50%;
    background: rgba(0, 0, 0, 0.5);
    border: 1rpx solid rgba(255, 255, 255, 0.45);
    color: #ffffff;
    font-size: 40rpx;
  }

  .vr-counter-text {
    min-width: 96rpx;
    text-align: center;
    font-size: 32rpx;
    color: #ffffff;
    font-weight: 500;
  }

  /* 底部筛选 */
  .vr-bottom {
    position: absolute;
    left: 0;
    right: 0;
    bottom: 0;
    z-index: 20;
    padding: 16rpx 24rpx 28rpx;
    background: linear-gradient(180deg, rgba(0, 0, 0, 0), rgba(0, 0, 0, 0.72));
  }

  .vr-dim-row,
  .vr-option-row {
    white-space: nowrap;
    width: 100%;
  }

  .vr-option-row {
    margin-top: 14rpx;
  }

  .vr-dim {
    display: inline-block;
    padding: 0 22rpx;
    height: 56rpx;
    line-height: 56rpx;
    margin-right: 14rpx;
    border-radius: 28rpx;
    font-size: 24rpx;
    color: rgba(255, 255, 255, 0.85);
    background: rgba(255, 255, 255, 0.12);

    &.active {
      background: #f2c97d;
      color: #1a1a1a;
      font-weight: 600;
    }
  }

  .vr-option {
    display: inline-block;
    padding: 0 20rpx;
    height: 48rpx;
    line-height: 48rpx;
    margin-right: 12rpx;
    border-radius: 24rpx;
    font-size: 22rpx;
    color: #ffffff;
    background: rgba(0, 0, 0, 0.45);
    border: 1rpx solid rgba(255, 255, 255, 0.25);

    &.active {
      background: #ffffff;
      color: #1a1a1a;
      border-color: #ffffff;
      font-weight: 600;
    }
  }

  /* 右侧竖排按钮 */
  .vr-right {
    position: absolute;
    right: 20rpx;
    bottom: 190rpx;
    z-index: 20;
    display: flex;
    flex-direction: column;
    align-items: center;
  }

  .vr-right-btn {
    width: 116rpx;
    height: 116rpx;
    border-radius: 50%;
    margin-bottom: 20rpx;
    background: rgba(0, 0, 0, 0.55);
    border: 1rpx solid rgba(255, 255, 255, 0.35);
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 10rpx;
    box-sizing: border-box;

    &.active {
      background: rgba(255, 255, 255, 0.92);
      border-color: #ffffff;

      .vr-right-text {
        color: #1a1a1a;
      }
    }
  }

  .vr-right-text {
    font-size: 22rpx;
    line-height: 28rpx;
    color: #ffffff;
    text-align: center;
  }

  .vr-back {
    background: #f5a623;
    border-color: #f5a623;

    .vr-right-text {
      color: #ffffff;
      font-weight: 600;
    }
  }

  /* 右下角辅助工具：调色盘 + 背景音乐 */
  .vr-tools {
    position: absolute;
    right: 24rpx;
    bottom: 40rpx;
    z-index: 22;
    display: flex;
    flex-direction: column;
    align-items: center;
  }

  .vr-tool-btn {
    width: 76rpx;
    height: 76rpx;
    border-radius: 50%;
    margin-top: 16rpx;
    background: rgba(0, 0, 0, 0.55);
    border: 1rpx solid rgba(255, 255, 255, 0.35);
    display: flex;
    align-items: center;
    justify-content: center;

    &.active {
      background: rgba(255, 255, 255, 0.92);
      border-color: #ffffff;

      .vr-tool-icon {
        color: #1a1a1a;
      }
    }
  }

  .vr-tool-icon {
    font-size: 38rpx;
    color: #ffffff;
    line-height: 38rpx;
  }

  .vr-palette {
    position: absolute;
    right: 116rpx;
    bottom: 40rpx;
    z-index: 22;
    width: 360rpx;
    padding: 20rpx 22rpx;
    border-radius: 20rpx;
    background: rgba(0, 0, 0, 0.78);
  }

  .vr-palette-title {
    font-size: 24rpx;
    color: #ffffff;
    margin-bottom: 16rpx;
  }

  .vr-palette-list {
    display: flex;
    flex-wrap: wrap;
  }

  .vr-palette-item {
    width: 33.33%;
    margin-bottom: 16rpx;
    display: flex;
    flex-direction: column;
    align-items: center;

    &.active .vr-palette-swatch {
      box-shadow: 0 0 0 3rpx #ffffff;
    }
  }

  .vr-palette-swatch {
    width: 56rpx;
    height: 56rpx;
    border-radius: 50%;
    margin-bottom: 8rpx;
  }

  .vr-palette-name {
    font-size: 20rpx;
    color: rgba(255, 255, 255, 0.85);
  }

  /* 选中色板后的整体色调叠加（不影响按钮点击） */
  .vr-tint {
    position: absolute;
    inset: 0;
    z-index: 15;
    opacity: 0.22;
    mix-blend-mode: multiply;
    pointer-events: none;
  }
</style>
