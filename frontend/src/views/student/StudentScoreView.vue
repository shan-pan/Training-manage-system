<template>
  <div class="page">
    <PageHeader title="积分中心" description="签到、学习、消费与退款积分明细" />

    <el-row :gutter="16" class="stat-row">
      <el-col :xs="12" :sm="8" :md="4">
        <div class="stat-card">
          <span class="stat-label">总积分</span>
          <strong class="stat-value">{{ summary.total ?? 0 }}</strong>
        </div>
      </el-col>
      <el-col :xs="12" :sm="8" :md="4">
        <div class="stat-card">
          <span class="stat-label">今日净变动</span>
          <strong class="stat-value" :class="signedClass(summary.today)">
            {{ signed(summary.today) }}
          </strong>
        </div>
      </el-col>
      <el-col :xs="12" :sm="8" :md="4">
        <div class="stat-card">
          <span class="stat-label">本周净变动</span>
          <strong class="stat-value" :class="signedClass(summary.week)">
            {{ signed(summary.week) }}
          </strong>
        </div>
      </el-col>
      <el-col :xs="12" :sm="8" :md="4">
        <div class="stat-card">
          <span class="stat-label">学习时长</span>
          <strong class="stat-value">{{ formatMinutes(overview.studyMinutes) }}</strong>
        </div>
      </el-col>
      <el-col :xs="12" :sm="8" :md="4">
        <div class="stat-card">
          <span class="stat-label">连续签到</span>
          <strong class="stat-value">{{ overview.checkinStreak ?? 0 }} 天</strong>
        </div>
      </el-col>
      <el-col :xs="12" :sm="8" :md="4">
        <div class="stat-card">
          <span class="stat-label">收藏课程</span>
          <strong class="stat-value">{{ overview.collectionCount ?? 0 }}</strong>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="16">
      <el-col :xs="24" :lg="15">
        <div class="page-card panel">
          <div class="section-title">积分明细</div>
          <el-table v-loading="loading" :data="details" size="small" empty-text="暂无积分记录">
            <el-table-column prop="way" label="类型" width="90">
              <template #default="{ row }">
                <el-tag size="small" effect="plain">{{ row.way }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="detail" label="说明" min-width="180" show-overflow-tooltip />
            <el-table-column label="变动" width="90" align="right">
              <template #default="{ row }">
                <span :class="signedClass(row.points)">{{ signed(row.points) }}</span>
              </template>
            </el-table-column>
            <el-table-column label="时间" width="165">
              <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
            </el-table-column>
          </el-table>
          <AppPagination
            v-if="total > 0"
            :page-num="pageNum"
            :page-size="pageSize"
            :page-sizes="[10, 20, 50]"
            :total="total"
            @update:page-num="handlePageChange"
            @update:page-size="handleSizeChange"
          />
        </div>
      </el-col>

      <el-col :xs="24" :lg="9">
        <div class="page-card panel">
          <div class="section-title">每日积分趋势</div>
          <div v-if="situation.length" class="bars">
            <div v-for="item in situation" :key="item.id" class="bar-row">
              <span class="bar-date">{{ dateText(item.time) }}</span>
              <div class="bar-track">
                <div
                  class="bar-fill"
                  :class="{ negative: Number(item.score) < 0 }"
                  :style="{ width: barWidth(item.score) }"
                />
              </div>
              <span class="bar-value" :class="signedClass(item.score)">
                {{ signed(item.score) }}
              </span>
            </div>
          </div>
          <el-empty v-else description="暂无每日记录" :image-size="70" />
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import PageHeader from '@/components/PageHeader.vue'
import AppPagination from '@/components/AppPagination.vue'
import {
  getOverview,
  getScoreDetails,
  getScoreSummary,
  getSituation
} from '@/api/studentScore'
import { formatDateTime, formatMinutes } from '@/utils/format'

const loading = ref(false)
const summary = ref({})
const overview = ref({})
const details = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const situation = ref([])

const maxSituation = computed(() =>
  Math.max(1, ...situation.value.map((item) => Math.abs(Number(item.score) || 0)))
)

function signed(value) {
  const num = Number(value) || 0
  return num > 0 ? `+${num}` : String(num)
}

function signedClass(value) {
  const num = Number(value) || 0
  return num > 0 ? 'plus' : num < 0 ? 'minus' : 'zero'
}

function dateText(epoch) {
  if (!epoch) return '-'
  return new Date(Number(epoch) * 1000).toISOString().slice(0, 10)
}

function barWidth(score) {
  const value = Math.abs(Number(score) || 0)
  return `${Math.max(4, Math.round((value / maxSituation.value) * 100))}%`
}

async function loadDetails() {
  loading.value = true
  try {
    const page = await getScoreDetails({ pageNum: pageNum.value, pageSize: pageSize.value })
    details.value = (page && page.list) || []
    total.value = (page && page.total) || 0
  } finally {
    loading.value = false
  }
}

async function loadAll() {
  const [summaryData, overviewData, situationData] = await Promise.all([
    getScoreSummary().catch(() => ({})),
    getOverview().catch(() => ({})),
    getSituation().catch(() => [])
  ])
  summary.value = summaryData || {}
  overview.value = overviewData || {}
  situation.value = (situationData || []).slice(-14)
  await loadDetails()
}

function handlePageChange(page) {
  pageNum.value = page
  loadDetails()
}

function handleSizeChange(size) {
  pageSize.value = size
  pageNum.value = 1
  loadDetails()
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
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 6px;
  min-height: 82px;
}

.stat-label {
  font-size: 12px;
  color: #94a3b8;
}

.stat-value {
  font-size: 22px;
  color: #1f2d3d;
}

.plus {
  color: #16a34a;
}

.minus {
  color: #dc2626;
}

.zero {
  color: #64748b;
}

.panel {
  padding: 18px;
  margin-bottom: 16px;
}

.section-title {
  font-size: 14px;
  font-weight: 600;
  color: #1f2d3d;
  margin-bottom: 12px;
}

.bars {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.bar-row {
  display: grid;
  grid-template-columns: 92px 1fr 52px;
  align-items: center;
  gap: 8px;
  font-size: 12px;
}

.bar-date {
  color: #94a3b8;
}

.bar-track {
  height: 8px;
  border-radius: 999px;
  background: #f1f5f9;
  overflow: hidden;
}

.bar-fill {
  height: 100%;
  border-radius: 999px;
  background: linear-gradient(90deg, #2563eb, #60a5fa);
}

.bar-fill.negative {
  background: linear-gradient(90deg, #dc2626, #f87171);
}

.bar-value {
  text-align: right;
  font-weight: 600;
}
</style>
