<template>
  <s-layout
    :title="sceneTitle"
    navbar="normal"
    :showHeaderButton="false"
    :bgStyle="{ color: '#0E0E0E' }"
  >
    <view class="vr-scene-page">
      <!-- 场景底图 + 半透明遮罩（参考 S07） -->
      <image v-if="coverImage" class="vr-scene-bg" :src="coverImage" mode="aspectFill" />
      <view class="vr-scene-mask"></view>

      <!-- 加载态：底部「努力加载中...」（参考 S07） -->
      <view v-if="state.loading" class="vr-scene-loading">努力加载中...</view>

      <!-- 错误 / 空态 -->
      <view v-else-if="state.error" class="vr-scene-error">
        <s-empty
          icon="/static/internet-empty.png"
          :text="state.error"
          showAction
          actionText="重新加载"
          @clickAction="loadScene"
        />
      </view>

      <!-- 已加载：场景图 + 可执行操作 -->
      <view v-else class="vr-scene-body">
        <image v-if="sceneImage" class="vr-scene-img" :src="sceneImage" mode="aspectFit" />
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
  </s-layout>
</template>

<script setup>
  /**
   * VR 独立场景页（参考截图 S07）
   *
   * 形态：顶部导航栏（返回箭头 + 居中标题「场景序号（风格）」）+ 全屏场景底图 + 遮罩 +
   *      底部「努力加载中...」文案。
   *
   * 接口：GET /no-auth/vr/scene/{id}（免登录，仅返回已上架场景）
   * 入口：VR 演示厅空间场景模式下点主画布
   */
  import { computed, reactive } from 'vue';
  import { onLoad } from '@dcloudio/uni-app';
  import sheep from '@/sheep';

  const state = reactive({
    loading: true,
    error: '',
    id: null,
    scene: {},
  });

  /** 场景封面（底图） */
  const coverImage = computed(() => {
    const s = state.scene || {};
    return s.coverFullUrl || s.cover || '';
  });

  /** 场景主图 */
  const sceneImage = computed(() => {
    const s = state.scene || {};
    return s.imageUrlFull || s.imageUrl || '';
  });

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

  async function loadScene() {
    if (!state.id) return;
    state.loading = true;
    state.error = '';
    try {
      const res = await sheep.$api.vr.scene(state.id);
      const { ok, data } = sheep.$helper.unwrap(res);
      if (!ok || !data) {
        state.error = '场景不存在或已下架';
        return;
      }
      state.scene = data;
    } catch (e) {
      state.error = '场景加载失败，请稍后重试';
    } finally {
      state.loading = false;
    }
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
  .vr-scene-page {
    position: relative;
    width: 100%;
    min-height: 100vh;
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

  .vr-scene-mask {
    position: absolute;
    left: 0;
    top: 0;
    right: 0;
    bottom: 0;
    background: rgba(0, 0, 0, 0.45);
  }

  /* 参考 S07：加载文案在底部约 16% 处，水平居中偏左 */
  .vr-scene-loading {
    position: absolute;
    left: 8%;
    right: 0;
    bottom: 16%;
    text-align: center;
    color: #ffffff;
    font-size: 28rpx;
    letter-spacing: 2rpx;
  }

  .vr-scene-error {
    padding-top: 200rpx;
    background-color: #ffffff;
    min-height: 100vh;
  }

  .vr-scene-body {
    position: relative;
    z-index: 2;
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: 80rpx 40rpx 120rpx;
  }

  .vr-scene-img {
    width: 100%;
    height: 720rpx;
    border-radius: 12rpx;
  }

  .vr-scene-name {
    margin-top: 32rpx;
    color: #ffffff;
    font-size: 32rpx;
    font-weight: 600;
    text-align: center;
  }

  .vr-scene-tags {
    margin-top: 12rpx;
  }

  .vr-scene-tag {
    color: rgba(255, 255, 255, 0.7);
    font-size: 24rpx;
  }

  .vr-scene-actions {
    margin-top: 48rpx;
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
