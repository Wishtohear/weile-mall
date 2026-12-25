<template>
  <s-layout :title="title" :bgStyle="{ color: '#ffffff' }">
    <view class="apply-page">
      <view class="type-tabs">
        <view
          class="type-tab"
          :class="{ active: state.applyType === 1 }"
          @tap="state.applyType = 1"
        >
          企业会员
        </view>
        <view
          class="type-tab"
          :class="{ active: state.applyType === 2 }"
          @tap="state.applyType = 2"
        >
          门店会员
        </view>
        <view
          class="type-tab"
          :class="{ active: state.applyType === 3 }"
          @tap="state.applyType = 3"
        >
          成为代理
        </view>
      </view>

      <view class="form-card wl-card">
        <view class="form-row" v-if="state.applyType === 1">
          <text class="form-label">企业名称</text>
          <input
            class="form-input"
            v-model="state.form.companyName"
            placeholder="请输入企业名称"
            placeholder-class="form-placeholder"
          />
        </view>
        <view class="form-row" v-if="state.applyType === 2">
          <text class="form-label">门店名称</text>
          <input
            class="form-input"
            v-model="state.form.storeName"
            placeholder="请输入门店名称"
            placeholder-class="form-placeholder"
          />
        </view>
        <view class="form-row">
          <text class="form-label">联系人</text>
          <input
            class="form-input"
            v-model="state.form.contactName"
            placeholder="请输入联系人姓名"
            placeholder-class="form-placeholder"
          />
        </view>
        <view class="form-row">
          <text class="form-label">联系电话</text>
          <input
            class="form-input"
            v-model="state.form.contactPhone"
            type="number"
            maxlength="11"
            placeholder="请输入联系电话"
            placeholder-class="form-placeholder"
          />
        </view>
        <view class="form-row wl-tap" @tap="openRegion">
          <text class="form-label">地区</text>
          <input
            class="form-input"
            v-model="state.form.region"
            disabled
            placeholder="请选择所在地区"
            placeholder-class="form-placeholder"
          />
        </view>
        <view class="form-row">
          <text class="form-label">详细地址</text>
          <input
            class="form-input"
            v-model="state.form.address"
            placeholder="请输入详细地址"
            placeholder-class="form-placeholder"
          />
        </view>
        <view class="form-row form-row-remark">
          <text class="form-label">申请说明</text>
          <textarea
            class="form-textarea"
            v-model="state.form.remark"
            placeholder="选填，可说明您的需求"
            placeholder-class="form-placeholder"
            maxlength="200"
          />
        </view>
      </view>

      <button class="ss-reset-button submit-btn" :loading="state.submitting" @tap="onSubmit">
        提交申请
      </button>

      <!-- 我的申请记录 -->
      <view class="my-apply" v-if="state.myList.length">
        <view class="my-apply-title">我的申请记录</view>
        <view class="my-apply-card wl-card" v-for="it in state.myList" :key="it.id">
          <view class="my-apply-head">
            <text class="my-apply-type">{{ applyTypeText(it.applyType) }}</text>
            <text class="my-apply-status" :class="'status-' + (it.auditStatus || 0)">
              {{ auditStatusText(it.auditStatus) }}
            </text>
          </view>
          <view class="my-apply-body" v-if="it.auditRemark">{{ it.auditRemark }}</view>
          <view class="my-apply-time">{{ it.createTime }}</view>
        </view>
      </view>
    </view>

    <su-region-picker
      :show="state.showRegion"
      :area-data="state.areaData"
      @cancel="state.showRegion = false"
      @confirm="onRegionConfirm"
    ></su-region-picker>
  </s-layout>
</template>

