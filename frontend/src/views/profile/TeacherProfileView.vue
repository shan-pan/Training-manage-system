<template>
  <div class="page">
    <PageHeader
      title="个人中心"
      description="当前教师资料与头像"
    />

    <div v-if="teacher" class="profile-card">
      <div class="profile-head">
        <el-avatar :size="64" :src="avatarSrc" class="avatar">{{ initial }}</el-avatar>
        <div class="profile-info">
          <div class="name-row">
            <h1>{{ teacher.teaName || teacher.username }}</h1>
            <el-tag size="small" effect="plain" round>
              {{ teacher.role === 0 ? '教师' : `角色 ${teacher.role}` }}
            </el-tag>
          </div>
          <p class="meta">
            用户名：{{ teacher.username || '-' }} · 教师ID：{{ teacher.id }} · 课程数：{{ teacher.coursNum || 0 }}
          </p>
        </div>
      </div>

      <el-divider />

      <el-form ref="formRef" :model="form" :rules="rules" label-width="110px" class="profile-form">
        <el-form-item label="教师姓名" prop="teaName">
          <el-input v-model="form.teaName" maxlength="20" show-word-limit placeholder="教师姓名" />
        </el-form-item>
        <el-form-item label="头像">
          <ImageUploader v-model="form.pic" type="avatar" auth="teacher" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="saving" @click="handleSubmit">保存资料</el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-form-item>
      </el-form>

      <el-divider />

      <el-form :model="passwordForm" label-width="110px" class="profile-form">
        <el-form-item label="旧密码">
          <el-input v-model="passwordForm.oldPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="新密码">
          <el-input v-model="passwordForm.newPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="确认新密码">
          <el-input v-model="passwordForm.confirmPassword" type="password" show-password />
        </el-form-item>
        <el-form-item>
          <el-button type="warning" :loading="passwordSaving" @click="handleChangePassword">
            修改密码
          </el-button>
        </el-form-item>
      </el-form>

      <el-alert type="info" :closable="false" show-icon>
        <template #title>说明</template>
        <div class="form-tip">
          当前登录不校验密码；修改密码会把新密码以 BCrypt 存储，便于后续启用密码校验。
        </div>
      </el-alert>
    </div>

    <div v-else class="page-card">
      <el-skeleton :rows="4" animated />
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import PageHeader from '@/components/PageHeader.vue'
import ImageUploader from '@/components/ImageUploader.vue'
import { getCurrentTeacher } from '@/api/auth'
import { updateTeacherProfile } from '@/api/teacherProfile'
import { changeTeacherPassword } from '@/api/teacher'
import { useTeacherStore } from '@/stores/teacher'

const teacherStore = useTeacherStore()

const teacher = computed(() => teacherStore.state.profile)
const formRef = ref()
const saving = ref(false)

const form = reactive({
  teaName: '',
  pic: ''
})

const passwordSaving = ref(false)
const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const rules = {
  teaName: [
    { required: true, message: '请输入教师姓名', trigger: 'blur' },
    { max: 20, message: '教师姓名不能超过 20 个字', trigger: 'blur' }
  ]
}

const initial = computed(() => {
  const name = (teacher.value && (teacher.value.teaName || teacher.value.username)) || '师'
  return name.slice(0, 1)
})

const avatarSrc = computed(() => {
  const pic = (teacher.value && teacher.value.pic) || ''
  return /^(https?:|blob:|data:|\/uploads\/)/.test(pic) ? pic : ''
})

function resetForm() {
  const current = teacher.value || {}
  form.teaName = current.teaName || ''
  form.pic = current.pic || ''
  if (formRef.value) formRef.value.clearValidate()
}

async function loadData() {
  try {
    const current = await getCurrentTeacher()
    if (current) teacherStore.setProfile(current)
    resetForm()
  } catch (e) {
    resetForm()
  }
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
    await updateTeacherProfile({
      teaName: form.teaName.trim(),
      pic: form.pic
    })
    const current = await getCurrentTeacher().catch(() => null)
    if (current) {
      teacherStore.setProfile(current)
    } else {
      teacherStore.setProfile({
        ...(teacher.value || {}),
        teaName: form.teaName.trim(),
        pic: form.pic
      })
    }
    resetForm()
    ElMessage.success('资料已更新')
  } catch (e) {
    // 拦截器已提示
  } finally {
    saving.value = false
  }
}

async function handleChangePassword() {
  if (!teacher.value || !teacher.value.id) {
    ElMessage.warning('教师信息未加载')
    return
  }
  if (!passwordForm.newPassword) {
    ElMessage.warning('请输入新密码')
    return
  }
  if (passwordForm.newPassword !== passwordForm.confirmPassword) {
    ElMessage.warning('两次输入的新密码不一致')
    return
  }
  passwordSaving.value = true
  try {
    await changeTeacherPassword(
      teacher.value.id,
      passwordForm.oldPassword,
      passwordForm.newPassword
    )
    passwordForm.oldPassword = ''
    passwordForm.newPassword = ''
    passwordForm.confirmPassword = ''
    ElMessage.success('密码已修改')
  } finally {
    passwordSaving.value = false
  }
}

onMounted(loadData)
</script>

<style scoped>
.profile-card {
  background: #fff;
  border: 1px solid var(--border-soft);
  border-radius: 16px;
  box-shadow: var(--shadow-card);
  padding: 24px 28px;
}

.profile-head {
  display: flex;
  align-items: center;
  gap: 18px;
}

.avatar {
  background: linear-gradient(135deg, #2563eb, #38bdf8);
  color: #fff;
  font-size: 24px;
  flex: 0 0 auto;
}

.name-row {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.name-row h1 {
  margin: 0;
  font-size: 22px;
  color: #1f2d3d;
  font-weight: 600;
}

.meta {
  margin: 6px 0 0;
  font-size: 12px;
  color: #94a3b8;
}

.profile-form {
  max-width: 620px;
}

.form-tip {
  margin-top: 6px;
  font-size: 12px;
  line-height: 1.6;
  color: #94a3b8;
}
</style>
