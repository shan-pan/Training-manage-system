<template>
  <el-drawer
    :model-value="visible"
    title="课程详情"
    size="560px"
    :close-on-click-modal="false"
    @update:model-value="$emit('update:visible', $event)"
  >
    <div v-loading="loading" class="detail-drawer">
      <el-empty
        v-if="!loading && loadError"
        description="课程详情加载失败"
        :image-size="80"
      >
        <el-button type="primary" @click="loadDetail">重新加载</el-button>
      </el-empty>

      <template v-else-if="courseInfo">
        <div class="hero">
          <CourseCover :src="courseInfo.couPic" :name="courseInfo.couName" :size="76" />
          <div class="hero-main">
            <div class="title-row">
              <h2 class="title">{{ courseInfo.couName || '未命名课程' }}</h2>
              <el-tag :type="statusType" size="small" effect="plain">
                {{ statusText }}
              </el-tag>
            </div>
            <p class="intro">{{ courseInfo.couIntroduction || '暂无课程简介' }}</p>
          </div>
        </div>

        <el-descriptions class="info" :column="2" border>
          <el-descriptions-item label="课程 ID">{{ courseInfo.id }}</el-descriptions-item>
          <el-descriptions-item label="课程状态">{{ statusText }}</el-descriptions-item>
          <el-descriptions-item label="课程分类" :span="2">{{ categoryText }}</el-descriptions-item>
          <el-descriptions-item label="授课教师">{{ teacherText }}</el-descriptions-item>
          <el-descriptions-item label="章节数">{{ courseInfo.couCataNum ?? 0 }}</el-descriptions-item>
          <el-descriptions-item label="课程价格">{{ formatPrice(courseInfo.couPrice) }}</el-descriptions-item>
          <el-descriptions-item label="兑换积分">{{ requiredPoints }} 积分</el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ formatDateTime(courseInfo.createTime) }}</el-descriptions-item>
          <el-descriptions-item label="更新时间">{{ formatDateTime(courseInfo.updateTime) }}</el-descriptions-item>
        </el-descriptions>

        <div class="section">
          <h3 class="section-title">课程简介</h3>
          <p class="section-text">{{ courseInfo.couIntroduction || '暂无课程简介' }}</p>
        </div>
      </template>
    </div>

    <template #footer>
      <el-button @click="$emit('update:visible', false)">关闭</el-button>
    </template>
  </el-drawer>
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import CourseCover from '@/components/CourseCover.vue'
import { getCourseDetail } from '@/api/course'
import { formatDateTime, formatPrice } from '@/utils/format'

const props = defineProps({
  visible: { type: Boolean, default: false },
  course: { type: Object, default: null }
})

defineEmits(['update:visible'])

const loading = ref(false)
const loadError = ref(false)
const detail = ref(null)

// 详情接口返回 CourseVO（含分类/教师名称）；列表行用于加载期间的占位。
const courseInfo = computed(() => {
  const row = props.course || {}
  const fetched = (detail.value && detail.value.course) || {}
  if (!row.id && !fetched.id) return null
  return { ...row, ...fetched }
})

const statusText = computed(() => {
  const status = Number(courseInfo.value && courseInfo.value.status)
  if (status === 0) return '草稿'
  if (status === 1) return '上架'
  if (status === 2) return '下架'
  return '—'
})

const statusType = computed(() => {
  const status = Number(courseInfo.value && courseInfo.value.status)
  if (status === 1) return 'success'
  if (status === 2) return 'info'
  return 'warning'
})

const categoryText = computed(() => {
  const info = courseInfo.value || {}
  if (info.parentTypeName && info.typeName) return `${info.parentTypeName} / ${info.typeName}`
  return info.typeName || info.parentTypeName || '—'
})

const teacherText = computed(() => {
  const info = courseInfo.value || {}
  if (info.teaName) return info.teaName
  return info.teaId ? `教师 #${info.teaId}` : '—'
})

// 与学生端保持一致：1 元 = 10 积分
const requiredPoints = computed(() => Number((courseInfo.value && courseInfo.value.couPrice) || 0) * 10)

watch(
  () => [props.visible, props.course && props.course.id],
  ([visible]) => {
    if (visible) loadDetail()
  }
)

async function loadDetail() {
  const id = props.course && props.course.id
  if (!id) return
  loading.value = true
  loadError.value = false
  detail.value = null
  try {
    detail.value = await getCourseDetail(id)
  } catch (e) {
    loadError.value = true
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.detail-drawer {
  min-height: 240px;
}

.hero {
  display: flex;
  gap: 16px;
  align-items: flex-start;
  padding-bottom: 18px;
  border-bottom: 1px solid #eef2f7;
}

.hero-main {
  flex: 1;
  min-width: 0;
}

.title-row {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.title {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #1f2d3d;
  line-height: 1.4;
}

.intro {
  margin: 6px 0 0;
  font-size: 13px;
  line-height: 1.7;
  color: #64748b;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.info {
  margin-top: 18px;
}

.section {
  margin-top: 20px;
}

.section-title {
  margin: 0 0 8px;
  font-size: 14px;
  font-weight: 600;
  color: #1f2d3d;
}

.section-text {
  margin: 0;
  font-size: 13px;
  line-height: 1.8;
  color: #475569;
  white-space: pre-wrap;
  word-break: break-word;
}
</style>
