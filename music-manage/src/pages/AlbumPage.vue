<template>
  <div>
    <PagedTable ref="table" label="专辑" search-label="专辑名" id-key="albumId" filter-key="albumName"
      :fetch-page="list" :delete-item="remove" @create="$refs.editor.open()" @edit="edit">
      <el-table-column label="封面" width="115" align="center">
        <template #default="{ row }">
          <ImageUpload v-model="row.albumImg" :action="'/album/updateAlbumPic?id=' + row.albumId" />
        </template>
      </el-table-column>
      <el-table-column prop="albumName" sortable label="专辑名" />
      <el-table-column prop="albumSinger" sortable label="歌手">
        <template #default="{ row }">{{ singerNames[row.albumSinger] || row.albumSinger }}</template>
      </el-table-column>
      <el-table-column prop="albumDetails" label="简介" show-overflow-tooltip />
      <el-table-column prop="albumTime" sortable label="发行时间" />
      <el-table-column prop="updateTime" sortable label="更新时间" />
    </PagedTable>

    <RecordDialog ref="editor" label="专辑" id-key="albumId" :defaults="defaults" :create="setAlbum"
      :update="updateAlbum" @saved="$refs.table.load()">
      <template #default="{ form }">
        <el-form-item prop="albumName" label="专辑名" required>
          <el-input v-model.trim="form.albumName" placeholder="请输入专辑名" />
        </el-form-item>
        <el-form-item prop="albumSinger" label="歌手" required>
          <el-select v-model="form.albumSinger" placeholder="请选择歌手" filterable>
            <el-option v-for="item in singers" :key="item.singerId" :label="item.singerName" :value="item.singerId" />
          </el-select>
        </el-form-item>
        <el-form-item prop="albumDetails" label="简介" required>
          <el-input v-model.trim="form.albumDetails" placeholder="请输入简介" type="textarea" />
        </el-form-item>
        <el-form-item prop="albumTime" label="发行时间" required>
          <el-date-picker v-model="form.albumTime" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="封面"><ImageUpload v-model="form.albumImg" /></el-form-item>
      </template>
    </RecordDialog>
  </div>
</template>

<script>
import { getAllAlbumPage, setAlbum, updateAlbum, delAlbum, allSinger } from '../api'
import { pageData, unwrap } from '../api/http'
import ImageUpload from '../components/ImageUpload.vue'
import PagedTable from '../components/PagedTable.vue'
import RecordDialog from '../components/RecordDialog.vue'

export default {
  name: 'AlbumPage',
  components: { ImageUpload, PagedTable, RecordDialog },
  data() {
    return {
      singers: [],
      defaults: { albumName: '', albumSinger: null, albumDetails: '', albumTime: '', albumImg: '' }
    }
  },
  computed: {
    singerNames() {
      const names = {}
      for (const singer of this.singers) names[singer.singerId] = singer.singerName
      return names
    }
  },
  async created() {
    try {
      this.singers = unwrap(await allSinger())
    } catch (error) {
      this.$message.error(error.message)
    }
  },
  methods: {
    setAlbum,
    updateAlbum,
    list(pageNum, pageSize, name) { return getAllAlbumPage({ pageNum, pageSize, name }).then(pageData) },
    remove(id) { return delAlbum(id).then(unwrap) },
    edit(row) {
      this.$refs.editor.open({ ...row, albumTime: (row.albumTime || '').slice(0, 10) })
    }
  }
}
</script>
