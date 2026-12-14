<template>
  <s-layout title="申请提现" class="withdraw-wrap" navbar="inner">
    <view
      class="wallet-num-box ss-flex ss-col-center ss-row-between"
      :style="[
        {
          marginTop: '-' + Number(statusBarHeight + 88) + 'rpx',
          paddingTop: Number(statusBarHeight + 108) + 'rpx',
        },
      ]"
    >
      <view class="">
        <view class="num-title">可提现金额（元）</view>
        <view class="wallet-num">{{ availableAmount }}</view>
      </view>
      <button class="ss-reset-button log-btn" @tap="goLog">提现记录</button>
    </view>

    <!-- 提现输入卡片 -->
    <view class="draw-card">
      <view class="card-title">提现金额</view>
      <view class="input-box ss-flex ss-col-center border-bottom">
        <view class="unit">￥</view>
        <uni-easyinput
          :inputBorder="false"
          class="ss-flex-1 ss-p-l-10"
          v-model="state.amount"
          type="number"
          placeholder="请输入提现金额"
        />
      </view>
      <view class="bank-box ss-flex ss-col-center ss-row-between ss-m-b-30">
        <view class="name">提现至</view>
        <view class="bank-list ss-flex ss-col-center">
          <view
            v-for="it in state.channelList"
            :key="it.value"
            class="channel-item"
            :class="{ active: state.channel === it.value }"
            @tap="state.channel = it.value"
          >
            {{ it.label }}
          </view>
        </view>
      </view>
      <view class="bind-box ss-flex ss-col-center ss-row-between">
        <input
          class="account-input"
          v-model="state.accountInfo"
          :placeholder="accountPlaceholder"
          placeholder-class="input-placeholder"
          maxlength="80"
        />
      </view>
      <button
        class="ss-reset-button save-btn ui-BG-Main-Gradient ui-Shadow-Main"
        :loading="state.submitting"
        @tap="onConfirm"
      >
        确认提现
      </button>
    </view>

    <!-- 提现说明 -->
    <view class="draw-notice">
      <view class="title ss-m-b-30">提现说明</view>
      <view class="draw-list" v-for="(rule, index) in state.rulesList" :key="index">
        {{ index + 1 }}.{{ rule }}
      </view>
    </view>
  </s-layout>
</template>

<script setup>
  /**
   * 申请提现（S6 任务 6.6 / S7 回归修复）
   *
   * 后端接口（真实返回结构，见 H5CommissionController）：
   *   - GET  /h5/withdraw/rules  → AjaxResult.data: { minAmount, availableAmount, feeRate, feeRateText, channels }
   *   - POST /h5/withdraw/apply  → AjaxResult，body: { amount, channel, accountInfo }
   *
   * S7 回归：原页面沿用旧 Shopro 契约（rules.min_amount / accountInfo 账户弹窗调 /user/account），
   * 后端无 /user/account 接口 → 弹窗永远 404。这里改为直接对接真实接口。
   */
  import { computed, reactive, onBeforeMount } from 'vue';
  import sheep from '@/sheep';
  import { onPageScroll } from '@dcloudio/uni-app';

  onPageScroll(() => {});
  const statusBarHeight = sheep.$platform.device.statusBarHeight * 2;

  const state = reactive({
    amount: '',
    channel: 1,
    accountInfo: '',
    submitting: false,
    availableAmount: 0,
    minAmount: 10,
    feeRate: 0.006,
    feeRateText: '0.6%',
    rulesList: [],
    channelList: [
      { label: '微信零钱', value: 1 },
      { label: '银行卡', value: 2 },
      { label: '支付宝', value: 3 },
    ],
  });

  const availableAmount = computed(() => Number(state.availableAmount || 0).toFixed(2));

  const accountPlaceholder = computed(() => {
    if (state.channel === 2) return '请输入开户行 + 银行卡号 + 持卡人';
    if (state.channel === 3) return '请输入支付宝账号 + 真实姓名';
    return '请输入微信零钱收款人真实姓名';
  });

  function buildRulesList() {
    const list = [
      `单次提现金额最低 ${state.minAmount} 元`,
      `每次收取提现手续费 ${state.feeRateText}（实际到账 = 提现金额 − 手续费）`,
      '提现申请提交后由平台审核，审核通过后打款',
      '仅正常状态的分销商可提现，如有疑问请联系客服',
    ];
    state.rulesList = list;
  }

  async function loadRules() {
    try {
      const res = await sheep.$api.pay.withdraw.rules();
      const { ok, data, msg } = sheep.$helper.unwrap(res);
      if (!ok || !data) {
        sheep.$helper.toast(msg || '提现规则加载失败');
        return;
      }
      state.availableAmount = Number(data.availableAmount || 0);
      state.minAmount = Number(data.minAmount || 10);
      state.feeRate = Number(data.feeRate || 0.006);
      state.feeRateText = data.feeRateText || '0.6%';
      buildRulesList();
    } catch (e) {
      sheep.$helper.toast('提现规则加载失败，请稍后重试');
    }
  }

  async function onConfirm() {
    if (state.submitting) return;
    const amount = Number(state.amount);
    if (!amount || amount <= 0) {
      sheep.$helper.toast('请输入正确的提现金额');
      return;
    }
    if (amount < state.minAmount) {
      sheep.$helper.toast(`提现金额不能低于 ${state.minAmount} 元`);
      return;
    }
    if (amount > Number(state.availableAmount || 0)) {
      sheep.$helper.toast(`提现金额不能超过可提现余额（当前 ${availableAmount.value} 元）`);
      return;
    }
    if (!state.accountInfo || !state.accountInfo.trim()) {
      sheep.$helper.toast('请填写收款账户信息');
      return;
    }
    state.submitting = true;
    try {
      const res = await sheep.$api.pay.withdraw.apply({
        amount,
        channel: state.channel,
        accountInfo: state.accountInfo.trim(),
      });
      const { ok, msg } = sheep.$helper.unwrap(res);
      if (!ok) {
        sheep.$helper.toast(msg || '提现申请失败，请稍后重试');
        return;
      }
      uni.showModal({
        title: '操作成功',
        content: '您的提现申请已成功提交',
        cancelText: '继续提现',
        confirmText: '查看记录',
        success: function (r) {
          state.amount = '';
          loadRules();
          if (r.confirm) goLog();
        },
      });
    } catch (e) {
      sheep.$helper.toast('提现申请失败，请检查网络后重试');
    } finally {
      state.submitting = false;
    }
  }

  function goLog() {
    sheep.$router.go('/pages/pay/withdraw-log');
  }

  onBeforeMount(() => {
    loadRules();
  });
