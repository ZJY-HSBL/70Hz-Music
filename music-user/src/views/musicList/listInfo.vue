<template>
  <div class="listInfoBox">
    <div class="sheetBox">
      <!-- 顶部歌单信息 -->
      <img :src="getUrl(listInfo.listImg)"/>
      <div class="leftBox">
        <div class="titleBox">
          <div class="showType">歌单</div>
          <div class="sheetname">{{listInfo.listTitle}}</div>
          <div class="userBtn" v-if="listInfo.listUserId != undefined">
            <img v-if="userInfos.userId == listInfo.listUserId" src="../../assets/image/edit.png"
                 @click="putListInfo()"/>
            <img v-else-if="userInfos.userId != listInfo.listUserId && isCollect == 0"
                 src="../../assets/image/collect0.png" @click="colList()"/>
            <img v-else src="../../assets/image/collect1.png" @click="cancelCol()"/>
          </div>
          <div class="delete" v-if="listInfo.listUserId != undefined">
            <img v-if="userInfos.userId == listInfo.listUserId" src="../../assets/image/delete.png" @click="delVisible = true"/>
          </div>
        </div>
        <div class="userInfo">
          <img @click="toUserInfo1(listInfo.listUserId)" class="userInfoImage"
               v-if="listInfo.listUserId != null && listInfo.listUserId != 0" :src="getUrl(listInfo.user.userPhoto)">
          <img class="userInfoImage" v-else-if="listInfo.listUserId == 0" src="../../assets/image/admin.png">
          <span class="userInfoName spanBox" v-if="listInfo.listUserId != undefined && listInfo.listUserId != 0">{{listInfo.user.userName}}</span>
          <span class="userInfoName spanBox" v-else-if="listInfo.listUserId == 0">管理员</span>
          <span class="spanBox">{{changeTiime(listInfo.createTime)}}&nbsp;创建&nbsp;</span>
          <el-tag type="success" v-for="(item,index) in (listInfo.listType || '').split(',')" :key="index">{{item}}
          </el-tag>
          <!--          <el-tag size="success" v-if="listInfo.listType == 2">经典</el-tag>
                    <el-tag size="success" v-else-if="listInfo.listType == 3">流行</el-tag>
                    <el-tag size="success" v-else-if="listInfo.listType == 4">民谣</el-tag>
                    <el-tag size="success" v-else-if="listInfo.listType == 5">摇滚</el-tag>
                    <el-tag size="success" v-else-if="listInfo.listType == 6">安静</el-tag>-->
        </div>
        <div class="userInfo">
          <span>歌曲:{{musicInfo.length}}</span>
          <span>播放量:{{listInfo.listPlayNum}}</span>
        </div>
        <div class="userInfo">
          <span>简介:{{listInfo.listDetails}}</span>
        </div>
      </div>
    </div>
    <div class="selectTop">
      <div v-for="(item, index) in listNav" :key="index" :class="{selectNav: item.navId === selectIndex}"
           @click="selectNavFun(item)">{{item.title}}
      </div>
    </div>
    <!-- 歌曲列表 -->
    <div v-if="selectIndex === 1">
      <el-table :data="musicInfo" stripe style="width: 100%" @cell-dblclick='celldblclick' @row-click='rowclick'>
        <el-table-column label="序号" width="80">
          <template #default="scope">
            <span v-if="scope.row.songId !== playingId">{{ scope.$index + 1 }}</span>
            <img v-else src="../../assets/image/paly01.png">
          </template>
        </el-table-column>
        <el-table-column label="收藏" width="120">
          <template #default="scope">
            <FavoriteButton :song-id="scope.row.songId" @removed="getMusicList" />
          </template>
        </el-table-column>
        <el-table-column label="歌名">
          <template #default="scope">
            <div>
              {{ scope.row.songName }}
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
              <template #reference><div class="name-wrapper"><img src="../../assets/image/more.png"/></div></template>
            </el-popover>
          </div>
        </el-table-column>
      </el-table>
    </div>
    <!-- 评论区 -->
    <CommentSection v-else-if="selectIndex === 2" :target-id="listId" :target-type="1" />
    <el-dialog title="删除歌单" v-model="delVisible" width="300px" center>
      <div align="center">删除不可恢复，是否确定删除？</div>
      <template #footer>
                <el-button type="warning" :icon="CircleClose" round size="small"
                           @click="delVisible = false">取消</el-button>
                <el-button type="primary" :icon="CircleCheck" round size="small" @click="deleteRow">确定</el-button>
            </template>
    </el-dialog>
  </div>
</template>

