<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="100px" size="medium" class="ry_form">
      <el-form-item label="订单号" prop="orderNo">
        <el-input
          v-model="queryParams.orderNo"
          placeholder="订单号"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="分销商ID" prop="distributorId">
        <el-input v-model="queryParams.distributorId" placeholder="分销商ID" clearable size="small"/>
      </el-form-item>
      <el-form-item label="层级">
        <el-select v-model="queryParams.level" clearable size="small" placeholder="全部">
          <el-option :value="1" label="一级"/>
          <el-option :value="2" label="二级"/>
        </el-select>
      </el-form-item>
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
      <el-table-column label="订单号" prop="orderNo" min-width="170"/>
      <el-table-column label="分销商" width="120" align="center">
        <template slot-scope="{ row }">
          <p>ID：{{ row.distributorId }}</p>
          <p>会员：{{ row.memberId }}</p>
        </template>
      </el-table-column>
      <el-table-column label="下单人" width="110" align="center">
        <template slot-scope="{ row }">{{ row.fromMemberId || '-' }}</template>
      </el-table-column>
      <el-table-column label="订单金额" width="120" align="right">
        <template slot-scope="{ row }">{{ money(row.orderAmount) }}</template>
      </el-table-column>
      <el-table-column label="佣金比例" width="100" align="center">
        <template slot-scope="{ row }">{{ percent(row.rate) }}</template>
      </el-table-column>
      <el-table-column label="佣金" width="110" align="right">
        <template slot-scope="{ row }">
          <span class="text-danger">{{ money(row.amount) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="层级" width="90" align="center">
        <template slot-scope="{ row }">
          <el-tag :type="row.level === 2 ? 'warning' : 'success'" size="small">{{ levelText(row.level) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="100" align="center">
        <template slot-scope="{ row }">
          <el-tag :type="statusTagType(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="创建时间" width="170">
        <template slot-scope="{ row }">
          {{ row.createTime ? parseTime(row.createTime) : '-' }}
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
import { listCommissionLog } from '@/api/mkt/commissionLog'

export default {
  name: 'MktCommissionLog',
  data() {
    return {
      loading: true,
      showSearch: true,
      total: 0,
      list: [],
      statusOptions: [
        { value: 0, label: '待结算' },
        { value: 1, label: '可结算' },
        { value: 2, label: '已结算' },
        { value: 3, label: '已失效' }
      ],
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        orderNo: null,
        distributorId: null,
        level: null,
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
      listCommissionLog(query, pageReq).then(response => {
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
    statusText(status) {
      const map = { 0: '待结算', 1: '可结算', 2: '已结算', 3: '已失效' }
      return map[status] || '未知'
    },
    levelText(level) {
      return level === 2 ? '二级' : level === 1 ? '一级' : '未知'
    },
    statusTagType(status) {
      const map = { 0: 'warning', 1: 'primary', 2: 'success', 3: 'info' }
      return map[status] || 'info'
    },
    money(v) {
      if (v === null || v === undefined) {
        return '0.00'
      }
      return Number(v).toFixed(2)
    },
    percent(v) {
      if (v === null || v === undefined) {
        return '0%'
      }
      return (Number(v) * 100).toFixed(2).replace(/\.?0+$/, '') + '%'
    }
  }
}
</script>
