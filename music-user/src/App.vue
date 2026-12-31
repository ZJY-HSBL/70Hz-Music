<template>
  <el-config-provider :locale="zhCn">
    <router-view />
  </el-config-provider>
  <div v-for="index in 8" :key="index" :class="['fly', 'bg-fly-circle' + index]" aria-hidden="true" />
</template>

<script setup>
import zhCn from 'element-plus/es/locale/lang/zh-cn'
</script>

<style lang="scss">
#app {
  // text-align: center;
  color: #2c3e50;
  // background-color: #c0c4cc;
  // opacity: 0.2;
  // z-index: -1;
}
.fly {
  pointer-events: none;
  position: fixed;
  z-index: 9999;
}
.bg-fly-circle1 {
  left: 40px;
  top: 100px;
  width: 100px;
  height: 100px;
  border-radius: 50%;
  background: linear-gradient(to right, rgba(252, 121, 48, 0.2) 0%, rgba(34, 148, 83, 0.4) 100%);
  animation: move 2.5s linear infinite;
}

.bg-fly-circle2 {
  left: 1%;
  top: 60%;
  width: 110px;
  height: 110px;
  border-radius: 50%;
  background: linear-gradient(to right,rgba(34, 148, 83, 0.4) 0%, rgba(252, 121, 48, 0.2) 100%);
  animation: move 2.5s linear infinite;
}

.bg-fly-circle3 {
  right: 1%;
  top: 130px;
  width: 110px;
  height: 110px;
  border-radius: 50%;
  background: linear-gradient(to right, rgba(254, 218, 128, 0.68) 0%, rgba(18, 170, 156, 0.4) 100%);
  animation: move 2.5s linear infinite;
}

.bg-fly-circle4 {
  right: 2%;
  top: 60%;
  width: 100px;
  height: 100px;
  border-radius: 50%;
  background: linear-gradient(to right, rgba(18, 170, 156, 0.4) 0%, rgba(254, 218, 128,0.2) 100% );
  animation: move 3.5s linear infinite;
}

.bg-fly-circle5 {
  right: 1%;
  top: 130px;
  width: 130px;
  height: 130px;
  border-radius: 50%;
  background: linear-gradient(to right, rgba(254, 218, 128, 0.68) 0%, rgba(18, 170, 156, 0.4) 100%);
  animation: move 2.5s linear infinite;
}

.bg-fly-circle6 {
  right: 2%;
  top: 60%;
  width: 110px;
  height: 110px;
  border-radius: 50%;
  background: linear-gradient(to right, rgba(18, 170, 156, 0.4) 0%, rgba(254, 218, 128,0.2) 100% );
  animation: move 3s linear infinite;
}

.bg-fly-circle7 {
  left: 40px;
  top: 100px;
  width: 110px;
  height: 110px;
  border-radius: 50%;
  background: linear-gradient(to right, rgba(252, 121, 48, 0.2) 0%, rgba(34, 148, 83, 0.4) 100%);
  animation: move 2.5s linear infinite;
}

.bg-fly-circle8 {
  left: 1%;
  top: 60%;
  width: 130px;
  height: 130px;
  border-radius: 50%;
  background: linear-gradient(to right,rgba(34, 148, 83, 0.4) 0%, rgba(252, 121, 48, 0.2) 100%);
  animation: move 3s linear infinite;
}

@keyframes move {
  0% {
    transform: translateY(0px);
  }

  50% {
    transform: translateY(25px);
  }

  100% {
    transform: translateY(0px);
  }
}
</style>
