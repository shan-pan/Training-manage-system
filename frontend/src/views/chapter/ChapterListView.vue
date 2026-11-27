<template>
  <div class="page">
    <PageHeader
      title="章节管理"
      :description="course ? course.couName : '正在加载课程信息…'"
      :back="true"
      @back="router.push('/course')"
    >
      <template #actions>
        <el-button type="primary" :icon="Plus" @click="openCreate">新增章节</el-button>
      </template>
    </PageHeader>

    <div v-if="course" class="page-card summary">
      <CourseCover :src="course.couPic" :name="course.couName" :size="58" />
      <div class="summary-main">
        <div class="summary-title">{{ course.couName }}</div>
        <div class="summary-meta">
          <span>价格：{{ formatPrice(course.couPrice) }}</span>
          <span>章节数：{{ chapters.length }}</span>
        </div>
        <div class="summary-intro">{{ course.couIntroduction || '暂无简介' }}</div>
      </div>
    </div>

    <div class="page-card">
      <div class="section-title">
        章节列表
        <span class="sub">按 chaIndex 升序 · 标题上限 20 字</span>
      </div>

      <el-table
        v-loading="loading"
        :data="chapters"
        stripe
        empty-text="该课程暂无章节，点击右上角新增"
        style="width: 100%"
      >
        <el-table-column prop="chaIndex" label="序号" width="80" align="center" />

        <el-table-column prop="chaTitle" label="章节标题" min-width="220" />

        <el-table-column label="视频" min-width="300">
          <template #default="{ row }">
            <el-link
              v-if="isPlayable(row.chaUrl)"
              :href="row.chaUrl"
              target="_blank"
              type="primary"
              class="video-link"
            >
              {{ row.chaUrl }}
            </el-link>
            <span v-else-if="row.chaUrl" class="mono text-muted">{{ row.chaUrl }}</span>
            <span v-else class="text-muted">未上传</span>
          </template>
        </el-table-column>

        <el-table-column label="创建时间" width="170">
          <template #default="{ row }">
            <span class="date-text">{{ formatDateTime(row.createTime) }}</span>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <div class="table-actions">
              <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
              <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑章节' : '新增章节'"
      width="520px"
      :close-on-click-modal="false"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="章节序号" prop="chaIndex">
          <el-input-number v-model="form.chaIndex" :min="1" :step="1" />
        </el-form-item>

        <el-form-item label="章节标题" prop="chaTitle">
          <el-input
            v-model="form.chaTitle"
            maxlength="20"
            show-word-limit
            placeholder="例如：认识Spring框架"
          />
        </el-form-item>

        <el-form-item label="章节视频" prop="chaUrl">
          <ImageUploader v-model="form.chaUrl" type="video" auth="teacher" />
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
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import PageHeader from '@/components/PageHeader.vue'
import CourseCover from '@/components/CourseCover.vue'
import ImageUploader from '@/components/ImageUploader.vue'
import {
  deleteChapter,
  getChapterCourse,
  listChapters,
  saveChapter,
  updateChapter
} from '@/api/chapter'
import { formatDateTime, formatPrice } from '@/utils/format'

const route = useRoute()
const router = useRouter()
const courseId = computed(() => route.params.id)

const loading = ref(false)
const saving = ref(false)
const course = ref(null)
const chapters = ref([])

const dialogVisible = ref(false)
const formRef = ref()

const form = reactive({
  id: null,
  couId: null,
  chaIndex: 1,
  chaTitle: '',
  chaUrl: ''
})

const isEdit = computed(() => Boolean(form.id))

const rules = {
  chaIndex: [{ required: true, message: '请输入章节序号', trigger: 'blur' }],
  chaTitle: [
    { required: true, message: '请输入章节标题', trigger: 'blur' },
    { max: 20, message: '章节标题不能超过 20 个字', trigger: 'blur' }
  ]
}

function isPlayable(url) {
  if (!url) return false
  return (
    url.startsWith('http://') || url.startsWith('https://') || url.startsWith('blob:') || url.startsWith('data:') || url.startsWith('/uploads/')
  )
}

async function loadData() {
  loading.value = true
  try {
    const [courseData, chapterData] = await Promise.all([
      getChapterCourse(courseId.value),
      listChapters(courseId.value)
    ])
    course.value = courseData
    chapters.value = chapterData
  } finally {
    loading.value = false
  }
}

function nextIndex() {
  return chapters.value.reduce((max, item) => Math.max(max, Number(item.chaIndex) || 0), 0) + 1
}

function resetForm() {
  form.id = null
  form.couId = Number(courseId.value)
  form.chaIndex = nextIndex()
  form.chaTitle = ''
  form.chaUrl = ''
}

function openCreate() {
  resetForm()
  dialogVisible.value = true
  if (formRef.value) formRef.value.clearValidate()
}

function openEdit(row) {
  form.id = row.id
  form.couId = row.couId
  form.chaIndex = row.chaIndex
  form.chaTitle = row.chaTitle
  form.chaUrl = row.chaUrl || ''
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
      couId: Number(form.couId),
      chaIndex: Number(form.chaIndex),
      chaTitle: form.chaTitle.trim(),
      chaUrl: form.chaUrl
    }

    if (isEdit.value) {
      await updateChapter(payload)
      ElMessage.success('章节已更新')
    } else {
      await saveChapter(payload)
      ElMessage.success('章节已新增')
    }

    dialogVisible.value = false
    await loadData()
  } catch (e) {
    // request 拦截器已提示
  } finally {
    saving.value = false
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(`确定删除章节「${row.chaTitle}」吗？`, '删除章节', {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消'
    })
  } catch (e) {
    return
  }

  try {
    await deleteChapter(row.id)
  } catch (e) {
    return
  }

  ElMessage.success('章节已删除')
  await loadData()
}

onMounted(loadData)
</script>

<style scoped>
.summary {
  display: flex;
  align-items: flex-start;
  gap: 16px;
  margin-bottom: 16px;
}

.summary-main {
  min-width: 0;
  flex: 1;
}

.summary-title {
  font-size: 16px;
  font-weight: 600;
  color: #1f2d3d;
  line-height: 1.4;
}

.summary-meta {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 14px;
  margin-top: 8px;
  font-size: 12px;
  color: #64748b;
}

.summary-intro {
  margin-top: 8px;
  font-size: 12px;
  color: #94a3b8;
  line-height: 1.6;
}

.video-link {
  font-size: 12px;
  word-break: break-all;
}

.form-tip {
  margin-top: 6px;
  font-size: 12px;
  line-height: 1.6;
  color: #94a3b8;
}
</style>
