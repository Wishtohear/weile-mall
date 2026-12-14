<template>
  <div class="app-container">
    <el-form :model="queryParams" :inline="true" label-width="80px" size="medium" class="ry_form">
      <el-form-item label="分组">
        <el-select v-model="queryParams.groupId" clearable size="small" placeholder="全部">
          <el-option :value="1" label="高光类"/>
          <el-option :value="2" label="哑光类"/>
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="getList">搜索</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleAdd" v-hasPermi="['cms:vrMaterial:add']">新增</el-button>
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
      <el-table-column label="名称" prop="name" min-width="140"/>
      <el-table-column label="编号" prop="code" min-width="150"/>
      <el-table-column label="分组" width="100" align="center">
        <template slot-scope="{ row }">
          {{ row.groupName || (row.groupId === 2 ? '哑光类' : '高光类') }}
        </template>
      </el-table-column>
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
          <el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)" v-hasPermi="['cms:vrMaterial:edit']">修改</el-button>
          <el-button size="mini" type="text" icon="el-icon-delete" @click="handleDelete(scope.row)" v-hasPermi="['cms:vrMaterial:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog :title="title" :visible.sync="open" width="560px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="分组">
          <el-select v-model="form.groupId" placeholder="请选择分组">
            <el-option :value="1" label="高光类"/>
            <el-option :value="2" label="哑光类"/>
          </el-select>
        </el-form-item>
        <el-form-item label="分组名称">
          <el-input v-model="form.groupName" placeholder="如 高光类 / 哑光类"/>
        </el-form-item>
        <el-form-item label="名称" prop="name">
          <el-input v-model="form.name" placeholder="如 幕影"/>
        </el-form-item>
        <el-form-item label="编号">
          <el-input v-model="form.code" placeholder="如 PW2810-SP12"/>
        </el-form-item>
        <el-form-item label="缩略图">
          <oss-image-upload v-model="form.thumb" :limit="1"/>
        </el-form-item>
        <el-form-item label="纹理大图">
          <oss-image-upload v-model="form.textureUrl" :limit="1"/>
          <div class="text-gray">选中该材质时替换主画布用</div>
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
import { addVrMaterial, delVrMaterial, getVrMaterial, listVrMaterial, updateVrMaterial } from '@/api/cms/vr'

export default {
  name: 'CmsVrMaterial',
  data() {
    return {
      loading: true,
      list: [],
      title: '',
      open: false,
      queryParams: { groupId: null },
      form: {},
      rules: {
        name: [{ required: true, message: '名称不能为空', trigger: 'blur' }]
      }
    }
  },
  created() {
    this.getList()
  },
  methods: {
    getList() {
      this.loading = true
      listVrMaterial(this.queryParams).then(res => {
        this.list = res || []
        this.loading = false
      }).catch(() => {
        this.loading = false
      })
    },
    reset() {
      this.form = { id: null, groupId: 1, groupName: '高光类', name: null, code: null, thumb: null, textureUrl: null, sort: 0, showStatus: 1 }
      this.resetForm('form')
    },
    cancel() {
      this.open = false
      this.reset()
    },
    handleAdd() {
      this.reset()
      this.open = true
      this.title = '新增 VR 材质'
    },
    handleUpdate(row) {
      this.reset()
      getVrMaterial(row.id).then(res => {
        if (res) this.form = res
        this.open = true
        this.title = '修改 VR 材质'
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
        if (this.form.id != null) updateVrMaterial(this.form).then(done)
        else addVrMaterial(this.form).then(done)
      })
    },
    handleDelete(row) {
      this.$modal.confirm('是否确认删除材质「' + row.name + '」？').then(() => {
        return delVrMaterial(row.id)
      }).then(() => {
        this.$modal.msgSuccess('删除成功')
        this.getList()
      }).catch(() => {})
    }
  }
}
</script>
