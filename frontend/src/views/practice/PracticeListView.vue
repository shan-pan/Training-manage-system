<template>
  <div class="page">
    <PageHeader
      title="实践管理"
      description="维护课程实践活动、时间与状态，并查看学生报名名单"
    >
      <template #actions>
        <el-button type="primary" :icon="Plus" @click="openCreate">新增实践</el-button>
      </template>
    </PageHeader>

    <div class="page-card">
      <div class="toolbar">
        <el-select
          v-model="query.courseId"
          placeholder="按课程筛选"
          clearable
          @change="handleFilterChange"
        >
          <el-option
            v-for="item in courses"
            :key="item.id"
            :label="item.couName"
            :value="item.id"
          />
        </el-select>

        <el-select
          v-model="query.status"
          placeholder="按状态筛选"
          clearable
          @change="handleFilterChange"
        >
          <el-option label="未开始" :value="0" />
          <el-option label="进行中" :value="1" />
          <el-option label="已结束" :value="2" />
        </el-select>

        <el-button :icon="RefreshLeft" @click="handleReset">重置</el-button>
        <span class="spacer" />
        <span class="text-muted">共 {{ filtered.length }} 条实践</span>
      </div>

      <el-table
        v-loading="loading"
        :data="paged"
        stripe
        empty-text="暂无实践数据"
        style="width: 100%"
      >
        <el-table-column label="实践名称" min-width="190">
          <template #default="{ row }">
            <div class="practice-name">{{ row.praName }}</div>
            <div class="practice-main ellipsis">{{ row.praMain || '暂无内容描述' }}</div>
          </template>
        </el-table-column>

        <el-table-column label="关联课程" min-width="150">
          <template #default="{ row }">{{ courseNameOf(row) }}</template>
        </el-table-column>

        <el-table-column label="报名人数" width="100" align="center">
          <template #default="{ row }">{{ row.signupCount || 0 }}</template>
        </el-table-column>

        <el-table-column prop="praSite" label="实践地点" min-width="140" />

        <el-table-column label="开始时间" width="150">
          <template #default="{ row }">
            <span class="date-text">{{ formatDateTime(row.startTime) }}</span>
          </template>
        </el-table-column>

        <el-table-column label="结束时间" width="150">
          <template #default="{ row }">
            <span class="date-text">{{ formatDateTime(row.endTime) }}</span>
          </template>
        </el-table-column>

        <el-table-column label="状态" width="80" align="center">
          <template #default="{ row }">
            <StatusTag type="practice" :value="row.status" />
          </template>
        </el-table-column>

        <el-table-column label="操作" width="170" fixed="right">
          <template #default="{ row }">
            <div class="table-actions">
              <el-button link type="primary" @click="openSignups(row)">报名名单</el-button>
              <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
              <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <AppPagination
        :page-num="query.pageNum"
        :page-size="query.pageSize"
        :total="filtered.length"
        @update:page-num="query.pageNum = $event"
        @update:page-size="query.pageSize = $event"
      />
    </div>

    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑实践' : '新增实践'"
      width="560px"
      :close-on-click-modal="false"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="实践名称" prop="praName">
          <el-input v-model="form.praName" maxlength="50" show-word-limit placeholder="例如：Springboot实训项目" />
        </el-form-item>

        <el-form-item label="关联课程" prop="couId">
          <el-select v-model="form.couId" placeholder="请选择课程" style="width: 100%">
            <el-option
              v-for="item in courses"
              :key="item.id"
              :label="item.couName"
              :value="item.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="实践地点" prop="praSite">
          <el-input v-model="form.praSite" maxlength="200" show-word-limit placeholder="例如：实训楼C101" />
        </el-form-item>

        <el-form-item label="内容描述" prop="praMain">
          <el-input
            v-model="form.praMain"
            type="textarea"
            :rows="3"
            maxlength="200"
            show-word-limit
            placeholder="实践内容与要求"
          />
        </el-form-item>

        <el-form-item label="开始时间" prop="startTime">
          <el-date-picker
            v-model="form.startTime"
            type="datetime"
            value-format="YYYY-MM-DD HH:mm:ss"
            placeholder="选择开始时间"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="结束时间" prop="endTime">
          <el-date-picker
            v-model="form.endTime"
            type="datetime"
            value-format="YYYY-MM-DD HH:mm:ss"
            placeholder="选择结束时间"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :value="0">未开始</el-radio>
            <el-radio :value="1">进行中</el-radio>
            <el-radio :value="2">已结束</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSubmit">保存</el-button>
      </template>
    </el-dialog>

    <el-drawer
      v-model="signupVisible"
      :title="currentPractice ? `报名名单 · ${currentPractice.praName}` : '报名名单'"
      size="520px"
    >
      <div v-if="currentPractice" class="signup-summary">
        <span>关联课程：{{ currentPractice.courseName }}</span>
        <StatusTag type="practice" :value="currentPractice.status" />
      </div>

      <el-table
        v-loading="signupLoading"
        :data="signups"
        empty-text="暂无学生报名"
        style="width: 100%"
      >
        <el-table-column prop="studentName" label="学生" width="110" />
        <el-table-column prop="stuId" label="学生ID" width="100" />
        <el-table-column prop="stuScore" label="积分" width="90" align="right" />
        <el-table-column label="报名时间" min-width="160">
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
      </el-table>
    </el-drawer>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, RefreshLeft } from '@element-plus/icons-vue'
import PageHeader from '@/components/PageHeader.vue'
import AppPagination from '@/components/AppPagination.vue'
import StatusTag from '@/components/StatusTag.vue'
import { listCourses } from '@/api/course'
import {
  deletePractice,
  listPracticeSignups,
  listPractices,
  savePractice,
  updatePractice
} from '@/api/practice'
import { useTeacherStore } from '@/stores/teacher'
import { formatDateTime } from '@/utils/format'

