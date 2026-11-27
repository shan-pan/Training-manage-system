<template>
  <div class="profile-page">
    <div v-if="profile" class="profile-hero">
      <div class="hero-main">
        <el-avatar :size="64" class="hero-avatar" :src="profile.pic || undefined">
          {{ initial }}
        </el-avatar>
        <div class="hero-info">
          <div class="name-row">
            <h1>{{ profile.stuName }}</h1>
            <el-tag size="small" effect="plain" round>{{ profile.username }}</el-tag>
            <el-button link type="primary" @click="openEdit">编辑资料</el-button>
          </div>
          <p class="hero-sub">
            加入时间 {{ formatDate(profile.createTime) }}
            <template v-if="profile.department"> · {{ profile.department }}</template>
          </p>
          <div class="hero-stats">
            <div class="stat">
              <strong>{{ profile.stuScore }}</strong>
              <span>积分</span>
            </div>
            <div class="stat">
              <strong>{{ formatMinutes(profile.stuStudyTime) }}</strong>
              <span>总学习时长</span>
            </div>
            <div class="stat">
              <strong>{{ classes.length }}</strong>
              <span>所属班级</span>
            </div>
            <div class="stat">
              <strong>{{ collections.length }}</strong>
              <span>收藏课程</span>
            </div>
          </div>
        </div>
      </div>

      <div class="checkin-panel">
        <div class="checkin-head">
          <span>每日签到</span>
          <span class="checkin-points">+10 积分</span>
        </div>
        <div class="clock-strip">
          <div
            v-for="(day, index) in clockDays"
            :key="index"
            class="clock-day"
            :class="{ on: day === '1' }"
          >
            <span class="dot" />
            <span class="label">{{ weekLabels[index] }}</span>
          </div>
        </div>
        <div class="clock-note">本周打卡记录由服务端签到数据实时计算</div>
        <el-button
          type="primary"
          class="checkin-btn"
          :disabled="checkedToday"
          :loading="checkingIn"
          @click="handleCheckin"
        >
          {{ checkedToday ? '今日已签到' : '立即签到' }}
        </el-button>
      </div>
    </div>

    <div v-else class="page-card">
      <el-skeleton :rows="4" animated />
    </div>

    <div class="page-card content-card">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="我的班级" name="classes">
          <div v-if="classes.length" class="class-row">
            <div v-for="cls in classes" :key="cls.id" class="class-card">
              <div class="class-icon">
                <el-icon><OfficeBuilding /></el-icon>
              </div>
              <div class="class-main">
                <strong>{{ cls.className }}</strong>
                <span>{{ cls.classStuNum }} 人 · 创建于 {{ formatDate(cls.createTime) }}</span>
              </div>
            </div>
          </div>
          <el-empty v-else description="暂未加入班级" :image-size="80" />

          <div class="sub-head">
            <h3>班级课程</h3>
            <span>{{ classCourses.length }} 门</span>
          </div>

          <div v-if="classCourses.length" class="course-grid">
            <StudentCourseCard
              v-for="course in classCourses"
              :key="course.id"
              :course="course"
              badge="班级课程"
            />
          </div>
          <el-empty v-else description="班级暂未分配课程" :image-size="70" />
        </el-tab-pane>

        <el-tab-pane :label="`我的评价 (${myAppraises.length})`" name="appraises">
          <el-table :data="myAppraises" empty-text="暂无评价" style="width: 100%">
            <el-table-column prop="courseName" label="课程" min-width="200" />
            <el-table-column label="评分" width="150">
              <template #default="{ row }">
                <el-rate :model-value="row.evaluateScore" disabled />
              </template>
            </el-table-column>
            <el-table-column
              prop="couAppraise"
              label="评价内容"
              min-width="240"
              show-overflow-tooltip
            />
            <el-table-column label="评价时间" width="170">
              <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
            </el-table-column>
            <el-table-column label="操作" width="90">
              <template #default="{ row }">
                <el-button link type="danger" @click="handleDeleteAppraise(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane :label="`我的实践 (${myPractices.length})`" name="practices">
          <el-table :data="myPractices" empty-text="暂无实践报名" style="width: 100%">
            <el-table-column prop="praName" label="实践" min-width="240" />
            <el-table-column label="报名时间" width="180">
              <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
            </el-table-column>
            <el-table-column label="操作" width="110">
              <template #default="{ row }">
                <el-button link type="danger" @click="handleCancelPractice(row)">
                  取消报名
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane :label="`我的收藏 (${collections.length})`" name="collections">
          <div v-if="collections.length" class="activity-list">
            <div
              v-for="item in collections"
              :key="item.collectionId"
              class="activity-item"
            >
              <CourseCover :src="item.courseImg" :name="item.courseName" :size="46" />
              <div class="activity-main">
                <router-link :to="`/student/course/${item.couId}`" class="activity-name">
                  {{ item.courseName }}
                </router-link>
                <span class="activity-meta">
                  收藏于 {{ formatDate(item.collectionTime) }}
                </span>
              </div>
              <span class="activity-price">{{ formatPrice(item.coursePrice) }}</span>
              <div class="activity-actions">
                <el-button link type="primary" @click="router.push(`/student/course/${item.couId}`)">
                  查看
                </el-button>
                <el-button link type="danger" @click="handleRemoveCollection(item)">
                  取消收藏
                </el-button>
              </div>
            </div>
          </div>
          <el-empty v-else description="暂无收藏课程" :image-size="80" />
        </el-tab-pane>

        <el-tab-pane :label="`我的点赞 (${fancies.length})`" name="fancies">
          <div v-if="fancies.length" class="activity-list">
            <div v-for="item in fancies" :key="item.fancyId" class="activity-item">
              <CourseCover :src="item.courseImg" :name="item.courseName" :size="46" />
              <div class="activity-main">
                <router-link :to="`/student/course/${item.couId}`" class="activity-name">
                  {{ item.courseName }}
                </router-link>
                <span class="activity-meta">
                  点赞于 {{ formatDate(item.fancyTime) }}
                </span>
              </div>
              <span class="activity-price">{{ formatPrice(item.coursePrice) }}</span>
              <div class="activity-actions">
                <el-button link type="primary" @click="router.push(`/student/course/${item.couId}`)">
                  查看
                </el-button>
                <el-button link type="danger" @click="handleRemoveFancy(item)">
                  取消点赞
                </el-button>
              </div>
            </div>
          </div>
          <el-empty v-else description="暂无点赞课程" :image-size="80" />
        </el-tab-pane>
      </el-tabs>
    </div>

    <el-dialog v-model="editVisible" title="编辑个人资料" width="520px">
      <el-form :model="editForm" label-width="80px">
        <el-form-item label="头像">
          <ImageUploader v-model="editForm.pic" type="avatar" auth="student" />
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="editForm.stuName" maxlength="20" show-word-limit />
        </el-form-item>
        <el-form-item label="部门">
          <el-input v-model="editForm.department" maxlength="50" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="editForm.phone" maxlength="20" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="editForm.email" maxlength="100" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSaveProfile">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import CourseCover from '@/components/CourseCover.vue'
