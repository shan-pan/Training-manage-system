<template>
  <router-link :to="`/student/course/${course.id}`" class="course-card">
    <div class="cover" :style="{ background: gradient }">
      <img v-if="showImage" :src="course.couPic" alt="" @error="broken = true" />
      <span v-else class="cover-initial">{{ initial }}</span>
      <span class="type-tag">{{ course.typeName || '课程' }}</span>
      <span v-if="badge" class="badge-tag">{{ badge }}</span>
    </div>

    <div class="body">
      <h3 class="title ellipsis-2">{{ course.couName }}</h3>
      <p class="intro ellipsis-2">{{ course.couIntroduction || '暂无课程简介' }}</p>

      <div v-if="progress !== null && progress !== undefined" class="progress-row">
        <el-progress :percentage="Number(progress)" :stroke-width="6" />
      </div>

      <div class="meta">
        <span class="teacher">{{ course.teaName || '讲师' }}</span>
        <span class="dot" />
        <span>{{ course.clicks || 0 }} 人浏览</span>
      </div>

      <div class="footer">
        <div class="price">
          <strong>{{ formatPrice(course.couPrice) }}</strong>
          <span>{{ points }} 积分</span>
        </div>
        <span class="purchase">{{ course.purchase || 0 }} 人已购</span>
      </div>
    </div>
  </router-link>
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import { formatPrice } from '@/utils/format'

const props = defineProps({
  course: { type: Object, required: true },
  badge: { type: String, default: '' },
  progress: { type: Number, default: null }
})

const broken = ref(false)

watch(
  () => props.course.couPic,
  () => {
    broken.value = false
  }
)

const showImage = computed(() => {
  const src = props.course.couPic
  if (!src || broken.value) return false
  return (
    src.startsWith('blob:') ||
    src.startsWith('data:') ||
    src.startsWith('http') ||
    src.startsWith('/uploads/')
  )
})

const initial = computed(() => String(props.course.couName || '课').slice(0, 1))

const points = computed(() => Number(props.course.couPrice || 0) * 10)

const PALETTE = [
  'linear-gradient(135deg, #1e3a8a, #3b82f6)',
  'linear-gradient(135deg, #0f766e, #2dd4bf)',
  'linear-gradient(135deg, #7c3aed, #c084fc)',
  'linear-gradient(135deg, #b45309, #fbbf24)',
  'linear-gradient(135deg, #be123c, #fb7185)',
  'linear-gradient(135deg, #0369a1, #38bdf8)'
]

const gradient = computed(() => {
  const text = String(props.course.couName || 'course')
  let hash = 0
  for (let i = 0; i < text.length; i += 1) hash = (hash + text.charCodeAt(i)) % 997
  return PALETTE[hash % PALETTE.length]
})
</script>

<style scoped>
.course-card {
  display: flex;
  flex-direction: column;
  background: #fff;
  border: 1px solid var(--border-soft);
  border-radius: 14px;
  overflow: hidden;
  box-shadow: 0 1px 2px rgba(15, 23, 42, 0.04);
  transition: transform 0.18s ease, box-shadow 0.18s ease, border-color 0.18s ease;
  height: 100%;
}

.course-card:hover {
  transform: translateY(-3px);
  border-color: #bfdbfe;
  box-shadow: 0 18px 36px -24px rgba(37, 99, 235, 0.55);
}

.cover {
  position: relative;
  aspect-ratio: 16 / 9;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.cover-initial {
  font-size: 44px;
  font-weight: 700;
  color: rgba(255, 255, 255, 0.92);
  letter-spacing: 2px;
  text-shadow: 0 8px 24px rgba(15, 23, 42, 0.35);
}

.type-tag,
.badge-tag {
  position: absolute;
  top: 10px;
  padding: 2px 8px;
  border-radius: 999px;
  font-size: 11px;
  line-height: 18px;
  backdrop-filter: blur(6px);
}

.type-tag {
  left: 10px;
  background: rgba(15, 23, 42, 0.4);
  color: #e2e8f0;
}

.badge-tag {
  right: 10px;
  background: rgba(245, 158, 11, 0.92);
  color: #fff;
}

.body {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 14px 16px 16px;
  flex: 1;
}

.title {
  margin: 0;
  font-size: 15px;
  font-weight: 600;
  line-height: 1.45;
  color: #1f2d3d;
  min-height: 44px;
}

.intro {
  margin: 0;
  font-size: 12px;
  line-height: 1.55;
  color: #94a3b8;
  min-height: 37px;
}

.progress-row {
  padding: 2px 0;
}

.meta {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  color: #94a3b8;
}

.teacher {
  color: #64748b;
}

.dot {
  width: 3px;
  height: 3px;
  border-radius: 50%;
  background: #cbd5e1;
}

.footer {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  margin-top: auto;
  padding-top: 6px;
}

.price {
  display: flex;
  align-items: baseline;
  gap: 6px;
}

.price strong {
  font-size: 18px;
  color: #dc2626;
  font-weight: 600;
}

.price span {
  font-size: 11px;
  color: #f59e0b;
}

.purchase {
  font-size: 11px;
  color: #cbd5e1;
}
</style>
