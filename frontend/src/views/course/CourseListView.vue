<template>
  <div class="page">
    <PageHeader
      title="课程管理"
      description="维护课程基础信息、封面与分类；点击课程行查看详情，章节通过「章节」进入管理"
    >
      <template #actions>
        <el-button type="primary" :icon="Plus" @click="openCreate">新增课程</el-button>
      </template>
    </PageHeader>

    <div class="page-card">
      <div class="toolbar">
        <el-input
          v-model="query.keyword"
          placeholder="课程名称 / 简介关键字"
          :prefix-icon="Search"
          clearable
          @keyup.enter="handleSearch"
          @clear="handleSearch"
        />
        <el-cascader
          v-model="query.couTypeIds"
          :options="typeOptions"
          :props="cascaderProps"
          placeholder="课程分类"
          clearable
          @change="handleSearch"
        />
        <el-select
          v-model="query.teaId"
          placeholder="授课教师"
          clearable
          @change="handleSearch"
        >
          <el-option v-for="item in teachers" :key="item.id" :label="item.teaName" :value="item.id" />
        </el-select>
        <el-select v-model="query.status" placeholder="状态" clearable style="width: 120px" @change="handleSearch">
          <el-option label="草稿" :value="0" />
          <el-option label="上架" :value="1" />
          <el-option label="下架" :value="2" />
        </el-select>
        <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
        <el-button :icon="RefreshLeft" @click="handleReset">重置</el-button>
        <span class="spacer" />
        <span class="text-muted">共 {{ page.total }} 条（已过滤逻辑删除）</span>
      </div>

      <el-table
        v-loading="loading"
        :data="page.list"
        stripe
        empty-text="暂无课程"
        style="width: 100%"
        row-class-name="course-row"
        @row-click="openDetail"
      >
        <el-table-column label="封面" width="72">
          <template #default="{ row }">
            <CourseCover :src="row.couPic" :name="row.couName" :size="44" />
          </template>
        </el-table-column>

        <el-table-column label="课程名称" min-width="190">
          <template #default="{ row }">
            <div class="course-name">{{ row.couName }}</div>
            <div class="course-intro ellipsis">{{ row.couIntroduction || '暂无简介' }}</div>
          </template>
        </el-table-column>

        <el-table-column label="分类" width="140">
          <template #default="{ row }">
            <div class="type-cell">
              <span class="parent">{{ row.parentTypeName || '—' }}</span>
              <span class="child">{{ row.typeName }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="teaName" label="授课教师" width="110" />

        <el-table-column label="价格" width="95" align="right">
          <template #default="{ row }">{{ formatPrice(row.couPrice) }}</template>
        </el-table-column>

        <el-table-column prop="couCataNum" label="章节" width="70" align="center" />

        <el-table-column label="点击 / 购买" width="100" align="center">
          <template #default="{ row }">{{ row.clicks }} / {{ row.purchase }}</template>
        </el-table-column>

        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small" effect="plain">
              {{ statusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="创建时间" width="145">
          <template #default="{ row }">
            <span class="date-text">{{ formatDateTime(row.createTime) }}</span>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="240" fixed="right">
          <template #default="{ row }">
            <div class="table-actions">
              <el-button link type="primary" @click.stop="toChapters(row)">章节</el-button>
              <el-button link type="primary" @click.stop="openEdit(row)">编辑</el-button>
              <el-button
                link
                :type="row.status === 1 ? 'warning' : 'success'"
                @click.stop="handleToggleStatus(row)"
              >
                {{ row.status === 1 ? '下架' : '上架' }}
              </el-button>
              <el-button link type="danger" @click.stop="handleDelete(row)">删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <AppPagination
        :page-num="query.pageNum"
        :page-size="query.pageSize"
        :total="page.total"
        @update:page-num="query.pageNum = $event"
        @update:page-size="query.pageSize = $event"
        @change="loadData"
      />
    </div>

    <CourseFormDrawer
      v-model:visible="drawerVisible"
      :course="editingCourse"
      :type-options="typeOptions"
      :teachers="teachers"
      @saved="handleSaved"
    />

    <CourseDetailDrawer v-model:visible="detailVisible" :course="detailCourse" />
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, RefreshLeft, Search } from '@element-plus/icons-vue'
import PageHeader from '@/components/PageHeader.vue'
import CourseCover from '@/components/CourseCover.vue'
import AppPagination from '@/components/AppPagination.vue'
import CourseFormDrawer from './CourseFormDrawer.vue'
import CourseDetailDrawer from './CourseDetailDrawer.vue'
import { deleteCourse, getCourseTypes, listCourses, updateCourseStatus } from '@/api/course'
import { listTeachers } from '@/api/teacher'
import { formatDateTime, formatPrice } from '@/utils/format'

const router = useRouter()
const route = useRoute()

const loading = ref(false)
const teachers = ref([])
const typeOptions = ref([])
const drawerVisible = ref(false)
const editingCourse = ref(null)
const detailVisible = ref(false)
const detailCourse = ref(null)

const query = reactive({
  keyword: '',
  couTypeIds: [],
  teaId: null,
  status: null,
  pageNum: 1,
  pageSize: 10
})

const page = reactive({
  list: [],
  total: 0
})

const cascaderProps = {
  value: 'value',
  label: 'label',
  children: 'children',
  emitPath: true,
  checkStrictly: true
}

function toOptions(tree) {
  return (tree || []).map((node) => ({
    value: node.id,
    label: node.typeName,
    children: node.children && node.children.length ? toOptions(node.children) : undefined
  }))
}

async function loadTypes() {
  const tree = await getCourseTypes()
  typeOptions.value = toOptions(tree)
}

async function loadTeachers() {
  teachers.value = await listTeachers()
}

async function loadData() {
  loading.value = true
  try {
    const data = await listCourses({
      keyword: query.keyword || undefined,
      couTypeIds:
        query.couTypeIds && query.couTypeIds.length ? query.couTypeIds : undefined,
      teaId: query.teaId || undefined,
      status: query.status === null || query.status === '' ? undefined : query.status,
      pageNum: query.pageNum,
      pageSize: query.pageSize
    })
    page.list = data.list
    page.total = data.total
    query.pageNum = data.pageNum
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  query.pageNum = 1
  loadData()
}

function handleReset() {
  query.keyword = ''
  query.couTypeIds = []
  query.teaId = null
  query.status = null
  query.pageNum = 1
  loadData()
}

function statusText(status) {
  return status === 0 ? '草稿' : status === 2 ? '下架' : '上架'
}

function statusType(status) {
  return status === 1 ? 'success' : status === 2 ? 'info' : 'warning'
}

async function handleToggleStatus(row) {
  const next = row.status === 1 ? 2 : 1
  try {
    await ElMessageBox.confirm(
      `确定${next === 1 ? '上架' : '下架'}课程「${row.couName}」吗？`,
      next === 1 ? '上架课程' : '下架课程',
      { type: 'warning', confirmButtonText: '确定', cancelButtonText: '取消' }
    )
  } catch (e) {
    return
  }
  await updateCourseStatus(row.id, next)
  ElMessage.success(next === 1 ? '课程已上架' : '课程已下架')
  loadData()
}

function openCreate() {
  editingCourse.value = null
  drawerVisible.value = true
}

function openDetail(row) {
  if (!row) return
  detailCourse.value = { ...row }
  detailVisible.value = true
}

function openEdit(row) {
  editingCourse.value = { ...row }
  drawerVisible.value = true
}

function handleSaved() {
  drawerVisible.value = false
  loadData()
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(
      `确定删除课程「${row.couName}」吗？后端执行逻辑删除（deleted = 1）。`,
      '删除课程',
      { type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消' }
    )
  } catch (e) {
    return
  }

  try {
    await deleteCourse(row.id)
  } catch (e) {
    return
  }

  ElMessage.success('课程已删除')
  if (page.list.length === 1 && query.pageNum > 1) query.pageNum -= 1
  loadData()
}

function toChapters(row) {
  router.push(`/course/${row.id}/chapter`)
}

onMounted(async () => {
  await Promise.all([loadTypes(), loadTeachers()])

  const category = Number(route.query.category)
  if (category) {
    query.couTypeIds = [category]
  }
  await loadData()

  if (route.query.create === '1') {
    const parent = Number(route.query.parent) || 0
    editingCourse.value = category ? { couTypeId: category, couParTypeId: parent } : null
    drawerVisible.value = true
    router.replace({ path: '/course', query: category ? { category } : {} })
  }
})
</script>

<style scoped>
.course-name {
  font-size: 13px;
  font-weight: 500;
  color: #1f2d3d;
  line-height: 1.4;
}

.course-intro {
  font-size: 12px;
  color: #94a3b8;
  max-width: 320px;
  line-height: 1.5;
}

.type-cell {
  display: flex;
  flex-direction: column;
  line-height: 1.35;
}

.type-cell .parent {
  font-size: 12px;
  color: #94a3b8;
}

.type-cell .child {
  font-size: 13px;
  color: #475569;
}

:deep(.course-row) {
  cursor: pointer;
}
</style>
