<template>
  <div class="page">
    <div class="page-head">
      <h2 class="page-title">考试安排管理</h2>
      <el-button type="primary" @click="openEdit()">新增考试安排</el-button>
    </div>
    <div class="filter-bar">
      <el-select v-model="semesterId" placeholder="全部学期" clearable style="width: 220px" @change="reload">
        <el-option v-for="s in semesters" :key="s.semesterId" :label="s.semesterName" :value="s.semesterId" />
      </el-select>
      <el-input v-model.trim="keyword" placeholder="课程名称 / 考场教室" clearable style="width: 220px" @keyup.enter="reload" @clear="reload" />
      <el-button type="primary" @click="reload">查询</el-button>
    </div>
    <el-card shadow="never">
      <el-table :data="list" v-loading="loading" size="small">
        <el-table-column prop="examName" label="考试名称" width="105" />
        <el-table-column label="课程 / 教学班" min-width="190">
          <template #default="{ row }">
            <div>{{ row.courseName }}</div>
            <div class="sub">{{ row.tcCode }} · {{ row.teacherName }}</div>
          </template>
        </el-table-column>
        <el-table-column label="考试日期" width="130">
          <template #default="{ row }">{{ row.examDate }}</template>
        </el-table-column>
        <el-table-column label="时间段" width="115">
          <template #default="{ row }">{{ row.startTime }}-{{ row.endTime }}</template>
        </el-table-column>
        <el-table-column prop="room" label="考场教室" width="100" />
        <el-table-column prop="studentCount" label="考生人数" width="85" align="center" />
        <el-table-column prop="remark" label="备注" min-width="140" show-overflow-tooltip />
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pager">
        <el-pagination background layout="total, prev, pager, next" :total="total" :page-size="size" v-model:current-page="page" @current-change="load" />
      </div>
    </el-card>

    <el-dialog v-model="visible" :title="form.examId ? '编辑考试安排' : '新增考试安排'" width="520px" destroy-on-close>
      <el-form :model="form" label-width="90px">
        <el-form-item label="学期" required>
          <el-select v-model="form.semesterId" style="width: 100%" :disabled="!!form.examId" @change="onSemChange">
            <el-option v-for="s in semesters" :key="s.semesterId" :label="s.semesterName" :value="s.semesterId" />
          </el-select>
        </el-form-item>
        <el-form-item label="教学班" required>
          <el-select v-model="form.tcId" filterable :disabled="!!form.examId" placeholder="选择教学班" style="width: 100%">
            <el-option v-for="t in tcs" :key="t.tcId" :label="`${t.courseName}（${t.tcCode} · ${t.teacherName}）`" :value="t.tcId" />
          </el-select>
        </el-form-item>
        <el-form-item label="考试名称" required>
          <el-select v-model="form.examName" style="width: 100%">
            <el-option label="期末考试" value="期末考试" />
            <el-option label="期中考试" value="期中考试" />
            <el-option label="补考" value="补考" />
          </el-select>
        </el-form-item>
        <el-form-item label="考试日期" required>
          <el-date-picker v-model="form.examDate" type="date" value-format="YYYY-MM-DD" placeholder="选择日期" style="width: 100%" />
        </el-form-item>
        <el-form-item label="考试时段" required>
          <div class="time-row">
            <el-time-select v-model="form.startTime" start="07:30" step="00:15" end="21:00" placeholder="开始" style="width: 48%" @change="onStartChange" />
            <span>至</span>
            <el-time-select v-model="form.endTime" start="08:00" step="00:15" end="22:00" placeholder="结束" style="width: 48%" :min-time="form.startTime" />
          </div>
        </el-form-item>
        <el-form-item label="考场教室" required>
          <el-input v-model.trim="form.room" placeholder="如 教1-201" maxlength="32" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" placeholder="如 闭卷考试、需带计算器等" maxlength="120" />
        </el-form-item>
      </el-form>
      <div class="tip">保存时会自动校验考场占用与学生考试时间冲突；新增成功后自动向该班选课学生发送考试通知。</div>
      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getSemesters, getTeachingClasses } from '@/api/base'
import { getAdminExams, createExam, updateExam, deleteExam } from '@/api/teachRun'

const semesters = ref([])
const tcs = ref([])
const semesterId = ref(null)
const keyword = ref('')
const list = ref([])
const total = ref(0)
const page = ref(1)
const size = 10
const loading = ref(false)
const visible = ref(false)
const saving = ref(false)
const form = ref({})

async function load() {
  loading.value = true
  try {
    const res = await getAdminExams({ semesterId: semesterId.value || undefined, keyword: keyword.value || undefined, page: page.value, size })
    list.value = res.records || []
    total.value = res.total || 0
  } finally { loading.value = false }
}
function reload() { page.value = 1; load() }

async function loadTcs(sid) {
  const res = await getTeachingClasses({ semesterId: sid || undefined, page: 1, size: 100 })
  tcs.value = res.records || []
}
function onSemChange(sid) {
  form.value.tcId = null
  loadTcs(sid)
}
function onStartChange(st) {
  if (st && form.value.endTime && st >= form.value.endTime) {
    form.value.endTime = ''
  }
}

async function openEdit(row) {
  const cur = semesters.value.find((s) => s.isCurrent === 1) || semesters.value[0]
  const sid = row ? row.semesterId : (cur ? cur.semesterId : null)
  await loadTcs(sid)
  form.value = row ? {
    examId: row.examId, semesterId: row.semesterId, tcId: row.tcId,
    examName: row.examName, examDate: row.examDate, startTime: row.startTime, endTime: row.endTime,
    room: row.room, remark: row.remark || ''
  } : {
    examId: null, semesterId: sid, tcId: null, examName: '期末考试',
    examDate: '', startTime: '09:00', endTime: '11:00', room: '', remark: '闭卷考试'
  }
  visible.value = true
}

async function save() {
  const f = form.value
  if (!f.tcId || !f.examDate || !f.startTime || !f.endTime || !f.room) return ElMessage.warning('请完整填写教学班、日期、时段与考场')
  saving.value = true
  try {
    const payload = { tcId: f.tcId, examName: f.examName, examDate: f.examDate, startTime: f.startTime, endTime: f.endTime, room: f.room, remark: f.remark }
    if (f.examId) {
      await updateExam(f.examId, payload)
      ElMessage.success('考试安排已更新')
    } else {
      await createExam(payload)
      ElMessage.success('考试安排已发布，并已向选课学生发送考试通知')
    }
    visible.value = false
    load()
  } finally { saving.value = false }
}

async function remove(row) {
  try {
    await ElMessageBox.confirm(`确定删除《${row.courseName}》${row.examName}（${row.examDate}）的安排吗？`, '删除确认', { type: 'warning' })
  } catch (e) { return }
  await deleteExam(row.examId)
  ElMessage.success('删除成功')
  load()
}

onMounted(async () => {
  semesters.value = (await getSemesters()) || []
  load()
})
</script>

<style scoped>
.sub { font-size: 12px; color: #94a3b8; }
.time-row { display: flex; align-items: center; justify-content: space-between; width: 100%; gap: 8px; }
.tip { font-size: 12px; color: #94a3b8; margin: -4px 0 8px 90px; }
</style>
