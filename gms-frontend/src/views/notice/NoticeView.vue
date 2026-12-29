<template>
  <div class="page">
    <div class="page-head">
      <h2 class="page-title">通知公告</h2>
      <div class="head-btns">
        <el-button v-if="store.role === 'ADMIN'" type="primary" @click="openPublish()">发布通知</el-button>
      </div>
    </div>

    <el-card shadow="never">
      <div class="toolbar">
        <div class="left-tools">
          <el-radio-group v-model="noticeType" @change="reload">
            <el-radio-button value="">全部</el-radio-button>
            <el-radio-button value="NOTICE">学校通知</el-radio-button>
            <el-radio-button value="SCHEDULE">调课通知</el-radio-button>
            <el-radio-button value="EXAM">考试通知</el-radio-button>
          </el-radio-group>
          <el-checkbox v-model="onlyUnread" label="只看未读" @change="reload" />
        </div>
        <div class="right-tools">
          <el-button size="small" :disabled="!unreadCount" @click="readAll">全部标为已读</el-button>
        </div>
      </div>

      <div v-loading="loading" class="notice-list">
        <div v-for="item in list" :key="item.noticeId" class="notice-item" :class="{ unread: !item.readFlag }" @click="openDetail(item)">
          <div class="dot-col"><span v-if="!item.readFlag" class="unread-dot"></span></div>
          <div class="main-col">
            <div class="title-row">
              <span class="n-title">{{ item.title }}</span>
              <el-tag size="small" :type="typeTag(item.noticeType)" effect="light">{{ typeLabel(item.noticeType) }}</el-tag>
            </div>
            <div class="preview">{{ item.content }}</div>
            <div class="meta">
              <span>发布人：{{ item.publisherName || '教务处' }}</span>
              <span>范围：{{ item.targetDesc }}</span>
              <span>{{ item.createdAt }}</span>
            </div>
          </div>
          <div class="ops-col" @click.stop>
            <el-button v-if="store.role === 'ADMIN'" link type="danger" size="small" @click="remove(item)">撤回删除</el-button>
          </div>
        </div>
        <el-empty v-if="!list.length && !loading" description="暂无相关通知" :image-size="90" />
      </div>
      <div class="pager">
        <el-pagination background layout="total, prev, pager, next" :total="total" :page-size="size" v-model:current-page="page" @current-change="load" />
      </div>
    </el-card>

    <!-- 通知详情弹窗（打开自动标记已读） -->
    <el-dialog v-model="detailVisible" width="600px" destroy-on-close>
      <template #header>
        <div class="d-head">
          <el-tag size="small" :type="typeTag(current?.noticeType)" effect="light">{{ typeLabel(current?.noticeType) }}</el-tag>
          <span class="d-title">{{ current?.title }}</span>
        </div>
      </template>
      <div class="d-meta">
        <span>发布：{{ current?.publisherName || '教务处' }}</span>
        <span>范围：{{ current?.targetDesc }}</span>
        <span>{{ current?.createdAt }}</span>
      </div>
      <div class="d-content">{{ current?.content }}</div>
      <template #footer>
        <el-button type="primary" @click="detailVisible = false">我知道了</el-button>
      </template>
    </el-dialog>

    <!-- 管理员发布通知 -->
    <el-dialog v-model="pubVisible" title="发布校内通知" width="560px" destroy-on-close>
      <el-form :model="pubForm" label-width="90px">
        <el-form-item label="通知类型" required>
          <el-select v-model="pubForm.noticeType" style="width: 100%">
            <el-option label="学校通知" value="NOTICE" />
            <el-option label="调课通知" value="SCHEDULE" />
            <el-option label="考试通知" value="EXAM" />
          </el-select>
        </el-form-item>
        <el-form-item label="接收范围" required>
          <el-radio-group v-model="pubForm.targetType">
            <el-radio value="ALL">全校师生</el-radio>
            <el-radio value="ROLE">指定角色</el-radio>
            <el-radio value="TC">指定教学班</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="pubForm.targetType === 'ROLE'" label="目标角色" required>
          <el-select v-model="pubForm.targetRole" style="width: 100%">
            <el-option label="全体学生" value="STUDENT" />
            <el-option label="全体教师" value="TEACHER" />
            <el-option label="管理员" value="ADMIN" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="pubForm.targetType === 'TC'" label="教学班" required>
          <el-select v-model="pubForm.tcId" filterable placeholder="选择教学班" style="width: 100%">
            <el-option v-for="t in tcs" :key="t.tcId" :label="`${t.courseName}（${t.tcCode}）`" :value="t.tcId" />
          </el-select>
        </el-form-item>
        <el-form-item label="标题" required>
          <el-input v-model.trim="pubForm.title" maxlength="100" placeholder="请输入通知标题" />
        </el-form-item>
        <el-form-item label="正文内容" required>
          <el-input v-model="pubForm.content" type="textarea" :rows="6" maxlength="1000" placeholder="请输入通知正文" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="pubVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitPublish">发布</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { getTeachingClasses } from '@/api/base'
