<template>
  <div class="page">
    <PageHeader
      title="学生管理"
      description="维护学生基础信息、学习时长、积分与 7 位打卡记录"
    >
      <template #actions>
        <el-button type="primary" :icon="Plus" @click="openCreate">新增学生</el-button>
      </template>
    </PageHeader>

    <div class="page-card">
      <div class="toolbar">
        <el-input
          v-model="query.stuName"
          placeholder="学生姓名"
          :prefix-icon="Search"
          clearable
          @keyup.enter="handleSearch"
          @clear="handleSearch"
        />
        <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
        <el-button :icon="RefreshLeft" @click="handleReset">重置</el-button>
        <span class="spacer" />
        <span class="text-muted">共 {{ page.total }} 名学生</span>
      </div>

      <el-table
        v-loading="loading"
        :data="page.list"
        stripe
        empty-text="暂无学生"
        style="width: 100%"
      >
        <el-table-column prop="id" label="学生ID" width="90" />
        <el-table-column prop="userId" label="用户ID" width="100" />
        <el-table-column prop="username" label="用户名" width="120" />

        <el-table-column label="姓名" width="130">
          <template #default="{ row }">
            <div class="student-name">
              <el-avatar :size="26" class="student-avatar" :src="row.pic || undefined">
                {{ row.stuName.slice(0, 1) }}
              </el-avatar>
              <span>{{ row.stuName }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="department" label="部门" width="130">
          <template #default="{ row }">{{ row.department || '—' }}</template>
        </el-table-column>

        <el-table-column label="总学习时长" min-width="140">
          <template #default="{ row }">{{ formatMinutes(row.stuStudyTime) }}</template>
        </el-table-column>

        <el-table-column label="积分" width="80" align="right">
          <template #default="{ row }">
            <span class="score">{{ row.stuScore }}</span>
          </template>
        </el-table-column>

        <el-table-column label="本周打卡" width="190">
          <template #default="{ row }">
            <div class="clock-cell">
              <span
                v-for="(day, index) in clockToDays(row.clock)"
                :key="index"
                :class="['clock-dot', { active: day === '1' }]"
                :title="weekLabels[index]"
              />
            </div>
          </template>
        </el-table-column>

        <el-table-column label="创建时间" width="150">
          <template #default="{ row }">
            <span class="date-text">{{ formatDateTime(row.createTime) }}</span>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <div class="table-actions">
              <el-button link type="primary" @click="openDetail(row)">详情</el-button>
              <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
              <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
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

    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑学生' : '新增学生'"
      width="520px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="isEdit ? editRules : createRules"
        label-width="110px"
      >
        <template v-if="!isEdit">
          <el-form-item label="用户名" prop="username">
            <el-input v-model="form.username" maxlength="20" placeholder="学生登录用户名" />
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input
              v-model="form.password"
              type="password"
              show-password
              placeholder="学生登录密码"
            />
          </el-form-item>
        </template>

        <el-form-item v-if="isEdit" label="用户ID" prop="userId">
          <el-input-number v-model="form.userId" :min="1" :step="1" style="width: 100%" />
          <div class="form-tip">对应 user.id，逻辑外键。</div>
        </el-form-item>

        <el-form-item label="学生姓名" prop="stuName">
          <el-input v-model="form.stuName" maxlength="20" show-word-limit placeholder="例如：张三" />
        </el-form-item>

        <el-form-item label="部门" prop="department">
          <el-input v-model="form.department" maxlength="50" placeholder="例如：研发部" />
        </el-form-item>

        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" maxlength="20" />
        </el-form-item>

        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" maxlength="100" />
        </el-form-item>

        <el-form-item label="总学习时长" prop="stuStudyTime">
          <el-input-number
            v-model="form.stuStudyTime"
            :min="0"
            :step="10"
            style="width: 100%"
          >
            <template #suffix>
              <span class="input-unit">分钟</span>
            </template>
          </el-input-number>
        </el-form-item>

        <el-form-item label="积分" prop="stuScore">
          <el-input-number v-model="form.stuScore" :min="0" :step="10" style="width: 100%" />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSubmit">保存</el-button>
      </template>
    </el-dialog>

    <el-drawer v-model="detailVisible" title="学生详情" size="440px">
      <el-descriptions v-if="detail" :column="1" border>
        <el-descriptions-item label="学生ID">{{ detail.id }}</el-descriptions-item>
        <el-descriptions-item label="用户ID">{{ detail.userId }}</el-descriptions-item>
        <el-descriptions-item label="用户名">{{ detail.username || '—' }}</el-descriptions-item>
        <el-descriptions-item label="姓名">{{ detail.stuName }}</el-descriptions-item>
        <el-descriptions-item label="部门">{{ detail.department || '—' }}</el-descriptions-item>
        <el-descriptions-item label="手机号">{{ detail.phone || '—' }}</el-descriptions-item>
        <el-descriptions-item label="邮箱">{{ detail.email || '—' }}</el-descriptions-item>
        <el-descriptions-item label="总学习时长">
          {{ formatMinutes(detail.stuStudyTime) }}（{{ detail.stuStudyTime }} 分钟）
        </el-descriptions-item>
        <el-descriptions-item label="积分">{{ detail.stuScore }}</el-descriptions-item>
        <el-descriptions-item label="本周打卡">
          <div class="clock-cell">
            <span
              v-for="(day, index) in clockToDays(detail.clock)"
              :key="index"
              :class="['clock-dot', { active: day === '1' }]"
              :title="weekLabels[index]"
            />
          </div>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">
          {{ formatDateTime(detail.createTime) }}
        </el-descriptions-item>
        <el-descriptions-item label="更新时间">
          {{ formatDateTime(detail.updateTime) }}
        </el-descriptions-item>
      </el-descriptions>

      <el-empty v-else description="正在加载学生信息…" :image-size="70" />
    </el-drawer>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, RefreshLeft, Search } from '@element-plus/icons-vue'
