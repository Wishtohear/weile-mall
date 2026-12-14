<template>
  <s-layout title="我的预约" :bgStyle="{ color: '#F5F5F5' }">
    <view class="my-appoint">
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
        icon="/static/data-empty.png"
        text="暂无预约记录"
      />
      <view v-else>
        <view class="appoint-card wl-card" v-for="it in state.list" :key="it.id">
          <view class="card-head">
            <text class="card-title">{{ it.contactName || '预约申请' }}</text>
            <text class="card-status" :class="'status-' + (it.handleStatus || 0)">
              {{ statusText(it.handleStatus) }}
            </text>
          </view>
          <view class="card-row">
            <text class="row-label">电话</text>
            <text class="row-value">{{ it.phone || '--' }}</text>
          </view>
          <view class="card-row">
            <text class="row-label">地区</text>
            <text class="row-value">{{ it.region || '--' }}</text>
          </view>
          <view class="card-row">
            <text class="row-label">地址</text>
            <text class="row-value">{{ it.address || '--' }}</text>
          </view>
          <view class="card-row" v-if="it.content">
            <text class="row-label">备注</text>
            <text class="row-value">{{ it.content }}</text>
          </view>
          <view class="card-time">{{ it.createTime }}</view>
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
   * 我的预约（S5 任务 5.7 配套）
   *
   * 接口：GET /h5/appointment/my?page=0&size=10（S2 已上线，bizType=2）
   */
  import { reactive } from 'vue';
  import { onLoad, onReachBottom } from '@dcloudio/uni-app';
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

  function statusText(s) {
    switch (Number(s)) {
      case 0:
        return '待处理';
      case 1:
        return '已联系';
      case 2:
        return '已完成';
      case 3:
        return '已关闭';
      default:
        return '待处理';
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
      const res = await sheep.$api.memberExtra.appointment.my({
        page: state.page,
        size: PAGE_SIZE,
      });
      const { ok, data, msg } = sheep.$helper.unwrap(res);
      if (!ok || !data) {
        state.error = msg || '预约记录加载失败';
        return;
      }
      const rows = Array.isArray(data.content) ? data.content : [];
      state.list = reset ? rows : state.list.concat(rows);
      state.totalPages = data.totalPages || 0;
      state.loadStatus = state.page + 1 < state.totalPages ? 'more' : 'noMore';
    } catch (e) {
      state.error = '预约记录加载失败，请重试';
    } finally {
      state.loading = false;
    }
  }

  function reload() {
    loadList(true);
  }

  onLoad(() => loadList(true));

  onReachBottom(() => {
    if (state.loadStatus === 'noMore' || state.loading) return;
    state.page += 1;
    loadList();
  });
</script>

<style lang="scss" scoped>
  .my-appoint {
    background-color: #f5f5f5;
    min-height: 100vh;
    padding: 24rpx $space-page 60rpx;
    box-sizing: border-box;
  }

  .appoint-card {
    padding: 24rpx;
    margin-bottom: 20rpx;
  }

  .card-head {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 16rpx;
  }

  .card-title {
    font-size: 30rpx;
    font-weight: 600;
    color: var(--ui-TC);
  }

  .card-status {
    font-size: 24rpx;
    padding: 4rpx 16rpx;
    border-radius: $round-pill;
    background-color: #f5f5f5;
    color: var(--ui-TC-2);
  }

  .status-1 {
    background-color: #fdf3e3;
    color: #c9881a;
  }

  .status-2 {
    background-color: #e8f5ee;
    color: #2f9e5b;
  }

  .status-3 {
    background-color: #f2f2f2;
    color: #999999;
  }

  .card-row {
    display: flex;
    align-items: flex-start;
    margin-bottom: 10rpx;
  }

  .row-label {
    width: 100rpx;
    flex-shrink: 0;
    font-size: 26rpx;
    color: var(--ui-TC-3);
  }

  .row-value {
    flex: 1;
    font-size: 26rpx;
    color: var(--ui-TC);
    line-height: 38rpx;
    word-break: break-all;
  }

  .card-time {
    margin-top: 12rpx;
    font-size: 22rpx;
    color: var(--ui-TC-3);
    text-align: right;
  }
</style>
