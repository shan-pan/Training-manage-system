<template>
  <div class="login-card">
    <div class="login-card-head">
      <h2>登录学员中心</h2>
      <p>使用学生账号查看课程与学习记录</p>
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
          placeholder="请输入学生用户名"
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

      <el-button type="primary" class="login-submit" :loading="loading" @click="handleSubmit">
        进入学员中心
      </el-button>
    </el-form>

    <div class="login-switch">
      <span>我是管理员</span>
      <button type="button" class="login-switch-link" @click="$emit('switch-role')">
        前往管理端 →
      </button>
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Lock, User } from '@element-plus/icons-vue'
import { getStudentProfile, studentLogin } from '@/api/studentAuth'
import { useStudentStore } from '@/stores/student'
import { isStudentLoggedIn, setStudentToken } from '@/utils/studentAuth'

defineEmits(['switch-role'])

const router = useRouter()
const route = useRoute()
const store = useStudentStore()

const formRef = ref()
const loading = ref(false)
const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

onMounted(() => {
  if (isStudentLoggedIn()) {
    router.replace('/student/home')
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
    const data = await studentLogin({
      username: form.username,
      password: form.password
    })
    setStudentToken(data.token)
    const profile = await getStudentProfile()
    store.setProfile(profile)
    await store.refreshCart()
    ElMessage.success(`欢迎回来，${profile.stuName}`)
    const redirect =
      typeof route.query.redirect === 'string' ? route.query.redirect : '/student/home'
    router.replace(redirect)
  } catch (e) {
    // 请求拦截器已提示错误
  } finally {
    loading.value = false
  }
}
</script>
