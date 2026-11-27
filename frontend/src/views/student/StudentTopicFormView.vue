<template>
  <div class="topic-form-page">
    <el-page-header
      class="page-header"
      @back="router.push(isEdit ? `/student/topic/${topicId}` : '/student/topic')"
    >
      <template #content>
        <span class="header-title">{{ isEdit ? '编辑问题' : '发布问题' }}</span>
      </template>
    </el-page-header>

    <div class="page-card form-card">
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-position="top"
        v-loading="loading"
      >
        <el-form-item label="问题内容（≤300字）" prop="content">
          <el-input
            v-model="form.content"
            type="textarea"
            :rows="6"
            maxlength="300"
            show-word-limit
            placeholder="描述你的问题，尽量提供背景与细节"
          />
        </el-form-item>

        <el-form-item label="问题类型" prop="questionType">
          <el-select
            v-model="form.questionType"
            filterable
            allow-create
            default-first-option
            placeholder="选择或输入类型"
            style="width: 100%"
          >
            <el-option
              v-for="type in types"
              :key="type"
              :label="type"
              :value="type"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="问题图片">
          <div v-if="existingImages.length" class="existing-images">
            <el-image
              v-for="url in existingImages"
              :key="url"
              :src="url"
              :preview-src-list="existingImages"
              fit="cover"
              class="existing-image"
            />
          </div>
          <ImageUploader v-model="newImages" :multiple="true" type="image" auth="student" />
          <div class="form-tip">已有图片不可在此删除；新增图片会在保存后追加。</div>
        </el-form-item>

        <el-form-item label="关联班级（可选）">
          <el-select
            v-model="form.classId"
            clearable
            placeholder="选择班级"
            style="width: 100%"
          >
            <el-option
              v-for="item in classes"
              :key="item.id"
              :label="item.className"
              :value="item.id"
            />
          </el-select>
        </el-form-item>

        <el-alert type="info" :closable="false" show-icon class="form-tip">
          <template #title>图片说明</template>
          <div class="tip-text">
            本表单用于发布文字问题，已有图片可在详情页查看。
          </div>
        </el-alert>

        <div class="form-actions">
          <el-button @click="router.push(isEdit ? `/student/topic/${topicId}` : '/student/topic')">
            取消
          </el-button>
          <el-button type="primary" :loading="saving" @click="handleSubmit">
            {{ isEdit ? '保存修改' : '发布' }}
          </el-button>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  addTopicImages,
  createTopicQuestion,
  getTopicImages,
  getTopicQuestion,
  getTopicTypes,
  updateTopicQuestion
} from '@/api/studentTopic'
import ImageUploader from '@/components/ImageUploader.vue'
import { getStudentClasses } from '@/api/studentProfile'
import { useStudentStore } from '@/stores/student'

const route = useRoute()
const router = useRouter()
const store = useStudentStore()

const profile = computed(() => store.state.profile)
const topicId = computed(() => Number(route.params.id))
const isEdit = computed(() => Boolean(route.params.id))

const formRef = ref()
const loading = ref(false)
const saving = ref(false)
const types = ref([])
const classes = ref([])
const existingImages = ref([])
const newImages = ref([])

const form = reactive({
  content: '',
  questionType: '',
  classId: null
})

const rules = {
  content: [
    { required: true, message: '请输入问题内容', trigger: 'blur' },
    { max: 300, message: '问题内容不能超过 300 字', trigger: 'blur' }
  ],
  questionType: [{ required: true, message: '请选择或输入问题类型', trigger: 'change' }]
}

async function loadOptions() {
  const [typeList, classList] = await Promise.all([
    getTopicTypes().catch(() => []),
    getStudentClasses(profile.value ? profile.value.id : 0).catch(() => [])
  ])
  types.value = typeList || []
  classes.value = classList || []
}

async function loadQuestion() {
  const question = await getTopicQuestion(topicId.value)
  if (!question) {
    ElMessage.error('问题不存在')
    router.replace('/student/topic')
    return
  }
  if (!profile.value || Number(question.stuId) !== Number(profile.value.id)) {
    ElMessage.warning('只能编辑自己的问题')
    router.replace(`/student/topic/${topicId.value}`)
    return
  }
  form.content = question.content || ''
  form.questionType = question.questionType || ''
  form.classId = question.classId || null
  if (form.questionType && !types.value.includes(form.questionType)) {
    types.value = [form.questionType, ...types.value]
  }
  existingImages.value = (await getTopicImages(topicId.value).catch(() => [])) || []
}

async function init() {
  loading.value = true
  try {
    await loadOptions()
    if (isEdit.value) {
      await loadQuestion()
    } else {
      form.questionType = types.value[0] || '技术问题'
      form.classId = classes.value.length ? classes.value[0].id : null
    }
  } finally {
    loading.value = false
  }
}

async function handleSubmit() {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch (e) {
    return
  }

  if (!profile.value) {
    ElMessage.warning('请先登录')
    return
  }

  saving.value = true
  try {
    const payload = {
      stuId: profile.value.id,
      content: form.content.trim(),
      questionType: form.questionType,
      classId: form.classId || null
    }

    if (isEdit.value) {
      await updateTopicQuestion(topicId.value, { ...payload, id: topicId.value })
      if (newImages.value.length) {
        await addTopicImages(topicId.value, newImages.value)
      }
      ElMessage.success('问题已更新')
      router.push(`/student/topic/${topicId.value}`)
    } else {
      const created = await createTopicQuestion(payload)
      if (created && created.id && newImages.value.length) {
        await addTopicImages(created.id, newImages.value)
      }
      ElMessage.success('问题已发布')
      router.push('/student/topic')
    }
  } catch (e) {
    // 拦截器已提示
  } finally {
    saving.value = false
  }
}

onMounted(init)
</script>

<style scoped>
.existing-images {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 10px;
}

.existing-image {
  width: 88px;
  height: 88px;
  border-radius: 8px;
  border: 1px solid #e2e8f0;
}

.topic-form-page {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px 20px 48px;
}

.page-header {
  margin-bottom: 16px;
}

.header-title {
  font-size: 16px;
  font-weight: 600;
  color: #1f2d3d;
}

.form-card {
  min-height: 320px;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 8px;
}

.form-tip {
  margin-bottom: 18px;
  border-radius: 8px;
}

.tip-text {
  margin-top: 4px;
  font-size: 12px;
  line-height: 1.7;
  color: #64748b;
}

@media (max-width: 640px) {
  .topic-form-page {
    padding: 16px 12px 32px;
  }
}
</style>
