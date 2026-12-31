<template>
  <div class="footerCom">
    <audio ref="audio" :src="getUrl(musicInfo.songFilePath)" @timeupdate="timeUpdate"
      @playing="setPlaying(true)" @pause="setPlaying(false)" @ended="step(1, true)"
      @loadedmetadata="onLoaded" @error="audioError"></audio>
    <div class="block">
      <div class="controlBox">
        <img src="../assets/image/shangyishou.png" @click="step(-1)">
        <img v-if="playing" @click="pause" class="controlImage" src="../assets/image/audioplaue.png">
        <img v-else @click="play" class="controlImage" src="../assets/image/audioplay.png">
        <img src="../assets/image/last.png" @click="step(1)">
      </div>
      <div class="audioIndo">
        <img @click="$router.push('/playSong')" v-if="musicInfo.album != null " :src="getUrl(musicInfo.album.albumImg)">
        <img v-else src="../assets/image/meun05.png">
        <div class='slider_Info'>
          <div class="musicName">
            <span>{{musicInfo.songName}}</span>
            <span class="musicor_Info" v-if="musicInfo.singer != null">{{musicInfo.singer.singerName}}</span>
          </div>
          <div class="time_slwer">
            <el-slider class="sliderBox" v-model="sliderTime" :format-tooltip="formatTooltip"
              @change="changeCurrentTime"></el-slider>
            <div class="demonstration">{{currentTime}} / {{totalTime}}</div>
          </div>
        </div>
        <div class="controlBox" @mouseenter="showVolume" @mouseleave="hideVolume">
          <div class="sliderblock">
            <el-slider v-model="vocalModel" vertical height="100px" v-show='showslider' @input="changeVolume"
              :show-tooltip='false'>
            </el-slider>
          </div>
          <img class="vocalNumber" src="../assets/image/vocalNumber.png">
        </div>
        <div class="controlBox">
          <FavoriteButton v-if="musicInfo.songId" class="vocalNumber" player :song-id="musicInfo.songId" />
        </div>
        <div class="controlBox" @click="downloadSong">
          <img class="vocalNumber" src="../assets/image/download.png">
        </div>
        <div class="controlBox">
          <img class="vocalNumber" :src="modeIcon" :title="modeLabel" :alt="modeLabel" @click="changeMode">
        </div>
        <div class="controlBox" @click="drawer = !drawer">
          <img class="vocalNumber" src="../assets/image/musiclisticon.png">
        </div>
      </div>
    </div>
    <div>
      <el-drawer :modal="false" title="当前播放" v-model="drawer">
       <h4 style="color:#1bb3a8;text-align:center" >当前模式：{{userInfo.model}}</h4>
        <span >总{{queue.length}}首</span>
        <el-table :data="queue" stripe style="width: 100%" @cell-dblclick='selectSong'>
          <el-table-column label="序号" width="80">
            <template #default="scope">
              <span v-if="scope.row.songId !== musicInfo.songId">{{scope.$index + 1}}</span>
              <img class="playImg" v-else src="../assets/image/paly01.png">
            </template>
          </el-table-column>
          <el-table-column prop="songName" label="歌名">
          </el-table-column>
          <el-table-column prop="singer.singerName" label="歌手">
          </el-table-column>
          <el-table-column prop="album.albumName" label="专辑">
          </el-table-column>
        </el-table>
      </el-drawer>
    </div>
  </div>
</template>
<script>
import { useMusicStore } from '@/store'
import { mapState } from 'pinia'
import FavoriteButton from './FavoriteButton.vue'
import { download, getUrl, http } from '@/api/client'
import endpoints from '@/api/endpoints'
import { Mode, nextIndex, formatTime } from '@/player/queue.mjs'
import orderIcon from '../assets/image/list01.png'
import repeatIcon from '../assets/image/list02.png'
import randomIcon from '../assets/image/list03.png'
import loopIcon from '../assets/image/list04.png'
import favoritesIcon from '../assets/image/list05.png'

