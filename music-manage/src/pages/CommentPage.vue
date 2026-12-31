<template>
  <div class="comment-admin">
    <h3 v-if="playlistId">{{ $route.query.title }} 的评论</h3>
    <PagedTable ref="table" label="评论" search-label="评论内容" id-key="commId" filter-key="commDetails"
      :fetch-page="list" :delete-item="remove">
      <el-table-column prop="commId" sortable label="序号" width="90" align="center" />
      <el-table-column prop="commDetails" sortable label="评论内容" />
      <el-table-column label="审核通过" align="center" width="110">
        <template #default="{ row }">
          <el-switch :model-value="row.isShow === 1 ? 1 : 0" :active-value="1" :inactive-value="0"
            :disabled="saving" @change="review(row, $event)" />
        </template>
      </el-table-column>
      <el-table-column prop="commTime" sortable label="评论时间" align="center" />
      <el-table-column prop="commUserId" sortable label="评论人 ID" align="center" />
    </PagedTable>
  </div>
</template>

<script>
import { getAllCommPage, updateComm, delComm } from '../api'
import { unwrap, pageData } from '../api/http'
import PagedTable from '../components/PagedTable.vue'

export default {
  name: 'CommentPage',
  components: { PagedTable },
  data() {
    return { saving: false }
  },
  computed: {
    playlistId() { return this.$route.query.id }
  },
  methods: {
    list(pageNum, pageSize, commentDetails) {
      return getAllCommPage({ pageNum, pageSize, commentDetails, playlistId: this.playlistId }).then(pageData)
    },
    remove(id) {
      return delComm(id).then(unwrap)
    },
    async review(row, isShow) {
      this.saving = true
      try {
        unwrap(await updateComm({ commId: row.commId, isShow }))
        row.isShow = isShow
        this.$message.success(isShow ? '已通过审核' : '已隐藏评论')
      } catch (error) {
        this.$message.error(error.message)
      } finally {
        this.saving = false
      }
    }
  }
}
</script>

<style scoped>
h3 { padding: 20px 20px 0; background: white; }
</style>
