<template>
  <div class="page">
    <div class="page-head">
      <h2 class="page-title">成绩查询</h2>
      <span class="muted">仅显示已审核通过并发布的成绩</span>
    </div>
    <div class="filter-bar">
      <el-select v-model="semesterId" placeholder="全部学期" clearable @change="load">
        <el-option v-for="s in semesters" :key="s.semesterId" :label="s.semesterName" :value="s.semesterId" />
      </el-select>
    </div>

    <el-row :gutter="12" class="mb12">
      <el-col v-for="c in cards" :key="c.title" :xs="12" :md="6">
        <StatCard v-bind="c" />
      </el-col>
    </el-row>

    <el-card shadow="never">
      <el-table :data="list" v-loading="loading" empty-text="暂无已发布成绩">
        <el-table-column prop="semesterName" label="学期" min-width="150" show-overflow-tooltip />
        <el-table-column prop="courseCode" label="课程编号" width="100" />
        <el-table-column prop="courseName" label="课程名称" min-width="140" show-overflow-tooltip />
        <el-table-column prop="courseType" label="性质" width="70" align="center" />
        <el-table-column prop="credit" label="学分" width="60" align="center" />
        <el-table-column prop="teacherName" label="教师" width="86" />
        <el-table-column prop="usualScore" label="平时" width="68" align="center" />
        <el-table-column prop="midtermScore" label="期中" width="68" align="center" />
        <el-table-column prop="finalScore" label="期末" width="68" align="center" />
        <el-table-column prop="totalScore" label="总评" width="72" align="center">
          <template #default="{ row }">
            <b :class="Number(row.totalScore) < 60 ? 'text-danger' : 'text-success'">{{ fixed(row.totalScore, 1) }}</b>
          </template>
        </el-table-column>
        <el-table-column prop="gradePoint" label="绩点" width="68" align="center">
          <template #default="{ row }">{{ fixed(row.gradePoint, 2) }}</template>
        </el-table-column>
        <el-table-column label="结论" width="76" align="center">
          <template #default="{ row }">
            <el-tag size="small" :type="Number(row.totalScore) >= 60 ? 'success' : 'danger'">{{ Number(row.totalScore) >= 60 ? '通过' : '不及格' }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getSemesters } from '@/api/base'
import { getMyGrades } from '@/api/grade'
import { fixed } from '@/utils/format'
import StatCard from '@/components/StatCard.vue'

const semesters = ref([])
const semesterId = ref(null)
const list = ref([])
const loading = ref(false)

const cards = computed(() => {
  const passed = list.value.filter((i) => Number(i.totalScore) >= 60)
  const creditSum = list.value.reduce((s, i) => s + Number(i.credit || 0), 0)
  const passedCredit = passed.reduce((s, i) => s + Number(i.credit || 0), 0)
  const weighted = creditSum > 0 ? list.value.reduce((s, i) => s + Number(i.totalScore || 0) * Number(i.credit || 0), 0) / creditSum : 0
  const gpa = creditSum > 0 ? list.value.reduce((s, i) => s + Number(i.gradePoint || 0) * Number(i.credit || 0), 0) / creditSum : 0
  return [
    { title: '课程数', value: list.value.length, icon: 'Document', color: '#2f6bff' },
    { title: '已获学分', value: `${passedCredit.toFixed(1)} / ${creditSum.toFixed(1)}`, icon: 'Collection', color: '#22c55e', hint: `不及格 ${list.value.length - passed.length} 门` },
    { title: '加权平均分', value: weighted ? weighted.toFixed(2) : '-', icon: 'DataLine', color: '#f59e0b' },
    { title: '平均绩点', value: gpa ? gpa.toFixed(2) : '-', icon: 'Medal', color: '#8b5cf6' }
  ]
})

async function load() {
  loading.value = true
  try { list.value = (await getMyGrades({ semesterId: semesterId.value || undefined })) || [] } finally { loading.value = false }
}
onMounted(async () => {
  semesters.value = (await getSemesters()) || []
  load()
})
</script>

<style scoped>
.mb12 { margin-bottom: 12px; }
</style>
