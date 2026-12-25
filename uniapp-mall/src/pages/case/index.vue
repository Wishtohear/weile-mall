<template>
  <s-layout
    title="案例展示"
    tabbar="/pages/case/index"
    :bgStyle="{ color: '#ffffff' }"
    :onShareAppMessage="shareInfo"
  >
    <view class="case-page">
      <!-- 顶部系列 tab 横滑（参考 S13/S14 只有系列；「全部」由 mall.caseAllTab 控制，缺配置默认隐藏，docs/18 D7） -->
      <scroll-view class="case-tabs" scroll-x :show-scrollbar="false">
        <view
          v-if="state.showAllTab"
          class="case-tab"
          :class="{ active: state.activeCategory === null }"
          @tap="onCategory(null)"
        >
          全部
        </view>
        <view
          v-for="it in state.categories"
          :key="it.id"
          class="case-tab"
          :class="{ active: state.activeCategory === it.id }"
          @tap="onCategory(it.id)"
        >
          {{ it.name }}
        </view>
      </scroll-view>

      <!-- 加载态 -->
      <view v-if="state.loading && state.list.length === 0" class="case-loading">
        <uni-load-more status="loading" :content-text="{ contentrefresh: '加载中…' }" />
      </view>

      <!-- 错误态 + 重试 -->
      <s-empty
        v-else-if="state.error"
        icon="/static/internet-empty.png"
        :text="state.error"
        showAction
        actionText="重新加载"
        @clickAction="reload"
      />

      <!-- 空态 -->
      <s-empty
        v-else-if="state.list.length === 0"
        icon="/static/data-empty.png"
        text="暂无案例，敬请期待"
      />

      <!-- 双列瀑布流 -->
      <view v-else class="waterfall">
        <view class="waterfall-col">
          <view
            class="case-card wl-tap"
            v-for="it in state.leftList"
            :key="it.id"
            @tap="goDetail(it)"
          >
            <view class="case-cover">
              <image
                class="case-img"
                :src="it.coverUrlFull || it.coverUrl"
                mode="widthFix"
                @load="(e) => onCoverLoad(e, it)"
              />
              <view class="case-play">
                <text class="cicon-play-arrow"></text>
              </view>
            </view>
            <!-- 参考 S13/S14：橙色「案例」角标在标题行右侧，不压封面 -->
            <view class="case-title-row">
              <view class="case-title ss-line-2">{{ it.title }}</view>
              <view class="case-badge">{{ it.tag || '案例' }}</view>
            </view>
          </view>
        </view>
        <view class="waterfall-col">
          <view
            class="case-card wl-tap"
            v-for="it in state.rightList"
            :key="it.id"
            @tap="goDetail(it)"
          >
            <view class="case-cover">
              <image
                class="case-img"
                :src="it.coverUrlFull || it.coverUrl"
                mode="widthFix"
                @load="(e) => onCoverLoad(e, it)"
              />
              <view class="case-play">
                <text class="cicon-play-arrow"></text>
              </view>
            </view>
            <!-- 参考 S13/S14：橙色「案例」角标在标题行右侧，不压封面 -->
            <view class="case-title-row">
              <view class="case-title ss-line-2">{{ it.title }}</view>
              <view class="case-badge">{{ it.tag || '案例' }}</view>
            </view>
          </view>
        </view>
      </view>

      <uni-load-more
        v-if="state.list.length > 0"
        :status="state.loadStatus"
        :content-text="{
          contentdown: '上拉加载更多',
          contentrefresh: '加载中…',
          contentnomore: '没有更多了',
        }"
      />
    </view>
  </s-layout>
</template>

