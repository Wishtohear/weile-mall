<template>
  <s-layout title="我的收藏" :bgStyle="{ color: '#F5F5F5' }">
    <view class="favorite-page">
      <view v-if="state.loading && state.list.length === 0" class="loading">
        <uni-load-more status="loading" :content-text="{ contentrefresh: '加载中…' }" />
      </view>
      <s-empty
        v-else-if="state.error"
        icon="/static/internet-empty.png"
        :text="state.error"
        showAction
        actionText="重新加载"
        @clickAction="reload"
      />
      <s-empty
        v-else-if="state.list.length === 0"
        icon="/static/collect-empty.png"
        text="暂无收藏"
      />
      <view v-else>
        <view
          class="fav-card wl-card wl-tap"
          v-for="it in state.list"
          :key="it.id"
          @tap="goDetail(it)"
        >
          <image class="fav-img" :src="it.pic" mode="aspectFill" />
          <view class="fav-info">
            <view class="fav-title ss-line-2">{{ it.title || '已下架内容' }}</view>
            <view class="fav-type">{{ typeText(it.bizType) }}</view>
          </view>
          <view class="fav-cancel wl-tap" @tap.stop="onCancel(it)">
            <text class="cicon-delete-o"></text>
          </view>
        </view>
        <uni-load-more
          :status="state.loadStatus"
          :content-text="{
            contentdown: '上拉加载更多',
            contentrefresh: '加载中…',
            contentnomore: '没有更多了',
          }"
        />
      </view>
    </view>
  </s-layout>
</template>

<script setup>
  /**
   * 我的收藏（S5 任务 5.9）
   *
   * 接口：
   *   - GET /h5/member/favorite/page（S5 新增，返回标题/主图/价格）
   *   - POST /h5/member/favorite/toggle（取消收藏）
   */
  import { reactive } from 'vue';
  import { onLoad, onShow, onReachBottom } from '@dcloudio/uni-app';
  import sheep from '@/sheep';

  const PAGE_SIZE = 10;

  const state = reactive({
    loading: false,
    error: '',
    list: [],
    page: 0,
    totalPages: 0,
    loadStatus: 'more',
  });

  function typeText(bizType) {
    switch (Number(bizType)) {
      case 1:
        return '商城商品';
      case 2:
        return '视频案例';
      case 3:
        return '产品介绍';
      default:
        return '收藏';
    }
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
      const res = await sheep.$api.memberExtra.favorite.page({
        page: state.page,
        size: PAGE_SIZE,
      });
      const { ok, data, msg } = sheep.$helper.unwrap(res);
      if (!ok || !data) {
        state.error = msg || '收藏加载失败';
        return;
      }
      const rows = Array.isArray(data.content) ? data.content : [];
      state.list = reset ? rows : state.list.concat(rows);
      state.totalPages = data.totalPages || 0;
      state.loadStatus = state.page + 1 < state.totalPages ? 'more' : 'noMore';
    } catch (e) {
      state.error = '收藏加载失败，请重试';
    } finally {
      state.loading = false;
    }
  }

  function reload() {
    loadList(true);
  }

  function goDetail(it) {
    if (Number(it.bizType) === 2) {
      sheep.$router.go('/pages/case/detail', { id: it.bizId });
    } else {
      sheep.$router.go('/pages/goods/index', { id: it.bizId });
    }
  }

  async function onCancel(it) {
    try {
      const res = await sheep.$api.memberExtra.favorite.toggle(it.bizType, it.bizId);
      const { ok, msg } = sheep.$helper.unwrap(res);
      if (!ok) {
        sheep.$helper.toast(msg || '取消收藏失败');
        return;
      }
      state.list = state.list.filter((row) => row.id !== it.id);
      sheep.$helper.toast('已取消收藏');
    } catch (e) {
      sheep.$helper.toast('取消收藏失败，请稍后重试');
    }
  }

  onLoad(() => loadList(true));
  onShow(() => loadList(true));
  onReachBottom(() => {
    if (state.loadStatus === 'noMore' || state.loading) return;
    state.page += 1;
    loadList();
  });
</script>

<style lang="scss" scoped>
  .favorite-page {
    background-color: #f5f5f5;
    min-height: 100vh;
    padding: 24rpx $space-page 60rpx;
    box-sizing: border-box;
  }

  .fav-card {
    display: flex;
    align-items: center;
    padding: 20rpx;
    margin-bottom: 16rpx;
  }

  .fav-img {
    width: 140rpx;
    height: 140rpx;
    border-radius: $radius-card;
    background-color: #f5f5f5;
    flex-shrink: 0;
  }

  .fav-info {
    flex: 1;
    min-width: 0;
    margin-left: 20rpx;
  }

  .fav-title {
    font-size: 28rpx;
    color: var(--ui-TC);
    line-height: 40rpx;
  }

  .fav-type {
    margin-top: 10rpx;
    font-size: 22rpx;
    color: var(--ui-TC-3);
  }

  .fav-cancel {
    width: 64rpx;
    height: 64rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 36rpx;
    color: var(--ui-TC-3);
  }
</style>
