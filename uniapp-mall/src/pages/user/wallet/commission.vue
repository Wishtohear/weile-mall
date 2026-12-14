<template>
  <s-layout class="wallet-wrap" title="佣金明细">
    <!-- 汇总卡片 -->
    <view class="header-box ss-flex ss-row-center ss-col-center">
      <view class="card-box summary-card">
        <view class="card-head ss-flex ss-col-center">
          <view class="card-title ss-m-r-10">可提现佣金（元）</view>
        </view>
        <view class="money-num">{{ availableAmount }}</view>
        <view class="ss-flex ss-m-t-30">
          <view class="summary-item">
            <view class="summary-title">累计佣金</view>
            <view class="summary-num">{{ agentInfo.total_income || '0.00' }}</view>
          </view>
          <view class="summary-item ss-m-l-60">
            <view class="summary-title">冻结中</view>
            <view class="summary-num">{{ agentInfo.frozen_commission || '0.00' }}</view>
          </view>
          <view class="summary-item ss-m-l-60">
            <view class="summary-title">已结算</view>
            <view class="summary-num">{{ agentInfo.settled_commission || '0.00' }}</view>
          </view>
        </view>
        <button class="ss-reset-button withdraw-btn ss-m-t-30" @tap="goWithdraw">申请提现</button>
      </view>
    </view>

    <!-- 记录列表 -->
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
      text="暂无佣金记录"
    />
    <view v-else>
      <view class="wallet-list ss-flex" v-for="item in state.list" :key="item.id">
        <view class="list-content">
          <view class="title-box ss-flex ss-row-between ss-m-b-10">
            <text class="title ss-line-1">{{ item.remark || item.status_text || '佣金记录' }}</text>
            <view class="money">
              <text class="add">+{{ item.amount }}</text>
            </view>
          </view>
          <view class="title-box ss-flex ss-row-between">
            <text class="time">{{ item.create_time }}</text>
            <text class="status-text">{{ item.status_text }}</text>
          </view>
        </view>
      </view>
      <uni-load-more
        :status="state.loadStatus"
        :content-text="{
          contentdown: '上拉加载更多',
          contentrefresh: '加载中…',
          contentnomore: '没有更多了',
        }"
        @tap="loadmore"
      />
    </view>
  </s-layout>
</template>

<script setup>
  /**
   * 佣金明细（S7 回归修复）
   *
   * 后端接口（真实）：
   *   - GET /h5/commission/log   佣金流水（remark / amount / status_text / create_time）
   *   - GET /h5/commission/agent 汇总（total_income / frozen_commission / settled_commission / commission）
   *
   * S7 回归：原页面调 /user/api/walletLog（后端不存在 → 404），改为接真实佣金流水接口。
   */
  import { computed, reactive } from 'vue';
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

  const agentInfo = computed(() => sheep.$store('user').agentInfo || {});
  const availableAmount = computed(() => {
    const v = agentInfo.value.commission;
    return Number(v === undefined || v === null ? 0 : v).toFixed(2);
  });

  async function loadList(reset = false) {
    if (state.loading) return;
    state.loading = true;
    state.error = '';
    if (reset) {
      state.page = 0;
      state.list = [];
    }
    try {
      const res = await sheep.$api.commission.log({
        page: state.page,
        size: PAGE_SIZE,
      });
      const paged = sheep.$helper.normalizePage(res);
      state.list = reset ? paged.list : state.list.concat(paged.list);
      state.totalPages = paged.lastPage;
      state.loadStatus = state.page + 1 < state.totalPages ? 'more' : 'noMore';
    } catch (e) {
      state.error = '佣金明细加载失败，请重试';
    } finally {
      state.loading = false;
    }
  }

  function reload() {
    loadList(true);
  }

  function loadmore() {
    if (state.loadStatus !== 'more' || state.loading) return;
    state.page += 1;
    loadList();
  }

  function goWithdraw() {
    sheep.$router.go('/pages/pay/withdraw');
  }

  onLoad(() => {
    loadList(true);
    sheep.$store('user').getAgentInfo();
  });

  onShow(() => {
    sheep.$store('user').getAgentInfo();
  });

  onReachBottom(() => loadmore());
</script>

<style lang="scss" scoped>
  .loading {
    padding-top: 120rpx;
  }

  .header-box {
    background-color: #ffffff;
    padding: 30rpx;

    .card-box {
      width: 100%;
      padding: 40rpx;
      border-radius: 30rpx;
      box-sizing: border-box;
      background: linear-gradient(135deg, #2b2b2b 0%, #4a4a4a 100%);
      color: #ffffff;
    }

    .card-head {
      color: #ffffff;
      font-size: 24rpx;
    }

    .money-num {
      margin-top: 20rpx;
      font-size: 56rpx;
      font-weight: 600;
      color: #ffffff;
      font-family: OPPOSANS;
    }

    .summary-title {
      font-size: 22rpx;
      color: rgba(255, 255, 255, 0.7);
      margin-bottom: 12rpx;
    }

    .summary-num {
      font-size: 28rpx;
      font-weight: 500;
      color: #ffffff;
    }

    .withdraw-btn {
      width: 200rpx;
      height: 60rpx;
      line-height: 60rpx;
      border-radius: 30rpx;
      font-size: 24rpx;
      font-weight: 500;
      background-color: #ffffff;
      color: #1a1a1a;
    }
  }

  .wallet-list {
    padding: 26rpx 30rpx;
    background-color: #ffffff;
    border-bottom: 1rpx solid #f5f5f5;

    .list-content {
      flex: 1;

      .title {
        font-size: 28rpx;
        color: #333333;
        width: 440rpx;
      }

      .time {
        color: #999999;
        font-size: 22rpx;
      }

      .status-text {
        color: var(--ui-BG-Main);
        font-size: 22rpx;
      }
    }

    .money {
      font-size: 28rpx;
      font-weight: bold;
      font-family: OPPOSANS;

      .add {
        color: #e1251b;
      }
    }
  }
</style>
