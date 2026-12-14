<template>
  <div class="app-container">
    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleAdd" v-hasPermi="['cms:vrSpace:add']">新增</el-button>
      </el-col>
    </el-row>

    <el-table v-loading="loading" :data="list" border>
      <el-table-column label="ID" prop="id" width="70" align="center"/>
      <el-table-column label="缩略图" width="100">
        <template slot-scope="{ row }">
          <el-image v-if="row.thumb" style="width: 64px; height: 64px" :src="row.thumb" :preview-src-list="[row.thumb]"/>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="空间名" prop="name" min-width="140"/>
      <el-table-column label="面积" prop="area" width="120"/>
      <el-table-column label="面积区间" prop="areaRange" width="140"/>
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
          <el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)" v-hasPermi="['cms:vrSpace:edit']">修改</el-button>
          <el-button size="mini" type="text" icon="el-icon-delete" @click="handleDelete(scope.row)" v-hasPermi="['cms:vrSpace:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog :title="title" :visible.sync="open" width="520px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="空间名" prop="name">
          <el-input v-model="form.name" placeholder="如 客厅/餐厅"/>
        </el-form-item>
        <el-form-item label="缩略图">
          <oss-image-upload v-model="form.thumb" :limit="1"/>
        </el-form-item>
        <el-form-item label="面积">
          <el-input v-model="form.area" placeholder="如 110平"/>
        </el-form-item>
        <el-form-item label="面积区间">
          <el-input v-model="form.areaRange" placeholder="如 100-120平"/>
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
import { addVrSpace, delVrSpace, getVrSpace, listVrSpace, updateVrSpace } from '@/api/cms/vr'

export default {
  name: 'CmsVrSpace',
  data() {
    return {
      loading: true,
      list: [],
      title: '',
      open: false,
      form: {},
      rules: {
        name: [{ required: true, message: '空间名不能为空', trigger: 'blur' }]
      }
    }
  },
  created() {
    this.getList()
  },
  methods: {
    getList() {
      this.loading = true
      listVrSpace().then(res => {
        this.list = res || []
        this.loading = false
      }).catch(() => {
        this.loading = false
      })
    },
    reset() {
      this.form = { id: null, name: null, thumb: null, area: null, areaRange: null, sort: 0, showStatus: 1 }
      this.resetForm('form')
    },
    cancel() {
      this.open = false
      this.reset()
    },
    handleAdd() {
      this.reset()
      this.open = true
      this.title = '新增 VR 户型'
    },
    handleUpdate(row) {
      this.reset()
      getVrSpace(row.id).then(res => {
        if (res) this.form = res
        this.open = true
        this.title = '修改 VR 户型'
      })
    },
    submitForm() {
      this.$refs['form'].validate(valid => {
        if (!valid) return
        const done = () => {
          this.$modal.msgSuccess(this.form.id != null ? '修改成功' : '新增成功')
          this.open = false
          this.getList()
        }
        if (this.form.id != null) updateVrSpace(this.form).then(done)
        else addVrSpace(this.form).then(done)
      })
    },
    handleDelete(row) {
      this.$modal.confirm('是否确认删除户型「' + row.name + '」？').then(() => {
        return delVrSpace(row.id)
      }).then(() => {
        this.$modal.msgSuccess('删除成功')
        this.getList()
      }).catch(() => {})
    }
  }
}
</script>
