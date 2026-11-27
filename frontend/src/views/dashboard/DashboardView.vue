<template>
  <div class="page">
    <PageHeader
      title="首页看板"
      description="管理端核心数据总览"
    >
      <template #actions>
        <el-button :icon="Refresh" :loading="loading" @click="loadAll">刷新数据</el-button>
      </template>
    </PageHeader>

    <el-row :gutter="16" class="stat-row">
      <el-col v-for="card in statCards" :key="card.key" :xs="12" :sm="12" :md="6">
        <div
          class="stat-card clickable"
          role="button"
          tabindex="0"
          title="点击查看"
          @click="go(card.to)"
          @keyup.enter="go(card.to)"
        >
          <div class="stat-icon" :style="{ background: card.soft, color: card.color }">
            <el-icon :size="22"><component :is="card.icon" /></el-icon>
          </div>
          <div class="stat-meta">
            <span class="stat-label">{{ card.label }}</span>
            <strong class="stat-value">{{ stats[card.key] ?? 0 }}</strong>
            <span class="stat-sub">{{ card.sub }}</span>
          </div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="16" class="stat-row">
      <el-col :xs="12" :sm="6">
        <div
          class="stat-card clickable"
          role="button"
          tabindex="0"
          title="点击查看课程管理"
          @click="go('/course')"
          @keyup.enter="go('/course')"
        >
          <span class="stat-label">我的课程</span>
          <strong class="stat-value">{{ teacherStats.courseCount ?? 0 }}</strong>
        </div>
      </el-col>
      <el-col :xs="12" :sm="6">
        <div
          class="stat-card clickable"
          role="button"
          tabindex="0"
          title="点击查看学生管理"
          @click="go('/students')"
          @keyup.enter="go('/students')"
        >
          <span class="stat-label">我的学生</span>
          <strong class="stat-value">{{ teacherStats.studentCount ?? 0 }}</strong>
        </div>
      </el-col>
      <el-col :xs="12" :sm="6">
        <div
          class="stat-card clickable"
          role="button"
          tabindex="0"
          title="点击查看学生订单"
          @click="go('/student-order')"
          @keyup.enter="go('/student-order')"
        >
          <span class="stat-label">相关订单</span>
          <strong class="stat-value">{{ teacherStats.orderCount ?? 0 }}</strong>
        </div>
      </el-col>
      <el-col :xs="12" :sm="6">
        <div
          class="stat-card clickable"
          role="button"
          tabindex="0"
          title="点击查看订单收入"
          @click="go('/student-order')"
          @keyup.enter="go('/student-order')"
        >
          <span class="stat-label">课程收入</span>
          <strong class="stat-value">¥{{ Number(teacherStats.revenue || 0).toFixed(2) }}</strong>
        </div>
      </el-col>
    </el-row>

    <div class="page-card panel">
      <div class="section-title">
        近 7 天趋势
        <span class="sub">订单 / 新增学生 / 签到</span>
      </div>
      <el-table :data="trendRows" size="small" empty-text="暂无趋势数据">
        <el-table-column prop="date" label="日期" width="120" />
        <el-table-column prop="orders" label="订单" width="100" align="center" />
        <el-table-column prop="students" label="新增学生" width="120" align="center" />
        <el-table-column prop="checkins" label="签到" width="100" align="center" />
      </el-table>
    </div>

    <el-row :gutter="16">
      <el-col :xs="24" :lg="14">
        <div class="page-card panel">
          <div class="section-title">
            最新课程
            <span class="sub">按创建时间倒序 · 最多 5 条</span>
          </div>
          <el-table
            v-loading="loading"
            :data="latestCourses"
            size="small"
            empty-text="暂无课程"
            class="clickable-table"
            style="width: 100%"
            @row-click="openLatestCourse"
          >
            <el-table-column label="课程" min-width="200">
              <template #default="{ row }">
                <div class="course-cell">
                  <CourseCover :src="row.couPic" :name="row.couName" :size="38" />
                  <div class="course-copy">
                    <strong class="ellipsis">{{ row.couName }}</strong>
                    <span class="ellipsis">{{ row.teaName }} · {{ row.typeName }}</span>
                  </div>
                </div>
              </template>
            </el-table-column>
            <el-table-column label="价格" width="90" align="right">
              <template #default="{ row }">{{ formatPrice(row.couPrice) }}</template>
            </el-table-column>
            <el-table-column label="创建时间" width="160">
              <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
            </el-table-column>
          </el-table>
        </div>
      </el-col>

      <el-col :xs="24" :lg="10">
        <div class="page-card panel">
          <div class="section-title">
            最新评论
            <span class="sub">来自资讯评论区</span>
          </div>
          <div v-if="latestComments.length" class="comment-list">
            <div
              v-for="comment in latestComments"
              :key="comment.id"
              class="comment-item clickable"
              role="button"
              tabindex="0"
              title="点击查看评论管理"
              @click="go('/comments')"
              @keyup.enter="go('/comments')"
            >
              <el-avatar :size="30" class="comment-avatar">
                {{ comment.studentName.slice(0, 1) }}
              </el-avatar>
              <div class="comment-body">
                <div class="comment-top">
                  <strong>{{ comment.studentName }}</strong>
                  <span>{{ formatDateTime(comment.createTime) }}</span>
                </div>
                <p>{{ comment.content }}</p>
                <span class="comment-info">来自：{{ comment.infoTitle || '未知资讯' }}</span>
              </div>
            </div>
          </div>
          <el-empty v-else description="暂无评论" :image-size="70" />
        </div>
      </el-col>
    </el-row>

    <div class="page-card panel">
      <div class="section-title">
        最新购买记录
        <span class="sub">金额按接口返回的 amountUnit 展示（积分 / 元）</span>
      </div>
      <el-table
        v-loading="loading"
        :data="latestPurchases"
        size="small"
        empty-text="暂无购买记录"
        class="clickable-table"
        style="width: 100%"
        @row-click="openLatestPurchase"
      >
        <el-table-column prop="orderCode" label="订单号" min-width="210">
          <template #default="{ row }">
            <span class="mono">{{ row.orderCode }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="studentName" label="学生" width="100" />
        <el-table-column prop="courseName" label="课程" min-width="180" />
        <el-table-column label="金额" width="110" align="right">
          <template #default="{ row }">
            {{ formatOrderAmount(row.amount, row.amountUnit) }}
          </template>
        </el-table-column>
        <el-table-column label="购买时间" width="170">
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
      </el-table>
    </div>

    <div class="dashboard-foot">
      <el-icon><InfoFilled /></el-icon>
      <span>
        数据来源：/api/dashboard/stats、/latest-courses、/latest-comments、
        /latest-purchases、/teacher/stats、/trend。
      </span>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ChatDotRound, Document, InfoFilled, Reading, Refresh, User } from '@element-plus/icons-vue'
