<template>
  <div class="page">
    <PageHeader
      title="话题问答"
      description="查看学生提问、教师答复、采纳与评论管理"
    >
      <template #actions>
        <el-button :icon="Refresh" :loading="loading" @click="loadFirst">刷新</el-button>
      </template>
    </PageHeader>

    <div class="page-card">
      <div class="toolbar">
        <el-select v-model="activeType" placeholder="按类型筛选" clearable style="width: 180px">
          <el-option v-for="type in types" :key="type" :label="type" :value="type" />
        </el-select>
        <el-button
          type="success"
          plain
          :disabled="!selectedRows.length"
          @click="handleBatchAdopt"
        >
          批量采纳（{{ selectedRows.length }}）
        </el-button>
        <span class="spacer" />
        <span class="text-muted">已加载 {{ filtered.length }} 条 / 共 {{ questions.length }} 条</span>
      </div>

      <el-table
        ref="tableRef"
        v-loading="loading"
        :data="filtered"
        row-key="id"
        stripe
        empty-text="暂无话题"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="48" />
        <el-table-column label="问题内容" min-width="300">
          <template #default="{ row }">
            <div class="q-content ellipsis-2">{{ row.content }}</div>
          </template>
        </el-table-column>
        <el-table-column prop="questionType" label="类型" width="100">
          <template #default="{ row }">
            <el-tag size="small" effect="plain" round>{{ row.questionType || '未分类' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="学生" width="100">
          <template #default="{ row }">{{ studentName(row.stuId) }}</template>
        </el-table-column>
        <el-table-column label="班级" width="110">
          <template #default="{ row }">{{ classNameOf(row.classId) }}</template>
        </el-table-column>
        <el-table-column label="采纳" width="90" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.hasAdopt === 1" type="success" size="small" effect="plain">
              已采纳
            </el-tag>
            <el-tag v-else-if="row.hasAdopt === 2" type="info" size="small" effect="plain">
              不采纳
            </el-tag>
            <el-tag v-else type="warning" size="small" effect="plain">待处理</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="赞/藏" width="90" align="center">
          <template #default="{ row }">
            {{ row.likeNum || 0 }} / {{ row.collectionNum || 0 }}
          </template>
        </el-table-column>
        <el-table-column label="创建时间" width="160">
          <template #default="{ row }">
            <span class="date-text">{{ formatDateTime(row.createTime) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <div class="table-actions">
              <el-button link type="primary" @click="openDetail(row)">详情</el-button>
              <el-button
                v-if="row.hasAdopt !== 0"
                link
                type="warning"
                @click="handleCancelAdopt(row)"
              >
                取消采纳
              </el-button>
              <el-button v-else link type="success" @click="handleAdopt(row)">采纳</el-button>
              <el-button link type="info" @click="handleReject(row)">不采纳</el-button>
              <el-button link type="danger" @click="handleDeleteQuestion(row)">删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <div v-if="hasMore" class="load-more">
        <el-button :loading="loadingMore" @click="loadMore">加载更多</el-button>
      </div>
      <div v-else-if="questions.length" class="no-more">没有更多了</div>
    </div>

    <el-drawer v-model="detailVisible" title="话题详情" size="720px">
      <div v-if="detail" v-loading="detailLoading" class="detail-body">
        <div class="detail-head">
          <el-tag size="small" effect="plain" round>{{ detail.questionType || '未分类' }}</el-tag>
          <el-tag v-if="detail.hasAdopt === 1" type="success" size="small" effect="plain">
            已采纳
          </el-tag>
          <el-tag v-else-if="detail.hasAdopt === 2" type="info" size="small" effect="plain">
            不采纳
          </el-tag>
          <span class="detail-student">{{ studentName(detail.stuId) }}</span>
          <span class="detail-time">{{ formatDateTime(detail.createTime) }}</span>
        </div>
        <p class="detail-content">{{ detail.content }}</p>
        <div v-if="images.length" class="detail-images">
          <div v-for="(image, index) in images" :key="index" class="detail-image">
            <img v-if="showImage(image)" :src="image" alt="" />
            <span v-else>图片</span>
          </div>
        </div>
        <div class="detail-meta-row">
          <span>班级：{{ classNameOf(detail.classId) }}</span>
          <span>点赞 {{ detail.likeNum || 0 }}</span>
          <span>收藏 {{ detail.collectionNum || 0 }}</span>
        </div>
        <div class="detail-actions">
          <el-button
            v-if="detail.hasAdopt !== 0"
            type="warning"
            plain
            @click="handleCancelAdopt(detail)"
          >
            取消采纳
          </el-button>
          <el-button v-else type="success" @click="handleAdopt(detail)">采纳</el-button>
          <el-button type="info" plain @click="handleReject(detail)">不采纳</el-button>
          <el-button type="danger" plain @click="handleDeleteQuestion(detail)">删除问题</el-button>
        </div>

        <h3 class="comment-heading">评论（{{ topComments.length }}）</h3>
        <div class="comment-form">
          <el-input
            v-model="commentText"
            type="textarea"
            :rows="3"
            maxlength="500"
            show-word-limit
            placeholder="以教师身份答复/评论"
          />
          <div class="comment-form-foot">
            <span class="text-muted">{{ currentUserName }}</span>
            <el-button type="primary" :loading="submitting" @click="submitComment">
              发表答复
            </el-button>
          </div>
        </div>

        <div v-if="topComments.length" class="comment-list">
          <div v-for="comment in topComments" :key="comment.id" class="comment-item">
            <el-avatar :size="32" class="avatar">
              {{ (comment.userName || '用').slice(0, 1) }}
            </el-avatar>
            <div class="comment-main">
              <div class="comment-top">
                <strong>{{ comment.userName || '匿名用户' }}</strong>
                <el-tag v-if="comment.hasAdopt === 1" type="success" size="small" effect="plain">
                  采纳
                </el-tag>
                <span>{{ formatDateTime(comment.createTime) }}</span>
              </div>
              <p>{{ comment.content }}</p>
              <div class="comment-actions">
                <el-button link size="small" @click="startReply(comment)">回复</el-button>
                <el-button link size="small" type="danger" @click="removeComment(comment)">
                  删除
                </el-button>
              </div>

              <div v-if="replyTarget && replyTarget.id === comment.id" class="reply-form">
                <el-input
                  v-model="replyText"
                  type="textarea"
                  :rows="2"
                  maxlength="500"
                  :placeholder="`回复 ${comment.userName || '该用户'}`"
                />
                <div class="reply-form-foot">
                  <el-button size="small" @click="cancelReply">取消</el-button>
                  <el-button size="small" type="primary" :loading="replying" @click="submitReply(comment)">
                    发送
                  </el-button>
                </div>
              </div>

              <div v-if="replies[comment.id] && replies[comment.id].length" class="replies">
                <div v-for="reply in replies[comment.id]" :key="reply.id" class="reply-item">
                  <div class="reply-top">
                    <strong>{{ reply.userName || '匿名用户' }}</strong>
                    <span v-if="reply.atId" class="at">@{{ userNameById(reply.atId) }}</span>
                    <span>{{ formatDateTime(reply.createTime) }}</span>
                    <el-button link size="small" type="danger" @click="removeComment(reply)">
                      删除
                    </el-button>
                  </div>
                  <p>{{ reply.content }}</p>
                </div>
              </div>
            </div>
          </div>
        </div>
        <el-empty v-else description="暂无评论" :image-size="70" />
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'
import PageHeader from '@/components/PageHeader.vue'
import {
  adoptQuestion,
  batchAdoptQuestions,
  cancelAdoptQuestion,
  createTopicComment,
  deleteTopicComment,
  deleteTopicQuestion,
  getTopicImages,
  getTopicQuestion,
  getTopicReplies,
  getTopicTypes,
  listTopicComments,
  listTopicQuestions,
  rejectQuestion
} from '@/api/teacherTopic'
import { getAllActiveStudents } from '@/api/student'
import { getAllClasses } from '@/api/class'
import { useTeacherStore } from '@/stores/teacher'
import { getUser } from '@/utils/auth'
import { formatDateTime } from '@/utils/format'

const teacherStore = useTeacherStore()

const loading = ref(false)
const loadingMore = ref(false)
const questions = ref([])
const types = ref([])
const students = ref({})
const classes = ref({})
const activeType = ref('')
const pageNum = ref(1)
const pageSize = 10
const hasMore = ref(false)
const selectedRows = ref([])
const tableRef = ref()

const detailVisible = ref(false)
const detailLoading = ref(false)
const detail = ref(null)
const images = ref([])
const comments = ref([])
const replies = ref({})
const userNames = ref({})
const commentText = ref('')
const submitting = ref(false)
const replyTarget = ref(null)
const replyText = ref('')
const replying = ref(false)

const currentUser = getUser()
const currentUserName = computed(
  () =>
    (currentUser && currentUser.username) ||
    (teacherStore.state.profile && teacherStore.state.profile.teaName) ||
    '教师'
)

const filtered = computed(() => {
  if (!activeType.value) return questions.value
  return questions.value.filter((item) => item.questionType === activeType.value)
})

const topComments = computed(() => comments.value.filter((item) => !item.parentCommentsId))

function studentName(stuId) {
  return students.value[Number(stuId)] || `学生#${stuId}`
}

function classNameOf(classId) {
  if (!classId) return '未指定'
  return classes.value[Number(classId)] || `#${classId}`
}

function userNameById(userId) {
  return userNames.value[Number(userId)] || `用户#${userId}`
}

function showImage(image) {
  return !!image && /^(https?:|blob:|data:|\/uploads\/)/.test(image)
}

function handleSelectionChange(rows) {
  selectedRows.value = rows
}

async function loadMaps() {
  const [studentList, classList, typeList] = await Promise.all([
    getAllActiveStudents().catch(() => []),
    getAllClasses().catch(() => []),
    getTopicTypes().catch(() => [])
  ])
  students.value = Object.fromEntries(
    (studentList || []).map((item) => [Number(item.id), item.stuName])
  )
  classes.value = Object.fromEntries(
    (classList || []).map((item) => [Number(item.id), item.className])
  )
  types.value = typeList || []
}

async function loadFirst() {
  loading.value = true
  try {
    await loadMaps()
    const list = await listTopicQuestions({ pageNum: 1, pageSize })
    pageNum.value = 1
    questions.value = list || []
    hasMore.value = (list || []).length === pageSize
  } catch (e) {
    questions.value = []
  } finally {
    loading.value = false
  }
}

async function loadMore() {
  if (!hasMore.value || loadingMore.value) return
  loadingMore.value = true
  try {
    const next = pageNum.value + 1
    const list = await listTopicQuestions({ pageNum: next, pageSize })
    pageNum.value = next
    questions.value = [...questions.value, ...(list || [])]
    hasMore.value = (list || []).length === pageSize
  } catch (e) {
    // 拦截器已提示
  } finally {
    loadingMore.value = false
  }
}

async function refreshQuestionList() {
  await loadFirst()
  if (detail.value) {
    try {
      detail.value = await getTopicQuestion(detail.value.id)
    } catch (e) {
      // ignore
    }
  }
}

async function handleAdopt(row) {
  try {
    await adoptQuestion(row.id)
    ElMessage.success('已采纳')
    await refreshQuestionList()
  } catch (e) {
    // 拦截器已提示
  }
}

async function handleCancelAdopt(row) {
  try {
    await cancelAdoptQuestion(row.id)
    ElMessage.success('已取消采纳')
    await refreshQuestionList()
  } catch (e) {
    // 拦截器已提示
  }
}

async function handleReject(row) {
  try {
    await rejectQuestion(row.id)
    ElMessage.success('已标记为不采纳')
    await refreshQuestionList()
  } catch (e) {
    // 拦截器已提示
  }
}

async function handleBatchAdopt() {
  if (!selectedRows.value.length) return
  try {
    await batchAdoptQuestions(selectedRows.value.map((item) => item.id))
    ElMessage.success(`已批量采纳 ${selectedRows.value.length} 个问题`)
    if (tableRef.value) tableRef.value.clearSelection()
    await refreshQuestionList()
  } catch (e) {
    // 拦截器已提示
  }
}

async function handleDeleteQuestion(row) {
  try {
    await ElMessageBox.confirm('确定删除这个问题吗？', '删除问题', {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消'
    })
  } catch (e) {
    return
  }

  try {
    await deleteTopicQuestion(row.id)
  } catch (e) {
    return
  }
  ElMessage.success('问题已删除')
  if (detail.value && detail.value.id === row.id) detailVisible.value = false
  await refreshQuestionList()
}

function buildUserNames() {
  const map = {}
  comments.value.forEach((item) => {
    if (item.userId && item.userName) map[Number(item.userId)] = item.userName
  })
  Object.values(replies.value).forEach((list) => {
    ;(list || []).forEach((item) => {
      if (item.userId && item.userName) map[Number(item.userId)] = item.userName
    })
  })
  userNames.value = map
}

async function loadComments() {
  if (!detail.value) return
  const list = await listTopicComments(detail.value.id)
  comments.value = list || []
  const tops = comments.value.filter((item) => !item.parentCommentsId)
  const replyMap = {}
  await Promise.all(
    tops.map(async (item) => {
      try {
        replyMap[item.id] = (await getTopicReplies(item.id)) || []
      } catch (e) {
        replyMap[item.id] = []
      }
    })
  )
  replies.value = replyMap
  buildUserNames()
}

async function openDetail(row) {
  detailVisible.value = true
  detailLoading.value = true
  detail.value = row
  images.value = []
  comments.value = []
  replies.value = {}
  try {
    const [fresh, imageList] = await Promise.all([
      getTopicQuestion(row.id).catch(() => row),
      getTopicImages(row.id).catch(() => [])
    ])
    detail.value = fresh || row
    images.value = imageList || []
    await loadComments()
  } finally {
    detailLoading.value = false
  }
}

async function submitComment() {
  if (!detail.value || !currentUser) return
  if (!commentText.value.trim()) {
    ElMessage.warning('请输入答复内容')
    return
  }

  submitting.value = true
  try {
    await createTopicComment(detail.value.id, {
      userId: currentUser.id,
      content: commentText.value.trim(),
      parentCommentsId: 0,
      atId: 0
    })
    commentText.value = ''
    ElMessage.success('答复成功')
    await loadComments()
    detail.value = await getTopicQuestion(detail.value.id).catch(() => detail.value)
  } catch (e) {
    // 拦截器已提示
  } finally {
    submitting.value = false
  }
}

function startReply(comment) {
  replyTarget.value = comment
  replyText.value = ''
}

function cancelReply() {
  replyTarget.value = null
  replyText.value = ''
}

async function submitReply(comment) {
  if (!detail.value || !currentUser) return
  if (!replyText.value.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }

  replying.value = true
  try {
    await createTopicComment(detail.value.id, {
      userId: currentUser.id,
      content: replyText.value.trim(),
      parentCommentsId: comment.id,
      atId: comment.userId || 0
    })
    replyText.value = ''
    replyTarget.value = null
    ElMessage.success('回复成功')
    await loadComments()
  } catch (e) {
    // 拦截器已提示
  } finally {
    replying.value = false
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
    await deleteTopicComment(comment.id)
  } catch (e) {
    return
  }
  ElMessage.success('评论已删除')
  await loadComments()
}

onMounted(loadFirst)
</script>

<style scoped>
.q-content {
  font-size: 13px;
  line-height: 1.5;
  color: #1f2d3d;
  max-width: 420px;
}

.load-more {
  display: flex;
  justify-content: center;
  padding-top: 16px;
}

.no-more {
  padding-top: 16px;
  text-align: center;
  font-size: 12px;
  color: #cbd5e1;
}

.detail-head {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.detail-student {
  font-size: 12px;
  color: #64748b;
}

.detail-time {
  margin-left: auto;
  font-size: 11px;
  color: #cbd5e1;
}

.detail-content {
  margin: 14px 0;
  font-size: 14px;
  line-height: 1.8;
  color: #1f2d3d;
  word-break: break-word;
}

.detail-images {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  margin-bottom: 14px;
}

.detail-image {
  width: 110px;
  height: 80px;
  border-radius: 8px;
  overflow: hidden;
  background: linear-gradient(135deg, #1e3a8a, #3b82f6);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #e2e8f0;
  font-size: 12px;
}

.detail-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.detail-meta-row {
  display: flex;
  align-items: center;
  gap: 14px;
  flex-wrap: wrap;
  font-size: 12px;
  color: #94a3b8;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--border-soft);
}

.detail-actions {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
  margin: 14px 0;
}

.comment-heading {
  margin: 18px 0 12px;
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

.comment-form-foot,
.reply-form-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.comment-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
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
  gap: 8px;
  flex-wrap: wrap;
}

.comment-top strong {
  font-size: 13px;
  color: #1f2d3d;
}

.comment-top span {
  margin-left: auto;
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

.comment-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.reply-form {
  margin-top: 8px;
  padding: 10px;
  border-radius: 8px;
  background: #f8fafc;
  border: 1px solid #eef2f7;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.replies {
  margin-top: 10px;
  padding-left: 10px;
  border-left: 2px solid #eef2f7;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.reply-top {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
  font-size: 12px;
  color: #64748b;
}

.reply-top strong {
  color: #1f2d3d;
}

.reply-top .at {
  color: #2563eb;
}
</style>
