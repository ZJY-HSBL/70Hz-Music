import { createApp, watch } from 'vue'
import { createPinia } from 'pinia'
import { ElMessage, ElMessageBox } from 'element-plus'
import 'element-plus/es/components/message/style/css'
import 'element-plus/es/components/message-box/style/css'
import './assets/scss/global.scss'
import App from './App.vue'
import router from './router'
import { saveQueue, useMusicStore } from './store'
import { currentSession } from './api/auth'

async function bootstrap () {
  const app = createApp(App)
  app.use(createPinia())
  app.use(ElMessage).use(ElMessageBox)

  const music = useMusicStore()
  watch([() => music.musicList, () => music.musicInfo], ([list, song]) => saveQueue(list, song))
  try {
    music.setSession(await currentSession())
  } catch {
    ElMessage.warning('无法恢复登录，请检查服务连接')
  }
  app.use(router)
  await router.isReady()
  app.mount('#app')
}

bootstrap()
