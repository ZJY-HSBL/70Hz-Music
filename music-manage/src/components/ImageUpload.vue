<template>
  <div class="image-upload">
    <img v-if="modelValue" :src="mediaUrl(modelValue)" alt="图片预览">
    <el-upload :action="mediaUrl(action)" :with-credentials="true" :show-file-list="false"
      accept="image/jpeg,image/png" :before-upload="validate" :on-success="success" :on-error="failed">
      <el-button size="small">{{ modelValue ? '更新图片' : '上传图片' }}</el-button>
    </el-upload>
  </div>
</template>

<script>
import { mediaUrl } from '../api/http'

export default {
  name: 'ImageUpload',
  emits: ['update:modelValue', 'uploaded'],
  props: {
    modelValue: String,
    action: { type: String, default: '/file/upload?type=image' }
  },
  methods: {
    mediaUrl,
    validate(file) {
      if (!['image/jpeg', 'image/jpg', 'image/png'].includes(file.type)) {
        this.$message.error('请上传 PNG 或 JPG 图片')
        return false
      }
      if (file.size >= 10 * 1024 * 1024) {
        this.$message.error('图片应小于 10 MB')
        return false
      }
      return true
    },
    success(result) {
      const path = result.data || result.pic || result.avatar
      if (!['200', '1'].includes(String(result.code)) || !path) {
        return this.$message.error(result.message || result.msg || '上传失败')
      }
      this.$emit('update:modelValue', path)
      this.$emit('uploaded', path)
      this.$message.success('上传成功')
    },
    failed() {
      this.$message.error('图片上传失败，请检查登录状态和网络连接')
    }
  }
}
</script>

<style scoped>
img { display: block; width: 74px; height: 74px; object-fit: cover; margin: 0 auto 6px; border-radius: 4px; }
</style>
