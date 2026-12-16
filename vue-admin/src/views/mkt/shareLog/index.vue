<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="90px" size="medium" class="ry_form">
      <el-form-item label="分享者ID" prop="memberId">
        <el-input v-model="queryParams.memberId" placeholder="分享者会员ID" clearable size="small" @keyup.enter.native="handleQuery"/>
      </el-form-item>
      <el-form-item label="访客ID" prop="openMemberId">
        <el-input v-model="queryParams.openMemberId" placeholder="通过链接进入的会员ID" clearable size="small" @keyup.enter.native="handleQuery"/>
      </el-form-item>
      <el-form-item label="页面类型" prop="pageType">
        <el-input v-model="queryParams.pageType" placeholder="如 goods/video" clearable size="small" @keyup.enter.native="handleQuery"/>
      </el-form-item>
      <el-form-item label="平台" prop="platform">
        <el-input v-model="queryParams.platform" placeholder="如 WechatMiniProgram" clearable size="small" @keyup.enter.native="handleQuery"/>
      </el-form-item>
      <el-form-item label="分享方式" prop="fromType">
        <el-input v-model="queryParams.fromType" placeholder="forward/poster/link" clearable size="small" @keyup.enter.native="handleQuery"/>
      </el-form-item>
      <el-form-item label="业务场景" prop="shareScene">
        <el-input v-model="queryParams.shareScene" placeholder="如 /pages/goods/index" clearable size="small" @keyup.enter.native="handleQuery"/>
      </el-form-item>
      <el-form-item label="spm" prop="spm">
        <el-input v-model="queryParams.spm" placeholder="spm 模糊匹配" clearable size="small" @keyup.enter.native="handleQuery"/>
      </el-form-item>
      <el-form-item class="flex_one tr">
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button
          type="warning"
          plain
          icon="el-icon-download"
          size="mini"
          :loading="exportLoading"
          @click="handleExport"
          v-hasPermi="['mkt:shareLog:export']"
        >导出</el-button>
      </el-col>
    </el-row>

    <el-table v-loading="loading" :data="list" border empty-text="暂无分享记录">
      <el-table-column label="ID" prop="id" width="80" align="center"/>
      <el-table-column label="分享者ID" prop="memberId" width="110" align="center"/>
      <el-table-column label="访客ID" prop="openMemberId" width="110" align="center"/>
      <el-table-column label="页面类型" prop="pageType" width="110" align="center">
        <template slot-scope="{ row }">{{ row.pageType || '-' }}</template>
      </el-table-column>
      <el-table-column label="业务ID" prop="pageId" width="110" align="center">
        <template slot-scope="{ row }">{{ row.pageId || '-' }}</template>
      </el-table-column>
      <el-table-column label="平台" prop="platform" width="150" align="center">
        <template slot-scope="{ row }">{{ row.platform || '-' }}</template>
      </el-table-column>
      <el-table-column label="分享方式" prop="fromType" width="110" align="center">
        <template slot-scope="{ row }">{{ row.fromType || '-' }}</template>
      </el-table-column>
      <el-table-column label="业务场景" prop="shareScene" min-width="180" show-overflow-tooltip>
        <template slot-scope="{ row }">{{ row.shareScene || '-' }}</template>
      </el-table-column>
      <el-table-column label="spm" prop="spm" min-width="220" show-overflow-tooltip>
        <template slot-scope="{ row }">{{ row.spm || '-' }}</template>
      </el-table-column>
      <el-table-column label="分享时间" prop="createTime" width="180"/>
    </el-table>

    <InBody v-show="total>0">
      <pagination
        :total="total"
        :page.sync="queryParams.pageNum"
        :limit.sync="queryParams.pageSize"
        @pagination="getList"
      />
    </InBody>
  </div>
</template>

<script>
import { listShareLog, exportShareLog } from '@/api/mkt/shareLog'

function emptyQuery() {
  return {
    memberId: null,
    openMemberId: null,
    pageType: null,
    platform: null,
    fromType: null,
    shareScene: null,
    spm: null,
  }
}

export default {
  name: 'MktShareLog',
  data() {
    return {
      loading: true,
      exportLoading: false,
      showSearch: true,
      total: 0,
      list: [],
      queryParams: Object.assign({ pageNum: 1, pageSize: 10 }, emptyQuery()),
    }
  },
  created() {
    this.getList()
  },
  methods: {
    buildQuery() {
      const query = Object.assign({}, this.queryParams)
      delete query.pageNum
      delete query.pageSize
      // 空串不参与筛选；会员ID 转数字（后端为 Long）
      Object.keys(query).forEach(key => {
        const v = query[key]
        if (v === '' || v === null || v === undefined) {
          delete query[key]
        }
      })
      if (query.memberId !== undefined) query.memberId = Number(query.memberId)
      if (query.openMemberId !== undefined) query.openMemberId = Number(query.openMemberId)
      if (query.memberId !== undefined && Number.isNaN(query.memberId)) return null
      if (query.openMemberId !== undefined && Number.isNaN(query.openMemberId)) return null
      return query
    },
    getList() {
      const query = this.buildQuery()
      if (!query) {
        this.$modal.msgError('会员ID需为数字')
        return
      }
      this.loading = true
      const { pageNum, pageSize } = this.queryParams
      listShareLog(query, { page: pageNum - 1, size: pageSize }).then(res => {
        this.list = (res && res.content) || []
        this.total = (res && res.totalElements) || 0
        this.loading = false
      }).catch(() => {
        this.loading = false
        this.$modal.msgError('分享记录加载失败')
      })
    },
    handleQuery() {
      this.queryParams.pageNum = 1
      this.getList()
    },
    resetQuery() {
      this.resetForm('queryForm')
      this.queryParams = Object.assign({ pageNum: 1, pageSize: this.queryParams.pageSize }, emptyQuery())
      this.getList()
    },
    handleExport() {
      const query = this.buildQuery()
      if (!query) {
        this.$modal.msgError('会员ID需为数字')
        return
      }
      this.$modal.confirm('是否确认导出当前筛选条件下的分享记录？').then(() => {
        this.exportLoading = true
        return exportShareLog(query)
      }).then(response => {
        this.$download.download(response)
        this.exportLoading = false
      }).catch(() => {
        this.exportLoading = false
      })
    },
  },
}
</script>
