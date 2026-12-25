<template>
  <s-layout
    title="预约申请"
    navbar="normal"
    :showHeaderButton="true"
    :bgStyle="{ color: '#ffffff' }"
  >
    <view class="appoint-page">
      <!-- 页内大标题（参考图 S18：居中灰绿色大标题） -->
      <view class="page-title">预约申请</view>

      <!-- 表单（参考图 S18：直接铺在页面背景上，无卡片边框，仅下划线分隔） -->
      <view class="form-card">
        <view class="form-row">
          <text class="form-label">姓名</text>
          <input
            class="form-input"
            v-model="state.form.contactName"
            placeholder="请输入您的姓名"
            placeholder-class="form-placeholder"
            maxlength="20"
          />
        </view>
        <view class="form-row">
          <text class="form-label">电话</text>
          <input
            class="form-input"
            v-model="state.form.contactPhone"
            type="number"
            placeholder="请输入您的手机号码"
            placeholder-class="form-placeholder"
            maxlength="11"
          />
        </view>
        <view class="form-row wl-tap" @tap="openRegion">
          <text class="form-label">地区</text>
          <input
            class="form-input"
            v-model="state.form.region"
            disabled
            placeholder="请输入您所在地区"
            placeholder-class="form-placeholder"
          />
        </view>
        <view class="form-row form-row-address">
          <text class="form-label">地址</text>
          <input
            class="form-input"
            v-model="state.form.address"
            placeholder="详细地址，便于上门服务"
            placeholder-class="form-placeholder"
          />
        </view>
      </view>

      <view class="privacy-text">仅作为设计沟通时使用，不会对外泄露。</view>

      <button
        class="ss-reset-button submit-btn"
        :loading="state.submitting"
        @tap="onSubmit"
      >
        提 交
      </button>

      <!-- 营销长图区（后台可配置，未配置则不渲染，避免无意义占位） -->
      <view v-if="state.promoImage" class="promo-section">
        <image class="promo-img" :src="state.promoImage" mode="widthFix" />
      </view>
      <view v-else class="promo-section reason-card wl-card">
        <view class="reason-title">预约设计上门</view>
        <view class="reason-desc">
          填写信息后，我们的顾问会在工作时间内与您联系，为您提供免费的空间饰面设计建议。
        </view>
      </view>
    </view>

    <!-- 省市区选择 -->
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
   * 预约申请（S5 任务 5.7）
   *
   * 接口：POST /h5/appointment/create（S2 已上线，bizType 强制为 2）
   * 入参：{ contactName, contactPhone, region, address, content, productId? }
   *
   * 校验：姓名/电话/地区/地址必填，手机号 11 位格式校验（不静默失败）。
   * 省市区：复用 su-region-picker（areaData 从 /h5/area 拉取并缓存）。
   */
  import { computed, reactive } from 'vue';
  import { onLoad } from '@dcloudio/uni-app';
  import sheep from '@/sheep';

  const state = reactive({
    submitting: false,
    showRegion: false,
    promoImage: '',
    // 地区数据（D05）：直接把数据传给选择器，避免组件内部一次性快照拿到空值
    areaData: [],
    form: {
      contactName: '',
      contactPhone: '',
      region: '',
      address: '',
      content: '',
      productId: '',
      productName: '',
    },
  });

  // 营销长图从配置读取（无配置不占位）
  const promoKey = 'mall.appointmentPromo';

  async function loadPromoImage() {
    try {
      const res = await sheep.$api.data.getSysConfig({ configKey: promoKey });
      const { ok, data } = sheep.$helper.unwrap(res);
      // 配置值可能是完整 URL 或对象存储 key，统一走 cdn 解析（http 原样返回）
      if (ok && data) state.promoImage = sheep.$url.cdn(String(data));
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

  const openRegion = async () => {
    const ok = await ensureAreaData();
    if (!ok) {
      sheep.$helper.toast('地区数据加载失败，请稍后重试');
      return;
    }
    state.showRegion = true;
  };

  function onRegionConfirm(e) {
    if (e && e.province_name) {
      state.form.region = `${e.province_name}${e.city_name || ''}${e.district_name || ''}`;
    }
    state.showRegion = false;
  }

  function validate() {
    const f = state.form;
    if (!f.contactName || !f.contactName.trim()) {
      sheep.$helper.toast('请输入您的姓名');
      return false;
    }
    if (!f.contactPhone) {
      sheep.$helper.toast('请输入您的手机号码');
      return false;
    }
    if (!/^1\d{10}$/.test(f.contactPhone)) {
      sheep.$helper.toast('手机号格式不正确');
      return false;
    }
    if (!f.region) {
      sheep.$helper.toast('请选择您所在地区');
      return false;
    }
    if (!f.address || !f.address.trim()) {
      sheep.$helper.toast('请输入详细地址');
      return false;
    }
    return true;
  }

  async function onSubmit() {
    if (state.submitting) return;
    if (!validate()) return;
    const userStore = sheep.$store('user');
    if (!userStore.isLogin) {
      sheep.$helper.toast('请先登录');
      return;
    }
    state.submitting = true;
    try {
      const payload = {
        contactName: state.form.contactName.trim(),
        contactPhone: state.form.contactPhone,
        region: state.form.region,
        address: state.form.address.trim(),
        content: state.form.content || '',
      };
      if (state.form.productId) {
        payload.content = `${payload.content}（意向产品：${state.form.productName || state.form.productId}）`.trim();
      }
      const res = await sheep.$api.memberExtra.appointment.create(payload);
      const { ok, msg } = sheep.$helper.unwrap(res);
      if (!ok) {
        sheep.$helper.toast(msg || '提交失败，请重试');
        return;
      }
      uni.showToast({ title: '预约已提交，我们会尽快与您联系', icon: 'none' });
      setTimeout(() => {
        sheep.$router.back();
      }, 1200);
    } catch (e) {
      sheep.$helper.toast('提交失败，请检查网络后重试');
    } finally {
      state.submitting = false;
    }
  }

  onLoad((options) => {
    if (options && options.productId) {
      state.form.productId = options.productId;
      if (options.productName) {
        state.form.productName = decodeURIComponent(options.productName);
      }
    }
    loadPromoImage();
  });
</script>

<style lang="scss" scoped>
  .appoint-page {
    background-color: var(--ui-BG);
    padding: 20rpx $space-page 60rpx;
    box-sizing: border-box;
    min-height: 100vh;
  }

  /* 参考图 S18：居中灰绿色大标题 */
  .page-title {
    margin: 24rpx 0 40rpx;
    text-align: center;
    font-size: 43rpx;
    font-weight: 600;
    color: #8b9e8f;
    line-height: 60rpx;
  }

  /* 参考图 S18：表单无卡片、无边框，仅行间下划线 */
  .form-card {
    padding: 0;
    background-color: transparent;
    border: none;
    border-radius: 0;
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

  .form-label {
    width: 120rpx;
    flex-shrink: 0;
    font-size: 23rpx;
    font-weight: 400;
    color: var(--ui-TC);
  }

  .form-input {
    flex: 1;
    font-size: 26rpx;
    color: var(--ui-TC);
    height: 104rpx;
  }

  .form-placeholder {
    color: #cccccc;
    font-size: 23rpx;
  }

  /* 参考图 S18：隐私说明居中 */
  .privacy-text {
    margin: 24rpx 8rpx;
    font-size: 22rpx;
    color: #8b9e8f;
    text-align: center;
  }

  /* 参考图 S18：提交按钮居中、通栏约 49% */
  .submit-btn {
    display: block;
    margin: 40rpx auto 0;
    width: 49%;
    height: 88rpx;
    line-height: 88rpx;
    border-radius: $round-pill;
    background-color: $color-accent-cta;
    color: #ffffff;
    font-size: 32rpx;
    font-weight: 600;
    letter-spacing: 4rpx;
  }

  .promo-section {
    margin-top: 40rpx;
  }

  .promo-img {
    width: 100%;
    display: block;
    border-radius: $radius-card;
  }

  .reason-card {
    padding: 32rpx;
  }

  .reason-title {
    font-size: 32rpx;
    font-weight: 600;
    color: var(--ui-TC);
  }

  .reason-desc {
    margin-top: 12rpx;
    font-size: 26rpx;
    color: var(--ui-TC-2);
    line-height: 40rpx;
  }
</style>
