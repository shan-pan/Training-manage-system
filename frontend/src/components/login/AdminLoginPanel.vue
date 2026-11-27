<template>
  <div class="login-card">
    <div class="login-card-head">
      <h2>登录管理端</h2>
      <p>使用管理端账号进入管理后台</p>
    </div>

    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-position="top"
      size="large"
      @submit.prevent="handleSubmit"
    >
      <el-form-item label="用户名" prop="username">
        <el-input
          v-model="form.username"
          placeholder="请输入管理端用户名"
          :prefix-icon="User"
          clearable
        />
      </el-form-item>
      <el-form-item label="密码" prop="password">
        <el-input
          v-model="form.password"
          type="password"
          placeholder="请输入密码"
          :prefix-icon="Lock"
          show-password
          @keyup.enter="handleSubmit"
        />
      </el-form-item>

      <div class="login-form-row">
        <el-checkbox v-model="remember">记住我</el-checkbox>
        <span class="login-muted">密码由后端 BCrypt 校验</span>
      </div>

      <el-button type="primary" class="login-submit" :loading="loading" @click="handleSubmit">
        进入管理后台
      </el-button>
    </el-form>

    <div class="login-switch">
      <span>我是学员</span>
      <button type="button" class="login-switch-link" @click="$emit('switch-role')">
        前往学员中心 →
      </button>
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Lock, User } from '@element-plus/icons-vue'
import { getCurrentTeacher, login } from '@/api/auth'
import { useTeacherStore } from '@/stores/teacher'
import { isLoggedIn, setToken, setUser } from '@/utils/auth'

defineEmits(['switch-role'])

const router = useRouter()
const route = useRoute()
const teacherStore = useTeacherStore()

const formRef = ref()
const loading = ref(false)
const remember = ref(true)
const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

onMounted(() => {
  if (isLoggedIn()) {
    router.replace('/dashboard')
    return
  }
  const remembered = localStorage.getItem('training_remember_username')
  if (remembered) {
    form.username = remembered
    remember.value = true
  }
})

async function handleSubmit() {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch (e) {
    return
  }

  loading.value = true
  try {
    const data = await login({ username: form.username, password: form.password })
    setToken(data.token)
    setUser({ ...data.userInfo })

    let profile
    try {
      profile = await getCurrentTeacher()
    } catch (e) {
      profile = {
        ...data.userInfo,
        teaName: data.userInfo.username,
        pic: '',
        coursNum: 0
      }
    }
    teacherStore.setProfile(profile)

    if (remember.value) {
      localStorage.setItem('training_remember_username', form.username)
    } else {
      localStorage.removeItem('training_remember_username')
    }

    ElMessage.success(`登录成功，欢迎回来，${profile.teaName || data.userInfo.username}`)
    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : '/dashboard'
    router.replace(redirect)
  } catch (e) {
    // 请求拦截器已提示错误
  } finally {
    loading.value = false
  }
}
</script>
