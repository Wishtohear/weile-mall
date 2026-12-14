<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="100px" size="medium" class="ry_form">
      <el-form-item label="申请类型">
        <el-select v-model="queryParams.applyType" clearable size="small" placeholder="全部">
          <el-option v-for="it in typeOptions" :key="it.value" :value="it.value" :label="it.label"/>
        </el-select>
      </el-form-item>
      <el-form-item label="审核状态">
        <el-select v-model="queryParams.auditStatus" clearable size="small" placeholder="全部">
          <el-option v-for="it in auditOptions" :key="it.value" :value="it.value" :label="it.label"/>
        </el-select>
      </el-form-item>
      <el-form-item class="flex_one tr">
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="list" border>
      <el-table-column label="ID" prop="id" width="80" align="center"/>
      <el-table-column label="申请类型" width="120" align="center">
        <template slot-scope="{ row }">
          <el-tag size="small">{{ typeText(row.applyType) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="申请人" width="180">
        <template slot-scope="{ row }">
          <p>{{ row.contactName || '-' }}</p>
          <p>{{ row.contactPhone || '-' }}</p>
          <p class="text-gray">会员ID：{{ row.memberId }}</p>
        </template>
      </el-table-column>
      <el-table-column label="企业 / 门店" min-width="160">
        <template slot-scope="{ row }">
          {{ row.companyName || row.storeName || '-' }}
        </template>
      </el-table-column>
      <el-table-column label="地区 / 地址" min-width="200" show-overflow-tooltip>
        <template slot-scope="{ row }">
          {{ [row.region, row.address].filter(Boolean).join(' ') || '-' }}
        </template>
      </el-table-column>
      <el-table-column label="营业执照">
        <template slot-scope="{ row }">
          <el-image
            v-if="row.licensePic"
            style="width: 60px; height: 60px"
            :src="row.licensePic"
            :preview-src-list="[row.licensePic]"
          />
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="申请说明" prop="remark" min-width="140" show-overflow-tooltip/>
      <el-table-column label="审核状态" width="100" align="center">
        <template slot-scope="{ row }">
          <el-tag :type="auditTagType(row.auditStatus)" size="small">{{ auditText(row.auditStatus) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="申请时间" width="170">
        <template slot-scope="{ row }">
          {{ row.createTime ? parseTime(row.createTime) : '-' }}
        </template>
      </el-table-column>
      <el-table-column label="审核信息" min-width="160">
        <template slot-scope="{ row }">
          <div v-if="row.auditTime">
            <p>{{ parseTime(row.auditTime) }}</p>
            <p class="text-danger">{{ row.auditRemark || '' }}</p>
          </div>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150" class-name="small-padding fixed-width">
        <template slot-scope="{ row }">
          <el-button
            v-if="row.auditStatus === 0"
            size="mini"
            type="text"
            icon="el-icon-check"
            @click="handleAudit(row, 1)"
            v-hasPermi="['ums:memberApply:audit']"
          >通过</el-button>
          <el-button
            v-if="row.auditStatus === 0"
            size="mini"
            type="text"
            icon="el-icon-close"
            @click="handleAudit(row, 2)"
            v-hasPermi="['ums:memberApply:audit']"
          >拒绝</el-button>
          <span v-if="row.auditStatus !== 0" class="text-gray">已处理</span>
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
import { auditMemberApply, listMemberApply } from '@/api/ums/memberApply'

export default {
  name: 'UmsMemberApply',
  data() {
    return {
      loading: true,
      showSearch: true,
      total: 0,
      list: [],
      typeOptions: [
        { value: 1, label: '企业会员' },
        { value: 2, label: '门店会员' },
        { value: 3, label: '成为代理' }
      ],
      auditOptions: [
        { value: 0, label: '待审核' },
        { value: 1, label: '已通过' },
        { value: 2, label: '已拒绝' }
      ],
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        applyType: null,
        auditStatus: null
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
      listMemberApply(query, pageReq).then(response => {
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
    handleAudit(row, auditStatus) {
      const label = auditStatus === 1 ? '通过' : '拒绝'
      this.$prompt(`请输入${label}原因（可留空）`, `${label}会员申请`, {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        inputType: 'textarea'
      }).then(({ value }) => {
        auditMemberApply({
          id: row.id,
          auditStatus: auditStatus,
          auditRemark: value
        }).then(() => {
          this.$modal.msgSuccess(`已${label}`)
          this.getList()
        })
      }).catch(() => {})
    },
    typeText(t) {
      const map = { 1: '企业会员', 2: '门店会员', 3: '成为代理' }
      return map[t] || '未知'
    },
    auditText(s) {
      const map = { 0: '待审核', 1: '已通过', 2: '已拒绝' }
      return map[s] || '未知'
    },
    auditTagType(s) {
      const map = { 0: 'warning', 1: 'success', 2: 'danger' }
      return map[s] || 'info'
    }
  }
}
</script>
