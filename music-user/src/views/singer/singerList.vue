<template>
  <div class="songSingerBox">
    <!-- 搜索框 -->
    <div class="ListTop">
      <el-tabs v-model="activeName" @tab-change="handleClick">
        <el-tab-pane label="全部歌手" name="1" />
<!--        动态拉取歌手类型tab页-->
        <el-tab-pane v-for="item in allTypeTable" :key="item.typeId" :label="item.typeName" :name="item.typeName"/>
      </el-tabs>
    </div>
    <div class="songSingerList">
      <div class="emptyImage" v-if="singerList.length== 0">
        <el-empty :image-size="200"></el-empty>
      </div>
      <div class="sigerItem" v-for='item in singerList' :key="item.singerId" @click="getSingerInfo(item)">
        <div class="image">
          <img :src="getUrl(item.singerPhoto)">
        </div>
        <div class="sigername">{{item.singerName}}</div>
      </div>
    </div>
    <div class="pageBox">
      <el-pagination :page-size="pageSize" background :pager-count="7" :current-page='pageNum' layout="total,prev, pager, next"
        @current-change="handleCurrentChange" :total="totalSize">
      </el-pagination>
    </div>
  </div>
</template>
<script>
  import endpoints from '@/api/endpoints'
  import { getUrl, http } from '@/api/client'
  export default {
    data() {
      return {
        singerList: [],
        pageNum: 1,
        pageSize: 10,
        totalSize: 0,
        activeName: '1',
        allTypeTable: []
      }
    },
    created() {
      this.getAllSinger();
      this.getAllType();
    },
    methods: {
      // 标签页点击处理
      handleClick(tab, event) {
        if (this.activeName === '1') {
          this.getAllSinger();
        } else {
          this.getSingerByType();
        }
      },
      // 查询所有类型
      getAllType() {
        this.allTypeTable = [];
        http.get(endpoints.allType)
          .then(res => {
            if (res.data.code !== undefined && res.data.code === '1') {
/*              for (let i in res.data) {
                this.allTypeTable.push(res.data[i]);
              } */
              this.allTypeTable = res.data.data;
            }
        })
      },
      getUrl,
      handleCurrentChange(num) {
        this.pageNum = num;
        if (this.activeName === '1') {
          this.getAllSinger();
        } else {
          this.getSingerByType();
        }
      },
      getAllSinger() {
        // allSinger
        http.get(endpoints.allSinger + '?pageNum=' + this.pageNum + '&pageSize=' + this.pageSize)
          .then(res => {
            if (res.data.code !== undefined && res.data.code === '200') {
              this.singerList = res.data.data.list;
              this.totalSize = res.data.data.totalSize;
            }
          })
      },
      getSingerByType() {
        // allSinger
        http.get(endpoints.singerByType + '?pageNum=' + this.pageNum + '&pageSize=' + this.pageSize +
            '&singerType=' + this.activeName)
          .then(res => {
            if (res.data.code !== undefined && res.data.code === '200') {
              this.singerList = res.data.data.list;
              this.totalSize = res.data.data.totalSize;
            }
          })
      },
      getSingerInfo(item) {
        this.$router.push({
          path: '/singerInfo',
          query: {
            singerId: item.singerId,
            singerDetails: item.singerDetails,
            singerPhoto: item.singerPhoto,
            singerName: item.singerName
          }
        })
      }
    }
  }
</script>
<style lang='scss' scoped>
  .songSingerBox {
    margin: 0 160px;
    background-color: #FFFFFF;
    height: 600px;
    padding: 5px 70px;
    position: relative;
    border-radius: 25px;

    .songSingerList {
      display: flex;
      flex-wrap: wrap;
      gap: 35px;

      .sigerItem {
        width: 180px;
        border-radius: 25px;
        box-shadow: 10px 10px 5px #909090;
        cursor: pointer;

        .image {
          width: 180px;
          height: 180px;

          img {
            width: 100%;
            height: 100%;
            border-radius: 25px;
          }
        }

        .sigername {
          widows: 180px;
          line-height: 50px;
          text-align: center;
        }
      }
    }

    .pageBox {
      position: absolute;
      text-align: center;
      bottom: 10px;
      left: 38%;
    }
  }

  .emptyImage {
    margin: 50px auto;
  }

  .ListTop {
    font-size: 20px;
    font-weight: 600;
  }

  .queryInput {
    margin-left: 80px;
  }

  :deep(.el-tabs__item) {
    font-size: 18px !important;
    font-weight: 600;
    width: 120px;
    text-align: center;
  }

  :deep(.el-tabs__nav-wrap::after) {
    width: 0% !important;
  }
</style>
