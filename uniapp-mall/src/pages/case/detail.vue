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
          <text class="tool-text">{{ state.video.commentCount > 0 ? state.video.commentCount : '评论' }}</text>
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

    <!-- 评论弹层 -->
    <su-popup :show="comment.open" type="bottom" round="20" @close="closeComments">
      <view class="comment-panel">
        <view class="comment-head">
          <text class="comment-head-title">评论 {{ state.video ? (state.video.commentCount || 0) : 0 }}</text>
          <text class="comment-head-close" @tap="closeComments">关闭</text>
        </view>

        <scroll-view scroll-y class="comment-scroll" @scrolltolower="loadMoreComments">
          <view v-if="comment.loading && comment.list.length === 0" class="comment-tip">加载中…</view>
          <view v-else-if="comment.error && comment.list.length === 0" class="comment-tip">
            {{ comment.error }}
            <text class="comment-retry" @tap="reloadComments">重试</text>
          </view>
          <view v-else-if="comment.list.length === 0" class="comment-tip">暂无评论，来抢沙发吧</view>

          <view v-for="item in comment.list" :key="item.id" class="comment-item">
            <view class="comment-avatar">
              <image v-if="item.memberAvatar" :src="item.memberAvatar" mode="aspectFill" class="comment-avatar-img"/>
              <text v-else class="cicon-my-o"></text>
            </view>
            <view class="comment-body">
              <view class="comment-name">{{ item.memberNickname || ('会员#' + item.memberId) }}</view>
              <view class="comment-content">{{ item.content }}</view>
              <view class="comment-meta">
                <text class="comment-time">{{ item.createTime }}</text>
                <text class="comment-action" @tap="onReply(item)">回复</text>
                <text
                  v-if="isMine(item)"
                  class="comment-action comment-del"
                  @tap="onDeleteComment(item)"
                >删除</text>
              </view>

              <!-- 回复列表 -->
              <view v-if="item.children && item.children.length" class="comment-children">
                <view v-for="child in item.children" :key="child.id" class="comment-child">
                  <view class="comment-child-head">
                    <text class="comment-name">{{ child.memberNickname || ('会员#' + child.memberId) }}</text>
                    <text class="comment-child-reply">回复</text>
                    <text class="comment-name">{{ child.parentMemberNickname || item.memberNickname || '会员' }}</text>
                  </view>
                  <view class="comment-content">{{ child.content }}</view>
                  <view class="comment-meta">
                    <text class="comment-time">{{ child.createTime }}</text>
                    <text class="comment-action" @tap="onReply(item, child)">回复</text>
                    <text
                      v-if="isMine(child)"
                      class="comment-action comment-del"
                      @tap="onDeleteComment(child)"
                    >删除</text>
                  </view>
                </view>
              </view>
            </view>
          </view>

          <view v-if="comment.list.length > 0" class="comment-more">
            {{ comment.hasMore ? '上拉加载更多' : '没有更多了' }}
          </view>
        </scroll-view>

        <!-- 输入区 -->
        <view class="comment-input-wrap">
          <view v-if="comment.replyTo" class="comment-reply-tip">
            回复 {{ comment.replyToName }}
            <text class="comment-reply-cancel" @tap="cancelReply">取消</text>
          </view>
          <view class="comment-input-row">
            <input
              v-model="comment.input"
              class="comment-input"
              :placeholder="comment.replyTo ? ('回复 ' + comment.replyToName) : '说点什么…'"
              maxlength="500"
              confirm-type="send"
              @confirm="submitComment"
            />
            <button
              class="ss-reset-button comment-send-btn ui-BG-Main"
              :disabled="comment.sending"
              @tap="submitComment"
            >{{ comment.sending ? '发送中' : '发送' }}</button>
          </view>
        </view>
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

  /**
   * 评论弹层状态
   * 接口：
   *   - GET  /no-auth/video/comment/list/{videoId}?page=&size=  评论列表（仅已通过审核）
   *   - POST /h5/video/comment/{videoId} {content, parentId?}   发表评论/回复（需登录）
   *   - DELETE /h5/video/comment/{commentId}                     删除自己的评论（需登录）
   */
  const comment = reactive({
    open: false,
    loading: false,
    error: '',
    list: [],
    page: 0,
    size: 10,
    totalPages: 1,
    hasMore: false,
    input: '',
    sending: false,
    replyTo: null,
    replyToName: '',
  });

  function currentMemberId() {
    const info = sheep.$store('user').userInfo || {};
    return info.id || info.memberId || null;
  }

  function isMine(item) {
    const uid = currentMemberId();
    return uid != null && String(uid) === String(item.memberId);
  }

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
    // 未登录时请求拦截器会直接 reject，继续走 catch 会误报「点赞失败」，这里先引导登录
    if (!sheep.$store('user').isLogin) {
      showAuthModal('wechatMiniLogin');
      return;
    }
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
    // 未登录先引导登录，避免请求被拦截后误报「收藏失败」
    if (!sheep.$store('user').isLogin) {
      showAuthModal('wechatMiniLogin');
      return;
    }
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
    if (!state.video) return;
    comment.open = true;
    reloadComments();
  }

  function closeComments() {
    comment.open = false;
    cancelReply();
  }

  function reloadComments() {
    comment.page = 0;
    comment.list = [];
    comment.error = '';
    loadComments(false);
  }

  async function loadComments(append) {
    if (!state.id || comment.loading) return;
    const nextPage = append ? comment.page + 1 : 0;
    comment.loading = true;
    try {
      const res = await sheep.$api.video.commentList(state.id, {
        page: nextPage,
        size: comment.size,
      });
      const { content, totalPages } = res || {};
      const rows = Array.isArray(content) ? content : [];
      if (append) {
        comment.list = comment.list.concat(rows);
      } else {
        comment.list = rows;
      }
      comment.page = nextPage;
      comment.totalPages = totalPages || 1;
      comment.hasMore = nextPage + 1 < comment.totalPages;
      comment.error = '';
    } catch (e) {
      if (!append) {
        comment.error = '评论加载失败，请稍后重试';
      } else {
        toast('加载更多失败，请稍后重试');
      }
    } finally {
      comment.loading = false;
    }
  }

  function loadMoreComments() {
    if (!comment.hasMore || comment.loading) return;
    loadComments(true);
  }

  function onReply(parent, child) {
    const target = child || parent;
    // 回复某条回复时传该回复的 id，后端会归到顶级评论下并记录被回复目标
    comment.replyTo = target.id;
    comment.replyToName = target.memberNickname || ('会员#' + target.memberId);
  }

  function cancelReply() {
    comment.replyTo = null;
    comment.replyToName = '';
  }

  async function submitComment() {
    const content = (comment.input || '').trim();
    if (!content) {
      toast('请输入评论内容');
      return;
    }
    if (comment.sending) return;
    const userStore = sheep.$store('user');
    if (!userStore.isLogin) {
      showAuthModal('wechatMiniLogin');
      return;
    }
    comment.sending = true;
    try {
      const res = await sheep.$api.video.commentAdd(state.id, {
        content,
        parentId: comment.replyTo || 0,
      });
      const { ok, data, msg } = sheep.$helper.unwrap(res);
      if (!ok) {
        toast(msg || '评论失败，请重试');
        return;
      }
      comment.input = '';
      cancelReply();
      // 先审后发：待审核评论不计入评论数，审核通过后由服务端累加
      toast(data && data.auditStatus === 0 ? '评论已提交，审核通过后展示' : '评论成功');
      reloadComments();
    } catch (e) {
      toast('评论失败，请检查网络后重试');
    } finally {
      comment.sending = false;
    }
  }

  function onDeleteComment(item) {
    uni.showModal({
      title: '提示',
      content: '确定删除这条评论吗？删除后不可恢复。',
      success: async (res) => {
        if (!res.confirm) return;
        try {
          const r = await sheep.$api.video.commentDelete(item.id);
          const { ok, msg } = sheep.$helper.unwrap(r);
          if (!ok) {
            toast(msg || '删除失败，请重试');
            return;
          }
          if (state.video) {
            const removed = item.parentId && item.parentId > 0 ? 1 : 1 + (item.children ? item.children.length : 0);
            state.video.commentCount = Math.max(0, Number(state.video.commentCount || 0) - removed);
          }
          toast('已删除');
          reloadComments();
        } catch (e) {
          toast('删除失败，请稍后重试');
        }
      },
    });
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

  /* 评论弹层 */
  .comment-panel {
    display: flex;
    flex-direction: column;
    height: 72vh;
    background: #ffffff;
  }

  .comment-head {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 28rpx 32rpx;
    border-bottom: 1rpx solid #ededed;
  }

  .comment-head-title {
    font-size: 30rpx;
    font-weight: 600;
    color: var(--ui-TC);
  }

  .comment-head-close {
    font-size: 26rpx;
    color: var(--ui-TC-3);
  }

  .comment-scroll {
    flex: 1;
    height: 0;
    padding: 0 32rpx;
    box-sizing: border-box;
  }

  .comment-tip {
    padding: 80rpx 0;
    text-align: center;
    font-size: 26rpx;
    color: var(--ui-TC-3);
  }

  .comment-retry {
    margin-left: 12rpx;
    color: var(--ui-BG-Main);
  }

  .comment-item {
    display: flex;
    padding: 24rpx 0;
    border-bottom: 1rpx solid #f2f2f2;
  }

  .comment-avatar {
    width: 64rpx;
    height: 64rpx;
    border-radius: 50%;
    background: #f4f4f4;
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
    overflow: hidden;
    margin-right: 20rpx;

    > text {
      font-size: 34rpx;
      color: var(--ui-TC-3);
    }
  }

  .comment-avatar-img {
    width: 64rpx;
    height: 64rpx;
  }

  .comment-body {
    flex: 1;
    min-width: 0;
  }

  .comment-name {
    font-size: 26rpx;
    font-weight: 500;
    color: var(--ui-TC-2);
  }

  .comment-content {
    margin-top: 8rpx;
    font-size: 28rpx;
    color: var(--ui-TC);
    line-height: 40rpx;
    word-break: break-all;
  }

  .comment-meta {
    margin-top: 10rpx;
    display: flex;
    align-items: center;
  }

  .comment-time {
    font-size: 22rpx;
    color: var(--ui-TC-3);
    margin-right: 24rpx;
  }

  .comment-action {
    font-size: 22rpx;
    color: var(--ui-TC-2);
    margin-right: 24rpx;
  }

  .comment-del {
    color: $color-accent-tag;
  }

  .comment-children {
    margin-top: 16rpx;
    padding: 16rpx 20rpx;
    background: #f8f8f8;
    border-radius: 12rpx;
  }

  .comment-child {
    padding: 10rpx 0;
  }

  .comment-child-head {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
  }

  .comment-child-reply {
    margin: 0 8rpx;
    font-size: 22rpx;
    color: var(--ui-TC-3);
  }

  .comment-more {
    padding: 24rpx 0 40rpx;
    text-align: center;
    font-size: 22rpx;
    color: var(--ui-TC-3);
  }

  .comment-input-wrap {
    padding: 16rpx 32rpx 24rpx;
    border-top: 1rpx solid #ededed;
    background: #ffffff;
  }

  .comment-reply-tip {
    font-size: 22rpx;
    color: var(--ui-TC-3);
    margin-bottom: 10rpx;
  }

  .comment-reply-cancel {
    margin-left: 12rpx;
    color: var(--ui-BG-Main);
  }

  .comment-input-row {
    display: flex;
    align-items: center;
  }

  .comment-input {
    flex: 1;
    height: 72rpx;
    padding: 0 24rpx;
    background: #f4f4f4;
    border-radius: 36rpx;
    font-size: 26rpx;
  }

  .comment-send-btn {
    margin-left: 16rpx;
    height: 72rpx;
    line-height: 72rpx;
    padding: 0 32rpx;
    border-radius: 36rpx;
    font-size: 26rpx;
    color: #ffffff;
  }
</style>
