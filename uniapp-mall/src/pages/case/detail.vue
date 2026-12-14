<template>
  <view class="video-page">
    <!-- 加载态 -->
    <view v-if="state.loading" class="video-loading">
      <uni-load-more status="loading" :content-text="{ contentrefresh: '加载中…' }" />
    </view>

    <!-- 错误态 -->
    <view v-else-if="state.error" class="video-error">
      <s-empty
        icon="/static/internet-empty.png"
        :text="state.error"
        showAction
        actionText="重新加载"
        @clickAction="loadDetail"
      />
    </view>

    <block v-else-if="state.video">
      <!-- 全屏视频 -->
      <video
        id="videoPlayer"
        class="video-player"
        :src="state.video.videoUrlFull || state.video.videoUrl"
        :poster="state.video.coverUrlFull || state.video.coverUrl"
        :loop="true"
        :controls="false"
        :autoplay="true"
        object-fit="cover"
        @play="onPlay"
        @error="onVideoError"
      ></video>

      <!-- 播放/暂停遮罩 -->
      <view v-if="state.paused" class="video-center-play" @tap="togglePlay">
        <text class="cicon-play-circle"></text>
      </view>

      <!-- 底部文案 + 渐变遮罩 -->
      <view class="video-bottom" v-if="state.video.summary || state.video.title">
        <view class="video-title" v-if="state.video.title">{{ state.video.title }}</view>
        <view class="video-summary ss-line-3" v-if="state.video.summary">
          {{ state.video.summary }}
        </view>
      </view>

      <!-- 右侧互动栏 -->
      <view class="video-tools">
        <view class="tool-item wl-tap" @tap="onShare">
          <text class="cicon-share"></text>
          <text class="tool-text">分享</text>
        </view>
        <view class="tool-item wl-tap" :class="{ active: state.video.liked }" @tap="onLike">
          <text class="cicon-thumb-up"></text>
          <text class="tool-text">{{ state.video.likeCount || 0 }}</text>
        </view>
        <view class="tool-item wl-tap" :class="{ active: state.video.collected }" @tap="onCollect">
          <text class="cicon-favorite"></text>
          <text class="tool-text">{{ state.video.collectCount || 0 }}</text>
        </view>
        <view class="tool-item wl-tap" @tap="onDownload">
          <text class="cicon-cloud-download"></text>
          <text class="tool-text">{{ state.downloading ? '下载中' : '下载' }}</text>
        </view>
        <view class="tool-item wl-tap" @tap="onComment">
          <text class="cicon-comment"></text>
          <text class="tool-text">评论</text>
        </view>
        <view class="tool-item wl-tap" @tap="onWechat">
          <text class="cicon-chat-bubble"></text>
          <text class="tool-text">微信</text>
        </view>
        <view class="tool-item wl-tap" @tap="onPhone">
          <text class="cicon-phone"></text>
          <text class="tool-text">电话</text>
        </view>
        <view class="tool-item tool-home wl-tap" @tap="goHome">
          <text class="tool-text">返回首页</text>
        </view>
      </view>
    </block>

    <!-- 微信/电话弹窗（号码复制） -->
    <su-popup :show="state.showContact" round="10" @close="state.showContact = false">
      <view class="contact-pop">
        <view class="contact-pop-title">{{ state.contactTitle }}</view>
        <view class="contact-pop-value">{{ state.contactValue }}</view>
        <button class="ss-reset-button contact-pop-btn ui-BG-Main" @tap="copyContact">
          复制
        </button>
      </view>
    </su-popup>

    <!-- 会员权益弹窗（非会员点击下载/收藏） -->
    <su-popup :show="state.showVipTip" round="10" @close="state.showVipTip = false">
      <view class="vip-pop">
        <view class="vip-pop-title">提示</view>
        <view class="vip-pop-content">
          会员可下载高清视频，且可获得抖音账号授权，会员可享受一整年的原创短视频更新服务哦。享受会员福利，联系我们，加入会员吧！
        </view>
        <button class="ss-reset-button vip-pop-btn ui-BG-Main" @tap="state.showVipTip = false">
          确定
        </button>
      </view>
    </su-popup>
  </view>
</template>

