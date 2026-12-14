<template>
  <div class="app-container">
    <el-form :model="queryParams" :inline="true" label-width="80px" size="medium" class="ry_form">
      <el-form-item label="名称">
        <el-input v-model="queryParams.name" clearable size="small" placeholder="平台名称" @keyup.enter.native="handleQuery"/>
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="queryParams.enabled" clearable size="small" placeholder="全部">
          <el-option :value="1" label="启用"/>
          <el-option :value="0" label="停用"/>
        </el-select>
      </el-form-item>
      <el-form-item class="flex_one tr">
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleAdd"
                   v-hasPermi="['cms:chatPlatform:add']">新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="info" plain icon="el-icon-document" size="mini" @click="openLogs"
                   v-hasPermi="['cms:chatPlatform:log']">推送日志</el-button>
      </el-col>
    </el-row>

    <el-table v-loading="loading" :data="list" border>
      <el-table-column label="ID" prop="id" width="70" align="center"/>
      <el-table-column label="名称" prop="name" min-width="140"/>
      <el-table-column label="类型" width="130" align="center">
        <template slot-scope="{ row }">
          <el-tag size="small">{{ typeText(row.platformType) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="Webhook 地址" prop="webhookUrl" min-width="260" show-overflow-tooltip/>
      <el-table-column label="回调 Token" prop="callbackToken" width="160" show-overflow-tooltip>
        <template slot-scope="{ row }">{{ row.callbackToken || '-' }}</template>
      </el-table-column>
      <el-table-column label="状态" width="90" align="center">
        <template slot-scope="{ row }">
          <el-tag :type="row.enabled === 1 ? 'success' : 'info'" size="small">
            {{ row.enabled === 1 ? '启用' : '停用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="230" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-s-promotion" @click="handleTest(scope.row)"
                     v-hasPermi="['cms:chatPlatform:test']">测试推送</el-button>
          <el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)"
                     v-hasPermi="['cms:chatPlatform:edit']">修改</el-button>
          <el-button size="mini" type="text" icon="el-icon-delete" @click="handleDelete(scope.row)"
                     v-hasPermi="['cms:chatPlatform:remove']">删除</el-button>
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

    <!-- 新增/修改 -->
    <el-dialog :title="title" :visible.sync="open" width="620px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="120px">
        <el-form-item label="平台名称" prop="name">
          <el-input v-model="form.name" placeholder="如 企业微信客服群"/>
        </el-form-item>
        <el-form-item label="平台类型" prop="platformType">
          <el-radio-group v-model="form.platformType">
            <el-radio label="generic">通用 Webhook</el-radio>
            <el-radio label="wecom">企业微信机器人</el-radio>
            <el-radio label="feishu">飞书机器人</el-radio>
          </el-radio-group>
          <div class="text-gray">
            通用：POST 原始事件 JSON；企业微信/飞书：按对应群机器人 text 消息格式发送
          </div>
        </el-form-item>
        <el-form-item label="Webhook 地址" prop="webhookUrl">
          <el-input v-model="form.webhookUrl" placeholder="https://..."/>
        </el-form-item>
        <el-form-item label="自定义请求头">
          <el-input
            v-model="form.headers"
            type="textarea"
            :rows="2"
            placeholder='可选，JSON 对象，如 {"Authorization":"Bearer xxx"}'
          />
        </el-form-item>
        <el-form-item label="回调 Token" prop="callbackToken">
          <el-input v-model="form.callbackToken" placeholder="外部平台回推消息时校验用，可留空"/>
          <div class="text-gray">
            平台回推地址：<b>POST /no-auth/chat/platform/callback</b>，请求体 {token, memberId, msgType, content, senderName?}
          </div>
        </el-form-item>
        <el-form-item label="启用状态">
          <el-radio-group v-model="form.enabled">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">停用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2"/>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>

    <!-- 推送日志 -->
    <el-dialog title="外部平台推送日志" :visible.sync="logDialog.open" width="960px" append-to-body>
      <el-form :inline="true" size="small">
        <el-form-item label="平台">
          <el-select v-model="logDialog.query.platformId" clearable placeholder="全部" style="width: 180px">
            <el-option v-for="it in list" :key="it.id" :value="it.id" :label="it.name"/>
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="logDialog.query.success" clearable placeholder="全部" style="width: 120px">
            <el-option :value="1" label="成功"/>
            <el-option :value="0" label="失败"/>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="el-icon-search" @click="loadLogs(true)">搜索</el-button>
        </el-form-item>
      </el-form>
      <el-table v-loading="logDialog.loading" :data="logDialog.list" border size="small" max-height="420">
        <el-table-column label="ID" prop="id" width="70" align="center"/>
        <el-table-column label="时间" prop="createTime" width="160"/>
        <el-table-column label="事件" prop="event" width="150"/>
        <el-table-column label="平台ID" prop="platformId" width="80" align="center"/>
        <el-table-column label="消息ID" prop="messageId" width="90" align="center">
          <template slot-scope="{ row }">{{ row.messageId || '-' }}</template>
        </el-table-column>
        <el-table-column label="状态" width="120" align="center">
          <template slot-scope="{ row }">
            <el-tag :type="row.success === 1 ? 'success' : 'danger'" size="mini">
              {{ row.success === 1 ? '成功' : '失败' }}
            </el-tag>
            <span v-if="row.httpStatus" class="text-gray"> {{ row.httpStatus }}</span>
          </template>
        </el-table-column>
        <el-table-column label="错误/响应" show-overflow-tooltip>
          <template slot-scope="{ row }">
            <span>{{ row.error || row.responseBody || '-' }}</span>
          </template>
        </el-table-column>
      </el-table>
      <InBody v-show="logDialog.total>0">
        <pagination
          :total="logDialog.total"
          :page.sync="logDialog.pageNum"
          :limit.sync="logDialog.pageSize"
          @pagination="loadLogs(false)"
        />
      </InBody>
    </el-dialog>
  </div>
</template>

<script>
import {
  addChatPlatform,
  delChatPlatform,
  getChatPlatform,
  listChatDeliveryLog,
  listChatPlatform,
  testChatPlatform,
  updateChatPlatform
} from '@/api/cms/chat'

export default {
  name: 'CmsChatPlatform',
  data() {
    return {
      loading: true,
      total: 0,
      list: [],
      title: '',
      open: false,
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        name: null,
        enabled: null
      },
      form: {},
      rules: {
        name: [{ required: true, message: '平台名称不能为空', trigger: 'blur' }],
        webhookUrl: [{ required: true, message: 'Webhook 地址不能为空', trigger: 'blur' }]
      },
      logDialog: {
        open: false,
        loading: false,
        list: [],
        total: 0,
        pageNum: 1,
        pageSize: 10,
        query: { platformId: null, success: null }
      }
    }
  },
  created() {
    this.getList()
  },
  methods: {
    typeText(t) {
      switch (t) {
        case 'wecom': return '企业微信机器人'
        case 'feishu': return '飞书机器人'
        default: return '通用 Webhook'
      }
    },
    getList() {
      this.loading = true
      const { pageNum, pageSize } = this.queryParams
      const query = { ...this.queryParams }
      delete query.pageNum
      delete query.pageSize
      listChatPlatform(query, { page: pageNum - 1, size: pageSize }).then(res => {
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
      this.queryParams.name = null
      this.queryParams.enabled = null
      this.handleQuery()
    },
    reset() {
      this.form = {
        id: null,
        name: null,
        platformType: 'generic',
        webhookUrl: null,
        headers: null,
        callbackToken: null,
        enabled: 1,
        remark: null
      }
      this.resetForm('form')
    },
    cancel() {
      this.open = false
      this.reset()
    },
    handleAdd() {
      this.reset()
      this.open = true
      this.title = '新增外部平台'
    },
    handleUpdate(row) {
      this.reset()
      getChatPlatform(row.id).then(res => {
        this.form = res || row
        this.open = true
        this.title = '修改外部平台'
      })
    },
    submitForm() {
      this.$refs['form'].validate(valid => {
        if (!valid) return
        const done = () => {
          this.$modal.msgSuccess(this.form.id != null ? '修改成功' : '新增成功')
          this.open = false
          this.getList()
        }
        if (this.form.id != null) {
          updateChatPlatform(this.form).then(done)
        } else {
          addChatPlatform(this.form).then(done)
        }
      })
    },
    handleDelete(row) {
      this.$modal.confirm(`是否确认删除外部平台「${row.name}」？`).then(() => {
        return delChatPlatform(row.id)
      }).then(() => {
        this.$modal.msgSuccess('删除成功')
        this.getList()
      }).catch(() => {})
    },
    handleTest(row) {
      this.$modal.confirm(`是否向「${row.name}」发送一条测试消息？`).then(() => {
        return testChatPlatform(row.id)
      }).then(res => {
        if (res && res.success === 1) {
          this.$modal.msgSuccess('测试推送成功')
        } else {
          this.$modal.msgError('测试推送失败：' + ((res && res.error) || '外部平台未返回成功'))
        }
        this.openLogs()
      }).catch(() => {})
    },
    openLogs() {
      this.logDialog.open = true
      this.logDialog.pageNum = 1
      this.loadLogs(true)
    },
    loadLogs(reset) {
      if (reset) this.logDialog.pageNum = 1
      this.logDialog.loading = true
      const query = { ...this.logDialog.query }
      listChatDeliveryLog(query, {
        page: this.logDialog.pageNum - 1,
        size: this.logDialog.pageSize
      }).then(res => {
        this.logDialog.list = (res && res.content) || []
        this.logDialog.total = (res && res.totalElements) || 0
        this.logDialog.loading = false
      }).catch(() => {
        this.logDialog.loading = false
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.text-gray {
  color: #909399;
  font-size: 12px;
}
</style>
