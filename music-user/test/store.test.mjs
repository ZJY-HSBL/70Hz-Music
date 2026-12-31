import { test } from 'node:test'
import assert from 'node:assert/strict'
import { createPinia } from 'pinia'
import { saveQueue, useMusicStore } from '../src/store/index.js'

function withStorage (t, previous) {
  const original = Object.getOwnPropertyDescriptor(globalThis, 'sessionStorage')
  let value = previous
  const storage = {
    getItem: () => value,
    setItem: (key, next) => {
      assert.equal(key, 'music-player')
      value = next
    }
  }
  Object.defineProperty(globalThis, 'sessionStorage', { configurable: true, value: storage })
  t.after(() => {
    if (original) Object.defineProperty(globalThis, 'sessionStorage', original)
    else delete globalThis.sessionStorage
  })
  return storage
}

test('可从旧缓存恢复队列，登录信息始终来自后端', t => {
  const song = { songId: 9 }
  const previous = { musicList: [song], musicInfo: song, userInfo: { userId: 3 } }
  const storage = withStorage(t, JSON.stringify({ baseInfoStore: previous }))
  const store = useMusicStore(createPinia())
  assert.equal(store.musicInfo.songId, 9)
  assert.deepEqual(store.userInfo, {})
  store.setSession({ user: { userId: 8 }, list: [song] })
  assert.ok(store.favoriteIds.has(9))
  saveQueue(store.musicList, store.musicInfo)
  assert.deepEqual(JSON.parse(storage.getItem()), { musicList: [song], musicInfo: song })
  store.setSession(null)
  assert.equal(store.favoriteIds.size, 0)
  assert.equal(store.musicInfo.songId, 9)
})

test('损坏的缓存不会阻止播放，切歌后可以恢复新队列', t => {
  withStorage(t, '{invalid')
  const store = useMusicStore(createPinia())
  assert.equal(store.musicList.length, 0)
  const song = { songId: 5 }
  store.playFromList({ song, list: [song] })
  saveQueue(store.musicList, store.musicInfo)
  assert.equal(useMusicStore(createPinia()).musicInfo.songId, 5)
})
