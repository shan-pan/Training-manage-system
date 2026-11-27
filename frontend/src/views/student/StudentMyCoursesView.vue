<template>
  <div class="my-page">
    <div class="page-head">
      <div>
        <h1>我的课程</h1>
        <p>已购买课程与班级分配课程，点击卡片进入课程详情</p>
      </div>
      <el-button text type="primary" @click="router.push('/student/home')">
        去发现更多课程
        <el-icon><ArrowRight /></el-icon>
      </el-button>
    </div>

    <div class="stat-row">
      <div class="stat-card">
        <strong>{{ courses.length }}</strong>
        <span>全部课程</span>
      </div>
      <div class="stat-card">
        <strong>{{ purchased.length }}</strong>
        <span>已购买</span>
      </div>
      <div class="stat-card">
        <strong>{{ classCourses.length }}</strong>
        <span>班级课程</span>
      </div>
    </div>

    <div v-loading="loading" class="course-grid">
      <StudentCourseCard
        v-for="course in courses"
        :key="course.id"
        :course="course"
        :badge="course.badge"
        :progress="course.progress"
      />
    </div>

    <div v-if="!loading && !courses.length" class="empty-card">
      <el-empty description="还没有课程，先去商城挑一门吧" :image-size="100">
        <el-button type="primary" @click="router.push('/student/home')">去课程商城</el-button>
      </el-empty>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import StudentCourseCard from '@/components/student/StudentCourseCard.vue'
import { getPurchasedCourses } from '@/api/studentOrder'
import { getStudentClassCourses } from '@/api/studentProfile'
import { listStudentProgress } from '@/api/progress'
import { getAllCourses } from '@/api/studentLookup'
import { useStudentStore } from '@/stores/student'

const router = useRouter()
const store = useStudentStore()

const profile = computed(() => store.state.profile)
const loading = ref(false)
const purchased = ref([])
const classCourses = ref([])
const courseMap = ref({})
const progressMap = ref({})

const courses = computed(() => {
  const map = new Map()
  const currents = courseMap.value || {}

  purchased.value.forEach((item) => {
    const key = Number(item.couId)
    const current = currents[key] || {}
    map.set(key, {
      id: key,
      couName: current.couName || item.couName,
      couPic: current.couPic || item.couPic || '',
      couPrice: current.couPrice != null ? current.couPrice : item.couPrice,
      teaName: current.teaName || item.teaName,
      couIntroduction:
        current.couIntroduction || item.couIntroduction || '已购买课程，可随时回看章节',
      typeName: current.typeName || item.typeName || '课程',
      clicks: current.clicks != null ? current.clicks : item.clicks || 0,
      purchase: current.purchase != null ? current.purchase : item.purchase || 0,
      badge: '已购买',
      progress: progressMap.value[key] ? progressMap.value[key].progress : null
    })
  })

  classCourses.value.forEach((item) => {
    const key = Number(item.id)
    const current = currents[key] || {}
    if (map.has(key)) {
      const existing = map.get(key)
      map.set(key, {
        ...existing,
        typeName: current.typeName || item.typeName || existing.typeName,
        badge: '已购买 · 班级课程'
      })
    } else {
      map.set(key, {
        id: key,
        couName: current.couName || item.couName,
        couPic: current.couPic || item.couPic || '',
        couPrice: current.couPrice != null ? current.couPrice : item.couPrice,
        teaName: current.teaName || item.teaName,
        couIntroduction:
          current.couIntroduction || item.couIntroduction || '来自你所在班级的课程',
        typeName: current.typeName || item.typeName || item.className || '班级课程',
        clicks: current.clicks != null ? current.clicks : item.clicks || 0,
        purchase: current.purchase != null ? current.purchase : item.purchase || 0,
        badge: item.className ? `班级课程 · ${item.className}` : '班级课程',
        progress: progressMap.value[key] ? progressMap.value[key].progress : null
      })
    }
  })

  return [...map.values()]
})

async function loadData() {
  if (!profile.value) return
  loading.value = true
  try {
    const [purchasedData, classData, all, progressData] = await Promise.all([
      getPurchasedCourses(profile.value.id),
      getStudentClassCourses(profile.value.id),
      getAllCourses(),
      listStudentProgress(profile.value.id).catch(() => [])
    ])
    purchased.value = purchasedData || []
    classCourses.value = classData || []
    courseMap.value = Object.fromEntries(
      (all || []).map((course) => [Number(course.id), course])
    )
    progressMap.value = Object.fromEntries(
      (progressData || []).map((item) => [Number(item.couId), item])
    )
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  await store.init()
  await loadData()
})
</script>

<style scoped>
.my-page {
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px 20px 48px;
}

.page-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 16px;
}

.page-head h1 {
  margin: 0 0 4px;
  font-size: 22px;
  color: #1f2d3d;
  font-weight: 600;
}

.page-head p {
  margin: 0;
  font-size: 12px;
  color: #94a3b8;
}

.stat-row {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 14px;
  margin-bottom: 20px;
}

.stat-card {
  background: #fff;
  border: 1px solid var(--border-soft);
  border-radius: 14px;
  padding: 16px 20px;
  display: flex;
  align-items: baseline;
  gap: 10px;
}

.stat-card strong {
  font-size: 26px;
  color: #1f2d3d;
  font-weight: 600;
}

.stat-card span {
  font-size: 12px;
  color: #94a3b8;
}

.course-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 18px;
  min-height: 200px;
}

.empty-card {
  background: #fff;
  border: 1px solid var(--border-soft);
  border-radius: 16px;
  padding: 40px 20px;
}

@media (max-width: 640px) {
  .my-page {
    padding: 16px 12px 32px;
  }

  .page-head {
    align-items: flex-start;
    flex-direction: column;
  }

  .stat-row {
    grid-template-columns: 1fr;
  }

  .course-grid {
    grid-template-columns: 1fr;
  }
}
</style>
