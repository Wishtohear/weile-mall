<template>
  <s-layout
    title="VR演示厅"
    navbar=""
    :showHeaderButton="false"
    :bgStyle="{ color: '#0E0E0E' }"
    tabbar=""
  >
    <view class="vr-page" :class="isLandscape ? 'is-landscape' : 'is-portrait'">
      <!-- D02：竖屏降级提示 + 横屏入口。
           H5 没有微信小程序的系统级 pageOrientation=landscape 能力，
           这里给出「尝试横屏」按钮（部分移动浏览器支持 Screen Orientation Lock），
           不支持时明确提示手动旋转，避免出现点了没反应的按钮。 -->
      <view v-if="!isLandscape" class="vr-rotate-hint">
        <text class="vr-rotate-text">横屏体验更佳</text>
        <view class="vr-rotate-btn wl-tap" @tap="tryLandscape">尝试横屏</view>
      </view>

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
        <!-- 主画布：参考 S02–S06 为整屏沉浸（黑底 contain，两侧留黑边放浮层） -->
        <view class="vr-canvas" @touchstart="onTouchStart" @touchend="onTouchEnd">
          <image
            v-if="mainImage"
            class="vr-canvas-img"
            :src="mainImage"
            mode="aspectFit"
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

        <!-- 模式切换：参考截图未体现入口，为保留原有双模式能力保留（见提交说明） -->
        <view class="vr-mode">
          <view class="vr-mode-item" :class="{ active: state.mode === 1 }" @tap="switchMode(1)">
            花色选样
          </view>
          <view class="vr-mode-item" :class="{ active: state.mode === 2 }" @tap="switchMode(2)">
            空间场景
          </view>
        </view>

        <!-- 参考 S04–S06：空间场景模式下画布左侧的红色手势点击提示 -->
        <view v-if="state.mode === 2" class="vr-gesture">
          <view class="vr-gesture-ring"></view>
          <view class="vr-gesture-dot"></view>
          <text class="vr-gesture-text">点击查看场景</text>
        </view>

        <!-- 左侧竖排：花色模式为材质缩略图，空间模式为户型缩略图 -->
        <view class="vr-left">
          <scroll-view v-if="!state.leftCollapsed" class="vr-left-scroll" scroll-y :show-scrollbar="false">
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
                <view class="vr-thumb-badge">{{ groupShortName(it) }}</view>
                <view class="vr-thumb-label">{{ it.groupName || '材质' }}</view>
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
                <view v-else class="vr-space-thumb-text"></view>
                <view class="vr-space-name">{{ it.area || it.name }}</view>
              </view>
            </template>
          </scroll-view>
          <view class="vr-left-toggle wl-tap" @tap="state.leftCollapsed = !state.leftCollapsed">
            {{ state.leftCollapsed ? '››' : '‹‹' }}
          </view>
        </view>

        <!-- 左下角计数 -->
        <view class="vr-counter">{{ state.currentIndex + 1 }}/{{ state.scenes.length || 0 }}</view>

        <!-- 底部筛选：一级维度 + 二级（花色模式为材质系列色卡，其余为取值） -->
        <view class="vr-bottom">
          <view v-if="!state.bottomCollapsed" class="vr-bottom-body">
            <!-- 花色模式：维度名行（参考 S03「花色 / 空间场景风格 / 风格 / …」） -->
            <scroll-view
              v-if="state.mode === 1"
              class="vr-dim-row"
              scroll-x
              :show-scrollbar="false"
            >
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

            <!-- 花色模式第二行：材质系列色卡（参考 S02/S03「慕影/片材/水漆纸…」） -->
            <scroll-view v-if="showSeriesRow" class="vr-series-row" scroll-x :show-scrollbar="false">
              <view
                v-for="s in seriesList"
                :key="s.name"
                class="vr-series wl-tap"
                :class="{ active: activeSeriesName === s.name }"
                @tap="onSeriesTap(s)"
              >
                <image v-if="s.thumb" class="vr-series-img" :src="s.thumb" mode="aspectFill" />
                <view v-else class="vr-series-text">{{ (s.name || '系').slice(0, 1) }}</view>
                <view class="vr-series-name">{{ s.name }}</view>
              </view>
            </scroll-view>

            <!-- 空间场景模式：每个维度一行取值（参考 S04/S05/S06「风格行 + 面积行」同屏） -->
            <template v-if="state.mode === 2">
              <scroll-view
                v-for="dim in state.filters"
                :key="dim.code"
                class="vr-option-row"
                scroll-x
                :show-scrollbar="false"
              >
                <view
                  class="vr-option"
                  :class="{ active: !state.dimOptions[dim.code] }"
                  @tap="onDimOptionTap(dim, null)"
                >
                  全部
                </view>
                <view
                  v-for="opt in dim.options"
                  :key="opt.value"
                  class="vr-option"
                  :class="{ active: state.dimOptions[dim.code] === opt.value }"
                  @tap="onDimOptionTap(dim, opt)"
                >
                  {{ opt.label || opt.value }}
                </view>
              </scroll-view>
            </template>

            <scroll-view
              v-else-if="activeDimOptions.length"
              class="vr-option-row"
              scroll-x
              :show-scrollbar="false"
            >
              <view class="vr-option" :class="{ active: !activeDimOptionValue }" @tap="onOptionTap(null)">
                全部
              </view>
              <view
                v-for="opt in activeDimOptions"
                :key="opt.value"
                class="vr-option"
                :class="{ active: activeDimOptionValue === opt.value }"
                @tap="onOptionTap(opt)"
              >
                {{ opt.label || opt.value }}
              </view>
            </scroll-view>
          </view>

          <view class="vr-bottom-toggle wl-tap" @tap="state.bottomCollapsed = !state.bottomCollapsed">
            {{ state.bottomCollapsed ? '∧' : '∨' }}
          </view>
        </view>

        <!-- 右侧竖排：参考 S02/S04 为「Ai设计 / VR全景 / 返回首页」，
             Ai设计按 R8 不做，替换为「设计上门」跳预约页（docs/18 §4.5 #3） -->
        <view class="vr-right">
          <!-- 参考 S03–S06 右侧竖排顶部的品牌角标（取应用配置里的商城名，不硬编码品牌） -->
          <view v-if="brandName" class="vr-brand">{{ brandName }}</view>
          <template v-if="!state.rightCollapsed">
            <view class="vr-right-text-btn wl-tap" @tap="goAppointment">设计上门</view>
            <view class="vr-right-text-btn active wl-tap" @tap="onPano">VR全景</view>
            <view v-if="kujialeUrl" class="vr-right-text-btn wl-tap" @tap="onKujiale">酷家乐</view>
          </template>
          <view class="vr-right-toggle wl-tap" @tap="state.rightCollapsed = !state.rightCollapsed">
            {{ state.rightCollapsed ? '«' : '»' }}
          </view>
          <view class="vr-back wl-tap" @tap="goHome">
            <text class="vr-back-text">返回</text>
            <text class="vr-back-text">首页</text>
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
        <view v-if="state.paletteColor" class="vr-tint" :style="{ background: state.paletteColor }"></view>
      </block>
    </view>
  </s-layout>
