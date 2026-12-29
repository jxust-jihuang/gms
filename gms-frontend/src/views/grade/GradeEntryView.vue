<template>
  <div class="page">
    <el-card v-loading="loading" shadow="never" class="sheet-card">
      <template #header>
        <div class="sheet-header">
          <div class="sheet-title">
            <el-button link @click="goBack"><el-icon><ArrowLeft /></el-icon>返回</el-button>
            <span class="course-name">{{ sheet.courseName }}</span>
            <span class="muted">{{ sheet.tcCode }}</span>
            <GradeTag v-if="sheet.status" :status="sheet.status" />
          </div>
          <div class="actions">
            <el-button :disabled="!hasEditable" :loading="saving" @click="handleSave">保存草稿</el-button>
            <el-button type="primary" :disabled="rows.length === 0" :loading="submitting" @click="handleSubmit">提交审核</el-button>
            <el-button @click="importVisible = true">导入</el-button>
            <el-button @click="handleExport">导出</el-button>
            <el-button @click="router.push(`/stats/teaching-class/${tcId}`)">统计</el-button>
          </div>
        </div>
      </template>

      <div class="sheet-meta">
        <span><b>任课教师：</b>{{ sheet.teacherName || '-' }}</span>
        <span><b>学期：</b>{{ sheet.semesterName || '-' }}</span>
        <span><b>班级：</b>{{ sheet.courseName }}（{{ sheet.tcCode }}）</span>
        <span><b>上课时间地点：</b>{{ sheet.schedule || '-' }}</span>
        <span><b>成绩比例：</b>平时 {{ ratioText(sheet.usualRatio) }} + 期中 {{ ratioText(sheet.midtermRatio) }} + 期末 {{ ratioText(sheet.finalRatio) }}</span>
        <span><b>在选人数：</b>{{ rows.length }}</span>
        <span><b>已完整录入：</b>{{ completedCount }} / {{ rows.length }}</span>
      </div>

      <el-alert
        v-if="sheet.status === 'REJECTED'"
        type="error"
        show-icon
        :closable="false"
        class="mb12"
        :title="`管理员驳回意见：${sheet.reviewComment || '（无）'}`"
        description="请根据驳回意见修改成绩后重新提交审核。"
      />
      <el-alert
        v-else-if="sheet.status === 'APPROVED'"
        type="success"
        show-icon
        :closable="false"
        class="mb12"
        title="该教学班成绩已审核通过并锁定，只能查看和导出，不能再修改。"
      />
      <el-alert
        v-else-if="sheet.status === 'SUBMITTED'"
        type="warning"
        show-icon
        :closable="false"
        class="mb12"
        title="成绩已提交，正在等待管理员审核，期间不能修改。"
      />
      <el-alert v-else type="info" show-icon :closable="false" class="mb12" title="成绩录入中：可随时保存草稿，全部学生录完后点击“提交审核”。" />

      <el-table :data="rows" border :max-height="tableHeight" v-loading="loading" row-key="studentId">
        <el-table-column prop="studentNo" label="学号" width="118" fixed />
        <el-table-column prop="studentName" label="姓名" width="92" fixed />
        <el-table-column prop="className" label="班级" min-width="160" show-overflow-tooltip />
        <el-table-column v-for="item in scoreItems" :key="item.field" :label="item.label" width="128" align="center">
          <template #default="{ row }">
            <el-input-number
              v-model="row[item.field]"
              :min="0" :max="100" :precision="1" :step="1" :controls="false"
              :disabled="!isEditable(row)" size="small" class="score-input"
              @change="markDirty"
            />
          </template>
        </el-table-column>
        <el-table-column label="总评" width="80" align="center">
          <template #default="{ row }">
            <span :class="{ 'text-danger': displayTotal(row) !== null && displayTotal(row) < 60 }">{{ displayTotal(row) === null ? '-' : fixed(displayTotal(row), 1) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="绩点" width="72" align="center">
          <template #default="{ row }">{{ displayGp(row) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="86" align="center">
          <template #default="{ row }"><GradeTag :status="row.status || 'NONE'" /></template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="importVisible" title="Excel 导入成绩" width="460px">
      <el-alert type="info" :closable="false" show-icon title="表头依次为：学号、姓名、班级、平时、期中、期末（后两列可省略）" />
      <p class="muted">学号须为本教学班在选学生，任一行出错将整批回滚；导入成绩按草稿保存。</p>
      <el-upload drag :auto-upload="false" :limit="1" accept=".xlsx,.xls" :on-change="onFileChange" :file-list="fileList">
        <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
        <div class="el-upload__text">将文件拖到此处，或<em>点击选择</em></div>
      </el-upload>
      <template #footer>
        <el-button @click="importVisible = false">取消</el-button>
        <el-button type="primary" :loading="importing" :disabled="!importFile" @click="doImport">开始导入</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'
import { useRoute, useRouter, onBeforeRouteLeave } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import GradeTag from '@/components/GradeTag.vue'
import { getSheet, saveSheet, submitSheet, importGrades, exportSheet } from '@/api/grade'
import { fixed, ratioText } from '@/utils/format'
import { downloadBlob } from '@/utils/download'

const route = useRoute()
const router = useRouter()
const tcId = Number(route.params.tcId)

const loading = ref(false)
const saving = ref(false)
const submitting = ref(false)
const sheet = ref({})
const rows = ref([])
const dirty = ref(false)
const tableHeight = ref(560)

const importVisible = ref(false)
const importing = ref(false)
const importFile = ref(null)
const fileList = ref([])

const scoreItems = computed(() => [
  { field: 'usualScore', label: '平时', ratio: sheet.value.usualRatio },
  { field: 'midtermScore', label: '期中', ratio: sheet.value.midtermRatio },
  { field: 'finalScore', label: '期末', ratio: sheet.value.finalRatio }
].filter((item) => Number(item.ratio) > 0))

const editableRows = computed(() => rows.value.filter(isEditable))
const hasEditable = computed(() => editableRows.value.length > 0)

function isEditable(row) {
  if (!row.gradeId) return true
  return row.status === 'DRAFT' || row.status === 'REJECTED'
}

function isComplete(row) {
  return scoreItems.value.every((item) => row[item.field] !== null && row[item.field] !== undefined && row[item.field] !== '')
}

const completedCount = computed(() => rows.value.filter(isComplete).length)

function markDirty() {
  dirty.value = true
}

/** 前端实时预估总评：Σ(分数×比例)，与后端同样四舍五入到 1 位小数 */
function calcTotal(row) {
  if (!isComplete(row)) return null
  let sum = 0
  for (const item of scoreItems.value) {
    sum += Number(row[item.field]) * Number(item.ratio)
  }
  return Number(sum.toFixed(1))
}

function displayTotal(row) {
  if (isEditable(row) || row.totalScore === null || row.totalScore === undefined) return calcTotal(row)
  return Number(row.totalScore)
}

function displayGp(row) {
  const total = displayTotal(row)
  if (total === null) return '-'
  if (total < 60) return '0.00'
  return Math.min(5, (total - 50) / 10).toFixed(2)
}

function goBack() {
  router.push('/dashboard')
}

async function load() {
  loading.value = true
  try {
    const data = await getSheet(tcId)
    sheet.value = data
    rows.value = (data.students || []).map((s) => ({
      ...s,
      usualScore: s.usualScore === null ? null : Number(s.usualScore),
      midtermScore: s.midtermScore === null ? null : Number(s.midtermScore),
      finalScore: s.finalScore === null ? null : Number(s.finalScore)
    }))
    dirty.value = false
  } finally {
    loading.value = false
  }
}

async function handleSave() {
  const items = editableRows.value.filter(isComplete).map((r) => ({
    studentId: r.studentId, usualScore: r.usualScore, midtermScore: r.midtermScore, finalScore: r.finalScore
  }))
  if (items.length === 0) {
    ElMessage.warning('请先完整录入至少一名学生的各项成绩再保存')
    return false
  }
  const skipped = editableRows.value.length - items.length
  saving.value = true
  try {
    await saveSheet(tcId, items)
    ElMessage.success(skipped > 0 ? `已保存 ${items.length} 条成绩，另有 ${skipped} 名学生尚未填全未保存` : `已保存 ${items.length} 条成绩草稿`)
    await load()
    return true
  } catch (e) {
    return false
  } finally {
    saving.value = false
  }
}

async function handleSubmit() {
  if (dirty.value) {
    const ok = await handleSave()
    if (!ok) return
  }
  try {
    await ElMessageBox.confirm(
      `确定提交“${sheet.value.courseName}（${sheet.value.tcCode}）”的成绩吗？提交后成绩将锁定，需管理员驳回后才能修改。`,
      '提交确认', { type: 'warning', confirmButtonText: '提交审核', cancelButtonText: '再检查一下' }
    )
  } catch (e) { return }
  submitting.value = true
  try {
    await submitSheet(tcId)
    ElMessage.success('提交成功，等待管理员审核')
    await load()
  } catch (e) {
    /* 拦截器已提示，例如“尚有 N 名学生未完成成绩录入” */
  } finally {
    submitting.value = false
  }
}

async function handleExport() {
  const res = await exportSheet(tcId)
  downloadBlob(res, `${sheet.value.tcCode || '成绩单'}-成绩单.xlsx`)
  ElMessage.success('已开始下载')
}

function onFileChange(file) {
  importFile.value = file.raw
  fileList.value = [file]
}

async function doImport() {
  importing.value = true
  try {
    const msg = await importGrades(tcId, importFile.value)
    ElMessage.success(msg || '导入成功')
    importVisible.value = false
    importFile.value = null
    fileList.value = []
    await load()
  } catch (e) {
    /* 拦截器已提示 */
  } finally {
    importing.value = false
  }
}

function onKeydown(e) {
  if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === 's' && hasEditable.value) {
    e.preventDefault()
    if (!saving.value) handleSave()
  }
}

onMounted(() => {
  load()
  window.addEventListener('keydown', onKeydown)
})
onBeforeUnmount(() => window.removeEventListener('keydown', onKeydown))

onBeforeRouteLeave(async () => {
  if (!dirty.value) return true
  try {
    await ElMessageBox.confirm('当前有未保存的成绩修改，离开后将丢失，确定离开吗？', '离开提醒', { type: 'warning' })
    return true
  } catch (e) {
    return false
  }
})
</script>

<style scoped>
.sheet-card {
  border-radius: 12px;
  border: 1px solid #edf0f5;
}

.sheet-header {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
}

.sheet-title {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px;
}

.course-name {
  font-size: 16px;
  font-weight: 600;
}

.actions {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.sheet-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 8px 22px;
  padding: 10px 12px;
  margin-bottom: 12px;
  border-radius: 8px;
  background: #f6f8fc;
  color: #4b5563;
  font-size: 13px;
}

.score-input {
  width: 92px;
}

.mb12 {
  margin-bottom: 12px;
}

@media (max-width: 767px) {
  .actions {
    width: 100%;
  }

  .actions .el-button {
    flex: 1;
    margin-left: 0;
  }
}
</style>