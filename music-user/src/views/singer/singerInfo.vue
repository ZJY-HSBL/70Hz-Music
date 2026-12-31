<template>
  <div class="singerInfoBox">
    <div class="headerInfo">
      <div class="imgaBox">
        <img :src="getUrl(singerPhoto)">
      </div>
      <div class="singerInfo">
        <div class="name_box">
          <div class="name">{{singerName}}</div>
          <div class="userBtn">
            <el-button v-if="isFocus == 1" round @click="cancelFocus()">已关注</el-button>
            <el-button v-else round @click="addFocus()">关注</el-button>
          </div>
        </div>
        <div>简介:{{singerDetails}}</div>
        <div>歌曲数:{{songList.length}} <span style="width:30px"></span> 专辑数:{{albumList.length}}</div>
      </div>
    </div>
    <div class="footerBox">
      <div v-for="(item, index) in menuList" :key="index" :class="{selectDiv: item.menuId === selectIndex}"
        @click="selectfun(item.menuId)">{{item.title}}</div>
    </div>
    <div v-if="selectIndex == 1">
      <el-table :data="songList" stripe style="width: 100%" @cell-dblclick='celldblclick' @row-click='rowclick'>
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
        <el-table-column label="歌名">
          <template #default="scope">
              <div class="name-wrapper">
                {{ scope.row.songName }}
              </div>
          </template>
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
    <!-- 专辑 -->
    <div v-else-if="selectIndex == 2" class="ablumBox">
      <div class="ablumItem" v-for="(item, index) in albumList" :key="index" @click="selsectAblum(item)">
        <img :src="getUrl(item.albumImg)">
        <div>{{item.albumName}}</div>
        <div class="timeBox">{{changeTime(item.albumTime)}}</div>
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
    data() {
      return {
        singerId: '',
        menuList: [{
            title: '歌曲',
            menuId: 1
          },
          {
            title: '专辑',
            menuId: 2
          }
        ],
        selectIndex: 1,
        albumList: [],
        songList: [],
        singerDetails: '',
        singerPhoto: '',
        singerName: '',
        currentMusicInfo: {},
        isFocus: 0,
        cascaderOptions: [{
          value: 'tianjiagedan',
          label: '添加到歌单',
          children: []
        }]
      }
    },
    computed: {
      ...mapState(useMusicStore, {
        userInfos: state => state.userInfo,
        playingId: state => state.musicInfo.songId
      })
    },
    created() {
      this.singerId = this.$route.query.singerId;
      this.singerDetails = this.$route.query.singerDetails;
      this.singerPhoto = this.$route.query.singerPhoto;
      this.singerName = this.$route.query.singerName;
      this.getallInfo();
      this.getallsong();
      if (this.userInfos.userId) {
        this.getMyMusicListInfo();
        this.singerIsFocus();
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
      getallInfo() {
        http.get(endpoints.albumOfSinger + '?singerId=' + this.singerId)
          .then(res => {
            if (res.data.code === '200') {
              if (res.data.data != null) {
                this.albumList = res.data.data;
              }
            }
          })
      },
      getallsong() {
        http.get(endpoints.songOfSinger + '?singerId=' + this.singerId)
          .then(res => {
            if (res.data.code === '200') {
              this.songList = res.data.data;
            }
          })
      },
      selectfun(index) {
        this.selectIndex = index;
      },
      changeTime(str) {
        if (str != undefined) {
          return str.substr(0, 10);
        }
      },
      celldblclick(song) {
        const list = this.songList
        useMusicStore().playFromList({ song, list })
      },
      selsectAblum(item) {
        this.$router.push({
          path: '/albumInfo',
          query: {
            albumId: item.albumId
          }
        })
      },
      rowclick(row) {
        this.currentMusicInfo = row;
      },
      getUrl,
      addSheetFun(data) {
        // 调添加到歌单的接口
        http.post(endpoints.addSongToList + '/' + this.currentMusicInfo.songId + '/' + data[1])
          .then(res => {
            if (res.data.code === '200') {
              this.$message.success('已添加到歌单')
            }
          })
      },
      singerIsFocus() {
        http.get(endpoints.singerIsFocus + '?userId=' + this.userInfos.userId + '&singerId=' + this
            .singerId)
          .then(res => {
            if (res.data.code === '200') {
              this.isFocus = res.data.data;
            }
          })
      },
      cancelFocus() {
        if (this.userInfos.userId) {
          http.delete(endpoints.delFocus + '?userId=' + this.singerId + '&myId=' + this.userInfos
              .userId + '&type=2')
            .then(res => {
              if (res.data.code === '200') {
                this.isFocus = 0;
              }
            })
        } else {
          this.$message({
            message: '请先登录',
            type: 'warning'
          });
        }
      },
      addFocus() {
        if (this.userInfos.userId) {
          http.post(endpoints.addFocus + '?userId=' + this.singerId + '&myId=' + this.userInfos
              .userId +
              '&type=2')
            .then(res => {
              if (res.data.code === '200') {
                this.isFocus = 1;
              }
            })
        } else {
          this.$message({
            message: '请先登录',
            type: 'warning'
          });
        }
      }
    }
  }
