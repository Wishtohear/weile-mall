<template>
  <div class="app-container">
    <el-form :model="queryParams" :inline="true" label-width="80px" size="medium" class="ry_form">
      <el-form-item label="状态">
        <el-select v-model="queryParams.status" clearable size="small" placeholder="全部">
          <el-option :value="1" label="进行中"/>
          <el-option :value="0" label="已结束"/>
        </el-select>
      </el-form-item>
      <el-form-item label="会员/消息">
        <el-input v-model="queryParams.keyword" clearable size="small" placeholder="会员昵称/ID/消息内容" @keyup.enter.native="handleQuery"/>
      </el-form-item>
      <el-form-item class="flex_one tr">
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="list" border>
      <el-table-column label="会话ID" prop="id" width="80" align="center"/>
      <el-table-column label="会员" width="180">
        <template slot-scope="{ row }">
          <p>会员ID：{{ row.memberId }}</p>
          <p>{{ row.memberNickname || '-' }}</p>
        </template>
      </el-table-column>
      <el-table-column label="最后消息" min-width="240" show-overflow-tooltip>
        <template slot-scope="{ row }">
          <span>{{ row.lastMessage || '-' }}</span>
          <span class="text-gray" v-if="row.lastMessageTime"> · {{ row.lastMessageTime }}</span>
        </template>
      </el-table-column>
      <el-table-column label="未读" width="80" align="center">
        <template slot-scope="{ row }">
          <el-tag v-if="row.unreadAdmin > 0" type="danger" size="mini">{{ row.unreadAdmin }}</el-tag>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="90" align="center">
        <template slot-scope="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
            {{ row.status === 1 ? '进行中' : '已结束' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="220" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-chat-dot-round" @click="openChat(scope.row)"
                     v-hasPermi="['cms:chat:query']">查看对话</el-button>
          <el-button size="mini" type="text" icon="el-icon-finished" @click="handleClose(scope.row)"
                     v-if="scope.row.status === 1" v-hasPermi="['cms:chat:close']">结束</el-button>
          <el-button size="mini" type="text" icon="el-icon-delete" @click="handleDelete(scope.row)"
                     v-hasPermi="['cms:chat:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <InBody v-show="total>0">
      <pagination
        :total="total"
        :page.sync="queryParams.pageNum"
        :limit.sync="queryParams.pageSize"
        @pagination="getList"
      />
    </InBody>

    <!-- 对话弹窗 -->
    <el-dialog :title="'客服对话 · ' + (chat.title || '')" :visible.sync="chat.open" width="760px" append-to-body
               @closed="stopChatPolling">
      <div class="chat-box" ref="chatBox">
        <div v-if="chat.loading" class="chat-loading">加载中…</div>
        <div v-for="m in chat.messages" :key="m.id" class="chat-row" :class="rowClass(m)">
          <div class="chat-bubble">
            <div class="chat-meta">
              <span>{{ senderLabel(m.senderType) }}</span>
              <span v-if="m.senderName"> · {{ m.senderName }}</span>
              <span class="text-gray"> · {{ m.createTime }}</span>
            </div>
            <div v-if="m.msgType === 'image'" class="chat-image">
              <el-image style="max-width: 200px" :src="m.content" :preview-src-list="[m.content]"/>
            </div>
            <div v-else class="chat-text">{{ m.content }}</div>
          </div>
        </div>
        <div v-if="!chat.loading && !chat.messages.length" class="chat-loading">暂无消息</div>
      </div>
      <div class="chat-reply">
        <el-radio-group v-model="chat.replyType" size="mini" style="margin-bottom: 8px">
          <el-radio-button label="text">文字</el-radio-button>
          <el-radio-button label="image">图片URL</el-radio-button>
        </el-radio-group>
        <el-input
          v-if="chat.replyType === 'text'"
          v-model="chat.replyText"
          type="textarea"
          :rows="2"
          placeholder="输入回复内容，回车发送"
          @keyup.enter.native="sendReply"
        />
        <el-input
          v-else
          v-model="chat.replyText"
          placeholder="粘贴图片 URL"
        />
        <el-button type="primary" size="small" style="margin-top: 8px"
                   :loading="chat.sending" @click="sendReply"
                   v-hasPermi="['cms:chat:reply']">发送回复</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import {
  closeChatConversation,
  delChatConversation,
  getChatConversation,
  listChatConversation,
  readChatConversation,
  replyChatMessage
} from '@/api/cms/chat'

export default {
  name: 'CmsChat',
  data() {
    return {
      loading: true,
      total: 0,
      list: [],
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        status: null,
        keyword: null
      },
      chat: {
        open: false,
        loading: false,
        id: null,
        title: '',
        messages: [],
        lastId: 0,
        replyType: 'text',
        replyText: '',
        sending: false
      },
      chatTimer: null
    }
  },
  created() {
    this.getList()
  },
  beforeDestroy() {
    this.stopChatPolling()
  },
  methods: {
    getList() {
      this.loading = true
      const { pageNum, pageSize } = this.queryParams
      const query = { ...this.queryParams }
      delete query.pageNum
      delete query.pageSize
      listChatConversation(query, { page: pageNum - 1, size: pageSize }).then(res => {
        this.list = (res && res.content) || []
        this.total = (res && res.totalElements) || 0
        this.loading = false
      }).catch(() => {
        this.loading = false
      })
    },
    handleQuery() {
      this.queryParams.pageNum = 1
      this.getList()
    },
    resetQuery() {
      this.resetForm('queryForm')
      this.queryParams.status = null
      this.queryParams.keyword = null
      this.handleQuery()
    },
    senderLabel(t) {
      switch (Number(t)) {
        case 1: return '用户'
        case 2: return '客服'
        case 3: return '系统'
        case 4: return '外部平台'
        default: return '未知'
      }
    },
    rowClass(m) {
      if (Number(m.senderType) === 1) return 'row-user'
      if (Number(m.senderType) === 3) return 'row-system'
      return 'row-service'
    },
    openChat(row) {
      this.chat.id = row.id
      this.chat.title = row.memberNickname || ('会员#' + row.memberId)
      this.chat.messages = []
      this.chat.lastId = 0
      this.chat.replyText = ''
      this.chat.replyType = 'text'
      this.chat.open = true
      this.loadChat(true)
      this.startChatPolling()
      // 打开即标记已读
      this.markRead()
    },
    loadChat(initial) {
      if (!this.chat.id) return
      if (initial) this.chat.loading = true
      const afterId = this.chat.lastId > 0 ? this.chat.lastId : undefined
      getChatConversation(this.chat.id, afterId).then(res => {
        const msgs = (res && res.messages) || []
        if (msgs.length) {
          this.chat.messages = initial ? msgs : this.chat.messages.concat(msgs)
          const maxId = Math.max(...msgs.map(m => Number(m.id) || 0))
          if (maxId > this.chat.lastId) this.chat.lastId = maxId
        }
        this.chat.loading = false
        if (msgs.length || initial) {
          this.$nextTick(this.scrollChatBottom)
        }
      }).catch(() => {
        this.chat.loading = false
      })
    },
    scrollChatBottom() {
      const box = this.$refs.chatBox
      if (box) {
        box.scrollTop = box.scrollHeight
      }
    },
    startChatPolling() {
      this.stopChatPolling()
      this.chatTimer = setInterval(() => {
        if (this.chat.open) {
          this.loadChat(false)
        }
      }, 3000)
    },
    stopChatPolling() {
      if (this.chatTimer) {
        clearInterval(this.chatTimer)
        this.chatTimer = null
      }
    },
    markRead() {
      if (!this.chat.id) return
      readChatConversation(this.chat.id).then(() => {
        const row = this.list.find(it => it.id === this.chat.id)
        if (row) row.unreadAdmin = 0
      }).catch(() => {})
    },
    sendReply() {
      if (!this.chat.id) return
      const content = (this.chat.replyText || '').trim()
      if (!content) {
        this.$message.warning('请输入回复内容')
        return
      }
      if (this.chat.sending) return
      this.chat.sending = true
      replyChatMessage({
        conversationId: this.chat.id,
        msgType: this.chat.replyType,
        content
      }).then(() => {
        this.chat.replyText = ''
        this.loadChat(false)
        this.getList()
      }).catch(() => {}).finally(() => {
        this.chat.sending = false
      })
    },
    handleClose(row) {
      this.$modal.confirm(`是否确认结束与「${row.memberNickname || ('会员#' + row.memberId)}」的会话？`).then(() => {
        return closeChatConversation(row.id)
      }).then(() => {
        this.$modal.msgSuccess('会话已结束')
        this.getList()
      }).catch(() => {})
    },
    handleDelete(row) {
      this.$modal.confirm(`是否确认删除会话「${row.id}」及其全部消息？删除后不可恢复。`).then(() => {
        return delChatConversation(row.id)
      }).then(() => {
        this.$modal.msgSuccess('删除成功')
        this.getList()
      }).catch(() => {})
    }
  }
}
</script>

<style lang="scss" scoped>
.chat-box {
  height: 420px;
  overflow-y: auto;
  padding: 12px;
  background: #f5f6f8;
  border-radius: 6px;
  box-sizing: border-box;
}
.chat-loading {
  text-align: center;
  color: #909399;
  padding: 16px 0;
  font-size: 13px;
}
.chat-row {
  display: flex;
  margin-bottom: 12px;
  &.row-service {
    justify-content: flex-start;
  }
  &.row-user {
    justify-content: flex-end;
  }
  &.row-system {
    justify-content: center;
  }
}
.chat-bubble {
  max-width: 70%;
  background: #fff;
  border-radius: 8px;
  padding: 8px 12px;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
  .row-user & {
    background: #e8f3ff;
  }
  .row-system & {
    background: #f0f0f0;
    color: #909399;
    text-align: center;
  }
}
.chat-meta {
  font-size: 12px;
  color: #606266;
  margin-bottom: 4px;
}
.chat-text {
  font-size: 14px;
  line-height: 22px;
  white-space: pre-wrap;
  word-break: break-word;
  color: #303133;
}
.chat-image img {
  max-width: 200px;
}
.chat-reply {
  margin-top: 12px;
}
.text-gray {
  color: #909399;
}
</style>