<script setup>
  /**
   * 视频详情（S5 任务 5.5 + 会员下载）
   *
   * 接口：
   *   - GET /no-auth/video/detail/{id}
   *   - POST /no-auth/video/view/{id} 播放量+1
   *   - POST /h5/video/interaction/{id}?type=1|2 点赞/收藏（需登录）
   *   - GET /h5/video/download/{id} 会员下载（需登录；needVip=1 时校验 level>0）
   *
   * 说明：
   *   - 该页是沉浸式全屏页（s-layout 会自带背景），为全屏竖屏效果直接用原生 view + video
   *   - 8 个按钮全部有真实响应（无静默失败）
   *   - 微信/电话 → 号码复制弹窗（读 mall.companyCard）
   *   - 下载/收藏需会员（needVip=1）且非会员 → 会员权益弹窗；会员可下载并保存到相册
   */
  import { reactive } from 'vue';
  import { onLoad, onShow } from '@dcloudio/uni-app';
  import sheep from '@/sheep';
  import { showShareModal, showAuthModal } from '@/sheep/hooks/useModal';

  const state = reactive({
    loading: true,
    error: '',
    id: 0,
    video: null,
    paused: false,
    downloading: false,
    companyCard: {},
    showContact: false,
    contactTitle: '',
    contactValue: '',
    showVipTip: false,
  });

  function toast(msg) {
    sheep.$helper.toast(msg);
  }

  /**
   * 校验当前登录用户是否为会员（ums_member.level > 0）。
   * @returns {Promise<boolean|null>} null 表示未登录（已弹登录框）
   */
  async function checkMemberIdentity() {
    const userStore = sheep.$store('user');
    if (!userStore.isLogin) {
      showAuthModal('wechatMiniLogin');
      return null;
    }
    try {
      await userStore.getInfo();
    } catch (e) {
      // 拉取失败时按本地缓存判断
    }
    const level = Number((userStore.userInfo && userStore.userInfo.level) || 0);
    return level > 0;
  }

  function togglePlay() {
    const ctx = uni.createVideoContext('videoPlayer');
    if (state.paused) {
      ctx.play();
    } else {
      ctx.pause();
    }
    state.paused = !state.paused;
  }

  function onPlay() {
    state.paused = false;
  }

  function onVideoError() {
    toast('视频加载失败，请检查网络或稍后重试');
  }

  async function loadDetail() {
    state.loading = true;
    state.error = '';
    try {
      const res = await sheep.$api.video.detail(state.id);
      const { ok, data, msg } = sheep.$helper.unwrap(res);
      if (!ok || !data) {
        state.error = msg || '视频不存在或已删除';
        return;
      }
      state.video = data;
      // 播放量 +1（失败不影响展示）
      sheep.$api.video.view(state.id).catch(() => {});
    } catch (e) {
      state.error = '视频加载失败，请重试';
    } finally {
      state.loading = false;
    }
  }

  async function loadCompanyCard() {
    try {
      const res = await sheep.$api.data.getSysConfig({ configKey: 'mall.companyCard' });
      const { ok, data } = sheep.$helper.unwrap(res);
      if (ok && data) {
        state.companyCard = JSON.parse(data);
      }
    } catch (e) {
      // 忽略
    }
  }

  async function onLike() {
    if (!state.video) return;
    try {
      const res = await sheep.$api.video.interaction(state.id, 1);
      const { ok, data, msg } = sheep.$helper.unwrap(res);
      if (!ok) {
        toast(msg || '操作失败');
        return;
      }
      state.video.liked = data.active;
      state.video.likeCount = Math.max(
        0,
        (Number(state.video.likeCount || 0) + (data.active ? 1 : -1)),
      );
    } catch (e) {
      toast('点赞失败，请稍后重试');
    }
  }

  async function onCollect() {
    if (!state.video) return;
    // 收藏视频：needVip=1 且未收藏时，先校验是否为会员，非会员给权益提示
    if (state.video.needVip === 1 && !state.video.collected) {
      const isMember = await checkMemberIdentity();
      if (isMember === null) return;
      if (!isMember) {
        state.showVipTip = true;
        return;
      }
    }
    try {
      const res = await sheep.$api.video.interaction(state.id, 2);
      const { ok, data, msg } = sheep.$helper.unwrap(res);
      if (!ok) {
        toast(msg || '操作失败');
        return;
      }
      state.video.collected = data.active;
      state.video.collectCount = Math.max(
        0,
        (Number(state.video.collectCount || 0) + (data.active ? 1 : -1)),
      );
    } catch (e) {
      toast('收藏失败，请稍后重试');
    }
  }

  /**
   * 会员下载：非会员（needVip=1）弹会员权益提示；
   * 会员调用后端签发短时效签名地址 → 下载 → 保存到相册。
   */
  async function onDownload() {
    if (!state.video || state.downloading) return;
    const isMember = await checkMemberIdentity();
    if (isMember === null) return;
    if (state.video.needVip === 1 && !isMember) {
      state.showVipTip = true;
      return;
    }
    state.downloading = true;
    uni.showLoading({ title: '下载中…', mask: true });
    try {
      const res = await sheep.$api.video.download(state.id);
      const { ok, data, msg } = sheep.$helper.unwrap(res);
      if (!ok || !data || !data.url) {
        toast(msg || '获取下载地址失败');
        return;
      }
      await downloadAndSaveToAlbum(data.url, data.filename);
    } catch (e) {
      toast('下载失败，请稍后重试');
    } finally {
      uni.hideLoading();
      state.downloading = false;
    }
  }

  function downloadAndSaveToAlbum(url, filename) {
    return new Promise((resolve, reject) => {
      uni.downloadFile({
        url,
        success(res) {
          if (res.statusCode !== 200) {
            toast('下载失败，请稍后重试');
            reject(new Error('download failed'));
            return;
          }
          // #ifdef H5
          toast('请长按视频保存');
          resolve();
          // #endif
          // #ifndef H5
          uni.saveVideoToPhotosAlbum({
            filePath: res.tempFilePath,
            success() {
              toast('已保存到相册');
              resolve();
            },
            fail(err) {
              const msg = (err && err.errMsg) || '';
              if (msg.indexOf('auth') >= 0 || msg.indexOf('deny') >= 0) {
                toast('请授权保存到相册后重试');
              } else {
                toast('保存失败，请稍后重试');
              }
              reject(err);
            },
          });
          // #endif
        },
        fail() {
          toast('下载失败，请检查网络后重试');
          reject(new Error('download fail'));
        },
      });
    }).catch(() => {});
  }

  function onComment() {
    // 评论功能首期不做（D8 决策：只做图标+计数）
    toast('评论功能即将上线');
  }

  function onShare() {
    showShareModal();
  }

  function onWechat() {
    const phone = state.companyCard.phone;
    if (phone) {
      state.contactTitle = '微信撩我吧';
      state.contactValue = phone;
      state.showContact = true;
      return;
    }
    toast('暂未配置联系方式');
  }

  function onPhone() {
    const phone = state.companyCard.phone;
    if (phone) {
      state.contactTitle = '联系电话';
      state.contactValue = phone;
      state.showContact = true;
      return;
    }
    toast('暂未配置联系电话');
  }

  function copyContact() {
    sheep.$helper.copyText(state.contactValue);
    state.showContact = false;
  }

  function goHome() {
    sheep.$router.go('/pages/index/index');
  }

  onLoad((options) => {
    state.id = options.id;
    loadCompanyCard();
    loadDetail();
  });

  onShow(() => {
    uni.hideTabBar({ fail: () => {} });
  });