<script setup>
  /**
   * 案例展示（S5 任务 5.4，S4 时是骨架页）
   *
   * 接口：
   *   - GET /no-auth/video/category/list 系列
   *   - POST /no-auth/video/list 分页（仅上架，置顶优先）
   *
   * 布局：顶部系列 tab（选中黑色加粗 + 下划线）+ 双列瀑布流（封面高度随原图比例）
   */
  import { computed, reactive } from 'vue';
  import { onLoad, onShow, onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app';
  import sheep from '@/sheep';

  uni.hideTabBar();

  const PAGE_SIZE = 10;

  // 「全部」tab 开关配置键（docs/18 D7：保留入口 + 配置开关，缺配置默认隐藏）
  const CASE_ALL_TAB_KEY = 'mall.caseAllTab';

  const state = reactive({
    loading: false,
    error: '',
    categories: [],
    activeCategory: null,
    showAllTab: false,
    list: [],
    leftList: [],
    rightList: [],
    page: 0,
    totalPages: 0,
    loadStatus: 'more',
    coverHeightMap: {},
  });

  const shareInfo = computed(() =>
    sheep.$platform.share.getShareInfo(
      {
        title: '威勒商城 · 案例展示',
        desc: '真实空间案例，看见饰面之美',
        image: sheep.$url.cdn(sheep.$store('app').info.logo || ''),
        params: { page: '1' },
      },
      { type: 'user' },
    ),
  );

  async function loadAllTabConfig() {
    try {
      const res = await sheep.$api.data.getSysConfig({ configKey: CASE_ALL_TAB_KEY });
      const { ok, data } = sheep.$helper.unwrap(res);
      const v = String(ok && data ? data : '').trim().toLowerCase();
      state.showAllTab = v === '1' || v === 'true';
    } catch (e) {
      // 配置读取失败按未开启处理（默认隐藏）
      state.showAllTab = false;
    }
  }

  async function loadCategories() {
    try {
      const res = await sheep.$api.video.categoryList();
      const { ok, data } = sheep.$helper.unwrap(res);
      if (ok && Array.isArray(data)) {
        state.categories = data;
        // 已无「全部」tab：默认选中第一个系列；刷新后原选中项不存在时回落到第一个
        const exists = data.some((it) => it.id === state.activeCategory);
        if (!exists) {
          state.activeCategory = data.length ? data[0].id : null;
        }
      }
    } catch (e) {
      // 系列加载失败不阻塞列表
    }
  }

  function onCategory(id) {
    state.activeCategory = id;
    reload();
  }

  function reload() {
    state.page = 0;
    state.list = [];
    state.leftList = [];
    state.rightList = [];
    state.loadStatus = 'more';
    loadList(true);
  }

  function splitColumns(rows, append) {
    // 简单瀑布流：按已累计高度分列，无高度信息时交替分配
    if (!append) {
      state.leftList = [];
      state.rightList = [];
      state._leftH = 0;
      state._rightH = 0;
    }
    rows.forEach((it) => {
      const h = state.coverHeightMap[it.id] || 360;
      const leftH = state._leftH || 0;
      const rightH = state._rightH || 0;
      if (leftH <= rightH) {
        state.leftList.push(it);
        state._leftH = leftH + h;
      } else {
        state.rightList.push(it);
        state._rightH = rightH + h;
      }
    });
  }

  async function loadList(reset = false) {
    if (state.loading) return;
    state.loading = true;
    state.error = '';
    try {
      const query = {};
      if (state.activeCategory !== null) query.categoryId = state.activeCategory;
      const res = await sheep.$api.video.list(query, { page: state.page, size: PAGE_SIZE });
      const { content, totalPages } = res || {};
      const rows = Array.isArray(content) ? content : [];
      if (reset) {
        state.list = rows;
        splitColumns(rows, false);
      } else {
        state.list = state.list.concat(rows);
        splitColumns(rows, true);
      }
      state.totalPages = totalPages || 0;
      state.loadStatus = state.page + 1 < state.totalPages ? 'more' : 'noMore';
    } catch (e) {
      state.error = '案例加载失败，请重试';
    } finally {
      state.loading = false;
    }
  }

  function loadMore() {
    if (state.loadStatus === 'noMore' || state.loading) return;
    state.page += 1;
    state.loadStatus = 'loading';
    loadList();
  }

  function onCoverLoad(e, it) {
    // 记录封面显示高度，供瀑布流分列用
    if (e && e.detail && e.detail.height) {
      state.coverHeightMap[it.id] = e.detail.height;
    }
  }

  function goDetail(it) {
    sheep.$router.go('/pages/case/detail', { id: it.id });
  }

  onLoad(async () => {
    await loadAllTabConfig();
    await loadCategories();
    reload();
  });

  onShow(() => {
    uni.hideTabBar({ fail: () => {} });
  });

  onPullDownRefresh(async () => {
    await loadCategories();
    reload();
    uni.stopPullDownRefresh();
  });

  onReachBottom(() => {
    loadMore();
  });
</script>

<style lang="scss" scoped>
  .case-page {
    background-color: var(--ui-BG);
    padding-bottom: 40rpx;
  }

  .case-tabs {
    display: flex;
    white-space: nowrap;
    height: 88rpx;
    padding: 0 $space-page;
    box-sizing: border-box;
    border-bottom: 1rpx solid var(--ui-Line);

    .case-tab {
      display: inline-flex;
      align-items: center;
      height: 88rpx;
      margin-right: 40rpx;
      font-size: 28rpx;
      color: var(--ui-TC-3);
      position: relative;

      &.active {
        color: var(--ui-TC);
        font-weight: 600;

        &::after {
          content: '';
          position: absolute;
          left: 50%;
          bottom: 12rpx;
          transform: translateX(-50%);
          width: 48rpx;
          height: 4rpx;
          border-radius: 4rpx;
          background-color: var(--ui-TC);
        }
      }
    }
  }

  .case-loading {
    padding-top: 120rpx;
  }

  /* 双列瀑布流 */
  .waterfall {
    display: flex;
    align-items: flex-start;
    padding: 20rpx $space-page 0;
  }

  .waterfall-col {
    flex: 1;
    min-width: 0;

    &:first-child {
      margin-right: 16rpx;
    }
  }

  .case-card {
    margin-bottom: 16rpx;
    background-color: var(--ui-BG);
    border: 1rpx solid var(--ui-Border-card);
    border-radius: $radius-card;
    overflow: hidden;
  }

  .case-cover {
    position: relative;
    width: 100%;
    background-color: #111111;
  }

  .case-img {
    width: 100%;
    display: block;
  }

  .case-play {
    position: absolute;
    right: 12rpx;
    top: 12rpx;
    width: 48rpx;
    height: 48rpx;
    border-radius: 50%;
    background-color: rgba(0, 0, 0, 0.5);
    display: flex;
    align-items: center;
    justify-content: center;
    color: #ffffff;
    font-size: 24rpx;
  }

  /* 参考 S13/S14：橙色「案例」角标在标题行右侧 */
  .case-badge {
    flex-shrink: 0;
    margin-left: 12rpx;
    margin-top: 16rpx;
    padding: 0 16rpx;
    height: 36rpx;
    line-height: 36rpx;
    border-radius: $round-pill;
    background-color: $color-accent-tag;
    color: #ffffff;
    font-size: 20rpx;
  }

  .case-title-row {
    display: flex;
    align-items: flex-start;
    padding: 0 16rpx 16rpx;
  }

  .case-title {
    flex: 1;
    min-width: 0;
    padding: 16rpx 0 0;
    font-size: 26rpx;
    color: var(--ui-TC);
    line-height: 38rpx;
  }
</style>
