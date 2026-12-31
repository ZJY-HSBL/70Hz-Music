<template>
  <div class="playlist-admin">
    <PagedTable ref="table" :label="label" :search-label="label + '名'" id-key="listId"
      filter-key="listTitle" :fetch-page="list" :delete-item="remove" @create="openEditor" @edit="openEditor">
      <el-table-column label="封面" width="115" align="center">
        <template #default="{ row }">
          <ImageUpload v-model="row.listImg" :action="'/lists/updateSongListPic?id=' + row.listId" />
        </template>
      </el-table-column>
      <el-table-column prop="listTitle" sortable label="标题" min-width="140">
        <template #default="{ row }">
          <el-tag :type="row.listTitle === featuredTitle ? 'danger' : 'success'">{{ row.listTitle }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="listUserId" label="创建者" sortable width="96" align="center" />
      <el-table-column prop="listDetails" label="简介" min-width="135" show-overflow-tooltip />
      <el-table-column prop="listType" :label="typeLabel" :filters="filters" :filter-method="matchesType" />
      <el-table-column prop="createTime" sortable label="创建时间" width="108" />
      <el-table-column prop="updateTime" sortable label="更新时间" width="108" />
      <el-table-column label="内容管理" width="124" align="center">
        <template #default="{ row }">
          <el-button link type="primary" @click="visit('/ListSong', row)">添加歌曲</el-button>
          <el-button link type="primary" @click="visit('/Comment', row)">评论</el-button>
        </template>
      </el-table-column>
    </PagedTable>

    <el-dialog :title="(form.listId ? '编辑' : '添加') + label" v-model="editing" width="510px">
      <el-form label-width="80px" size="small" @submit.prevent="save">
        <el-form-item label="标题" required>
          <el-input v-model.trim="form.listTitle" placeholder="请输入标题" />
        </el-form-item>
        <el-form-item label="简介" required>
          <el-input type="textarea" v-model.trim="form.listDetails" placeholder="请输入简介" />
        </el-form-item>
        <el-form-item :label="typeLabel" required>
          <el-select v-if="ranking" v-model="form.type" placeholder="请选择榜单类型">
            <el-option v-for="type in options" :key="type" :label="type" :value="type" />
          </el-select>
          <el-select v-else v-model="form.styles" multiple :multiple-limit="3" filterable
            placeholder="可选一至三种风格">
            <el-option v-for="style in options" :key="style" :label="style" :value="style" />
          </el-select>
        </el-form-item>
        <el-form-item label="封面" v-if="!form.listId">
          <ImageUpload v-model="form.listImg" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editing = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { getAllSongListPage, getAllRankListPage, setSongList, updateSongList, delSongList, allStyle } from '../api'
import { pageData, unwrap } from '../api/http'
import ImageUpload from '../components/ImageUpload.vue'
import PagedTable from '../components/PagedTable.vue'

const rankingTypes = ['声入人心榜', '特色音乐榜']

export default {
  name: 'SongListPage',
  components: { PagedTable, ImageUpload },
  props: { ranking: Boolean },
  data() {
    return {
      saving: false,
      editing: false,
      form: {},
      options: this.ranking ? rankingTypes : []
    }
  },
  computed: {
    label() { return this.ranking ? '榜单' : '歌单' },
    typeLabel() { return this.ranking ? '榜单类型' : '风格' },
    featuredTitle() { return this.ranking ? '热歌榜' : '我喜欢的音乐' },
    filters() { return this.options.map(value => ({ text: value, value })) }
  },
  async created() {
    if (this.ranking) return
    try {
      this.options = unwrap(await allStyle()).map(style => style.styleName)
    } catch (error) {
      this.$message.error(error.message)
    }
  },
  methods: {
    list(pageNum, pageSize, title) {
      const fetchPage = this.ranking ? getAllRankListPage : getAllSongListPage
      return fetchPage({ pageNum, pageSize, title }).then(pageData)
    },
    remove(id) {
      return delSongList(id).then(unwrap)
    },
    matchesType(value, row) {
      return (row.listType || '').split(',').includes(value)
    },
    visit(path, row) {
      this.$router.push({ path, query: { id: row.listId, title: row.listTitle } })
    },
    openEditor(row = {}) {
      const type = row.listType || ''
      this.form = {
        listId: row.listId,
        listTitle: row.listTitle || '',
        listDetails: row.listDetails || '',
        listImg: row.listImg,
        type,
        styles: type.split(',').filter(Boolean)
      }
      this.editing = true
    },
    async save() {
      if (this.saving) return
      const { listId, listTitle, listDetails, listImg, type, styles } = this.form
      const listType = this.ranking ? type : styles.join(',')
      if (!listTitle || !listDetails || !listType) return this.$message.warning('请填写标题、简介和' + this.typeLabel)
      this.saving = true
      try {
        const data = { listTitle, listDetails, listType }
        const result = listId
          ? await updateSongList({ ...data, listId })
          : await setSongList({ ...data, listImg, listUserId: 0 })
        unwrap(result)
        this.editing = false
        this.$message.success('保存成功')
        await this.$refs.table.load(listId ? undefined : 1)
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
.el-select { width: 100%; }
</style>
