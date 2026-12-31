<template>
  <div>
    <h3>{{ $route.query.name }} 的音乐列表</h3>
    <audio ref="preview" @ended="playingId = null" @error="playingId = null"></audio>
    <PagedTable ref="table" label="歌曲" search-label="歌曲名" id-key="songId" filter-key="songName"
      :fetch-page="list" :delete-item="remove" @create="openEditor()" @edit="openEditor">
      <el-table-column label="封面" width="115" align="center">
        <template #default="{ row }">
          <ImageUpload v-model="row.pic" :action="'/song/updateSongPic?id=' + row.songId" />
        </template>
      </el-table-column>
      <el-table-column prop="songName" label="歌名" sortable />
      <el-table-column label="歌词" min-width="185">
        <template #default="{ row }"><p class="lyrics">{{ lyrics(row.songLyc) }}</p></template>
      </el-table-column>
      <el-table-column prop="style" label="风格" sortable />
      <el-table-column prop="createTime" label="创建时间" sortable />
      <el-table-column prop="updateTime" label="更新时间" sortable />
      <el-table-column label="音频" width="120" align="center">
        <template #default="{ row }">
          <el-button link type="primary" @click="preview(row)">{{ playingId === row.songId ? '暂停' : '试听' }}</el-button>
          <el-upload :with-credentials="true" :show-file-list="false" :action="mediaUrl('/song/updateSong?id=' + row.songId)"
            :on-success="replaceAudio" :on-error="uploadFailed">
            <el-button size="small">更新歌曲</el-button>
          </el-upload>
        </template>
      </el-table-column>
    </PagedTable>
    <RecordDialog ref="editor" label="歌曲" id-key="songId" :defaults="defaults" :create="create" :update="update"
      @saved="$refs.table.load()">
      <template #default="{ form, editing }">
        <el-form-item prop="songName" label="歌名" required>
          <el-input v-model.trim="form.songName" placeholder="请输入歌名" />
        </el-form-item>
        <el-form-item prop="songAlbum" label="专辑" required>
          <el-select v-model="form.songAlbum" filterable placeholder="请选择所属专辑">
            <el-option v-for="album in albums" :key="album.albumId" :label="album.albumName" :value="album.albumId" />
          </el-select>
        </el-form-item>
        <el-form-item label="歌词">
          <el-input v-model="form.songLyc" type="textarea" placeholder="请输入歌词" />
        </el-form-item>
        <el-form-item label="风格" prop="styles" required>
          <el-select v-model="form.styles" multiple :multiple-limit="3" filterable placeholder="可选一至三种风格">
            <el-option v-for="style in styles" :key="style.styleId" :label="style.styleName" :value="style.styleName" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="!editing" label="音频">
          <audio v-if="form.songFilePath" :src="mediaUrl(form.songFilePath)" controls></audio>
          <el-upload :action="mediaUrl('/file/upload?type=music')" :with-credentials="true"
            :show-file-list="false" :on-success="result => uploadAudio(result, form)" :on-error="uploadFailed">
            <el-button>上传歌曲</el-button>
          </el-upload>
        </el-form-item>
        <el-form-item label="封面">
          <el-select v-model="form.pic" filterable placeholder="选择专辑封面">
            <el-option v-for="album in albums" :key="album.albumId" :label="album.albumName" :value="album.albumImg" />
          </el-select>
          <img v-if="form.pic" class="cover" :src="mediaUrl(form.pic)" alt="封面预览">
        </el-form-item>
      </template>
    </RecordDialog>
  </div>
</template>

<script>
import { songOfSingerId, updateSong, delSong, addSong, allStyle, AlbumBySinger } from '../api'
import { mediaUrl, pageData, unwrap } from '../api/http'
import ImageUpload from '../components/ImageUpload.vue'
import PagedTable from '../components/PagedTable.vue'
import RecordDialog from '../components/RecordDialog.vue'

export default {
  name: 'SongPage',
  components: { ImageUpload, PagedTable, RecordDialog },
  data() {
    return {
      albums: [], styles: [], playingId: null,
      defaults: { songName: '', songAlbum: null, songLyc: '', styles: ['流行', '华语'], songFilePath: '', pic: '' }
    }
  },
  computed: {
    singerId() { return Number(this.$route.query.id) }
  },
  async created() {
    try {
      const [styles, albums] = await Promise.all([allStyle(), AlbumBySinger(this.singerId)])
      this.styles = unwrap(styles)
      this.albums = unwrap(albums)
    } catch (error) {
      this.$message.error(error.message)
    }
  },
  beforeUnmount() {
    this.$refs.preview.pause()
  },
  methods: {
    mediaUrl,
    list(pageNum, pageSize, songName) {
      return songOfSingerId({ pageNum, pageSize, songName, singerId: this.singerId }).then(pageData)
    },
    remove(id) { return delSong(id).then(unwrap) },
    lyrics(text) { return (text || '').replace(/\[\d+:\d+(?:[.:]\d+)?\]/g, '') },
    openEditor(row) {
      this.$refs.preview.pause()
      this.playingId = null
      const data = row ? { ...row, styles: (row.style || '').split(',').filter(Boolean) } : {}
      this.$refs.editor.open(data)
    },
    create({ styles, ...song }) {
      return addSong({ ...song, style: styles.join(','), songSinger: this.singerId })
    },
    update({ styles, songId, songName, songAlbum, songLyc, pic }) {
      return updateSong({ songId, songName, songAlbum, songLyc, pic, style: styles.join(',') })
    },
    async preview(row) {
      const audio = this.$refs.preview
      if (this.playingId === row.songId) {
        audio.pause()
        this.playingId = null
        return
      }
      if (!row.songFilePath) return this.$message.warning('请先上传歌曲')
      const url = mediaUrl(row.songFilePath)
      if (audio.src !== url) audio.src = url
      try {
        await audio.play()
        this.playingId = row.songId
      } catch (error) {
        if (error.name !== 'AbortError') this.$message.warning('音频缺失或无法播放')
      }
    },
    uploadAudio(result, form) {
      if (result.code !== '200') return this.$message.error(result.msg || '上传失败')
      form.songFilePath = result.data
    },
    replaceAudio(result) {
      if (result.code !== '1') return this.$message.error(result.message || '更新失败')
      this.$message.success('歌曲已更新')
      this.$refs.table.load()
    },
    uploadFailed() { this.$message.error('歌曲上传失败，请检查文件和登录状态') }
  }
}
</script>

<style scoped>
h3 { padding: 18px 20px 0; background: white; }
.lyrics { max-height: 95px; overflow: auto; white-space: pre-line; }
.cover { display: block; width: 80px; height: 80px; margin-top: 10px; object-fit: cover; }
</style>
