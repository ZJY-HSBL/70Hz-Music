<template>
  <div class="albumInfoBox">
    <div class="sheetBox">
      <!-- 顶部歌单信息 -->
      <img :src="getUrl(musicInfo.albumImg)" />
      <div class="leftBox">
        <div class="titleBox">
          <div class="showType">专辑</div>
          <div class="sheetname">{{musicInfo.albumName}}</div>
        </div>
        <div class="userInfo">
          <span class="userInfoName" v-if="musicInfo.singer != undefined">{{musicInfo.singer.singerName}}</span>
          <span>{{changeTiime(musicInfo.albumTime)}}</span>
        </div>
        <div class="userInfo">
          <span>歌曲:{{musicInfoList.length}}</span>
        </div>
        <div class="userInfo">
          <div class="userInfotext">简介:
            <span>{{musicInfo.albumDetails}}</span>
          </div>
        </div>
      </div>
    </div>
    <div class="selectTop">
      <div v-for="(item, index) in listNav" :key="index" :class="{selectNav: item.navId === selectIndex}"
        @click="selectNavFun(item)">{{item.title}}</div>
    </div>
    <!-- 歌曲列表 -->
    <div v-if="selectIndex === 1">
      <el-table :data="musicInfoList" stripe style="width: 100%" @cell-dblclick='celldblclick' @row-click='rowclick'>
        <el-table-column label="序号" width="80">
          <template #default="scope">
            <span v-if="scope.row.songId !== playingId">{{ scope.$index + 1 }}</span>
            <img v-else src="../../assets/image/paly01.png">
          </template>
        </el-table-column>
        <el-table-column label="收藏" width="120">
          <template #default="scope">
            <FavoriteButton :song-id="scope.row.songId" />
          </template>
        </el-table-column>
        <el-table-column prop="songName" label="歌名">
          <template #default="scope">
              <div class="name-wrapper">
                {{ scope.row.songName}}
              </div>
          </template>
        </el-table-column>
        <el-table-column prop="singer.singerName" label="歌手">
        </el-table-column>
        <el-table-column prop="album.albumName" label="专辑">
        </el-table-column>
        <el-table-column prop="address" label="操作">
          <div class="block">
            <el-popover trigger="click" placement="top">
              <el-cascader-panel :options="cascaderOptions" @change='addSheetFun'></el-cascader-panel>
              <template #reference><div class="name-wrapper"><img src="../../assets/image/more.png" /></div></template>
            </el-popover>
          </div>
        </el-table-column>
      </el-table>
    </div>
    <!-- 评论区 -->
    <CommentSection v-else-if="selectIndex === 2" :target-id="albumId" :target-type="2" />
  </div>
</template>

<script>
import { useMusicStore } from '@/store'
  import CommentSection from '@/components/CommentSection.vue'
  import FavoriteButton from '@/components/FavoriteButton.vue'
  import { mapState } from 'pinia'
  import endpoints from '@/api/endpoints'
  import { getUrl, http } from '@/api/client'
  export default {
    components: { FavoriteButton, CommentSection },
    name: 'Home',
    computed: {
      ...mapState(useMusicStore, {
        musicList: state => state.musicList,
        userInfos: state => state.userInfo,
        playingId: state => state.musicInfo.songId
      })
    },
    data() {
      return {
        albumId: '',
        timer: '',
        musicInfoList: [],
        musicInfo: {},
        selectIndex: 1,
        currentMusicInfo: {},
        listNav: [{
            title: '歌曲列表',
            navId: 1
          },
          {
            title: '评论',
            navId: 2
          }
        ],
        cascaderOptions: [{
          value: 'tianjiagedan',
          label: '添加到歌单',
          children: []
        }]
      }
    },
    created() {
      this.albumId = this.$route.query.albumId;
      this.getAlbumDetails();
      this.getAlbumList();
      if (this.userInfos.userId) {
        this.getMyMusicListInfo();
      }
    },
    methods: {
      getMyMusicListInfo() {
        http.get(endpoints.listByUserId + '?userId=' + this.userInfos.userId)
          .then(res => {
            if (res.data.code === '200') {
              if (res.data.data != null) {
                this.myMusiclist = res.data.data;
                this.myMusiclist.forEach(item => {
                  this.cascaderOptions[0].children.push({
                    label: item.listTitle,
                    value: item.listId
                  })
                })
              }
            }
          })
      },
      changeTiime(str) {
        if (str != undefined) {
          return str.substr(0, 10);
        }
      },
      getAlbumList() {
        http.get(endpoints.songOfAlbum + '?albumId=' + this.albumId)
          .then(res => {
            if (res.data.code === '200') {
              this.musicInfoList = res.data.data;
              this.timer = new Date().getTime();
            }
          })
      },
      getAlbumDetails() {
        http.get(endpoints.albumById + '?albumId=' + this.albumId)
          .then(res => {
            if (res.data.code === '200') {
              this.musicInfo = res.data.data;
            }
          })
      },
      celldblclick(song) {
        const list = this.musicInfoList
        useMusicStore().playFromList({ song, list })
      },
      selectNavFun(item) {
        this.selectIndex = item.navId;
      },
      rowclick(row) {
        this.currentMusicInfo = row;
      },
      addSheetFun(data) {
        // 调添加到歌单的接口
        http.post(endpoints.addSongToList + '/' + this.currentMusicInfo.songId + '/' + data[1])
          .then(res => {
            if (res.data.code === '200') {
              this.$message.success('已添加到歌单')
            }
          })
      },
      getUrl
    }
  }
</script>

<style lang="scss" scoped>
  .albumInfoBox {
    margin: 0 160px;
    background-color: #FFFFFF;
    padding: 20px 50px;
    border-radius: 15px;

    .sheetBox {
      margin-bottom: 20px;
      display: flex;
      gap: 20px;

      img {
        width: 170px;
        height: 170px;
      }

      .leftBox {
        .titleBox {
          display: flex;

          .showType {
            color: #DC143C;
            border: 2px solid #DC143C;
            border-radius: 5px;
            padding: 0 10px;
            line-height: 25px;
            font-size: 15px;
          }

          .sheetname {
            font-size: 18px;
            margin-left: 20px;
          }
        }

        .userInfo {
          display: flex;
          margin-top: 10px;

          span {
            font-size: 14px;
            margin-right: 20px;
            line-height: 35px;
          }

          .userInfotext {
            font-size: 14px;
            margin-right: 20px;
            line-height: 35px;

            span {
              font-size: 12px;
            }
          }

          .userInfoName {
            color: #0000CD;
          }
        }
      }
    }

    .selectTop {
      display: flex;

      div {
        font-size: 16px;
        width: 120px;
        text-align: center;
        cursor: pointer;
        line-height: 40px;
      }

      .selectNav {
        font-size: 20px;
        border-bottom: 2px solid red;
      }
    }

    .el-table__row {
      td {
        .cell {
          img {
            width: 20px;
            height: 20px;
            margin-right: 10px;
            cursor: pointer;
          }
        }
      }
    }
  }
</style>
