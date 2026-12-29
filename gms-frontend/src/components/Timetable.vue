<template>
  <div class="tt-wrap">
    <!-- 宽屏：周课表格子视图（周一至周日 × 第1~12节） -->
    <div v-if="!isMobile" class="tt-scroll">
      <div class="tt-grid">
        <div class="tt-corner">节次</div>
        <div v-for="d in 7" :key="'h' + d" class="tt-head">{{ dayNames[d - 1] }}</div>
        <!-- 背景网格 -->
        <template v-for="p in 12" :key="'bg' + p">
          <div class="tt-period" :style="{ gridColumn: 1, gridRow: p + 1 }">
            <div class="p-num">{{ p }}</div>
            <div class="p-time">{{ periodTimes[p - 1] }}</div>
          </div>
          <div v-for="d in 7" :key="'c' + p + '-' + d" class="tt-cell" :style="{ gridColumn: d + 1, gridRow: p + 1 }"></div>
        </template>
        <!-- 课程块（跨节次合并） -->
        <div
          v-for="(item, idx) in items"
          :key="item.tcId + '-' + idx"
          class="tt-course"
          :style="courseStyle(item)"
          :title="`${item.courseName}\n${item.tcCode}\n${item.schedule}\n任课教师：${item.teacherName}`"
        >
          <div class="c-name">{{ item.courseName }}</div>
          <div class="c-info">@{{ item.room }}</div>
          <div v-if="spanOf(item) >= 2" class="c-info">{{ item.teacherName }} · {{ item.startPeriod }}-{{ item.endPeriod }}节</div>
        </div>
      </div>
      <el-empty v-if="!items.length" description="该学期暂无排课记录" :image-size="80" />
    </div>

    <!-- 窄屏（<768px）：按天分组的课程卡片，适配手机操作 -->
    <div v-else class="tt-mobile">
      <el-tabs v-model="activeDay">
        <el-tab-pane v-for="d in 7" :key="d" :label="dayNames[d - 1]" :name="String(d)" />
      </el-tabs>
      <div v-if="dayItems.length" class="m-list">
        <div v-for="(item, i) in dayItems" :key="i" class="m-card" :style="{ borderLeftColor: colorOf(item).border }">
          <div class="m-head">
            <span class="m-name">{{ item.courseName }}</span>
            <el-tag size="small" effect="plain">{{ item.startPeriod }}-{{ item.endPeriod }}节</el-tag>
          </div>
          <div class="m-row">上课时间：第 {{ item.startPeriod }}～{{ item.endPeriod }} 节</div>
          <div class="m-row">上课地点：{{ item.room }}</div>
          <div class="m-row">任课教师：{{ item.teacherName }}</div>
          <div class="m-row muted">教学班：{{ item.tcCode }}</div>
        </div>
      </div>
      <el-empty v-else description="当天没有课程安排" :image-size="80" />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'

const props = defineProps({
  items: { type: Array, default: () => [] }
})

const dayNames = ['周一', '周二', '周三', '周四', '周五', '周六', '周日']
const periodTimes = [
  '08:00', '08:55', '10:00', '10:55', '14:00', '14:55',
  '15:50', '16:45', '19:00', '19:55', '20:50', '21:30'
]

const palette = [
  { bg: '#eef4ff', border: '#3b82f6', text: '#1e40af' },
  { bg: '#ecfdf5', border: '#10b981', text: '#065f46' },
  { bg: '#fff7ed', border: '#f59e0b', text: '#92400e' },
  { bg: '#f5f3ff', border: '#8b5cf6', text: '#5b21b6' },
  { bg: '#fef2f2', border: '#ef4444', text: '#991b1b' },
  { bg: '#ecfeff', border: '#06b6d4', text: '#155e75' },
  { bg: '#fdf2f8', border: '#ec4899', text: '#9d174d' }
]

const width = ref(window.innerWidth)
const isMobile = computed(() => width.value < 768)
const activeDay = ref('1')

function onResize() {
  width.value = window.innerWidth
}
onMounted(() => window.addEventListener('resize', onResize))
onBeforeUnmount(() => window.removeEventListener('resize', onResize))

const dayItems = computed(() => {
  return props.items
    .filter((i) => i.dayOfWeek === Number(activeDay.value))
    .sort((a, b) => a.startPeriod - b.startPeriod)
})

function spanOf(item) {
  return (item.endPeriod || item.startPeriod) - item.startPeriod + 1
}

function colorOf(item) {
  return palette[Math.abs(Number(item.tcId) || 0) % palette.length]
}

function courseStyle(item) {
  const c = colorOf(item)
  return {
    gridColumn: `${item.dayOfWeek + 1}`,
    gridRow: `${item.startPeriod + 1} / span ${spanOf(item)}`,
    background: c.bg,
    borderLeft: `3px solid ${c.border}`,
    color: c.text
  }
}
</script>

<style scoped>
.tt-scroll {
  overflow-x: auto;
  padding-bottom: 4px;
}
.tt-grid {
  display: grid;
  grid-template-columns: 64px repeat(7, minmax(118px, 1fr));
  min-width: 890px;
  border-top: 1px solid #e5e7eb;
  border-left: 1px solid #e5e7eb;
  border-radius: 6px;
  overflow: hidden;
}
.tt-corner, .tt-head {
  height: 42px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f8fafc;
  font-weight: 600;
  font-size: 13px;
  color: #334155;
  border-right: 1px solid #e5e7eb;
  border-bottom: 1px solid #e5e7eb;
}
.tt-period {
  background: #fafbfc;
  border-right: 1px solid #e5e7eb;
  border-bottom: 1px solid #e5e7eb;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 2px;
}
.p-num {
  font-size: 13px;
  font-weight: 600;
  color: #475569;
}
.p-time {
  font-size: 11px;
  color: #94a3b8;
}
.tt-cell {
  border-right: 1px solid #f1f5f9;
  border-bottom: 1px solid #e5e7eb;
  background: #ffffff;
}
.tt-course {
  margin: 3px;
  border-radius: 6px;
  padding: 6px 8px;
  overflow: hidden;
  cursor: pointer;
  z-index: 2;
  transition: transform 0.15s ease, box-shadow 0.15s ease;
}
.tt-course:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(15, 23, 42, 0.12);
}
.c-name {
  font-size: 13px;
  font-weight: 600;
  line-height: 1.35;
  margin-bottom: 4px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.c-info {
  font-size: 11px;
  opacity: 0.88;
  line-height: 1.4;
}
.m-card {
  background: #fff;
  border: 1px solid #e5e7eb;
  border-left: 4px solid #3b82f6;
  border-radius: 8px;
  padding: 12px 14px;
  margin-bottom: 10px;
}
.m-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}
.m-name {
  font-weight: 600;
  font-size: 15px;
}
.m-row {
  font-size: 13px;
  color: #475569;
  line-height: 1.7;
}
.muted {
  color: #94a3b8;
  font-size: 12px;
}
</style>
