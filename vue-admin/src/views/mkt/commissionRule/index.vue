<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="100px" size="medium" class="ry_form">
      <el-form-item label="启用状态">
        <el-select v-model="queryParams.enableStatus" clearable size="small" placeholder="全部">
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
        <el-button
          type="primary"
          plain
          icon="el-icon-plus"
          size="mini"
          @click="handleAdd"
          v-hasPermi="['mkt:commissionRule:add']"
        >新增</el-button>
      </el-col>
    </el-row>

    <el-table v-loading="loading" :data="list" border>
      <el-table-column label="ID" prop="id" width="80" align="center"/>
      <el-table-column label="规则名称" prop="name" min-width="160"/>
      <el-table-column label="适用等级" prop="level" width="100" align="center">
        <template slot-scope="{ row }">
          {{ row.level === 0 ? '默认（全部）' : row.level + ' 级' }}
        </template>
      </el-table-column>
      <el-table-column label="一级佣金" width="110" align="center">
        <template slot-scope="{ row }">{{ percent(row.rate1) }}</template>
      </el-table-column>
      <el-table-column label="二级佣金" width="110" align="center">
        <template slot-scope="{ row }">{{ percent(row.rate2) }}</template>
      </el-table-column>
      <el-table-column label="计算基数" width="120" align="center">
        <template slot-scope="{ row }">
          {{ row.calcBase === 2 ? '按利润' : '按订单实付' }}
        </template>
      </el-table-column>
      <el-table-column label="结算天数" prop="settleDays" width="100" align="center"/>
      <el-table-column label="启用状态" width="100" align="center">
        <template slot-scope="{ row }">
          <el-tag :type="row.enableStatus === 1 ? 'success' : 'info'" size="small">
            {{ row.enableStatus === 1 ? '启用' : '停用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)" v-hasPermi="['mkt:commissionRule:edit']">修改</el-button>
          <el-button size="mini" type="text" icon="el-icon-delete" @click="handleDelete(scope.row)" v-hasPermi="['mkt:commissionRule:remove']">删除</el-button>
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

    <el-dialog :title="title" :visible.sync="open" width="560px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="120px">
        <el-form-item label="规则名称" prop="name">
          <el-input v-model="form.name" placeholder="如 默认分销规则"/>
        </el-form-item>
        <el-form-item label="适用等级" prop="level">
          <el-input-number v-model="form.level" :min="0" :max="9" controls-position="right"/>
          <span class="ml10 text-gray">0 表示对全部等级生效</span>
        </el-form-item>
        <el-form-item label="一级佣金比例" prop="rate1">
          <el-input-number v-model="form.rate1" :min="0" :max="1" :step="0.01" :precision="4" controls-position="right"/>
          <span class="ml10 text-gray">0.1 = 10%</span>
        </el-form-item>
        <el-form-item label="二级佣金比例" prop="rate2">
          <el-input-number v-model="form.rate2" :min="0" :max="1" :step="0.01" :precision="4" controls-position="right"/>
          <span class="ml10 text-gray">0.05 = 5%，留 0 则不计二级佣金</span>
        </el-form-item>
        <el-form-item label="计算基数" prop="calcBase">
          <el-radio-group v-model="form.calcBase">
            <el-radio :label="1">按订单实付</el-radio>
            <el-radio :label="2">按利润</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="结算天数" prop="settleDays">
          <el-input-number v-model="form.settleDays" :min="0" :max="365" controls-position="right"/>
          <span class="ml10 text-gray">订单完成后 N 天可结算</span>
        </el-form-item>
        <el-form-item label="启用状态">
          <el-radio-group v-model="form.enableStatus">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">停用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import {
  addCommissionRule,
  delCommissionRule,
  getCommissionRule,
  listCommissionRule,
  updateCommissionRule
} from '@/api/mkt/commissionRule'

export default {
  name: 'MktCommissionRule',
  data() {
    return {
      loading: true,
      showSearch: true,
      total: 0,
      list: [],
      title: '',
      open: false,
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        enableStatus: null
      },
      form: {},
      rules: {
        name: [{ required: true, message: '规则名称不能为空', trigger: 'blur' }],
        rate1: [{ required: true, message: '一级佣金比例不能为空', trigger: 'blur' }]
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
      listCommissionRule(query, pageReq).then(response => {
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
    reset() {
      this.form = {
        id: null,
        name: null,
        level: 0,
        rate1: 0.1,
        rate2: 0.05,
        calcBase: 1,
        settleDays: 15,
        enableStatus: 1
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
      this.title = '新增佣金规则'
    },
    handleUpdate(row) {
      this.reset()
      getCommissionRule(row.id).then(response => {
        this.form = response
        this.open = true
        this.title = '修改佣金规则'
      })
    },
    submitForm() {
      this.$refs['form'].validate(valid => {
        if (!valid) {
          return
        }
        const done = () => {
          this.$modal.msgSuccess(this.form.id != null ? '修改成功' : '新增成功')
          this.open = false
          this.getList()
        }
        if (this.form.id != null) {
          updateCommissionRule(this.form).then(done)
        } else {
          addCommissionRule(this.form).then(done)
        }
      })
    },
    handleDelete(row) {
      this.$modal.confirm('是否确认删除该佣金规则？').then(() => {
        return delCommissionRule(row.id)
      }).then(() => {
        this.$modal.msgSuccess('删除成功')
        this.getList()
      }).catch(() => {})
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