import { getNotices, getNoticeDetail, markAllNoticesRead, publishNotice, deleteNotice, getUnreadCount } from '@/api/teachRun'

const store = useUserStore()
const route = useRoute()
const noticeType = ref('')
const onlyUnread = ref(false)
const list = ref([])
const total = ref(0)
const page = ref(1)
const size = 10
const loading = ref(false)
const unreadCount = ref(0)

const detailVisible = ref(false)
const current = ref(null)
const pubVisible = ref(false)
const saving = ref(false)
const pubForm = ref({})
const tcs = ref([])

function typeLabel(t) {
  return { NOTICE: '学校通知', SCHEDULE: '调课通知', EXAM: '考试通知' }[t] || '通知'
}
function typeTag(t) {
  return { NOTICE: 'primary', SCHEDULE: 'warning', EXAM: 'danger' }[t] || 'info'
}

async function refreshBadge() {
  unreadCount.value = (await getUnreadCount()) || 0
  // 同步刷新侧边栏顶部的铃铛角标（通过自定义事件）
  window.dispatchEvent(new CustomEvent('notice-badge-refresh'))
}

async function load() {
  loading.value = true
  try {
    const res = await getNotices({ noticeType: noticeType.value || undefined, onlyUnread: onlyUnread.value, page: page.value, size })
    list.value = res.records || []
    total.value = res.total || 0
  } finally { loading.value = false }
}
function reload() { page.value = 1; load() }

async function openDetail(item) {
  const detail = await getNoticeDetail(item.noticeId)
  current.value = detail
  detailVisible.value = true
  load()
  refreshBadge()
}

async function readAll() {
  await markAllNoticesRead()
  ElMessage.success('已将所有通知标记为已读')
  load()
  refreshBadge()
}

async function openPublish() {
  if (!tcs.value.length) {
    const res = await getTeachingClasses({ page: 1, size: 100 })
    tcs.value = res.records || []
  }
  pubForm.value = { title: '', content: '', noticeType: 'NOTICE', targetType: 'ALL', targetRole: 'STUDENT', tcId: null }
  pubVisible.value = true
}

async function submitPublish() {
  const f = pubForm.value
  if (!f.title.trim() || !f.content.trim()) return ElMessage.warning('请填写通知标题与正文')
  if (f.targetType === 'ROLE' && !f.targetRole) return ElMessage.warning('请选择目标角色')
  if (f.targetType === 'TC' && !f.tcId) return ElMessage.warning('请选择教学班')
  saving.value = true
  try {
    await publishNotice({
      title: f.title.trim(), content: f.content.trim(), noticeType: f.noticeType,
      targetType: f.targetType, targetRole: f.targetType === 'ROLE' ? f.targetRole : null,
      tcId: f.targetType === 'TC' ? f.tcId : null
    })
    ElMessage.success('通知发布成功')
    pubVisible.value = false
    reload()
  } finally { saving.value = false }
}

async function remove(item) {
  try {
    await ElMessageBox.confirm(`确定删除通知“${item.title}”吗？`, '提示', { type: 'warning' })
  } catch (e) { return }
  await deleteNotice(item.noticeId)
  ElMessage.success('删除成功')
  load()
  refreshBadge()
}

onMounted(() => {
  if (route.query.type) noticeType.value = String(route.query.type)
  load()
  refreshBadge()
})
</script>

<style scoped>
.head-btns { display: flex; gap: 8px; }
.toolbar { display: flex; justify-content: space-between; flex-wrap: wrap; gap: 10px; margin-bottom: 12px; }
.left-tools { display: flex; align-items: center; flex-wrap: wrap; gap: 14px; }
.notice-item {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  padding: 14px 10px;
  border-bottom: 1px solid #f1f5f9;
  cursor: pointer;
  border-radius: 6px;
  transition: background 0.15s;
}
.notice-item:hover { background: #f8fafc; }
.unread-dot { display: inline-block; width: 8px; height: 8px; border-radius: 50%; background: #ef4444; margin-top: 8px; }
.dot-col { width: 10px; flex-shrink: 0; }
.main-col { flex: 1; min-width: 0; }
.title-row { display: flex; align-items: center; gap: 10px; flex-wrap: wrap; }
.n-title { font-size: 15px; color: #334155; font-weight: 500; }
.notice-item.unread .n-title { font-weight: 700; color: #0f172a; }
.preview {
  font-size: 13px; color: #64748b; margin-top: 6px;
  overflow: hidden; text-overflow: ellipsis; white-space: nowrap;
}
.meta { display: flex; flex-wrap: wrap; gap: 18px; font-size: 12px; color: #94a3b8; margin-top: 6px; }
.ops-col { flex-shrink: 0; }
.d-head { display: flex; align-items: center; gap: 10px; }
.d-title { font-size: 16px; font-weight: 600; color: #0f172a; }
.d-meta { display: flex; flex-wrap: wrap; gap: 16px; color: #94a3b8; font-size: 12px; padding-bottom: 12px; border-bottom: 1px solid #e5e7eb; }
.d-content { white-space: pre-wrap; line-height: 1.8; color: #334155; font-size: 14px; padding: 16px 2px 4px; }
</style>
