<template>
  <div>
    <div class="headerBox"></div>
    <div class="formBox">
      <div>
        <img src="../../assets/image/bg.jpg" width="100%" height="100%" alt="" />
      </div>
      <div class="loginBox">
        <el-tabs v-model="activeName" type="card">
          <el-tab-pane label="账号登录" name="first">
            <div class="accountInput">
              <el-input v-model="account" placeholder="账号"></el-input>
            </div>
            <div class="accountInput">
              <el-input type="password" v-model="password" placeholder="密码"></el-input>
            </div>
            <div class="accountInput">
              <div class="loginBtn">
                <el-button :loading="busy" @click="login()"
                  style="width: 200px;background-color:rgb(39, 208, 216);color: #ECF5FF;font-size: 15px;line-height: 35px;">
                  登录
                </el-button>
                <p @click="$router.push('/register')">
                  <el-link style="color:rgb(39, 208, 216);font-size: 10px;">注册</el-link>
                </p>
              </div>
            </div>
          </el-tab-pane>
          <el-tab-pane label="手机号登录" name="second">
            <div class="accountInput">
              <el-input v-model="userPhone" placeholder="手机号"></el-input>
            </div>
            <div class="accountInput">
              <div class="remeberMe">
                <el-input type="password" style="width: 170px;" v-model="validCode" placeholder="验证码"></el-input>
                <div class="validCode" id="new_yan" @click="sentCode()">{{ seconds ? seconds + 's后重新发送' : '发送验证码' }}</div>
              </div>
            </div>
            <div class="accountInput">
              <div class="loginBtn">
                <el-button :loading="busy" @click="loginPhone()"
                  style="width: 200px;background-color:rgb(39, 208, 216);color: #ECF5FF;font-size: 15px;line-height: 35px;">
                  登录
                </el-button>
                <p @click="$router.push('/register')">
                  <el-link style="color:rgb(39, 208, 216);font-size: 10px;">注册</el-link>
                </p>
              </div>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
    </div>
  </div>
</template>

<script>
import { useMusicStore } from '@/store'
import { signIn, signInByPhone, sendCode } from '@/api/auth'

export default {
  data () {
    return {
      account: this.$route.query.account || '',
      password: '',
      activeName: 'first',
      userPhone: '',
      validCode: '',
      seconds: 0,
      timer: null,
      busy: false
    }
  },
  beforeUnmount () {
    clearInterval(this.timer)
  },
  methods: {
    login () {
      if (!this.account || !this.password) return this.$message.warning('请填写账号和密码')
      return this.authenticate(() => signIn(this.account, this.password))
    },
    loginPhone () {
      if (!this.userPhone || !this.validCode) return this.$message.warning('请填写手机号和验证码')
      return this.authenticate(() => signInByPhone(this.userPhone, this.validCode))
    },
    async authenticate (request) {
      if (this.busy) return
      this.busy = true
      try {
        useMusicStore().setSession(await request())
        this.$router.push('/')
        this.$message.success('好久不见！')
      } catch (error) {
        this.$message.warning(error.message)
      } finally {
        this.busy = false
      }
    },
    async sentCode () {
      if (!this.userPhone) return this.$message.warning('请填写手机号')
      if (this.seconds) return
      this.seconds = 60
      try {
        await sendCode(this.userPhone)
        this.$message.success('发送成功')
        this.timer = setInterval(() => {
          if (--this.seconds === 0) clearInterval(this.timer)
        }, 1000)
      } catch (error) {
        this.seconds = 0
        this.$message.warning(error.message)
      }
    }
  }
}
</script>

<style lang="scss" scoped>
  .headerBox {
    width: 100%;
    height: 50px;
    margin-top: 10px;
    font-size: 20px;
    font-weight: 500;

    img {
      width: 100px;
      height: 100px;
    }
  }

  .formBox {

    font-size: 15px;
    width: 100%;
    height: 500px;
    margin-top: 10px;
    position: relative;

    img {
      width: 100%;
      height: 500px;
      z-index: -1;
    }

    .loginBox {
      width: 400px;
      height: 400px;
      border-radius: 25px;
      box-shadow: 10px 10px 15px #909090;
      position: absolute;
      right: 580px;
      top: 30px;
      background-color: white;

      .accountInput {
        width: 300px;
        text-align: center;
        margin: 40px auto;

        .remeberMe {
          display: flex;
          flex-wrap: wrap;
          justify-content: space-between;
          gap: 20px;

          .validCode {
            border-radius: 10px;
            line-height: 35px;
            cursor: pointer;
            width: 100px;
            background-color: #f2f6fc;
            color: rgb(39, 208, 216);
            font-size: 15px;
          }
        }

        .loginBtn {
          display: flex;
          flex-wrap: wrap;
          justify-content: space-between;
          gap: 20px;
        }
      }
    }
  }

  .el-tabs__nav-wrap {
    padding: 0px;
    text-align: center;
  }

  .is-scrollable {
    padding: 0px;
    text-align: center;
    border: 1px solid red;
  }

  .el-tabs__nav.is-top {
    width: 100%;
  }

  .el-tabs__item.is-top {
    width: 50%;
  }
</style>
