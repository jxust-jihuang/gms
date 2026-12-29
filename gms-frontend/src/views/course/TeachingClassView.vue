<template>
  <div class="page">
    <div class="page-head">
      <h2 class="page-title">教学班管理</h2>
      <el-button type="primary" @click="openEdit()">开设教学班</el-button>
    </div>
    <div class="filter-bar">
      <el-select v-model="semesterId" placeholder="全部学期" clearable @change="reload">
        <el-option v-for="s in semesters" :key="s.semesterId" :label="s.semesterName" :value="s.semesterId" />
      </el-select>
      <el-select v-model="teacherId" placeholder="全部教师" clearable filterable @change="reload">
        <el-option v-for="t in teachers" :key="t.teacherId" :label="t.realName" :value="t.teacherId" />
      </el-select>
      <el-input v-model.trim="keyword" placeholder="教学班编号 / 课程 / 教师" clearable @keyup.enter="reload" @clear="reload" />
      <el-button type="primary" @click="reload">查询</el-button>
    </div>
    <el-card shadow="never">
      <el-table :data="list" v-loading="loading" size="small">
        <el-table-column prop="tcCode" label="教学班编号" width="170" />
        <el-table-column prop="courseName" label="课程" min-width="120" show-overflow-tooltip />
        <el-table-column prop="teacherName" label="任课教师" width="90" />
        <el-table-column prop="semesterName" label="学期" min-width="150" show-overflow-tooltip />
        <el-table-column prop="schedule" label="上课时间地点" min-width="140" show-overflow-tooltip />
        <el-table-column label="选课/容量" width="90" align="center">
          <template #default="{ row }">{{ row.enrolledCount }} / {{ row.capacity }}</template>
        </el-table-column>
        <el-table-column label="比例(平时/期中/期末)" width="150" align="center">
          <template #default="{ row }">{{ ratioText(row.usualRatio) }}/{{ ratioText(row.midtermRatio) }}/{{ ratioText(row.finalRatio) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag size="small" :type="row.status === 1 ? 'success' : (row.status === 3 ? 'danger' : 'info')">{{ row.status === 1 ? '进行中' : (row.status === 3 ? '已停课' : '已结课') }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link @click="showRoster(row)">名单</el-button>
            <el-button link @click="router.push(`/stats/teaching-class/${row.tcId}`)">统计</el-button>
            <el-button link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pager">
        <el-pagination background layout="total, prev, pager, next" :total="total" :page-size="size" v-model:current-page="page" @current-change="load" />
      </div>
    </el-card>

    <el-dialog v-model="visible" :title="form.tcId ? '编辑教学班' : '开设教学班'" width="540px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="课程">
          <el-select v-model="form.courseId" filterable style="width: 100%">
            <el-option v-for="c in courses" :key="c.courseId" :label="`${c.courseCode} ${c.courseName}`" :value="c.courseId" />
          </el-select>
        </el-form-item>
        <el-form-item label="学期">
          <el-select v-model="form.semesterId" style="width: 100%">
            <el-option v-for="s in semesters" :key="s.semesterId" :label="s.semesterName" :value="s.semesterId" />
          </el-select>
        </el-form-item>
        <el-form-item label="任课教师">
          <el-select v-model="form.teacherId" filterable style="width: 100%">
            <el-option v-for="t in teachers" :key="t.teacherId" :label="`${t.teacherNo} ${t.realName}`" :value="t.teacherId" />
          </el-select>
        </el-form-item>
        <el-form-item label="容量"><el-input-number v-model="form.capacity" :min="1" :max="200" /></el-form-item>
        <el-form-item label="成绩比例(%)">
          <div class="ratio-row">
            <span>平时</span><el-input-number v-model="form.usual" :min="0" :max="100" :precision="0" size="small" />
            <span>期中</span><el-input-number v-model="form.midterm" :min="0" :max="100" :precision="0" size="small" />
            <span>期末</span><el-input-number v-model="form.final" :min="0" :max="100" :precision="0" size="small" />
            <span class="muted" :class="{ 'text-danger': sum !== 100 }">合计 {{ sum }}%</span>
          </div>
        </el-form-item>
                <el-form-item label="上课星期"><el-select v-model="form.dayOfWeek" clearable placeholder="选择星期" style="width: 100%"><el-option v-for="(n, i) in ['周一','周二','周三','周四','周五','周六','周日']" :key="i + 1" :label="n" :value="i + 1" /></el-select></el-form-item>
        <el-form-item label="上课节次">
          <div class="ratio-row">
            <el-select v-model="form.startPeriod" placeholder="开始" style="width: 42%"><el-option v-for="p in 12" :key="p" :label="`第 ${p} 节`" :value="p" /></el-select>
            <span>至</span>
            <el-select v-model="form.endPeriod" placeholder="结束" style="width: 42%"><el-option v-for="p in 12" :key="p" :label="`第 ${p} 节`" :value="p" /></el-select>
          </div>
        </el-form-item>
        <el-form-item label="上课教室"><el-input v-model.trim="form.room" placeholder="如 教1-302" maxlength="32" /></el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status"><el-radio :value="1">进行中</el-radio><el-radio :value="2">已结课</el-radio><el-radio :value="3">已停课</el-radio></el-radio-group>
        </el-form-item>
      </el-form>
      <div class="muted">三项比例之和须为 100%；存在待审核或已通过成绩的教学班不能再修改比例。</div>
      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="rosterVisible" :title="rosterTitle" width="640px" destroy-on-close>
      <el-table :data="roster" v-loading="rosterLoading" size="small" max-height="420">
        <el-table-column prop="studentNo" label="学号" width="120" />
        <el-table-column prop="realName" label="姓名" width="90" />
        <el-table-column prop="className" label="班级" min-width="180" show-overflow-tooltip />
        <el-table-column prop="gender" label="性别" width="60" align="center" />
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getSemesters, getTeachers, getCourses, getTeachingClasses,
  createTeachingClass, updateTeachingClass, deleteTeachingClass, getTeachingClassStudents
} from '@/api/base'
import { ratioText } from '@/utils/format'

