<template>
  <div class="page">
    <PageHeader
      title="班级详情"
      :description="classInfo ? classInfo.className : '正在加载班级信息…'"
      :back="true"
      @back="router.push('/class')"
    >
      <template #actions>
        <el-button :icon="Refresh" :loading="loading" @click="loadAll">刷新</el-button>
      </template>
    </PageHeader>

    <template v-if="classInfo">
      <div class="page-card summary">
        <div class="summary-main">
          <div class="summary-title">{{ classInfo.className }}</div>
          <div class="summary-meta">
            <span>班级ID：{{ classInfo.id }}</span>
            <span>创建时间：{{ formatDateTime(classInfo.createTime) }}</span>
          </div>
        </div>
        <div class="summary-stats">
          <div class="mini-stat">
            <strong>{{ classStudents.length }}</strong>
            <span>当前学生</span>
          </div>
          <div class="mini-stat">
            <strong>{{ classCourses.length }}</strong>
            <span>已分配课程</span>
          </div>
          <div class="mini-stat">
            <strong>{{ classInfo.classStuNum }}</strong>
            <span>class_stu_num</span>
          </div>
        </div>
      </div>

      <div class="page-card">
        <el-tabs v-model="activeTab">
          <el-tab-pane name="students">
            <template #label>
              <span class="tab-label">
                班级学生
                <el-badge :value="classStudents.length" type="primary" :max="99" />
              </span>
            </template>

            <div class="tab-toolbar">
              <span class="text-muted">
                对应 /api/class/{classId}/students 与 /available-students
              </span>
              <el-button type="primary" :icon="Plus" @click="openStudentDialog">
                添加学生
              </el-button>
            </div>

            <el-table
              v-loading="loading"
              :data="classStudents"
              stripe
              empty-text="该班级暂无学生"
              style="width: 100%"
            >
              <el-table-column prop="id" label="学生ID" width="100" />
              <el-table-column prop="stuName" label="姓名" width="120" />
              <el-table-column prop="userId" label="用户ID" width="100" />
              <el-table-column label="积分" width="100" align="right">
                <template #default="{ row }">{{ row.stuScore }}</template>
              </el-table-column>
              <el-table-column label="总学习时长" min-width="150">
                <template #default="{ row }">{{ formatMinutes(row.stuStudyTime) }}</template>
              </el-table-column>
              <el-table-column label="操作" width="100" fixed="right">
                <template #default="{ row }">
                  <el-button link type="danger" @click="handleRemoveStudent(row)">
                    移除
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>

          <el-tab-pane name="courses">
            <template #label>
              <span class="tab-label">
                班级课程
                <el-badge :value="classCourses.length" type="primary" :max="99" />
              </span>
            </template>

            <div class="tab-toolbar">
              <span class="text-muted">
                对应 /api/class/{classId}/courses 与 /available-courses
              </span>
              <el-button type="primary" :icon="Plus" @click="openCourseDialog">
                分配课程
              </el-button>
            </div>

            <el-table
              v-loading="loading"
              :data="classCourses"
              stripe
              empty-text="该班级暂未分配课程"
              style="width: 100%"
            >
              <el-table-column label="课程" min-width="240">
                <template #default="{ row }">
                  <div class="course-cell">
                    <CourseCover :src="row.couPic" :name="row.couName" :size="40" />
                    <div class="course-copy">
                      <strong class="ellipsis">{{ row.couName }}</strong>
                      <span class="ellipsis">{{ row.teaName }}</span>
                    </div>
                  </div>
                </template>
              </el-table-column>
              <el-table-column label="价格" width="100" align="right">
                <template #default="{ row }">{{ formatPrice(row.couPrice) }}</template>
              </el-table-column>
              <el-table-column prop="couCataNum" label="章节数" width="100" align="center" />
              <el-table-column label="操作" width="100" fixed="right">
                <template #default="{ row }">
                  <el-button link type="danger" @click="handleRemoveCourse(row)">
                    移除
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>

          <el-tab-pane name="teachers">
            <template #label>
              <span class="tab-label">
                授课教师
                <el-badge :value="classTeachers.length" type="primary" :max="99" />
              </span>
            </template>

            <div class="tab-toolbar">
              <span class="text-muted">对应 /api/class/{classId}/teachers</span>
              <el-button type="primary" :icon="Plus" @click="openTeacherDialog">
                添加教师
              </el-button>
            </div>

            <el-table
              v-loading="loading"
              :data="classTeachers"
              stripe
              empty-text="该班级暂未绑定授课教师"
              style="width: 100%"
            >
              <el-table-column label="教师" min-width="200">
                <template #default="{ row }">
                  <div class="course-cell">
                    <el-avatar :size="34" :src="row.pic || undefined">
                      {{ (row.teaName || '师').slice(0, 1) }}
                    </el-avatar>
                    <div class="course-copy">
                      <strong class="ellipsis">{{ row.teaName }}</strong>
                      <span class="ellipsis">{{ row.username || `教师#${row.id}` }}</span>
                    </div>
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="coursNum" label="课程数" width="100" align="center" />
              <el-table-column label="操作" width="100" fixed="right">
                <template #default="{ row }">
                  <el-button link type="danger" @click="handleRemoveTeacher(row)">
                    移除
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>
        </el-tabs>
      </div>
    </template>

    <div v-else class="page-card">
      <el-empty description="班级不存在或已被删除">
        <el-button type="primary" @click="router.push('/class')">返回班级列表</el-button>
      </el-empty>
    </div>

    <el-dialog
      v-model="studentDialogVisible"
      title="添加学生到班级"
      width="660px"
      :close-on-click-modal="false"
    >
      <el-table
        v-loading="availableLoading"
        :data="availableStudents"
        empty-text="没有可加入该班级的学生"
        max-height="420"
        style="width: 100%"
      >
        <el-table-column prop="stuName" label="姓名" width="120" />
        <el-table-column prop="userId" label="用户ID" width="100" />
        <el-table-column label="积分" width="90" align="right">
          <template #default="{ row }">{{ row.stuScore }}</template>
        </el-table-column>
        <el-table-column label="总学习时长" min-width="150">
          <template #default="{ row }">{{ formatMinutes(row.stuStudyTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="90" fixed="right">
          <template #default="{ row }">
            <el-button
              link
              type="primary"
              :loading="addingId === row.id"
              @click="handleAddStudent(row)"
            >
              加入
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-alert type="info" :closable="false" show-icon class="dialog-tip">
        <template #title>接口说明</template>
        <div class="tip-text">
          POST /api/class/{classId}/students/{studentId}。后端会同步维护
          class_stu_num，并为该学生补建班级课程的订单记录。
        </div>
      </el-alert>

      <template #footer>
        <el-button @click="studentDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="courseDialogVisible"
      title="分配课程到班级"
      width="700px"
      :close-on-click-modal="false"
    >
      <el-table
        v-loading="availableLoading"
        :data="availableCourses"
        empty-text="没有可分配的课程"
        max-height="420"
        style="width: 100%"
      >
        <el-table-column label="课程" min-width="240">
          <template #default="{ row }">
            <div class="course-cell">
              <CourseCover :src="row.couPic" :name="row.couName" :size="38" />
              <div class="course-copy">
                <strong class="ellipsis">{{ row.couName }}</strong>
                <span class="ellipsis">{{ row.teaName }}</span>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="价格" width="100" align="right">
          <template #default="{ row }">{{ formatPrice(row.couPrice) }}</template>
        </el-table-column>
        <el-table-column prop="couCataNum" label="章节数" width="90" align="center" />
        <el-table-column label="操作" width="90" fixed="right">
          <template #default="{ row }">
            <el-button
              link
              type="primary"
              :loading="addingCourseId === row.id"
              @click="handleAddCourse(row)"
            >
              分配
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-alert type="info" :closable="false" show-icon class="dialog-tip">
        <template #title>接口说明</template>
        <div class="tip-text">
          POST /api/class/{classId}/courses/{courseId}。当前只列出未分配给该班级的课程。
        </div>
      </el-alert>

      <template #footer>
        <el-button @click="courseDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="teacherDialogVisible" title="添加授课教师" width="620px">
      <el-table :data="availableTeachers" stripe empty-text="没有可添加的教师" style="width: 100%">
        <el-table-column label="教师" min-width="200">
          <template #default="{ row }">
            <div class="course-cell">
              <el-avatar :size="34" :src="row.pic || undefined">
                {{ (row.teaName || '师').slice(0, 1) }}
              </el-avatar>
              <div class="course-copy">
                <strong class="ellipsis">{{ row.teaName }}</strong>
                <span class="ellipsis">{{ row.username || `教师#${row.id}` }}</span>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="coursNum" label="课程数" width="100" align="center" />
        <el-table-column label="操作" width="100" align="center">
          <template #default="{ row }">
            <el-button
              link
              type="primary"
              :loading="addingTeacherId === row.id"
              @click="handleAddTeacher(row)"
            >
              添加
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <el-button @click="teacherDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Refresh } from '@element-plus/icons-vue'
import PageHeader from '@/components/PageHeader.vue'
import CourseCover from '@/components/CourseCover.vue'
import {
  addCourseToClass,
  addStudentToClass,
  addTeacherToClass,
  getAvailableCourses,
  getAvailableStudents,
  getClass,
  getClassCourses,
  getClassStudents,
  getClassTeachers,
  removeCourseFromClass,
  removeStudentFromClass,
  removeTeacherFromClass
} from '@/api/class'
import { listTeachers } from '@/api/teacher'
import { formatDateTime, formatMinutes, formatPrice } from '@/utils/format'

