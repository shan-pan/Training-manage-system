<template>
  <div class="detail-page">
    <el-breadcrumb separator="/" class="crumb">
      <el-breadcrumb-item :to="{ path: '/student/home' }">课程商城</el-breadcrumb-item>
      <el-breadcrumb-item>课程详情</el-breadcrumb-item>
    </el-breadcrumb>

    <div v-if="loading" v-loading="true" class="detail-loading" />

    <el-empty
      v-else-if="!course"
      description="课程不存在或已下架"
      :image-size="90"
    >
      <el-button type="primary" @click="router.push('/student/home')">返回课程商城</el-button>
    </el-empty>

    <template v-else>
      <div v-loading="loading" class="detail-card">
        <div class="cover" :style="{ background: gradient }">
          <img v-if="showImage" :src="course.couPic" alt="" @error="broken = true" />
          <span v-else class="cover-initial">{{ initial }}</span>
          <span class="type-tag">
            {{ course.parentTypeName ? `${course.parentTypeName} · ` : '' }}{{ course.typeName }}
          </span>
        </div>

        <div class="info">
          <div class="title-row">
            <h1>{{ course.couName }}</h1>
            <el-tag v-if="purchased" type="success" effect="dark" round>已购买</el-tag>
          </div>

          <p class="intro">{{ course.couIntroduction || '暂无课程简介' }}</p>

          <div class="meta-row">
            <span><el-icon><User /></el-icon>{{ course.teaName }}</span>
            <span><el-icon><View /></el-icon>{{ course.clicks || 0 }} 人浏览</span>
            <span><el-icon><ShoppingBag /></el-icon>{{ course.purchase || 0 }} 人已购</span>
            <span><el-icon><Collection /></el-icon>{{ collectionCount }} 收藏</span>
            <span><el-icon><Star /></el-icon>{{ fancyCount }} 点赞</span>
          </div>

          <div class="price-row">
            <div class="price">{{ formatPrice(course.couPrice) }}</div>
            <div class="points">或 {{ points }} 积分兑换</div>
            <div class="points-tip">1 元 = 10 积分</div>
          </div>

          <div class="action-row">
            <el-button
              :type="isCollected ? 'warning' : 'default'"
              plain
              @click="toggleCollection"
            >
              <el-icon><Star /></el-icon>
              {{ isCollected ? '已收藏' : '收藏' }}
            </el-button>

            <el-button
              :type="isFancied ? 'danger' : 'default'"
              plain
              @click="toggleFancy"
            >
              <el-icon><Pointer /></el-icon>
              {{ isFancied ? '已点赞' : '点赞' }}
            </el-button>

            <el-button
              v-if="!purchased"
              type="primary"
              plain
              :disabled="inCart"
              :loading="cartLoading"
              @click="handleAddCart"
            >
              <el-icon><ShoppingCart /></el-icon>
              {{ inCart ? '已在购物车' : '加入购物车' }}
            </el-button>

            <el-button
              v-if="!purchased"
              type="primary"
              :loading="buying"
              @click="handleBuyNow"
            >
              立即购买 · {{ points }} 积分
            </el-button>

            <el-button v-if="purchased" type="success" @click="scrollToChapters">
              <el-icon><Reading /></el-icon>
              去学习
            </el-button>
          </div>

          <div class="balance-row">
            当前积分：<strong>{{ studentPoints }}</strong>
            <span class="balance-tip">签到、购买会实时更新</span>
          </div>
        </div>
      </div>

      <div class="detail-body">
        <el-tabs v-model="activeTab" class="detail-tabs">
          <el-tab-pane label="课程介绍" name="intro">
            <div class="section-card">
              <h3>课程简介</h3>
              <p class="long-text">{{ course.couIntroduction || '暂无课程简介' }}</p>

              <h3 class="chapter-heading">
                课程章节
                <span class="count">{{ chapters.length }} 节</span>
              </h3>

              <div v-if="purchased" class="progress-row">
                <span>课程进度</span>
                <el-progress :percentage="courseProgress" :stroke-width="8" />
              </div>

              <div class="chapter-list">
                <div v-for="chapter in chapters" :key="chapter.id" class="chapter-item">
                  <div class="chapter-index">{{ chapter.chaIndex }}</div>
                  <div class="chapter-main">
                    <div class="chapter-title">{{ chapter.chaTitle }}</div>
                    <div class="chapter-sub">
                      {{ chapter.chaUrl ? '含视频内容' : '暂无视频' }}
                      <span v-if="chapterState(chapter.id).learnedStatus === 1" class="done-text">· 已学完</span>
                    </div>
                  </div>
                  <el-button
                    v-if="purchased && chapterState(chapter.id).learnedStatus !== 1"
                    link
                    type="primary"
                    @click="markChapterDone(chapter)"
                  >
                    标记完成
                  </el-button>
                  <el-tag
                    :type="chapterState(chapter.id).learnedStatus === 1 ? 'success' : (purchased ? 'info' : 'info')"
                    size="small"
                    effect="plain"
                    round
                  >
                    {{ chapterState(chapter.id).learnedStatus === 1 ? '已学完' : (purchased ? '可学习' : '购买后解锁') }}
                  </el-tag>
                </div>
                <el-empty v-if="!chapters.length" description="暂无章节" :image-size="70" />
              </div>
            </div>
          </el-tab-pane>

          <el-tab-pane :label="`实践活动 (${practices.length})`" name="practice">
            <div class="section-card">
              <div v-if="practices.length" class="practice-list">
                <div v-for="item in practices" :key="item.id" class="practice-item">
                  <div class="practice-main">
                    <div class="practice-title">{{ item.praName }}</div>
                    <div class="practice-meta">
                      <span><el-icon><Location /></el-icon>{{ item.praSite }}</span>
                      <span>
                        <el-icon><Clock /></el-icon>
                        {{ formatDateTime(item.startTime) }} ~ {{ formatDateTime(item.endTime) }}
                      </span>
                    </div>
                    <p class="practice-desc">{{ item.praMain || '暂无实践内容描述' }}</p>
                  </div>
                  <div class="practice-actions">
                    <StatusTag type="practice" :value="item.status" />
                    <el-button
                      v-if="practiceEnrollment[item.id]"
                      size="small"
                      :loading="practiceLoading[item.id]"
                      @click="handlePracticeCancel(item)"
                    >
                      取消报名
                    </el-button>
                    <el-button
                      v-else
                      type="primary"
                      size="small"
                      :loading="practiceLoading[item.id]"
                      @click="handlePracticeSignup(item)"
                    >
                      报名
                    </el-button>
                  </div>
                </div>
              </div>
              <el-empty v-else description="该课程暂无实践活动" :image-size="80" />
            </div>
          </el-tab-pane>

          <el-tab-pane
            :label="`学员评价 (${statistics.totalCount || 0})`"
            name="appraise"
          >
            <div class="section-card">
              <div v-if="purchased" class="appraise-form">
                <div class="appraise-form-title">
                  {{ myAppraise ? '修改我的评价' : '写评价' }}
                </div>
                <div class="appraise-form-row">
                  <span>评分</span>
                  <el-rate v-model="appraiseForm.evaluateScore" />
                </div>
                <el-input
                  v-model="appraiseForm.couAppraise"
                  type="textarea"
                  :rows="3"
                  maxlength="500"
                  show-word-limit
                  placeholder="分享你的学习感受"
                />
                <div class="appraise-form-actions">
                  <el-button type="primary" :loading="appraiseSaving" @click="handleSubmitAppraise">
                    提交评价
                  </el-button>
                </div>
              </div>
              <div v-else class="appraise-form-hint">购买课程后可发表评价</div>

              <div class="rate-summary">
                <div class="rate-score">{{ statistics.averageScore || 0 }}</div>
                <div class="rate-main">
                  <el-rate
                    :model-value="statistics.averageScore || 0"
                    disabled
                    allow-half
                    show-score
                    score-template="{value}"
                  />
                  <div class="rate-count">共 {{ statistics.totalCount || 0 }} 条评价</div>
                </div>
              </div>

              <div v-if="statistics.appraises && statistics.appraises.length" class="review-list">
                <div
                  v-for="review in statistics.appraises"
                  :key="review.id"
                  class="review-item"
                >
                  <el-avatar :size="34" class="review-avatar">
                    {{ (review.studentName || '学').slice(0, 1) }}
                  </el-avatar>
                  <div class="review-main">
                    <div class="review-top">
                      <strong>{{ review.studentName || '匿名学员' }}</strong>
                      <el-rate :model-value="review.evaluateScore" disabled size="small" />
                      <span class="review-time">{{ formatDateTime(review.createTime) }}</span>
                    </div>
                    <p class="review-content">{{ review.couAppraise || '该学员未填写评价内容' }}</p>
                  </div>
                </div>
              </div>
              <el-empty v-else description="暂无学员评价" :image-size="80" />
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
    </template>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Clock,
  Collection,
  Location,
  Pointer,
  Reading,
  ShoppingBag,
  ShoppingCart,
  Star,
  User,
  View
} from '@element-plus/icons-vue'
import StatusTag from '@/components/StatusTag.vue'
import {
  checkPurchased,
  getAppraiseStatistics,
  getCourse,
  getCourseChapters,
  getCoursePractices,
  purchaseCourse
} from '@/api/studentCourse'
import { addToCart, checkCart } from '@/api/studentCart'
import { getStudentProfile } from '@/api/studentAuth'
import { getAllActiveStudents } from '@/api/studentLookup'
import { listChapterProgress, reportProgress } from '@/api/progress'
import { getMyCourseAppraise, submitAppraise } from '@/api/studentAppraise'
import {
  cancelPractice,
  checkPracticeEnrollment,
  signupPractice
} from '@/api/studentPractice'
import {
  addCollection,
  addFancy,
  checkCollection,
  checkFancy,
  getCollectionCount,
  getFancyCount,
  removeCollection,
  removeFancy
} from '@/api/studentProfile'
import { useStudentStore } from '@/stores/student'
import { formatDateTime, formatPrice } from '@/utils/format'

