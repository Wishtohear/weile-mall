<template>
  <div class="app-container">
    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleAdd(null)" v-hasPermi="['cms:videoCategory:add']">新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button icon="el-icon-sort" size="mini" @click="toggleExpandAll">展开/折叠</el-button>
      </el-col>
    </el-row>

    <el-table
      v-if="refreshTable"
      v-loading="loading"
      :data="list"
      row-key="id"
      border
      :default-expand-all="isExpandAll"
      :tree-props="{ children: 'children', hasChildren: 'hasChildren' }"
    >
      <el-table-column label="系列名" prop="name" min-width="200"/>
      <el-table-column label="封面" width="110">
        <template slot-scope="{ row }">
          <el-image
            v-if="row.cover"
            style="width: 70px; height: 70px"
            :src="row.cover"
            :preview-src-list="[row.cover]"
          />
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="排序" prop="sort" width="100" align="center"/>
      <el-table-column label="显示状态" width="110" align="center">
        <template slot-scope="{ row }">
          <el-tag :type="row.showStatus === 1 ? 'success' : 'info'" size="small">
            {{ row.showStatus === 1 ? '显示' : '隐藏' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="创建时间" width="170">
        <template slot-scope="{ row }">
          {{ row.createTime ? parseTime(row.createTime) : '-' }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="220" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-plus" @click="handleAdd(scope.row)" v-hasPermi="['cms:videoCategory:add']">新增子系列</el-button>
          <el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)" v-hasPermi="['cms:videoCategory:edit']">修改</el-button>
          <el-button size="mini" type="text" icon="el-icon-delete" @click="handleDelete(scope.row)" v-hasPermi="['cms:videoCategory:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog :title="title" :visible.sync="open" width="520px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="上级系列">
          <el-select v-model="form.parentId" placeholder="顶级系列" clearable>
            <el-option :value="0" label="顶级系列"/>
            <el-option
              v-for="it in parentOptions"
              :key="it.id"
              :value="it.id"
              :label="it.name"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="系列名" prop="name">
          <el-input v-model="form.name" placeholder="如 幕影系列"/>
        </el-form-item>
        <el-form-item label="封面">
          <oss-image-upload v-model="form.cover" :limit="1"/>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" controls-position="right"/>
          <span class="ml10 text-gray">越小越前</span>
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
import {
  addVideoCategory,
  delVideoCategory,
  getVideoCategory,
  listVideoCategory,
  updateVideoCategory
} from '@/api/cms/videoCategory'

export default {
  name: 'CmsVideoCategory',
  data() {
    return {
      loading: true,
      list: [],
      parentOptions: [],
      refreshTable: true,
      isExpandAll: true,
      title: '',
      open: false,
      form: {},
      rules: {
        name: [{ required: true, message: '系列名不能为空', trigger: 'blur' }]
      }
    }
  },
  created() {
    this.getList()
  },
  methods: {
    getList() {
      this.loading = true
      listVideoCategory().then(res => {
        this.list = res || []
        // 拍平用于「上级系列」下拉（避免选到自己或子级）
        const flat = []
        const walk = (nodes) => {
          (nodes || []).forEach(n => {
            flat.push({ id: n.id, name: n.name })
            if (n.children && n.children.length) {
              walk(n.children)
            }
          })
        }
        walk(this.list)
        this.parentOptions = flat
        this.loading = false
      }).catch(() => {
        this.loading = false
      })
    },
    toggleExpandAll() {
      this.refreshTable = false
      this.isExpandAll = !this.isExpandAll
      this.$nextTick(() => {
        this.refreshTable = true
      })
    },
    reset() {
      this.form = {
        id: null,
        parentId: 0,
        name: null,
        cover: null,
        sort: 0,
        showStatus: 1
      }
      this.resetForm('form')
    },
    cancel() {
      this.open = false
      this.reset()
    },
    handleAdd(row) {
      this.reset()
      if (row) {
        this.form.parentId = row.id
      }
      this.open = true
      this.title = '新增视频系列'
    },
    handleUpdate(row) {
      this.reset()
      getVideoCategory(row.id).then(response => {
        this.form = response
        this.open = true
        this.title = '修改视频系列'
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
          updateVideoCategory(this.form).then(done)
        } else {
          addVideoCategory(this.form).then(done)
        }
      })
    },
    handleDelete(row) {
      this.$modal.confirm('是否确认删除系列「' + row.name + '」？').then(() => {
        return delVideoCategory(row.id)
      }).then(() => {
        this.$modal.msgSuccess('删除成功')
        this.getList()
      }).catch(() => {})
    }
  }
}
</script>
