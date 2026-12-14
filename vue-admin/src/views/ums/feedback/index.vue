<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="100px" size="medium" class="ry_form">
      <el-form-item label="业务类型">
        <el-select v-model="queryParams.bizType" clearable size="small" placeholder="全部" @change="handleQuery">
          <el-option v-for="it in bizTypeOptions" :key="it.value" :value="it.value" :label="it.label"/>
        </el-select>
      </el-form-item>
      <el-form-item label="创建时间">
        <el-date-picker
          size="small"
          v-model="dateRange"
          style="width: 240px"
          value-format="yyyy-MM-dd"
          type="daterange"
          :clearable="true"
          :picker-options='pickerOptions'
          range-separator="-"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
        ></el-date-picker>
      </el-form-item>
      <el-form-item label="处理状态">
        <el-select v-model="queryParams.handleStatus" clearable size="small" placeholder="全部">
          <el-option v-for="it in handleOptions" :key="it.value" :value="it.value" :label="it.label"/>
        </el-select>
      </el-form-item>
      <el-form-item label="联系人">
        <el-input v-model="queryParams.contactNameLike" placeholder="联系人姓名" clearable size="small"/>
      </el-form-item>
      <el-form-item class="flex_one tr">
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="feedbackList" border>
      <el-table-column label="业务类型" width="110" align="center">
        <template v-slot="scope">
          <el-tag size="small" :type="bizTypeTagType(scope.row.bizType)">
            {{ bizTypeText(scope.row.bizType) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="联系人" width="170">
        <template v-slot="scope">
          <p>{{ scope.row.contactName || '-' }}</p>
          <p>{{ scope.row.phone || '-' }}</p>
          <p class="text-gray">会员ID：{{ scope.row.createBy }}</p>
        </template>
      </el-table-column>
      <el-table-column label="地区 / 地址" min-width="190" show-overflow-tooltip>
        <template v-slot="scope">
          {{ [scope.row.region, scope.row.address].filter(Boolean).join(' ') || '-' }}
        </template>
      </el-table-column>
      <el-table-column label="预约时间" width="160">
        <template v-slot="scope">
          {{ scope.row.appointTime ? parseTime(scope.row.appointTime) : '-' }}
        </template>
      </el-table-column>
      <el-table-column label="具体内容" prop="content" min-width="160" show-overflow-tooltip/>
      <el-table-column label="图片" width="100">
        <template v-slot="scope">
          <el-image
            v-if="scope.row.imageList && scope.row.imageList.length"
            style="width: 60px; height: 60px"
            v-for="it in scope.row.imageList" :key="it"
            :src="it"
            :preview-src-list="[it]">
          </el-image>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="提交时间" width="160">
        <template v-slot="scope">
          {{ scope.row.createTime ? parseTime(scope.row.createTime) : '-' }}
        </template>
      </el-table-column>
      <el-table-column label="处理状态" width="130">
        <template v-slot="scope">
          <el-select
            v-model="scope.row.handleStatus"
            size="mini"
            @change="changeStatus(scope.row)"
            v-hasPermi="['ums:feedback:edit']"
          >
            <el-option v-for="it in handleOptions" :key="it.value" :value="it.value" :label="it.label"/>
          </el-select>
          <div class="text-gray">{{ scope.row.handleTime ? parseTime(scope.row.handleTime) : '' }}</div>
        </template>
      </el-table-column>
      <el-table-column label="后台备注" min-width="150">
        <template v-slot="scope">
          <span class="mr10">{{ scope.row.remark }}</span>
          <i class="el-icon-edit pointer" @click="showUpdateMark(scope.row)" v-hasPermi="['ums:feedback:edit']"></i>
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
    <el-dialog title="修改备注" :visible.sync="remarkModal.visible" width="30%" append-to-body>
      <el-input type='textarea' :rows='3' placeholder='请输入内容' v-model='remarkModal.remark'/>
      <span class="dialog-footer" slot="footer">
        <el-button @click="remarkModal.visible = false">取 消</el-button>
        <el-button type='primary' @click='updateRemark'>确 定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import { changeHandleStatus, listFeedbacks, updateMark } from '@/api/ums/feedback'
import dateUtil from '@/utils/DateUtil'

export default {
  name: 'UmsFeedback',
  data() {
    return {
      pickerOptions: {
        shortcuts: dateUtil.getTimeShort()
      },
      remarkModal: {
        visible: false,
        remark: null,
        id: null
      },
      loading: true,
      showSearch: true,
      total: 0,
      feedbackList: [],
      dateRange: [],
      // 业务类型：与后端 Feedback.BIZ_* 常量一致
      bizTypeOptions: [
        { value: 1, label: '意见反馈' },
        { value: 2, label: '预约申请' },
        { value: 3, label: '企业会员申请' },
        { value: 4, label: '门店会员申请' },
        { value: 5, label: '成为代理' }
      ],
      // 处理状态：0待处理 1已联系 2已完成 3已关闭
      handleOptions: [
        { value: 0, label: '待处理' },
        { value: 1, label: '已联系' },
        { value: 2, label: '已完成' },
        { value: 3, label: '已关闭' }
      ],
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        bizType: null,
        handleStatus: null,
        contactNameLike: null
      }
    }
  },
  created() {
    this.getList()
  },
  methods: {
    showUpdateMark(record) {
      this.remarkModal = {
        visible: true,
        remark: record.remark,
        id: record.id
      }
    },
    updateRemark() {
      updateMark({ id: this.remarkModal.id, remark: this.remarkModal.remark })
        .then(res => {
          if (res > 0) {
            this.$message.success('修改成功')
            this.remarkModal.visible = false
            this.getList()
          } else {
            this.$message.error('修改失败')
          }
        })
    },
    getList() {
      this.loading = true
      const { pageNum, pageSize } = this.queryParams
      let query = { ...this.queryParams, pageNum: undefined, pageSize: undefined }
      const pageReq = { page: pageNum - 1, size: pageSize }
      if (!this.dateRange || this.dateRange.length > 0) {
        query = { ...this.addDateRange2(query, this.dateRange) }
      }
      listFeedbacks(query, pageReq).then(response => {
        const { content, totalElements } = response
        content.forEach(it => {
          it.imageList = it.images ? it.images.split(',') : []
        })
        this.feedbackList = content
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
      this.dateRange = []
      this.handleQuery()
    },
    changeStatus(row) {
      changeHandleStatus({
        id: row.id,
        handleStatus: row.handleStatus
      }).then(response => {
        if (response) {
          this.$message.success('操作成功')
          this.getList()
        }
      })
    },
    bizTypeText(t) {
      if (t === null || t === undefined) {
        // 历史数据没有 biz_type，按意见反馈展示
        return '意见反馈'
      }
      const map = { 1: '意见反馈', 2: '预约申请', 3: '企业会员', 4: '门店会员', 5: '成为代理' }
      return map[t] || '未知'
    },
    bizTypeTagType(t) {
      const map = { 1: 'info', 2: 'success', 3: 'warning', 4: 'warning', 5: 'primary' }
      return map[t] || 'info'
    }
  }
}
</script>
