<template>
  <el-tag
    v-if="type === 'practice'"
    :type="practiceMeta.type"
    effect="light"
    round
    size="small"
  >
    {{ practiceMeta.label }}
  </el-tag>
  <el-tag
    v-else-if="type === 'adopt'"
    :type="Number(value) > 0 ? 'success' : 'info'"
    effect="light"
    round
    size="small"
  >
    {{ Number(value) > 0 ? '已采纳' : '未采纳' }}
  </el-tag>
  <span v-else>-</span>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  type: { type: String, default: 'practice' },
  value: { type: [Number, String], default: 0 }
})

const PRACTICE_MAP = {
  0: { label: '未开始', type: 'info' },
  1: { label: '进行中', type: 'warning' },
  2: { label: '已结束', type: 'success' }
}

const practiceMeta = computed(
  () => PRACTICE_MAP[Number(props.value)] || { label: '未知', type: 'info' }
)
</script>