const icons = [orderIcon, repeatIcon, randomIcon, loopIcon, favoritesIcon]
const labels = ['顺序播放', '单曲循环', '随机播放', '列表循环', '收藏循环']

export default {
  name: 'MusicPlay',
  components: { FavoriteButton },
  data () {
    return {
      mode: Mode.ORDER,
      favorites: [],
      sliderTime: 0,
      playing: false,
      currentTime: '00:00',
      duration: 0,
      vocalModel: 30,
      showslider: false,
      drawer: false,
      hideTimer: null
    }
  },
  computed: {
    ...mapState(useMusicStore, {
      musicList: state => state.musicList,
      musicInfo: state => state.musicInfo,
      userInfo: state => state.userInfo,
      liked: state => state.myLikeList
    }),
    queue () {
      return this.mode === Mode.FAVORITES ? this.favorites : this.musicList
    },
    totalTime () { return formatTime(this.duration) },
    modeIcon () { return icons[this.mode] },
    modeLabel () { return labels[this.mode] }
  },
  watch: {
    liked () {
      if (!this.userInfo.userId) {
        this.favorites = []
        this.mode = Mode.ORDER
      } else if (this.mode === Mode.FAVORITES) {
        this.loadFavorites()
      }
    },
    musicList () {
      if (this.mode === Mode.FAVORITES) this.mode = Mode.ORDER
    },
    musicInfo (song, previous) {
      if (!song.songFilePath) return this.audioError()
      if (song.songFilePath === previous.songFilePath) this.restart()
    }
  },
  mounted () {
    this.$refs.audio.volume = this.vocalModel / 100
  },
  beforeUnmount () {
    clearTimeout(this.hideTimer)
  },
  methods: {
    getUrl,
    async changeMode () {
      const next = (this.mode + 1) % icons.length
      if (next === Mode.FAVORITES) {
        if (!this.userInfo.userId) {
          this.mode = Mode.ORDER
          return
        }
        if (!await this.loadFavorites()) return
      }
      this.mode = next
    },
    async loadFavorites () {
      try {
        const { userId } = this.userInfo
        const { data } = await http.get(endpoints.getUserLikeSong, { params: { userId } })
        if (!data.data || !data.data.length) throw new Error('未找到收藏歌单')
        const response = await http.get(endpoints.songOfLists, { params: { listId: data.data[0].listId } })
        if (userId !== this.userInfo.userId) return false
        this.favorites = response.data.data || []
        if (this.favorites.length) return true
        this.mode = Mode.ORDER
        this.$message.info('还没有收藏歌曲')
      } catch (error) {
        this.$message.warning(error.message)
      }
      return false
    },
    step (direction, ended = false) {
      const current = this.queue.findIndex(song => song.songId === this.musicInfo.songId)
      const index = nextIndex({ current, size: this.queue.length, mode: this.mode, direction, ended })
      if (index < 0) return this.pause()
      this.selectSong(this.queue[index])
    },
    selectSong (song) {
      if (song.songId === this.musicInfo.songId) return this.restart()
      useMusicStore().musicInfo = song
    },
    restart () {
      this.$refs.audio.currentTime = 0
      this.play()
    },
    formatTooltip (value) {
      return formatTime(this.duration * value / 100)
    },
    timeUpdate ({ target }) {
      if (!Number.isFinite(target.duration) || !target.duration) return
      this.sliderTime = Math.floor(target.currentTime / target.duration * 100)
      this.currentTime = formatTime(target.currentTime)
      useMusicStore().currentTime = target.currentTime
    },
    onLoaded ({ target }) {
      this.duration = target.duration
      this.sliderTime = 0
      this.play()
    },
    setPlaying (playing) {
      this.playing = playing
      useMusicStore().playState = playing ? 2 : 1
    },
    async play () {
      if (!this.musicInfo.songFilePath) return this.audioError()
      const { audio } = this.$refs
      const { songId } = this.musicInfo
      const starting = audio.currentTime === 0
      try {
        await audio.play()
      } catch (error) {
        if (error.name === 'NotAllowedError') this.$message.info('请点击播放按钮开始播放')
        return
      }
      if (starting) {
        http.get(endpoints.increasePlayCount, { params: { songId } })
          .catch(() => this.$message.warning('播放次数更新失败'))
      }
    },
    pause () {
      this.$refs.audio.pause()
    },
    audioError () {
      if (!this.musicInfo.songId) return
      this.pause()
      this.currentTime = '00:00'
      this.duration = this.sliderTime = 0
      this.$message.warning('本地音频缺失或无法播放，请在管理端补充歌曲文件')
    },
    changeCurrentTime (value) {
      if (this.duration) this.$refs.audio.currentTime = this.duration * value / 100
    },
    showVolume () {
      clearTimeout(this.hideTimer)
      this.showslider = true
    },
    hideVolume () {
      this.hideTimer = setTimeout(() => { this.showslider = false }, 1000)
    },
    changeVolume (value) {
      this.$refs.audio.volume = value / 100
    },
    async downloadSong () {
      const { songFilePath, singer, songName } = this.musicInfo
      if (!songFilePath) return this.audioError()
      try {
        const { data } = await download(getUrl(songFilePath))
        const link = document.createElement('a')
        link.download = (singer ? singer.singerName + '-' : '') + songName + '.' + songFilePath.split('.').pop()
        link.href = URL.createObjectURL(data)
        link.click()
        setTimeout(() => URL.revokeObjectURL(link.href), 1000)
      } catch {
        this.$message.error('歌曲下载失败，请检查音频文件')
      }
    }
  }
}
</script>

