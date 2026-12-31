<template>
  <div>
    <!-- 歌单 -->
    <div class="rankBox">
      <div class="rankBtn">
        声入人心榜>
      </div>
      <div class="rankListBox">
        <div class="rankMeunBox" v-for="(item,index) in  rankTopList" :key='index'>
          <div class="rankMeunImage" @click="musicInfoFun(item)">
            <img :src="getUrl(item.listImg)">
            <div class="footer_show">
              <div class="imageAext">
                <img src="@/assets/image/erji.png">
                <span class="numberText">{{item.listPlayNum}}</span>
              </div>
              <img src="@/assets/image/musicPlay.png">
            </div>
          </div>
          <span>{{item.listTitle}}</span>
        </div>
      </div>
      <br/>
    </div>
    <br/>
    <div class="rankBox">
      <div class="rankBtn">
        年度热歌榜>
      </div>
      <div class="rankListBox">
        <div class="rankMeunBox" v-for="(item,index) in  rankYearList" :key='index'>
          <div class="rankMeunImage" @click="musicInfoFun(item)">
            <img :src="getUrl(item.listImg)">
            <div class="footer_show">
              <div class="imageAext">
                <img src="@/assets/image/erji.png">
                <span class="numberText">{{item.listPlayNum}}</span>
              </div>
              <img src="@/assets/image/musicPlay.png">
            </div>
          </div>
          <span>{{item.listTitle}}</span>
        </div>
      </div>
      <br/>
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
        musicList: state => state.musicList
      })
    },
    data() {
      return {
        backImageList: [],
        pageSize: 12,
        pageNum: 1,
        totalSize: 0,
        rankTopList: [],
        rankYearList: [],
        timer: ''
      }
    },
    created() {
      this.getRankLists();
    },
    methods: {
      getRankLists() {
        http.get(endpoints.rankTopLists)
          .then(res => {
            if (res.data.code === '200') {
              this.rankTopList = res.data.data;
            }
          })
        http.get(endpoints.rankYearLists)
          .then(res => {
            if (res.data.code === '200') {
              this.rankYearList = res.data.data;
            }
          })
      },
/*      getSingerList() {
        http.get(endpoints.topSinger)
          .then(res => {
            if (res.data.code === '200') {
              this.singerList = res.data.data;
            }
          })
      }, */
      musicInfoFun(item) {
        // 获取歌单下面的歌曲
        this.$router.push({
          path: '/listInfo',
          query: {
            listId: item.listId
          }
        })
      },
      getUrl
/*      singerInfoFun(item) {
        // 获取歌单下面的歌曲
        this.$router.push({
          path: '/singerInfo',
          query: {
            singerId: item.singerId,
            singerDetails: item.singerDetails,
            singerPhoto: item.singerPhoto,
            singerName: item.singerName
          }
        })
      }, */
/*      toList() {
        this.$router.push({
          path: '/musicList'
        })
      }, */
/*      toSinger() {
        this.$router.push({
          path: '/singerList'
        })
      } */
    }
  }
</script>
<style lang="scss" >

    .rankBox {
      margin: 0 160px;
      background-color: #FFFFFF;
      height: auto;
      padding: 5px 70px;
      position: relative;
      border-radius: 25px;

      .rankBtn {
        width: 150px;
        font-size: 25px;
        font-weight: 700;
        padding-top: 20px;
        padding-bottom: 20px;
        cursor: pointer;
      }

      .rankListBox {
        display: flex;
        flex-wrap: wrap;
        gap: 35px;

        .rankMeunBox {
          width: 180px;
          height: 220px;
          cursor: pointer;
          border-radius: 25px;
          box-shadow: 10px 10px 5px #909090;

          .rankMeunImage {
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
