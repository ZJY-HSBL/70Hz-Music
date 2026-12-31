<template>
  <aside class="sidebar">
    <el-menu :default-active="$route.path" :collapse="collapsed" router
      background-color="transparent" text-color="#e4efef" active-text-color="#fff">
      <el-menu-item v-for="[path, title, icon] in menus" :key="path" :index="path">
        <el-icon><component :is="icon" /></el-icon>
        <template #title>{{ title }}</template>
      </el-menu-item>
      <el-sub-menu index="tags">
        <template #title>
          <el-icon><CollectionTag /></el-icon><span>标签管理</span>
        </template>
        <el-menu-item v-for="[path, title] in tags" :key="path" :index="path">
          {{ title }}
        </el-menu-item>
      </el-sub-menu>
    </el-menu>
  </aside>
</template>

<script setup>
import { HomeFilled, User, Mic, Headset, Histogram, Files, Picture, ChatDotRound, CollectionTag } from '@element-plus/icons-vue'

defineProps({ collapsed: Boolean })
const menus = [
  ['/Info', '系统首页', HomeFilled],
  ['/Consumer', '用户管理', User],
  ['/Singer', '歌手管理', Mic],
  ['/SongList', '歌单管理', Headset],
  ['/RankList', '排行榜管理', Histogram],
  ['/Album', '专辑管理', Files],
  ['/Slide', '轮播图管理', Picture],
  ['/Comments', '评论管理', ChatDotRound]
]
const tags = [['/Style', '风格标签'], ['/Type', '类型标签'], ['/Model', '模式标签']]
</script>

<style scoped>
.sidebar { position: absolute; left: 0; top: 70px; bottom: 0; overflow-y: auto; background: linear-gradient(#003d4d, #80565b); }
.el-menu:not(.el-menu--collapse) { width: 150px; }
.el-menu { --el-menu-hover-bg-color: #386575; border-right: 0; }
.el-menu-item.is-active { background: #176271; font-weight: 600; }
:deep(.el-sub-menu .el-menu-item) { min-width: 0; }
</style>
