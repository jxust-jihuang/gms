<template>
  <div class="page">
    <div class="page-head">
      <h2 class="page-title">统计概览</h2>
      <el-button @click="loadOverview" :loading="loading"><el-icon><Refresh /></el-icon>刷新</el-button>
    </div>

    <el-row :gutter="12" class="mb12">
      <el-col v-for="c in cards" :key="c.title" :xs="12" :sm="8" :md="6" :lg="3"><StatCard v-bind="c" /></el-col>
    </el-row>

    <!-- 学期成绩分析 -->
    <el-card shadow="never" class="mb12">
      <template #header>
        <div class="card-head">
          <span class="card-title">学期成绩分析</span>
          <el-select v-model="semesterId" style="width: 220px" @change="loadSemester">
            <el-option v-for="s in semesters" :key="s.semesterId" :label="s.semesterName" :value="s.semesterId" />
          </el-select>
        </div>
      </template>
      <el-row :gutter="12" v-if="semStats.semesterId">
        <el-col :xs="12" :md="4"><div class="mini"><span>教学班数</span><b>{{ semStats.tcCount }}</b></div></el-col>
        <el-col :xs="12" :md="4"><div class="mini"><span>已出成绩班级</span><b>{{ semStats.gradedTcCount }}</b></div></el-col>
        <el-col :xs="12" :md="4"><div class="mini"><span>参考人次</span><b>{{ semStats.studentCount }}</b></div></el-col>
        <el-col :xs="12" :md="4"><div class="mini"><span>平均分</span><b>{{ fixed(semStats.avgScore, 2) }}</b></div></el-col>
        <el-col :xs="12" :md="4"><div class="mini"><span>及格率</span><b>{{ fixed(semStats.passRate, 2) }}%</b></div></el-col>
        <el-col :xs="12" :md="4"><div class="mini"><span>优秀率</span><b>{{ fixed(semStats.excellentRate, 2) }}%</b></div></el-col>
      </el-row>
      <el-empty v-else description="该学期暂无统计数据" :image-size="70" />
    </el-card>

    <!-- 班级排名 -->
    <el-card shadow="never">
      <template #header>
        <div class="card-head">
          <span class="card-title">班级加权平均分排名</span>
          <div class="filter-inline">
            <el-select v-model="rankSemesterId" style="width: 220px" @change="loadRanking">
              <el-option label="全部学期（累计）" value="" />
              <el-option v-for="s in semesters" :key="s.semesterId" :label="s.semesterName" :value="s.semesterId" />
            </el-select>
            <el-select v-model="classId" filterable placeholder="请选择班级" style="width: 240px" @change="loadRanking">
              <el-option v-for="c in classes" :key="c.classId" :label="c.className" :value="c.classId" />
            </el-select>
          </div>
        </div>
      </template>
      <div class="rank-hint">统计范围：{{ rankSemesterLabel }} · 仅统计已审核通过的成绩，该范围无成绩的学生显示为 -</div>
      <el-table :data="ranking" v-loading="rankLoading" size="small" empty-text="请选择班级查看排名；若切换了学期，当前范围可能暂无已审核成绩">
        <el-table-column prop="rankNo" label="排名" width="70" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.rankNo <= 3" size="small" :type="row.rankNo === 1 ? 'danger' : row.rankNo === 2 ? 'warning' : 'success'">{{ row.rankNo }}</el-tag>
            <span v-else>{{ row.rankNo }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="studentNo" label="学号" width="120" />
        <el-table-column prop="studentName" label="姓名" width="100" />
        <el-table-column prop="weightedScore" label="加权平均分" width="110" align="center">
          <template #default="{ row }">{{ fixed(row.weightedScore, 2) }}</template>
        </el-table-column>
        <el-table-column prop="avgGpa" label="平均绩点" width="100" align="center">
          <template #default="{ row }">{{ fixed(row.avgGpa, 2) }}</template>
        </el-table-column>
        <el-table-column prop="totalCredit" label="已修学分" width="100" align="center">
          <template #default="{ row }">{{ fixed(row.totalCredit, 1) }}</template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getOverview, getSemesterStats, getClassRanking } from '@/api/stats'
import { getSemesters, getClasses } from '@/api/base'
import { fixed } from '@/utils/format'
import StatCard from '@/components/StatCard.vue'

const loading = ref(false)
const overview = ref({})
const semesters = ref([])
const semesterId = ref(null)
const semStats = ref({})
const classes = ref([])
const classId = ref(null)
const rankSemesterId = ref('')
const rankSemesterLabel = computed(() => {
  if (!rankSemesterId.value) return '全部学期（累计）'
  const found = semesters.value.find((s) => s.semesterId === rankSemesterId.value)
  return found ? found.semesterName : ''
})
const ranking = ref([])
const rankLoading = ref(false)

const cards = computed(() => {
  const o = overview.value
  return [
    { title: '学生', value: o.students ?? 0, icon: 'Avatar', color: '#2f6bff' },
    { title: '教师', value: o.teachers ?? 0, icon: 'Briefcase', color: '#13a8a8' },
    { title: '课程', value: o.courses ?? 0, icon: 'Reading', color: '#f59e0b' },
    { title: '教学班', value: o.teachingClasses ?? 0, icon: 'Notebook', color: '#8b5cf6' },
    { title: '当前学期教学班', value: o.currentClasses ?? 0, icon: 'Calendar', color: '#22c55e' },
    { title: '待审核教学班', value: o.pendingClasses ?? 0, icon: 'Finished', color: '#ef4444' }
  ]
})

async function loadOverview() {
  loading.value = true
  try { overview.value = (await getOverview()) || {} } finally { loading.value = false }
}
async function loadSemester() {
  if (!semesterId.value) return
  semStats.value = (await getSemesterStats(semesterId.value)) || {}
}
async function loadRanking() {
  if (!classId.value) return
  rankLoading.value = true
  try { ranking.value = (await getClassRanking(classId.value, { semesterId: rankSemesterId.value || undefined })) || [] } finally { rankLoading.value = false }
}
onMounted(async () => {
  loadOverview()
  const [semis, cls] = await Promise.all([getSemesters(), getClasses()])
  semesters.value = semis || []
  classes.value = cls || []
  const current = semesters.value.find((s) => s.isCurrent === 1)
  semesterId.value = current ? current.semesterId : (semesters.value[0] && semesters.value[0].semesterId)
  loadSemester()
})
</script>

<style scoped>
.mb12 { margin-bottom: 12px; }
.card-head { display: flex; flex-wrap: wrap; align-items: center; justify-content: space-between; gap: 8px; }
.card-title { font-size: 15px; font-weight: 600; }
.filter-inline { display: flex; flex-wrap: wrap; gap: 8px; }
.rank-hint { font-size: 12px; color: #6b7280; margin-bottom: 10px; }
.mini { display: flex; flex-direction: column; gap: 6px; padding: 12px; border-radius: 8px; background: #f6f8fc; margin-bottom: 8px; }
.mini span { color: #6b7280; font-size: 12px; }
.mini b { font-size: 20px; }
</style>