</template>

<script setup>
  /**
   * VR 演示厅（S2 任务 2.6 / S5 任务 5.11）
   *
   * 技术方案：docs/11 D1 决策 —— 首期落「图片切换」方案（预渲染合成图），不引入 3D 引擎。
   * 视觉依据：docs/17 S02–S07 截图 + docs/18 §4.5（横屏全屏沉浸、无导航栏、右侧按钮语义对齐）。
   *
   * 两类模式：
   *   - 模式 A 花色模式（mode=1）：左侧材质缩略图，底部维度名 + 材质系列色卡
   *   - 模式 B 空间场景（mode=2）：左侧户型缩略图，底部维度名 + 维度取值
   *
   * 接口（免登录）：
   *   - GET  /no-auth/vr/filter?mode=
   *   - GET  /no-auth/vr/material/list
   *   - GET  /no-auth/vr/space/list
   *   - POST /no-auth/vr/scene/page
   *
   * 按 R8：不实现「Ai 设计」入口，右侧改为「设计上门」跳预约页。
   */
  import { computed, reactive, ref } from 'vue';
  import { onLoad, onShow, onHide, onUnload, onResize } from '@dcloudio/uni-app';
  import sheep from '@/sheep';

  uni.hideTabBar({ fail: () => {} });

  const state = reactive({
    loading: true,
    error: '',
    mode: 1,
    filters: [],
    activeDim: 0,
    activeOption: '',
    // 各维度当前选中值（空间场景模式下风格/面积可同时生效，参考 S04/S05）
    dimOptions: {},
    materials: [],
    spaces: [],
    scenes: [],
    currentIndex: 0,
    materialId: null,
    spaceId: null,
    // 浮层收起态（参考 S02/S04 的 « » 收起与底部 ∨）
    leftCollapsed: false,
    rightCollapsed: false,
    bottomCollapsed: false,
    // 右下角工具：调色盘 + 背景音乐（配置来自 sys_config.mall.vr）
    palette: [],
    paletteOpen: false,
    paletteColor: '',
    bgmUrl: '',
    bgmName: '',
    bgmPlaying: false,
    bgmReady: false,
  });

  // 横屏（参考截图形态）/ 竖屏（设备未旋转时的兼容布局）双套尺寸
  const isLandscape = ref(false);

  let bgmCtx = null;
  let touchStartX = 0;

  // 维度编码 -> 场景查询参数
  // spaceStyle（空间场景风格）后端无独立字段，与 style 一样按 style_tags 模糊匹配（V36 说明）
  const dimParamMap = {
    pattern: 'materialId',
    spaceStyle: 'style',
    style: 'style',
    color: 'color',
    door: 'door',
    soft: 'soft',
    position: 'position',
    area: 'areaRange',
  };

  /**
   * 维度命名兜底（docs/18 §4.5 #5）：
   * 配置数据仍是 V15 预置名时按参考截图改名「配色彩 → 搭配色」；
   * 运营已自定义名称时不覆盖。
   */
  const dimNameAlias = [{ code: 'color', from: '配色彩', to: '搭配色' }];

  // 配置数据为空时的默认维度（参考 S02/S04）
  const defaultFilters = {
    1: [
      { code: 'pattern', name: '花色', options: [] },
      { code: 'spaceStyle', name: '空间场景风格', options: [] },
      { code: 'style', name: '风格', options: [] },
      { code: 'color', name: '搭配色', options: [] },
      { code: 'door', name: '挑门型', options: [] },
      { code: 'soft', name: '搭软装', options: [] },
      { code: 'position', name: '部位', options: [] },
    ],
    2: [
      { code: 'style', name: '风格', options: [] },
      { code: 'area', name: '面积', options: [] },
    ],
  };

  const activeDim = computed(() => state.filters[state.activeDim] || null);
  const activeDimOptions = computed(() =>
    activeDim.value && Array.isArray(activeDim.value.options) ? activeDim.value.options : [],
  );
  /** 当前维度已选中的取值（花色模式维度行 + 取值行） */
  const activeDimOptionValue = computed(() => {
    const dim = activeDim.value;
    if (!dim) return '';
    return state.dimOptions[dim.code] || '';
  });
  /** 品牌角标文案：取应用配置里的商城名，不硬编码品牌 */
  const brandName = computed(() => {
    const info = sheep.$store('app').info || {};
    return info.name || '';
  });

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

  // 当前场景的酷家乐 3D/全景链接（仅接受 http(s)，避免非法协议）
  const kujialeUrl = computed(() => {
    const s = currentScene.value;
    if (!s) return '';
    const u = String(s.kujialeUrl || '').trim();
    return /^https?:\/\//i.test(u) ? u : '';
  });

  /**
   * 材质系列（参考 S02 第二行「慕影/片材/水漆纸/釉砥纯色/意式半透/液态金」）。
   * 数据源复用 `cms_vr_material.name`（实体注释即为系列名），无新增后端字段。
   */
  const seriesList = computed(() => {
    const seen = new Map();
    state.materials.forEach((m) => {
      const name = String(m.name || '').trim();
      if (!name || seen.has(name)) return;
      seen.set(name, {
        name,
        thumb: m.thumbFull || m.thumb || '',
        materialId: m.id,
      });
    });
    return Array.from(seen.values());
  });

  // 花色模式下当前维度的第二行显示材质系列色卡，其余维度显示取值
  const showSeriesRow = computed(
    () =>
      state.mode === 1 &&
      activeDim.value &&
      activeDim.value.code === 'pattern' &&
      seriesList.value.length > 0,
  );

  const activeSeriesName = computed(() => {
    if (!showSeriesRow.value) return '';
    const m = state.materials.find((it) => it.id === state.materialId);
    return m ? String(m.name || '').trim() : '';
  });

  function groupShortName(it) {
    const name = String(it.groupName || '').trim();
    if (name) return name.replace(/类$/, '');
    return it.groupId === 2 ? '哑光' : '高光';
  }

  function syncOrientation() {
    try {
      const info = uni.getSystemInfoSync();
      isLandscape.value = info.windowWidth > info.windowHeight;
    } catch (e) {
      isLandscape.value = false;
    }
  }

  function normalizeFilters(list) {
    return list.map((dim) => {
      const alias = dimNameAlias.find((it) => it.code === dim.code && it.from === dim.name);
      return {
        ...dim,
        name: alias ? alias.to : dim.name,
        options: Array.isArray(dim.options) ? dim.options : [],
      };
    });
  }

  function buildQuery() {
    const q = { mode: state.mode };
    if (state.mode === 1 && state.materialId) q.materialId = state.materialId;
    if (state.mode === 2 && state.spaceId) q.spaceId = state.spaceId;
    // 各维度取值同时生效（空间场景模式下风格 + 面积，参考 S04/S05）
    Object.keys(state.dimOptions || {}).forEach((code) => {
      const value = state.dimOptions[code];
      if (!value) return;
      const key = dimParamMap[code];
      if (key && key !== 'materialId') q[key] = value;
    });
    return q;
  }

  async function loadFilters() {
    try {
      const res = await sheep.$api.vr.filter(state.mode);
      const { ok, data } = sheep.$helper.unwrap(res);
      const list = ok && Array.isArray(data) ? data : [];
      state.filters = list.length ? normalizeFilters(list) : defaultFilters[state.mode];
      state.activeDim = 0;
      state.activeOption = '';
      state.dimOptions = {};
    } catch (e) {
      // 维度加载失败不阻塞画布，用默认维度兜底
      state.filters = defaultFilters[state.mode];
      state.activeDim = 0;
      state.activeOption = '';
      state.dimOptions = {};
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
    if (state.mode === mode) return;
    state.mode = mode;
    state.materialId = null;
    state.spaceId = null;
    state.activeDim = 0;
    state.activeOption = '';
    state.dimOptions = {};
    await loadFilters();
    await loadScenes();
  }

  async function onMaterialTap(it) {
    state.materialId = state.materialId === it.id ? null : it.id;
    await loadScenes();
  }

  async function onSpaceTap(it) {
    state.spaceId = state.spaceId === it.id ? null : it.id;
    await loadScenes();
  }

  // 系列色卡：选中该系列的第一条材质，再按材质过滤场景
  async function onSeriesTap(s) {
    state.materialId = s.materialId;
    await loadScenes();
  }

  async function onOptionTap(opt) {
    const dim = activeDim.value;
    if (!dim) return;
    state.activeOption = opt ? opt.value : '';
    state.dimOptions[dim.code] = state.activeOption;
    await loadScenes();
  }

  /** 空间场景模式：按维度单独取值（风格 / 面积可同时生效） */
  async function onDimOptionTap(dim, opt) {
    if (!dim) return;
    state.dimOptions[dim.code] = opt ? opt.value : '';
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
    // 空间场景模式：进入独立场景页（参考 S07「带标题栏的场景加载页」）
    const s = currentScene.value;
    if (state.mode === 2 && s && s.id) {
      sheep.$router.go('/pages/vr/scene', { id: s.id });
      return;
    }
    // 点击画布切换到下一张（与参考图沉浸浏览一致）
    if (state.scenes.length > 1) nextScene();
  }

  /**
   * D02：竖屏降级的横屏入口。
   * H5 端部分移动浏览器支持 Screen Orientation Lock；不支持时明确提示手动旋转，
   * 不会出现「点了没反应」的死按钮（微信小程序端由 pages.json 的 pageOrientation=landscape 处理）。
   */
  function tryLandscape() {
    // #ifdef H5
    try {
      const orientation = typeof window !== 'undefined' && window.screen ? window.screen.orientation : null;
      if (orientation && typeof orientation.lock === 'function') {
        orientation
          .lock('landscape')
          .then(() => {
            sheep.$helper.toast('已切换到横屏');
          })
          .catch(() => {
            sheep.$helper.toast('当前浏览器不支持自动横屏，请手动旋转手机');
          });
        return;
      }
    } catch (e) {
      // 忽略，走下面的提示
    }
    sheep.$helper.toast('请手动旋转手机至横屏体验');
    // #endif
    // #ifndef H5
    sheep.$helper.toast('请将手机旋转至横屏体验');
    // #endif
  }

  // 参考截图未展示左右翻页箭头，改为左右滑动翻页（保留上一张/下一张能力）
  function onTouchStart(e) {
    const touch = (e.touches && e.touches[0]) || (e.changedTouches && e.changedTouches[0]);
    touchStartX = touch ? touch.clientX : 0;
  }

  function onTouchEnd(e) {
    const touch = (e.changedTouches && e.changedTouches[0]) || null;
    if (!touch) return;
    const delta = touch.clientX - touchStartX;
    if (Math.abs(delta) < 40) return;
    if (delta > 0) {
      prevScene();
    } else {
      nextScene();
    }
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

  // 参考截图右侧「Ai设计」按 R8 不做，改为「设计上门」跳预约申请
  function goAppointment() {
    if (bgmCtx && state.bgmPlaying) {
      bgmCtx.pause();
    }
    sheep.$router.go('/pages/appointment/index');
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

  onLoad((options) => {
    syncOrientation();
    // 深链直达：/pages/vr/index?mode=2 直接进入空间场景模式（参考 S04–S06）
    if (options && String(options.mode) === '2') {
      state.mode = 2;
    }
    reloadAll();
    loadVrConfig();
  });

  onShow(() => {
    syncOrientation();
    uni.hideTabBar({ fail: () => {} });
  });

  onResize(() => {
    syncOrientation();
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
  /*
   * 尺寸双套：is-landscape 按参考截图比例（横屏）；is-portrait 为设备未旋转时的兼容放大。
   * 参考截图 2436x1120（CSS 812x373），1rpx ≈ 1.08px。
   */
  .vr-page {
    /* 横屏基准（对齐截图） */
    --vr-edge: 14rpx;
    --vr-thumb: 58rpx;
    --vr-thumb-gap: 10rpx;
    --vr-thumb-label: 12rpx;
    --vr-chip-f: 13rpx;
    --vr-chip-h: 24rpx;
    --vr-chip-pad: 10rpx;
    --vr-series-w: 74rpx;
    --vr-series-h: 38rpx;
    --vr-series-label-h: 19rpx;
    --vr-series-f: 11rpx;
    --vr-count-f: 20rpx;
    --vr-right-f: 14rpx;
    --vr-back-s: 56rpx;
    --vr-back-f: 12rpx;
    --vr-tool-s: 34rpx;
    --vr-tool-f: 17rpx;
    --vr-bottom-offset: 12rpx;
    /* 底部面板高度（维度行 + 第二行），计数用它避开重叠 */
    --vr-bottom-h: 96rpx;

    position: relative;
    width: 100vw;
    height: 100vh;
    background-color: #0e0e0e;
    overflow: hidden;
  }

  .vr-page.is-portrait {
    /* 竖屏兼容（约为横屏的 2 倍，保持相近物理尺寸） */
    --vr-edge: 24rpx;
    --vr-thumb: 120rpx;
    --vr-thumb-gap: 18rpx;
    --vr-thumb-label: 20rpx;
    --vr-chip-f: 24rpx;
    --vr-chip-h: 56rpx;
    --vr-chip-pad: 22rpx;
    --vr-series-w: 136rpx;
    --vr-series-h: 80rpx;
    --vr-series-label-h: 40rpx;
    --vr-series-f: 18rpx;
    --vr-count-f: 34rpx;
    --vr-right-f: 22rpx;
    --vr-back-s: 112rpx;
    --vr-back-f: 20rpx;
    --vr-tool-s: 76rpx;
    --vr-tool-f: 38rpx;
    --vr-bottom-offset: 24rpx;
    --vr-bottom-h: 196rpx;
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
    bottom: 22%;
    text-align: center;
    color: #ffffff;
    font-size: 26rpx;
    letter-spacing: 2rpx;
  }

  .vr-error {
    padding-top: 200rpx;
    background-color: #ffffff;
    min-height: 100%;
  }

  /* 主画布：黑底 contain（参考 S02–S06 两侧留黑边给浮层） */
  .vr-canvas {
    position: absolute;
    inset: 0;
    background-color: #0e0e0e;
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

  /* 模式切换（截图未体现，保留原有能力） */
  .vr-mode {
    position: absolute;
    left: calc(var(--vr-thumb) + var(--vr-edge) * 2);
    top: var(--vr-edge);
    z-index: 21;
    display: flex;
    padding: 3rpx;
    border-radius: 999rpx;
    background: rgba(0, 0, 0, 0.45);
  }

  .vr-mode-item {
    padding: 0 var(--vr-chip-pad);
    height: var(--vr-chip-h);
    line-height: var(--vr-chip-h);
    border-radius: 999rpx;
    font-size: var(--vr-chip-f);
    color: rgba(255, 255, 255, 0.75);

    &.active {
      background: rgba(255, 255, 255, 0.9);
      color: #1a1a1a;
      font-weight: 600;
    }
  }

  /* 左侧竖排缩略图 */
  .vr-left {
    position: absolute;
    left: var(--vr-edge);
    top: var(--vr-edge);
    bottom: 150rpx;
    z-index: 20;
    width: var(--vr-thumb);
    display: flex;
  }

  .vr-left-scroll {
    height: 100%;
    width: 100%;
  }

  .vr-left-toggle {
    position: absolute;
    right: -24rpx;
    top: 2rpx;
    width: 22rpx;
    height: 44rpx;
    line-height: 44rpx;
    text-align: center;
    color: rgba(255, 255, 255, 0.7);
    font-size: 20rpx;
    letter-spacing: -2rpx;
  }

  .vr-thumb {
    position: relative;
    width: var(--vr-thumb);
    height: var(--vr-thumb);
    border-radius: 4rpx;
    /* 额外留出下方分组文案的空间 */
    margin-bottom: calc(var(--vr-thumb-gap) + 22rpx);
    border: 2rpx solid rgba(255, 255, 255, 0.45);
    background: rgba(255, 255, 255, 0.08);
    overflow: visible;

    &.active {
      border-color: #ffffff;
    }
  }

  .vr-thumb-img {
    width: 100%;
    height: 100%;
    border-radius: 2rpx;
    display: block;
  }

  .vr-thumb-text {
    width: 100%;
    height: 100%;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #ffffff;
    font-size: 22rpx;
    font-weight: 600;
  }

  /* 截图：缩略图右上角深色小标签「高光」 */
  .vr-thumb-badge {
    position: absolute;
    right: -2rpx;
    top: -2rpx;
    padding: 0 5rpx;
    height: 18rpx;
    line-height: 18rpx;
    border-radius: 3rpx;
    font-size: 11rpx;
    color: #ffffff;
    background: rgba(0, 0, 0, 0.65);
  }

  /* 截图：缩略图下方分组文案「高光类 / 哑光类」 */
  .vr-thumb-label {
    position: absolute;
    left: -6rpx;
    right: -6rpx;
    top: calc(100% + 4rpx);
    text-align: center;
    font-size: var(--vr-thumb-label);
    color: rgba(255, 255, 255, 0.85);
    white-space: nowrap;
  }

  .vr-space {
    width: var(--vr-thumb);
    margin-bottom: calc(var(--vr-thumb-gap) + 22rpx);
    display: flex;
    flex-direction: column;
    align-items: center;
    flex-shrink: 0;

    &.active .vr-space-img,
    &.active .vr-space-thumb-text {
      border-color: #ffffff;
      box-shadow: 0 0 0 2rpx rgba(255, 255, 255, 0.9);
    }
  }

  .vr-space-img {
    width: var(--vr-thumb);
    height: var(--vr-thumb);
    border-radius: 4rpx;
    border: 2rpx solid rgba(255, 255, 255, 0.45);
    box-sizing: border-box;
  }

  .vr-space-thumb-text {
    width: var(--vr-thumb);
    height: var(--vr-thumb);
    border-radius: 4rpx;
    border: 2rpx solid rgba(255, 255, 255, 0.45);
    background: rgba(255, 255, 255, 0.08);
    box-sizing: border-box;
  }

  .vr-space-name {
    margin-top: 4rpx;
    font-size: var(--vr-thumb-label);
    color: rgba(255, 255, 255, 0.85);
    text-align: center;
    white-space: nowrap;
  }

  /* 左下角计数（截图无翻页箭头，改为左右滑动）
     抬到底部面板之上，避免与第二行系列色卡重叠（对比图 S03 差异点 7） */
  .vr-counter {
    position: absolute;
    left: calc(var(--vr-thumb) + var(--vr-edge) * 2);
    bottom: calc(var(--vr-bottom-h) + var(--vr-bottom-offset) + 10rpx);
    z-index: 21;
    font-size: var(--vr-count-f);
    color: #ffffff;
    font-weight: 500;
    letter-spacing: 1rpx;
  }

  /* D02：竖屏降级的横屏提示条。
     放在底部面板上方居中：放顶部会压住「花色选样/空间场景」模式切换按钮（实测点不到）。 */
  .vr-rotate-hint {
    position: absolute;
    left: 50%;
    bottom: calc(var(--vr-bottom-h) + var(--vr-bottom-offset) + 70rpx);
    transform: translateX(-50%);
    z-index: 30;
    display: flex;
    align-items: center;
    padding: 6rpx 10rpx 6rpx 20rpx;
    border-radius: 999rpx;
    background: rgba(0, 0, 0, 0.55);
  }

  .vr-rotate-text {
    color: #ffffff;
    font-size: var(--vr-chip-f);
    line-height: var(--vr-chip-h);
  }

  .vr-rotate-btn {
    margin-left: 14rpx;
    padding: 0 18rpx;
    height: var(--vr-chip-h);
    line-height: var(--vr-chip-h);
    border-radius: 999rpx;
    font-size: var(--vr-chip-f);
    color: #ffffff;
    background: rgba(255, 255, 255, 0.22);
    border: 1rpx solid rgba(255, 255, 255, 0.45);
  }

  /* 参考 S03–S06：右侧竖排顶部品牌角标 */
  .vr-brand {
    margin-bottom: 10rpx;
    padding: 0 4rpx;
    font-size: calc(var(--vr-right-f) * 0.8);
    line-height: 26rpx;
    color: rgba(255, 255, 255, 0.85);
    text-align: center;
    white-space: nowrap;
  }

  /* 参考 S04–S06：空间场景模式下画布左侧的红色手势提示 */
  .vr-gesture {
    position: absolute;
    left: calc(var(--vr-thumb) + var(--vr-edge) * 3);
    top: 50%;
    transform: translateY(-50%);
    z-index: 22;
    width: 72rpx;
    height: 72rpx;
    display: flex;
    align-items: center;
    justify-content: center;
  }

  .vr-gesture-ring {
    position: absolute;
    left: 0;
    top: 0;
    width: 72rpx;
    height: 72rpx;
    border-radius: 50%;
    border: 2rpx solid rgba(255, 60, 60, 0.85);
    animation: vr-gesture-pulse 1.6s ease-out infinite;
  }

  .vr-gesture-dot {
    width: 24rpx;
    height: 24rpx;
    border-radius: 50%;
    background: rgba(255, 60, 60, 0.9);
  }

  .vr-gesture-text {
    position: absolute;
    left: 84rpx;
    white-space: nowrap;
    color: rgba(255, 255, 255, 0.85);
    font-size: var(--vr-chip-f);
  }

  @keyframes vr-gesture-pulse {
    0% {
      transform: scale(0.6);
      opacity: 1;
    }
    100% {
      transform: scale(1.4);
      opacity: 0;
    }
  }

  /* 底部筛选 */
  .vr-bottom {
    position: absolute;
    left: 0;
    right: 0;
    bottom: 0;
    z-index: 20;
    /* 底部多留一点空白，避免第二行系列色卡被视口底边裁切（对比图 S03 差异点 7） */
    padding-bottom: calc(var(--vr-bottom-offset) + 26rpx);
    background: linear-gradient(180deg, rgba(0, 0, 0, 0), rgba(0, 0, 0, 0.45));
  }

  .vr-bottom-body {
    /* 左侧让开缩略图列、右侧让开调色盘/音乐按钮，与参考截图的行起止位置一致 */
    padding: 10rpx calc(var(--vr-tool-s) + var(--vr-edge) * 2) 6rpx
      calc(var(--vr-thumb) + var(--vr-edge) * 2);
  }

  .vr-dim-row,
  .vr-series-row,
  .vr-option-row {
    white-space: nowrap;
    width: 100%;
  }

  .vr-series-row,
  .vr-option-row {
    margin-top: 8rpx;
  }

  .vr-dim {
    display: inline-block;
    padding: 0 var(--vr-chip-pad);
    height: var(--vr-chip-h);
    line-height: var(--vr-chip-h);
    margin-right: 8rpx;
    border-radius: 4rpx;
    font-size: var(--vr-chip-f);
    color: #3a3a3a;
    background: rgba(255, 255, 255, 0.92);

    &.active {
      background: #545454;
      color: #ffffff;
      font-weight: 600;
    }
  }

  .vr-option {
    display: inline-block;
    padding: 0 var(--vr-chip-pad);
    height: var(--vr-chip-h);
    line-height: var(--vr-chip-h);
    margin-right: 8rpx;
    border-radius: 4rpx;
    font-size: var(--vr-chip-f);
    color: #ffffff;
    background: rgba(90, 90, 90, 0.92);

    &.active {
      background: rgba(255, 255, 255, 0.92);
      color: #1a1a1a;
      font-weight: 600;
    }
  }

  /* 材质系列色卡（参考 S02 第二行） */
  .vr-series {
    position: relative;
    display: inline-block;
    width: var(--vr-series-w);
    height: var(--vr-series-h);
    margin-right: 8rpx;
    border-radius: 3rpx;
    overflow: hidden;
    border: 2rpx solid transparent;
    background: rgba(255, 255, 255, 0.12);
    vertical-align: top;

    &.active {
      border-color: #3b6fe0;
    }
  }

  .vr-series-img {
    width: 100%;
    height: 100%;
    display: block;
  }

  .vr-series-text {
    width: 100%;
    height: 100%;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #ffffff;
    font-size: var(--vr-series-f);
  }

  .vr-series-name {
    position: absolute;
    left: 0;
    right: 0;
    bottom: 0;
    height: var(--vr-series-label-h);
    line-height: var(--vr-series-label-h);
    text-align: center;
    font-size: var(--vr-series-f);
    color: #ffffff;
    background: rgba(90, 90, 90, 0.9);
    overflow: hidden;
  }

  .vr-bottom-toggle {
    position: absolute;
    left: 50%;
    bottom: 2rpx;
    transform: translateX(-50%);
    width: 40rpx;
    height: 26rpx;
    line-height: 26rpx;
    text-align: center;
    font-size: 20rpx;
    color: rgba(255, 255, 255, 0.85);
  }

  /* 右侧竖排：文字按钮（截图无圆形底） */
  .vr-right {
    position: absolute;
    right: var(--vr-edge);
    top: 84rpx;
    z-index: 20;
    width: 96rpx;
    display: flex;
    flex-direction: column;
    align-items: center;
  }

  .vr-right-text-btn {
    width: 100%;
    height: 40rpx;
    line-height: 40rpx;
    margin-bottom: 6rpx;
    text-align: center;
    font-size: var(--vr-right-f);
    color: #ffffff;
    text-shadow: 0 1rpx 4rpx rgba(0, 0, 0, 0.6);

    &.active {
      background: rgba(120, 120, 120, 0.85);
      border-radius: 4rpx;
      font-weight: 600;
    }
  }

  .vr-right-toggle {
    width: 100%;
    height: 34rpx;
    line-height: 34rpx;
    margin: 4rpx 0 8rpx;
    text-align: center;
    font-size: 18rpx;
    color: rgba(255, 255, 255, 0.75);
    letter-spacing: 1rpx;
  }

  /* 橙红圆形「返回首页」（色值按 docs/18 §4.2 目测 #D75A1E，真机取色待定） */
  .vr-back {
    width: var(--vr-back-s);
    height: var(--vr-back-s);
    border-radius: 50%;
    background: #d75a1e;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
  }

  .vr-back-text {
    font-size: var(--vr-back-f);
    line-height: calc(var(--vr-back-f) + 4rpx);
    color: #ffffff;
    font-weight: 600;
    text-align: center;
  }

  /* 右下角辅助工具：调色盘 + 背景音乐 */
  .vr-tools {
    position: absolute;
    right: var(--vr-edge);
    bottom: 24rpx;
    z-index: 22;
    display: flex;
    flex-direction: column;
    align-items: center;
  }

  .vr-tool-btn {
    width: var(--vr-tool-s);
    height: var(--vr-tool-s);
    border-radius: 50%;
    margin-top: 10rpx;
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
    font-size: var(--vr-tool-f);
    color: #ffffff;
    line-height: var(--vr-tool-f);
  }

  .vr-palette {
    position: absolute;
    right: 100rpx;
    bottom: 24rpx;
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
