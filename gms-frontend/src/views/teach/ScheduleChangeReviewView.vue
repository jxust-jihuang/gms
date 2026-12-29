<template>
  <div class="page">
    <div class="page-head">
      <h2 class="page-title">调课审核</h2>
      <el-tag v-if="pendingCount > 0" type="warning" effect="light" size="large">待审核 {{ pendingCount }} 条</el-tag>
    </div>
    <el-alert type="info" :closable="false" show-icon class="tip-alert"
      title="审核通过后系统将自动更新该教学班的上课时间与教室（停课则标记为已停课），并向全体选课学生自动发送调课通知。" />
    <el-card shadow="never">
      <div class="filter-bar">
        <el-select v-model="semesterId" placeholder="全部学期" clearable style="width: 210px" @change="reload">
          <el-option v-for="s in semesters" :key="s.semesterId" :label="s.semesterName" :value="s.semesterId" />
        </el-select>
        <el-select v-model="status" placeholder="全部状态" clearable style="width: 140px" @change="reload">
          <el-option label="待审核" value="PENDING" />
          <el-option label="已通过" value="APPROVED" />
          <el-option label="已驳回" value="REJECTED" />
          <el-option label="已撤回" value="CANCELLED" />
        </el-select>
      </div>
      <el-table :data="list" v-loading="loading" size="small">
        <el-table-column prop="changeNo" label="申请单号" width="130" />
        <el-table-column label="课程 / 教师" min-width="160">
          <template #default="{ row }">
            <div>{{ row.courseName }}</div>
            <div class="sub">{{ row.teacherName }} · {{ row.tcCode }}</div>
          </template>
        </el-table-column>
        <el-table-column label="类型" width="70" align="center">
          <template #default="{ row }">{{ row.changeType === 'STOP' ? '停课' : '调课' }}</template>
        </el-table-column>
        <el-table-column label="原安排 → 申请调整后" min-width="230">
          <template #default="{ row }">
            <div class="old-txt">{{ slotText(row.oldDay, row.oldStart, row.oldEnd, row.oldRoom) }}</div>
            <div class="new-txt">{{ row.changeType === 'STOP' ? '申请停课' : slotText(row.newDay, row.newStart, row.newEnd, row.newRoom) }}</div>
          </template>
        </el-table-column>
        <el-table-column prop="reason" label="申请理由" min-width="160" show-overflow-tooltip />
        <el-table-column label="状态" width="85" align="center">
          <template #default="{ row }">
            <el-tag size="small" :type="statusType(row.status)">{{ statusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="申请时间" width="158" />
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <template v-if="row.status === 'PENDING'">
              <el-button link type="success" @click="approve(row)">通过</el-button>
              <el-button link type="danger" @click="openReject(row)">驳回</el-button>
            </template>
            <span v-else class="muted-txt" :title="row.reviewComment">{{ row.reviewComment || '—' }}</span>
          </template>
        </el-table-column>
      </el-table>
      <div class="pager">
        <el-pagination background layout="total, prev, pager, next" :total="total" :page-size="size" v-model:current-page="page" @current-change="load" />
      </div>
    </el-card>

    <el-dialog v-model="rejectVisible" title="驳回调课申请" width="440px">
      <el-form label-width="80px">
        <el-form-item label="审核意见" required>
          <el-input v-model="rejectComment" type="textarea" :rows="3" maxlength="200" placeholder="请填写驳回原因（将反馈给申请教师）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rejectVisible = false">取消</el-button>
        <el-button type="danger" :loading="acting" @click="submitReject">确认驳回</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getSemesters } from '@/api/base'
import { getAdminScheduleChanges, reviewScheduleChange, getPendingChangeCount } from '@/api/teachRun'

const DAY_NAMES = ['', '周一', '周二', '周三', '周四', '周五', '周六', '周日']
const semesters = ref([])
const semesterId = ref(null)
const status = ref('PENDING')
const list = ref([])
const total = ref(0)
const page = ref(1)
const size = 10
const loading = ref(false)
const pendingCount = ref(0)
const rejectVisible = ref(false)
const rejectComment = ref('')
const currentRow = ref(null)
const acting = ref(false)

function slotText(d, s, e, r) {
  if (!d || !s || !e) return '未排时间地点'
  return `${DAY_NAMES[d]} ${s}-${e}节 ${r || ''}`
}
function statusLabel(s) {
  return { PENDING: '待审核', APPROVED: '已通过', REJECTED: '已驳回', CANCELLED: '已撤回' }[s] || s
}
function statusType(s) {
  return { PENDING: 'warning', APPROVED: 'success', REJECTED: 'danger', CANCELLED: 'info' }[s] || 'info'
}

async function refreshPending() {
  pendingCount.value = (await getPendingChangeCount()) || 0
}

async function load() {
  loading.value = true
  try {
    const res = await getAdminScheduleChanges({ semesterId: semesterId.value || undefined, status: status.value || undefined, page: page.value, size })
    list.value = res.records || []
    total.value = res.total || 0
  } finally { loading.value = false }
}
function reload() { page.value = 1; load() }

async function approve(row) {
  try {
    await ElMessageBox.confirm(
      `确认同意《${row.courseName}》的${row.changeType === 'STOP' ? '停课' : '调课'}申请吗？通过后将立即更新课表并通知选课学生。`,
      '审核确认',
      { type: 'info', confirmButtonText: '确认通过', cancelButtonText: '取消' }
    )
  } catch (e) { return }
  await reviewScheduleChange(row.changeId, { approved: true, comment: '同意调整，按最新安排执行' })
  ElMessage.success('已通过审核，课表与调课通知已同步更新')
  load()
  refreshPending()
}

function openReject(row) {
  currentRow.value = row
  rejectComment.value = ''
  rejectVisible.value = true
}

async function submitReject() {
  if (!rejectComment.value.trim()) return ElMessage.warning('请填写驳回意见')
  acting.value = true
  try {
    await reviewScheduleChange(currentRow.value.changeId, { approved: false, comment: rejectComment.value.trim() })
    ElMessage.success('已驳回该申请')
    rejectVisible.value = false
    load()
    refreshPending()
  } finally { acting.value = false }
}

onMounted(async () => {
  semesters.value = (await getSemesters()) || []
  refreshPending()
  load()
})
</script>

<style scoped>
.tip-alert { margin-bottom: 14px; }
.sub { font-size: 12px; color: #94a3b8; }
.old-txt { color: #94a3b8; font-size: 12px; text-decoration: line-through; }
.new-txt { color: #1d4ed8; font-weight: 500; }
.muted-txt { font-size: 12px; color: #94a3b8; display: inline-block; max-width: 110px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; vertical-align: middle; }
</style>
