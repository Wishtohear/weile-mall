<template>
  <s-layout class="chat-wrap" title="客服" navbar="inner">
    <view class="status">
      {{ state.connected ? '威勒商城客服 · 在线' : '网络异常，正在重连…' }}
    </view>
    <view class="page-bg" :style="{ height: sys_navBar + 'px' }"></view>
    <view class="chat-box" :style="{ height: pageHeight + 'px' }">
      <scroll-view
        :style="{ height: pageHeight + 'px' }"
        scroll-y="true"
        :scroll-with-animation="true"
        :enable-back-to-top="true"
        :scroll-into-view="chat.scrollInto"
      >
        <!-- 加载态 -->
        <view v-if="state.loading && state.messages.length === 0" class="chat-loading">
          <uni-load-more status="loading" :content-text="{ contentrefresh: '加载中…' }" />
        </view>

        <!-- 错误态 -->
        <view v-if="state.error && state.messages.length === 0" class="chat-error">
          <s-empty
            icon="/static/internet-empty.png"
            :text="state.error"
            showAction
            actionText="重新加载"
            @clickAction="reload"
          />
        </view>

        <!-- 猜你想问（来自 mall.chat 配置） -->
        <view v-if="state.questions.length" class="template-wrap">
          <view class="title">猜你想问</view>
          <view
            class="item"
            v-for="q in state.questions"
            :key="q.id"
            @tap="onTemplateList(q)"
          >
            * {{ q.title }}
          </view>
        </view>

        <!-- 消息列表 -->
        <view class="message-item ss-flex-col" v-for="item in state.messages" :key="item.id">
          <view class="ss-flex ss-row-center ss-col-center">
            <view v-if="item.from !== 'system' && showTime(item)" class="date-message">
              {{ item.createTime }}
            </view>
            <view v-if="item.from === 'system'" class="system-message">
              {{ item.content }}
            </view>
          </view>

          <view
            v-if="item.from !== 'system'"
            class="ss-flex ss-col-top"
            :class="item.from === 'customer_service' ? 'ss-row-left' : 'ss-row-right'"
          >
            <!-- 客服头像（字体图标，不依赖缺失图片资源） -->
            <view v-if="item.from === 'customer_service'" class="chat-avatar avatar-service ss-m-r-24">
              <text class="cicon-service-o"></text>
            </view>

            <!-- 内容 -->
            <template v-if="item.msgType === 'image'">
              <view class="message-box" :class="[item.from]" :style="{ width: '200rpx' }">
                <su-image
                  class="message-img"
                  isPreview
                  :previewList="[item.content]"
                  :current="0"
                  :src="item.content"
                  :height="200"
                  :width="200"
                  mode="scaleToFill"
                ></su-image>
              </view>
            </template>
            <template v-else>
              <view class="message-box" :class="[item.from]">
                <div class="message-text ss-flex" v-html="replaceEmoji(item.content)"></div>
              </view>
            </template>

            <!-- 用户头像 -->
            <view v-if="item.from === 'customer'" class="chat-avatar avatar-user ss-m-l-24">
              <text class="cicon-my-o"></text>
            </view>
          </view>
        </view>
        <view id="scrollBottom"></view>
      </scroll-view>
    </view>

    <!-- 底部输入区 -->
    <su-fixed bottom>
      <view class="send-wrap ss-flex">
        <view class="left ss-flex ss-flex-1">
          <uni-easyinput
            class="ss-flex-1 ss-p-l-22"
            :inputBorder="false"
            :clearable="false"
            v-model="chat.msg"
            placeholder="请输入你要咨询的问题"
          ></uni-easyinput>
        </view>
        <text class="sicon-basic bq" @tap.stop="onChooseImage"></text>
        <button
          v-if="chat.msg"
          class="ss-reset-button send-btn"
          :disabled="state.sending"
          @tap="onSendMessage"
        >
          {{ state.sending ? '发送中' : '发送' }}
        </button>
      </view>
    </su-fixed>
  </s-layout>
</template>

