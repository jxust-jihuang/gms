<template>
  <div class="page">
    <div class="page-head">
      <h2 class="page-title">我的成绩单</h2>
      <span class="muted">按学期汇总已发布的课程成绩、绩点与加权平均分</span>
    </div>

    <el-row :gutter="12" class="mb12">
      <el-col :xs="24" :lg="16">
        <ChartCard title="各学期平均绩点趋势" :option="chartOption" :height="260" />
      </el-col>
      <el-col :xs="24" :lg="8">
        <el-card shadow="never" class="summary-card">
          <div class="summary-title">总体情况</div>
          <div class="summary-item"><span>已修学分</span><b>{{ totalCredit.toFixed(1) }}</b></div>
          <div class="summary-item"><span>平均绩点</span><b>{{ overallGpa }}</b></div>
          <div class="summary-item"><span>加权平均分</span><b>{{ overallScore }}</b></div>
          <div class="summary-item"><span>不及格课程</span><b :class="{ 'text-danger': failCount > 0 }">{{ failCount }} 门</b></div>
        </el-card>
      </el-col>
    </el-row>

    <div v-loading="loading">
      <el-card v-for="sem in list" :key="sem.semesterId" shadow="never" class="sem-card">
        <template #header>
          <div class="sem-head">
            <span class="sem-name">{{ sem.semesterName }}</span>
            <div class="sem-stats">
              <span>平均绩点 <b>{{ fixed(sem.avgGpa, 2) }}</b></span>
              <span>加权平均分 <b>{{ fixed(sem.weightedScore, 2) }}</b></span>
              <span>学分 <b>{{ fixed(sem.totalCredit, 1) }}</b></span>
            </div>
          </div>
        </template>
        <el-table :data="sem.courses" size="small" empty-text="该学期暂无已发布成绩">
          <el-table-column prop="courseCode" label="课程编号" width="100" />
          <el-table-column prop="courseName" label="课程名称" min-width="150" />
          <el-table-column prop="courseType" label="性质" width="70" align="center" />
          <el-table-column prop="credit" label="学分" width="60" align="center" />
          <el-table-column prop="teacherName" label="教师" width="90" />
          <el-table-column prop="totalScore" label="总评" width="76" align="center">
            <template #default="{ row }"><b :class="Number(row.totalScore) < 60 ? 'text-danger' : 'text-success'">{{ fixed(row.totalScore, 1) }}</b></template>
          </el-table-column>
          <el-table-column prop="gradePoint" label="绩点" width="70" align="center">
            <template #default="{ row }">{{ fixed(row.gradePoint, 2) }}</template>
          </el-table-column>
        </el-table>
      </el-card>
      <el-empty v-if="!loading && list.length === 0" description="暂无已发布的成绩" />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getMyTranscript } from '@/api/grade'
import { fixed } from '@/utils/format'
import ChartCard from '@/components/ChartCard.vue'

const list = ref([])
const loading = ref(false)

const chartOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  grid: { left: 44, right: 24, top: 30, bottom: 36 },
  xAxis: { type: 'category', data: list.value.map((i) => i.semesterName), axisLabel: { fontSize: 11 } },
  yAxis: { type: 'value', name: '绩点', min: 0, max: 5 },
  series: [{
    type: 'bar', barWidth: '36%',
    data: list.value.map((i) => Number(i.avgGpa || 0)),
    itemStyle: { color: '#2F6BFF', borderRadius: [4, 4, 0, 0] },
    label: { show: true, position: 'top', formatter: (p) => Number(p.value).toFixed(2) }
  }]
}))

const allCourses = computed(() => list.value.flatMap((s) => s.courses || []))
const totalCredit = computed(() => allCourses.value.filter((c) => Number(c.totalScore) >= 60).reduce((s, c) => s + Number(c.credit || 0), 0))
const failCount = computed(() => allCourses.value.filter((c) => Number(c.totalScore) < 60).length)
const overallGpa = computed(() => {
  const credit = allCourses.value.reduce((s, c) => s + Number(c.credit || 0), 0)
  if (!credit) return '-'
  return (allCourses.value.reduce((s, c) => s + Number(c.gradePoint || 0) * Number(c.credit || 0), 0) / credit).toFixed(2)
})
const overallScore = computed(() => {
  const credit = allCourses.value.reduce((s, c) => s + Number(c.credit || 0), 0)
  if (!credit) return '-'
  return (allCourses.value.reduce((s, c) => s + Number(c.totalScore || 0) * Number(c.credit || 0), 0) / credit).toFixed(2)
})

onMounted(async () => {
  loading.value = true
  try { list.value = (await getMyTranscript()) || [] } finally { loading.value = false }
})
</script>

<style scoped>
.mb12 { margin-bottom: 12px; }
.summary-card { border-radius: 10px; border: 1px solid #edf0f5; }
.summary-title { font-size: 15px; font-weight: 600; margin-bottom: 10px; }
.summary-item { display: flex; justify-content: space-between; padding: 8px 0; border-bottom: 1px dashed #edf0f5; color: #4b5563; }
.summary-item:last-child { border-bottom: none; }
.summary-item b { color: #1f2329; font-size: 16px; }
.sem-card { border-radius: 10px; border: 1px solid #edf0f5; margin-bottom: 12px; }
.sem-head { display: flex; flex-wrap: wrap; align-items: center; justify-content: space-between; gap: 8px; }
.sem-name { font-weight: 600; }
.sem-stats { display: flex; flex-wrap: wrap; gap: 16px; color: #6b7280; font-size: 13px; }
.sem-stats b { color: #2f6bff; }
</style>
