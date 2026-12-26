<template>
  <s-layout
    :title="brandTitle"
    tabbar="/pages/product/index"
    :showHeaderButton="false"
    :bgStyle="{ color: '#ffffff' }"
  >
    <view class="product-page">
      <!-- 1. 一级系列 tab（横向滚动） -->
      <scroll-view class="series-tabs" scroll-x :show-scrollbar="false">
        <view
          class="series-tab"
          :class="{ active: state.activeSeries === null }"
          @tap="onSeries(null)"
        >
          全部
        </view>
        <view
          v-for="it in state.seriesList"
          :key="it.id"
          class="series-tab"
          :class="{ active: state.activeSeries === it.id }"
          @tap="onSeries(it.id)"
        >
          {{ it.name }}
        </view>
      </scroll-view>

      <!-- 2. 搜索条 + 视图切换
           参考图 S08/S09：输入框内无前置图标（仅右侧分隔线 + 放大镜）；
           视图切换为 2×2 轮廓四宫格 + 列表线条（D12：cicon-list 未定义 → 0×0 死按钮） -->
      <view class="search-bar-wrap">
        <view class="search-bar">
          <input
            class="search-input"
            v-model="state.keyword"
            placeholder="搜索查询"
            placeholder-class="search-placeholder"
            confirm-type="search"
            @confirm="onSearch"
          />
          <view class="search-divider"></view>
          <view class="search-btn wl-tap" @tap="onSearch">
            <text class="cicon-search-o"></text>
          </view>
        </view>
        <view class="view-toggle">
          <view
            class="toggle-btn wl-tap"
            :class="{ active: state.viewMode === 'grid' }"
            @tap="state.viewMode = 'grid'"
          >
            <text class="cicon-grid-o"></text>
          </view>
          <view
            class="toggle-btn wl-tap"
            :class="{ active: state.viewMode === 'list' }"
            @tap="state.viewMode = 'list'"
          >
            <view class="icon-list">
              <view class="icon-list-bar"></view>
              <view class="icon-list-bar"></view>
              <view class="icon-list-bar"></view>
            </view>
          </view>
        </view>
      </view>

      <!-- 3. 左侧二级分类 + 右侧内容 -->
      <view class="product-body">
        <scroll-view class="side-menu" scroll-y>
          <view
            v-for="it in state.secondList"
            :key="it.id"
            class="side-item wl-tap"
            :class="{ active: state.activeCategory === it.id }"
            @tap="onCategory(it.id)"
          >
            {{ it.name }}
          </view>
        </scroll-view>

        <scroll-view
          class="product-content"
          scroll-y
          :scroll-top="state.scrollTop"
          @scrolltolower="loadMore"
        >
          <!-- 加载态 -->
          <view v-if="state.loading && state.list.length === 0" class="list-loading">
            <uni-load-more status="loading" :content-text="{ contentrefresh: '加载中…' }" />
          </view>

          <!-- 错误态 + 重试 -->
          <s-empty
            v-else-if="state.error"
            icon="/static/internet-empty.png"
            :text="state.error"
            showAction
            actionText="重试"
            :paddingTop="120"
            @clickAction="reload"
          />

          <!-- 空态 -->
          <s-empty
            v-else-if="state.list.length === 0"
            icon="/static/soldout-empty.png"
            text="暂无产品"
            :paddingTop="120"
          />

          <!-- 网格视图（2 列，色卡近正方形 + 底部编号） -->
          <view v-else-if="state.viewMode === 'grid'" class="grid-box">
            <view
              v-for="it in state.list"
              :key="it.id"
              class="grid-card wl-tap"
              @tap="goDetail(it)"
            >
              <image class="grid-img" :src="it.cardImage" mode="aspectFill" />
              <view class="grid-name">{{ it.cardTitle }}</view>
            </view>
          </view>

          <!-- 列表视图（单列，左图右编号 + 顶部系列横幅） -->
          <view v-else class="list-box">
            <image
              v-if="seriesBanner"
              class="list-banner"
              :src="seriesBanner"
              mode="widthFix"
            />
            <view
              v-for="it in state.list"
              :key="it.id"
              class="list-card wl-card wl-tap"
              @tap="goDetail(it)"
            >
              <image class="list-img" :src="it.cardImage" mode="aspectFill" />
              <view class="list-name">{{ it.cardTitle }}</view>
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
        </scroll-view>
      </view>
    </view>
  </s-layout>
</template>

