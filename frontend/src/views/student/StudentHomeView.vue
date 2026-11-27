<template>
  <div class="home">
    <section class="hero">
      <div class="hero-inner">
        <span class="eyebrow">企业培训 · 学员中心</span>
        <h1>发现好课程，持续成长</h1>
        <p class="hero-desc">精选企业实战课程，积分兑换，随时学习。</p>

        <div class="search-box">
          <el-input
            v-model="query.keyword"
            size="large"
            placeholder="搜索课程名称、简介，如 SpringBoot"
            clearable
            @keyup.enter="handleSearch"
            @clear="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          <el-button type="primary" size="large" @click="handleSearch">搜索</el-button>
        </div>

        <div class="hot-row">
          <span class="hot-label">热门搜索：</span>
          <button
            v-for="word in hotSearches"
            :key="word"
            class="hot-word"
            type="button"
            @click="useHotWord(word)"
          >
            {{ word }}
          </button>
        </div>
      </div>
    </section>

    <div class="home-body">
      <div class="filter-bar">
        <div class="chips">
          <button
            class="chip"
            :class="{ active: query.category === null }"
            type="button"
            @click="selectCategory(null)"
          >
            全部
          </button>
          <button
            v-for="type in flatTypes"
            :key="type.id"
            class="chip"
            :class="{ active: query.category === type.id }"
            type="button"
            @click="selectCategory(type.id)"
          >
            {{ type.typeName }}
          </button>
        </div>

        <div class="sort-box">
          <span class="total">共 {{ total }} 门课程</span>
          <el-select v-model="query.sortBy" class="sort-select" @change="handleSearch">
            <el-option label="最新上架" value="default" />
            <el-option label="最热课程" value="hot" />
            <el-option label="价格从低到高" value="priceAsc" />
            <el-option label="价格从高到低" value="priceDesc" />
          </el-select>
        </div>
      </div>

      <div v-loading="loading" class="course-grid">
        <StudentCourseCard
          v-for="course in courses"
          :key="course.id"
          :course="course"
        />
      </div>

      <el-empty
        v-if="!loading && !courses.length"
        description="没有找到相关课程，换个关键词试试"
        :image-size="90"
      >
        <el-button type="primary" plain @click="handleReset">查看全部课程</el-button>
      </el-empty>

      <AppPagination
        v-if="total > 0"
        :page-num="query.pageNum"
        :page-size="query.pageSize"
        :page-sizes="[12, 24, 36]"
        :total="total"
        @update:page-num="handlePageChange"
        @update:page-size="handleSizeChange"
      />
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { Search } from '@element-plus/icons-vue'
import StudentCourseCard from '@/components/student/StudentCourseCard.vue'
import AppPagination from '@/components/AppPagination.vue'
import { getCourseTypes, getHotSearches, listCourses } from '@/api/studentCourse'

const loading = ref(false)
const hotSearches = ref([])
const typeTree = ref([])

const query = reactive({
  keyword: '',
  category: null,
  sortBy: 'default',
  pageNum: 1,
  pageSize: 12
})

const courses = ref([])
const total = ref(0)
const flatTypes = ref([])

function flatten(tree, result = []) {
  tree.forEach((node) => {
    result.push({ id: node.id, typeName: node.typeName })
    if (node.children && node.children.length) flatten(node.children, result)
  })
  return result
}