const route = useRoute()
const router = useRouter()
const classId = computed(() => route.params.id)

const loading = ref(false)
const classInfo = ref(null)
const classStudents = ref([])
const classCourses = ref([])
const classTeachers = ref([])
const activeTab = ref('students')

const teacherDialogVisible = ref(false)
const availableTeachers = ref([])
const addingTeacherId = ref(null)

const studentDialogVisible = ref(false)
const courseDialogVisible = ref(false)
const availableLoading = ref(false)
const availableStudents = ref([])
const availableCourses = ref([])
const addingId = ref(null)
const addingCourseId = ref(null)

async function loadAll() {
  loading.value = true
  try {
    const [info, students, courses, teachers] = await Promise.all([
      getClass(classId.value),
      getClassStudents(classId.value),
      getClassCourses(classId.value),
      getClassTeachers(classId.value).catch(() => [])
    ])
    classInfo.value = info
    classStudents.value = students
    classCourses.value = courses
    classTeachers.value = teachers || []
  } finally {
    loading.value = false
  }
}

async function refreshStudents() {
  const [info, students] = await Promise.all([
    getClass(classId.value),
    getClassStudents(classId.value)
  ])
  classInfo.value = info
  classStudents.value = students
}

async function refreshCourses() {
  classCourses.value = await getClassCourses(classId.value)
}