<style scoped lang="scss">
  .footerCom {
    position: fixed;
    bottom: 0px;
    left: 0px;
    right: 0px;
    height: 60px;
    padding: 0px 150px;
/*    background-color: #fff;*/
    background: #003d4d;  /* fallback for old browsers */
    background: -webkit-linear-gradient(to right,#00c996,#003d4d);  /* Chrome 10-25, Safari 5.1-6 */
    background: linear-gradient(to right,#00c996,#003d4d); /* W3C, IE 10+/ Edge, Firefox 16+, Chrome 26+, Opera 12+, Safari 7+ */
    display: flex;
    justify-content: space-between;

    .block {
      display: flex;
      color: #000;
      gap: 20px;
      line-height: 70px;

      .controlBox {
        display: flex;
        align-items: center;
        position: relative;

        img {
          width: 20px;
          height: 20px;
          cursor: pointer;
          margin-right: 30px;
        }

        .controlImage {
          width: 25px;
          height: 25px;
        }

        .vocalNumber {
          width: 25px;
          height: 25px;
          margin-right: 30px;
        }

        .sliderblock {
          position: absolute;
          bottom: 40px;
          left: -8px;
        }
      }

      .audioIndo {
        display: flex;
        align-items: center;
        justify-content: space-between;

        img {
          width: 50px;
          height: 50px;
          margin-right: 20px;
          border-radius: 15px;
          cursor: pointer;
        }

        .slider_Info {
          color: #000;
          margin-right: 20px;

          .musicName {
            line-height: 10px;
            color: #000;
            font-size: 14px;
            margin-top: 10px;

            .musicor_Info {
              font-size: 14px;
              margin-left: 10px;
              color: #000000;
            }
          }

          .time_slwer {
            display: flex;
            color: #000;

            .demonstration {
              width: 144px;
              line-height: 37px;
              font-size: 14px;
            }

            .sliderBox {
              // display: flex;
              // align-items: center;
              width: 500px;
              margin-right: 20px;
              color: #39ced8;
            }
          }
        }
      }
    }
  }

  .el-drawer__wrapper {
    margin-top: 61px;
    margin-bottom: 61px;

    .el-drawer__container,
    .el-drawer__open {
      border: 1px solid red;
    }
  }
  .playImg {
    width: 20px;
    height: 20px;
  }

</style>
