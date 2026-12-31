<template>
  <div class="resultBox">
    <div>
      <el-tabs v-model="activeName" @tab-change="handleClick">
        <el-tab-pane label="歌曲" name="1" />
        <el-tab-pane label="歌单" name="2" />
        <el-tab-pane label="歌手" name="3" />
        <el-tab-pane label="专辑" name="4" />
        <el-tab-pane label="用户" name="5" />
      </el-tabs>
    </div>
    <div>
      <div v-if="activeName === '1'">
        <el-table :data="songInfo" stripe style="width: 100%" @cell-dblclick='celldblclick1'>
          <el-table-column label="序号" width="100">
            <template #default="scope">
              <span v-if="scope.row.songId !== playingId">{{ scope.$index + 1 }}</span>
            <img v-else src="../../assets/image/paly01.png">
            </template>
          </el-table-column>
          <el-table-column label="操作" width="120">
            <template #default="scope">
              <FavoriteButton :song-id="scope.row.songId" />
            </template>
          </el-table-column>
          <el-table-column label="歌名">
            <template #default="scope">
              <el-popover trigger="click" placement="top">
                <div class="name-wrapper">
                  {{ scope.row.songName }}
                </div>
              </el-popover>
            </template>
          </el-table-column>
          <el-table-column prop="singer.singerName" label="歌手">
          </el-table-column>
          <el-table-column prop="album.albumName" label="专辑">
          </el-table-column>
        </el-table>
      </div>
      <div v-if="activeName === '2'">
        <el-table :data="listInfo" stripe style="width: 100%" @cell-dblclick='celldblclick2'>
          <el-table-column label="序号" width="100">
            <template #default="scope">
              <span>{{scope.$index + 1}}</span>
            </template>
          </el-table-column>
          <el-table-column label="封面" width="300">
            <template #default="scope">
              <img :src="getUrl(scope.row.listImg)">
            </template>
          </el-table-column>
          <el-table-column label="名字">
            <template #default="scope">
              <el-popover trigger="click" placement="top">
                <div class="name-wrapper">
                  {{ scope.row.listTitle }}
                </div>
              </el-popover>
            </template>
          </el-table-column>
          <el-table-column prop="user.userName" label="创建者">
          </el-table-column>
        </el-table>
      </div>
      <div v-if="activeName === '3'">
        <el-table :data="singerInfo" stripe style="width: 100%" @cell-dblclick='celldblclick3'>
          <el-table-column label="序号" width="100">
            <template #default="scope">
              <span>{{scope.$index + 1}}</span>
            </template>
          </el-table-column>
          <el-table-column label="图片" width="300">
            <template #default="scope">
              <img :src="getUrl(scope.row.singerPhoto)">
            </template>
          </el-table-column>
          <el-table-column label="名字">
            <template #default="scope">
              <el-popover trigger="click" placement="top">
                <div class="name-wrapper">
                  {{ scope.row.singerName }}
                </div>
              </el-popover>
            </template>
          </el-table-column>
        </el-table>
      </div>
      <div v-if="activeName === '4'">
        <el-table :data="albumInfo" stripe style="width: 100%" @cell-dblclick='celldblclick4'>
          <el-table-column label="序号" width="100">
            <template #default="scope">
              <span>{{scope.$index + 1}}</span>
            </template>
          </el-table-column>
          <el-table-column label="图片" width="200">
            <template #default="scope">
              <img :src="getUrl(scope.row.albumImg)">
            </template>
          </el-table-column>
          <el-table-column label="名字">
            <template #default="scope">
              <el-popover trigger="click" placement="top">
                <div class="name-wrapper">
                  {{ scope.row.albumName }}
                </div>
              </el-popover>
            </template>
          </el-table-column>
          <el-table-column prop="singer.singerName" label="歌手">
          </el-table-column>
        </el-table>
      </div>
      <div v-if="activeName === '5'">
        <el-table :data="userInfo" stripe style="width: 100%" @cell-dblclick='celldblclick5'>
          <el-table-column label="序号" width="100">
            <template #default="scope">
              <span>{{scope.$index + 1}}</span>
            </template>
          </el-table-column>
          <el-table-column label="图片" width="300">
            <template #default="scope">
              <img :src="getUrl(scope.row.userPhoto)">
            </template>
          </el-table-column>
          <el-table-column label="名字">
            <template #default="scope">
              <el-popover trigger="click" placement="top">
                <div class="name-wrapper">
                  {{ scope.row.userName }}
                </div>
              </el-popover>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>
  </div>
