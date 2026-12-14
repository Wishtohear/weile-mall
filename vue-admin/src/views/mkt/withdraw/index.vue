<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="100px" size="medium" class="ry_form">
      <el-form-item label="状态">
        <el-select v-model="queryParams.status" clearable size="small" placeholder="全部">
          <el-option v-for="it in statusOptions" :key="it.value" :value="it.value" :label="it.label"/>
        </el-select>
      </el-form-item>
      <el-form-item class="flex_one tr">
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="list" border>
      <el-table-column label="ID" prop="id" width="80" align="center"/>
      <el-table-column label="会员" width="200">
        <template slot-scope="{ row }">
          <p>会员ID：{{ row.memberId }}</p>
          <p>分销商ID：{{ row.distributorId }}</p>
        </template>
      </el-table-column>
      <el-table-column label="金额（元）" width="200">
        <template slot-scope="{ row }">
          <p>申请：<span class="text-danger">{{ money(row.amount) }}</span></p>
          <p>手续费：{{ money(row.fee) }}</p>
          <p>实到：{{ money(row.realAmount) }}</p>
        </template>
      </el-table-column>
      <el-table-column label="渠道" width="110" align="center">
        <template slot-scope="{ row }">{{ channelText(row.channel) }}</template>
      </el-table-column>
      <el-table-column label="收款账户" prop="accountInfo" min-width="140" show-overflow-tooltip/>
      <el-table-column label="状态" width="130" align="center">
        <template slot-scope="{ row }">
          <el-tag :type="statusTagType(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="申请时间" width="170">
        <template slot-scope="{ row }">
          {{ row.createTime ? parseTime(row.createTime) : '-' }}
        </template>
      </el-table-column>
      <el-table-column label="审核/打款" min-width="180">
        <template slot-scope="{ row }">
          <div v-if="row.auditTime">
            <p>{{ parseTime(row.auditTime) }}</p>
            <p class="text-danger">{{ row.auditRemark || '' }}</p>
          </div>
          <div v-if="row.payTime">
            <p>打款：{{ parseTime(row.payTime) }}</p>
            <p>单号：{{ row.payNo || '-' }}</p>
          </div>
          <span v-if="!row.auditTime && !row.payTime">-</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="180" class-name="small-padding fixed-width">
        <template slot-scope="{ row }">
          <el-button
            v-if="row.status === 0"
            size="mini"
            type="text"
            icon="el-icon-check"
            @click="handleAudit(row, 1)"
            v-hasPermi="['mkt:withdraw:audit']"
          >通过</el-button>
          <el-button
            v-if="row.status === 0"
            size="mini"
            type="text"
            icon="el-icon-close"
            @click="handleAudit(row, 3)"
            v-hasPermi="['mkt:withdraw:audit']"
          >拒绝</el-button>
          <el-button
            v-if="row.status === 1"
            size="mini"
            type="text"
            icon="el-icon-money"
            @click="handlePay(row)"
            v-hasPermi="['mkt:withdraw:pay']"
          >确认打款</el-button>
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
  </div>
</template>

<script>
import { auditWithdraw, listWithdraw, payWithdraw } from '@/api/mkt/withdraw'

export default {
  name: 'MktWithdraw',
  data() {
    return {
      loading: true,
      showSearch: true,
      total: 0,
      list: [],
      statusOptions: [
        { value: 0, label: '待审核' },
        { value: 1, label: '已通过（打款中）' },
        { value: 2, label: '已打款' },
        { value: 3, label: '已拒绝' }
      ],
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        status: null
      }
    }
  },
  created() {
    this.getList()
  },
  methods: {
    getList() {
      this.loading = true
      const { pageNum, pageSize } = this.queryParams
      const query = { ...this.queryParams, pageNum: undefined, pageSize: undefined }
      const pageReq = { page: pageNum - 1, size: pageSize }
      listWithdraw(query, pageReq).then(response => {
        const { content, totalElements } = response
        this.list = content
        this.total = totalElements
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
      this.handleQuery()
    },
    handleAudit(row, status) {
      const label = status === 1 ? '通过' : '拒绝'
      this.$prompt(`请输入${label}原因（可留空）`, `${label}提现申请`, {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        inputType: 'textarea'
      }).then(({ value }) => {
        auditWithdraw({
          id: row.id,
          status: status,
          auditRemark: value
        }).then(() => {
          this.$modal.msgSuccess(`已${label}`)
          this.getList()
        })
      }).catch(() => {})
    },
    handlePay(row) {
      this.$prompt('请输入打款单号', '确认打款', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        inputPattern: /\S+/,
        inputErrorMessage: '打款单号不能为空'
      }).then(({ value }) => {
        payWithdraw({ id: row.id, payNo: value }).then(() => {
          this.$modal.msgSuccess('打款完成')
          this.getList()
        })
      }).catch(() => {})
    },
    statusText(status) {
      const map = { 0: '待审核', 1: '已通过', 2: '已打款', 3: '已拒绝' }
      return map[status] || '未知'
    },
    statusTagType(status) {
      const map = { 0: 'warning', 1: 'primary', 2: 'success', 3: 'danger' }
      return map[status] || 'info'
    },
    channelText(channel) {
      const map = { 1: '微信零钱', 2: '银行卡', 3: '支付宝' }
      return map[channel] || '-'
    },
    money(v) {
      if (v === null || v === undefined) {
        return '0.00'
      }
      return Number(v).toFixed(2)
    }
  }
}
</script>