async function refreshTeachers() {
  classTeachers.value = (await getClassTeachers(classId.value)) || []
}

async function openTeacherDialog() {
  teacherDialogVisible.value = true
  try {
    const all = await listTeachers()
    const assigned = new Set(classTeachers.value.map((item) => Number(item.id)))
    availableTeachers.value = (all || []).filter((item) => !assigned.has(Number(item.id)))
  } catch (e) {
    availableTeachers.value = []
  }
}

async function handleAddTeacher(teacher) {
  addingTeacherId.value = teacher.id
  try {
    await addTeacherToClass(classId.value, teacher.id)
    ElMessage.success(`已添加授课教师「${teacher.teaName}」`)
    teacherDialogVisible.value = false
    await refreshTeachers()
  } finally {
    addingTeacherId.value = null
  }
}

async function handleRemoveTeacher(row) {
  try {
    await ElMessageBox.confirm(
      `确定移除授课教师「${row.teaName}」吗？`,
      '移除教师',
      { type: 'warning', confirmButtonText: '移除', cancelButtonText: '取消' }
    )
  } catch (e) {
    return
  }
  await removeTeacherFromClass(classId.value, row.id)
  ElMessage.success('教师已移除')
  await refreshTeachers()
}

async function openStudentDialog() {
  studentDialogVisible.value = true
  availableLoading.value = true
  try {
    availableStudents.value = await getAvailableStudents(classId.value)
  } finally {
    availableLoading.value = false
  }
}

