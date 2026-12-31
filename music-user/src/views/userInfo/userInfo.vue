<template>
  <div class="userInfoBox">
    <div class="userBox">
      <div class="imgaBox">
        <img :src="getUrl(userInfo.userPhoto)">
      </div>
      <div class="useInfo">
        <div class="genderBox">
          <div class="userName">{{userInfo.userName}}</div>
          <div>
            <img v-if="userInfo.userGender === 1" src="../../assets/image/sex1.png" />
            <img v-else src="../../assets/image/sex2.png" />
          </div>
          <div class="userBtn">
            <el-button v-if="userInfo.userId == myInfo.userId" round @click="ModeldialogVisible = true">情景模式选择</el-button>
            <el-button v-if="userInfo.userId == myInfo.userId" round @click="putUserInfo()">编辑个人信息</el-button>
            <el-button v-else-if="this.isFocus == 1 && this.isFans == 1" round @click="cancelFocus()">相互关注</el-button>
            <el-button v-else-if="this.isFocus == 1 && this.isFans == 0" round @click="cancelFocus()">已关注</el-button>
            <el-button v-else round @click="addFocus()">关注</el-button>
          </div>
          <div class="addSheetBox" v-if="userInfo.userId == myInfo.userId">
            <el-tooltip class="item" effect="dark" content="自定义情景模式" placement="top-start">
              <img @click="centerDialogVisible = true" src="../../assets/image/add.png" />
            </el-tooltip>
          </div>
        </div>
        <div class="userFans">
          <div @click="getMyFans(1)">关注({{this.focusCount}})</div>
          <div>|</div>
          <div @click="getMyFans(2)">粉丝({{this.fansCount}})</div>
        </div>
        <div class=" userArea">
          <div>所在区域：{{userInfo.userArea}}</div>
          <div>个人介绍：{{userInfo.userDetails}}</div>
        </div>
      </div>
    </div>
    <div class="listInfo">
      <div class="listAddInfoBox">
        <el-collapse v-model="activeName1">
          <el-collapse-item title="我的歌单" name="1">
            <div class="musicListBox">
              <div class="meunBox" v-for="(item,index) in  listInfo" :key='index'>
                <div class="meunImage" @click="musicInfoFun(item)">
                  <img :src="getUrl(item.listImg)">
                  <div class="footer_show">
                    <div class="imageAext">
                      <img src="../../assets/image/erji.png">
                      <span class="numberText">{{item.listPlayNum}}</span>
                    </div>
                    <img src="../../assets/image/musicPlay.png">
                  </div>
                </div>
                <span>{{item.listTitle}}</span>
              </div>
            </div>
          </el-collapse-item>
        </el-collapse>
      </div>
      <div class="addSheetBox" v-if="userInfo.userId == myInfo.userId">
        <el-tooltip class="item" effect="dark" content="添加歌单" placement="top-start">
          <div><img @click="dialogVisible = true" src="../../assets/image/add.png" /></div>
        </el-tooltip>
      </div>
    </div>
    <div class="listInfo">
      <div class="listAddInfoBox">
        <el-collapse v-model="activeName2">
          <el-collapse-item title="收藏歌单" name="1">
            <div class="musicListBox">
              <div class="meunBox" v-for="(item,index) in  colListInfo" :key='index'>
                <div class="meunImage" @click="musicInfoFun(item)">
                  <img :src="getUrl(item.listImg)">
                  <div class="footer_show">
                    <div class="imageAext">
                      <img src="../../assets/image/erji.png">
                      <span class="numberText">{{item.listPlayNum}}</span>
                    </div>
                    <img src="../../assets/image/musicPlay.png">
                  </div>
                </div>
                <span>{{item.listTitle}}</span>
              </div>
            </div>
          </el-collapse-item>
        </el-collapse>
      </div>
    </div>
    <!--情景模式-->
      <el-dialog title="模式选择" v-model="ModeldialogVisible" width="500px" center>
        <el-form :model="modelForm" ref="registerForm" label-width="100px" center>
          <el-form-item prop="model" label="模式：" size="small" >
              <el-select v-model="modelSelect"  :filterable="true" :reserve-keyword ="true" placeholder="请选择情景模式">
                <el-option
                  v-for="item in allModelTable"
                  :key="item.modelId"
                  :label="item.modelName"
                  :value="item.modelName">
                </el-option>
              </el-select>
          </el-form-item>
        </el-form>
        <template #footer>
                <el-button type="warning" :icon="CircleClose" round size="small" @click="dialogVisible = false">取消</el-button>
                <el-button type="primary" :icon="CircleCheck" round size="small" @click="editModel()">确定</el-button>
            </template>
      </el-dialog>

    <el-dialog title="自定义模式" v-model="centerDialogVisible" width="500px" center>
      <el-form :model="registerForm1" ref="registerForm" label-width="100px" :rules="rules">
        <el-form-item prop="modelName" label="模式名：" size="small">
          <el-input v-model="registerForm1.modelName" placeholder="请输入模式名"></el-input>
        </el-form-item>
        <el-form-item prop="modelValid" label="是否启用：" size="small">
          <el-switch
            v-model="registerForm1.modelValid"
            :active-value="1"
            :inactive-value="0"
            style="--el-switch-on-color: #1bb3a8; --el-switch-off-color: #b9b9b9"/>
        </el-form-item>
      </el-form>
      <template #footer>
                <el-button type="warning" :icon="CircleClose" round size="small" @click="centerDialogVisible = false">取消</el-button>
                <el-button type="primary" :icon="CircleCheck" round size="small" @click="addModel">确定</el-button>
            </template>
    </el-dialog>
    <!--新增歌单-->
    <div class="listAddBox">
      <el-dialog title="新增歌单" v-model="dialogVisible" width="500px" center>
        <el-form :model="registerForm" ref="registerForm" label-width="80px">
          <el-form-item prop="title" label="标题：" size="small">
            <el-input v-model="registerForm.title" placeholder="请输入标题"></el-input>
          </el-form-item>
          <el-form-item prop="introduction" label="简介：" size="small">
            <el-input v-model="registerForm.introduction" placeholder="请输入简介" type="textarea"></el-input>
          </el-form-item>
          <el-form-item prop="style" label="风格：" size="small">
            <el-tooltip class="item" effect="dark" content="不选风格则默认为私藏歌单" placement="top">
            <!-- <el-input v-model="registerForm.style" placeholder="风格"></el-input> -->
            <el-checkbox-group v-model="checkedStyles"  @change="handleCheckedCitiesChange1"
                               :min="0"
                               :max="3">
              <el-checkbox v-for="item in allStyleTable" :value="item.styleName" :key="item.styleId">{{item.styleName}}&nbsp;&nbsp;&nbsp;</el-checkbox>
            </el-checkbox-group>
            </el-tooltip>
          </el-form-item>
          <el-form-item label="封面:">
            <div class="image" ><img :src="getUrl(headerImage)"></div>
            <el-upload :with-credentials="true" class="upload-demo" :action="action" :on-success="uploadSuccess">
              <el-button type="success" :icon="Upload" round size="small">上传图片</el-button>
            </el-upload>
          </el-form-item>
        </el-form>
        <template #footer>
                <el-button type="warning" :icon="CircleClose" round size="small" @click="dialogVisible = false">取消</el-button>
                <el-button type="primary" :icon="CircleCheck" round size="small" @click="addList()">确定</el-button>
            </template>
      </el-dialog>
    </div>
  </div>
