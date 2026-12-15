<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="90px" size="medium" class="ry_form">
      <el-form-item label="视频ID" prop="videoId">
        <el-input v-model="queryParams.videoId" placeholder="视频ID" clearable size="small" @keyup.enter.native="handleQuery"/>
      </el-form-item>
      <el-form-item label="会员ID" prop="memberId">
        <el-input v-model="queryParams.memberId" placeholder="会员ID" clearable size="small" @keyup.enter.native="handleQuery"/>
      </el-form-item>
      <el-form-item label="视频标题" prop="keyword">
        <el-input v-model="queryParams.keyword" placeholder="视频标题关键字" clearable size="small" @keyup.enter.native="handleQuery"/>
      </el-form-item>
      <el-form-item class="flex_one tr">
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="list" border>
      <el-table-column label="ID" prop="id" width="70" align="center"/>
      <el-table-column label="视频" min-width="200">
        <template slot-scope="{ row }">
          <div class="text-bold">{{ row.videoTitle || '-' }}</div>
          <div class="text-gray">视频ID：{{ row.videoId }}</div>
        </template>
      </el-table-column>
      <el-table-column label="下载会员" min-width="160">
        <template slot-scope="{ row }">
          <div>{{ row.memberNickname || '-' }}</div>
          <div class="text-gray">会员ID：{{ row.memberId }}</div>
        </template>
      </el-table-column>
      <el-table-column label="下载时间" prop="createTime" width="180"/>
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
import { listVideoDownload } from '@/api/cms/videoDownload'

export default {
  name: 'CmsVideoDownload',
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
      listVideoDownload(query, { page: pageNum - 1, size: pageSize }).then(res => {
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
      this.queryParams.keyword = null
      this.handleQuery()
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
</style>