async function loadCourses() {
  loading.value = true
  try {
    const data = await listCourses({
      pageNum: query.pageNum,
      pageSize: query.pageSize,
      keyword: query.keyword || undefined,
      category: query.category || undefined,
      sortBy: query.sortBy
    })
    courses.value = (data && data.list) || []
    total.value = (data && data.total) || 0
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  query.pageNum = 1
  loadCourses()
}

function selectCategory(categoryId) {
  query.category = categoryId
  query.pageNum = 1
  loadCourses()
}

function useHotWord(word) {
  query.keyword = word
  query.pageNum = 1
  loadCourses()
}

function handlePageChange(pageNum) {
  query.pageNum = pageNum
  loadCourses()
}

function handleSizeChange(pageSize) {
  query.pageSize = pageSize
  query.pageNum = 1
  loadCourses()
}

function handleReset() {
  query.keyword = ''
  query.category = null
  query.sortBy = 'default'
  query.pageNum = 1
  loadCourses()
}

onMounted(async () => {
  const [hotWords, types] = await Promise.all([getHotSearches(), getCourseTypes()])
  hotSearches.value = hotWords || []
  typeTree.value = types || []
  flatTypes.value = flatten(typeTree.value)
  loadCourses()
})
</script>

<style scoped>
.home {
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px 20px 48px;
}

.hero {
  position: relative;
  overflow: hidden;
  border-radius: 20px;
  background:
    radial-gradient(700px 320px at 88% 20%, rgba(56, 189, 248, 0.32), transparent 62%),
    radial-gradient(620px 300px at 12% 90%, rgba(37, 99, 235, 0.3), transparent 65%),
    linear-gradient(135deg, #0b1b33 0%, #12305c 60%, #0f2442 100%);
  padding: 46px 48px 38px;
  color: #e2e8f0;
}

.hero::after {
  content: '';
  position: absolute;
  width: 360px;
  height: 360px;
  right: -110px;
  top: -130px;
  border-radius: 50%;
  border: 1px solid rgba(148, 197, 255, 0.16);
}

.eyebrow {
  display: inline-block;
  padding: 3px 10px;
  border-radius: 999px;
  background: rgba(56, 189, 248, 0.12);
  border: 1px solid rgba(56, 189, 248, 0.25);
  color: #7dd3fc;
  font-size: 11px;
  letter-spacing: 1px;
}

h1 {
  margin: 16px 0 8px;
  font-size: clamp(26px, 3vw, 36px);
  line-height: 1.35;
  font-weight: 600;
  letter-spacing: 0.5px;
}

.hero-desc {
  margin: 0 0 24px;
  color: #94a3b8;
  font-size: 13px;
}

.search-box {
  display: flex;
  gap: 10px;
  max-width: 720px;
}

.search-box :deep(.el-input__wrapper) {
  border-radius: 10px;
  box-shadow: none;
  background: rgba(255, 255, 255, 0.96);
}

.search-box .el-button {
  border-radius: 10px;
  padding: 0 26px;
}

.hot-row {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
  margin-top: 16px;
  position: relative;
  z-index: 1;
}

.hot-label {
  font-size: 12px;
  color: #7f93ad;
}

.hot-word {
  padding: 2px 10px;
  border-radius: 999px;
  border: 1px solid rgba(148, 197, 255, 0.18);
  background: rgba(255, 255, 255, 0.06);
  color: #b8c5d6;
  font-size: 12px;
  cursor: pointer;
  transition: background 0.16s ease, color 0.16s ease;
}

.hot-word:hover {
  background: rgba(56, 189, 248, 0.18);
  color: #e0f2fe;
}

.home-body {
  margin-top: 22px;
}

.filter-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  flex-wrap: wrap;
  margin-bottom: 18px;
}

.chips {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.chip {
  padding: 6px 14px;
  border-radius: 999px;
  border: 1px solid var(--border-soft);
  background: #fff;
  color: #64748b;
  font-size: 13px;
  cursor: pointer;
  transition: all 0.16s ease;
}

.chip:hover {
  border-color: #bfdbfe;
  color: #2563eb;
}

.chip.active {
  background: #2563eb;
  border-color: #2563eb;
  color: #fff;
  box-shadow: 0 8px 18px -12px rgba(37, 99, 235, 0.9);
}

.sort-box {
  display: flex;
  align-items: center;
  gap: 12px;
}

.total {
  font-size: 12px;
  color: #94a3b8;
}

.sort-select {
  width: 150px;
}

.course-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 18px;
  min-height: 220px;
}

.course-grid :deep(.course-card) {
  height: 100%;
}

@media (max-width: 640px) {
  .home {
    padding: 16px 12px 32px;
  }

  .hero {
    padding: 32px 22px 28px;
    border-radius: 16px;
  }

  .search-box {
    flex-direction: column;
  }

  .search-box .el-button {
    width: 100%;
  }

  .course-grid {
    grid-template-columns: 1fr;
  }
}
</style>