</script>
<style lang='scss' scoped>
  .singerInfoBox {
    margin: 0 160px;
    background-color: #FFFFFF;
    padding: 20px 50px;
    border-radius: 25px;

    .headerInfo {
      display: flex;

      .imgaBox {
        width: 250px;
        height: 250px;

        img {
          width: 100%;
          height: 100%;
          z-index: 9;
          border-radius: 25px;
          box-shadow: -5px 5px 5px rgba(18, 170, 156,2);
        }
      }

      .singerInfo {
        background: linear-gradient(to right, rgba(252, 183, 102, 0.8) 0%, rgba(18, 170, 156,2) 100% );
        padding-left: 30px;
        opacity: 0.7;
        font-size: 20px;
        width: 845px;
        border-radius: 25px;
        box-shadow: 10px 10px 5px rgba(18, 170, 156,2);

        div {
          width: 700px;
          margin-top: 10px;
          color: #000000;
        }

        .name_box {
          display: flex;
          font-size: 30px;
          font-weight: 700;

          .userBtn {
            margin-left: 400px;
            color: #3bfef1;
          }
        }
      }
    }

    .footerBox {
      display: flex;
      margin-top: 20px;
      margin-bottom: 20px;

      div {
        width: 100px;
        text-align: center;
        line-height: 50px;
        font-size: 20px;
        cursor: pointer;
      }

      .selectDiv {
        font-size: 24px;
        border-bottom: 2px solid var(--music-accent);
        color: var(--music-accent);
      }
    }

    .ablumBox {
      display: flex;
      flex-wrap: wrap;
      gap: 20px;

      .ablumItem {
        width: 200px;
        height: 300px;

        img {
          width: 100%;
          display: block;
          border-radius: 25px;
        }

        div {
          font-size: 18px;
          font-weight: 500;
          color: #2c2c2c;
        }

        .timeBox {
          font-size: 16px;
          color: #ccc;
        }
      }
    }

    .menu {
      position: absolute;
      background-color: #f8f8f8;
      width: 150px;
      /*height: 106px;*/
      font-size: 12px;
      color: #444040;
      border-radius: 25px;
      -webkit-box-sizing: border-box;
      box-sizing: border-box;
      border-radius: 3px;
      border: 1px solid rgba(0, 0, 0, 0.15);
      box-shadow: 0 6px 12px rgba(0, 0, 0, 0.175);
      white-space: nowrap;
      z-index: 1000;

      div {
        text-align: center;
        line-height: 40px;
        font-size: 18px;
        border-bottom: 1px solid rgba(0, 0, 0, 0.15);
      }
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
</style>
