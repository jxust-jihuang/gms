<template>
  <div class="page">
    <div class="page-head">
      <h2 class="page-title">调课申请</h2>
      <el-button type="primary" @click="openApply()">发起调课申请</el-button>
    </div>
    <el-alert type="info" :closable="false" show-icon class="tip-alert"
      title="申请说明：调课、换教室或停课需提交教务处审核；审核通过后系统自动更新教学班课表，并向该班选课学生推送调课通知。已结课或成绩已审核通过的班级不可申请。" />
    <el-card shadow="never">
      <div class="filter-bar">
        <el-select v-model="statusFilter" placeholder="全部状态" clearable style="width: 150px" @change="load">
          <el-option label="待审核" value="PENDING" />
          <el-option label="已通过" value="APPROVED" />
          <el-option label="已驳回" value="REJECTED" />
          <el-option label="已撤回" value="CANCELLED" />
        </el-select>
      </div>
      <el-table :data="list" v-loading="loading" size="small">
        <el-table-column prop="changeNo" label="申请单号" width="135" />
        <el-table-column label="教学班 / 课程" min-width="180">
          <template #default="{ row }">
            <div>{{ row.courseName }}</div>
            <div class="sub">{{ row.tcCode }}</div>
          </template>
        </el-table-column>
        <el-table-column label="类型" width="80" align="center">
          <template #default="{ row }">{{ row.changeType === 'STOP' ? '停课' : '调课' }}</template>
        </el-table-column>
        <el-table-column label="原安排 → 新安排" min-width="240">
          <template #default="{ row }">
            <div class="old-txt">{{ slotText(row.oldDay, row.oldStart, row.oldEnd, row.oldRoom) }}</div>
            <div class="new-txt">{{ row.changeType === 'STOP' ? '申请停课' : slotText(row.newDay, row.newStart, row.newEnd, row.newRoom) }}</div>
          </template>
        </el-table-column>
        <el-table-column prop="reason" label="申请理由" min-width="150" show-overflow-tooltip />
        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag size="small" :type="statusType(row.status)">{{ statusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="reviewComment" label="审核意见" min-width="140" show-overflow-tooltip>
          <template #default="{ row }">{{ row.reviewComment || '-' }}</template>
        </el-table-column>
        <el-table-column prop="createdAt" label="提交时间" width="160" />
        <el-table-column label="操作" width="80" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 'PENDING'" link type="danger" @click="cancel(row)">撤回</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="visible" title="发起调课申请" width="520px" destroy-on-close>
      <el-form :model="form" label-width="96px">
        <el-form-item label="教学班" required>
          <el-select v-model="form.tcId" filterable placeholder="选择本人任课的教学班" style="width: 100%">
            <el-option v-for="t in myTcs" :key="t.tcId" :label="`${t.courseName}（${t.tcCode}）`" :value="t.tcId" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="selectedTc" label="原上课时间">
          <span>{{ selectedTc.schedule || '未排时间地点' }}</span>
        </el-form-item>
        <el-form-item label="申请类型" required>
          <el-radio-group v-model="form.changeType">
            <el-radio value="TIME">调整时间 / 教室</el-radio>
            <el-radio value="STOP">申请停课</el-radio>
          </el-radio-group>
        </el-form-item>
        <template v-if="form.changeType !== 'STOP'">
          <el-form-item label="调整后星期" required>
            <el-select v-model="form.newDay" style="width: 100%">
              <el-option v-for="(n, i) in ['周一','周二','周三','周四','周五','周六','周日']" :key="i + 1" :label="n" :value="i + 1" />
            </el-select>
          </el-form-item>
          <el-form-item label="调整后节次" required>
            <div class="period-row">
              <el-select v-model="form.newStart" placeholder="开始节" style="width: 48%">
                <el-option v-for="p in 12" :key="p" :label="`第 ${p} 节`" :value="p" />
              </el-select>
              <span>至</span>
              <el-select v-model="form.newEnd" placeholder="结束节" style="width: 48%">
                <el-option v-for="p in 12" :key="p" :label="`第 ${p} 节`" :value="p" />
              </el-select>
            </div>
          </el-form-item>
          <el-form-item label="调整后教室" required>
            <el-input v-model.trim="form.newRoom" placeholder="如 教1-302" maxlength="32" />
          </el-form-item>
        </template>
        <el-form-item label="申请理由" required>
          <el-input v-model="form.reason" type="textarea" :rows="3" maxlength="200" show-word-limit placeholder="请简要说明调课原因，便于教务处审核" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submit">提交申请</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getTeachingClasses } from '@/api/base'
import { applyScheduleChange, getMyScheduleChanges, cancelScheduleChange } from '@/api/teachRun'

const DAY_NAMES = ['', '周一', '周二', '周三', '周四', '周五', '周六', '周日']
const list = ref([])
const loading = ref(false)
const statusFilter = ref('')
const visible = ref(false)
const saving = ref(false)
const myTcs = ref([])

const form = ref({ tcId: null, changeType: 'TIME', newDay: 2, newStart: 1, newEnd: 2, newRoom: '', reason: '' })
const selectedTc = computed(() => myTcs.value.find((t) => t.tcId === form.value.tcId))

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

async function load() {
  loading.value = true
  try { list.value = (await getMyScheduleChanges({ status: statusFilter.value || undefined })) || [] } finally { loading.value = false }
}

async function openApply() {
  if (!myTcs.value.length) {
    const res = await getTeachingClasses({ page: 1, size: 100 })
    myTcs.value = (res.records || []).filter((t) => t.status === 1)
  }
  if (!myTcs.value.length) return ElMessage.warning('暂无可申请调课的进行中教学班')
  form.value = { tcId: myTcs.value[0].tcId, changeType: 'TIME', newDay: 2, newStart: 1, newEnd: 2, newRoom: '', reason: '' }
  visible.value = true
}

async function submit() {
  const f = form.value
  if (!f.tcId || !f.reason.trim()) return ElMessage.warning('请选择教学班并填写申请理由')
  if (f.changeType !== 'STOP') {
    if (!f.newDay || !f.newStart || !f.newEnd || !f.newRoom.trim()) return ElMessage.warning('请完整填写调整后的时间与教室')
    if (f.newEnd < f.newStart) return ElMessage.warning('结束节次不能早于开始节次')
  }
  saving.value = true
  try {
    await applyScheduleChange({
      tcId: f.tcId, changeType: f.changeType,
      newDay: f.changeType === 'STOP' ? null : f.newDay,
      newStart: f.changeType === 'STOP' ? null : f.newStart,
      newEnd: f.changeType === 'STOP' ? null : f.newEnd,
      newRoom: f.changeType === 'STOP' ? null : f.newRoom.trim(),
      reason: f.reason.trim()
    })
    ElMessage.success('调课申请已提交，请等待教务处审核')
    visible.value = false
    load()
  } finally { saving.value = false }
}

async function cancel(row) {
  try {
    await ElMessageBox.confirm('确定撤回这条待审核的调课申请吗？', '撤回确认', { type: 'warning' })
  } catch (e) { return }
  await cancelScheduleChange(row.changeId)
  ElMessage.success('已撤回')
  load()
}

onMounted(load)
</script>

<style scoped>
.tip-alert { margin-bottom: 14px; }
.sub { font-size: 12px; color: #94a3b8; }
.old-txt { color: #94a3b8; font-size: 12px; text-decoration: line-through; }
.new-txt { color: #1d4ed8; font-weight: 500; }
.period-row { display: flex; align-items: center; justify-content: space-between; width: 100%; gap: 8px; }
</style>