async function openCourseDialog() {
  courseDialogVisible.value = true
  availableLoading.value = true
  try {
    availableCourses.value = await getAvailableCourses(classId.value)
  } finally {
    availableLoading.value = false
  }
}

async function handleAddStudent(row) {
  try {
    await ElMessageBox.confirm(
      '加入该学生后，后端会自动为该学生创建班级课程的订单（不扣积分）。确定继续吗？',
      '自动建单提示',
      { type: 'warning', confirmButtonText: '继续加入', cancelButtonText: '取消' }
    )
  } catch (e) {
    return
  }

  addingId.value = row.id
  try {
    await addStudentToClass(classId.value, row.id)
    ElMessage.success(`已将「${row.stuName}」加入班级`)
    await Promise.all([refreshStudents(), openStudentDialog()])
  } catch (e) {
    // 拦截器已提示
  } finally {
    addingId.value = null
  }
}

async function handleRemoveStudent(row) {
  try {
    await ElMessageBox.confirm(
      `确定将「${row.stuName}」移出班级吗？对应的 student_class 关联会被删除。`,
      '移除学生',
      { type: 'warning', confirmButtonText: '移除', cancelButtonText: '取消' }
    )
  } catch (e) {
    return
  }

  await removeStudentFromClass(classId.value, row.id)
  ElMessage.success('学生已移出班级')
  await refreshStudents()
}

async function handleAddCourse(row) {
  try {
    await ElMessageBox.confirm(
      '分配该课程后，后端会为该班所有学生自动创建课程订单（不扣积分）。确定继续吗？',
      '自动建单提示',
      { type: 'warning', confirmButtonText: '继续分配', cancelButtonText: '取消' }
    )
  } catch (e) {
    return
  }

  addingCourseId.value = row.id
  try {
    await addCourseToClass(classId.value, row.id)
    ElMessage.success(`已分配课程「${row.couName}」`)
    await Promise.all([refreshCourses(), openCourseDialog()])
  } catch (e) {
    // 拦截器已提示
  } finally {
    addingCourseId.value = null
  }
}

async function handleRemoveCourse(row) {
  try {
    await ElMessageBox.confirm(
      `确定从班级移除课程「${row.couName}」吗？对应的 course_class 关联会被删除。`,
      '移除课程',
      { type: 'warning', confirmButtonText: '移除', cancelButtonText: '取消' }
    )
  } catch (e) {
    return
  }

  await removeCourseFromClass(classId.value, row.id)
  ElMessage.success('课程已从班级移除')
  await refreshCourses()
}

onMounted(loadAll)
</script>

<style scoped>
.summary {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}

.summary-title {
  font-size: 18px;
  font-weight: 600;
  color: #1f2d3d;
}

.summary-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  margin-top: 8px;
  font-size: 12px;
  color: #94a3b8;
}

.summary-stats {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.mini-stat {
  min-width: 96px;
  padding: 10px 14px;
  border-radius: 10px;
  background: #f8fafc;
  border: 1px solid var(--border-soft);
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  line-height: 1.3;
}

.mini-stat strong {
  font-size: 20px;
  color: #1f2d3d;
}

.mini-stat span {
  font-size: 11px;
  color: #94a3b8;
}

.tab-label {
  display: inline-flex;
  align-items: center;
  gap: 10px;
}

.tab-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin: 6px 0 14px;
  flex-wrap: wrap;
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

.dialog-tip {
  margin-top: 16px;
  border-radius: 8px;
}

.tip-text {
  margin-top: 4px;
  font-size: 12px;
  line-height: 1.7;
  color: #64748b;
}
</style>
