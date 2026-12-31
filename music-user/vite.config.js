import { readdirSync, existsSync } from 'node:fs'
import { fileURLToPath, URL } from 'node:url'
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import Components from 'unplugin-vue-components/vite'
import { ElementPlusResolver } from 'unplugin-vue-components/resolvers'
import { VitePWA } from 'vite-plugin-pwa'

const server = { host: '127.0.0.1', port: 8088, strictPort: true }

// 自动导入的样式模块不会出现在源码扫描结果中，提前注册可避免首次切换路由时重载。
const components = new URL('./node_modules/element-plus/es/components/', import.meta.url)
const styles = readdirSync(components)
  .filter(name => existsSync(new URL(name + '/style/css.mjs', components)))
  .map(name => 'element-plus/es/components/' + name + '/style/css')

export default defineConfig({
  plugins: [
    vue(),
    Components({ dirs: [], dts: false, resolvers: [ElementPlusResolver()] }),
    VitePWA({
      filename: 'service-worker.js',
      registerType: 'autoUpdate',
      manifest: {
        name: '七十赫兹 · 音乐推荐',
        short_name: '七十赫兹',
        theme_color: '#003d4d',
        icons: [{ src: '/favicon.ico', type: 'image/x-icon', sizes: 'any' }]
      },
      workbox: {
        globPatterns: ['**/*.{js,css,html,ico,png,jpg,svg,woff2}'],
        navigateFallbackDenylist: [/^\/api\//, /^\/file\//]
      }
    })
  ],
  optimizeDeps: { include: ['element-plus/es', ...styles] },
  server,
  preview: server,
  resolve: { alias: { '@': fileURLToPath(new URL('./src', import.meta.url)) } }
})
