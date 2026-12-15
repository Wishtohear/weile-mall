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
        <view class="ss-flex ss-m-t-30">
          <button class="ss-reset-button withdraw-btn" @tap="goWithdraw">申请提现</button>
          <button class="ss-reset-button withdraw-btn ss-m-l-20" @tap="openTransfer">转余额</button>
        </view>
      </view>
    </view>

    <!-- 佣金转余额弹层 -->
    <su-popup :show="state.showTransfer" type="bottom" round="20" @close="state.showTransfer = false" showClose>
      <view class="ss-p-x-20 ss-p-y-30">
        <view class="transfer-title ss-m-b-10 ss-m-l-20">佣金转余额</view>
        <view class="transfer-tip ss-m-b-30 ss-m-l-20">
          可转金额 {{ availableAmount }} 元，转入后可在钱包余额中查看
        </view>
        <view class="ss-flex ss-col-center border-bottom ss-m-b-30 ss-m-x-20 transfer-input-row">
          <text class="transfer-unit">￥</text>
          <input
            v-model="state.transferAmount"
            class="ss-flex-1 transfer-input"
            type="digit"
            placeholder="请输入转入金额"
          />
        </view>
        <button
          class="ss-reset-button withdraw-btn transfer-btn"
          :disabled="state.transferring"
          @tap="confirmTransfer"
        >{{ state.transferring ? '转入中…' : '确认转入' }}</button>
      </view>
    </su-popup>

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
    showTransfer: false,
    transferAmount: '',
    transferring: false,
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

  function openTransfer() {
    state.transferAmount = '';
    state.showTransfer = true;
  }

  async function confirmTransfer() {
    const amount = Number(state.transferAmount);
    if (!amount || amount <= 0) {
      sheep.$helper.toast('请输入正确的转入金额');
      return;
    }
    if (amount > Number(availableAmount.value)) {
      sheep.$helper.toast('转入金额不能超过可提现佣金');
      return;
    }
    if (state.transferring) return;
    state.transferring = true;
    try {
      const res = await sheep.$api.commission.transfer({ amount });
      const { ok, msg } = sheep.$helper.unwrap(res);
      if (!ok) {
        sheep.$helper.toast(msg || '转入失败，请稍后重试');
        return;
      }
      state.showTransfer = false;
      sheep.$helper.toast('已转入钱包余额');
      sheep.$store('user').getAgentInfo();
      sheep.$store('user').getInfo();
      reload();
    } catch (e) {
      sheep.$helper.toast('转入失败，请检查网络后重试');
    } finally {
      state.transferring = false;
    }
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

  .transfer-title {
    font-size: 32rpx;
    font-weight: 600;
    color: #333333;
  }

  .transfer-tip {
    font-size: 24rpx;
    color: #999999;
  }

  .transfer-input-row {
    height: 100rpx;
  }

  .transfer-unit {
    font-size: 44rpx;
    color: #333333;
    margin-right: 12rpx;
  }

  .transfer-input {
    font-size: 36rpx;
    color: #333333;
  }

  .transfer-btn {
    width: 100%;
    height: 80rpx;
    line-height: 80rpx;
    border-radius: 40rpx;
    background-color: var(--ui-BG-Main);
    color: #ffffff;
    font-size: 28rpx;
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
