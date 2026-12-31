<template>
    <div class="header">
        <!-- 折叠图片 -->
        <div class="collapse-btn" @click="$emit('toggle')" >
            <el-icon><Menu /></el-icon>
        </div>
        <div class="logo">音乐后台管理</div>
        <div class="header-right">
            <div class="btn-fullscreen" @click="handleFullScreen">
                <el-tooltip :content="fullscreen?`取消全屏`:`全屏`" placement="bottom">
                    <el-icon><FullScreen /></el-icon>
                </el-tooltip>
            </div>
            <div class="user-avatar">
                <img src="../assets/img/user.jpg"/>
            </div>
            <el-dropdown class="user-name" trigger="click" @command="handleCommand">
                <span class="el-dropdown-link">
                    {{userName}}
                    <el-icon><CaretBottom /></el-icon>
                </span>
                <template #dropdown>
              <el-dropdown-menu>
                    <el-dropdown-item command="logout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
            </template>
            </el-dropdown>
        </div>
    </div>
</template>

<script setup>
import { onMounted, onUnmounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Menu, FullScreen, CaretBottom } from '@element-plus/icons-vue'
import { adminLogout } from '../api'

defineEmits(['toggle'])
const router = useRouter()
const userName = localStorage.getItem('userName')
const fullscreen = ref(false)

function trackFullscreen() {
  fullscreen.value = Boolean(document.fullscreenElement)
}

onMounted(() => document.addEventListener('fullscreenchange', trackFullscreen))
onUnmounted(() => document.removeEventListener('fullscreenchange', trackFullscreen))

async function handleFullScreen() {
  try {
    if (document.fullscreenElement) await document.exitFullscreen()
    else await document.documentElement.requestFullscreen()
  } catch {
    ElMessage.warning('当前浏览器无法切换全屏')
  }
}

async function handleCommand(command) {
  if (command !== 'logout') return
  try {
    await adminLogout()
    localStorage.removeItem('userName')
    await router.replace('/')
  } catch {
    ElMessage.error('退出失败，请重试')
  }
}
</script>

<style scoped>
.header{
    position: relative;
    background: linear-gradient(to right, #003d4d, #b3776f);
    box-sizing: border-box;
    width: 100%;
    height: 70px;
    font-size: 22px;
    font-family: 华文彩云;
    color: #16cbc8;
    box-shadow: 10px 10px 15px #909090;
}

.collapse-btn{
    float: left;
    padding: 0 21px;
    cursor: pointer;
    line-height: 70px;
}

.header .logo{
    float: left;
    line-height: 70px;
}

.header-right{
    float: right;
    padding-right: 50px;
    display:flex;
    height: 70px;
    align-items: center;
}

.btn-fullscreen{
    margin-right: 5px;
    font-size: 24px;
}

.user-avatar{
    margin-left: 20px;
}

.user-avatar img{
    display: block;
    width: 40px;
    height: 40px;
    border-radius: 50%;
}

.user-name{
    margin-left: 10px;
}

.el-dropdown-link{
    color: #f8f8f8;
    cursor: pointer;
}
</style>
