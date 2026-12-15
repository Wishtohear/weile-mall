<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="90px" size="medium" class="ry_form">
      <el-form-item label="视频ID" prop="videoId">
        <el-input v-model="queryParams.videoId" placeholder="视频ID" clearable size="small" @keyup.enter.native="handleQuery"/>
      </el-form-item>
      <el-form-item label="会员ID" prop="memberId">
        <el-input v-model="queryParams.memberId" placeholder="会员ID" clearable size="small" @keyup.enter.native="handleQuery"/>
      </el-form-item>
      <el-form-item label="审核状态">
        <el-select v-model="queryParams.auditStatus" clearable size="small" placeholder="全部">
          <el-option :value="0" label="待审"/>
          <el-option :value="1" label="通过"/>
          <el-option :value="2" label="拒绝"/>
        </el-select>
      </el-form-item>
      <el-form-item label="评论内容" prop="keyword">
        <el-input v-model="queryParams.keyword" placeholder="评论内容关键字" clearable size="small" @keyup.enter.native="handleQuery"/>
      </el-form-item>
      <el-form-item class="flex_one tr">
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="list" border>
      <el-table-column label="ID" prop="id" width="70" align="center"/>
      <el-table-column label="视频" width="180">
        <template slot-scope="{ row }">
          <div class="text-bold">{{ row.videoTitle || '-' }}</div>
          <div class="text-gray">视频ID：{{ row.videoId }}</div>
        </template>
      </el-table-column>
      <el-table-column label="评论人" width="150">
        <template slot-scope="{ row }">
          <div>{{ row.memberNickname || '-' }}</div>
          <div class="text-gray">会员ID：{{ row.memberId }}</div>
        </template>
      </el-table-column>
      <el-table-column label="评论内容" min-width="240">
        <template slot-scope="{ row }">
          <div class="comment-text">{{ row.content }}</div>
          <div v-if="row.replyToMemberId" class="text-gray">
            回复 @{{ row.parentMemberNickname || ('会员#' + row.replyToMemberId) }}
          </div>
          <div v-else-if="row.parentId && row.parentId > 0" class="text-gray">
            回复 @{{ row.parentMemberNickname || ('会员#' + row.parentId) }}
          </div>
        </template>
      </el-table-column>
      <el-table-column label="审核状态" width="100" align="center">
        <template slot-scope="{ row }">
          <el-tag :type="auditTagType(row.auditStatus)" size="small">
            {{ auditText(row.auditStatus) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="评论时间" prop="createTime" width="165"/>
      <el-table-column label="操作" width="240" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-check" @click="handleAudit(scope.row, 1)"
                     v-if="scope.row.auditStatus !== 1" v-hasPermi="['cms:videoComment:audit']">通过</el-button>
          <el-button size="mini" type="text" icon="el-icon-close" @click="handleAudit(scope.row, 2)"
                     v-if="scope.row.auditStatus !== 2" v-hasPermi="['cms:videoComment:audit']">拒绝</el-button>
          <el-button size="mini" type="text" icon="el-icon-time" @click="handleAudit(scope.row, 0)"
                     v-if="scope.row.auditStatus !== 0" v-hasPermi="['cms:videoComment:audit']">待审</el-button>
          <el-button size="mini" type="text" icon="el-icon-delete" @click="handleDelete(scope.row)"
                     v-hasPermi="['cms:videoComment:remove']">删除</el-button>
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
import { auditVideoComment, delVideoComment, listVideoComment } from '@/api/cms/videoComment'

export default {
  name: 'CmsVideoComment',
  data() {
    return {
      loading: true,
      showSearch: true,
      total: 0,
      list: [],
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        videoId: null,
        memberId: null,
        auditStatus: null,
        keyword: null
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
      const query = { ...this.queryParams }
      delete query.pageNum
      delete query.pageSize
      if (query.videoId === '') query.videoId = null
      if (query.memberId === '') query.memberId = null
      listVideoComment(query, { page: pageNum - 1, size: pageSize }).then(res => {
        this.list = (res && res.content) || []
        this.total = (res && res.totalElements) || 0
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
      this.queryParams.videoId = null
      this.queryParams.memberId = null
      this.queryParams.auditStatus = null
      this.queryParams.keyword = null
      this.handleQuery()
    },
    auditText(status) {
      switch (Number(status)) {
        case 0: return '待审'
        case 1: return '通过'
        case 2: return '拒绝'
        default: return '-'
      }
    },
    auditTagType(status) {
      switch (Number(status)) {
        case 0: return 'warning'
        case 1: return 'success'
        case 2: return 'danger'
        default: return 'info'
      }
    },
    handleAudit(row, status) {
      const label = status === 1 ? '通过' : (status === 2 ? '拒绝' : '设为待审')
      this.$modal.confirm(`是否确认将评论「${row.id}」${label}？`).then(() => {
        return auditVideoComment(row.id, status)
      }).then(() => {
        this.$modal.msgSuccess('操作成功')
        this.getList()
      }).catch(() => {})
    },
    handleDelete(row) {
      this.$modal.confirm(`是否确认删除评论「${row.id}」及其回复？删除后不可恢复。`).then(() => {
        return delVideoComment(row.id)
      }).then(() => {
        this.$modal.msgSuccess('删除成功')
        this.getList()
      }).catch(() => {})
    }
  }
}
</script>

<style lang="scss" scoped>
.text-bold {
  font-weight: 600;
}
.text-gray {
  color: #909399;
  font-size: 12px;
}
.comment-text {
  white-space: pre-wrap;
  word-break: break-all;
  line-height: 20px;
}
</style>
