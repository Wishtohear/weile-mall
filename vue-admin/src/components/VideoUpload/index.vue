<template>
  <div class="video-upload">
    <el-upload
      :action="uploadUrl"
      :headers="headers"
      :show-file-list="false"
      :before-upload="handleBeforeUpload"
      :on-success="handleUploadSuccess"
      :on-error="handleUploadError"
      :on-progress="handleProgress"
      name="file"
      accept="video/*"
    >
      <el-button size="small" type="primary" icon="el-icon-upload" :loading="uploading">
        {{ uploading ? '上传中 ' + percent + '%' : (modelValue ? '重新上传' : '上传视频') }}
      </el-button>
    </el-upload>

    <span v-if="modelValue" class="ml10 text-success">已上传：{{ modelValue }}</span>
    <div class="el-upload__tip">
      支持 {{ allowedExt }} 格式，单个不超过 {{ maxSizeMb }}MB
      <span class="text-gray">（视频走七牛云，库里存 key 不存完整 URL）</span>
    </div>
  </div>
</template>

<script>
import { getToken } from '@/utils/auth'

export default {
  name: 'VideoUpload',
  props: {
    // 绑定的视频 key（不是完整 URL）
    value: {
      type: String,
      default: ''
    },
    maxSizeMb: {
      type: Number,
      default: 200
    },
    allowedExt: {
      type: String,
      default: 'mp4/avi/mov/wmv/flv/mkv/webm'
    }
  },
  data() {
    return {
      uploading: false,
      percent: 0,
      uploadUrl: process.env.VUE_APP_BASE_API + '/h5/file/uploadVideo',
      headers: {
        Authorization: 'Bearer ' + getToken()
      }
    }
  },
  computed: {
    modelValue() {
      return this.value
    }
  },
  methods: {
    handleBeforeUpload(file) {
      const maxBytes = this.maxSizeMb * 1024 * 1024
      if (file.size > maxBytes) {
        this.$modal.msgError('视频不能超过 ' + this.maxSizeMb + ' MB')
        return false
      }
      this.uploading = true
      this.percent = 0
      this.$modal.loading('正在上传视频，请稍候...')
      return true
    },
    handleProgress(event) {
      if (event.percent) {
        this.percent = Math.floor(event.percent)
      }
    },
    handleUploadSuccess(res) {
      this.uploading = false
      this.$modal.closeLoading()
      // 后端返回 AjaxResult：{ code:200, data:{ key, url, size } }
      if (!res || res.code !== 200 || !res.data) {
        this.$modal.msgError(res && res.msg ? res.msg : '上传失败')
        return
      }
      const { key, url, size } = res.data
      this.$emit('input', key)
      this.$emit('uploaded', { key, url, size })
      this.$modal.msgSuccess('视频上传成功')
    },
    handleUploadError(err) {
      this.uploading = false
      this.$modal.closeLoading()
      let msg = '上传视频失败，请重试'
      try {
        const body = JSON.parse(err.message)
        if (body && body.msg) {
          msg = body.msg
        }
      } catch (e) {
        // 响应不是 JSON，用默认提示
      }
      this.$modal.msgError(msg)
    }
  }
}
</script>

<style scoped lang="scss">
.video-upload {
  display: inline-block;
  line-height: normal;
}
</style>
