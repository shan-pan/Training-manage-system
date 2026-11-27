<template>
  <div class="topic-page">
    <div class="page-head">
      <div>
        <h1>话题社区</h1>
        <p>提问、交流与经验分享</p>
      </div>
      <el-button type="primary" @click="router.push('/student/topic/create')">
        发布问题
      </el-button>
    </div>

    <div class="chips">
      <button
        class="chip"
        :class="{ active: activeType === '' }"
        type="button"
        @click="activeType = ''"
      >
        全部
      </button>
      <button
        v-for="type in types"
        :key="type"
        class="chip"
        :class="{ active: activeType === type }"
        type="button"
        @click="activeType = type"
      >
        {{ type }}
      </button>
    </div>

    <div v-loading="loading" class="topic-list">
      <div
        v-for="question in filtered"
        :key="question.id"
        class="topic-card"
        @click="router.push(`/student/topic/${question.id}`)"
      >
        <div class="topic-head">
          <el-tag size="small" effect="plain" round>
            {{ question.questionType || '未分类' }}
          </el-tag>
          <el-tag
            v-if="question.hasAdopt === 1"
            type="success"
            size="small"
            effect="plain"
            round
          >
            已采纳
          </el-tag>
          <el-tag
            v-else-if="question.hasAdopt === 2"
            type="info"
            size="small"
            effect="plain"
            round
          >
            不采纳
          </el-tag>
          <span class="topic-student">{{ studentName(question.stuId) }}</span>
          <span class="topic-time">{{ formatDateTime(question.createTime) }}</span>
        </div>
        <p class="topic-content">{{ question.content }}</p>
        <div class="topic-foot">
          <span><el-icon><Star /></el-icon>{{ question.likeNum || 0 }}</span>
          <span><el-icon><Collection /></el-icon>{{ question.collectionNum || 0 }}</span>
          <span class="more">查看详情 →</span>
        </div>
      </div>
    </div>

    <el-empty
      v-if="!loading && !filtered.length"
      description="暂无话题，来发布第一个问题吧"
      :image-size="90"
    >
      <el-button type="primary" @click="router.push('/student/topic/create')">
        发布问题
      </el-button>
    </el-empty>

    <div v-if="hasMore" class="load-more">
      <el-button :loading="loadingMore" @click="loadMore">加载更多</el-button>
    </div>
    <div v-else-if="questions.length" class="no-more">没有更多了</div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { getTopicTypes, listTopicQuestions } from '@/api/studentTopic'
import { getAllActiveStudents } from '@/api/studentLookup'
import { formatDateTime } from '@/utils/format'

const router = useRouter()

const loading = ref(false)
const loadingMore = ref(false)
const questions = ref([])
const types = ref([])
const students = ref({})
const activeType = ref('')
const pageNum = ref(1)
const pageSize = 10
const hasMore = ref(false)

const filtered = computed(() => {
  if (!activeType.value) return questions.value
  return questions.value.filter((item) => item.questionType === activeType.value)
})

function studentName(stuId) {
  return students.value[Number(stuId)] || `学员#${stuId}`
}

async function loadFirst() {
  loading.value = true
  try {
    const [list, typeList, studentList] = await Promise.all([
      listTopicQuestions({ pageNum: 1, pageSize }),
      getTopicTypes().catch(() => []),
      getAllActiveStudents().catch(() => [])
    ])
    pageNum.value = 1
    questions.value = list || []
    hasMore.value = (list || []).length === pageSize
    types.value = typeList || []
    students.value = Object.fromEntries(
      (studentList || []).map((item) => [Number(item.id), item.stuName])
    )
  } catch (e) {
    questions.value = []
  } finally {
    loading.value = false
  }
}

async function loadMore() {
  if (!hasMore.value || loadingMore.value) return
  loadingMore.value = true
  try {
    const next = pageNum.value + 1
    const list = await listTopicQuestions({ pageNum: next, pageSize })
    pageNum.value = next
    questions.value = [...questions.value, ...(list || [])]
    hasMore.value = (list || []).length === pageSize
  } catch (e) {
    // 拦截器已提示
  } finally {
    loadingMore.value = false
  }
}

onMounted(loadFirst)
</script>

<style scoped>
.topic-page {
  max-width: 1000px;
  margin: 0 auto;
  padding: 24px 20px 48px;
}

.page-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 16px;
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

.chips {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
  margin-bottom: 16px;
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
}

.topic-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  min-height: 180px;
}

.topic-card {
  background: #fff;
  border: 1px solid var(--border-soft);
  border-radius: 14px;
  padding: 16px 18px;
  cursor: pointer;
  transition: transform 0.16s ease, box-shadow 0.16s ease, border-color 0.16s ease;
}

.topic-card:hover {
  transform: translateY(-2px);
  border-color: #bfdbfe;
  box-shadow: 0 16px 32px -24px rgba(37, 99, 235, 0.5);
}

.topic-head {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.topic-student {
  font-size: 12px;
  color: #64748b;
}

.topic-time {
  margin-left: auto;
  font-size: 11px;
  color: #cbd5e1;
}

.topic-content {
  margin: 10px 0 8px;
  font-size: 14px;
  line-height: 1.7;
  color: #334155;
  word-break: break-word;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.topic-foot {
  display: flex;
  align-items: center;
  gap: 14px;
  font-size: 12px;
  color: #94a3b8;
}

.topic-foot span {
  display: inline-flex;
  align-items: center;
  gap: 3px;
}

.topic-foot .more {
  margin-left: auto;
  color: #2563eb;
}

.load-more {
  display: flex;
  justify-content: center;
  padding-top: 18px;
}

.no-more {
  padding-top: 18px;
  text-align: center;
  font-size: 12px;
  color: #cbd5e1;
}

@media (max-width: 640px) {
  .topic-page {
    padding: 16px 12px 32px;
  }
}
</style>
