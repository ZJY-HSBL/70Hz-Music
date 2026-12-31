<template>
  <div class="home">
    <div v-if="backImageList.length" class="swiperImage">
      <el-carousel :interval="2000" type="card" autoplay>
        <el-carousel-item v-for="(item,index) in backImageList" :key="index">
          <img class="swiperimg" :src="getUrl(item.slideImg)" @click="getAlbumfun(item)">
        </el-carousel-item>
      </el-carousel>
    </div>
    <!-- 歌单 -->
    <div class="listBox">
      <div class="recomBtn" @click="toList()">
        推荐歌单>
      </div>
      <div class="musicListBox">
        <div class="meunBox" v-for="(item,index) in  meunList" :key='index'>
          <div class="meunImage" @click="musicInfoFun(item)">
            <img :src="getUrl(item.listImg)">
            <div class="footer_show">
              <div class="imageAext">
                <img src="../assets/image/erji.png">
                <span class="numberText">{{item.listPlayNum}}</span>
              </div>
              <img src="../assets/image/musicPlay.png">
            </div>
          </div>
          <div class="listname">{{item.listTitle}}</div>
        </div>
      </div>
    </div>
    <div class="listBox">
      <!-- 歌手 -->
      <div class="recomBtn" @click="toSinger()">
        推荐歌手>
      </div>
      <div class="musicListBox">
        <div class="meunBox" v-for="(item,index) in  singerList" :key='index'>
          <div class="meunImage" @click="singerInfoFun(item)">
            <img :src="getUrl(item.singerPhoto)">
            <div class="footer_show">
              <img src="../assets/image/musicPlay.png">
            </div>
          </div>
          <div class="listname">{{item.singerName}}</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { useMusicStore } from '@/store'
  import { mapState } from 'pinia'
  import endpoints from '@/api/endpoints'
  import { getUrl, http } from '@/api/client'
  export default {
    name: 'Home',
    components: {},
    computed: {
      ...mapState(useMusicStore, {
        musicList: state => state.musicList,
        userInfos: state => state.userInfo
      })
    },
    data() {
      return {
        backImageList: [],
        pageSize: 12,
        pageNum: 1,
        totalSize: 0,
        meunList: [],
        singerList: [],
        timer: ''
      }
    },
    created() {
      this.getSwiperList();
      this.getSingerList();
      if (this.userInfos.userId) {
        this.getRecommendLists();
      } else {
        this.getQueryLists();
      }
    },
    methods: {
      getQueryLists() {
        http.get(endpoints.topLists)
          .then(res => {
            if (res.data.code === '200') {
              this.meunList = res.data.data;
            }
          })
      },
      getRecommendLists() {
        http.get(endpoints.recommendLists + '?userStyle=' + this.userInfos.userStyle)
          .then(res => {
            if (res.data.code === '200') {
              this.meunList = res.data.data;
            }
          })
      },
      getSwiperList() {
        http.get(endpoints.allSliders)
          .then(res => {
            if (res.data.code === '200') {
              this.backImageList = res.data.data;
            }
          })
      },
      getSingerList() {
        http.get(endpoints.topSinger)
          .then(res => {
            if (res.data.code === '200') {
              this.singerList = res.data.data;
            }
          })
      },
      musicInfoFun(item) {
        // 获取歌单下面的歌曲
        this.$router.push({
          path: '/listInfo',
          query: {
            listId: item.listId
          }
        })
      },
      singerInfoFun(item) {
        // 获取歌手下面的歌曲
        this.$router.push({
          path: '/singerInfo',
          query: {
            singerId: item.singerId,
            singerDetails: item.singerDetails,
            singerPhoto: item.singerPhoto,
            singerName: item.singerName
          }
        })
      },
      getAlbumfun(item) {
        this.$router.push({
          path: '/albumInfo',
          query: {
            albumId: item.slideAlbumId
          }
        })
      },
      getUrl,
      toList() {
        this.$router.push({
          path: '/musicList'
        })
      },
      toSinger() {
        this.$router.push({
          path: '/singerList'
        })
      }
    }
  }
</script>
<style lang="scss">
  .home {
    .swiperImage {
      z-index: 60;
      .swiperimg {
        width: 90%;
        margin: 30px 30px;
        cursor: pointer;
      }
    }

    .listBox {
      border: 1px solid #FEFEFE;
      background-color: #FEFEFE;
      margin-bottom: 50px;

      .recomBtn {
        width: 120px;
        font-size: 25px;
        font-weight: 700;
        margin: 20px 150px;
        cursor: pointer;
      }

      .musicListBox {
        display: flex;
        flex-wrap: wrap;
        gap: 50px;
        margin: 20px 215px;

        .meunBox {
          margin-right: 20px;
          width: 180px;
          height: 220px;
          border-radius: 25px;
          cursor: pointer;
          box-shadow: 10px 10px 5px #909090;

          .meunImage {
            width: 180px;
            height: 180px;
            position: relative;
            text-align: center;

            img {
              width: 180px;
              height: 180px;
              border-radius: 25px;
            }
          }

          span {
            font-size: 18px;
            color: #000;
            text-align: center;
            line-height: 30px;
          }

          .listname {
            widows: 180px;
            font-family: 微软雅黑;
            font-size: 18px;
            color: #0d1010;
            line-height: 50px;
            text-align: center;
          }

          .footer_show {
            width: 180px;
            height: 27px;
            position: absolute;
            bottom: 0px;
            background-color: #000;
            opacity: 0.8;
            display: flex;
            align-items: center;
            justify-content: space-between;

            img {
              width: 16px;
              height: 17px;
              margin-right: 10px;
            }

            .imageAext {
              display: flex;
              align-items: center;
              justify-content: space-between;

              img {
                width: 16px;
                height: 17px;
                margin-left: 10px;
              }

              .numberText {
                color: #fff;
              }
            }
          }
        }
      }
    }
  }

  .el-carousel__item h3 {
    color: #475669;
    font-size: 14px;
    opacity: 0.75;
    line-height: 200px;
    margin: 0;
  }

  .el-carousel,
  .el-carousel--horizontal,
  .el-carousel--card {
    z-index: 60;
  }
</style>
