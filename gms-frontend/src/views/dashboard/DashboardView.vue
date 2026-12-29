<template>
  <div class="page dashboard">
    <!-- ==================== 管理员工作台 ==================== -->
    <template v-if="store.isAdmin">
      <el-card shadow="never" class="welcome">
        <div class="welcome-inner">
          <div>
            <div class="welcome-title">上午好，{{ store.realName }}！</div>
            <div class="welcome-sub" v-if="overview.currentSemester">
              当前学期：{{ overview.currentSemester.semesterName }}（{{ overview.currentSemester.startDate }} 至 {{ overview.currentSemester.endDate }}）
            </div>
          </div>
          <div class="welcome-actions">
            <el-button type="primary" @click="router.push('/grade/review')">
              <el-icon><Finished /></el-icon>待审核（{{ overview.pendingClasses || 0 }}）
            </el-button>
            <el-button @click="router.push('/stats/overview')">查看统计</el-button>
          </div>
        </div>
      </el-card>

      <el-row :gutter="12" class="mt12">
        <el-col v-for="c in adminCards" :key="c.title" :xs="12" :sm="8" :md="6" :lg="3">
          <StatCard v-bind="c" />
        </el-col>
      </el-row>

      <el-row :gutter="12" class="mt12">
        <el-col :xs="24" :lg="16">
          <el-card shadow="never" class="panel">
            <template #header>
              <div class="panel-head">
                <span class="panel-title">待审核教学班</span>
                <el-button link type="primary" @click="router.push('/grade/review')">全部</el-button>
              </div>
            </template>
            <el-table :data="pendingList" v-loading="loading" size="small" empty-text="暂无待审核的教学班">
              <el-table-column prop="courseName" label="课程" min-width="120" show-overflow-tooltip />
              <el-table-column prop="tcCode" label="教学班编号" min-width="150" />
              <el-table-column prop="teacherName" label="任课教师" width="90" />
              <el-table-column prop="studentCount" label="人数" width="64" align="center" />
              <el-table-column label="提交时间" width="140">
                <template #default="{ row }">{{ formatDate(row.submittedAt, true) }}</template>
              </el-table-column>
              <el-table-column label="操作" width="80" align="center">
                <template #default>
                  <el-button link type="primary" @click="router.push('/grade/review')">去审核</el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </el-col>
        <el-col :xs="24" :lg="8">
          <el-card shadow="never" class="panel">
            <template #header><span class="panel-title">快捷入口</span></template>
            <div class="quick-grid">
              <div v-for="q in quickLinks" :key="q.path" class="quick-item" @click="router.push(q.path)">
                <el-icon :size="22" :style="{ color: q.color }"><component :is="q.icon" /></el-icon>
                <span>{{ q.title }}</span>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </template>

    <!-- ==================== 教师工作台 ==================== -->
    <template v-else-if="store.isTeacher">
      <el-card shadow="never" class="welcome">
        <div class="welcome-inner">
          <div>
            <div class="welcome-title">您好，{{ store.realName || store.username }} 老师！</div>
            <div class="welcome-sub">以下为您承担的教学班，可进入成绩录入、导出或查看成绩统计</div>
          </div>
          <el-button @click="loadTeacher" :loading="loading"><el-icon><Refresh /></el-icon>刷新</el-button>
        </div>
      </el-card>

      <el-row :gutter="12" class="mt12">
        <el-col v-for="c in teacherCards" :key="c.title" :xs="12" :md="6">
          <StatCard v-bind="c" />
        </el-col>
      </el-row>

      <el-card shadow="never" class="panel mt12">
        <template #header>
          <div class="panel-head">
            <span class="panel-title">我的教学班</span>
            <span class="muted">成绩提交后即锁定，管理员驳回后可修改并重新提交</span>
          </div>
        </template>
        <el-table :data="tcs" v-loading="loading" empty-text="暂无教学班">
          <el-table-column prop="tcCode" label="教学班编号" min-width="160" />
          <el-table-column prop="courseName" label="课程" min-width="130" />
          <el-table-column prop="semesterName" label="学期" min-width="160" />
          <el-table-column prop="schedule" label="上课时间地点" min-width="150" />
          <el-table-column label="选课/容量" width="96" align="center">
            <template #default="{ row }">{{ row.enrolledCount }} / {{ row.capacity }}</template>
          </el-table-column>
          <el-table-column label="成绩比例" min-width="140">
            <template #default="{ row }">
              {{ ratioText(row.usualRatio) }} / {{ ratioText(row.midtermRatio) }} / {{ ratioText(row.finalRatio) }}
            </template>
          </el-table-column>
          <el-table-column label="状态" width="84" align="center">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">{{ row.status === 1 ? '进行中' : '已结课' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="230" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" link @click="router.push(`/grade/entry/${row.tcId}`)">录入成绩</el-button>
              <el-button link @click="router.push(`/stats/teaching-class/${row.tcId}`)">统计</el-button>
              <el-button link @click="showRoster(row)">名单</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>

      <el-dialog v-model="rosterVisible" :title="rosterTitle" width="640px" destroy-on-close>
        <el-table :data="roster" v-loading="rosterLoading" size="small" max-height="420">
          <el-table-column prop="studentNo" label="学号" width="120" />
          <el-table-column prop="realName" label="姓名" width="90" />
          <el-table-column prop="className" label="班级" min-width="180" show-overflow-tooltip />
          <el-table-column prop="gender" label="性别" width="60" align="center" />
        </el-table>
      </el-dialog>
    </template>

    <!-- ==================== 学生工作台 ==================== -->
    <template v-else>
      <el-card shadow="never" class="welcome">
        <div class="welcome-inner">
          <div>
            <div class="welcome-title">同学你好，{{ store.realName || store.username }}！</div>
            <div class="welcome-sub" v-if="currentSemester">当前学期：{{ currentSemester.semesterName }}，记得在规定时间内完成选课并查看成绩</div>
          </div>
          <div class="welcome-actions">
            <el-button type="primary" @click="router.push('/enrollment/center')">去选课</el-button>
            <el-button @click="router.push('/grade/query')">查成绩</el-button>
          </div>
        </div>
      </el-card>

      <el-row :gutter="12" class="mt12">
        <el-col v-for="c in studentCards" :key="c.title" :xs="12" :md="6">
          <StatCard v-bind="c" />
        </el-col>
      </el-row>

      <el-row :gutter="12" class="mt12">
        <el-col :xs="24" :lg="14">
          <ChartCard title="各学期平均绩点趋势" :option="gpaChartOption" :height="280" />
        </el-col>
        <el-col :xs="24" :lg="10">
          <el-card shadow="never" class="panel">
            <template #header>
              <div class="panel-head">
                <span class="panel-title">最近发布的成绩</span>
                <el-button link type="primary" @click="router.push('/grade/query')">全部</el-button>
              </div>
            </template>
            <el-table :data="recentGrades" v-loading="loading" size="small" empty-text="暂无已发布成绩">
              <el-table-column prop="courseName" label="课程" min-width="110" show-overflow-tooltip />
              <el-table-column prop="credit" label="学分" width="56" align="center" />
              <el-table-column prop="totalScore" label="总评" width="64" align="center">
                <template #default="{ row }">
                  <span :class="{ 'text-danger': Number(row.totalScore) < 60 }">{{ fixed(row.totalScore, 1) }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="gradePoint" label="绩点" width="64" align="center">
                <template #default="{ row }">{{ fixed(row.gradePoint, 2) }}</template>
              </el-table-column>
            </el-table>
          </el-card>
        </el-col>
      </el-row>
    </template>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { getOverview, getTeachingClassStats } from '@/api/stats'
import {
  getTeachingClasses,
  getTeachingClassStudents,
  getSemesters
} from '@/api/base'
import { getMyGpa, getMyGrades } from '@/api/grade'
import { getMyEnrollments } from '@/api/enrollment'
import { formatDate, fixed, ratioText } from '@/utils/format'
import StatCard from '@/components/StatCard.vue'
import ChartCard from '@/components/ChartCard.vue'

const router = useRouter()
const store = useUserStore()
const loading = ref(false)

// ---------------- 管理员 ----------------
const overview = ref({})
const pendingList = ref([])
const quickLinks = [
  { title: '用户管理', path: '/system/users', icon: 'UserFilled', color: '#2f6bff' },
  { title: '学生管理', path: '/base/students', icon: 'Avatar', color: '#13a8a8' },
  { title: '教学班管理', path: '/course/teaching-classes', icon: 'Notebook', color: '#f59e0b' },
  { title: '成绩审核', path: '/grade/review', icon: 'Finished', color: '#ef4444' },
  { title: '统计概览', path: '/stats/overview', icon: 'DataAnalysis', color: '#8b5cf6' },
  { title: '学期管理', path: '/base/semesters', icon: 'Calendar', color: '#22c55e' }
]

const adminCards = computed(() => {
  const o = overview.value
  return [
    { title: '学院', value: o.colleges ?? 0, icon: 'OfficeBuilding', color: '#2f6bff' },
    { title: '专业', value: o.majors ?? 0, icon: 'Collection', color: '#13a8a8' },
    { title: '班级', value: o.classes ?? 0, icon: 'Postcard', color: '#8b5cf6' },
    { title: '学生', value: o.students ?? 0, icon: 'Avatar', color: '#22c55e' },
    { title: '教师', value: o.teachers ?? 0, icon: 'Briefcase', color: '#f59e0b' },
    { title: '课程', value: o.courses ?? 0, icon: 'Reading', color: '#0ea5e9' },
    { title: '教学班', value: o.teachingClasses ?? 0, icon: 'Notebook', color: '#6366f1', hint: `当前学期 ${o.currentClasses ?? 0} 个` },
    { title: '待审核教学班', value: o.pendingClasses ?? 0, icon: 'Finished', color: '#ef4444', hint: '成绩提交后等待审核' }
  ]
})

async function loadAdmin() {
  loading.value = true
  try {
    const [o, pending] = await Promise.all([
      getOverview(),
      import('@/api/grade').then((m) => m.getPendingReviews({ page: 1, size: 5 }))
    ])
    overview.value = o || {}
    pendingList.value = (pending && pending.records) || []
  } finally {
    loading.value = false
  }
}

// ---------------- 教师 ----------------
const tcs = ref([])
const rosterVisible = ref(false)
const rosterLoading = ref(false)
const roster = ref([])
const rosterTitle = ref('')

const teacherCards = computed(() => {
  const current = tcs.value.filter((t) => t.status === 1)
  const finished = tcs.value.filter((t) => t.status !== 1)
  const studentCount = current.value.reduce((sum, t) => sum + (t.enrolledCount || 0), 0)
  return [
    { title: '承担教学班', value: tcs.value.length, icon: 'Notebook', color: '#2f6bff' },
    { title: '当前学期教学班', value: current.length, icon: 'Calendar', color: '#22c55e' },
    { title: '当前在选学生', value: studentCount, icon: 'Avatar', color: '#f59e0b' },
    { title: '已结课教学班', value: finished.length, icon: 'Finished', color: '#8b5cf6' }
  ]
})

async function loadTeacher() {
  loading.value = true
  try {
    const res = await getTeachingClasses({ page: 1, size: 100 })
    tcs.value = (res && res.records) || []
  } finally {
    loading.value = false
  }
}

async function showRoster(row) {
  rosterTitle.value = `${row.courseName}（${row.tcCode}）学生名单`
  rosterVisible.value = true
  rosterLoading.value = true
  try {
    roster.value = await getTeachingClassStudents(row.tcId)
  } finally {
    rosterLoading.value = false
  }
}

// ---------------- 学生 ----------------
const semesters = ref([])
const gpas = ref([])
const myGrades = ref([])
const currentEnrolls = ref([])

const currentSemester = computed(() => semesters.value.find((s) => s.isCurrent === 1))
const recentGrades = computed(() => myGrades.value.slice(0, 6))

const studentCards = computed(() => {
  const g = gpas.value
  const totalCredit = g.reduce((sum, i) => sum + Number(i.totalCredit || 0), 0)
  const weighted = totalCredit > 0
    ? g.reduce((sum, i) => sum + Number(i.avgGpa || 0) * Number(i.totalCredit || 0), 0) / totalCredit
    : 0
  return [
    { title: '平均绩点', value: weighted ? weighted.toFixed(2) : '0.00', icon: 'Medal', color: '#2f6bff' },
    { title: '已修学分', value: totalCredit.toFixed(1), icon: 'Collection', color: '#22c55e' },
    { title: '已发布课程', value: myGrades.value.length, icon: 'Document', color: '#f59e0b' },
    { title: '当前学期选课', value: currentEnrolls.value.filter((e) => e.enrollStatus === 1).length, icon: 'ShoppingCart', color: '#8b5cf6' }
  ]
})

const gpaChartOption = computed(() => {
  const list = gpas.value
  return {
    tooltip: { trigger: 'axis' },
    grid: { left: 40, right: 20, top: 30, bottom: 40 },
    xAxis: {
      type: 'category',
      data: list.map((i) => (i.semesterName || '').replace('学年', '\n').split('\n')[0]),
      axisLabel: { interval: 0, fontSize: 11 }
    },
    yAxis: { type: 'value', name: '绩点', min: 0, max: 5 },
    series: [{
      type: 'line',
      smooth: true,
      symbolSize: 8,
      data: list.map((i) => Number(i.avgGpa || 0)),
      itemStyle: { color: '#2f6bff' },
      areaStyle: { color: 'rgba(47,107,255,0.12)' },
      label: { show: true, position: 'top', formatter: (p) => Number(p.value).toFixed(2) }
    }]
  }
})

async function loadStudent() {
  loading.value = true
  try {
    const [semis, gpaList, grades] = await Promise.all([getSemesters(), getMyGpa(), getMyGrades()])
    semesters.value = semis || []
    gpas.value = gpaList || []
    myGrades.value = grades || []
    if (currentSemester.value) {
      currentEnrolls.value = (await getMyEnrollments({ semesterId: currentSemester.value.semesterId })) || []
    }
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  if (store.isAdmin) loadAdmin()
  else if (store.isTeacher) loadTeacher()
  else loadStudent()
})
</script>

<style scoped>
.welcome {
  border-radius: 12px;
  border: none;
  background: linear-gradient(120deg, #2f6bff, #4f8bff);
  color: #fff;
}

.welcome :deep(.el-card__body) {
  padding: 18px 20px;
}

.welcome-inner {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.welcome-title {
  font-size: 20px;
  font-weight: 700;
  margin-bottom: 6px;
}

.welcome-sub {
  opacity: 0.88;
  font-size: 13px;
}

.welcome-actions {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.mt12 {
  margin-top: 12px;
}

.panel {
  border-radius: 10px;
  border: 1px solid #edf0f5;
}

.panel-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
}

.panel-title {
  font-size: 15px;
  font-weight: 600;
}

.quick-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 10px;
}

.quick-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px;
  border-radius: 10px;
  background: #f6f8fc;
  cursor: pointer;
  transition: all 0.15s;
  font-size: 13px;
}

.quick-item:hover {
  background: #eaf1ff;
  transform: translateY(-1px);
}

@media (max-width: 767px) {
  .welcome-title {
    font-size: 17px;
  }
}
</style>