const route = useRoute()
const router = useRouter()
const store = useStudentStore()

const courseId = computed(() => Number(route.params.id))
const profile = computed(() => store.state.profile)
const studentPoints = computed(() =>
  profile.value ? Number(profile.value.stuScore || 0) : 0
)

const loading = ref(true)
const course = ref(null)
const chapters = ref([])
const practices = ref([])
const statistics = ref({ averageScore: 0, totalCount: 0, appraises: [] })
const allStudents = ref([])
const chapterProgress = ref({})

const courseProgress = computed(() => {
  if (!chapters.value.length) return 0
  const completed = chapters.value.filter(
    (chapter) => (chapterProgress.value[chapter.id] || {}).learnedStatus === 1
  ).length
  return Math.round((completed * 100) / chapters.value.length)
})

function chapterState(chapterId) {
  return chapterProgress.value[chapterId] || {}
}

const myAppraise = ref(null)
const appraiseSaving = ref(false)
const appraiseForm = reactive({
  evaluateScore: 5,
  couAppraise: ''
})

const practiceEnrollment = ref({})
const practiceLoading = ref({})

const purchased = ref(false)
const inCart = ref(false)
const isCollected = ref(false)
const isFancied = ref(false)
const collectionCount = ref(0)
const fancyCount = ref(0)

