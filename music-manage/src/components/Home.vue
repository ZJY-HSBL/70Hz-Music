<template>
  <TheHeader @toggle="collapsed = !collapsed" />
  <TheAside :collapsed="collapsed" />
  <main class="content-box" :class="{ 'content-collapse': collapsed }">
    <router-view :key="$route.fullPath" />
  </main>
</template>

<script setup>
import { ref } from 'vue'
import TheHeader from './TheHeader.vue'
import TheAside from './TheAside.vue'

const collapsed = ref(false)
</script>
