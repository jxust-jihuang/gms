<template>
  <div class="page">
    <div class="page-head">
      <h2 class="page-title">选课中心</h2>
    </div>
    <div class="filter-bar">
      <el-select v-model="semesterId" placeholder="选择学期" @change="load">
        <el-option v-for="s in semesters" :key="s.semesterId" :label="s.semesterName + (s.isCurrent === 1 ? '（当前）' : '')" :value="s.semesterId" />
      </el-select>
      <el-input v-model.trim="keyword" placeholder="课程名称 / 教师" clearable />
    </div>
    <el-card shadow="never">
      <el-table :data="filtered" v-loading="loading" size="small" empty-text="该学期暂无可选教学班">
        <el-table-column prop="courseCode" label="课程编号" width="100" />
        <el-table-column prop="courseName" label="课程名称" min-width="140" show-overflow-tooltip />
        <el-table-column prop="courseType" label="性质" width="70" align="center" />
        <el-table-column prop="credit" label="学分" width="60" align="center" />
        <el-table-column prop="teacherName" label="教师" width="90" />
        <el-table-column prop="schedule" label="上课时间地点" min-width="140" show-overflow-tooltip />
        <el-table-column label="已选/容量" width="96" align="center">
          <template #default="{ row }">{{ row.enrolledCount }} / {{ row.capacity }}</template>
        </el-table-column>
        <el-table-column label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.enrollStatus === 1" size="small" type="success">已选</el-tag>
            <el-tag v-else-if="row.enrolledCount >= row.capacity" size="small" type="info">已满</el-tag>
            <el-tag v-else size="small" type="primary">可选</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="110" align="center" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.enrollStatus !== 1 && row.enrolledCount < row.capacity"
              type="primary" size="small" :loading="busyId === row.tcId"
              @click="enroll(row)"
            >选课</el-button>
            <span v-else class="muted">—</span>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getSemesters } from '@/api/base'
import { getAvailableClasses, enrollClass } from '@/api/enrollment'

const semesters = ref([])
const semesterId = ref(null)
const keyword = ref('')
const list = ref([])
const loading = ref(false)
const busyId = ref(null)

const filtered = computed(() => {
  const k = keyword.value.trim()
  if (!k) return list.value
  return list.value.filter((i) => (i.courseName || '').includes(k) || (i.teacherName || '').includes(k) || (i.courseCode || '').includes(k.toUpperCase()))
})

async function load() {
  loading.value = true
  try {
    list.value = (await getAvailableClasses({ semesterId: semesterId.value || undefined })) || []
  } finally { loading.value = false }
}

async function enroll(row) {
  try {
    await ElMessageBox.confirm(`确定选择“${row.courseName}”（${row.teacherName}）吗？`, '选课确认', { type: 'info' })
  } catch (e) { return }
  busyId.value = row.tcId
  try {
    await enrollClass(row.tcId)
    ElMessage.success('选课成功')
    load()
  } finally { busyId.value = null }
}

onMounted(async () => {
  semesters.value = (await getSemesters()) || []
  const current = semesters.value.find((s) => s.isCurrent === 1)
  semesterId.value = current ? current.semesterId : (semesters.value[0] && semesters.value[0].semesterId)
  load()
})
</script>
