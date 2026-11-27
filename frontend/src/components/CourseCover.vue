<template>
  <div
    class="course-cover"
    :style="{ width: `${size}px`, height: `${size}px`, background: gradient }"
  >
    <img v-if="showImage" :src="src" alt="" @error="broken = true" />
    <span v-else class="initial">{{ initial }}</span>
  </div>
</template>

<script setup>
import { computed, ref, watch } from 'vue'

const props = defineProps({
  src: { type: String, default: '' },
  name: { type: String, default: '' },
  size: { type: Number, default: 44 }
})

const broken = ref(false)

watch(
  () => props.src,
  () => {
    broken.value = false
  }
)

const showImage = computed(() => {
  if (!props.src || broken.value) return false
  return (
    props.src.startsWith('blob:') ||
    props.src.startsWith('data:') ||
    props.src.startsWith('http') ||
    props.src.startsWith('/uploads/')
  )
})

const initial = computed(() => String(props.name || '课').slice(0, 1))

const PALETTE = [
  'linear-gradient(135deg, #2563eb, #60a5fa)',
  'linear-gradient(135deg, #7c3aed, #c084fc)',
  'linear-gradient(135deg, #0f766e, #2dd4bf)',
  'linear-gradient(135deg, #b45309, #fbbf24)',
  'linear-gradient(135deg, #be123c, #fb7185)'
]

const gradient = computed(() => {
  const text = String(props.name || 'course')
  let hash = 0
  for (let i = 0; i < text.length; i += 1) hash = (hash + text.charCodeAt(i)) % 997
  return PALETTE[hash % PALETTE.length]
})
</script>

<style scoped>
.course-cover {
  border-radius: 8px;
  overflow: hidden;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  flex: 0 0 auto;
  color: #fff;
  box-shadow: inset 0 0 0 1px rgba(255, 255, 255, 0.12);
}

.course-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.initial {
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 1px;
}
</style>
