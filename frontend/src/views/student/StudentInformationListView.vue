<template>
  <div class="info-page">
    <div class="page-head">
      <div>
        <h1>培训资讯</h1>
        <p>企业培训动态、技术分享与课程资讯</p>
      </div>
      <el-input
        v-model="keyword"
        class="search"
        placeholder="搜索资讯标题"
        clearable
        :prefix-icon="Search"
        @keyup.enter="handleSearch"
        @clear="handleSearch"
      />
    </div>

    <div v-loading="loading" class="info-grid">
      <router-link
        v-for="item in list"
        :key="item.id"
        :to="`/student/information/${item.id}`"
        class="info-card"
      >
        <div class="info-cover" :style="{ background: coverGradient(item) }">
          <img v-if="showImage(item.infoImage)" :src="item.infoImage" alt="" />
          <span v-else class="cover-initial">
            {{ (item.infoTitle || '讯').slice(0, 1) }}
          </span>
        </div>
        <div class="info-body">
          <el-tag size="small" effect="plain" round>
            {{ teachers[item.teaId] || '培训资讯' }}
          </el-tag>
          <h3 class="ellipsis-2">{{ item.infoTitle }}</h3>
          <p class="info-summary ellipsis-2">{{ summaryOf(item) }}</p>
          <div class="info-meta">
            <span><el-icon><Star /></el-icon>{{ item.infoLike || 0 }}</span>
            <span><el-icon><Collection /></el-icon>{{ item.infoCollection || 0 }}</span>
            <span><el-icon><ChatDotRound /></el-icon>{{ item.infoComment || 0 }}</span>
            <span class="time">{{ formatDateTime(item.createTime) }}</span>
          </div>
        </div>
      </router-link>
    </div>

    <el-empty
      v-if="!loading && !list.length"
      description="暂无资讯"
      :image-size="90"
    />

    <AppPagination
      v-if="total > 0"
      :page-num="pageNum"
      :page-size="pageSize"
      :page-sizes="[8, 16, 24]"
      :total="total"
      @update:page-num="handlePageChange"
      @update:page-size="handleSizeChange"
    />
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { Search } from '@element-plus/icons-vue'
import AppPagination from '@/components/AppPagination.vue'
import { listInformation } from '@/api/studentInformation'
import { getAllTeachers } from '@/api/studentLookup'
import { formatDateTime, stripHtml } from '@/utils/format'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const keyword = ref('')
const pageNum = ref(1)
const pageSize = ref(8)
const teachers = ref({})

function summaryOf(item) {
  return stripHtml(item.infoMain) || '暂无资讯内容'
}

function showImage(image) {
  return !!image && /^(https?:|blob:|data:|\/uploads\/)/.test(image)
}

const PALETTE = [
  'linear-gradient(135deg, #1e3a8a, #3b82f6)',
  'linear-gradient(135deg, #0f766e, #2dd4bf)',
  'linear-gradient(135deg, #7c3aed, #c084fc)',
  'linear-gradient(135deg, #b45309, #fbbf24)',
  'linear-gradient(135deg, #be123c, #fb7185)'
]

function coverGradient(item) {
  const text = String(item.infoTitle || 'info')
  let hash = 0
  for (let i = 0; i < text.length; i += 1) hash = (hash + text.charCodeAt(i)) % 997
  return PALETTE[hash % PALETTE.length]
}

function handleSearch() {
  pageNum.value = 1
  loadData()
}

function handlePageChange(page) {
  pageNum.value = page
  loadData()
}

function handleSizeChange(size) {
  pageSize.value = size
  pageNum.value = 1
  loadData()
}

async function loadData() {
  loading.value = true
  try {
    const [page, teacherList] = await Promise.all([
      listInformation({
        pageNum: pageNum.value,
        pageSize: pageSize.value,
        keyword: keyword.value.trim() || undefined
      }),
      getAllTeachers().catch(() => [])
    ])
    list.value = (page && page.list) || []
    total.value = (page && page.total) || 0
    teachers.value = Object.fromEntries(
      (teacherList || []).map((item) => [Number(item.id), item.teaName])
    )
  } catch (e) {
    list.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

onMounted(loadData)
</script>

<style scoped>
.info-page {
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px 20px 48px;
}

.page-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 18px;
  flex-wrap: wrap;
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

.search {
  width: 260px;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 18px;
  min-height: 200px;
}

.info-card {
  display: flex;
  flex-direction: column;
  background: #fff;
  border: 1px solid var(--border-soft);
  border-radius: 14px;
  overflow: hidden;
  transition: transform 0.18s ease, box-shadow 0.18s ease, border-color 0.18s ease;
}

.info-card:hover {
  transform: translateY(-3px);
  border-color: #bfdbfe;
  box-shadow: 0 18px 36px -24px rgba(37, 99, 235, 0.55);
}

.info-cover {
  position: relative;
  aspect-ratio: 16 / 7;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.info-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.cover-initial {
  font-size: 42px;
  font-weight: 700;
  color: rgba(255, 255, 255, 0.92);
  text-shadow: 0 8px 24px rgba(15, 23, 42, 0.35);
}

.info-body {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 14px 16px 16px;
  flex: 1;
}

.info-body :deep(.el-tag) {
  align-self: flex-start;
}

.info-body h3 {
  margin: 0;
  font-size: 15px;
  font-weight: 600;
  line-height: 1.45;
  color: #1f2d3d;
  min-height: 44px;
}

.info-summary {
  margin: 0;
  font-size: 12px;
  line-height: 1.6;
  color: #94a3b8;
  min-height: 38px;
}

.info-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-top: auto;
  padding-top: 6px;
  font-size: 11px;
  color: #94a3b8;
}

.info-meta span {
  display: inline-flex;
  align-items: center;
  gap: 3px;
}

.info-meta .time {
  margin-left: auto;
  color: #cbd5e1;
}

@media (max-width: 640px) {
  .info-page {
    padding: 16px 12px 32px;
  }

  .search {
    width: 100%;
  }

  .info-grid {
    grid-template-columns: 1fr;
  }
}
</style>
