<template>
  <div class="page">
    <div class="page-head">
      <h2 class="page-title">我的教学班</h2>
    </div>
    <div class="filter-bar">
      <el-select v-model="semesterId" placeholder="全部学期" clearable style="width: 220px" @change="reload">
        <el-option v-for="s in semesters" :key="s.semesterId" :label="s.semesterName" :value="s.semesterId" />
      </el-select>
      <el-input v-model.trim="keyword" placeholder="教学班编号 / 课程名" clearable style="width: 220px" @keyup.enter="reload" @clear="reload" />
      <el-button type="primary" @click="reload">查询</el-button>
    </div>
    <el-card shadow="never">
      <el-table :data="list" v-loading="loading" size="small">
        <el-table-column prop="tcCode" label="教学班编号" width="175" />
        <el-table-column label="课程" min-width="150">
          <template #default="{ row }">
            <div>{{ row.courseName }}</div>
            <div class="sub">{{ row.courseCode }} · {{ row.credit }}学分 · {{ row.courseType }}</div>
          </template>
        </el-table-column>
        <el-table-column prop="semesterName" label="学期" min-width="155" show-overflow-tooltip />
        <el-table-column prop="schedule" label="上课时间地点" min-width="150" />
        <el-table-column label="人数" width="80" align="center">
          <template #default="{ row }">{{ row.enrolledCount }}/{{ row.capacity }}</template>
        </el-table-column>
        <el-table-column label="比例(平/中/末)" width="130" align="center">
          <template #default="{ row }">{{ Math.round(row.usualRatio * 100) }}/{{ Math.round(row.midtermRatio * 100) }}/{{ Math.round(row.finalRatio * 100) }}%</template>
        </el-table-column>
        <el-table-column label="状态" width="85" align="center">
          <template #default="{ row }">
            <el-tag size="small" :type="row.status === 1 ? 'success' : (row.status === 3 ? 'danger' : 'info')">
              {{ row.status === 1 ? '进行中' : (row.status === 3 ? '已停课' : '已结课') }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="210" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="router.push(`/grade/entry/${row.tcId}`)">成绩录入</el-button>
            <el-button link @click="showRoster(row)">名单</el-button>
            <el-button link @click="router.push(`/stats/teaching-class/${row.tcId}`)">统计</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pager">
        <el-pagination background layout="total, prev, pager, next" :total="total" :page-size="size" v-model:current-page="page" @current-change="load" />
      </div>
    </el-card>

    <el-dialog v-model="rosterVisible" :title="rosterTitle" width="640px" destroy-on-close>
      <el-table :data="roster" v-loading="rosterLoading" size="small" max-height="440">
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="studentNo" label="学号" width="120" />
        <el-table-column prop="realName" label="姓名" width="100" />
        <el-table-column prop="className" label="班级" min-width="180" show-overflow-tooltip />
        <el-table-column prop="gender" label="性别" width="60" align="center" />
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getSemesters, getTeachingClasses, getTeachingClassStudents } from '@/api/base'

const router = useRouter()
const semesters = ref([])
const semesterId = ref(null)
const keyword = ref('')
const list = ref([])
const total = ref(0)
const page = ref(1)
const size = 10
const loading = ref(false)

const rosterVisible = ref(false)
const rosterLoading = ref(false)
const roster = ref([])
const rosterTitle = ref('')

async function load() {
  loading.value = true
  try {
    const res = await getTeachingClasses({
      semesterId: semesterId.value || undefined,
      keyword: keyword.value || undefined,
      page: page.value, size
    })
    list.value = res.records || []
    total.value = res.total || 0
  } finally { loading.value = false }
}
function reload() { page.value = 1; load() }

async function showRoster(row) {
  rosterTitle.value = `${row.courseName}（${row.tcCode}）学生名单`
  rosterVisible.value = true
  rosterLoading.value = true
  try { roster.value = await getTeachingClassStudents(row.tcId) } finally { rosterLoading.value = false }
}

onMounted(async () => {
  semesters.value = (await getSemesters()) || []
  load()
})
</script>

<style scoped>
.sub { font-size: 12px; color: #94a3b8; margin-top: 2px; }
</style>