</template>

<script>
import { useMusicStore } from '@/store'
  import FavoriteButton from '@/components/FavoriteButton.vue'
  import { mapState } from 'pinia'
  import endpoints from '@/api/endpoints'
  import { getUrl, http } from '@/api/client'
  export default {
    components: { FavoriteButton },
    computed: {
      ...mapState(useMusicStore, {
        searchStr: state => state.searchWord,
        userInfos: state => state.userInfo,
        playingId: state => state.musicInfo.songId
      })
    },
    data() {
      return {
        searchWord: '',
        activeName: '1',
        songInfo: [],
        listInfo: [],
        singerInfo: [],
        albumInfo: [],
        userInfo: []
      }
    },
    watch: {
      searchStr(newVal, oldVal) {
        this.searchWord = newVal;
        this.activeName = '1';
        this.searchSong();
      }
    },
    created() {
      this.searchWord = this.$route.query.searchWord;
      this.searchSong();
    },
    methods: {
      handleClick(tab, event) {
        if (this.activeName === '1') {
          this.searchSong();
        } else if (this.activeName === '2') {
          this.searchList();
        } else if (this.activeName === '3') {
          this.searchSinger();
        } else if (this.activeName === '4') {
          this.searchAlbum();
        } else {
          this.searchUser();
        }
      },
      celldblclick1(song) {
        const list = this.songInfo
        useMusicStore().playFromList({ song, list })
      },
      celldblclick2(data) {
        this.$router.push({
          path: '/listInfo',
          query: {
            listId: data.listId
          }
        })
      },
      celldblclick3(data) {
        this.$router.push({
          path: '/singerInfo',
          query: {
            singerId: data.singerId,
            singerPhoto: data.singerPhoto,
            singerName: data.singerName
          }
        })
      },
      celldblclick4(data) {
        this.$router.push({
          path: '/albumInfo',
          query: {
            albumId: data.albumId
          }
        })
      },
      celldblclick5(data) {
        this.$router.push({
          path: '/userInfo',
          query: {
            userId: data.userId
          }
        })
      },
      getUrl,
      searchSong() {
        http.get(endpoints.songByName + '?songName=' + this.searchWord)
          .then(res => {
            if (res.data.code === '200') {
              this.songInfo = res.data.data;
            }
          })
      },
      searchList() {
        http.get(endpoints.listByName + '?listName=' + this.searchWord)
          .then(res => {
            if (res.data.code === '200') {
              this.listInfo = res.data.data;
            }
          })
      },
      searchSinger() {
        http.get(endpoints.singerByName + '?singerName=' + this.searchWord)
          .then(res => {
            if (res.data.code === '200') {
              this.singerInfo = res.data.data;
            }
          })
      },
      searchAlbum() {
        http.get(endpoints.albumByName + '?albumName=' + this.searchWord)
          .then(res => {
            if (res.data.code === '200') {
              this.albumInfo = res.data.data;
            }
          })
      },
      searchUser() {
        http.get(endpoints.userByName + '?userName=' + this.searchWord)
          .then(res => {
            if (res.data.code === '200') {
              this.userInfo = res.data.data;
            }
          })
      }
    }
  }
</script>

<style scoped>
  .resultBox {
    margin: 0 160px;
    background-color: #FFFFFF;
    padding: 20px 50px;
    border-radius: 25px;
  }
  img {
    width: 50px;
    height: 50px;
    margin-right: 10px;
    cursor: pointer;
    border-radius: 10px;
  }
</style>
