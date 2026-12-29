<template>
  <div class="page">
    <div class="page-head">
      <h2 class="page-title">我的课表</h2>
      <div class="head-right">
        <el-select v-model="semesterId" placeholder="选择学期" style="width: 240px" @change="load">
          <el-option v-for="s in semesters" :key="s.semesterId" :label="s.semesterName" :value="s.semesterId" />
        </el-select>
      </div>
    </div>
    <div class="summary-bar">
      <span>本学期已排 <b>{{ courseCount }}</b> 门课程</span>
      <span class="sep">|</span>
      <span>每周共 <b>{{ weeklyPeriods }}</b> 节次课</span>
      <span class="muted">（点击课程块可查看教学班编号与完整安排）</span>
    </div>
    <el-card shadow="never" v-loading="loading">
      <Timetable :items="items" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import Timetable from '@/components/Timetable.vue'
import { getSemesters } from '@/api/base'
import { getMySchedule } from '@/api/teachRun'

const semesters = ref([])
const semesterId = ref(null)
const items = ref([])
const loading = ref(false)

const courseCount = computed(() => new Set(items.value.map((i) => i.tcId)).size)
const weeklyPeriods = computed(() => items.value.reduce((acc, i) => acc + ((i.endPeriod || i.startPeriod) - i.startPeriod + 1), 0))

async function load() {
  loading.value = true
  try {
    items.value = (await getMySchedule({ semesterId: semesterId.value || undefined })) || []
  } finally { loading.value = false }
}

onMounted(async () => {
  semesters.value = (await getSemesters()) || []
  const cur = semesters.value.find((s) => s.isCurrent === 1) || semesters.value[0]
  if (cur) semesterId.value = cur.semesterId
  load()
})
</script>

<style scoped>
.head-right { display: flex; gap: 8px; }
.summary-bar {
  margin-bottom: 12px;
  font-size: 13px;
  color: #475569;
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 10px;
}
.sep { color: #cbd5e1; }
.muted { color: #94a3b8; font-size: 12px; }
@media (max-width: 767px) {
  .head-right, .head-right .el-select { width: 100%; }
}
</style>
