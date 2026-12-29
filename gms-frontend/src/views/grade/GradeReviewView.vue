<template>
  <div class="page">
    <div class="page-head">
      <h2 class="page-title">成绩审核</h2>
      <el-button @click="load" :loading="loading"><el-icon><Refresh /></el-icon>刷新</el-button>
    </div>
    <div class="filter-bar">
      <el-select v-model="semesterId" placeholder="全部学期" clearable @change="reload">
        <el-option v-for="s in semesters" :key="s.semesterId" :label="s.semesterName" :value="s.semesterId" />
      </el-select>
    </div>
    <el-card shadow="never">
      <el-table :data="list" v-loading="loading" empty-text="暂无待审核的教学班">
        <el-table-column prop="tcCode" label="教学班编号" min-width="170" />
        <el-table-column prop="courseName" label="课程" min-width="130" />
        <el-table-column prop="semesterName" label="学期" min-width="160" show-overflow-tooltip />
        <el-table-column prop="teacherName" label="任课教师" width="90" />
        <el-table-column prop="studentCount" label="学生数" width="76" align="center" />
        <el-table-column label="提交时间" width="140">
          <template #default="{ row }">{{ formatDate(row.submittedAt, true) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="210" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="viewSheet(row)">查看成绩单</el-button>
            <el-button link type="success" @click="approve(row)">通过</el-button>
            <el-button link type="danger" @click="openReject(row)">驳回</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pager">
        <el-pagination background layout="total, prev, pager, next" :total="total" :page-size="size" v-model:current-page="page" @current-change="load" />
      </div>
    </el-card>

    <!-- 成绩单 -->
    <el-dialog v-model="sheetVisible" :title="sheetTitle" width="860px" destroy-on-close>
      <div v-loading="sheetLoading">
        <div class="sheet-meta" v-if="sheet.tcId">
          <span><b>课程：</b>{{ sheet.courseName }}（{{ sheet.tcCode }}）</span>
          <span><b>教师：</b>{{ sheet.teacherName }}</span>
          <span><b>比例：</b>{{ ratioText(sheet.usualRatio) }} / {{ ratioText(sheet.midtermRatio) }} / {{ ratioText(sheet.finalRatio) }}</span>
          <span><b>人数：</b>{{ (sheet.students || []).length }}</span>
        </div>
        <el-table :data="sheet.students || []" border size="small" max-height="420">
          <el-table-column prop="studentNo" label="学号" width="112" />
          <el-table-column prop="studentName" label="姓名" width="86" />
          <el-table-column prop="className" label="班级" min-width="150" show-overflow-tooltip />
          <el-table-column prop="usualScore" label="平时" width="72" align="center" />
          <el-table-column prop="midtermScore" label="期中" width="72" align="center" />
          <el-table-column prop="finalScore" label="期末" width="72" align="center" />
          <el-table-column prop="totalScore" label="总评" width="72" align="center" />
          <el-table-column prop="gradePoint" label="绩点" width="66" align="center" />
          <el-table-column label="状态" width="80" align="center">
            <template #default="{ row }"><GradeTag :status="row.status" /></template>
          </el-table-column>
        </el-table>
      </div>
      <template #footer>
        <el-button @click="sheetVisible = false">关闭</el-button>
        <el-button type="success" @click="approve(currentRow)">通过</el-button>
        <el-button type="danger" @click="openReject(currentRow)">驳回</el-button>
      </template>
    </el-dialog>

    <!-- 驳回 -->
    <el-dialog v-model="rejectVisible" title="驳回成绩" width="460px">
      <p class="muted" style="margin-top: 0">驳回后该教学班全部成绩退回给任课教师修改，教师端可编辑并重新提交。驳回意见必填。</p>
      <el-input v-model="rejectComment" type="textarea" :rows="4" maxlength="200" show-word-limit placeholder="请填写驳回意见，如：总评分布异常，请核对期末成绩后重新提交" />
      <template #footer>
        <el-button @click="rejectVisible = false">取消</el-button>
        <el-button type="danger" :loading="acting" @click="confirmReject">确定驳回</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getSemesters } from '@/api/base'
import { getPendingReviews, getSheet, reviewGrades } from '@/api/grade'
import { formatDate, ratioText } from '@/utils/format'
import GradeTag from '@/components/GradeTag.vue'

const semesters = ref([])
const semesterId = ref(null)
const list = ref([])
const total = ref(0)
const page = ref(1)
const size = 10
const loading = ref(false)
const acting = ref(false)

const sheetVisible = ref(false)
const sheetLoading = ref(false)
const sheet = ref({})
const sheetTitle = ref('')
const currentRow = ref(null)

const rejectVisible = ref(false)
const rejectComment = ref('')

async function load() {
  loading.value = true
  try {
    const res = await getPendingReviews({ semesterId: semesterId.value || undefined, page: page.value, size })
    list.value = res.records
    total.value = res.total
  } finally { loading.value = false }
}
function reload() { page.value = 1; load() }

async function viewSheet(row) {
  currentRow.value = row
  sheetTitle.value = `${row.courseName}（${row.tcCode}）成绩单`
  sheetVisible.value = true
  sheetLoading.value = true
  try { sheet.value = (await getSheet(row.tcId)) || {} } finally { sheetLoading.value = false }
}

async function approve(row) {
  if (!row) return
  try {
    await ElMessageBox.confirm(`确定审核通过“${row.courseName}（${row.tcCode}）”的成绩吗？通过后成绩将对学生发布并锁定。`, '审核通过', { type: 'success', confirmButtonText: '通过' })
  } catch (e) { return }
  acting.value = true
  try {
    await reviewGrades(row.tcId, { result: 'APPROVED', comment: '审核通过' })
    ElMessage.success('已审核通过')
    sheetVisible.value = false
    load()
  } finally { acting.value = false }
}

function openReject(row) {
  if (!row) return
  currentRow.value = row
  rejectComment.value = ''
  rejectVisible.value = true
}

async function confirmReject() {
  if (!rejectComment.value.trim()) return ElMessage.warning('驳回时必须填写审核意见')
  acting.value = true
  try {
    await reviewGrades(currentRow.value.tcId, { result: 'REJECTED', comment: rejectComment.value.trim() })
    ElMessage.success('已驳回，教师可修改后重新提交')
    rejectVisible.value = false
    sheetVisible.value = false
    load()
  } finally { acting.value = false }
}

onMounted(async () => {
  semesters.value = (await getSemesters()) || []
  const current = semesters.value.find((s) => s.isCurrent === 1)
  semesterId.value = current ? current.semesterId : null
  load()
})
</script>

<style scoped>
.sheet-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 6px 20px;
  padding: 8px 12px;
  margin-bottom: 10px;
  background: #f6f8fc;
  border-radius: 8px;
  font-size: 13px;
  color: #4b5563;
}
</style>