import PageHeader from '@/components/PageHeader.vue'
import CourseCover from '@/components/CourseCover.vue'
import {
  getLatestComments,
  getLatestCourses,
  getLatestPurchases,
  getStats,
  getTeacherStats,
  getTrend
} from '@/api/dashboard'
import { formatDateTime, formatOrderAmount, formatPrice } from '@/utils/format'

const router = useRouter()

function go(path) {
  if (path) router.push(path)
}

function openLatestCourse(row) {
  if (row && row.id != null) {
    router.push(`/course/${row.id}/chapter`)
  }
}

function openLatestPurchase() {
  router.push('/student-order')
}

const loading = ref(false)
const stats = ref({
  informationCount: 0,
  courseCount: 0,
  commentCount: 0,
  studentCount: 0
})
const latestCourses = ref([])
const latestComments = ref([])
const latestPurchases = ref([])
const teacherStats = ref({})
const trendRows = ref([])

const statCards = [
  {
    key: 'informationCount',
    label: '资讯总数',
    sub: '已发布资讯',
    icon: Document,
    color: '#2563eb',
    soft: '#eff6ff',
    to: '/information'
  },
  {
    key: 'courseCount',
    label: '课程总数',
    sub: '未删除课程',
    icon: Reading,
    color: '#7c3aed',
    soft: '#f5f3ff',
    to: '/course'
  },
  {
    key: 'commentCount',
    label: '评论总数',
    sub: '资讯评论',
    icon: ChatDotRound,
    color: '#0f766e',
    soft: '#ecfdf5',
    to: '/comments'
  },
  {
    key: 'studentCount',
    label: '学生总数',
    sub: '有效学生',
    icon: User,
    color: '#b45309',
    soft: '#fffbeb',
    to: '/students'
  }
]

