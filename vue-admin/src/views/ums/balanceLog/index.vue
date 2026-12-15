<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="90px" size="medium" class="ry_form">
      <el-form-item label="会员ID" prop="memberId">
        <el-input v-model="queryParams.memberId" placeholder="会员ID" clearable size="small" @keyup.enter.native="handleQuery"/>
      </el-form-item>
      <el-form-item label="类型">
        <el-select v-model="queryParams.type" clearable size="small" placeholder="全部">
          <el-option :value="1" label="佣金转入"/>
          <el-option :value="2" label="其他支出"/>
        </el-select>
      </el-form-item>
      <el-form-item class="flex_one tr">
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="list" border>
      <el-table-column label="ID" prop="id" width="70" align="center"/>
      <el-table-column label="会员ID" prop="memberId" width="120" align="center"/>
      <el-table-column label="变动类型" width="120" align="center">
        <template slot-scope="{ row }">
          <el-tag :type="row.type === 1 ? 'success' : 'info'" size="small">{{ typeText(row.type) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="变动金额" width="130" align="right">
        <template slot-scope="{ row }">
          <span :class="Number(row.amount) >= 0 ? 'text-success' : 'text-danger'">
            {{ Number(row.amount) >= 0 ? '+' : '' }}{{ money(row.amount) }}
          </span>
        </template>
      </el-table-column>
      <el-table-column label="变动后余额" width="130" align="right">
        <template slot-scope="{ row }">{{ money(row.balanceAfter) }}</template>
      </el-table-column>
      <el-table-column label="备注" prop="remark" min-width="160"/>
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
import { listBalanceLog } from '@/api/ums/balanceLog'

export default {
  name: 'UmsBalanceLog',
  data() {
    return {
      loading: true,
      showSearch: true,
      total: 0,
      list: [],
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        memberId: null,
        type: null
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
      const query = { ...this.queryParams }
      delete query.pageNum
      delete query.pageSize
      if (query.memberId === '') query.memberId = null
      listBalanceLog(query, { page: pageNum - 1, size: pageSize }).then(res => {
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
      this.queryParams.memberId = null
      this.queryParams.type = null
      this.handleQuery()
    },
    typeText(type) {
      return type === 1 ? '佣金转入' : type === 2 ? '其他支出' : '未知'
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

<style lang="scss" scoped>
.text-success {
  color: #67c23a;
}
.text-danger {
  color: #f56c6c;
}
</style>