import StudentCourseCard from '@/components/student/StudentCourseCard.vue'
import ImageUploader from '@/components/ImageUploader.vue'
import { getStudentProfile, studentCheckin } from '@/api/studentAuth'
import { deleteAppraise, getMyAppraises } from '@/api/studentAppraise'
import { cancelPractice, getMyStudentPractices } from '@/api/studentPractice'
import { getAllCourses, getAllPractices } from '@/api/studentLookup'
import {
  getStudentClassCourses,
  getStudentClasses,
  listCollections,
  listFancies,
  removeCollection,
  removeFancy,
  updateStudentProfile
} from '@/api/studentProfile'
import { useStudentStore } from '@/stores/student'
import {
  clockToDays,
  formatDate,
  formatMinutes,
  formatPrice,
  weekLabels
} from '@/utils/format'

const router = useRouter()
const store = useStudentStore()

const profile = computed(() => store.state.profile)
const initial = computed(() =>
  profile.value && profile.value.stuName ? profile.value.stuName.slice(0, 1) : '学'
)

const activeTab = ref('classes')
const classes = ref([])
const classCoursesRaw = ref([])
const collections = ref([])
const fancies = ref([])
const myAppraises = ref([])
const myPractices = ref([])
const checkingIn = ref(false)
const lastCheckinDate = ref('')

