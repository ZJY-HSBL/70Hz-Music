import { createRouter, createWebHashHistory } from 'vue-router'
import { getAdminSession } from '../api'

const router = createRouter({
  history: createWebHashHistory(),
  routes: [
    {
      path: '/',
      component: () => import('../pages/Login.vue')
    },
    {
      path: '/Home',
      component: () => import('../components/Home.vue'),
      children: [
        {
          path: '/Info',
          component: () => import('../pages/InfoPage.vue')
        },
        {
          path: '/Consumer',
          component: () => import('../pages/ConsumerPage.vue')
        },
        {
          path: '/Singer',
          component: () => import('../pages/SingerPage.vue')
        },
        {
          path: '/SongList',
          component: () => import('../pages/SongListPage.vue')
        },
        {
          path: '/RankList',
          props: { ranking: true },
          component: () => import('../pages/SongListPage.vue')
        },
        {
          path: '/Song',
          component: () => import('../pages/SongPage.vue')
        },
        {
          path: '/ListSong',
          component: () => import('../pages/ListSongPage.vue')
        },
        {
          path: '/Comment',
          component: () => import('../pages/CommentPage.vue')
        },
        {
          path: '/Album',
          component: () => import('../pages/AlbumPage.vue')
        },
        {
          path: '/Slide',
          component: () => import('../pages/SlidePage.vue')
        },
        {
          path: '/Type',
          props: { kind: 'type' },
          component: () => import('../pages/CatalogPage.vue')
        },
        {
          path: '/Style',
          props: { kind: 'style' },
          component: () => import('../pages/CatalogPage.vue')
        },
        {
          path: '/Model',
          props: { kind: 'model' },
          component: () => import('../pages/CatalogPage.vue')
        },
        {
          path: '/Comments',
          component: () => import('../pages/CommentPage.vue')
        },
      ]
    },
  ]
})

router.beforeEach(async to => {
  if (to.path === '/') return true
  try {
    const result = await getAdminSession()
    localStorage.setItem('userName', result.data)
    return true
  } catch (error) {
    localStorage.removeItem('userName')
    return '/'
  }
})

export default router