const activeTab = ref('intro')
const cartLoading = ref(false)
const buying = ref(false)
const broken = ref(false)

const points = computed(() =>
  course.value ? Number(course.value.couPrice || 0) * 10 : 0
)

const initial = computed(() =>
  course.value ? String(course.value.couName || '课').slice(0, 1) : '课'
)

const showImage = computed(() => {
  const src = course.value && course.value.couPic
  if (!src || broken.value) return false
  return (
    src.startsWith('blob:') ||
    src.startsWith('data:') ||
    src.startsWith('http') ||
    src.startsWith('/uploads/')
  )
})

const PALETTE = [
  'linear-gradient(135deg, #1e3a8a, #3b82f6)',
  'linear-gradient(135deg, #0f766e, #2dd4bf)',
  'linear-gradient(135deg, #7c3aed, #c084fc)',
  'linear-gradient(135deg, #b45309, #fbbf24)',
  'linear-gradient(135deg, #be123c, #fb7185)'
]

const gradient = computed(() => {
  const text = String((course.value && course.value.couName) || 'course')
  let hash = 0
  for (let i = 0; i < text.length; i += 1) hash = (hash + text.charCodeAt(i)) % 997
  return PALETTE[hash % PALETTE.length]
})

async function markChapterDone(chapter) {
  if (!profile.value) return
  await reportProgress({
    stuId: profile.value.id,
    couId: courseId.value,
    chapterId: chapter.id,
    position: 0,
    studyTime: 0,
    completed: true
  })
  chapterProgress.value = {
    ...chapterProgress.value,
    [chapter.id]: {
      chapterId: chapter.id,
      learnedStatus: 1,
      learnedDuration: (chapterState(chapter.id).learnedDuration || 0)
    }
  }
  ElMessage.success('已标记为学完')
}