const editVisible = ref(false)
const saving = ref(false)
const editForm = ref({
  stuName: '',
  department: '',
  phone: '',
  email: '',
  pic: ''
})

const classCourses = computed(() => {
  const map = new Map()
  classCoursesRaw.value.forEach((course) => map.set(course.id, course))
  return [...map.values()]
})

const clockDays = computed(() =>
  profile.value ? clockToDays(profile.value.clock) : clockToDays('0000000')
)

function todayKey() {
  const date = new Date()
  const pad = (n) => String(n).padStart(2, '0')
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`
}

function checkinStorageKey() {
  return `student_checkin_date_${profile.value ? profile.value.id : 'guest'}`
}

// 以服务端 checkinDate 为准；localStorage 仅做离线兜底
const checkedToday = computed(() => {
  if (profile.value && profile.value.checkinDate) return true
  return lastCheckinDate.value === todayKey()
})

async function loadData() {
  if (!profile.value) return
  const stuId = profile.value.id
  lastCheckinDate.value = localStorage.getItem(checkinStorageKey()) || ''

  const [
    classData,
    classCourseData,
    collectionData,
    fancyData,
    appraiseData,
    practiceData,
    courses,
    practices
  ] = await Promise.all([
    getStudentClasses(stuId).catch(() => []),
    getStudentClassCourses(stuId).catch(() => []),
    listCollections(stuId).catch(() => []),
    listFancies(stuId).catch(() => []),
    getMyAppraises().catch(() => []),
    getMyStudentPractices(stuId).catch(() => []),
    getAllCourses().catch(() => []),
    getAllPractices().catch(() => [])
  ])

  classes.value = classData || []
  classCoursesRaw.value = classCourseData || []
  collections.value = collectionData || []
  fancies.value = fancyData || []

  const courseMap = Object.fromEntries((courses || []).map((item) => [Number(item.id), item]))
  const practiceMap = Object.fromEntries(
    (practices || []).map((item) => [Number(item.id), item])
  )

  myAppraises.value = (appraiseData || []).map((item) => ({
    ...item,
    courseName:
      (courseMap[Number(item.couId)] && courseMap[Number(item.couId)].couName) ||
      `课程#${item.couId}`
  }))

  myPractices.value = (practiceData || []).map((item) => ({
    ...item,
    praName:
      (practiceMap[Number(item.praId)] && practiceMap[Number(item.praId)].praName) ||
      `实践#${item.praId}`
  }))
}

function openEdit() {
  if (!profile.value) return
  editForm.value = {
    stuName: profile.value.stuName || '',
    department: profile.value.department || '',
    phone: profile.value.phone || '',
    email: profile.value.email || '',
    pic: profile.value.pic || ''
  }
  editVisible.value = true
}

async function handleSaveProfile() {
  if (!editForm.value.stuName || !editForm.value.stuName.trim()) {
    ElMessage.warning('姓名不能为空')
    return
  }

  saving.value = true
  try {
    const updated = await updateStudentProfile({
      ...editForm.value,
      stuName: editForm.value.stuName.trim()
    })
    if (updated) store.setProfile(updated)
    editVisible.value = false
    ElMessage.success('资料已更新')
    await loadData()
  } finally {
    saving.value = false
  }
}

