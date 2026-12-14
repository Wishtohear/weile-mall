<template>
  <div class="app-container">
    <el-form :model="queryParams" :inline="true" label-width="80px" size="medium" class="ry_form">
      <el-form-item label="模式">
        <el-select v-model="queryParams.mode" clearable size="small" placeholder="全部">
          <el-option :value="1" label="花色模式"/>
          <el-option :value="2" label="空间场景模式"/>
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="getList">搜索</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleAdd" v-hasPermi="['cms:vrFilter:add']">新增</el-button>
      </el-col>
    </el-row>

    <el-table v-loading="loading" :data="list" border>
      <el-table-column label="ID" prop="id" width="70" align="center"/>
      <el-table-column label="模式" width="120" align="center">
        <template slot-scope="{ row }">
          {{ row.mode === 1 ? '花色模式' : '空间场景模式' }}
        </template>
      </el-table-column>
      <el-table-column label="编码" prop="code" width="120"/>
      <el-table-column label="维度名" prop="name" width="140"/>
      <el-table-column label="取值（JSON）" prop="options" min-width="260" show-overflow-tooltip/>
      <el-table-column label="排序" prop="sort" width="80" align="center"/>
      <el-table-column label="显示状态" width="100" align="center">
        <template slot-scope="{ row }">
          <el-tag :type="row.showStatus === 1 ? 'success' : 'info'" size="small">
            {{ row.showStatus === 1 ? '显示' : '隐藏' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)" v-hasPermi="['cms:vrFilter:edit']">修改</el-button>
          <el-button size="mini" type="text" icon="el-icon-delete" @click="handleDelete(scope.row)" v-hasPermi="['cms:vrFilter:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog :title="title" :visible.sync="open" width="620px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="110px">
        <el-form-item label="模式" prop="mode">
          <el-radio-group v-model="form.mode">
            <el-radio :label="1">花色模式</el-radio>
            <el-radio :label="2">空间场景模式</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="维度编码" prop="code">
          <el-input v-model="form.code" placeholder="如 pattern / style / color / door / soft / position / area"/>
        </el-form-item>
        <el-form-item label="维度名" prop="name">
          <el-input v-model="form.name" placeholder="如 风格"/>
        </el-form-item>
        <el-form-item label="取值 JSON">
          <el-input
            v-model="form.options"
            type="textarea"
            :rows="5"
            placeholder='[{"value":"modern","label":"现代风格"},{"value":"french","label":"法式风格"}]'
          />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" controls-position="right"/>
        </el-form-item>
        <el-form-item label="显示状态">
          <el-radio-group v-model="form.showStatus">
            <el-radio :label="1">显示</el-radio>
            <el-radio :label="0">隐藏</el-radio>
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
import { addVrFilter, delVrFilter, getVrFilter, listVrFilter, updateVrFilter } from '@/api/cms/vr'

export default {
  name: 'CmsVrFilter',
  data() {
    return {
      loading: true,
      list: [],
      title: '',
      open: false,
      queryParams: { mode: null },
      form: {},
      rules: {
        mode: [{ required: true, message: '请选择模式', trigger: 'change' }],
        code: [{ required: true, message: '编码不能为空', trigger: 'blur' }],
        name: [{ required: true, message: '维度名不能为空', trigger: 'blur' }]
      }
    }
  },
  created() {
    this.getList()
  },
  methods: {
    getList() {
      this.loading = true
      listVrFilter(this.queryParams).then(res => {
        this.list = res || []
        this.loading = false
      }).catch(() => {
        this.loading = false
      })
    },
    reset() {
      this.form = { id: null, mode: 1, code: null, name: null, options: '[]', sort: 0, showStatus: 1 }
      this.resetForm('form')
    },
    cancel() {
      this.open = false
      this.reset()
    },
    handleAdd() {
      this.reset()
      this.open = true
      this.title = '新增 VR 筛选维度'
    },
    handleUpdate(row) {
      this.reset()
      getVrFilter(row.id).then(res => {
        if (res) this.form = res
        this.open = true
        this.title = '修改 VR 筛选维度'
      })
    },
    validateOptions() {
      if (!this.form.options || !this.form.options.trim()) {
        this.form.options = '[]'
        return true
      }
      try {
        const arr = JSON.parse(this.form.options)
        if (!Array.isArray(arr)) {
          this.$modal.msgError('取值必须是 JSON 数组')
          return false
        }
        return true
      } catch (e) {
        this.$modal.msgError('取值不是合法 JSON：' + e.message)
        return false
      }
    },
    submitForm() {
      this.$refs['form'].validate(valid => {
        if (!valid) return
        if (!this.validateOptions()) return
        const done = () => {
          this.$modal.msgSuccess(this.form.id != null ? '修改成功' : '新增成功')
          this.open = false
          this.getList()
        }
        if (this.form.id != null) updateVrFilter(this.form).then(done)
        else addVrFilter(this.form).then(done)
      })
    },
    handleDelete(row) {
      this.$modal.confirm('是否确认删除筛选维度「' + row.name + '」？').then(() => {
        return delVrFilter(row.id)
      }).then(() => {
        this.$modal.msgSuccess('删除成功')
        this.getList()
      }).catch(() => {})
    }
  }
}
</script>