async function loadAll() {
  const stuId = profile.value ? profile.value.id : null
  if (!stuId) {
    router.replace({
      path: '/student/login',
      query: { redirect: route.fullPath }
    })
    return
  }

  loading.value = true
  try {
    const [
      courseData,
      chapterData,
      practiceData,
      statData,
      purchasedData,
      collected,
      fancied,
      collCount,
      fancyCountData,
      cartStatus
    ] = await Promise.all([
      getCourse(courseId.value),
      getCourseChapters(courseId.value),
      getCoursePractices(courseId.value),
      getAppraiseStatistics(courseId.value),
      checkPurchased(stuId, courseId.value),
      checkCollection(stuId, courseId.value),
      checkFancy(stuId, courseId.value),
      getCollectionCount(courseId.value),
      getFancyCount(courseId.value),
      checkCart(stuId, courseId.value)
    ])

    course.value = courseData
    chapters.value = chapterData || []
    practices.value = practiceData || []
    purchased.value = Boolean(purchasedData && purchasedData.purchased)
    isCollected.value = Boolean(collected)
    isFancied.value = Boolean(fancied)
    collectionCount.value = Number(collCount) || 0
    fancyCount.value = Number(fancyCountData) || 0
    inCart.value = Boolean(cartStatus)

    // 学生姓名映射（评价统计不返回姓名）
    try {
      allStudents.value = (await getAllActiveStudents()) || []
    } catch (e) {
      allStudents.value = []
    }
    applyStatistics(statData)

    if (purchased.value) {
      await loadMyAppraise()
      try {
        const progressList = await listChapterProgress(stuId, courseId.value)
        chapterProgress.value = Object.fromEntries(
          (progressList || []).map((item) => [Number(item.chapterId), item])
        )
      } catch (e) {
        chapterProgress.value = {}
      }
    }
    await loadPracticeEnrollment(stuId)
  } finally {
    loading.value = false
  }
}

function applyStatistics(statData) {
  const studentMap = new Map(allStudents.value.map((item) => [item.id, item]))
  statistics.value = {
    averageScore: statData ? statData.averageScore : 0,
    totalCount: statData ? statData.totalCount : 0,
    appraises: ((statData && statData.appraises) || []).map((item) => ({
      ...item,
      studentName:
        item.studentName ||
        (studentMap.get(item.stuId) ? studentMap.get(item.stuId).stuName : `学员#${item.stuId}`)
    }))
  }
}

async function refreshStatistics() {
  try {
    applyStatistics(await getAppraiseStatistics(courseId.value))
  } catch (e) {
    // 拦截器已提示
  }
}

