import { defineStore } from 'pinia'

const playbackKey = 'music-player'

function restoreQueue () {
  try {
    const saved = JSON.parse(sessionStorage.getItem(playbackKey))
    // 允许同一个标签页从旧版 Vuex 缓存恢复播放队列。
    const queue = saved?.baseInfoStore ?? saved
    if (Array.isArray(queue?.musicList) && queue.musicInfo && typeof queue.musicInfo === 'object') {
      return { musicList: queue.musicList, musicInfo: queue.musicInfo }
    }
  } catch {
    // 浏览器可能禁用存储，仍可正常播放。
  }
  return { musicList: [], musicInfo: {} }
}

export const useMusicStore = defineStore('music', {
  state: () => ({
    ...restoreQueue(),
    currentTime: 0,
    playState: 1,
    userInfo: {},
    userType: 0,
    myLikeList: [],
    searchWord: ''
  }),
  getters: {
    favoriteIds: state => new Set(state.myLikeList.map(song => song.songId))
  },
  actions: {
    playFromList ({ song, list }) {
      this.musicList = list
      this.musicInfo = song
    },
    setSession (profile) {
      this.userInfo = profile?.user ?? {}
      this.myLikeList = profile?.list ?? []
      this.userType = 0
    }
  }
})

export function saveQueue (musicList, musicInfo) {
  try {
    sessionStorage.setItem(playbackKey, JSON.stringify({ musicList, musicInfo }))
  } catch {
    // 队列超过浏览器容量时仅在本页保留。
  }
}