<script setup>
  /**
   * 产品中心（S5 任务 5.2，S4 时是骨架页）
   *
   * 数据来源：
   *   - GET /no-auth/category/tree 一级系列 + 二级分类（S2 任务 2.4）
   *   - POST /no-auth/product/list 分页（支持 productType/seriesId/categoryId/search）
   *
   * 按 R5「产品介绍与商品同结构」：产品中心默认展示 productType=2（产品介绍），
   * 若该类型暂无数据则回退为全部上架商品，避免页面空白。
   */
  import { computed, reactive } from 'vue';
  import { onLoad, onShow, onReachBottom } from '@dcloudio/uni-app';
  import sheep from '@/sheep';

  uni.hideTabBar();

  const PAGE_SIZE = 10;

  const state = reactive({
    loading: false,
    error: '',
    keyword: '',
    seriesList: [],
    activeSeries: null,
    secondList: [],
    activeCategory: null,
    viewMode: 'grid',
    list: [],
    page: 0,
    total: 0,
    totalPages: 0,
    loadStatus: 'more',
    scrollTop: 0,
    seriesCoverMap: {},
    tree: [],
  });

  // 列表使用 productType=2（产品介绍）优先
  const PRODUCT_TYPE = 2;

  // 顶栏标题：参考 S08/S09 为「品牌名 + 微信胶囊」，不显示多余的首页/菜单按钮
  const brandTitle = computed(() => {
    const info = sheep.$store('app').info || {};
    return info.name || '产品中心';
  });

  const seriesBanner = computed(() => {
    if (state.activeSeries === null) return '';
    return state.seriesCoverMap[state.activeSeries] || '';
  });

  function normalizeCard(it) {
    // 竖版色卡图：多图时用第一张，否则主图；标题优先取编号（outProductId）
    const albums = (it.albumPics || '').split(',').map((s) => s.trim()).filter(Boolean);
    const images = albums.length ? albums : it.pic ? [it.pic] : [];
    return {
      ...it,
      cardImage: images[0] || '',
      cardTitle: it.outProductId || it.name || '',
    };
  }

  async function loadTreeAndList() {
    try {
      const res = await sheep.$api.category.tree();
      const { ok, data } = sheep.$helper.unwrap(res);
      if (ok && Array.isArray(data)) {
        state.tree = data;
        state.seriesList = data.map((it) => ({ id: it.id, name: it.name }));
        data.forEach((it) => {
          const cover = it.cover || it.icon || '';
          if (cover) state.seriesCoverMap[it.id] = cover;
        });
      }
    } catch (e) {
      state.error = '分类加载失败，请重试';
    }
  }

  function onSeries(id) {
    state.activeSeries = id;
    const node = (state.tree || []).find((it) => it.id === id);
    state.secondList = (node && node.children) || [];
    state.activeCategory = null;
    resetList();
  }

  function onCategory(id) {
    state.activeCategory = id;
    resetList();
  }

  function resetList() {
    state.list = [];
    state.page = 0;
    state.total = 0;
    state.totalPages = 0;
    state.loadStatus = 'more';
    loadList(true);
  }

  function buildQuery() {
    const q = {};
    if (state.keyword && state.keyword.trim()) {
      q.search = state.keyword.trim();
    }
    if (state.activeSeries !== null) {
      q.seriesId = state.activeSeries;
    }
    if (state.activeCategory !== null) {
      q.categoryId = state.activeCategory;
    }
    return q;
  }

  async function loadList(reset = false) {
    if (state.loading) return;
    state.loading = true;
    state.error = '';
    if (reset) {
      state.page = 0;
      state.list = [];
    }
    try {
      let res = await sheep.$api.goods.list(
        { ...buildQuery(), publishStatus: 1, productType: PRODUCT_TYPE },
        { page: state.page, size: PAGE_SIZE },
      );
      let { content, totalElements, totalPages } = res || {};
      // 产品介绍无数据时回退为全部商品，避免页面空白
      if (reset && (!content || content.length === 0) && !state.keyword) {
        res = await sheep.$api.goods.list(
          { ...buildQuery(), publishStatus: 1 },
          { page: state.page, size: PAGE_SIZE },
        );
        ({ content, totalElements, totalPages } = res || {});
      }
      const rows = Array.isArray(content) ? content : [];
      state.list = reset ? rows.map(normalizeCard) : state.list.concat(rows.map(normalizeCard));
      state.total = totalElements || 0;
      state.totalPages = totalPages || 0;
      state.loadStatus = state.page + 1 < state.totalPages ? 'more' : 'noMore';
    } catch (e) {
      state.error = '产品加载失败，请重试';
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

  function reload() {
    loadList(true);
  }

  function onSearch() {
    resetList();
  }

  function goDetail(it) {
    sheep.$router.go('/pages/goods/index', { id: it.id });
  }

  onLoad(async (options) => {
    if (options && options.keyword) {
      state.keyword = decodeURIComponent(options.keyword);
    }
    await loadTreeAndList();
    // 默认选中第一个系列
    if (state.seriesList.length) {
      onSeries(state.seriesList[0].id);
    } else {
      resetList();
    }
  });

  onShow(() => {
    uni.hideTabBar({ fail: () => {} });
  });

  onReachBottom(() => {
    loadMore();
  });
</script>

<style lang="scss" scoped>
  .product-page {
    background-color: var(--ui-BG);
    display: flex;
    flex-direction: column;
    height: calc(100vh - 50px);
  }

  /* 一级系列 tab */
  .series-tabs {
    display: flex;
    white-space: nowrap;
    padding: 16rpx $space-page 0;
    box-sizing: border-box;
    height: 80rpx;

    .series-tab {
      display: inline-flex;
      align-items: center;
      padding: 0 24rpx;
      height: 56rpx;
      margin-right: 16rpx;
      border-radius: $round-pill;
      background-color: #f5f5f5;
      font-size: 26rpx;
      color: var(--ui-TC-2);

      &.active {
        background-color: var(--ui-TC);
        color: #ffffff;
        font-weight: 600;
      }
    }
  }

  /* 搜索条 */
  .search-bar-wrap {
    display: flex;
    align-items: center;
    padding: 16rpx $space-page;
  }

  .search-bar {
    flex: 1;
    display: flex;
    align-items: center;
    height: 72rpx;
    padding: 0 20rpx;
    border-radius: $round-pill;
    background-color: #f5f5f5;

    .search-input {
      flex: 1;
      font-size: 28rpx;
      color: var(--ui-TC);
    }

    .search-divider {
      width: 1rpx;
      height: 32rpx;
      background-color: #dddddd;
      margin: 0 16rpx;
    }

    .search-btn {
      font-size: 34rpx;
      color: var(--ui-TC-2);
    }
  }

  .view-toggle {
    display: flex;
    align-items: center;
    margin-left: 16rpx;

    .toggle-btn {
      width: 64rpx;
      height: 64rpx;
      display: flex;
      align-items: center;
      justify-content: center;
      color: var(--ui-TC-3);
      font-size: 36rpx;

      &.active {
        color: var(--ui-TC);
      }
    }

    /* 列表视图图标（D12）：图标字体没有 cicon-list 字形（0×0 不可见），
       这里用三条横线画出来，形态与参考图 S09 的列表图标一致。
       S09 订正：三根横线之间要有明显间隙（原来没给容器高度，
       space-between 无处可分，三根线连成一块 17×6 的深色条），
       高度 20rpx = 3 根 4rpx 横线 + 2 个 4rpx 间隙。 */
    .icon-list {
      width: 32rpx;
      height: 20rpx;
      display: flex;
      flex-direction: column;
      justify-content: space-between;
    }

    .icon-list-bar {
      width: 100%;
      height: 4rpx;
      flex-shrink: 0;
      border-radius: 2rpx;
      background-color: currentColor;
    }
  }

  /* 主体：左二级分类 + 右内容 */
  .product-body {
    flex: 1;
    min-height: 0;
    display: flex;
    border-top: 1rpx solid var(--ui-Line);
  }

  .side-menu {
    /* 按参考 S08 量取：品类别宽约 41CSS px + 左右各约 14CSS px，合计约 69CSS px ≈ 120rpx */
    width: 120rpx;
    flex-shrink: 0;
    background-color: #fafafa;
    height: 100%;
    box-sizing: border-box;
  }

  .side-item {
    padding: 0 12rpx;
    min-height: 88rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    text-align: center;
    font-size: 26rpx;
    color: var(--ui-TC-2);
    line-height: 34rpx;

    &.active {
      background-color: #ffffff;
      color: var(--ui-TC);
      font-weight: 600;
      border-left: 6rpx solid var(--ui-TC);
    }
  }

  .product-content {
    flex: 1;
    min-width: 0;
    height: 100%;
    padding: 16rpx 20rpx 40rpx;
    box-sizing: border-box;
  }

  .list-loading {
    padding-top: 120rpx;
  }

  /* 网格视图 */
  .grid-box {
    display: flex;
    flex-wrap: wrap;
    justify-content: space-between;
  }

  .grid-card {
    width: calc(50% - 8rpx);
    margin-bottom: 16rpx;
    border-radius: $radius-card;
    overflow: hidden;
    background-color: var(--ui-BG);
    border: 1rpx solid var(--ui-Border-card);
  }

  .grid-img {
    width: 100%;
    height: 330rpx;
    display: block;
    background-color: #f5f5f5;
  }

  .grid-name {
    padding: 12rpx 16rpx;
    font-size: 24rpx;
    color: var(--ui-TC);
    line-height: 32rpx;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
  }

  /* 列表视图 */
  .list-box {
    display: flex;
    flex-direction: column;
  }

  .list-banner {
    width: 100%;
    border-radius: $radius-card;
    margin-bottom: 16rpx;
    display: block;
  }

  .list-card {
    display: flex;
    align-items: center;
    padding: 16rpx;
    margin-bottom: 16rpx;
  }

  .list-img {
    width: 200rpx;
    height: 200rpx;
    border-radius: $radius-card;
    background-color: #f5f5f5;
    flex-shrink: 0;
  }

  .list-name {
    flex: 1;
    min-width: 0;
    margin-left: 24rpx;
    font-size: 28rpx;
    color: var(--ui-TC);
    line-height: 40rpx;
    word-break: break-all;
  }
</style>
