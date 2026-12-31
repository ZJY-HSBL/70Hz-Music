<template>
  <section class="comments">
    <el-input type="textarea" placeholder="请输入内容" :maxlength="maxLength" show-word-limit v-model.trim="text" />
    <el-button type="primary" size="small" :loading="busy" @click="submit">提交评论</el-button>
    <h4>最新评论 ({{ comments.length }})</h4>
    <article v-for="item in comments" :key="item.commId">
      <img class="avatar" v-if="item.user" :src="getUrl(item.user.userPhoto)" alt="">
      <div class="body">
        <el-link v-if="item.user" type="primary" @click="viewAuthor(item.user.userId)">{{ item.user.userName }}</el-link>
        <span v-else>已注销用户</span>
        <p>{{ item.commDetails }}</p>
        <time>{{ item.commTime }}</time>
        <button type="button" class="like" :disabled="busy" @click="toggleLike(item)">
          <img v-if="item.liked" src="../assets/image/zan.png" alt="取消点赞">
          <img v-else src="../assets/image/nozan.png" alt="点赞">
          {{ item.up }}
        </button>
        <el-button v-if="userId && item.commUserId === userId" :disabled="busy" link type="primary" @click="remove(item)">删除</el-button>
      </div>
    </article>
  </section>
</template>

<script>
import { useMusicStore } from '@/store'
import { getUrl, http } from '@/api/client'
import endpoints from '@/api/endpoints'

export default {
  props: {
    targetId: { type: [Number, String], required: true },
    targetType: { type: Number, required: true },
    maxLength: { type: Number, default: 30 }
  },
  data () {
    return { comments: [], text: '', busy: false, request: 0 }
  },
  computed: {
    userId () { return useMusicStore().userInfo.userId },
    target () { return { commTargetId: this.targetId, commType: this.targetType } }
  },
  watch: {
    target: {
      immediate: true,
      handler () {
        this.text = ''
        this.comments = []
        this.load()
      }
    }
  },
  methods: {
    getUrl,
    async load () {
      const request = ++this.request
      if (!this.targetId) return
      try {
        const { data } = await http.get(endpoints.allComments, { params: this.target })
        if (request !== this.request) return
        if (data.code !== '200') throw new Error(data.msg || '读取评论失败')
        this.comments = data.data
      } catch (error) {
        this.$message.error(error.message)
      }
    },
    submit () {
      if (!this.text) return this.$message.warning('请输入评论')
      const payload = { ...this.target, commDetails: this.text }
      this.change(() => http.post(endpoints.addComm, payload), true)
    },
    toggleLike (item) {
      const params = { liked: !item.liked }
      this.change(() => http.put(endpoints.commentLike(item.commId), null, { params }))
    },
    async remove (item) {
      try {
        await this.$confirm('确认删除这条评论？', '删除评论')
      } catch {
        return
      }
      this.change(() => http.delete(endpoints.delComm, { params: { commId: item.commId } }))
    },
    async change (send, clear = false) {
      if (!this.userId) return this.$message.warning('请先登录')
      if (this.busy) return
      this.busy = true
      const target = this.target
      try {
        const { data } = await send()
        if (data.code !== '200') throw new Error(data.msg || '评论操作失败')
        if (target !== this.target) return
        if (clear) this.text = ''
        await this.load()
      } catch (error) {
        this.$message.error(error.message)
      } finally {
        this.busy = false
      }
    },
    viewAuthor (userId) {
      useMusicStore().userType = userId === this.userId ? 1 : 2
      this.$router.push({ path: '/userInfo', query: { userId } })
    }
  }
}
</script>

<style scoped>
.comments { margin: 22px 0; text-align: left; }
.comments > button { margin: 8px 0 16px; }
article { display: flex; padding: 16px 0; border-bottom: 1px solid #d5e2e1; }
.avatar { width: 46px; height: 46px; border-radius: 50%; margin-right: 14px; object-fit: cover; }
.body { flex: 1; }
.body p { margin: 6px 0; overflow-wrap: anywhere; white-space: pre-wrap; }
time { color: #5d6869; font-size: 13px; }
.like { background: none; border: none; cursor: pointer; margin: 0 14px; }
.like img { vertical-align: middle; width: 19px; height: 19px; }
</style>
