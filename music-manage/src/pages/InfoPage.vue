<template>
  <section v-loading="loading" class="overview">
    <el-alert v-if="error" type="error" :closable="false" :title="error">
      <el-button link type="primary" @click="load">重新加载</el-button>
    </el-alert>
    <template v-if="overview">
      <el-row :gutter="24">
        <el-col v-for="card in cards" :key="card.title" :span="card.span">
          <el-card shadow="always">
            <div class="total">
              <VChart v-if="card.option" class="gauge" :option="card.option" :theme="theme" autoresize />
              <strong v-else>{{ card.value }}</strong>
              <div>{{ card.title }}</div>
            </div>
          </el-card>
        </el-col>
      </el-row>
      <div class="charts">
        <figure v-for="chart in charts" :key="chart.title">
          <VChart class="chart" :option="chart.option" :theme="theme" autoresize />
          <figcaption>{{ chart.title }}</figcaption>
        </figure>
      </div>
    </template>
  </section>
</template>

<script setup>
import { ref, computed, shallowRef } from 'vue'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { PieChart, GaugeChart, BarChart, LineChart, FunnelChart } from 'echarts/charts'
import { TooltipComponent, LegendComponent, GridComponent } from 'echarts/components'
import { getDashboard } from '../api'
import { unwrap } from '../api/http'
import { macarons as theme } from '../assets/js/macarons'

use([CanvasRenderer, PieChart, GaugeChart, BarChart, LineChart, FunnelChart,
  TooltipComponent, LegendComponent, GridComponent])

const overview = shallowRef(null)
const error = ref('')
const loading = ref(false)

function gauge(title, value) {
  const max = Math.max(100, Math.ceil(value / 100) * 100)
  const series = {
    type: 'gauge', max, radius: '90%', data: [{ value }],
    detail: { fontSize: 18 }, axisLabel: { show: false }, splitNumber: 5,
    axisLine: { lineStyle: { width: 7 } }, splitLine: { length: 6 }, pointer: { width: 3 }
  }
  return { title, span: 5, option: { series } }
}

function distribution(title, type, counts, options = {}) {
  const data = Object.entries(counts).map(([name, value]) => ({ name, value }))
  return {
    title,
    option: { tooltip: {}, legend: { type: 'scroll' }, series: { type, data, ...options } }
  }
}

function styleChart(title, counts, type = 'bar', horizontal = false) {
  const labels = { type: 'category', data: Object.keys(counts) }
  const quantity = { type: 'value', minInterval: 1 }
  const series = { type, data: Object.values(counts), name: '总数', colorBy: 'data' }
  if (type === 'line') series.areaStyle = {}
  return {
    title,
    option: {
      tooltip: { trigger: 'axis' },
      xAxis: horizontal ? quantity : labels,
      yAxis: horizontal ? labels : quantity,
      series
    }
  }
}

const cards = computed(() => {
  const { users, songs, albums, singers, playlists } = overview.value.totals
  return [gauge('用户总数', users), gauge('歌曲总数', songs),
    { title: '专辑数量', span: 4, value: albums },
    gauge('歌手总数', singers), gauge('歌单总数', playlists)]
})

const charts = computed(() => {
  const { singerGenders, playlistStyles, userStyles, userGenders, songStyles, countries } = overview.value
  return [
    distribution('歌手性别比例', 'pie', singerGenders, { radius: ['20%', '60%'], roseType: 'radius' }),
    styleChart('歌单类型分布', playlistStyles),
    styleChart('用户兴趣分布', userStyles, 'bar', true),
    distribution('用户性别比例', 'pie', userGenders, { radius: ['40%', '65%'] }),
    styleChart('歌曲风格分布', songStyles, 'line'),
    distribution('歌手国籍分布', 'funnel', countries, { top: 50, bottom: 20, width: '65%' })
  ]
})

async function load() {
  loading.value = true
  error.value = ''
  try {
    overview.value = unwrap(await getDashboard())
  } catch {
    error.value = '统计数据加载失败，请检查网络和登录状态'
  } finally {
    loading.value = false
  }
}

load()
</script>

<style scoped>
.gauge { height: 132px; }
.chart { height: 370px; }
.overview { margin: 18px; min-height: 180px; }
.total { height: 152px; display: flex; flex-direction: column; align-items: center; justify-content: center; }
.total > div { width: 100%; text-align: center; }
.total strong { color: #1bb3a8; font-size: 32px; margin-bottom: 12px; }
.charts { display: grid; grid-template-columns: repeat(3, minmax(0, 1fr)); gap: 24px; margin-top: 20px; }
figure { margin: 0; min-width: 0; background: white; }
figcaption { text-align: center; font-size: 18px; font-weight: bold; padding-bottom: 15px; }
</style>