import PageHeader from '@/components/PageHeader.vue'
import AppPagination from '@/components/AppPagination.vue'
import {
  createStudentWithUser,
  deleteStudent,
  getStudent,
  listStudents,
  updateStudent
} from '@/api/student'
import {
  clockToDays,
  formatDateTime,
  formatMinutes,
  weekLabels
} from '@/utils/format'

const loading = ref(false)
const saving = ref(false)
const dialogVisible = ref(false)
const detailVisible = ref(false)
const detailLoading = ref(false)
const detail = ref(null)
const formRef = ref()

const query = reactive({
  stuName: '',
  pageNum: 1,
  pageSize: 10
})

const page = reactive({
  list: [],
  total: 0
})

const form = reactive({
  id: null,
  userId: null,
  username: '',
  password: '',
  stuName: '',
  department: '',
  phone: '',
  email: '',
  stuStudyTime: 0,
  stuScore: 100
})

const isEdit = computed(() => Boolean(form.id))

const baseRules = {
  stuName: [
    { required: true, message: '请输入学生姓名', trigger: 'blur' },
    { max: 20, message: '学生姓名不能超过 20 个字', trigger: 'blur' }
  ]
}

const editRules = {
  ...baseRules,
  userId: [{ required: true, message: '请输入用户ID', trigger: 'blur' }]
}

const createRules = {
  ...baseRules,
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function loadData() {
  loading.value = true
  try {
    const data = await listStudents({
      stuName: query.stuName || undefined,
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
  query.stuName = ''
  query.pageNum = 1
  loadData()
}

function openCreate() {
  form.id = null
  form.userId = null
  form.username = ''
  form.password = ''
  form.stuName = ''
  form.department = ''
  form.phone = ''
  form.email = ''
  form.stuStudyTime = 0
  form.stuScore = 100
  dialogVisible.value = true
  if (formRef.value) formRef.value.clearValidate()
}

function openEdit(row) {
  form.id = row.id
  form.userId = row.userId
  form.username = ''
  form.password = ''
  form.stuName = row.stuName
  form.department = row.department || ''
  form.phone = row.phone || ''
  form.email = row.email || ''
  form.stuStudyTime = Number(row.stuStudyTime) || 0
  form.stuScore = Number(row.stuScore) || 0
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
    if (isEdit.value) {
      await updateStudent({
        id: form.id,
        userId: Number(form.userId),
        stuName: form.stuName.trim(),
        department: form.department || null,
        phone: form.phone || null,
        email: form.email || null,
        stuStudyTime: Number(form.stuStudyTime) || 0,
        stuScore: Number(form.stuScore) || 0
      })
      ElMessage.success('学生信息已更新')
    } else {
      await createStudentWithUser({
        username: form.username.trim(),
        password: form.password,
        stuName: form.stuName.trim(),
        department: form.department || null,
        phone: form.phone || null,
        email: form.email || null,
        stuStudyTime: Number(form.stuStudyTime) || 0,
        stuScore: Number(form.stuScore) || 0
      })
      ElMessage.success('学生已新增')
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
    await ElMessageBox.confirm(
      `确定删除学生「${row.stuName}」吗？后端执行逻辑删除（deleted = 1）。`,
      '删除学生',
      { type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消' }
    )
  } catch (e) {
    return
  }

  try {
    await deleteStudent(row.id)
  } catch (e) {
    return
  }

  ElMessage.success('学生已删除')
  if (page.list.length === 1 && query.pageNum > 1) query.pageNum -= 1
  loadData()
}

async function openDetail(row) {
  detail.value = null
  detailVisible.value = true
  detailLoading.value = true
  try {
    detail.value = await getStudent(row.id)
  } finally {
    detailLoading.value = false
  }
}

onMounted(loadData)
</script>

<style scoped>
.account-cell {
  display: flex;
  flex-direction: column;
  line-height: 1.35;
}

.account-cell span:first-child {
  font-size: 13px;
  color: #475569;
}

.student-name {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: #1f2d3d;
}

.student-avatar {
  background: linear-gradient(135deg, #2563eb, #60a5fa);
  color: #fff;
  font-size: 12px;
  flex: 0 0 auto;
}

.score {
  font-weight: 600;
  color: #b45309;
}

.clock-cell {
  display: flex;
  align-items: center;
  gap: 4px;
}

.clock-dot {
  width: 12px;
  height: 12px;
  border-radius: 3px;
  background: #e2e8f0;
  border: 1px solid #cbd5e1;
}

.clock-dot.active {
  background: linear-gradient(135deg, #2563eb, #60a5fa);
  border-color: #2563eb;
}

.input-unit {
  margin-left: 4px;
  color: #64748b;
  font-size: 13px;
  white-space: nowrap;
}

.form-tip {
  margin-top: 6px;
  font-size: 12px;
  line-height: 1.6;
  color: #94a3b8;
}
</style>
