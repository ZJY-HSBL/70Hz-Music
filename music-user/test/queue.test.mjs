import { test } from 'node:test'
import assert from 'node:assert/strict'
import { Mode, nextIndex, formatTime } from '../src/player/queue.mjs'

test('顺序播放可以后退，到达边界就停止', () => {
  const options = { current: 1, size: 2, mode: Mode.ORDER }
  assert.equal(nextIndex({ ...options, direction: -1 }), 0)
  assert.equal(nextIndex(options), -1)
  assert.equal(nextIndex({ ...options, size: 0 }), -1)
})

test('循环模式支持双向切换，收藏队列可以从未收藏的曲目进入', () => {
  for (const mode of [Mode.LOOP, Mode.FAVORITES]) {
    assert.equal(nextIndex({ mode, current: 0, direction: -1, size: 3 }), 2)
    assert.equal(nextIndex({ mode, current: 2, size: 3 }), 0)
    assert.equal(nextIndex({ mode, current: -1, size: 3 }), 0)
  }
})

test('单曲循环仅在自然播放完毕时重复', () => {
  const options = { current: 1, size: 3, mode: Mode.REPEAT }
  assert.equal(nextIndex(options), 2)
  assert.equal(nextIndex({ ...options, ended: true }), 1)
})

test('随机选择始终在队列内，多首歌时不会连续选中同一首', () => {
  for (const value of [0, 0.5, 0.9999999999]) {
    const pick = nextIndex({ current: 1, size: 3, mode: Mode.RANDOM }, () => value)
    assert.ok(pick === 0 || pick === 2)
  }
  assert.equal(nextIndex({ current: 0, size: 1, mode: Mode.RANDOM }), 0)
})

test('播放时长兼容尚未加载的音频', () => {
  assert.equal(formatTime(NaN), '00:00')
  assert.equal(formatTime(65.9), '01:05')
})
