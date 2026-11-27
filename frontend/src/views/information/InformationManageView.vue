<template>
  <div class="page">
    <PageHeader
      title="资讯管理"
      description="发布、编辑资讯并管理评论"
    >
      <template #actions>
        <el-button type="primary" :icon="Plus" @click="openCreate">新增资讯</el-button>
      </template>
    </PageHeader>

    <div class="page-card">
      <div class="toolbar">
        <el-input
          v-model="keyword"
          placeholder="搜索资讯标题"
          :prefix-icon="Search"
          clearable
          @keyup.enter="handleSearch"
          @clear="handleSearch"
        />
        <span class="spacer" />
        <span class="text-muted">共 {{ total }} 条</span>
      </div>

      <el-table v-loading="loading" :data="list" stripe empty-text="暂无资讯">
        <el-table-column label="封面" width="72">
          <template #default="{ row }">
            <CourseCover :src="row.infoImage" :name="row.infoTitle" :size="44" />
          </template>
        </el-table-column>
        <el-table-column label="标题" min-width="260">
          <template #default="{ row }">
            <div class="info-title">{{ row.infoTitle }}</div>
            <div class="info-summary ellipsis">{{ summaryOf(row) }}</div>
          </template>
        </el-table-column>
        <el-table-column label="作者" width="110">
          <template #default="{ row }">{{ teacherName(row.teaId) }}</template>
        </el-table-column>
        <el-table-column label="赞/藏/评" width="110" align="center">
          <template #default="{ row }">
            {{ row.infoLike || 0 }} / {{ row.infoCollection || 0 }} / {{ row.infoComment || 0 }}
          </template>
        </el-table-column>
        <el-table-column label="创建时间" width="170">
          <template #default="{ row }">
            <span class="date-text">{{ formatDateTime(row.createTime) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="190" fixed="right">
          <template #default="{ row }">
            <div class="table-actions">
              <el-button link type="primary" @click="openDetail(row)">查看/评论</el-button>
              <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
              <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <AppPagination
        :page-num="pageNum"
        :page-size="pageSize"
        :total="total"
        @update:page-num="handlePageChange"
        @update:page-size="handleSizeChange"
      />
    </div>

    <el-drawer
      v-model="formVisible"
      :title="isEdit ? '编辑资讯' : '新增资讯'"
      size="600px"
      :close-on-click-modal="false"
    >
      <el-form ref="formRef" :model="form" :rules="formRules" label-position="top">
        <el-form-item label="标题" prop="infoTitle">
          <el-input v-model="form.infoTitle" maxlength="100" show-word-limit />
        </el-form-item>
        <el-form-item label="正文（HTML）" prop="infoMain">
          <el-input
            v-model="form.infoMain"
            type="textarea"
            :rows="12"
            placeholder="支持 HTML，例如 <p>正文</p>"
          />
        </el-form-item>
        <el-form-item label="封面图片">
          <ImageUploader v-model="form.infoImage" type="image" auth="teacher" />
        </el-form-item>
        <el-alert type="info" :closable="false" show-icon>
          <template #title>说明</template>
          <div class="tip-text">
            正文按 HTML 存库，学生端 v-html 展示；图片上传后保存 /uploads 地址。
          </div>
        </el-alert>
      </el-form>
      <template #footer>
        <el-button @click="formVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSubmit">保存</el-button>
      </template>
    </el-drawer>

    <el-drawer
      v-model="detailVisible"
      :title="detailInfo ? detailInfo.infoTitle : '资讯详情'"
      size="660px"
    >
      <div v-if="detailInfo" v-loading="detailLoading">
        <div class="detail-meta">
          {{ teacherName(detailInfo.teaId) }} · {{ formatDateTime(detailInfo.createTime) }}
          · 点赞 {{ detailInfo.infoLike || 0 }} · 收藏 {{ detailInfo.infoCollection || 0 }}
        </div>
        <div class="detail-content" v-html="safeHtml(detailInfo.infoMain)"></div>

        <h3 class="comment-heading">评论（{{ comments.length }}）</h3>
        <div class="comment-form">
          <el-input
            v-model="commentText"
            type="textarea"
            :rows="3"
            maxlength="500"
            show-word-limit
            placeholder="以教师身份发表评论"
          />
          <div class="comment-form-foot">
            <span class="text-muted">{{ currentUserName }}</span>
            <el-button type="primary" :loading="commentSubmitting" @click="submitComment">
              发表评论
            </el-button>
          </div>
        </div>

        <div v-if="comments.length" class="comment-list">
          <div v-for="comment in comments" :key="comment.id" class="comment-item">
            <el-avatar :size="32" class="avatar">
              {{ (comment.userName || '用').slice(0, 1) }}
            </el-avatar>
            <div class="comment-main">
              <div class="comment-top">
                <strong>{{ comment.userName || '匿名用户' }}</strong>
                <span>{{ formatDateTime(comment.createTime) }}</span>
              </div>
              <p>{{ comment.content }}</p>
              <el-button link size="small" type="danger" @click="removeComment(comment)">
                删除评论
              </el-button>
            </div>
          </div>
        </div>
        <el-empty v-else description="暂无评论" :image-size="70" />
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'
import PageHeader from '@/components/PageHeader.vue'
import CourseCover from '@/components/CourseCover.vue'
import AppPagination from '@/components/AppPagination.vue'
import ImageUploader from '@/components/ImageUploader.vue'
import {
  createInfoComment,
  createInformation,
  deleteInfoComment,
  deleteInformation,
  getInformation,
  listInfoComments,
  listInformation,
  updateInformation
} from '@/api/teacherInformation'
import { listTeachers } from '@/api/teacher'
import { useTeacherStore } from '@/stores/teacher'
import { getUser } from '@/utils/auth'
import { formatDateTime, stripHtml } from '@/utils/format'

const teacherStore = useTeacherStore()

const loading = ref(false)
const list = ref([])
const total = ref(0)
const teachers = ref({})
const keyword = ref('')
const pageNum = ref(1)
const pageSize = ref(10)

const formVisible = ref(false)
const saving = ref(false)
const formRef = ref()
const form = reactive({
  id: null,
  infoTitle: '',
  infoMain: '',
  infoImage: '',
  infoLike: 0,
  infoCollection: 0,
  infoComment: 0
})
const isEdit = computed(() => Boolean(form.id))
const formRules = {
  infoTitle: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  infoMain: [{ required: true, message: '请输入正文', trigger: 'blur' }]
}

const detailVisible = ref(false)
const detailLoading = ref(false)
const detailInfo = ref(null)
const comments = ref([])
const commentText = ref('')
const commentSubmitting = ref(false)

const currentUser = getUser()
const currentUserName = computed(
  () =>
    (currentUser && currentUser.username) ||
    (teacherStore.state.profile && teacherStore.state.profile.teaName) ||
    '教师'
)


function teacherName(teaId) {
  return teachers.value[Number(teaId)] || `教师#${teaId}`
}

function summaryOf(row) {
  return stripHtml(row.infoMain).slice(0, 80) || '暂无正文'
}

function safeHtml(html) {
  return String(html || '')
    .replace(/<script[\s\S]*?<\/script>/gi, '')
    .replace(/\son\w+="[^"]*"/gi, '')
    .replace(/\son\w+='[^']*'/gi, '')
    .replace(
      /<img[^>]+src="\/uploads\/[^"]*"[^>]*>/gi,
      '<span class="img-placeholder">[图片]</span>'
    )
}

async function loadData() {
  loading.value = true
  try {
    const [page, teacherList] = await Promise.all([
      listInformation({
        pageNum: pageNum.value,
        pageSize: pageSize.value,
        keyword: keyword.value.trim() || undefined
      }),
      listTeachers().catch(() => [])
    ])
    list.value = (page && page.list) || []
    total.value = (page && page.total) || 0
    teachers.value = Object.fromEntries(
      (teacherList || []).map((item) => [Number(item.id), item.teaName])
    )
  } catch (e) {
    list.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
  loadData()
}

function handlePageChange(page) {
  pageNum.value = page
  loadData()
}

function handleSizeChange(size) {
  pageSize.value = size
  pageNum.value = 1
  loadData()
}

function openCreate() {
  form.id = null
  form.infoTitle = ''
  form.infoMain = ''
  form.infoImage = ''
  form.infoLike = 0
  form.infoCollection = 0
  form.infoComment = 0
  formVisible.value = true
  if (formRef.value) formRef.value.clearValidate()
}

function openEdit(row) {
  form.id = row.id
  form.infoTitle = row.infoTitle || ''
  form.infoMain = row.infoMain || ''
  form.infoImage = row.infoImage || ''
  form.infoLike = Number(row.infoLike) || 0
  form.infoCollection = Number(row.infoCollection) || 0
  form.infoComment = Number(row.infoComment) || 0
  formVisible.value = true
  if (formRef.value) formRef.value.clearValidate()
}

async function handleSubmit() {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch (e) {
    return
  }

  const teacherId =
    (teacherStore.state.profile && teacherStore.state.profile.id) ||
    (currentUser && currentUser.id)

  saving.value = true
  try {
    const payload = {
      teaId: teacherId,
      infoTitle: form.infoTitle.trim(),
      infoMain: form.infoMain,
      infoImage: form.infoImage,
      infoLike: form.infoLike,
      infoCollection: form.infoCollection,
      infoComment: form.infoComment
    }
    if (isEdit.value) {
      await updateInformation(form.id, payload)
      ElMessage.success('资讯已更新')
    } else {
      await createInformation(payload)
      ElMessage.success('资讯已创建')
    }
    formVisible.value = false
    await loadData()
  } catch (e) {
    // 拦截器已提示
  } finally {
    saving.value = false
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(`确定删除资讯「${row.infoTitle}」吗？`, '删除资讯', {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消'
    })
  } catch (e) {
    return
  }

  try {
    await deleteInformation(row.id)
  } catch (e) {
    return
  }
  ElMessage.success('资讯已删除')
  await loadData()
}

async function openDetail(row) {
  detailVisible.value = true
  detailLoading.value = true
  detailInfo.value = row
  try {
    const [fresh, commentList] = await Promise.all([
      getInformation(row.id).catch(() => row),
      listInfoComments(row.id).catch(() => [])
    ])
    detailInfo.value = fresh || row
    comments.value = commentList || []
  } finally {
    detailLoading.value = false
  }
}

async function submitComment() {
  if (!detailInfo.value || !currentUser) return
  if (!commentText.value.trim()) {
    ElMessage.warning('请输入评论内容')
    return
  }

  commentSubmitting.value = true
  try {
    await createInfoComment(detailInfo.value.id, {
      userId: currentUser.id,
      content: commentText.value.trim(),
      atId: 0,
      parentCommentsId: 0
    })
    commentText.value = ''
    ElMessage.success('评论成功')
    comments.value = await listInfoComments(detailInfo.value.id)
    const fresh = await getInformation(detailInfo.value.id).catch(() => null)
    if (fresh) detailInfo.value = fresh
    await loadData()
  } catch (e) {
    // 拦截器已提示
  } finally {
    commentSubmitting.value = false
  }
}

async function removeComment(comment) {
  try {
    await ElMessageBox.confirm('确定删除这条评论吗？', '删除评论', {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消'
    })
  } catch (e) {
    return
  }

  try {
    await deleteInfoComment(comment.id)
  } catch (e) {
    return
  }
  ElMessage.success('评论已删除')
  comments.value = await listInfoComments(detailInfo.value.id)
  const fresh = await getInformation(detailInfo.value.id).catch(() => null)
  if (fresh) detailInfo.value = fresh
  await loadData()
}

onMounted(loadData)
</script>

<style scoped>
.info-title {
  font-size: 13px;
  font-weight: 500;
  color: #1f2d3d;
  line-height: 1.4;
}

.info-summary {
  font-size: 12px;
  color: #94a3b8;
  max-width: 420px;
  line-height: 1.5;
}

.tip-text {
  margin-top: 4px;
  font-size: 12px;
  line-height: 1.7;
  color: #64748b;
}

.detail-meta {
  font-size: 12px;
  color: #94a3b8;
  margin-bottom: 12px;
}

.detail-content {
  font-size: 13px;
  line-height: 1.8;
  color: #334155;
  word-break: break-word;
}

.detail-content :deep(img) {
  max-width: 100%;
  height: auto;
}

.comment-heading {
  margin: 22px 0 12px;
  font-size: 15px;
  color: #1f2d3d;
  font-weight: 600;
}

.comment-form {
  display: flex;
  flex-direction: column;
  gap: 10px;
  padding: 12px;
  border-radius: 10px;
  background: #f8fafc;
  border: 1px solid #eef2f7;
}

.comment-form-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.comment-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
  margin-top: 16px;
}

.comment-item {
  display: flex;
  gap: 10px;
}

.avatar {
  background: linear-gradient(135deg, #2563eb, #38bdf8);
  color: #fff;
  font-size: 12px;
  flex: 0 0 auto;
}

.comment-main {
  flex: 1;
  min-width: 0;
}

.comment-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
}

.comment-top strong {
  font-size: 13px;
  color: #1f2d3d;
}

.comment-top span {
  font-size: 11px;
  color: #cbd5e1;
}

.comment-main p {
  margin: 4px 0;
  font-size: 13px;
  line-height: 1.6;
  color: #475569;
  word-break: break-word;
}
</style>