<script setup>
  /**
   * 在线客服（REST + 轮询版）
   *
   * 接口（见 docs/08 §2.7）：
   *   - GET  /no-auth/chat/config          欢迎语 + 猜你想问
   *   - GET  /h5/chat/poll?afterId=&limit= 拉取会话与增量消息（需登录）
   *   - POST /h5/chat/send                 发送消息 {msgType, content}
   *   - POST /h5/chat/read                 标记已读
   *
   * 说明：
   *   - 用户消息、客服回复、外部平台回推消息全部落库，小程序端 3 秒轮询增量
   *   - 用户消息会被后端异步推送到已配置的外部平台 Webhook（管理端「平台对接」）
   *   - 外部平台通过 /no-auth/chat/platform/callback 回推消息给用户
   */
  import sheep from '@/sheep';
  import { computed, reactive } from 'vue';
  import { onLoad, onShow, onHide, onUnload } from '@dcloudio/uni-app';

  const POLL_INTERVAL = 3000;

  const sys_navBar = sheep.$platform.navbar;
  const { safeArea } = sheep.$platform.device;
  const pageHeight = safeArea.height - 44 - 35 - 50;

  const state = reactive({
    loading: true,
    sending: false,
    connected: false,
    error: '',
    questions: [],
    messages: [],
    lastId: 0,
    conversationId: null,
  });

  const chat = reactive({
    msg: '',
    scrollInto: '',
  });

  let pollTimer = null;
  let pageAlive = true;

  function toast(msg) {
    sheep.$helper.toast(msg);
  }

  function scrollBottom() {
    chat.scrollInto = '';
    setTimeout(() => {
      chat.scrollInto = 'scrollBottom';
    }, 100);
  }

  function normalizeMessage(it) {
    return {
      id: it.id,
      from: it.from || 'system',
      msgType: it.msgType || 'text',
      content: it.content || '',
      createTime: it.createTime || '',
      senderName: it.senderName || '',
      date: it.createTime ? new Date(String(it.createTime).replace(/-/g, '/')).getTime() : Date.now(),
    };
  }

  function mergeMessages(list) {
    if (!Array.isArray(list) || !list.length) return false;
    let changed = false;
    const exists = new Set(state.messages.map((m) => m.id));
    for (const raw of list) {
      const item = normalizeMessage(raw);
      if (item.id && exists.has(item.id)) continue;
      state.messages.push(item);
      exists.add(item.id);
      if (item.id && item.id > state.lastId) state.lastId = item.id;
      changed = true;
    }
    return changed;
  }

  function showTime(item) {
    const idx = state.messages.findIndex((m) => m.id === item.id);
    if (idx <= 0) return true;
    const prev = state.messages[idx - 1];
    return Math.abs((item.date || 0) - (prev.date || 0)) > 5 * 60 * 1000;
  }

  function replaceEmoji(text) {
    // 仅做纯文本展示，避免 v-html 注入；换行转 <br/>
    return String(text || '')
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
      .replace(/\n/g, '<br/>');
  }

  async function loadConfig() {
    try {
      const res = await sheep.$api.chat.config();
      const { ok, data } = sheep.$helper.unwrap(res);
      if (ok && data) {
        state.questions = Array.isArray(data.questions) ? data.questions : [];
      }
    } catch (e) {
      // 配置读取失败不影响聊天
    }
  }

  async function pollMessages(showLoading = false) {
    if (!sheep.$store('user').isLogin) {
      state.loading = false;
      state.error = '请先登录后使用在线客服';
      return;
    }
    if (showLoading) state.loading = true;
    try {
      const params = state.lastId > 0 ? { afterId: state.lastId, limit: 50 } : { limit: 50 };
      const res = await sheep.$api.chat.poll(params);
      const { ok, data, msg } = sheep.$helper.unwrap(res);
      if (!ok || !data) {
        if (showLoading) state.error = msg || '客服消息加载失败';
        state.connected = false;
        return;
      }
      state.error = '';
      state.connected = true;
      state.conversationId = data.conversation ? data.conversation.id : null;
      const changed = mergeMessages(data.messages);
      if (changed) {
        scrollBottom();
        // 拉取到新消息后标记已读
        sheep.$api.chat.read().catch(() => {});
      }
    } catch (e) {
      state.connected = false;
      if (showLoading) state.error = '客服消息加载失败，请检查网络后重试';
    } finally {
      state.loading = false;
    }
  }

  async function reload() {
    state.error = '';
    await loadConfig();
    await pollMessages(true);
  }

  async function sendMessage(msgType, content) {
    const text = String(content || '').trim();
    if (!text || state.sending) return;
    state.sending = true;
    try {
      const res = await sheep.$api.chat.send({ msgType, content: text });
      const { ok, data, msg } = sheep.$helper.unwrap(res);
      if (!ok) {
        toast(msg || '发送失败，请重试');
        return;
      }
      if (data && data.id) {
        mergeMessages([
          {
            id: data.id,
            from: 'customer',
            msgType: data.msgType || msgType,
            content: data.content || text,
            createTime: data.createTime,
          },
        ]);
      }
      scrollBottom();
    } catch (e) {
      toast('发送失败，请检查网络后重试');
    } finally {
      state.sending = false;
    }
  }

  function onSendMessage() {
    if (!chat.msg || !chat.msg.trim()) return;
    const content = chat.msg.trim();
    chat.msg = '';
    sendMessage('text', content);
  }

  function onTemplateList(q) {
    if (!q || !q.title) return;
    sendMessage('text', q.title);
  }

  function onChooseImage() {
    uni.chooseImage({
      count: 1,
      sizeType: ['compressed'],
      sourceType: ['album', 'camera'],
      success: async (res) => {
        const filePath = res.tempFilePaths && res.tempFilePaths[0];
        if (!filePath) return;
        uni.showLoading({ title: '上传中…', mask: true });
        try {
          const uploaded = await sheep.$api.app.upload(filePath, 'chat');
          let url = '';
          if (uploaded) {
            try {
              const parsed = typeof uploaded === 'string' ? JSON.parse(uploaded) : uploaded;
              url = (parsed && parsed.data) || '';
            } catch (e) {
              url = '';
            }
          }
          if (!url) {
            toast('图片上传失败，请重试');
            return;
          }
          await sendMessage('image', url);
        } catch (e) {
          toast('图片上传失败，请重试');
        } finally {
          uni.hideLoading();
        }
      },
    });
  }

  function startPolling() {
    stopPolling();
    pollTimer = setInterval(() => {
      if (!pageAlive) return;
      pollMessages(false);
    }, POLL_INTERVAL);
  }

  function stopPolling() {
    if (pollTimer) {
      clearInterval(pollTimer);
      pollTimer = null;
    }
  }

  onLoad(async () => {
    pageAlive = true;
    await loadConfig();
    await pollMessages(true);
    startPolling();
  });

  onShow(() => {
    if (pollTimer) {
      pollMessages(false);
    }
  });

  onHide(() => {
    stopPolling();
  });

  onUnload(() => {
    pageAlive = false;
    stopPolling();
  });
