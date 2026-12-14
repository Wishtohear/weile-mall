<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="100px" size="medium" class="ry_form">
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" clearable size="small" placeholder="全部">
          <el-option v-for="it in statusOptions" :key="it.value" :value="it.value" :label="it.label"/>
        </el-select>
      </el-form-item>
      <el-form-item label="会员ID" prop="memberId">
        <el-input
          v-model="queryParams.memberId"
          placeholder="会员ID"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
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
          <p>{{ row.realName || '-' }} / {{ row.phone || '-' }}</p>
        </template>
      </el-table-column>
      <el-table-column label="等级" prop="level" width="80" align="center"/>
      <el-table-column label="状态" width="100" align="center">
        <template slot-scope="{ row }">
          <el-tag :type="statusTagType(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="佣金（元）" width="240">
        <template slot-scope="{ row }">
          <p>累计：{{ money(row.totalCommission) }}</p>
          <p>可结算：{{ money(row.settledCommission) }}</p>
          <p>冻结中：{{ money(row.frozenCommission) }}</p>
        </template>
      </el-table-column>
      <el-table-column label="申请时间" width="170">
        <template slot-scope="{ row }">
          {{ row.applyTime ? parseTime(row.applyTime) : '-' }}
        </template>
      </el-table-column>
      <el-table-column label="审核信息" min-width="180">
        <template slot-scope="{ row }">
          <div v-if="row.auditTime">
            <p>{{ parseTime(row.auditTime) }}</p>
            <p class="text-danger">{{ row.auditRemark || '' }}</p>
          </div>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" class-name="small-padding fixed-width">
        <template slot-scope="{ row }">
          <el-button
            v-if="row.status === 0"
            size="mini"
            type="text"
            icon="el-icon-check"
            @click="handleAudit(row, 1)"
            v-hasPermi="['mkt:distributor:audit']"
          >通过</el-button>
          <el-button
            v-if="row.status === 0"
            size="mini"
            type="text"
            icon="el-icon-close"
            @click="handleAudit(row, 3)"
            v-hasPermi="['mkt:distributor:audit']"
          >拒绝</el-button>
          <el-button
            v-if="row.status === 1"
            size="mini"
            type="text"
            icon="el-icon-lock"
            @click="handleChangeStatus(row, 2)"
            v-hasPermi="['mkt:distributor:status']"
          >冻结</el-button>
          <el-button
            v-if="row.status === 2"
            size="mini"
            type="text"
            icon="el-icon-unlock"
            @click="handleChangeStatus(row, 1)"
            v-hasPermi="['mkt:distributor:status']"
          >解冻</el-button>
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
import { auditDistributor, changeDistributorStatus, listDistributor } from '@/api/mkt/distributor'

export default {
  name: 'MktDistributor',
  data() {
    return {
      loading: true,
      showSearch: true,
      total: 0,
      list: [],
      statusOptions: [
        { value: 0, label: '待审核' },
        { value: 1, label: '正常' },
        { value: 2, label: '已冻结' },
        { value: 3, label: '已拒绝' }
      ],
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        status: null,
        memberId: null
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
      listDistributor(query, pageReq).then(response => {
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
      this.$prompt(`请输入${label}原因（可留空）`, `${label}分销商申请`, {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        inputType: 'textarea'
      }).then(({ value }) => {
        auditDistributor({
          id: row.id,
          status: status,
          auditRemark: value
        }).then(() => {
          this.$modal.msgSuccess(`已${label}`)
          this.getList()
        })
      }).catch(() => {})
    },
    handleChangeStatus(row, status) {
      const label = status === 2 ? '冻结' : '解冻'
      this.$modal.confirm(`是否确认${label}该分销商？`).then(() => {
        return changeDistributorStatus({ id: row.id, status: status })
      }).then(() => {
        this.$modal.msgSuccess(`已${label}`)
        this.getList()
      }).catch(() => {})
    },
    statusText(status) {
      const map = { 0: '待审核', 1: '正常', 2: '已冻结', 3: '已拒绝' }
      return map[status] || '未知'
    },
    statusTagType(status) {
      const map = { 0: 'warning', 1: 'success', 2: 'info', 3: 'danger' }
      return map[status] || 'info'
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
