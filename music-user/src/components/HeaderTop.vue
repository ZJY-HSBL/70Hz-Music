<template>
  <div>
    <div class="HeaderTop">
      <div class="logoBox">
        <img src="../assets/image/headerLogo.png">
        <span>七十赫兹</span>
      </div>
      <div class="headreTopSel">
        <div v-for="(item, index) in menuList" :key="index" :class="{selectDiv: item.path === $route.path}"
          @click="navigate(item.path)">{{item.title}}</div>
      </div>
      <div class="userInfoBox">
        <div class="inputBox">
          <el-input v-model="searchWord" @keyup.enter="search" placeholder="搜索">
          </el-input>
          <el-icon @click="search"><Search /></el-icon>
        </div>
        <div>
          <el-dropdown v-if="userInfo.userId" @command="logout">
            <p class="el-dropdown-link">
              <img class="userPhoto" :src="getUrl(userInfo.userPhoto)" />
            </p>
            <template #dropdown>
              <el-dropdown-menu>
              <el-dropdown-item command="loginOut">退出登录</el-dropdown-item>
            </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
        <div>
          <p @click="navigate('/login')" v-if="!userInfo.userId">登录/注册</p>
          <p v-else>{{userInfo.userName}}</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { useMusicStore } from '@/store'
import { Search } from '@element-plus/icons-vue'
import { mapState } from 'pinia'
import { signOut } from '@/api/auth'
import { getUrl } from '@/api/client'

const menuList = [
  { title: '首页', path: '/' },
  { title: '每日推荐', path: '/recommend' },
  { title: '歌单', path: '/musicList' },
  { title: '歌手', path: '/singerList' },
  { title: '排行榜', path: '/rank' },
  { title: '个人中心', path: '/userInfo' }
]

export default {
  components: { Search },
  name: 'HeaderTop',
  data () {
    return { menuList, searchWord: '' }
  },
  computed: mapState(useMusicStore, {
    userInfo: state => state.userInfo
  }),
  methods: {
    getUrl,
    navigate (path) {
      if (path !== '/userInfo') return this.$router.push(path)
      const { userId } = this.userInfo
      if (!userId) return this.$message.warning('请先登录')
      useMusicStore().userType = 1
      this.$router.push({ path, query: { userId } })
    },
    async logout () {
      try {
        await signOut()
        useMusicStore().setSession(null)
        this.$router.push('/login')
      } catch (error) {
        this.$message.error(error.message)
      }
    },
    search () {
      const searchWord = this.searchWord.trim()
      useMusicStore().searchWord = searchWord
      this.$router.push({ path: '/songResult', query: { searchWord } })
    }
  }
}
</script>

<style scoped>
.HeaderTop {
  position: fixed;
  inset: 0 0 auto;
  z-index: 100;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  height: 60px;
  padding: 0 clamp(16px, 5vw, 92px);
  background: linear-gradient(105deg, #003d4d, #007766);
  box-shadow: 0 2px 10px #193d4440;
  color: white;
  white-space: nowrap;
}
.logoBox, .userInfoBox, .headreTopSel, .inputBox { display: flex; align-items: center; }
.logoBox { gap: 12px; font-size: 23px; font-weight: 700; letter-spacing: 2px; }
.logoBox img { width: 42px; }
.headreTopSel { height: 100%; gap: clamp(16px, 3vw, 50px); }
.headreTopSel div {
  line-height: 57px;
  border-bottom: 3px solid transparent;
  color: #cfe6e4;
  cursor: pointer;
}
.headreTopSel .selectDiv { border-color: #5ce8c3; color: white; }
.headreTopSel div:hover { color: white; }
.userInfoBox { gap: 14px; }
.userInfoBox p, .inputBox .el-icon { cursor: pointer; }
.userInfoBox p { max-width: 8em; overflow: hidden; text-overflow: ellipsis; }
.userPhoto { display: block; width: 38px; height: 38px; border-radius: 50%; object-fit: cover; }
.inputBox {
  background: #ffffff16;
  border: 1px solid #ffffff69;
  border-radius: 19px;
  padding: 0 12px 0 3px;
  width: clamp(120px, 15vw, 240px);
}
.inputBox :deep(.el-input__wrapper) { background: none; box-shadow: none; }
.inputBox :deep(input) { color: white; }
.inputBox :deep(input::placeholder) { color: #cae7e3; }
@media (max-width: 1120px) {
  .HeaderTop { padding: 0 14px; gap: 12px; }
  .headreTopSel { gap: 16px; }
  .logoBox span { display: none; }
}
@media (max-width: 850px) {
  .headreTopSel { overflow-x: auto; }
  .userInfoBox > div:last-child { max-width: 5em; }
  .userInfoBox p { max-width: 100%; }
  .inputBox { width: 104px; }
}
</style>
