<template>
  <img :src="icon" :alt="liked ? '取消收藏' : '收藏歌曲'" role="button" tabindex="0"
    @click.stop="toggle" @dblclick.stop @keydown.enter.prevent="toggle" @keydown.space.prevent="toggle">
</template>

<script>
import { useMusicStore } from '@/store'
import { http } from '@/api/client'
import endpoints from '@/api/endpoints'
import likedIcon from '@/assets/image/redlove.png'
import normalIcon from '@/assets/image/love.png'
import playerLikedIcon from '@/assets/image/icon_like.png'
import playerNormalIcon from '@/assets/image/nolike.png'

export default {
  props: {
    songId: { type: Number, required: true },
    player: Boolean
  },
  data () {
    return { busy: false }
  },
  computed: {
    liked () {
      return useMusicStore().favoriteIds.has(this.songId)
    },
    icon () {
      if (this.player) return this.liked ? playerLikedIcon : playerNormalIcon
      return this.liked ? likedIcon : normalIcon
    }
  },
  methods: {
    async toggle () {
      const { userId } = useMusicStore().userInfo
      if (!userId) return this.$message.warning('请先登录')
      if (this.busy) return
      this.busy = true
      const removing = this.liked
      try {
        const { data } = removing
          ? await http.delete(endpoints.delSongOfUser + '/' + userId + '/' + this.songId)
          : await http.post(endpoints.addSongOfUser, null, { params: { userId, songId: this.songId } })
        if (data.code !== '200') throw new Error(data.msg || '收藏操作失败')
        if (useMusicStore().userInfo.userId !== userId) return
        useMusicStore().myLikeList = data.data
        if (removing) this.$emit('removed')
      } catch (error) {
        this.$message.error(error.message)
      } finally {
        this.busy = false
      }
    }
  }
}
</script>