</script>

<style lang="scss" scoped>
  .video-page {
    position: relative;
    width: 100vw;
    height: 100vh;
    background-color: #000000;
    overflow: hidden;
  }

  .video-loading,
  .video-error {
    padding-top: 240rpx;
  }

  .video-player {
    position: absolute;
    left: 0;
    top: 0;
    width: 100vw;
    height: 100vh;
  }

  .video-center-play {
    position: absolute;
    left: 50%;
    top: 50%;
    transform: translate(-50%, -50%);
    color: #ffffff;
    font-size: 120rpx;
    opacity: 0.8;
    z-index: 5;
  }

  /* 底部文案 + 渐变遮罩 */
  .video-bottom {
    position: absolute;
    left: 0;
    right: 0;
    bottom: 0;
    padding: 120rpx 160rpx 120rpx 32rpx;
    background: linear-gradient(180deg, rgba(0, 0, 0, 0), rgba(0, 0, 0, 0.75));
    z-index: 6;
  }

  .video-title {
    font-size: 32rpx;
    font-weight: 600;
    color: #ffffff;
    line-height: 44rpx;
    margin-bottom: 12rpx;
  }

  .video-summary {
    font-size: 26rpx;
    color: rgba(255, 255, 255, 0.9);
    line-height: 40rpx;
  }

  /* 右侧互动栏 */
  .video-tools {
    position: absolute;
    right: 20rpx;
    bottom: 200rpx;
    z-index: 7;
    display: flex;
    flex-direction: column;
    align-items: center;
  }

  .tool-item {
    width: 88rpx;
    margin-bottom: 28rpx;
    display: flex;
    flex-direction: column;
    align-items: center;
    color: #ffffff;

    > text:first-child {
      font-size: 48rpx;
      line-height: 56rpx;
    }

    .tool-text {
      margin-top: 4rpx;
      font-size: 20rpx;
      line-height: 26rpx;
      color: #ffffff;
    }

    &.active {
      color: $color-accent-tag;

      .tool-text {
        color: $color-accent-tag;
      }
    }
  }

  .tool-home {
    width: 100rpx;
    height: 100rpx;
    border-radius: 50%;
    background-color: $color-accent-tag;
    justify-content: center;

    .tool-text {
      margin-top: 0;
      font-size: 22rpx;
    }
  }

  /* 弹窗 */
  .contact-pop {
    padding: 48rpx 40rpx 40rpx;
    text-align: center;
  }

  .contact-pop-title {
    font-size: 26rpx;
    color: var(--ui-TC-3);
  }

  .contact-pop-value {
    margin-top: 16rpx;
    font-size: 40rpx;
    font-weight: 600;
    color: var(--ui-TC);
  }

  .contact-pop-btn,
  .vip-pop-btn {
    margin-top: 36rpx;
    width: 100%;
    height: 80rpx;
    line-height: 80rpx;
    border-radius: $round-pill;
    font-size: 28rpx;
    color: #ffffff;
  }

  .vip-pop {
    padding: 48rpx 40rpx 40rpx;
    text-align: center;
  }

  .vip-pop-title {
    font-size: 32rpx;
    font-weight: 600;
    color: var(--ui-TC);
  }

  .vip-pop-content {
    margin-top: 20rpx;
    font-size: 26rpx;
    color: var(--ui-TC-2);
    line-height: 40rpx;
    text-align: left;
  }
</style>