<script setup>
  /**
   * 会员申请（S5 任务 5.10）：企业会员 / 门店会员 / 成为代理
   *
   * 接口：
   *   - POST /h5/member/apply/submit（applyType 1企业 2门店 3代理）
   *   - GET /h5/member/apply/my
   */
  import { computed, reactive } from 'vue';
  import { onLoad } from '@dcloudio/uni-app';
  import sheep from '@/sheep';

  const state = reactive({
    applyType: 1,
    submitting: false,
    showRegion: false,
    myList: [],
    // 地区数据（D05）：直接把数据传给选择器，避免组件内部一次性快照拿到空值
    areaData: [],
    form: {
      companyName: '',
      storeName: '',
      contactName: '',
      contactPhone: '',
      region: '',
      address: '',
      remark: '',
    },
  });

  const title = computed(() => {
    if (state.applyType === 2) return '门店会员申请';
    if (state.applyType === 3) return '成为代理';
    return '企业会员申请';
  });

  function applyTypeText(t) {
    if (Number(t) === 2) return '门店会员';
    if (Number(t) === 3) return '成为代理';
    return '企业会员';
  }

  function auditStatusText(s) {
    if (Number(s) === 1) return '已通过';
    if (Number(s) === 2) return '已拒绝';
    return '审核中';
  }

  async function loadMyApply() {
    try {
      const res = await sheep.$api.memberExtra.apply.my({ page: 0, size: 10 });
      const { ok, data } = sheep.$helper.unwrap(res);
      if (ok && data) {
        state.myList = Array.isArray(data.content) ? data.content : [];
      }
    } catch (e) {
      // 忽略
    }
  }

  async function ensureAreaData() {
    const cached = uni.getStorageSync('areaData');
    if (cached && cached.length) {
      state.areaData = cached;
      return true;
    }
    try {
      const res = await sheep.$api.data.area();
      const { ok, data } = sheep.$helper.unwrap(res);
      if (ok && Array.isArray(data) && data.length) {
        state.areaData = data;
        uni.setStorageSync('areaData', data);
        return true;
      }
    } catch (e) {
      // 忽略
    }
    return false;
  }

  async function openRegion() {
    const ok = await ensureAreaData();
    if (!ok) {
      sheep.$helper.toast('地区数据加载失败，请稍后重试');
      return;
    }
    state.showRegion = true;
  }

  function onRegionConfirm(e) {
    if (e && e.province_name) {
      state.form.region = `${e.province_name}${e.city_name || ''}${e.district_name || ''}`;
    }
    state.showRegion = false;
  }

  function validate() {
    const f = state.form;
    if (state.applyType === 1 && !f.companyName.trim()) {
      sheep.$helper.toast('请输入企业名称');
      return false;
    }
    if (state.applyType === 2 && !f.storeName.trim()) {
      sheep.$helper.toast('请输入门店名称');
      return false;
    }
    if (!f.contactName.trim()) {
      sheep.$helper.toast('请输入联系人姓名');
      return false;
    }
    if (!f.contactPhone || !/^1\d{10}$/.test(f.contactPhone)) {
      sheep.$helper.toast('请输入正确的联系电话');
      return false;
    }
    return true;
  }

  async function onSubmit() {
    if (state.submitting) return;
    if (!validate()) return;
    state.submitting = true;
    try {
      const res = await sheep.$api.memberExtra.apply.submit({
        applyType: state.applyType,
        companyName: state.form.companyName.trim(),
        storeName: state.form.storeName.trim(),
        contactName: state.form.contactName.trim(),
        contactPhone: state.form.contactPhone,
        region: state.form.region,
        address: state.form.address.trim(),
        remark: state.form.remark.trim(),
      });
      const { ok, msg } = sheep.$helper.unwrap(res);
      if (!ok) {
        sheep.$helper.toast(msg || '提交失败，请重试');
        return;
      }
      uni.showToast({ title: '申请已提交，请等待审核', icon: 'none' });
      loadMyApply();
    } catch (e) {
      sheep.$helper.toast('提交失败，请检查网络后重试');
    } finally {
      state.submitting = false;
    }
  }

  onLoad((options) => {
    if (options && options.applyType) {
      state.applyType = Number(options.applyType) || 1;
    }
    loadMyApply();
  });
</script>

<style lang="scss" scoped>
  .apply-page {
    background-color: var(--ui-BG);
    padding: 20rpx $space-page 60rpx;
    box-sizing: border-box;
    min-height: 100vh;
  }

  .type-tabs {
    display: flex;
    margin-bottom: 20rpx;
    padding: 8rpx;
    background-color: #f5f5f5;
    border-radius: $radius-card;

    .type-tab {
      flex: 1;
      height: 68rpx;
      line-height: 68rpx;
      text-align: center;
      font-size: 26rpx;
      color: var(--ui-TC-2);
      border-radius: $radius-card;

      &.active {
        background-color: var(--ui-TC);
        color: #ffffff;
        font-weight: 600;
      }
    }
  }

  .form-card {
    padding: 0 24rpx;
  }

  .form-row {
    display: flex;
    align-items: center;
    min-height: 104rpx;
    border-bottom: 1rpx solid #eeeeee;

    &:last-child {
      border-bottom: none;
    }
  }

  .form-row-remark {
    align-items: flex-start;
    padding: 20rpx 0;
  }

  .form-label {
    width: 140rpx;
    flex-shrink: 0;
    font-size: 28rpx;
    color: var(--ui-TC);
  }

  .form-input {
    flex: 1;
    height: 104rpx;
    font-size: 28rpx;
    color: var(--ui-TC);
  }

  .form-textarea {
    flex: 1;
    height: 140rpx;
    font-size: 28rpx;
    color: var(--ui-TC);
    line-height: 40rpx;
  }

  .form-placeholder {
    color: #cccccc;
    font-size: 26rpx;
  }

  .submit-btn {
    margin-top: 32rpx;
    width: 100%;
    height: 88rpx;
    line-height: 88rpx;
    border-radius: $round-pill;
    background-color: var(--ui-TC);
    color: #ffffff;
    font-size: 30rpx;
    font-weight: 600;
  }

  .my-apply {
    margin-top: 48rpx;
  }

  .my-apply-title {
    font-size: 28rpx;
    font-weight: 600;
    color: var(--ui-TC);
    margin-bottom: 16rpx;
  }

  .my-apply-card {
    padding: 20rpx 24rpx;
    margin-bottom: 16rpx;
  }

  .my-apply-head {
    display: flex;
    align-items: center;
    justify-content: space-between;
  }

  .my-apply-type {
    font-size: 28rpx;
    color: var(--ui-TC);
  }

  .my-apply-status {
    font-size: 24rpx;
    color: var(--ui-TC-2);
  }

  .status-1 {
    color: #2f9e5b;
  }

  .status-2 {
    color: #e1251b;
  }

  .my-apply-body {
    margin-top: 10rpx;
    font-size: 24rpx;
    color: var(--ui-TC-2);
    line-height: 36rpx;
  }

  .my-apply-time {
    margin-top: 10rpx;
    font-size: 22rpx;
    color: var(--ui-TC-3);
  }
</style>
