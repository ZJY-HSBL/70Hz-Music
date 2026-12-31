<template>
  <div>
    <PagedTable ref="table" label="轮播图" search-label="轮播图名" id-key="slideId" filter-key="slideName"
      :fetch-page="list" :delete-item="remove" @create="$refs.editor.open()" @edit="$refs.editor.open($event)">
      <el-table-column label="轮播图片" width="130" align="center">
        <template #default="{ row }">
          <ImageUpload v-model="row.slideImg" :action="'/slide/updateSlidePic?id=' + row.slideId" />
        </template>
      </el-table-column>
      <el-table-column prop="slideName" sortable label="轮播图名" />
      <el-table-column prop="slideAlbumId" sortable label="所属专辑">
        <template #default="{ row }">{{ albumName(row.slideAlbumId) }}</template>
      </el-table-column>
      <el-table-column prop="slideValid" label="是否启用" align="center">
        <template #default="{ row }">
          <el-switch :model-value="row.slideValid === 1 ? 1 : 0" :active-value="1" :inactive-value="0" @change="toggle(row, $event)" />
        </template>
      </el-table-column>
      <el-table-column prop="createTime" sortable label="创建时间" />
      <el-table-column prop="updateTime" sortable label="更新时间" />
    </PagedTable>

    <RecordDialog ref="editor" label="轮播图" id-key="slideId" :defaults="defaults" :create="setSlide"
      :update="updateSlide" @saved="$refs.table.load()">
      <template #default="{ form }">
        <el-form-item prop="slideName" label="轮播图名" required>
          <el-input v-model.trim="form.slideName" placeholder="请输入轮播图名" />
        </el-form-item>
        <el-form-item prop="slideAlbumId" label="所属专辑" required>
          <el-select v-model="form.slideAlbumId" placeholder="请选择专辑" filterable>
            <el-option v-for="item in albums" :key="item.albumId" :label="item.albumName" :value="item.albumId" />
          </el-select>
        </el-form-item>
        <el-form-item label="是否启用">
          <el-switch v-model="form.slideValid" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item label="轮播图"><ImageUpload v-model="form.slideImg" /></el-form-item>
      </template>
    </RecordDialog>
  </div>
</template>

<script>
import { getAllSlidePage, setSlide, updateSlide, delSlide, getAllAlbum } from '../api'
import { pageData, unwrap } from '../api/http'
import ImageUpload from '../components/ImageUpload.vue'
import PagedTable from '../components/PagedTable.vue'
import RecordDialog from '../components/RecordDialog.vue'

export default {
  name: 'SlidePage',
  components: { ImageUpload, PagedTable, RecordDialog },
  data() {
    return { albums: [], defaults: { slideName: '', slideAlbumId: null, slideImg: '', slideValid: 1 } }
  },
  async created() {
    try {
      this.albums = unwrap(await getAllAlbum())
    } catch (error) {
      this.$message.error(error.message)
    }
  },
  methods: {
    setSlide,
    updateSlide,
    list(pageNum, pageSize, name) { return getAllSlidePage({ pageNum, pageSize, name }).then(pageData) },
    remove(id) { return delSlide(id).then(unwrap) },
    albumName(id) {
      const album = this.albums.find(item => item.albumId === id)
      return album ? album.albumName : id
    },
    async toggle(row, slideValid) {
      try {
        unwrap(await updateSlide({ slideId: row.slideId, slideValid }))
        row.slideValid = slideValid
        this.$message.success('状态已更新')
      } catch (error) {
        this.$message.error(error.message)
      }
    }
  }
}
</script>