async function loadMyAppraise() {
  try {
    const mine = await getMyCourseAppraise(courseId.value)
    myAppraise.value = mine || null
    appraiseForm.evaluateScore = mine ? Number(mine.evaluateScore) || 5 : 5
    appraiseForm.couAppraise = mine ? mine.couAppraise || '' : ''
  } catch (e) {
    myAppraise.value = null
  }
}

async function handleSubmitAppraise() {
  if (!appraiseForm.couAppraise.trim()) {
    ElMessage.warning('请填写评价内容')
    return
  }
  appraiseSaving.value = true
  try {
    await submitAppraise({
      couId: courseId.value,
      couAppraise: appraiseForm.couAppraise.trim(),
      evaluateScore: appraiseForm.evaluateScore
    })
    ElMessage.success('评价已提交')
    await Promise.all([refreshStatistics(), loadMyAppraise()])
  } catch (e) {
    // 拦截器已提示
  } finally {
    appraiseSaving.value = false
  }
}

async function loadPracticeEnrollment(stuId) {
  if (!practices.value.length) {
    practiceEnrollment.value = {}
    return
  }
  const entries = await Promise.all(
    practices.value.map(async (practice) => {
      try {
        return [practice.id, Boolean(await checkPracticeEnrollment(stuId, practice.id))]
      } catch (e) {
        return [practice.id, false]
      }
    })
  )
  practiceEnrollment.value = Object.fromEntries(entries)
}

async function handlePracticeSignup(practice) {
  if (!profile.value) return
  practiceLoading.value = { ...practiceLoading.value, [practice.id]: true }
  try {
    await signupPractice({ stuId: profile.value.id, praId: practice.id })
    ElMessage.success('报名成功')
    await loadPracticeEnrollment(profile.value.id)
  } catch (e) {
    // 拦截器已提示
  } finally {
    practiceLoading.value = { ...practiceLoading.value, [practice.id]: false }
  }
}

async function handlePracticeCancel(practice) {
  if (!profile.value) return
  practiceLoading.value = { ...practiceLoading.value, [practice.id]: true }
  try {
    await cancelPractice(profile.value.id, practice.id)
    ElMessage.success('已取消报名')
    await loadPracticeEnrollment(profile.value.id)
  } catch (e) {
    // 拦截器已提示
  } finally {
    practiceLoading.value = { ...practiceLoading.value, [practice.id]: false }
  }
}

async function toggleCollection() {
  if (!profile.value || !course.value) return
  if (isCollected.value) {
    await removeCollection(profile.value.id, course.value.id)
    isCollected.value = false
    collectionCount.value = Math.max(0, collectionCount.value - 1)
    ElMessage.success('已取消收藏')
  } else {
    await addCollection(profile.value.id, course.value.id)
    isCollected.value = true
    collectionCount.value += 1
    ElMessage.success('收藏成功')
  }
}

async function toggleFancy() {
  if (!profile.value || !course.value) return
  if (isFancied.value) {
    await removeFancy(profile.value.id, course.value.id)
    isFancied.value = false
    fancyCount.value = Math.max(0, fancyCount.value - 1)
    ElMessage.success('已取消点赞')
  } else {
    await addFancy(profile.value.id, course.value.id)
    isFancied.value = true
    fancyCount.value += 1
    ElMessage.success('点赞成功')
  }
}

async function handleAddCart() {
  if (!profile.value || !course.value) return
  cartLoading.value = true
  try {
    const result = await addToCart(profile.value.id, course.value.id)
    if (result && result.success) {
      inCart.value = true
      store.setCartCount(result.cartCount)
      ElMessage.success(result.message || '已加入购物车')
    }
  } catch (e) {
    // 拦截器已提示
  } finally {
    cartLoading.value = false
  }
}

