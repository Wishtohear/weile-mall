<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="90px" size="medium" class="ry_form">
      <el-form-item label="会员ID" prop="memberId">
        <el-input v-model="queryParams.memberId" placeholder="会员ID" clearable size="small" @keyup.enter.native="handleQuery"/>
      </el-form-item>
      <el-form-item label="类型">
        <el-select v-model="queryParams.opType" clearable size="small" placeholder="全部">
          <el-option :value="1" label="收入"/>
          <el-option :value="2" label="支出"/>
          <el-option :value="3" label="其他"/>
        </el-select>
      </el-form-item>
      <el-form-item label="子类型">
        <el-select v-model="queryParams.subOpType" clearable size="small" placeholder="全部">
          <el-option :value="11" label="签到"/>
          <el-option :value="12" label="消费获得"/>
          <el-option :value="21" label="退款扣除积分"/>
        </el-select>
      </el-form-item>
      <el-form-item label="订单ID" prop="orderId">
        <el-input v-model="queryParams.orderId" placeholder="订单ID" clearable size="small" @keyup.enter.native="handleQuery"/>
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
          v-hasPermi="['act:integralHistory:export']"
        >导出</el-button>
      </el-col>
    </el-row>

    <el-table v-loading="loading" :data="list" border empty-text="暂无积分流水">
      <el-table-column label="ID" prop="id" width="80" align="center"/>
      <el-table-column label="会员ID" prop="memberId" width="140" align="center"/>
      <el-table-column label="变动积分" width="120" align="right">
        <template slot-scope="{ row }">
          <span :class="Number(row.amount) >= 0 ? 'text-success' : 'text-danger'">
            {{ Number(row.amount) >= 0 ? '+' : '' }}{{ num(row.amount) }}
          </span>
        </template>
      </el-table-column>
      <el-table-column label="类型" width="100" align="center">
        <template slot-scope="{ row }">
          <el-tag :type="row.opType === 1 ? 'success' : (row.opType === 2 ? 'danger' : 'info')" size="small">
            {{ opTypeText(row.opType) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="子类型" width="130" align="center">
        <template slot-scope="{ row }">{{ subOpTypeText(row.subOpType) }}</template>
      </el-table-column>
      <el-table-column label="订单金额" width="120" align="right">
        <template slot-scope="{ row }">{{ money(row.orderAmount) }}</template>
      </el-table-column>
      <el-table-column label="订单ID" prop="orderId" width="150" align="center"/>
      <el-table-column label="变动时间" prop="createTime" width="180"/>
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
import { listIntegralHistory, exportIntegralHistory } from '@/api/act/integralHistory'

export default {
  name: 'ActIntegralHistory',
  data() {
    return {
      loading: true,
      exportLoading: false,
      showSearch: true,
      total: 0,
      list: [],
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        memberId: null,
        opType: null,
        subOpType: null,
        orderId: null,
      },
    }
  },
  created() {
    this.getList()
  },
  methods: {
    getList() {
      this.loading = true
      const { pageNum, pageSize } = this.queryParams
      const query = { ...this.queryParams }
      delete query.pageNum
      delete query.pageSize
      // 空串不参与精确匹配
      if (query.memberId === '') query.memberId = null
      if (query.orderId === '') query.orderId = null
      listIntegralHistory(query, { page: pageNum - 1, size: pageSize }).then(res => {
        this.list = (res && res.content) || []
        this.total = (res && res.totalElements) || 0
        this.loading = false
      }).catch(() => {
        this.loading = false
        this.$modal.msgError('积分流水加载失败')
      })
    },
    handleQuery() {
      this.queryParams.pageNum = 1
      this.getList()
    },
    resetQuery() {
      this.resetForm('queryForm')
      this.queryParams.memberId = null
      this.queryParams.opType = null
      this.queryParams.subOpType = null
      this.queryParams.orderId = null
      this.handleQuery()
    },
    handleExport() {
      const query = { ...this.queryParams }
      delete query.pageNum
      delete query.pageSize
      if (query.memberId === '') delete query.memberId
      if (query.orderId === '') delete query.orderId
      this.$modal.confirm('是否确认导出当前筛选条件下的积分流水？').then(() => {
        this.exportLoading = true
        return exportIntegralHistory(query)
      }).then(response => {
        this.$download.download(response)
        this.exportLoading = false
      }).catch(() => {
        this.exportLoading = false
      })
    },
    opTypeText(type) {
      if (type === 1) return '收入'
      if (type === 2) return '支出'
      if (type === 3) return '其他'
      return '未知'
    },
    subOpTypeText(sub) {
      if (sub === 11) return '签到'
      if (sub === 12) return '消费获得'
      if (sub === 21) return '退款扣除积分'
      return sub === null || sub === undefined ? '-' : String(sub)
    },
    num(v) {
      if (v === null || v === undefined) return '0'
      return String(Number(v))
    },
    money(v) {
      if (v === null || v === undefined) return '0.00'
      return Number(v).toFixed(2)
    },
  },
}
</script>

<style lang="scss" scoped>
.text-success {
  color: #67c23a;
}
.text-danger {
  color: #f56c6c;
}
</style>