async function handleCheckin() {
  if (!profile.value || checkedToday.value) {
    if (checkedToday.value) ElMessage.info('今日已签到')
    return
  }

  checkingIn.value = true
  try {
    await studentCheckin()
    const fresh = await getStudentProfile()
    if (fresh) store.setProfile(fresh)
    lastCheckinDate.value = todayKey()
    localStorage.setItem(checkinStorageKey(), lastCheckinDate.value)
    ElMessage.success('签到成功！获得10积分')
  } catch (e) {
    const message =
      (e && e.response && e.response.data && e.response.data.message) ||
      (e && e.message) ||
      ''
    if (String(message).includes('今日已签到')) {
      lastCheckinDate.value = todayKey()
      localStorage.setItem(checkinStorageKey(), lastCheckinDate.value)
    }
  } finally {
    checkingIn.value = false
  }
}

async function handleDeleteAppraise(row) {
  try {
    await ElMessageBox.confirm(
      `确定删除对「${row.courseName}」的评价吗？`,
      '删除评价',
      { type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消' }
    )
  } catch (e) {
    return
  }

  await deleteAppraise(row.id)
  ElMessage.success('评价已删除')
  await loadData()
}

async function handleCancelPractice(row) {
  try {
    await ElMessageBox.confirm(
      `确定取消报名「${row.praName}」吗？`,
      '取消报名',
      { type: 'warning', confirmButtonText: '取消报名', cancelButtonText: '再想想' }
    )
  } catch (e) {
    return
  }

  await cancelPractice(profile.value.id, row.praId)
  ElMessage.success('已取消报名')
  await loadData()
}

async function handleRemoveCollection(item) {
  try {
    await ElMessageBox.confirm(
      `确定取消收藏「${item.courseName}」吗？`,
      '取消收藏',
      { type: 'warning', confirmButtonText: '取消收藏', cancelButtonText: '再想想' }
    )
  } catch (e) {
    return
  }

  await removeCollection(profile.value.id, item.couId)
  ElMessage.success('已取消收藏')
  collections.value = await listCollections(profile.value.id)
}

async function handleRemoveFancy(item) {
  try {
    await ElMessageBox.confirm(
      `确定取消点赞「${item.courseName}」吗？`,
      '取消点赞',
      { type: 'warning', confirmButtonText: '取消点赞', cancelButtonText: '再想想' }
    )
  } catch (e) {
    return
  }

  await removeFancy(profile.value.id, item.couId)
  ElMessage.success('已取消点赞')
  fancies.value = await listFancies(profile.value.id)
}

onMounted(async () => {
  await store.init()

  try {
    const fresh = await getStudentProfile()
    if (fresh) store.setProfile(fresh)
  } catch (e) {
    // 保持本地 profile，页面可继续展示
  }

  await loadData()
})
</script>

<style scoped>
.profile-page {
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px 20px 48px;
}

.profile-hero {
  position: relative;
  overflow: hidden;
  border-radius: 20px;
  background:
    radial-gradient(620px 300px at 90% 0%, rgba(56, 189, 248, 0.28), transparent 62%),
    linear-gradient(135deg, #0b1b33 0%, #12305c 60%, #0f2442 100%);
  color: #e2e8f0;
  padding: 28px 30px;
  display: flex;
  align-items: stretch;
  justify-content: space-between;
  gap: 26px;
}

.hero-main {
  display: flex;
  align-items: flex-start;
  gap: 18px;
  min-width: 0;
}

.hero-avatar {
  background: linear-gradient(135deg, #2563eb, #38bdf8);
  color: #fff;
  font-size: 24px;
  flex: 0 0 auto;
  box-shadow: 0 10px 24px -12px rgba(56, 189, 248, 0.9);
}

.hero-info {
  min-width: 0;
}

.name-row {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.name-row h1 {
  margin: 0;
  font-size: 24px;
  font-weight: 600;
  color: #f8fafc;
}

.hero-sub {
  margin: 6px 0 16px;
  font-size: 12px;
  color: #7f93ad;
}

.hero-stats {
  display: flex;
  align-items: flex-start;
  gap: 28px;
  flex-wrap: wrap;
}

.stat {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.stat strong {
  font-size: 20px;
  color: #f8fafc;
  font-weight: 600;
}

.stat span {
  font-size: 11px;
  color: #7f93ad;
}

.checkin-panel {
  width: 300px;
  flex: 0 0 auto;
  background: rgba(255, 255, 255, 0.06);
  border: 1px solid rgba(148, 197, 255, 0.16);
  border-radius: 14px;
  padding: 16px 18px;
  backdrop-filter: blur(8px);
  display: flex;
  flex-direction: column;
}

.checkin-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 13px;
  color: #cbd5e1;
}

.checkin-points {
  font-size: 11px;
  color: #fbbf24;
}

.clock-strip {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 6px;
  margin: 16px 0;
}

.clock-day {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
}

.clock-day .dot {
  width: 18px;
  height: 18px;
  border-radius: 6px;
  background: rgba(148, 163, 184, 0.18);
  border: 1px solid rgba(148, 163, 184, 0.3);
}

.clock-day.on .dot {
  background: linear-gradient(135deg, #22c55e, #4ade80);
  border-color: #22c55e;
  box-shadow: 0 0 0 4px rgba(34, 197, 94, 0.12);
}

.clock-day .label {
  font-size: 10px;
  color: #7f93ad;
}

.clock-day.on .label {
  color: #86efac;
}

.clock-note {
  margin-bottom: 10px;
  font-size: 10px;
  color: #7f93ad;
  text-align: center;
}

.checkin-btn {
  margin-top: auto;
  width: 100%;
  border-radius: 8px;
}

.content-card {
  margin-top: 18px;
  min-height: 320px;
}

.class-row {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 12px;
  margin-bottom: 8px;
}

.class-card {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 16px;
  border-radius: 12px;
  background: #f8fafc;
  border: 1px solid #eef2f7;
}

.class-icon {
  width: 38px;
  height: 38px;
  border-radius: 10px;
  background: #eff6ff;
  color: #2563eb;
  display: flex;
  align-items: center;
  justify-content: center;
  flex: 0 0 auto;
}

.class-main {
  display: flex;
  flex-direction: column;
  gap: 2px;
  min-width: 0;
}

.class-main strong {
  font-size: 13px;
  color: #1f2d3d;
}

.class-main span {
  font-size: 11px;
  color: #94a3b8;
}

.sub-head {
  display: flex;
  align-items: baseline;
  gap: 8px;
  margin: 22px 0 12px;
}

.sub-head h3 {
  margin: 0;
  font-size: 15px;
  color: #1f2d3d;
  font-weight: 600;
}

.sub-head span {
  font-size: 12px;
  color: #94a3b8;
}

.course-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
  gap: 16px;
}

.activity-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-top: 8px;
}

.activity-item {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 12px 14px;
  border-radius: 12px;
  background: #f8fafc;
  border: 1px solid #eef2f7;
}

.activity-main {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.activity-name {
  font-size: 13px;
  font-weight: 500;
  color: #1f2d3d;
}

.activity-name:hover {
  color: #2563eb;
}

.activity-meta {
  font-size: 11px;
  color: #94a3b8;
}

.activity-price {
  font-size: 14px;
  font-weight: 600;
  color: #dc2626;
  white-space: nowrap;
}

.activity-actions {
  display: flex;
  align-items: center;
  gap: 4px;
  flex: 0 0 auto;
}

@media (max-width: 900px) {
  .profile-page {
    padding: 16px 12px 32px;
  }

  .profile-hero {
    flex-direction: column;
    padding: 22px;
  }

  .checkin-panel {
    width: 100%;
  }

  .hero-stats {
    gap: 18px;
  }

  .course-grid {
    grid-template-columns: 1fr;
  }

  .activity-item {
    flex-wrap: wrap;
  }
}
</style>
