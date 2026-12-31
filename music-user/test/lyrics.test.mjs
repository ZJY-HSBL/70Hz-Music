import { test } from 'node:test'
import assert from 'node:assert/strict'
import { parseLyrics, currentLine } from '../src/player/lyrics.mjs'

test('解析多个时间戳，支持跳播和回退', () => {
  const lines = parseLyrics('[ar:歌手]\n[01:01.50][00:10.125]副歌\n[00:01]前奏\n普通文本')
  assert.deepEqual(lines.map(line => line.time), [1, 10.125, 61.5])
  assert.equal(currentLine(lines, 62), 2)
  assert.equal(currentLine(lines, 10.125), 1)
  assert.equal(currentLine(lines, 0.5), -1)
})

test('缺失歌词或无效时间不影响播放器', () => {
  assert.equal(currentLine(parseLyrics(null), 5), -1)
  assert.deepEqual(parseLyrics('无时间\n[00:61]无效\n[00:12]'), [])
})
