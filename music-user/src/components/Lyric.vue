<template>
  <div ref="panel" class="song-lyric">
    <ul v-if="lines.length">
      <li v-for="(line, index) in lines" :key="index" ref="rows" :class="{ active: index === active }">
        {{ line.text }}
      </li>
    </ul>
    <p v-else>暂无歌词</p>
  </div>
</template>

<script>
import { useMusicStore } from '@/store'
import { parseLyrics, currentLine } from '@/player/lyrics.mjs'

export default {
  name: 'Lyric',
  computed: {
    lines () {
      return parseLyrics(useMusicStore().musicInfo.songLyc)
    },
    active () {
      return currentLine(this.lines, useMusicStore().currentTime)
    }
  },
  mounted () {
    this.scrollToLine()
  },
  watch: {
    active () {
      this.$nextTick(this.scrollToLine)
    }
  },
  methods: {
    scrollToLine () {
      const { panel, rows } = this.$refs
      if (!panel) return
      const row = rows && rows[this.active]
      panel.scrollTop = row ? row.offsetTop - (panel.clientHeight - row.offsetHeight) / 2 : 0
    }
  }
}
</script>

<style scoped>
.song-lyric { position: relative; width: 550px; max-width: 100%; height: 500px; overflow: auto; text-align: center; }
ul { padding: 30px 0; }
li { list-style: none; line-height: 40px; font-size: 15px; }
.active { color: #137568; font-size: 23px; font-weight: bold; }
p { margin: 100px auto; }
</style>
