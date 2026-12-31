<template>
  <div class="playSong">
    <div class="titleBox">
      <div style="font-size: 25px;font-weight: 700;">{{musicInfo.songName}}</div>
      <div style="font-size: 15px;">{{ musicInfo.singer && musicInfo.singer.singerName }}</div>
    </div>
    <div class="mainBox">
      <div class="headerBox">
        <div class="imgBox">
          <div class="playZhi"><img :class="[paused ? 'go':'aa']" src="../../assets/image/play.png" /></div>
          <div class="playBox">
            <div class="playImg1"><img v-if="musicInfo.album" :class="{ paused }" :src="getUrl(musicInfo.album.albumImg)" /></div>
          </div>
        </div>
        <div class="lycBox">
          <Lyric></Lyric>
        </div>
      </div>
    </div>
    <CommentSection v-if="musicInfo.songId" :target-id="musicInfo.songId" :target-type="3" :max-length="200" />
  </div>
</template>

<script>
import { useMusicStore } from '@/store'
import { mapState } from 'pinia'
import { getUrl } from '@/api/client'
import Lyric from '@/components/Lyric.vue'
import CommentSection from '@/components/CommentSection.vue'

export default {
  components: { Lyric, CommentSection },
  computed: mapState(useMusicStore, {
    musicInfo: state => state.musicInfo,
    paused: state => state.playState !== 2
  }),
  methods: { getUrl }
}
</script>

<style lang="scss" scoped>
  .playSong {
    margin: 0 160px;
    background: linear-gradient(to right, rgba(254, 218, 128, 0.68) 0%, rgba(34, 148, 83, 0.4) 100%);
    padding: 20px 50px;
    border-radius: 25px;

    .titleBox {
      height: 80px;
      text-align: center;

      div {
        margin: 10px 0;
      }
    }

    .mainBox {
      padding: 15px;

      .headerBox {
        display: flex;
        justify-content: space-between;
        margin-left: 50px;

        .imgBox {
          position: relative;
        }

        .playZhi {
          left: 100px;
          text-align: center;
          position: absolute;
          z-index: 1;

          img {
            width: 100px;
            height: 150px;
            z-index: 1;
          }

          .aa {
            transform-origin: left 0px;
            transition: all 0.5s;
          }

          .go {
            transform: rotate(-30deg);
            transform-origin: left 0px;
            transition: all 0.5s;
          }
        }

        .lycBox {
          width: 50%;
          overflow: hidden;
        }
      }

      .playBox {
        border: 1px solid #ccc;
        width: 300px;
        height: 300px;
        background: linear-gradient(to right, rgba(82, 254, 213, 0.7) 0%, rgba(255, 218, 61, 0.78) 35%, rgba(133, 23, 41, 0.64) 65%,rgba(34, 148, 83, 0.4) 100%);
        border-radius: 300px;
        position: absolute;
        top: 100px;

        .playImg1 {
          width: 270px;
          height: 270px;
          background-color: #000000;
          border-radius: 270px;
          position: absolute;
          top: 15px;
          left: 15px;

        }

        img {
          z-index: -1;
          margin-top: 35px;
          margin-left: 35px;
          width: 200px;
          height: 200px;
          border-radius: 200px;
          animation: loading 30s linear infinite forwards;
        }

        .paused {
          animation-play-state: paused;
        }
      }
    }

    @keyframes loading {
      0% {
        transform: rotate(0deg)
      }

      100% {
        transform: rotate(360deg)
      }
    }

  }
</style>