function mergeTrend(trend) {
  const map = new Map()
  const groups = [
    ['orders', 'orders'],
    ['students', 'students'],
    ['checkins', 'checkins']
  ]
  groups.forEach(([key]) => {
    ;(trend[key] || []).forEach((item) => {
      const date = item.date
      if (!map.has(date)) {
        map.set(date, { date, orders: 0, students: 0, checkins: 0 })
      }
      map.get(date)[key] = Number(item.count) || 0
    })
  })
  return [...map.values()].sort((a, b) => a.date.localeCompare(b.date)).slice(-7)
}

async function loadAll() {
  loading.value = true
  try {
    const [statsData, courses, comments, purchases, teacherData, trendData] =
      await Promise.all([
        getStats(),
        getLatestCourses(),
        getLatestComments(),
        getLatestPurchases(),
        getTeacherStats().catch(() => ({})),
        getTrend(7).catch(() => ({}))
      ])
    stats.value = statsData
    latestCourses.value = courses
    latestComments.value = comments
    latestPurchases.value = purchases
    teacherStats.value = teacherData || {}
    trendRows.value = mergeTrend(trendData || {})
  } finally {
    loading.value = false
  }
}

onMounted(loadAll)
</script>

<style scoped>
.stat-row {
  margin-bottom: 16px;
}

.stat-card {
  background: #fff;
  border: 1px solid var(--border-soft);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-card);
  padding: 18px;
  display: flex;
  align-items: center;
  gap: 14px;
  height: 100%;
  transition: transform 0.16s ease, box-shadow 0.16s ease, border-color 0.16s ease;
}

.stat-card.clickable {
  cursor: pointer;
}

.stat-card.clickable:hover,
.stat-card.clickable:focus-visible {
  transform: translateY(-2px);
  border-color: #bfdbfe;
  box-shadow: 0 12px 24px -18px rgba(37, 99, 235, 0.55);
  outline: none;
}

.stat-icon {
  width: 46px;
  height: 46px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex: 0 0 auto;
}

.stat-meta {
  display: flex;
  flex-direction: column;
  min-width: 0;
  line-height: 1.3;
}

.stat-label {
  font-size: 12px;
  color: #94a3b8;
}

.stat-value {
  font-size: 26px;
  font-weight: 600;
  color: #1f2d3d;
  letter-spacing: 0.5px;
}

.stat-sub {
  font-size: 11px;
  color: #cbd5e1;
}

.panel {
  margin-bottom: 16px;
  min-height: 260px;
}

.course-cell {
  display: flex;
  align-items: center;
  gap: 10px;
  min-width: 0;
}

.course-copy {
  display: flex;
  flex-direction: column;
  line-height: 1.35;
  min-width: 0;
}

.course-copy strong {
  font-size: 13px;
  color: #1f2d3d;
}

.course-copy span {
  font-size: 12px;
  color: #94a3b8;
}

.comment-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
  max-height: 300px;
  overflow: auto;
  padding-right: 4px;
}

.comment-item {
  display: flex;
  gap: 10px;
  border-radius: 8px;
  padding: 4px;
}

.comment-item.clickable {
  cursor: pointer;
  transition: background 0.16s ease;
}

.comment-item.clickable:hover,
.comment-item.clickable:focus-visible {
  background: #f1f5f9;
  outline: none;
}

.clickable-table :deep(.el-table__row) {
  cursor: pointer;
}

.comment-avatar {
  background: linear-gradient(135deg, #2563eb, #60a5fa);
  color: #fff;
  flex: 0 0 auto;
  font-size: 12px;
}

.comment-body {
  min-width: 0;
  flex: 1;
}

.comment-top {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 8px;
}

.comment-top strong {
  font-size: 13px;
  color: #1f2d3d;
}

.comment-top span {
  font-size: 11px;
  color: #cbd5e1;
}

.comment-body p {
  margin: 4px 0 2px;
  font-size: 13px;
  color: #475569;
  line-height: 1.5;
  word-break: break-all;
}

.comment-info {
  font-size: 11px;
  color: #94a3b8;
}

.dashboard-foot {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  margin-top: 4px;
  color: #94a3b8;
  font-size: 12px;
  line-height: 1.6;
}

.dashboard-foot .el-icon {
  margin-top: 2px;
  color: #60a5fa;
}
</style>