<script>
import { useMusicStore } from '@/store'
import { CircleCheck, CircleClose } from '@element-plus/icons-vue'
  import CommentSection from '@/components/CommentSection.vue'
  import FavoriteButton from '@/components/FavoriteButton.vue'
  import { mapState } from 'pinia'
  import endpoints from '@/api/endpoints'
  import { getUrl, http } from '@/api/client'
  export default {
  setup () { return { CircleCheck, CircleClose } },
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
        listId: '',
        timer: '',
        delVisible: false,
        musicInfo: [],
        myLikeList: [],
        listInfo: {},
        selectIndex: 1,
        isCollect: 0,
        listNav: [{
            title: '歌曲列表',
            navId: 1
          },
          {
            title: '评论',
            navId: 2
          }
        ],
        myMusiclist: [],
        currentMusicInfo: {},
        cascaderOptions: [{
          value: 'tianjiagedan',
          label: '添加到歌单',
          children: []
        }]
      }
    },
    created() {
      this.listId = this.$route.query.listId;
      this.getListDetails();
      this.getMusicList();
      if (this.userInfos.userId) {
        this.getMyMusicListInfo();
        this.isColfun();
      }
    },
    methods: {
      handleChange(value) {
      },
      getMyMusicListInfo() {
        http.get(endpoints.listByUserId + '?userId=' + this.userInfos.userId)
          .then(res => {
            if (res.data.code !== undefined && res.data.code === '200') {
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
        if (str !== undefined) {
          return str.substr(0, 10);
        }
      },
      getMusicList() {
        http.get(endpoints.songOfLists + '?listId=' + this.listId)
          .then(res => {
            if (res.data.code !== undefined && res.data.code === '200') {
              this.musicInfo = res.data.data;
              this.timer = new Date().getTime();
            }
          })
      },
      getListDetails() {
        http.get(endpoints.listById + '?listId=' + this.listId)
          .then(res => {
            if (res.data.code !== undefined && res.data.code === '200') {
              this.listInfo = res.data.data;
              this.timer = new Date().getTime();
            }
          })
      },
      isColfun() {
        http.get(endpoints.isCol + '?listId=' + this.listId + '&userId=' + this.userInfos.userId)
          .then(res => {
            if (res.data.code !== undefined && res.data.code === '200') {
              this.isCollect = res.data.data;
            }
          })
      },
      celldblclick(song) {
        const list = this.musicInfo
        useMusicStore().playFromList({ song, list })
      },
      selectNavFun(item) {
        this.selectIndex = item.navId;
      },
      putListInfo() {
        this.$router.push({
          path: '/putList',
          query: {
            listId: this.listId,
            listImg: this.listInfo.listImg
          }
        })
      },
      // 删除一个歌单
      async deleteRow() {
        try {
          const { data } = await http.delete(endpoints.delSongList + '/' + this.listId)
          if (data.code !== '200') throw new Error(data.msg || '删除失败')
          this.$message.success('已删除歌单')
          this.$router.push({ path: '/userInfo', query: { userId: this.userInfos.userId } })
        } catch (error) {
          this.$message.error(error.message)
        } finally {
          this.delVisible = false
        }
      },
      toUserInfo1(userId) {
        this.$router.push({
          path: '/userInfo',
          query: {
            userId: userId
          }
        })
        useMusicStore().userType = 2;
      },
      rowclick(row) {
        this.currentMusicInfo = row;
      },
      addSheetFun(data) {
        // 调添加到歌单的接口
        http.post(endpoints.addSongToList + '/' + this.currentMusicInfo.songId + '/' + data[1])
          .then(res => {
            if (res.data.code !== undefined && res.data.code === '200') {
              this.$message({
                message: '添加成功',
                type: 'success'
              });
            } else {
              this.$message({
                message: '添加失败',
                type: 'error'
              });
            }
          })
      },
      colList() {
        if (this.userInfos.userId) {
          http.post(endpoints.addCol + '?listId=' + this.listId + '&userId=' + this.userInfos.userId)
            .then(res => {
              if (res.data.code !== undefined && res.data.code === '200') {
                this.isCollect = 1;
              }
            })
        } else {
          this.$message({
            message: '请先登录',
            type: 'warning'
          });
        }
      },
      cancelCol() {
        if (this.userInfos.userId) {
          http.delete(endpoints.delCol + '/' + this.listId + '/' + this.userInfos.userId)
            .then(res => {
              if (res.data.code !== undefined && res.data.code === '200') {
                this.isCollect = 0;
              }
            })
        } else {
          this.$message({
            message: '请先登录',
            type: 'warning'
          });
        }
      },
      getUrl
    }
  }
</script>

<style lang="scss" scoped>
  .listInfoBox {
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
        border-radius: 15px;
        box-shadow: 2px 2px 5px #909090;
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
            font-size: 25px;
            font-weight: 500;
            margin-left: 20px;
          }

          .userBtn {
            width: 30px;
            height: 30px;
            margin-left: 10px;

            img {
              width: 30px;
              height: 30px;
              margin-left: 20px;
              cursor: pointer;
            }
          }

          .delete {
            width: 30px;
            height: 30px;
            margin-left: 15px;

            img {
              width: 30px;
              height: 30px;
              margin-left: 20px;
              cursor: pointer;
            }
          }
        }

        .userInfo {
          display: flex;
          margin-top: 10px;

          .userInfoImage {
            width: 40px;
            height: 40px;
            border-radius: 50%;
            margin-right: 20px;
          }

          .spanBox {
            font-size: 14px;
            margin-right: 20px;
            line-height: 40px;
          }

          span {
            font-size: 14px;
            margin-right: 20px;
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