const teacherStore = useTeacherStore()

const loading = ref(false)
const saving = ref(false)
const courses = ref([])
const practices = ref([])

const query = reactive({
  courseId: null,
  status: null,
  pageNum: 1,
  pageSize: 10
})

const dialogVisible = ref(false)
const formRef = ref()

const form = reactive({
  id: null,
  couId: null,
  praName: '',
  praSite: '',
  praMain: '',
  startTime: '',
  endTime: '',
  status: 0
})

const isEdit = computed(() => Boolean(form.id))

const signupVisible = ref(false)
const signupLoading = ref(false)
const signups = ref([])
const currentPractice = ref(null)

const filtered = computed(() =>
  practices.value.filter((item) => {
    const courseOk = !query.courseId || Number(item.couId) === Number(query.courseId)
    const statusOk =
      query.status == null || query.status === '' || Number(item.status) === Number(query.status)
    return courseOk && statusOk
  })
)

const paged = computed(() => {
  const start = (query.pageNum - 1) * query.pageSize
  return filtered.value.slice(start, start + query.pageSize)
})

const rules = {
  praName: [
    { required: true, message: '请输入实践名称', trigger: 'blur' },
    { max: 50, message: '实践名称不能超过 50 个字', trigger: 'blur' }
  ],
  couId: [{ required: true, message: '请选择关联课程', trigger: 'change' }],
  praSite: [
    { required: true, message: '请输入实践地点', trigger: 'blur' },
    { max: 200, message: '实践地点不能超过 200 个字', trigger: 'blur' }
  ],
  praMain: [{ max: 200, message: '内容描述不能超过 200 个字', trigger: 'blur' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [
    {
      validator: (rule, value, callback) => {
        if (!value) {
          callback(new Error('请选择结束时间'))
          return
        }
        if (form.startTime && new Date(value) <= new Date(form.startTime)) {
          callback(new Error('结束时间必须晚于开始时间'))
          return
        }
        callback()
      },
      trigger: 'change'
    }
  ]
}

async function loadData() {
  loading.value = true
  try {
    const [coursePage, practiceList] = await Promise.all([
      listCourses({ pageNum: 1, pageSize: 100 }),
      listPractices()
    ])
    courses.value = coursePage.list
    practices.value = practiceList
  } finally {
    loading.value = false
  }
}

/** 列表返回 courseName；为空时用已加载的课程列表兜底 */
function courseNameOf(row) {
  if (row.courseName) return row.courseName
  const course = courses.value.find((item) => Number(item.id) === Number(row.couId))
  return course ? course.couName : `课程#${row.couId}`
}

function handleFilterChange() {
  query.pageNum = 1
}

function handleReset() {
  query.courseId = null
  query.status = null
  query.pageNum = 1
}

function openCreate() {
  form.id = null
  form.couId = courses.value.length ? courses.value[0].id : null
  form.praName = ''
  form.praSite = ''
  form.praMain = ''
  form.startTime = ''
  form.endTime = ''
  form.status = 0
  dialogVisible.value = true
  if (formRef.value) formRef.value.clearValidate()
}

function openEdit(row) {
  form.id = row.id
  form.couId = row.couId
  form.praName = row.praName
  form.praSite = row.praSite
  form.praMain = row.praMain || ''
  form.startTime = row.startTime
  form.endTime = row.endTime || ''
  form.status = Number(row.status) || 0
  dialogVisible.value = true
  if (formRef.value) formRef.value.clearValidate()
}

async function handleSubmit() {
  if (!formRef.value) return

  try {
    await formRef.value.validate()
  } catch (e) {
    return
  }

  saving.value = true
  try {
    const payload = {
      id: form.id,
      teaId: (teacherStore.state.profile && teacherStore.state.profile.id) || 2001,
      couId: Number(form.couId),
      praName: form.praName.trim(),
      praSite: form.praSite.trim(),
      praMain: form.praMain,
      startTime: form.startTime,
      endTime: form.endTime || null,
      status: Number(form.status)
    }

    if (isEdit.value) {
      await updatePractice(payload)
      ElMessage.success('实践已更新')
    } else {
      await savePractice(payload)
      ElMessage.success('实践已新增')
    }

    dialogVisible.value = false
    await loadData()
  } catch (e) {
    // 拦截器已提示
  } finally {
    saving.value = false
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(`确定删除实践「${row.praName}」吗？`, '删除实践', {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消'
    })
  } catch (e) {
    return
  }

  try {
    await deletePractice(row.id)
  } catch (e) {
    return
  }

  ElMessage.success('实践已删除')
  await loadData()
}

async function openSignups(row) {
  currentPractice.value = row
  signupVisible.value = true
  signupLoading.value = true
  try {
    const signupList = await listPracticeSignups(row.id)
    signups.value = (signupList || []).map((item) => ({
      ...item,
      studentName: item.studentName || `学生#${item.stuId}`,
      stuScore: item.stuScore != null ? item.stuScore : 0
    }))
  } finally {
    signupLoading.value = false
  }
}

onMounted(loadData)
</script>

<style scoped>
.practice-name {
  font-size: 13px;
  font-weight: 500;
  color: #1f2d3d;
  line-height: 1.4;
}

.practice-main {
  font-size: 12px;
  color: #94a3b8;
  max-width: 320px;
  line-height: 1.5;
}

.signup-summary {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 14px;
  padding: 10px 12px;
  background: #f8fafc;
  border: 1px solid var(--border-soft);
  border-radius: 8px;
  font-size: 12px;
  color: #64748b;
}

</style>
