<template>
  <div class="page">
    <PageHeader title="课程评价" />

    <div class="page-card">
      <div class="toolbar">
        <el-select
          v-model="courseId"
          placeholder="选择课程"
          style="width: 320px"
          @change="loadStatistics"
        >
          <el-option
            v-for="course in courses"
            :key="course.id"
            :label="course.couName"
            :value="course.id"
          />
        </el-select>
        <span class="spacer" />
        <span class="text-muted" v-if="courseId">课程 ID：{{ courseId }}</span>
      </div>

      <div v-loading="loading" class="stats-row">
        <div class="stat-card">
          <strong>{{ statistics.averageScore || 0 }}</strong>
          <span>平均分</span>
        </div>
        <div class="stat-card">
          <strong>{{ statistics.totalCount || 0 }}</strong>
          <span>评价总数</span>
        </div>
        <div class="stat-card">
          <strong>{{ statistics.appraises ? statistics.appraises.length : 0 }}</strong>
          <span>当前列表</span>
        </div>
      </div>

      <el-table
        v-loading="loading"
        :data="appraises"
        stripe
        empty-text="该课程暂无评价"
        style="width: 100%"
      >
        <el-table-column label="学生" width="120">
          <template #default="{ row }">{{ row.studentName || studentName(row.stuId) }}</template>
        </el-table-column>
        <el-table-column label="评分" width="170">
          <template #default="{ row }">
            <el-rate :model-value="row.evaluateScore" disabled show-score />
          </template>
        </el-table-column>
        <el-table-column prop="couAppraise" label="评价内容" min-width="320" show-overflow-tooltip />
        <el-table-column label="评价时间" width="170">
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="90" fixed="right">
          <template #default="{ row }">
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import PageHeader from '@/components/PageHeader.vue'
import { listCourses } from '@/api/course'
import { deleteTeacherAppraise, getCourseAppraiseStatistics } from '@/api/teacherAppraise'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAllActiveStudents } from '@/api/student'
import { formatDateTime } from '@/utils/format'

const loading = ref(false)
const courses = ref([])
const courseId = ref(null)
const statistics = ref({ averageScore: 0, totalCount: 0, appraises: [] })
const students = ref({})

const appraises = computed(() => statistics.value.appraises || [])

function studentName(stuId) {
  return students.value[Number(stuId)] || `学生#${stuId}`
}

async function loadStatistics() {
  if (!courseId.value) {
    statistics.value = { averageScore: 0, totalCount: 0, appraises: [] }
    return
  }
  loading.value = true
  try {
    const data = await getCourseAppraiseStatistics(courseId.value)
    statistics.value = data || { averageScore: 0, totalCount: 0, appraises: [] }
  } catch (e) {
    statistics.value = { averageScore: 0, totalCount: 0, appraises: [] }
  } finally {
    loading.value = false
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(
      `确定删除该课程评价吗？`,
      '删除评价',
      { type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消' }
    )
  } catch (e) {
    return
  }
  await deleteTeacherAppraise(row.id)
  ElMessage.success('评价已删除')
  await loadStatistics()
}

async function loadData() {
  loading.value = true
  try {
    const [coursePage, studentList] = await Promise.all([
      listCourses({ pageNum: 1, pageSize: 100 }),
      getAllActiveStudents().catch(() => [])
    ])
    courses.value = (coursePage && coursePage.list) || []
    students.value = Object.fromEntries(
      (studentList || []).map((item) => [Number(item.id), item.stuName])
    )
    if (courses.value.length) {
      courseId.value = courses.value[0].id
      await loadStatistics()
    }
  } finally {
    loading.value = false
  }
}

onMounted(loadData)
</script>

<style scoped>
.stats-row {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 14px;
  margin: 16px 0;
}

.stat-card {
  background: #f8fafc;
  border: 1px solid var(--border-soft);
  border-radius: 12px;
  padding: 14px 18px;
  display: flex;
  align-items: baseline;
  gap: 10px;
}

.stat-card strong {
  font-size: 24px;
  color: #1f2d3d;
}

.stat-card span {
  font-size: 12px;
  color: #94a3b8;
}

@media (max-width: 640px) {
  .stats-row {
    grid-template-columns: 1fr;
  }
}
</style>
