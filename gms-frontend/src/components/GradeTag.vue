<template>
  <el-tag :type="type" :effect="effect" size="small" disable-transitions>{{ label }}</el-tag>
</template>

<script setup>
import { computed } from 'vue'
import { gradeStatusLabel, gradeStatusType } from '@/utils/format'

const props = defineProps({
  status: { type: String, default: '' },
  effect: { type: String, default: 'light' }
})

const label = computed(() => gradeStatusLabel(props.status))
const type = computed(() => gradeStatusType(props.status))
</script>