</template>

<script>
import { useMusicStore } from '@/store'
import { CircleCheck, CircleClose, Upload } from '@element-plus/icons-vue'
  import endpoints from '@/api/endpoints'
  import { getUrl, http } from '@/api/client'
  import { mapState } from 'pinia'

  export default {
  setup () { return { CircleCheck, CircleClose, Upload } },
    data() {
      return {
        activeName1: ['1'],
        activeName2: ['1'],
        activeName3: ['1'],
        checkedStyles: [],
        action: endpoints.upload,
        modelSelect: [],
        allModelTable: [],
        allStyleTable: [],
        headerImage: '',
        size: '',
        userInfo: {},
        model: {},
        myInfo: {},
        listInfo: {},
        colListInfo: {},
        userId: '',
        ModeldialogVisible: false,
        dialogVisible: false,
        centerDialogVisible: false,
        listTitle: '',
        fansCount: 0,
        focusCount: 0,
        isFocus: 0,
        isFans: 0,
        rules: {
          modelName: [
            { required: true, message: '请输入模式名', trigger: 'blur' }
          ],
          modelValid: [
            { required: true, message: '请选择有效性', trigger: 'blur' }
          ]
        },
        registerForm1: { // 添加框
          modelName: '',
          modelValid: 0
        },
        registerForm: { // 添加框
          title: '',
          introduction: '',
          style: ''
        },
        modelForm: {
          model: ''
        }
      }
    },
    computed: {
      ...mapState(useMusicStore, {
        userInfos: state => state.userInfo,
        userType: state => state.userType
      })
    },
    watch: {
      userType: {
        handler(newName) {
          if (newName == 1) {
            this.userId = this.userInfos.userId;
            this.getUserInfo();
            this.getMyListInfo();
            this.getMyColListInfo();
            this.getFansCount();
            this.myInfo = this.userInfos;
          }
        },
        immediate: true
      }
    },
    created() {
      this.userId = this.$route.query.userId;
      this.getUserInfo();
      this.getMyListInfo();
      this.getMyColListInfo();
      this.getFansCount();
      this.getAllStyle();
      this.getAllModel();
      this.headerImage = this.$route.query.listImg;
      if (this.userInfos.userId) {
        this.isMyFans();
      }
      this.myInfo = this.userInfos;
    },
    methods: {
      // 查询所有风格
      getAllStyle() {
        this.allStyleTable = [];
        http.get(endpoints.allStyle)
          .then(res => {
            if (res.data.code !== undefined && res.data.code === '1') {
/*              for (let i in res.data) {
                this.allStyleTable.push(res.data[i]);
              } */
                this.allStyleTable = res.data.data;
            }
          })
      },
      // 查询所有模式
      getAllModel() {
        this.allModelTable = [];
        http.get(endpoints.allModel)
          .then(res => {
            if (res.data.code !== undefined && res.data.code === '1') {
              this.allModelTable = res.data.data;
            }
          })
      },
      getUserInfo() {
        http.get(endpoints.userById + '?userId=' + this.userId)
          .then(res => {
            if (res.data.code !== undefined && res.data.code === '200') {
              if (res.data.data != null) {
                this.userInfo = res.data.data;
                  if (this.userInfo.userId === this.userInfos.userId) {
                    useMusicStore().userInfo = this.userInfo
                  }
              }
            }
          })
      },
      getMyListInfo() {
        http.get(endpoints.listByUserId + '?userId=' + this.userId)
          .then(res => {
            if (res.data.code !== undefined && res.data.code === '200') {
              if (res.data.data != null) {
                this.listInfo = res.data.data;
              }
            }
          })
      },
      getMyColListInfo() {
        http.get(endpoints.colListByUserId + '?userId=' + this.userId)
          .then(res => {
            if (res.data.code !== undefined && res.data.code === '200') {
              if (res.data.data != null) {
                this.colListInfo = res.data.data;
              }
            }
          })
      },
      getUrl,
      musicInfoFun(item) {
        this.$router.push({
          path: '/listInfo',
          query: {
            listId: item.listId
          }
        })
      },
      putUserInfo() {
        this.$router.push({
          path: '/putUser',
          query: {
            userId: this.userInfo.userId
          }
        })
      },
      editModel() {
        http.post(endpoints.editModel, {
          model: this.modelSelect
        })
          .then(res => {
            if (res.data.code !== undefined && res.data.code === '1') {
              this.ModeldialogVisible = false;
              this.$message({
                message: '设置成功',
                type: 'success'
              });
              this.getUserInfo();
            } else {
              this.$message({
                message: '设置失败',
                type: 'error'
              });
            }
          })
          .catch(err => {
            this.$message.error(err.message || '操作失败');
          });
      },
      addModel() {
        http.post(endpoints.addModel, {
          modelName: this.registerForm1.modelName,
          isShow: this.registerForm1.modelValid
        })
          .then(res => {
            if (res.data.code !== undefined && res.data.code === '1') {
              this.centerDialogVisible = false;
              this.$message({
                message: '设置成功',
                type: 'success'
              });
              this.getAllModel();
            } else {
              this.$message({
                message: '设置失败',
                type: 'error'
              });
            }
            })
            .catch(err => {
              this.$message.error(err.message || '操作失败');
              });
      },
      addList() {
        http.post(endpoints.addLists, {
            listTitle: this.registerForm.title,
            listDetails: this.registerForm.introduction,
            listImg: this.headerImage,
            listUserId: this.userId,
            listType: this.checkedStyles.join(',')
          })
          .then(res => {
            if (res.data.code !== undefined && res.data.code === '200') {
              this.dialogVisible = false;
              this.$message({
                message: '设置成功',
                type: 'success'
              });
              this.getMyListInfo();
            } else {
              this.$message({
                message: '设置失败',
                type: 'error'
              });
            }
            })
            .catch(err => {
              this.$message.error(err.message || '操作失败');
            });
      },
      uploadSuccess(res, file) {
        this.headerImage = res.data;
      },
      getMyFans(type) {
        this.$router.push({
          path: '/fans',
          query: {
            type: type,
            userId: this.userInfo.userId,
            userName: this.userInfo.userName
          }
        })
      },
      getFansCount() {
        http.get(endpoints.focusCount + '?userId=' + this.userId)
          .then(res => {
            if (res.data.code !== undefined && res.data.code === '200') {
              this.focusCount = res.data.data;
            }
          })
        http.get(endpoints.fansCount + '?userId=' + this.userId)
          .then(res => {
            if (res.data.code !== undefined && res.data.code === '200') {
              this.fansCount = res.data.data;
            }
          })
      },
      isMyFans() {
        http.get(endpoints.userIsFocus + '?userId=' + this.userId + '&myId=' + this.userInfos.userId)
          .then(res => {
            if (res.data.code !== undefined && res.data.code === '200') {
              this.isFocus = res.data.data;
            }
          })
        http.get(endpoints.userIsFans + '?userId=' + this.userId + '&myId=' + this.userInfos.userId)
          .then(res => {
            if (res.data.code !== undefined && res.data.code === '200') {
              this.isFans = res.data.data;
            }
          })
      },
      cancelFocus() {
        if (this.userInfos.userId) {
          http.delete(endpoints.delFocus + '?userId=' + this.userId + '&myId=' + this.userInfos
              .userId +
              '&type=1')
            .then(res => {
              if (res.data.code !== undefined && res.data.code === '200') {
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
          http.post(endpoints.addFocus + '?userId=' + this.userId + '&myId=' + this.userInfos.userId +
              '&type=1')
            .then(res => {
              if (res.data.code !== undefined && res.data.code === '200') {
                this.isFocus = 1;
              }
            })
        } else {
          this.$message({
            message: '请先登录',
            type: 'warning'
          });
        }
      },
      handleCheckedCitiesChange1(value) {
        this.registerForm.style = value
      }
    }
  }
</script>

<style lang="scss" scoped>
  .listAddBox{
    width: 500px;
    height: auto;
    border-radius: 25px;
    background-color: white;
    gap: 20px;

    img {
      width: 100px;
      height: 100px;
    }
  }
  .modelAddBox{
    width: 200px;
    height: auto;
    border-radius: 25px;
    background-color: white;
    gap: 20px;
  }
  .userInfoBox {
    margin: 0 160px;
    padding: 20px 70px;
    border-radius: 25px;
    background-color: #FFFFFF;

    .userBox {
      display: flex;
      width: 100%;
      height: 250px;

      .imgaBox {
        width: 200px;
        height: 200px;
        box-shadow: 10px 10px 5px #909090;
        border-radius: 25px;

        img {
          width: 200px;
          height: 200px;
          border-radius: 25px;
        }
      }

      .useInfo {
        margin-left: 50px;
        width: 600px;

        .genderBox {
          display: flex;
          margin-top: 20px;
          margin-bottom: 20px;
          font-size: 25px;
          font-weight: 700;

          img {
            margin-left: 10px;
            width: 25px;
            height: 25px;
          }

          .userBtn {
            margin-left: auto;
          }
        }

        .userFans {
          display: flex;
          cursor: pointer;

          div {
            margin-right: 20px;
          }
        }

        .userArea {
          div {
            margin-top: 20px;
          }
        }
      }

    }

    .listInfo {
      display: flex;
      border-radius: 25px;

      .listAddInfoBox {
        width: 90%;

        .musicListBox {
          display: flex;
          flex-wrap: wrap;
          gap: 50px;

          .meunBox {
            width: 180px;
            height: 234px;
            cursor: pointer;

            .meunImage {
              width: 180px;
              height: 180px;
              position: relative;

              img {
                width: 180px;
                height: 180px;
              }
            }

            span {
              font-size: 14px;
              color: #000;
              text-align: left;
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

      .addSheetBox {
        width: 10%;
        margin-left: 20px;

        img {
          cursor: pointer;
          width: 30px;
          height: 30px;
        }
      }
    }
  }
</style>
