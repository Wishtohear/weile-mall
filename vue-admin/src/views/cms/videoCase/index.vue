<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="100px" size="medium" class="ry_form">
      <el-form-item label="标题" prop="titleLike">
        <el-input
          v-model="queryParams.titleLike"
          placeholder="标题"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="所属系列">
        <el-select v-model="queryParams.categoryId" clearable size="small" placeholder="全部">
          <el-option v-for="it in categoryOptions" :key="it.id" :value="it.id" :label="it.name"/>
        </el-select>
      </el-form-item>
      <el-form-item label="上架状态">
        <el-select v-model="queryParams.publishStatus" clearable size="small" placeholder="全部">
          <el-option :value="1" label="上架"/>
          <el-option :value="0" label="下架"/>
        </el-select>
      </el-form-item>
      <el-form-item class="flex_one tr">
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleAdd" v-hasPermi="['cms:videoCase:add']">新增</el-button>
      </el-col>
    </el-row>

    <el-table v-loading="loading" :data="list" border>
      <el-table-column label="ID" prop="id" width="80" align="center"/>
      <el-table-column label="封面" width="110">
        <template slot-scope="{ row }">
          <el-image
            v-if="row.coverUrlFull || row.coverUrl"
            style="width: 70px; height: 70px"
            :src="row.coverUrlFull || row.coverUrl"
            :preview-src-list="[row.coverUrlFull || row.coverUrl]"
          />
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="标题 / 简介" min-width="200">
        <template slot-scope="{ row }">
          <div class="text-bold">{{ row.title }}</div>
          <div class="text-gray">{{ row.summary || '-' }}</div>
        </template>
      </el-table-column>
      <el-table-column label="所属系列" prop="categoryName" width="130">
        <template slot-scope="{ row }">{{ row.categoryName || '-' }}</template>
      </el-table-column>
      <el-table-column label="视频地址" min-width="180" show-overflow-tooltip>
        <template slot-scope="{ row }">
          <a v-if="row.videoUrlFull" :href="row.videoUrlFull" target="_blank">{{ row.videoUrl }}</a>
          <span v-else>{{ row.videoUrl || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="时长/大小" width="120">
        <template slot-scope="{ row }">
          <p>{{ row.duration ? row.duration + ' 秒' : '-' }}</p>
          <p class="text-gray">{{ sizeText(row.sizeBytes) }}</p>
        </template>
      </el-table-column>
      <el-table-column label="数据" width="150">
        <template slot-scope="{ row }">
          <p>播放：{{ row.viewCount || 0 }}</p>
          <p>赞：{{ row.likeCount || 0 }} / 藏：{{ row.collectCount || 0 }} / 评：{{ row.commentCount || 0 }}</p>
        </template>
      </el-table-column>
      <el-table-column label="置顶/排序" width="100" align="center">
        <template slot-scope="{ row }">
          <el-tag v-if="row.isTop === 1" type="danger" size="mini">置顶</el-tag>
          <div>{{ row.sort }}</div>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="90" align="center">
        <template slot-scope="{ row }">
          <el-tag :type="row.publishStatus === 1 ? 'success' : 'info'" size="small">
            {{ row.publishStatus === 1 ? '上架' : '下架' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)" v-hasPermi="['cms:videoCase:edit']">修改</el-button>
          <el-button size="mini" type="text" icon="el-icon-delete" @click="handleDelete(scope.row)" v-hasPermi="['cms:videoCase:remove']">删除</el-button>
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

    <el-dialog :title="title" :visible.sync="open" width="640px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="110px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="视频标题"/>
        </el-form-item>
        <el-form-item label="所属系列">
          <el-select v-model="form.categoryId" clearable placeholder="请选择">
            <el-option v-for="it in categoryOptions" :key="it.id" :value="it.id" :label="it.name"/>
          </el-select>
        </el-form-item>
        <el-form-item label="简介">
          <el-input v-model="form.summary" type="textarea" :rows="2" placeholder="底部叠加文案 / 简介"/>
        </el-form-item>
        <el-form-item label="封面图">
          <oss-image-upload v-model="form.coverUrl" :limit="1"/>
        </el-form-item>
        <el-form-item label="视频文件">
          <video-upload v-model="form.videoUrl" @uploaded="onVideoUploaded"/>
          <div class="text-gray">上传后自动填入视频地址与大小；也可直接粘贴对象存储 key</div>
        </el-form-item>
        <el-form-item label="时长（秒）">
          <el-input-number v-model="form.duration" :min="0" controls-position="right"/>
        </el-form-item>
        <el-form-item label="角标">
          <el-input v-model="form.tag" placeholder="如 案例"/>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" controls-position="right"/>
          <span class="ml10 text-gray">越小越前</span>
        </el-form-item>
        <el-form-item label="置顶">
          <el-radio-group v-model="form.isTop">
            <el-radio :label="1">是</el-radio>
            <el-radio :label="0">否</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="下载需会员">
          <el-radio-group v-model="form.needVip">
            <el-radio :label="1">是</el-radio>
            <el-radio :label="0">否</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="上架状态">
          <el-radio-group v-model="form.publishStatus">
            <el-radio :label="1">上架</el-radio>
            <el-radio :label="0">下架</el-radio>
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
import { addVideoCase, delVideoCase, getVideoCase, listVideoCase, updateVideoCase } from '@/api/cms/videoCase'
import { listVideoCategory } from '@/api/cms/videoCategory'
import VideoUpload from '@/components/VideoUpload/index.vue'

export default {
  name: 'CmsVideoCase',
  components: { VideoUpload },
  data() {
    return {
      loading: true,
      showSearch: true,
      total: 0,
      list: [],
      categoryOptions: [],
      title: '',
      open: false,
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        titleLike: null,
        categoryId: null,
        publishStatus: null
      },
      form: {},
      rules: {
        title: [{ required: true, message: '标题不能为空', trigger: 'blur' }]
      }
    }
  },
  created() {
    this.getCategoryOptions()
    this.getList()
  },
  methods: {
    getList() {
      this.loading = true
      const { pageNum, pageSize } = this.queryParams
      const query = { ...this.queryParams, pageNum: undefined, pageSize: undefined }
      const pageReq = { page: pageNum - 1, size: pageSize }
      listVideoCase(query, pageReq).then(response => {
        const { content, totalElements } = response
        this.list = content
        this.total = totalElements
        this.loading = false
      }).catch(() => {
        this.loading = false
      })
    },
    /** 系列下拉：后端返回树，这里拍平成下拉选项 */
    getCategoryOptions() {
      listVideoCategory().then(res => {
        const flat = []
        const walk = (nodes) => {
          (nodes || []).forEach(n => {
            flat.push({ id: n.id, name: n.name })
            if (n.children && n.children.length) {
              walk(n.children)
            }
          })
        }
        walk(res)
        this.categoryOptions = flat
      }).catch(() => {})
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
        categoryId: null,
        title: null,
        summary: null,
        coverUrl: null,
        videoUrl: null,
        videoKey: null,
        duration: null,
        sizeBytes: null,
        tag: null,
        sort: 0,
        isTop: 0,
        needVip: 0,
        publishStatus: 1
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
      this.title = '新增视频案例'
    },
    handleUpdate(row) {
      this.reset()
      getVideoCase(row.id).then(response => {
        this.form = response
        this.open = true
        this.title = '修改视频案例'
      })
    },
    onVideoUploaded(data) {
      if (data && data.size) {
        this.form.sizeBytes = data.size
      }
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
          updateVideoCase(this.form).then(done)
        } else {
          addVideoCase(this.form).then(done)
        }
      })
    },
    handleDelete(row) {
      this.$modal.confirm('是否确认删除视频「' + row.title + '」？删除后不可恢复。').then(() => {
        return delVideoCase(row.id)
      }).then(() => {
        this.$modal.msgSuccess('删除成功')
        this.getList()
      }).catch(() => {})
    },
    sizeText(bytes) {
      if (!bytes) {
        return '-'
      }
      const mb = Number(bytes) / 1024 / 1024
      return mb >= 1 ? mb.toFixed(2) + ' MB' : (Number(bytes) / 1024).toFixed(0) + ' KB'
    }
  }
}
</script>
