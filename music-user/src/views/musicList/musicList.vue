<template>
  <div class="songListBox">
    <!-- 搜索框 -->
    <div>
      <el-tabs v-model="activeName" @tab-change="handleClick1">
        <el-tab-pane label="全部" name="1" />
        <el-tab-pane v-for="item in allStyleTable" :key="item.styleId" :label="item.styleName" :name="item.styleName"/>
      </el-tabs>
    </div>
    <div class="songList">
      <div class="emptyImage" v-if="listsList.length=== 0">
        <el-empty :image-size="250"></el-empty>
      </div>
      <div v-else class="listItem" v-for='(item, index) in listsList' :key="index" @click="getListInfo(item)">
        <div class="image">
          <img :src="getUrl(item.listImg)">
        </div>
        <div class="listname">{{item.listTitle}}</div>
      </div>
    </div>
    <div class="pageBox" v-if="listsList.length != 0">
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
        listsList: [],
        allStyleTable: [],
        pageNum: 1,
        pageSize: 10,
        totalSize: 0,
        activeName: '1'
      }
    },
    created() {
      this.getAllLists();
      this.getAllStyle();
    },
    methods: {
      handleClick1(tab, event) {
        if (this.activeName === '1') {
          this.getAllLists();
        } else {
          this.getListsByType();
        }
      },
      handleCurrentChange(num) {
        this.pageNum = num;
        if (this.activeName === '1') {
          this.getAllLists();
        } else {
          this.getListsByType();
        }
      },
      // 查询所有风格
      getAllStyle() {
        this.allStyleTable = [];
        http.get(endpoints.allStyle)
          .then(res => {
            if (res.data.code !== undefined && res.data.code === '1') {
              this.allStyleTable = res.data.data;
            }
          })
      },
      getAllLists() {
        http.get(endpoints.allLists + '?pageNum=' + this.pageNum + '&pageSize=' + this.pageSize)
          .then(res => {
            if (res.data.code !== undefined && res.data.code === '200') {
              this.listsList = res.data.data.list;
              this.totalSize = res.data.data.totalSize;
            }
          })
      },
      getListsByType() {
        http.get(endpoints.listByType + '?pageNum=' + this.pageNum + '&pageSize=' + this.pageSize +
            '&listType=' + this.activeName)
          .then(res => {
            if (res.data.code !== undefined && res.data.code === '200') {
              this.listsList = res.data.data.list;
              this.totalSize = res.data.data.totalSize;
            }
          })
      },
      getListInfo(item) {
        this.$router.push({
          path: '/listInfo',
          query: {
            listId: item.listId
          }
        })
      },
      getUrl
    }
  }
</script>
<style lang='scss' scoped>
  .songListBox {
    margin: 0 160px;
    background-color: #FFFFFF;
    height: 600px;
    padding: 5px 70px;
    position: relative;
    border-radius: 25px;

    .songList {
      display: flex;
      flex-wrap: wrap;
      gap: 35px;

      .listItem {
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

        .listname {
          widows: 180px;
          font-family: 微软雅黑;
          font-size: 18px;
          color: #0d1010;
          line-height: 50px;
          text-align: center;
        }
      }

      .emptyImage {
        margin: 50px auto;
      }
    }

    .pageBox {
      position: absolute;
      text-align: center;
      bottom: 10px;
      left: 38%;
    }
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