async function handleBuyNow() {
  if (!profile.value || !course.value) return

  try {
    await ElMessageBox.confirm(
      `将扣除 ${points.value} 积分购买「${course.value.couName}」，当前积分 ${studentPoints.value}。`,
      '确认购买',
      { type: 'warning', confirmButtonText: '确认购买', cancelButtonText: '取消' }
    )
  } catch (e) {
    return
  }

  buying.value = true
  try {
    const result = await purchaseCourse({
      stuId: profile.value.id,
      courseId: course.value.id,
      coursePrice: course.value.couPrice,
      courseName: course.value.couName,
      teacherName: course.value.teaName,
      coursePic: course.value.couPic
    })

    if (result && result.success) {
      purchased.value = true
      inCart.value = false

      // 购买接口只返回成功标识，剩余积分以服务端最新资料为准
      let remaining = null
      try {
        const fresh = await getStudentProfile()
        if (fresh) {
          store.setProfile(fresh)
          remaining = fresh.stuScore
        }
      } catch (e) {
        // 刷新资料失败不影响购买结果
      }

      await store.refreshCart()
      ElMessage.success(
        remaining != null ? `购买成功，剩余 ${remaining} 积分` : '购买成功'
      )
    }
  } catch (e) {
    // 拦截器已提示
  } finally {
    buying.value = false
  }
}

function scrollToChapters() {
  activeTab.value = 'intro'
  setTimeout(() => {
    const target = document.querySelector('.chapter-list')
    if (target) target.scrollIntoView({ behavior: 'smooth', block: 'start' })
  }, 60)
}

onMounted(loadAll)
</script>

<style scoped>
.detail-page {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px 20px 48px;
}

.crumb {
  margin-bottom: 16px;
}

.detail-loading {
  min-height: 360px;
  background: #fff;
  border: 1px solid var(--border-soft);
  border-radius: 18px;
}

.detail-card {
  display: flex;
  gap: 28px;
  background: #fff;
  border: 1px solid var(--border-soft);
  border-radius: 18px;
  padding: 24px;
  box-shadow: 0 1px 2px rgba(15, 23, 42, 0.04);
  min-height: 260px;
}

.cover {
  position: relative;
  width: 340px;
  height: 200px;
  border-radius: 14px;
  overflow: hidden;
  flex: 0 0 auto;
  display: flex;
  align-items: center;
  justify-content: center;
}

.cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.cover-initial {
  font-size: 72px;
  font-weight: 700;
  color: rgba(255, 255, 255, 0.9);
  text-shadow: 0 10px 30px rgba(15, 23, 42, 0.35);
}

.type-tag {
  position: absolute;
  left: 12px;
  top: 12px;
  padding: 3px 10px;
  border-radius: 999px;
  background: rgba(15, 23, 42, 0.42);
  color: #e2e8f0;
  font-size: 11px;
  backdrop-filter: blur(6px);
}

.info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
}

