import { createApp } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import 'element-plus/es/components/message/style/css'
import 'element-plus/es/components/message-box/style/css'
import './assets/css/main.css'
import App from './App.vue'
import router from './router'

createApp(App).use(router).use(ElMessage).use(ElMessageBox).mount('#app')
