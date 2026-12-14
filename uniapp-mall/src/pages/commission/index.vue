<!-- 分销中心  -->
<template>
  <s-layout navbar="inner" class="index-wrap" title="分销中心" :bgStyle="bgStyle">
    <!-- 分销商信息 -->
    <commission-info />
    <!-- 账户信息 -->
    <account-info />
    <!-- 菜单栏 -->
    <commission-menu />
    <!-- 分销记录 -->
    <commission-log />
    <!-- 弹框 -->
    <commission-condition :error="state.error" :errorData="state.errorData" />

    <!-- 权限 -->
    <commission-auth :error="state.error" @getAgentInfo="getAgentInfo" />
  </s-layout>
</template>

<script setup>
  import sheep from '@/sheep';
  import { onShow } from '@dcloudio/uni-app';
  import { computed, reactive } from 'vue';
  import commissionInfo from './components/commission-info.vue';
  import accountInfo from './components/account-info.vue';
  import commissionLog from './components/commission-log.vue';
  import commissionMenu from './components/commission-menu.vue';
  import commissionAuth from './components/commission-auth.vue';
  import commissionCondition from './components/commission-condition.vue';

  const state = reactive({
    error: 0,
    errorData: {},
    config: {
      background: '/storage/default/20220704/29ac76a3c9d0d983200d612e45a052ca.png',
    },
  });

  const agentInfo = computed(() => sheep.$store('user').agentInfo);

  const bgStyle = {
    color: '#F7D598',
  };

  async function getAgentInfo() {
    const { error, data } = await sheep.$store('user').getAgentInfo();
    if (error !== 0) {
      state.error = error;
      state.errorData = data;
      return;
    }
    // S6 任务 6.2：根据分销商状态给出引导弹窗（未申请/待审/冻结/拒绝）
    // 后端 `status`：-1未申请 0待审 1正常 2冻结 3拒绝
    const status = data && data.status !== undefined && data.status !== null ? Number(data.status) : 1;
    if (status === 1) {
      state.error = 0;
      state.errorData = {};
      return;
    }
    if (status === -1) {
      state.error = 103; // 待完善信息 → 按钮去「申请」页
    } else if (status === 0) {
      state.error = 104; // 正在审核中
    } else if (status === 2) {
      state.error = 107; // 已冻结
    } else if (status === 3) {
      state.error = 105; // 被拒绝 → 去「重新申请」
    }
    state.errorData = data || {};
  }
  onShow(() => {
    getAgentInfo();
  });
</script>

<style lang="scss" scoped>
  :deep(.page-main) {
    background-size: 100% 100% !important;
  }
</style>
