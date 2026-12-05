<script setup lang="ts">
import { onBeforeUnmount, onMounted, ref, watch } from 'vue'
import * as echarts from 'echarts/core'
import { BarChart, LineChart, PieChart } from 'echarts/charts'
import {
  GridComponent,
  LegendComponent,
  TooltipComponent
} from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'
import type { EChartsOption } from 'echarts'

echarts.use([BarChart, LineChart, PieChart, GridComponent, LegendComponent, TooltipComponent, CanvasRenderer])

const props = defineProps<{
  title: string
  subtitle?: string
  option: EChartsOption
  height?: number
}>()

const host = ref<HTMLDivElement | null>(null)
let chart: echarts.ECharts | null = null

function render() {
  if (!host.value) {
    return
  }
  chart ??= echarts.init(host.value)
  chart.setOption(props.option, true)
}

function resize() {
  chart?.resize()
}

onMounted(() => {
  render()
  window.addEventListener('resize', resize)
})

watch(() => props.option, render, { deep: true })

onBeforeUnmount(() => {
  window.removeEventListener('resize', resize)
  chart?.dispose()
  chart = null
})
</script>

<template>
  <section class="chart-card">
    <header>
      <h3>{{ title }}</h3>
      <p v-if="subtitle" class="muted">{{ subtitle }}</p>
    </header>
    <div ref="host" :style="{ height: `${height ?? 240}px` }"></div>
  </section>
</template>

<style scoped>
.chart-card {
  background: #fff;
  border: 1px solid var(--talent-line);
  border-radius: var(--talent-radius);
  padding: 18px 20px 10px;
}

header h3 {
  margin: 0;
  font-size: 15px;
}

header p {
  margin: 4px 0 6px;
  font-size: 12px;
}
</style>
