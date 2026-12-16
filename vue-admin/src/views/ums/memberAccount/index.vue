<template>
  <div class="app-container">
    <el-alert
      type="info"
      :closable="false"
      title="会员点数维护"
      description="点数为参考小程序「已用点数 / 总点数」口径，与积分不互通。编辑时后端按主键全字段更新，页面会先取账户详情再合并提交，避免把未展示字段写成空值。"
      class="mb20"
    />

    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="80px" size="medium" class="ry_form">
      <el-form-item label="会员ID" prop="memberId">
        <el-input v-model="queryParams.memberId" placeholder="按会员ID精确查询" clearable size="small" @keyup.enter.native="handleQuery"/>
      </el-form-item>
      <el-form-item class="flex_one tr">
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="list" border empty-text="暂无会员账户数据">
      <el-table-column label="会员ID" prop="memberId" width="140" align="center"/>
      <el-table-column label="可用点数" width="120" align="right">
        <template slot-scope="{ row }">{{ num(row.pointBalance) }}</template>
      </el-table-column>
      <el-table-column label="已用点数" width="120" align="right">
        <template slot-scope="{ row }">{{ num(row.pointUsed) }}</template>
      </el-table-column>
      <el-table-column label="累计获得点数" width="130" align="right">
        <template slot-scope="{ row }">{{ num(row.pointTotal) }}</template>
      </el-table-column>
      <el-table-column label="积分余额" width="120" align="right">
        <template slot-scope="{ row }">{{ num(row.integralBalance) }}</template>
      </el-table-column>
      <el-table-column label="历史总积分" width="120" align="right">
        <template slot-scope="{ row }">{{ num(row.totalIntegralBalance) }}</template>
      </el-table-column>
      <el-table-column label="钱包余额(元)" width="130" align="right">
        <template slot-scope="{ row }">{{ money(row.moneyBalance) }}</template>
      </el-table-column>
      <el-table-column label="更新时间" prop="updateTime" width="180"/>
      <el-table-column label="操作" width="90" align="center">
        <template slot-scope="{ row }">
          <el-button
            type="text"
            icon="el-icon-edit"
            size="mini"
            v-hasPermi="['ums:memberAccount:edit']"
            @click="handleEdit(row)"
          >维护点数</el-button>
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

    <el-dialog title="维护点数" :visible.sync="open" width="480px" append-to-body>
      <el-form ref="form" :model="form" label-width="120px">
        <el-form-item label="会员ID">
          <el-input :value="form.memberId" disabled/>
        </el-form-item>
        <el-form-item label="可用点数">
          <el-input-number v-model="form.pointBalance" :min="0" :precision="2" :controls="false"/>
        </el-form-item>
        <el-form-item label="已用点数">
          <el-input-number v-model="form.pointUsed" :min="0" :precision="2" :controls="false"/>
        </el-form-item>
        <el-form-item label="累计获得点数">
          <el-input-number v-model="form.pointTotal" :min="0" :precision="2" :controls="false"/>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" :loading="saving" @click="submitForm">确 定</el-button>
        <el-button @click="open = false">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listMemberAccount, getMemberAccount, updateMemberAccount } from '@/api/ums/memberAccount'

function emptyForm() {
  return {
    memberId: null,
    pointBalance: 0,
    pointUsed: 0,
    pointTotal: 0,
  }
}

export default {
  name: 'UmsMemberAccount',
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
      },
      open: false,
      saving: false,
      // 详情原值：提交时与编辑值合并成完整对象（后端按主键全字段更新）
      detail: null,
      form: emptyForm(),
    }
  },
  created() {
    this.getList()
  },
  methods: {
    getList() {
      this.loading = true
      const { pageNum, pageSize, memberId } = this.queryParams
      // 空串不参与精确匹配
      const query = memberId === '' || memberId === null || memberId === undefined ? {} : { memberId }
      listMemberAccount(query, { page: pageNum - 1, size: pageSize }).then(res => {
        this.list = (res && res.content) || []
        this.total = (res && res.totalElements) || 0
        this.loading = false
      }).catch(() => {
        this.loading = false
        this.$modal.msgError('会员账户列表加载失败')
      })
    },
    handleQuery() {
      this.queryParams.pageNum = 1
      this.getList()
    },
    resetQuery() {
      this.resetForm('queryForm')
      this.queryParams.memberId = null
      this.handleQuery()
    },
    handleEdit(row) {
      getMemberAccount(row.memberId).then(res => {
        // 该接口返回实体本体（无 AjaxResult 包装），拦截器已解包
        const data = res || null
        if (!data) {
          this.$modal.msgError('未找到该会员的账户信息')
          return
        }
        this.detail = data
        this.form = {
          memberId: data.memberId,
          pointBalance: data.pointBalance != null ? Number(data.pointBalance) : 0,
          pointUsed: data.pointUsed != null ? Number(data.pointUsed) : 0,
          pointTotal: data.pointTotal != null ? Number(data.pointTotal) : 0,
        }
        this.open = true
      }).catch(() => {
        this.$modal.msgError('会员账户详情加载失败')
      })
    },
    submitForm() {
      if (!this.detail) {
        this.$modal.msgError('缺少账户详情，请重新打开')
        return
      }
      const { pointBalance, pointUsed, pointTotal } = this.form
      if (pointUsed > pointTotal) {
        this.$modal.msgError('已用点数不能大于累计获得点数')
        return
      }
      const payload = Object.assign({}, this.detail, {
        pointBalance: this.toNum(pointBalance),
        pointUsed: this.toNum(pointUsed),
        pointTotal: this.toNum(pointTotal),
      })
      this.saving = true
      updateMemberAccount(payload).then(() => {
        this.$modal.msgSuccess('保存成功')
        this.open = false
        this.getList()
      }).catch(() => {
        this.$modal.msgError('保存失败，请稍后重试')
      }).finally(() => {
        this.saving = false
      })
    },
    toNum(v) {
      const n = Number(v)
      return Number.isNaN(n) ? 0 : n
    },
    num(v) {
      if (v === null || v === undefined) {
        return '0'
      }
      return String(Number(v))
    },
    money(v) {
      if (v === null || v === undefined) {
        return '0.00'
      }
      return Number(v).toFixed(2)
    },
  },
}
</script>