</script>

<style lang="scss" scoped>
  .page-bg {
    width: 100%;
    position: absolute;
    top: 0;
    left: 0;
    background: linear-gradient(90deg, var(--ui-BG-Main), var(--ui-BG-Main-gradient));
    background-size: 750rpx 100%;
    z-index: 1;
  }
  .chat-wrap {
    .status {
      position: relative;
      box-sizing: border-box;
      z-index: 3;
      height: 70rpx;
      padding: 0 30rpx;
      background: var(--ui-BG-Main-opacity-1);
      display: flex;
      align-items: center;
      font-size: 30rpx;
      font-weight: 400;
      color: var(--ui-BG-Main);
    }

    .chat-box {
      padding: 0 20rpx 0;
      box-sizing: border-box;
      position: relative;
      z-index: 2;
    }

    .chat-loading,
    .chat-error {
      padding-top: 120rpx;
    }

    .message-item {
      margin-bottom: 33rpx;
    }

    .date-message,
    .system-message {
      width: fit-content;
      border-radius: 12rpx;
      padding: 8rpx 16rpx;
      margin-bottom: 16rpx;
      background-color: var(--ui-BG-3);
      color: #999;
      font-size: 24rpx;
    }

    .chat-avatar {
      width: 70rpx;
      height: 70rpx;
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      flex-shrink: 0;

      > text {
        font-size: 38rpx;
      }
    }

    .avatar-service {
      background-color: #ffffff;
      color: var(--ui-BG-Main);
    }

    .avatar-user {
      background-color: var(--ui-BG-Main);
      color: #ffffff;
    }

    .message-box {
      max-width: 60%;
      font-size: 16px;
      line-height: 20px;
      white-space: normal;
      word-break: break-all;
      word-wrap: break-word;
      padding: 20rpx;
      border-radius: 10rpx;
      color: #fff;
      background: linear-gradient(90deg, var(--ui-BG-Main), var(--ui-BG-Main-gradient));

      &.customer_service {
        background: #fff;
        color: #333;
      }

      :deep() {
        .imgred,
        img {
          width: 100% !important;
        }
      }
    }

    .message-img {
      width: 100px;
      height: 100px;
      border-radius: 6rpx;
    }

    .template-wrap {
      padding: 20rpx 24rpx;
      background: #fff;
      border-radius: 10rpx;
      margin-bottom: 24rpx;

      .title {
        font-size: 26rpx;
        font-weight: 500;
        color: #333;
        margin-bottom: 29rpx;
      }

      .item {
        font-size: 26rpx;
        color: #666;
        margin-bottom: 20rpx;
      }
    }
  }
</style>
