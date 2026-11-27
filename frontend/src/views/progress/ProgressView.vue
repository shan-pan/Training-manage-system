<template>
  <div class="page">
    <PageHeader title="学习进度" description="按课程 / 班级查看学生章节完成情况" />

    <div class="page-card">
      <div class="toolbar">
        <el-select v-model="courseId" placeholder="选择课程" filterable style="width: 280px" @change="loadData">
          <el-option v-for="item in courses" :key="item.id" :label="item.couName" :value="item.id" />
        </el-select>
        <el-select v-model="classId" placeholder="按班级过滤（可选）" clearable style="width: 220px" @change="loadData">
          <el-option v-for="item in classes" :key="item.id" :label="item.className" :value="item.id" />
        </el-select>
        <el-button :icon="RefreshLeft" @click="loadData">刷新</el-button>
        <span class="spacer" />
        <span class="text-muted">共 {{ rows.length }} 名学生</span>
      </div>

      <el-table v-loading="loading" :data="rows" stripe empty-text="暂无学习数据" style="width: 100%">
        <el-table-column prop="stuName" label="学生" width="140" />
        <el-table-column label="章节完成" width="140" align="center">
          <template #default="{ row }">
            {{ row.completedChapters || 0 }} / {{ row.totalChapters || 0 }}
          </template>
        </el-table-column>
        <el-table-column label="完成度" min-width="220">
          <template #default="{ row }">
            <el-progress :percentage="Number(row.progress || 0)" :stroke-width="8" />
          </template>
        </el-table-column>
        <el-table-column label="学习时长" width="140" align="right">
          <template #default="{ row }">{{ formatDuration(row.studyTime) }}</template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { RefreshLeft } from '@element-plus/icons-vue'
import PageHeader from '@/components/PageHeader.vue'
import { listCourses } from '@/api/course'
import { getAllClasses } from '@/api/class'
import { listCourseStudentProgress } from '@/api/progress'

const loading = ref(false)
const courses = ref([])
const classes = ref([])
const courseId = ref(null)
const classId = ref(null)
const rows = ref([])

function formatDuration(seconds) {
  const total = Number(seconds || 0)
  if (!total) return '0 分钟'
  const minutes = Math.round(total / 60)
  if (minutes < 60) return `${minutes} 分钟`
  const hours = Math.floor(minutes / 60)
  const rest = minutes % 60
  return rest ? `${hours} 小时 ${rest} 分钟` : `${hours} 小时`
}

async function loadData() {
  if (!courseId.value) {
    rows.value = []
    return
  }
  loading.value = true
  try {
    rows.value = (await listCourseStudentProgress(courseId.value, classId.value)) || []
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  const [coursePage, classList] = await Promise.all([
    listCourses({ pageNum: 1, pageSize: 200 }),
    getAllClasses().catch(() => [])
  ])
  courses.value = (coursePage && coursePage.list) || []
  classes.value = classList || []
  if (courses.value.length) {
    courseId.value = courses.value[0].id
    await loadData()
  }
})
</script>

<style scoped>
.toolbar {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 14px;
}

.spacer {
  flex: 1;
}

.text-muted {
  color: #94a3b8;
  font-size: 12px;
}
</style>
