<template>
  <div>
    <HeaderTop />
    <div class="centerBox">
      <router-view />
    </div>
    <div class="bottomBox">
      <span>关于 | 帮助 | 条款 | 反馈</span><br>
      <span>Copyright © 2023-音乐推荐</span>
    </div>
    <MusicPlay />
  </div>
</template>
<script>
  import HeaderTop from '../components/HeaderTop.vue'
  import MusicPlay from '../components/musicPlay.vue'
  export default {
    components: {
      HeaderTop,
      MusicPlay
    }
  }
</script>
<style lang='scss' scoped>
  .centerBox {
    background-color: #e6ecf0;
    margin-top: 60px;
  }

  .bottomBox {
    background-color: #e6ecf0;
    height: 160px;
    text-align: center;

    span {
      margin-top: 20px;
      font-weight: 400;
      font-size: 16px;
    }
  }
</style>
