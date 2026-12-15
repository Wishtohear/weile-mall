<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="90px" size="medium" class="ry_form">
      <el-form-item label="模式">
        <el-select v-model="queryParams.mode" clearable size="small" placeholder="全部">
          <el-option :value="1" label="花色模式"/>
          <el-option :value="2" label="空间场景模式"/>
        </el-select>
      </el-form-item>
      <el-form-item label="标题">
        <el-input v-model="queryParams.titleLike" placeholder="标题" clearable size="small" @keyup.enter.native="handleQuery"/>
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
        <el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleAdd" v-hasPermi="['cms:vrScene:add']">新增</el-button>
      </el-col>
    </el-row>

    <el-table v-loading="loading" :data="list" border>
      <el-table-column label="ID" prop="id" width="70" align="center"/>
      <el-table-column label="主画布" width="110">
        <template slot-scope="{ row }">
          <el-image
            v-if="row.imageUrlFull || row.imageUrl"
            style="width: 80px; height: 80px"
            :src="row.imageUrlFull || row.imageUrl"
            :preview-src-list="[row.imageUrlFull || row.imageUrl]"
          />
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="标题 / 模式" min-width="180">
        <template slot-scope="{ row }">
          <div class="text-bold">{{ row.title || '-' }}</div>
          <el-tag size="mini" :type="row.mode === 1 ? '' : 'success'">
            {{ row.mode === 1 ? '花色模式' : '空间场景' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="关联材质 / 户型" min-width="160">
        <template slot-scope="{ row }">
          <div v-if="row.materialName">材质：{{ row.materialName }}</div>
          <div v-if="row.spaceName">户型：{{ row.spaceName }}</div>
          <div v-if="row.kujialeUrl">
            <el-tag size="mini" type="warning" class="mr5">酷家乐3D</el-tag>
            <el-link type="primary" :href="row.kujialeUrl" target="_blank" :underline="false">预览</el-link>
          </div>
          <span v-if="!row.materialName && !row.spaceName && !row.kujialeUrl">-</span>
        </template>
      </el-table-column>
      <el-table-column label="标签" min-width="200">
        <template slot-scope="{ row }">
          <el-tag v-for="t in (row.styleTagList || []).concat(row.areaTagList || [])" :key="t" size="mini" class="mr5">{{ t }}</el-tag>
          <span v-if="!(row.styleTagList && row.styleTagList.length) && !(row.areaTagList && row.areaTagList.length)">-</span>
        </template>
      </el-table-column>
      <el-table-column label="排序" prop="sort" width="80" align="center"/>
      <el-table-column label="状态" width="90" align="center">
        <template slot-scope="{ row }">
          <el-tag :type="row.publishStatus === 1 ? 'success' : 'info'" size="small">
            {{ row.publishStatus === 1 ? '上架' : '下架' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)" v-hasPermi="['cms:vrScene:edit']">修改</el-button>
          <el-button size="mini" type="text" icon="el-icon-delete" @click="handleDelete(scope.row)" v-hasPermi="['cms:vrScene:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <InBody v-show="total>0">
      <pagination :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList"/>
    </InBody>

    <el-dialog :title="title" :visible.sync="open" width="680px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="110px">
        <el-form-item label="模式" prop="mode">
          <el-radio-group v-model="form.mode">
            <el-radio :label="1">花色模式</el-radio>
            <el-radio :label="2">空间场景模式</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="标题">
          <el-input v-model="form.title" placeholder="场景标题"/>
        </el-form-item>
        <el-form-item label="主画布图">
          <oss-image-upload v-model="form.imageUrl" :limit="1"/>
          <div class="text-gray">全屏主画布（花色模式为纹理/合成图；空间模式为室内效果图）</div>
        </el-form-item>
        <el-form-item label="缩略图">
          <oss-image-upload v-model="form.cover" :limit="1"/>
        </el-form-item>
        <el-form-item label="全景图">
          <oss-image-upload v-model="form.panoUrl" :limit="1"/>
        </el-form-item>
        <el-form-item label="酷家乐链接" prop="kujialeUrl">
          <el-input
            v-model="form.kujialeUrl"
            type="textarea"
            :rows="2"
            maxlength="1000"
            placeholder="https://yun.kujiale.com/design/3FO3E9VYDTGV/show"
          />
          <div class="text-gray">可选。填写酷家乐云设计分享链接后，小程序 VR 演示厅会显示「酷家乐3D」入口；仅支持 kujiale.com 域名，留空则不显示</div>
        </el-form-item>
        <el-form-item label="关联材质" v-if="form.mode === 1">
          <el-select v-model="form.materialId" clearable placeholder="请选择材质">
            <el-option v-for="it in materialOptions" :key="it.id" :value="it.id" :label="it.name"/>
          </el-select>
        </el-form-item>
        <el-form-item label="关联户型" v-if="form.mode === 2">
          <el-select v-model="form.spaceId" clearable placeholder="请选择户型">
            <el-option v-for="it in spaceOptions" :key="it.id" :value="it.id" :label="it.name + (it.area ? ' ' + it.area : '')"/>
          </el-select>
        </el-form-item>
        <el-form-item label="风格标签">
          <el-input v-model="form.styleTags" placeholder="多个用逗号分隔，如 现代风格,法式风格"/>
        </el-form-item>
        <el-form-item label="面积标签">
          <el-input v-model="form.areaTags" placeholder="如 100-120平"/>
        </el-form-item>
        <el-form-item label="配色标签">
          <el-input v-model="form.colorTags" placeholder="多个用逗号分隔"/>
        </el-form-item>
        <el-form-item label="门型标签">
          <el-input v-model="form.doorTags" placeholder="多个用逗号分隔"/>
        </el-form-item>
        <el-form-item label="软装标签">
          <el-input v-model="form.softTags" placeholder="多个用逗号分隔"/>
        </el-form-item>
        <el-form-item label="部位标签">
          <el-input v-model="form.positionTags" placeholder="如 房门,地板,墙面"/>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" controls-position="right"/>
          <span class="ml10 text-gray">越小越前</span>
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
import { addVrScene, delVrScene, getVrScene, listVrScene, listVrMaterial, listVrSpace, updateVrScene } from '@/api/cms/vr'

function validateKujialeUrl(rule, value, callback) {
  const url = (value || '').trim()
  if (!url) {
    callback()
    return
  }
  if (!/^https?:\/\/[^/\s]+/i.test(url)) {
    callback(new Error('链接需以 http:// 或 https:// 开头'))
    return
  }
  let host = ''
  try {
    host = new URL(url).hostname.toLowerCase()
  } catch (e) {
    callback(new Error('酷家乐链接格式不正确'))
    return
  }
  if (host !== 'kujiale.com' && !host.endsWith('.kujiale.com')) {
    callback(new Error('仅支持 kujiale.com 域名链接'))
    return
  }
  callback()
}

export default {
  name: 'CmsVrScene',
  data() {
    return {
      loading: true,
      showSearch: true,
      list: [],
      total: 0,
      title: '',
      open: false,
      materialOptions: [],
      spaceOptions: [],
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        mode: null,
        titleLike: null,
        publishStatus: null
      },
      form: {},
      rules: {
        mode: [{ required: true, message: '请选择模式', trigger: 'change' }],
        kujialeUrl: [{ validator: validateKujialeUrl, trigger: 'blur' }]
      }
    }
  },
  created() {
    this.getList()
    this.getOptions()
  },
  methods: {
    getList() {
      this.loading = true
      const params = {
        ...this.queryParams,
        page: this.queryParams.pageNum - 1,
        size: this.queryParams.pageSize
      }
      listVrScene(params).then(res => {
        this.list = (res && res.content) || []
        this.total = (res && res.totalElements) || 0
        this.loading = false
      }).catch(() => {
        this.loading = false
      })
    },
    getOptions() {
      listVrMaterial({}).then(res => {
        this.materialOptions = res || []
      }).catch(() => {})
      listVrSpace().then(res => {
        this.spaceOptions = res || []
      }).catch(() => {})
    },
    handleQuery() {
      this.queryParams.pageNum = 1
      this.getList()
    },
    resetQuery() {
      this.queryParams = { pageNum: 1, pageSize: 10, mode: null, titleLike: null, publishStatus: null }
      this.getList()
    },
    reset() {
      this.form = {
        id: null,
        mode: 1,
        title: null,
        cover: null,
        materialId: null,
        spaceId: null,
        imageUrl: null,
        panoUrl: null,
        kujialeUrl: null,
        styleTags: null,
        areaTags: null,
        colorTags: null,
        doorTags: null,
        softTags: null,
        positionTags: null,
        sort: 0,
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
      this.title = '新增 VR 场景'
    },
    handleUpdate(row) {
      this.reset()
      getVrScene(row.id).then(res => {
        if (res) {
          this.form = res
        }
        this.open = true
        this.title = '修改 VR 场景'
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
        if (this.form.id != null) {
          updateVrScene(this.form).then(done)
        } else {
          addVrScene(this.form).then(done)
        }
      })
    },
    handleDelete(row) {
      this.$modal.confirm('是否确认删除 VR 场景「' + (row.title || row.id) + '」？').then(() => {
        return delVrScene(row.id)
      }).then(() => {
        this.$modal.msgSuccess('删除成功')
        this.getList()
      }).catch(() => {})
    }
  }
}
</script>
