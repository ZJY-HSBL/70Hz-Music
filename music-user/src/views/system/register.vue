<template>
  <div>
    <div>
      <el-steps :active="active" finish-status="success">
        <el-step title="输入信息"></el-step>
        <el-step title="填写手机号"></el-step>
        <el-step title="完成"></el-step>
      </el-steps>

    </div>
    <div class="registerBox">
      <div class="typeBox" v-if="active == 1">
        <div class="textHeader">个人信息</div>
        <div class="userinfoBox">
          <div class="rowitem">
            <div class="textName">用户名:</div>
            <el-input v-model="account" placeholder="请输入用户名"></el-input>
          </div>
          <div class="rowitem">
            <div class="textName">兴趣口味:</div>
            <el-select v-model="songStyle" multiple :multiple-limit=3 :filterable="true" :reserve-keyword ="true" placeholder="请选择至多3项">
              <el-option
                v-for="item in allStyleTable"
                :key="item.styleId"
                :label="item.styleName"
                :value="item.styleName">
              </el-option>
            </el-select>
          </div>
          <div class="rowitem">
            <div class="textName">密码:</div>
            <el-input v-model="password" placeholder="请输入密码" show-password></el-input>
          </div>
          <div class="rowitem">
            <div class="textName">确认密码:</div>
            <el-input v-model="confirmPass" placeholder="请再次确认密码" show-password></el-input>
          </div>
        </div>
        <div class="btnBox" @click="registerfun()">下一步</div>
      </div>
      <div class="typeBox" v-else-if="active == 2">
        <div class="userinfoBox">
          <div class="textHeader">填写手机号</div>
          <div class="phoneitem">
            <div class="textName">手机号码:</div>
            <el-input v-model="userPhone" placeholder="请输入手机号"></el-input>
          </div>
          <div class="phoneitem">
            <div class="textName">验证码:</div>

            <el-input v-model="validCode" style="width: 150px;" placeholder="请输入验证码"></el-input>

            <div class="validCode" @click="refreshCode">
              <s-identify :identifyCode="identifyCode"></s-identify>
            </div>
          </div>
          <div class="phoneitem">
            <div class="btnBox" @click="finish()">完成</div>
          </div>
        </div>
      </div>
      <div class="typeBox" v-else>
        <el-result icon="success" title="注册成功" subTitle="请根据提示进行操作">
          <template #extra>
            <el-button type="primary" @click="cancelLogin()">去登录</el-button>
          </template>
        </el-result>
      </div>
    </div>
  </div>
</template>

<script>
import { http } from '@/api/client'
import endpoints from '@/api/endpoints'
import { checkAccount, register } from '@/api/auth'
import SIdentify from '@/components/identify.vue'

export default {
  components: { SIdentify },
  data () {
    return {
      active: 1,
      account: '',
      password: '',
      confirmPass: '',
      userPhone: '',
      validCode: '',
      songStyle: [],
      allStyleTable: [],
      identifyCode: '',
      busy: false
    }
  },
  async created () {
    this.refreshCode()
    try {
      const { data } = await http.get(endpoints.allStyle)
      this.allStyleTable = data.data || []
    } catch {
      this.$message.warning('暂时无法获取风格列表')
    }
  },
  methods: {
    async registerfun () {
      if (!this.account.trim() || !this.password) return this.$message.warning('请填写账号和密码')
      if (this.confirmPass !== this.password) return this.$message.warning('两次密码输入不一致')
      try {
        await checkAccount(this.account)
        this.active = 2
      } catch (error) {
        this.$message.error(error.message)
      }
    },
    refreshCode () {
      this.identifyCode = String(Math.floor(Math.random() * 10000)).padStart(4, '0')
    },
    async finish () {
      if (this.busy) return
      if (!this.userPhone.trim()) return this.$message.warning('请填写手机号')
      if (this.identifyCode !== this.validCode) {
        this.validCode = ''
        this.refreshCode()
        return this.$message.warning('请填写正确的验证码')
      }
      this.busy = true
      try {
        await register({
          account: this.account,
          password: this.password,
          userPhone: this.userPhone,
          userStyle: this.songStyle.join(',')
        })
        this.password = this.confirmPass = ''
        this.active = 3
      } catch (error) {
        this.$message.error(error.message)
      } finally {
        this.busy = false
      }
    },
    cancelLogin () {
      this.$router.push({ path: '/login', query: { account: this.account } })
    }
  }
}
</script>

<style lang="scss" scoped>
  .registerBox {
    width: 100%;
    height: 450px;
    margin-top: 20px;
    padding-top: 20px;
    background: url(../../assets/image/bg.jpg) no-repeat center center;
    background-size: 100%;
    font-weight: 500;
    font-size: 22px;
    display: flex;
    align-items: center;
    justify-content: center;

    .typeBox {
      width: 400px;
      height: 400px;
      text-align: center;
      background-color: #fff;
      box-shadow: 10px 10px 15px #909090;
      margin-right: 30px;
      border-radius: 25px;

      // padding-top: 20px;
      // opacity: 0.8;
      .userinfoBox {
        width: 80%;
        margin: 0 auto;

        .rowitem {
          display: flex;
          justify-content: space-between;
          opacity: 1;
          margin-bottom: 30px;

          .textName {
            width: 90px;
            margin-right: 5px;
            font-size: 14px;
            line-height: 30px;
          }
        }

        .phoneitem {
          display: flex;
          justify-content: space-between;
          opacity: 1;
          margin-top: 30px;

          .textName {
            width: 77px;
            margin-right: 10px;
            font-size: 14px;
            line-height: 35px;
          }
        }
      }

      .btnBox {
        width: 70px;
        line-height: 35px;
        background-color: rgb(39, 208, 216);
        text-align: center;
        color: #fff;
        font-size: 16px;
        font-weight: 400;
        margin: 20px auto;
        border-radius: 5px;
      }

      .validCode {
        width: 150px;
        line-height: 35px;
        text-align: center;
        background-color: #f2f6fc;
        color: rgb(39, 208, 216);
        font-size: 16px;
        font-weight: 400;
        border-radius: 5px;
        margin-left: 10px;
      }
    }

    .textHeader {
      opacity: 1;
      line-height: 70px;
    }
    .el-select{
      // right: 6px;
      width: 300px;
    }
  }
</style>