</script>

<style lang="scss" scoped>
  :deep() {
    .uni-input-input {
      font-family: OPPOSANS !important;
    }
  }

  .wallet-num-box {
    padding: 0 40rpx 80rpx;
    background: linear-gradient(135deg, #2b2b2b 0%, #4a4a4a 100%);
    border-radius: 0 0 5% 5%;

    .num-title {
      font-size: 26rpx;
      font-weight: 500;
      color: $white;
      margin-bottom: 20rpx;
    }

    .wallet-num {
      font-size: 60rpx;
      font-weight: 500;
      color: $white;
      font-family: OPPOSANS;
    }

    .log-btn {
      width: 170rpx;
      height: 60rpx;
      line-height: 60rpx;
      border: 1rpx solid $white;
      border-radius: 30rpx;
      padding: 0;
      font-size: 26rpx;
      font-weight: 500;
      color: $white;
      background: transparent;
    }
  }

  // 提现输入卡片
  .draw-card {
    background-color: $white;
    border-radius: 20rpx;
    width: 690rpx;
    min-height: 560rpx;
    margin: -60rpx 30rpx 30rpx 30rpx;
    padding: 30rpx;
    position: relative;
    z-index: 3;
    box-sizing: border-box;

    .card-title {
      font-size: 30rpx;
      font-weight: 500;
      margin-bottom: 30rpx;
    }

    .bank-box {
      .name {
        font-size: 28rpx;
        font-weight: 500;
      }

      .bank-list {
        .channel-item {
          margin-left: 16rpx;
          padding: 0 22rpx;
          height: 52rpx;
          line-height: 52rpx;
          border-radius: 26rpx;
          background-color: #f5f5f5;
          font-size: 24rpx;
          color: #666666;

          &.active {
            background-color: var(--ui-BG-Main);
            color: #ffffff;
          }
        }
      }
    }

    .bind-box {
      .account-input {
        flex: 1;
        height: 72rpx;
        font-size: 26rpx;
        color: #333333;
      }

      .input-placeholder {
        color: #bbbbbb;
        font-size: 26rpx;
      }
    }

    .input-box {
      width: 100%;
      height: 100rpx;
      margin-bottom: 40rpx;

      .unit {
        font-size: 48rpx;
        color: #333;
        font-weight: 500;
      }

      :deep(.uni-easyinput__content-input) {
        font-size: 48rpx;
      }
    }

    .save-btn {
      width: 100%;
      height: 86rpx;
      line-height: 86rpx;
      border-radius: 40rpx;
      margin-top: 60rpx;
      font-size: 28rpx;
    }
  }

  // 提现说明
  .draw-notice {
    width: 684rpx;
    background: #ffffff;
    border: 2rpx solid #fffaee;
    border-radius: 20rpx;
    margin: 20rpx 32rpx 0 32rpx;
    padding: 30rpx;
    box-sizing: border-box;

    .title {
      font-weight: 500;
      color: #333333;
      font-size: 30rpx;
    }

    .draw-list {
      font-size: 24rpx;
      color: #999999;
      line-height: 46rpx;
    }
  }
</style>
