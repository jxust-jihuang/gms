<template>
  <div class="page">
    <div class="page-head">
      <h2 class="page-title">教学班成绩统计</h2>
      <el-button @click="router.back()"><el-icon><ArrowLeft /></el-icon>返回</el-button>
    </div>

    <div v-loading="loading">
      <el-alert v-if="!loading && isEmpty" type="info" show-icon :closable="false"
        title="该教学班暂无已通过的发布成绩" description="成绩经管理员审核通过后，这里会显示平均分、及格率和分数段分布等指标。" />

      <template v-else-if="!loading">
        <div class="stats-title">{{ stats.courseName }}（{{ stats.tcCode }}） · {{ stats.teacherName }} · {{ stats.semesterName }}</div>
        <el-row :gutter="12" class="mb12">
          <el-col v-for="c in cards" :key="c.title" :xs="12" :md="8" :lg="4">
            <StatCard v-bind="c" />
          </el-col>
        </el-row>
        <ChartCard title="分数段分布" :option="chartOption" :height="320" />
      </template>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getTeachingClassStats } from '@/api/stats'
import { fixed } from '@/utils/format'
import StatCard from '@/components/StatCard.vue'
import ChartCard from '@/components/ChartCard.vue'

const route = useRoute()
const router = useRouter()
const tcId = Number(route.params.tcId)
const loading = ref(false)
const stats = ref({})

const SEGMENTS = ['不及格', '60-69', '70-79', '80-89', '90-100']

const isEmpty = computed(() => !stats.value.studentCount || stats.value.studentCount === 0 || stats.value.avgScore === null || stats.value.avgScore === undefined)

const cards = computed(() => {
  const s = stats.value
  return [
    { title: '学生数', value: s.studentCount ?? 0, icon: 'Avatar', color: '#2f6bff' },
    { title: '平均分', value: fixed(s.avgScore, 2), icon: 'DataLine', color: '#13a8a8' },
    { title: '最高分', value: fixed(s.maxScore, 1), icon: 'Top', color: '#22c55e' },
    { title: '最低分', value: fixed(s.minScore, 1), icon: 'Bottom', color: '#f59e0b' },
    { title: '及格率', value: fixed(s.passRate, 2), suffix: '%', icon: 'CircleCheck', color: '#8b5cf6' },
    { title: '优秀率', value: fixed(s.excellentRate, 2), suffix: '%', icon: 'Medal', color: '#ef4444' }
  ]
})

const dist = computed(() => {
  const map = {}
  ;(stats.value.distribution || []).forEach((d) => { map[d.segment] = d.studentCount })
  return SEGMENTS.map((seg) => ({ segment: seg, studentCount: map[seg] || 0 }))
})

const chartOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  grid: { left: 48, right: 24, top: 36, bottom: 32 },
  xAxis: { type: 'category', data: dist.value.map((i) => i.segment) },
  yAxis: { type: 'value', name: '人数', minInterval: 1 },
  series: [{
    type: 'bar',
    barWidth: '46%',
    data: dist.value.map((i) => i.studentCount),
    itemStyle: {
      borderRadius: [4, 4, 0, 0],
      color: (p) => (p.dataIndex === 0 ? '#f56c6c' : p.dataIndex === 4 ? '#22c55e' : '#2F6BFF')
    },
    label: { show: true, position: 'top' }
  }]
}))

onMounted(async () => {
  loading.value = true
  try { stats.value = (await getTeachingClassStats(tcId)) || {} } finally { loading.value = false }
})
</script>

<style scoped>
.stats-title { font-size: 15px; font-weight: 600; margin-bottom: 12px; }
.mb12 { margin-bottom: 12px; }
</style>
