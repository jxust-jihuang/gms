<template>
  <el-card shadow="hover" class="stat-card" :body-style="{ padding: '16px' }">
    <div class="stat-inner">
      <div class="stat-icon" :style="{ background: color + '1a', color }">
        <el-icon :size="22"><component :is="icon || 'DataLine'" /></el-icon>
      </div>
      <div class="stat-content">
        <div class="stat-title">{{ title }}</div>
        <div class="stat-value">
          {{ display }}<span v-if="suffix" class="stat-suffix">{{ suffix }}</span>
        </div>
        <div v-if="hint" class="stat-hint">{{ hint }}</div>
      </div>
    </div>
  </el-card>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  title: { type: String, default: '' },
  value: { type: [Number, String], default: 0 },
  suffix: { type: String, default: '' },
  hint: { type: String, default: '' },
  icon: { type: String, default: 'DataLine' },
  color: { type: String, default: '#2f6bff' }
})

const display = computed(() => (props.value === null || props.value === undefined || props.value === '' ? '-' : props.value))
</script>

<style scoped>
.stat-card {
  border-radius: 10px;
  border: 1px solid #edf0f5;
}

.stat-inner {
  display: flex;
  align-items: center;
  gap: 14px;
}

.stat-icon {
  width: 46px;
  height: 46px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stat-content {
  min-width: 0;
}

.stat-title {
  color: #6b7280;
  font-size: 13px;
  margin-bottom: 4px;
}

.stat-value {
  font-size: 24px;
  font-weight: 700;
  line-height: 1.2;
  color: #1f2329;
}

.stat-suffix {
  font-size: 13px;
  font-weight: 400;
  color: #6b7280;
  margin-left: 4px;
}

.stat-hint {
  margin-top: 4px;
  font-size: 12px;
  color: #8a9099;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
</style>
