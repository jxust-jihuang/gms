<template>
  <div class="page">
    <div class="page-head">
      <h2 class="page-title">考试安排</h2>
      <el-select v-model="semesterId" placeholder="全部学期" clearable style="width: 240px" @change="load">
        <el-option v-for="s in semesters" :key="s.semesterId" :label="s.semesterName" :value="s.semesterId" />
      </el-select>
    </div>
    <el-alert v-if="list.length" type="info" :closable="false" show-icon class="tip-alert"
      title="请仔细核对考试时间与考场地点，携带学生证或身份证提前 15 分钟到场；如有时间冲突请及时联系学院教学秘书。" />
    <div v-loading="loading">
      <div v-if="list.length" class="exam-grid">
        <div v-for="item in list" :key="item.examId" class="exam-card">
          <div class="card-top">
            <span class="exam-type">{{ item.examName }}</span>
            <el-tag size="small" :type="tagType(item)" effect="light">{{ tagText(item) }}</el-tag>
          </div>
          <div class="course-name">{{ item.courseName }}</div>
          <div class="info-row"><span class="label">考试日期</span>{{ item.examDate }}（{{ weekDay(item.examDate) }}）</div>
          <div class="info-row"><span class="label">考试时间</span><b class="time-strong">{{ item.startTime }} - {{ item.endTime }}</b></div>
          <div class="info-row"><span class="label">考试地点</span><b>{{ item.room }}</b></div>
          <div class="info-row"><span class="label">任课教师</span>{{ item.teacherName }}</div>
          <div class="info-row"><span class="label">教学班</span>{{ item.tcCode }}</div>
          <div v-if="item.remark" class="remark">备注：{{ item.remark }}</div>
        </div>
      </div>
      <el-card v-else shadow="never">
        <el-empty description="当前学期暂无考试安排" />
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getSemesters } from '@/api/base'
import { getMyExams } from '@/api/teachRun'

const semesters = ref([])
const semesterId = ref(null)
const list = ref([])
const loading = ref(false)

function weekDay(dateStr) {
  const d = new Date(dateStr + 'T00:00:00')
  return '周' + '日一二三四五六'[d.getDay()]
}
function tagType(item) {
  const today = new Date().toISOString().slice(0, 10)
  if (item.examDate < today) return 'info'
  if (item.examDate === today) return 'danger'
  return 'success'
}
function tagText(item) {
  const today = new Date().toISOString().slice(0, 10)
  if (item.examDate < today) return '已结束'
  if (item.examDate === today) return '今天考试'
  return '未开始'
}

async function load() {
  loading.value = true
  try { list.value = (await getMyExams({ semesterId: semesterId.value || undefined })) || [] } finally { loading.value = false }
}

onMounted(async () => {
  semesters.value = (await getSemesters()) || []
  const cur = semesters.value.find((s) => s.isCurrent === 1) || semesters.value[0]
  if (cur) semesterId.value = cur.semesterId
  load()
})
</script>

<style scoped>
.tip-alert { margin-bottom: 14px; }
.exam-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(290px, 1fr));
  gap: 16px;
}
.exam-card {
  background: #fff;
  border: 1px solid #e5e7eb;
  border-radius: 10px;
  padding: 16px 18px;
  box-shadow: 0 1px 3px rgba(15, 23, 42, 0.04);
}
.card-top { display: flex; justify-content: space-between; align-items: center; }
.exam-type { font-size: 12px; color: #64748b; background: #f1f5f9; padding: 2px 8px; border-radius: 4px; }
.course-name { font-size: 18px; font-weight: 700; color: #1e293b; margin: 12px 0 10px; }
.info-row { font-size: 13px; color: #334155; line-height: 1.9; display: flex; }
.label { color: #94a3b8; width: 68px; flex-shrink: 0; }
.time-strong { color: #1d4ed8; }
.remark { margin-top: 10px; padding-top: 8px; border-top: 1px dashed #e5e7eb; font-size: 12px; color: #64748b; }
</style>
