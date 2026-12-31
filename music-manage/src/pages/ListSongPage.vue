<template>
  <section>
    <h3>{{ $route.query.title }} 的音乐列表</h3>
    <el-form inline size="small" @submit.prevent>
      <el-form-item label="搜索当前歌单">
        <el-input v-model.trim="filter" clearable placeholder="请输入歌手或歌曲名" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="openEditor">添加歌曲</el-button>
        <el-button type="danger" :disabled="!selected.length" @click="remove(selected)">批量移除</el-button>
      </el-form-item>
    </el-form>
    <el-table :data="visibleSongs" row-key="songId" border size="small" v-loading="busy"
      @selection-change="selected = $event">
      <el-table-column type="selection" width="45" />
      <el-table-column label="歌曲图片" width="110" align="center">
        <template #default="{ row }"><img v-if="row.songPic" :src="mediaUrl(row.songPic)" alt=""></template>
      </el-table-column>
      <el-table-column prop="singerName" label="歌手" sortable />
      <el-table-column prop="songName" label="歌名" sortable />
      <el-table-column prop="songAlbum" label="专辑" sortable />
      <el-table-column label="操作" width="110" align="center">
        <template #default="{ row }">
          <el-button type="danger" size="small" @click="remove([row])">移除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-dialog title="添加歌曲" v-model="editing" width="400px">
      <el-form label-width="70px">
        <el-form-item label="歌手">
          <el-select v-model="singerId" filterable placeholder="请选择歌手" @change="loadSongs">
            <el-option v-for="singer in singers" :key="singer.singerId" :label="singer.singerName" :value="singer.singerId" />
          </el-select>
        </el-form-item>
        <el-form-item label="歌曲">
          <el-select v-model="songId" filterable placeholder="请选择歌曲">
            <el-option v-for="song in songs" :key="song.songId" :value="song.songId" :label="song.songName"
              :disabled="existing.has(song.songId)" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editing = false">取消</el-button>
        <el-button type="primary" :disabled="!songId" :loading="busy" @click="add">添加</el-button>
      </template>
    </el-dialog>
  </section>
</template>

<script>
import { listSongDetail, listSongAdd, delListSong, allSinger, allSong } from '../api'
import { mediaUrl, unwrap } from '../api/http'

export default {
  name: 'ListSongPage',
  data() {
    return {
      rows: [], selected: [], singers: [], songs: [],
      singerId: null, songId: null, filter: '', busy: false, editing: false
    }
  },
  computed: {
    playlistId() { return Number(this.$route.query.id) },
    existing() { return new Set(this.rows.map(row => row.songId)) },
    visibleSongs() {
      return this.rows.filter(row => [row.songName, row.singerName].some(name => (name || '').includes(this.filter)))
    }
  },
  created() {
    this.load()
  },
  methods: {
    mediaUrl,
    async load() {
      try {
        const result = await listSongDetail(this.playlistId)
        this.rows = Array.isArray(result.data) ? result.data : unwrap(result)
      } catch (error) {
        this.$message.error(error.message)
      }
    },
    async openEditor() {
      this.singerId = this.songId = null
      this.songs = []
      try {
        this.singers = unwrap(await allSinger())
        this.editing = true
      } catch (error) {
        this.$message.error(error.message)
      }
    },
    async loadSongs(id) {
      this.songId = null
      this.songs = []
      try {
        const songs = unwrap(await allSong(id))
        if (id === this.singerId) this.songs = songs
      } catch (error) {
        this.$message.error(error.message)
      }
    },
    async add() {
      if (!this.songId || this.busy) return
      this.busy = true
      try {
        unwrap(await listSongAdd({ songId: this.songId, songListId: this.playlistId }))
        this.editing = false
        this.filter = ''
        await this.load()
      } catch (error) {
        this.$message.error(error.message)
      } finally {
        this.busy = false
      }
    },
    async remove(rows) {
      const ids = rows.map(row => row.songId)
      try {
        await this.$confirm('确认从该歌单移除 ' + ids.length + ' 首歌？', '移除歌曲')
      } catch (cancel) {
        return
      }
      this.busy = true
      try {
        for (const id of ids) unwrap(await delListSong(this.playlistId, id))
        this.$message.success('已从歌单移除')
      } catch (error) {
        this.$message.error(error.message)
      } finally {
        await this.load()
        this.busy = false
      }
    }
  }
}
</script>

<style scoped>
section { padding: 20px; background: white; }
h3 { margin-bottom: 15px; }
img { width: 65px; height: 65px; object-fit: cover; }
</style>