.title-row {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.title-row h1 {
  margin: 0;
  font-size: 24px;
  line-height: 1.4;
  color: #1f2d3d;
  font-weight: 600;
}

.intro {
  margin: 10px 0 14px;
  font-size: 13px;
  line-height: 1.7;
  color: #64748b;
}

.meta-row {
  display: flex;
  align-items: center;
  gap: 16px;
  flex-wrap: wrap;
  color: #94a3b8;
  font-size: 12px;
}

.meta-row span {
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

.price-row {
  display: flex;
  align-items: baseline;
  gap: 12px;
  margin: 18px 0 14px;
}

.price {
  font-size: 30px;
  font-weight: 700;
  color: #dc2626;
  line-height: 1;
}

.points {
  font-size: 14px;
  color: #b45309;
}

.points-tip {
  font-size: 11px;
  color: #cbd5e1;
}

.action-row {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.balance-row {
  margin-top: 16px;
  font-size: 12px;
  color: #94a3b8;
}

.balance-row strong {
  color: #b45309;
  font-size: 14px;
}

.balance-tip {
  margin-left: 8px;
  color: #cbd5e1;
}

.detail-body {
  margin-top: 18px;
  background: #fff;
  border: 1px solid var(--border-soft);
  border-radius: 18px;
  padding: 6px 24px 24px;
  box-shadow: 0 1px 2px rgba(15, 23, 42, 0.04);
}

.section-card h3 {
  margin: 18px 0 10px;
  font-size: 16px;
  color: #1f2d3d;
  font-weight: 600;
}

.progress-row {
  display: flex;
  align-items: center;
  gap: 12px;
  margin: 8px 0 14px;
  font-size: 13px;
  color: #64748b;
}

.progress-row :deep(.el-progress) {
  flex: 1;
}

.done-text {
  color: #16a34a;
}

.chapter-heading {
  display: flex;
  align-items: center;
  gap: 8px;
}

.count {
  font-size: 12px;
  font-weight: 400;
  color: #94a3b8;
}

.long-text {
  margin: 0;
  font-size: 13px;
  line-height: 1.8;
  color: #475569;
}

.chapter-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.chapter-item {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 12px 14px;
  border-radius: 10px;
  background: #f8fafc;
  border: 1px solid #eef2f7;
}

.chapter-index {
  width: 30px;
  height: 30px;
  border-radius: 9px;
  background: #eff6ff;
  color: #2563eb;
  font-size: 13px;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
  flex: 0 0 auto;
}

.chapter-main {
  flex: 1;
  min-width: 0;
}

.chapter-title {
  font-size: 13px;
  color: #1f2d3d;
  font-weight: 500;
}

.chapter-sub {
  margin-top: 2px;
  font-size: 11px;
  color: #94a3b8;
}

.practice-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-top: 16px;
}

.practice-item {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  padding: 16px;
  border-radius: 12px;
  background: #f8fafc;
  border: 1px solid #eef2f7;
}

.practice-main {
  min-width: 0;
}

.practice-title {
  font-size: 14px;
  font-weight: 600;
  color: #1f2d3d;
}

.practice-meta {
  display: flex;
  align-items: center;
  gap: 16px;
  flex-wrap: wrap;
  margin-top: 6px;
  font-size: 12px;
  color: #94a3b8;
}

.practice-meta span {
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

.practice-desc {
  margin: 8px 0 0;
  font-size: 12px;
  line-height: 1.6;
  color: #64748b;
}

.practice-actions {
  display: flex;
  align-items: center;
  gap: 8px;
  flex: 0 0 auto;
}

.appraise-form {
  margin: 18px 0 4px;
  padding: 16px;
  border-radius: 12px;
  background: #f8fafc;
  border: 1px solid #eef2f7;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.appraise-form-title {
  font-size: 14px;
  font-weight: 600;
  color: #1f2d3d;
}

.appraise-form-row {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 12px;
  color: #64748b;
}

.appraise-form-actions {
  display: flex;
  justify-content: flex-end;
}

.appraise-form-hint {
  margin: 16px 0 0;
  font-size: 12px;
  color: #94a3b8;
}

.rate-summary {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 18px 0 20px;
  border-bottom: 1px solid var(--border-soft);
}

.rate-score {
  font-size: 40px;
  font-weight: 700;
  color: #f59e0b;
  line-height: 1;
}

.rate-main {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.rate-count {
  font-size: 12px;
  color: #94a3b8;
}

.review-list {
  display: flex;
  flex-direction: column;
  gap: 18px;
  margin-top: 18px;
}

.review-item {
  display: flex;
  gap: 12px;
}

.review-avatar {
  background: linear-gradient(135deg, #2563eb, #38bdf8);
  color: #fff;
  font-size: 12px;
  flex: 0 0 auto;
}

.review-main {
  flex: 1;
  min-width: 0;
}

.review-top {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.review-top strong {
  font-size: 13px;
  color: #1f2d3d;
}

.review-time {
  margin-left: auto;
  font-size: 11px;
  color: #cbd5e1;
}

.review-content {
  margin: 6px 0 0;
  font-size: 13px;
  line-height: 1.6;
  color: #475569;
}

@media (max-width: 900px) {
  .detail-page {
    padding: 16px 12px 32px;
  }

  .detail-card {
    flex-direction: column;
    padding: 16px;
  }

  .cover {
    width: 100%;
    height: 190px;
  }
}
</style>
