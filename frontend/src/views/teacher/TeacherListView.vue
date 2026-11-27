<template>
  <div class="page">
    <PageHeader
      title="教师管理"
      description="教师账号（user role=0）与教师信息（teacher）统一管理"
    >
      <template #actions>
        <el-button type="primary" :icon="Plus" @click="openCreate">新增教师</el-button>
      </template>
    </PageHeader>

    <div class="page-card">
      <div class="toolbar">
        <span class="text-muted">共 {{ teachers.length }} 位教师</span>
        <span class="spacer" />
        <el-button :icon="RefreshLeft" @click="loadData">刷新</el-button>
      </div>

      <el-table v-loading="loading" :data="teachers" stripe empty-text="暂无教师" style="width: 100%">
        <el-table-column label="教师" min-width="200">
          <template #default="{ row }">
            <div class="teacher-cell">
              <el-avatar :size="34" :src="row.pic || undefined">
                {{ (row.teaName || '师').slice(0, 1) }}
              </el-avatar>
              <div class="teacher-copy">
                <strong>{{ row.teaName }}</strong>
                <span>{{ row.username || '—' }}</span>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="userId" label="用户ID" width="100" />
        <el-table-column prop="coursNum" label="课程数" width="100" align="center" />
        <el-table-column label="创建时间" width="170">
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="170" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog
      v-model="dialogVisible"
      :title="form.id ? '编辑教师' : '新增教师'"
      width="520px"
      :close-on-click-modal="false"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" maxlength="20" placeholder="教师登录用户名" />
        </el-form-item>
        <el-form-item :label="form.id ? '新密码' : '密码'" prop="password">
          <el-input
            v-model="form.password"
            type="password"
            show-password
            :placeholder="form.id ? '留空表示不修改密码' : '教师登录密码'"
          />
        </el-form-item>
        <el-form-item label="教师姓名" prop="teaName">
          <el-input v-model="form.teaName" maxlength="20" show-word-limit />
        </el-form-item>
        <el-form-item label="头像">
          <ImageUploader v-model="form.pic" type="avatar" auth="teacher" />
        </el-form-item>
        <el-form-item label="课程数" prop="coursNum">
          <el-input-number v-model="form.coursNum" :min="0" :step="1" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSubmit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, RefreshLeft } from '@element-plus/icons-vue'
import PageHeader from '@/components/PageHeader.vue'
import ImageUploader from '@/components/ImageUploader.vue'
import {
  createTeacher,
  deleteTeacher,
  listTeachers,
  updateTeacher
} from '@/api/teacher'
import { formatDateTime } from '@/utils/format'

const loading = ref(false)
const saving = ref(false)
const dialogVisible = ref(false)
const teachers = ref([])
const formRef = ref()

const form = reactive({
  id: null,
  username: '',
  password: '',
  teaName: '',
  pic: '',
  coursNum: 0
})

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { max: 20, message: '用户名不能超过 20 个字符', trigger: 'blur' }
  ],
  teaName: [
    { required: true, message: '请输入教师姓名', trigger: 'blur' },
    { max: 20, message: '教师姓名不能超过 20 个字符', trigger: 'blur' }
  ],
  password: [
    {
      validator: (rule, value, callback) => {
        if (!form.id && !value) callback(new Error('新增教师时密码不能为空'))
        else callback()
      },
      trigger: 'blur'
    }
  ]
}

async function loadData() {
  loading.value = true
  try {
    teachers.value = (await listTeachers()) || []
  } finally {
    loading.value = false
  }
}

function openCreate() {
  form.id = null
  form.username = ''
  form.password = ''
  form.teaName = ''
  form.pic = ''
  form.coursNum = 0
  dialogVisible.value = true
  if (formRef.value) formRef.value.clearValidate()
}

function openEdit(row) {
  form.id = row.id
  form.username = row.username || ''
  form.password = ''
  form.teaName = row.teaName || ''
  form.pic = row.pic || ''
  form.coursNum = Number(row.coursNum) || 0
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
      username: form.username.trim(),
      teaName: form.teaName.trim(),
      pic: form.pic || null,
      coursNum: Number(form.coursNum) || 0
    }
    if (form.password) payload.password = form.password
    if (form.id) {
      await updateTeacher(form.id, payload)
      ElMessage.success('教师信息已更新')
    } else {
      await createTeacher(payload)
      ElMessage.success('教师已新增')
    }
    dialogVisible.value = false
    await loadData()
  } finally {
    saving.value = false
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(
      `确定删除教师「${row.teaName}」吗？名下存在课程时会被拒绝。`,
      '删除教师',
      { type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消' }
    )
  } catch (e) {
    return
  }
  await deleteTeacher(row.id)
  ElMessage.success('教师已删除')
  await loadData()
}

onMounted(loadData)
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

.teacher-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.teacher-copy {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.teacher-copy strong {
  font-size: 13px;
  color: #1f2d3d;
}

.teacher-copy span {
  font-size: 11px;
  color: #94a3b8;
}
</style>
