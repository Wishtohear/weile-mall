<template>
  <s-layout class="widthdraw-log-wrap" title="提现记录">
    <view v-if="state.loading && state.pagination.data.length === 0" class="loading">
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
    <!-- 记录卡片 -->
    <view v-else class="wallet-log-box ss-p-b-30">
      <view class="log-list" v-for="item in state.pagination.data" :key="item.id">
        <view class="head ss-flex ss-col-center ss-row-between">
          <view class="title">{{ channelText(item.channel) }}</view>
          <view class="num" :class="statusClass(item.status)">{{ item.amount }}元</view>
        </view>
        <view class="status-box item ss-flex ss-col-center ss-row-between">
          <view class="item-title">申请状态</view>
          <view class="status-text" :class="statusClass(item.status)">
            {{ statusText(item.status) }}
          </view>
        </view>
        <view class="time-box item ss-flex ss-col-center ss-row-between">
          <text class="item-title">账户信息</text>
          <view class="time ss-ellipsis-1">{{ item.accountInfo || '--' }}</view>
        </view>
        <view class="time-box item ss-flex ss-col-center ss-row-between" v-if="item.auditRemark">
          <text class="item-title">审核备注</text>
          <view class="time ss-ellipsis-1">{{ item.auditRemark }}</view>
        </view>
        <view class="time-box item ss-flex ss-col-center ss-row-between" v-if="item.payNo">
          <text class="item-title">打款单号</text>
          <view class="time">{{ item.payNo }}</view>
        </view>
        <view class="time-box item ss-flex ss-col-center ss-row-between">
          <text class="item-title">手续费</text>
          <view class="time">{{ item.fee }}元（实到 {{ item.realAmount }}元）</view>
        </view>
        <view class="time-box item ss-flex ss-col-center ss-row-between">
          <text class="item-title">申请时间</text>
          <view class="time">{{ item.createTime }}</view>
        </view>
      </view>
    </view>
    <s-empty
      v-if="!state.loading && !state.error && state.pagination.total === 0"
      icon="/static/comment-empty.png"
      text="暂无提现记录"
    ></s-empty>
    <uni-load-more
      v-if="state.pagination.total > 0"
      :status="state.loadStatus"
      :content-text="{
        contentdown: '上拉加载更多',
        contentrefresh: '加载中…',
        contentnomore: '没有更多了',
      }"
      @tap="loadmore"
    />
  </s-layout>
</template>

<script setup>
  /**
   * 提现记录（S6 任务 6.6 / S7 回归修复）
   *
   * 接口：GET /h5/withdraw（Spring Data Page）
   * 字段：id / amount / fee / realAmount / channel / accountInfo / status /
   *       auditRemark / payNo / payTime / createTime
   * 状态：0待审 1已通过(打款中) 2已打款 3拒绝
   */
  import { reactive } from 'vue';
  import sheep from '@/sheep';
  import { onLoad, onShow, onReachBottom } from '@dcloudio/uni-app';
  import _ from 'lodash';

  const PAGE_SIZE = 10;

  const state = reactive({
    loading: false,
    error: '',
    pagination: {
      data: [],
      current_page: 1,
      total: 0,
      last_page: 1,
    },
    loadStatus: 'more',
  });

  function channelText(channel) {
    if (Number(channel) === 2) return '提现至银行卡';
    if (Number(channel) === 3) return '提现至支付宝';
    return '提现至微信零钱';
  }

  function statusText(status) {
    if (Number(status) === 1) return '已通过（打款中）';
    if (Number(status) === 2) return '已打款';
    if (Number(status) === 3) return '已拒绝';
    return '待审核';
  }

  function statusClass(status) {
    if (Number(status) === 3) return 'danger-color';
    if (Number(status) === 2) return 'success-color';
    return 'warning-color';
  }

  async function getList(page = 1, reset = false) {
    if (state.loading) return;
    state.loading = true;
    state.error = '';
    if (reset) {
      state.pagination = { data: [], current_page: 1, total: 0, last_page: 1 };
    }
    try {
      const res = await sheep.$api.pay.withdraw.list({
        page: page - 1,
        size: PAGE_SIZE,
      });
      const paged = sheep.$helper.normalizePage(res);
      const list = reset ? paged.list : _.concat(state.pagination.data, paged.list);
      state.pagination = {
        data: list,
        current_page: paged.currentPage,
        total: paged.total,
        last_page: paged.lastPage,
      };
      state.loadStatus = state.pagination.current_page < state.pagination.last_page ? 'more' : 'noMore';
    } catch (e) {
      state.error = '提现记录加载失败，请重试';
    } finally {
      state.loading = false;
    }
  }

  function reload() {
    getList(1, true);
  }

  function loadmore() {
    if (state.loadStatus !== 'more') return;
    getList(state.pagination.current_page + 1);
  }

  onLoad(() => getList(1, true));
  onShow(() => {
    if (state.pagination.data.length > 0) getList(1, true);
  });
  onReachBottom(() => loadmore());
</script>

<style lang="scss" scoped>
  .loading {
    padding-top: 120rpx;
  }

  // 记录卡片
  .log-list {
    min-height: 213rpx;
    background: $white;
    margin-bottom: 10rpx;
    padding-bottom: 10rpx;

    .head {
      padding: 0 35rpx;
      height: 80rpx;
      border-bottom: 1rpx solid $gray-e;
      margin-bottom: 20rpx;

      .title {
        font-size: 28rpx;
        font-weight: 500;
        color: $dark-3;
      }

      .num {
        font-size: 28rpx;
        font-weight: 500;
      }
    }

    .item {
      padding: 0 30rpx 10rpx;

      .item-title {
        width: 180rpx;
        font-size: 24rpx;
        font-weight: 400;
        color: #666666;
      }

      .status-text {
        font-size: 24rpx;
        font-weight: 500;
      }

      .time {
        font-size: 24rpx;
        font-weight: 400;
        color: #999999;
        text-align: right;
        max-width: 440rpx;
      }
    }
  }
  .warning-color {
    color: #faad14;
  }
  .danger-color {
    color: #ff4d4f;
  }
  .success-color {
    color: #67c23a;
  }
</style>