const router = useRouter()
const semesters = ref([])
const teachers = ref([])
const courses = ref([])
const semesterId = ref(null)
const teacherId = ref(null)
const keyword = ref('')
const list = ref([])
const total = ref(0)
const page = ref(1)
const size = 10
const loading = ref(false)
const visible = ref(false)
const saving = ref(false)
const form = reactive({ tcId: null, courseId: null, semesterId: null, teacherId: null, capacity: 60, usual: 30, midterm: 20, final: 50, schedule: '', dayOfWeek: null, startPeriod: null, endPeriod: null, room: '', status: 1 })
const sum = computed(() => (Number(form.usual) || 0) + (Number(form.midterm) || 0) + (Number(form.final) || 0))

const rosterVisible = ref(false)
const rosterLoading = ref(false)
const roster = ref([])
const rosterTitle = ref('')

async function load() {
  loading.value = true
  try {
    const res = await getTeachingClasses({
      semesterId: semesterId.value || undefined,
      teacherId: teacherId.value || undefined,
      keyword: keyword.value || undefined,
      page: page.value, size
    })
    list.value = res.records
    total.value = res.total
  } finally { loading.value = false }
}
function reload() { page.value = 1; load() }

function openEdit(row) {
  const current = semesters.value.find((s) => s.isCurrent === 1)
  Object.assign(form, row ? {
    tcId: row.tcId, courseId: row.courseId, semesterId: row.semesterId, teacherId: row.teacherId, capacity: row.capacity,
    usual: Math.round(row.usualRatio * 100), midterm: Math.round(row.midtermRatio * 100), final: Math.round(row.finalRatio * 100),
    dayOfWeek: row.dayOfWeek || null, startPeriod: row.startPeriod || null, endPeriod: row.endPeriod || null, room: row.room || '', status: row.status
  } : { tcId: null, courseId: null, semesterId: current ? current.semesterId : null, teacherId: null, capacity: 60, usual: 30, midterm: 20, final: 50, schedule: '', dayOfWeek: null, startPeriod: null, endPeriod: null, room: '', status: 1 })
  visible.value = true
}

async function save() {
  if (!form.courseId || !form.semesterId || !form.teacherId) return ElMessage.warning('请选择课程、学期和任课教师')
  if (sum.value !== 100) return ElMessage.warning('三项比例之和必须为 100%')
  const payload = {
    tcId: form.tcId,
    courseId: form.courseId,
    semesterId: form.semesterId,
    teacherId: form.teacherId,
    capacity: form.capacity,
    usualRatio: Number((form.usual / 100).toFixed(2)),
    midtermRatio: Number((form.midterm / 100).toFixed(2)),
    finalRatio: Number((form.final / 100).toFixed(2)),
    dayOfWeek: form.dayOfWeek, startPeriod: form.startPeriod, endPeriod: form.endPeriod, room: form.room || null,
    status: form.status
  }
  saving.value = true
  try {
    if (form.tcId) await updateTeachingClass(form.tcId, payload)
    else await createTeachingClass(payload)
    ElMessage.success('保存成功')
    visible.value = false
    load()
  } finally { saving.value = false }
}
async function remove(row) {
  try {
    await ElMessageBox.confirm(`确定删除教学班“${row.tcCode}”吗？`, '提示', { type: 'warning' })
    await deleteTeachingClass(row.tcId)
    ElMessage.success('删除成功')
    load()
  } catch (e) { /* 取消 */ }
}
async function showRoster(row) {
  rosterTitle.value = `${row.courseName}（${row.tcCode}）学生名单`
  rosterVisible.value = true
  rosterLoading.value = true
  try { roster.value = await getTeachingClassStudents(row.tcId) } finally { rosterLoading.value = false }
}

onMounted(async () => {
  const [semi, tc, crs] = await Promise.all([getSemesters(), getTeachers({ page: 1, size: 100 }), getCourses({ page: 1, size: 100 })])
  semesters.value = semi || []
  teachers.value = (tc && tc.records) || []
  courses.value = (crs && crs.records) || []
  load()
})
</script>

<style scoped>
.ratio-row {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 6px;
}
</style>
