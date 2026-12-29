<template>
  <div class="page">
    <div class="page-head">
      <h2 class="page-title">我的选课</h2>
      <span class="muted">成绩提交前可以退选，退选后名额立即释放</span>
    </div>
    <div class="filter-bar">
      <el-select v-model="semesterId" placeholder="全部学期" clearable @change="load">
        <el-option v-for="s in semesters" :key="s.semesterId" :label="s.semesterName" :value="s.semesterId" />
      </el-select>
    </div>
    <el-card shadow="never">
      <el-table :data="list" v-loading="loading" size="small" empty-text="暂无选课记录">
        <el-table-column prop="courseName" label="课程名称" min-width="140" show-overflow-tooltip />
        <el-table-column prop="courseType" label="性质" width="70" align="center" />
        <el-table-column prop="credit" label="学分" width="60" align="center" />
        <el-table-column prop="teacherName" label="教师" width="90" />
        <el-table-column prop="schedule" label="上课时间地点" min-width="140" show-overflow-tooltip />
        <el-table-column prop="semesterName" label="学期" min-width="150" show-overflow-tooltip />
        <el-table-column label="选课时间" width="140">
          <template #default="{ row }">{{ formatDate(row.enrolledAt, true) }}</template>
        </el-table-column>
        <el-table-column label="成绩" width="110" align="center">
          <template #default="{ row }">
            <template v-if="row.gradeStatus === 'APPROVED'">
              <span :class="{ 'text-danger': Number(row.totalScore) < 60 }">{{ fixed(row.totalScore, 1) }}</span>
              <span class="muted"> / {{ fixed(row.gradePoint, 2) }}</span>
            </template>
            <span v-else class="muted">未发布</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag size="small" :type="row.enrollStatus === 1 ? 'success' : 'info'">{{ row.enrollStatus === 1 ? '在选' : '已退选' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="90" align="center" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.enrollStatus === 1" link type="danger" @click="drop(row)">退选</el-button>
            <span v-else class="muted">—</span>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getSemesters } from '@/api/base'
import { getMyEnrollments, dropEnrollment } from '@/api/enrollment'
import { formatDate, fixed } from '@/utils/format'

const semesters = ref([])
const semesterId = ref(null)
const list = ref([])
const loading = ref(false)

async function load() {
  loading.value = true
  try { list.value = (await getMyEnrollments({ semesterId: semesterId.value || undefined })) || [] } finally { loading.value = false }
}
async function drop(row) {
  try {
    await ElMessageBox.confirm(`确定退选“${row.courseName}”吗？`, '退选确认', { type: 'warning' })
    await dropEnrollment(row.enrollId)
    ElMessage.success('退选成功')
    load()
  } catch (e) { /* 取消或后端拦截 */ }
}
onMounted(async () => {
  semesters.value = (await getSemesters()) || []
  const current = semesters.value.find((s) => s.isCurrent === 1)
  semesterId.value = current ? current.semesterId : null
  load()
})
</script>
