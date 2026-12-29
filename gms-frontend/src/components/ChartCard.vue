<template>
  <el-card shadow="never" class="chart-card" :body-style="{ padding: '8px 12px 12px' }">
    <template #header>
      <div class="chart-head">
        <span class="chart-title">{{ title }}</span>
        <slot name="extra" />
      </div>
    </template>
    <div ref="chartRef" class="chart-body" :style="{ height: height + 'px' }"></div>
  </el-card>
</template>

<script setup>
import { ref, watch, onMounted, onBeforeUnmount, nextTick } from 'vue'
import * as echarts from 'echarts'

const props = defineProps({
  title: { type: String, default: '' },
  option: { type: Object, default: () => ({}) },
  height: { type: Number, default: 300 }
})

const chartRef = ref()
let chart = null
let observer = null

function render() {
  if (!chart) return
  chart.setOption(props.option || {}, true)
}

onMounted(async () => {
  await nextTick()
  chart = echarts.init(chartRef.value)
  render()
  if (window.ResizeObserver) {
    observer = new ResizeObserver(() => chart && chart.resize())
    observer.observe(chartRef.value)
  } else {
    window.addEventListener('resize', handleResize)
  }
})

function handleResize() {
  if (chart) chart.resize()
}

watch(() => props.option, render, { deep: true })

onBeforeUnmount(() => {
  if (observer) observer.disconnect()
  window.removeEventListener('resize', handleResize)
  if (chart) {
    chart.dispose()
    chart = null
  }
})
</script>

<style scoped>
.chart-card {
  border-radius: 10px;
  border: 1px solid #edf0f5;
}

.chart-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
}

.chart-title {
  font-size: 15px;
  font-weight: 600;
}

.chart-body {
  width: 100%;
}
</style>
