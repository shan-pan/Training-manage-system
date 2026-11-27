<template>
  <div class="topic-detail">
    <el-page-header class="page-header" @back="router.push('/student/topic')">
      <template #content><span class="header-title">话题详情</span></template>
    </el-page-header>

    <div v-if="question" class="page-card question-card">
      <div class="q-head">
        <el-tag size="small" effect="plain" round>
          {{ question.questionType || '未分类' }}
        </el-tag>
        <el-tag
          v-if="question.hasAdopt === 1"
          type="success"
          size="small"
          effect="plain"
          round
        >
          已采纳
        </el-tag>
        <el-tag
          v-else-if="question.hasAdopt === 2"
          type="info"
          size="small"
          effect="plain"
          round
        >
          不采纳
        </el-tag>
        <span class="student">{{ studentName(question.stuId) }}</span>
        <span class="time">{{ formatDateTime(question.createTime) }}</span>
        <div v-if="isOwnQuestion" class="q-actions">
          <el-button
            link
            type="primary"
            @click="router.push(`/student/topic/${question.id}/edit`)"
          >
            编辑
          </el-button>
          <el-button link type="danger" @click="handleDeleteQuestion">删除</el-button>
        </div>
      </div>

      <p class="q-content">{{ question.content }}</p>

      <div v-if="images.length" class="q-images">
        <div v-for="(image, index) in images" :key="index" class="q-image">
          <img v-if="showImage(image)" :src="image" alt="" />
          <span v-else>图片</span>
        </div>
      </div>

      <div class="q-foot">
        <el-button @click="handleLike">
          <el-icon><Star /></el-icon>点赞 {{ question.likeNum || 0 }}
        </el-button>
        <el-button @click="handleCollect">
          <el-icon><Collection /></el-icon>收藏 {{ question.collectionNum || 0 }}
        </el-button>
        <span class="class-tag">
          班级：{{ classNameOf(question.classId) }}
        </span>
      </div>
    </div>

    <div v-else-if="!loading" class="page-card">
      <el-empty description="问题不存在或已删除" :image-size="80" />
    </div>

    <div class="page-card comments-card">
      <h3>评论（{{ topComments.length }}）</h3>

      <div class="comment-form">
        <el-input
          v-model="commentText"
          type="textarea"
          :rows="3"
          maxlength="500"
          show-word-limit
          placeholder="参与讨论，分享你的看法"
        />
        <div class="comment-form-foot">
          <span class="text-muted">
            以 {{ profile ? profile.stuName : '学员' }} 的身份评论
          </span>
          <el-button type="primary" :loading="submitting" @click="submitComment">
            发表评论
          </el-button>
        </div>
      </div>

      <div v-if="topComments.length" class="comment-list">
        <div v-for="comment in topComments" :key="comment.id" class="comment-item">
          <el-avatar :size="34" class="avatar">
            {{ (comment.userName || '学').slice(0, 1) }}
          </el-avatar>
          <div class="comment-main">
            <div class="comment-top">
              <strong>{{ comment.userName || '匿名用户' }}</strong>
              <el-tag
                v-if="comment.hasAdopt === 1"
                type="success"
                size="small"
                effect="plain"
              >
                采纳
              </el-tag>
              <span class="time">{{ formatDateTime(comment.createTime) }}</span>
            </div>
            <p class="comment-content">{{ comment.content }}</p>
            <div class="comment-actions">
              <el-button link size="small" @click="startReply(comment)">回复</el-button>
              <el-button link size="small" type="primary" @click="toggleCommentLike(comment)">
                {{ comment.liked ? '取消点赞' : '点赞' }} {{ comment.likeNum || 0 }}
              </el-button>
              <el-button
                v-if="isOwnComment(comment)"
                link
                size="small"
                type="danger"
                @click="removeComment(comment)"
              >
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
                <el-button
                  size="small"
                  type="primary"
                  :loading="replying"
                  @click="submitReply(comment)"
                >
                  发送
                </el-button>
              </div>
            </div>

            <div v-if="replies[comment.id] && replies[comment.id].length" class="replies">
              <div
                v-for="reply in replies[comment.id]"
                :key="reply.id"
                class="reply-item"
              >
                <div class="reply-top">
                  <strong>{{ reply.userName || '匿名用户' }}</strong>
                  <span v-if="reply.atId" class="at">
                    @{{ userNameById(reply.atId) }}
                  </span>
                  <span class="time">{{ formatDateTime(reply.createTime) }}</span>
                </div>
                <p class="reply-content">{{ reply.content }}</p>
                <el-button
                  v-if="isOwnComment(reply)"
                  link
                  size="small"
                  type="danger"
                  @click="removeComment(reply)"
                >
                  删除
                </el-button>
              </div>
            </div>
          </div>
        </div>
      </div>
      <el-empty v-else description="暂无评论，来抢沙发" :image-size="70" />
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  checkTopicCommentLike,
  collectTopicQuestion,
  createTopicComment,
  deleteTopicComment,
  deleteTopicQuestion,
  getTopicImages,
  getTopicQuestion,
  getTopicReplies,
  likeTopicComment,
  likeTopicQuestion,
  listTopicComments,
  unlikeTopicComment
} from '@/api/studentTopic'
import { getAllActiveStudents } from '@/api/studentLookup'
import { getStudentClasses } from '@/api/studentProfile'
import { useStudentStore } from '@/stores/student'
import { formatDateTime } from '@/utils/format'

const route = useRoute()
const router = useRouter()
const store = useStudentStore()

const topicId = computed(() => Number(route.params.id))
const profile = computed(() => store.state.profile)

const loading = ref(false)
const question = ref(null)
const images = ref([])
const comments = ref([])
const replies = ref({})
const students = ref({})
const classNames = ref({})
const userNames = ref({})
const commentText = ref('')
const submitting = ref(false)
const replyTarget = ref(null)
const replyText = ref('')
const replying = ref(false)

const topComments = computed(() =>
  comments.value.filter((item) => !item.parentCommentsId)
)

const isOwnQuestion = computed(() =>
  Boolean(
    question.value &&
      profile.value &&
      Number(question.value.stuId) === Number(profile.value.id)
  )
)

function studentName(stuId) {
  return students.value[Number(stuId)] || `学员#${stuId}`
}

function classNameOf(classId) {
  if (!classId) return '未指定'
  return classNames.value[Number(classId)] || `#${classId}`
}

function userNameById(userId) {
  return userNames.value[Number(userId)] || `用户#${userId}`
}

function isOwnComment(comment) {
  return Boolean(
    profile.value && Number(comment.userId) === Number(profile.value.userId)
  )
}

function showImage(image) {
  return !!image && /^(https?:|blob:|data:|\/uploads\/)/.test(image)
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
  const list = await listTopicComments(topicId.value)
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
  if (profile.value) {
    await Promise.all(
      comments.value.map(async (item) => {
        try {
          item.liked = await checkTopicCommentLike(item.id, profile.value.id)
        } catch (e) {
          item.liked = false
        }
      })
    )
  }
}

async function toggleCommentLike(comment) {
  if (!profile.value) return
  if (comment.liked) {
    await unlikeTopicComment(comment.id, profile.value.id)
    comment.liked = false
    comment.likeNum = Math.max(0, Number(comment.likeNum || 0) - 1)
  } else {
    await likeTopicComment(comment.id, profile.value.id)
    comment.liked = true
    comment.likeNum = Number(comment.likeNum || 0) + 1
  }
}

async function loadData() {
  loading.value = true
  try {
    const [data, imageList, studentList, classList] = await Promise.all([
      getTopicQuestion(topicId.value),
      getTopicImages(topicId.value).catch(() => []),
      getAllActiveStudents().catch(() => []),
      getStudentClasses(profile.value ? profile.value.id : 0).catch(() => [])
    ])
    question.value = data
    images.value = imageList || []
    students.value = Object.fromEntries(
      (studentList || []).map((item) => [Number(item.id), item.stuName])
    )
    classNames.value = Object.fromEntries(
      (classList || []).map((item) => [Number(item.id), item.className])
    )
    await loadComments()
  } finally {
    loading.value = false
  }
}

async function handleLike() {
  if (!profile.value || !question.value) return
  try {
    await likeTopicQuestion(question.value.id, profile.value.id)
    question.value = await getTopicQuestion(topicId.value)
  } catch (e) {
    // 拦截器已提示
  }
}

async function handleCollect() {
  if (!profile.value || !question.value) return
  try {
    await collectTopicQuestion(question.value.id, profile.value.id)
    question.value = await getTopicQuestion(topicId.value)
  } catch (e) {
    // 拦截器已提示
  }
}

async function submitComment() {
  if (!profile.value) return
  if (!commentText.value.trim()) {
    ElMessage.warning('请输入评论内容')
    return
  }
  submitting.value = true
  try {
    await createTopicComment(topicId.value, {
      userId: profile.value.userId,
      content: commentText.value.trim(),
      parentCommentsId: 0,
      atId: 0
    })
    commentText.value = ''
    ElMessage.success('评论成功')
    await loadComments()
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
  if (!profile.value) return
  if (!replyText.value.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }
  replying.value = true
  try {
    await createTopicComment(topicId.value, {
      userId: profile.value.userId,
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

  await deleteTopicComment(comment.id)
  ElMessage.success('评论已删除')
  await loadComments()
}

async function handleDeleteQuestion() {
  try {
    await ElMessageBox.confirm('确定删除这个问题吗？', '删除问题', {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消'
    })
  } catch (e) {
    return
  }

  await deleteTopicQuestion(topicId.value)
  ElMessage.success('问题已删除')
  router.push('/student/topic')
}

onMounted(loadData)
</script>

<style scoped>
.topic-detail {
  max-width: 1000px;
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

.question-card {
  margin-bottom: 18px;
}

.q-head {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.student {
  font-size: 12px;
  color: #64748b;
}

.time {
  margin-left: auto;
  font-size: 11px;
  color: #cbd5e1;
}

.q-actions {
  display: flex;
  align-items: center;
  gap: 4px;
}

.q-content {
  margin: 16px 0;
  font-size: 15px;
  line-height: 1.8;
  color: #1f2d3d;
  word-break: break-word;
}

.q-images {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  margin-bottom: 16px;
}

.q-image {
  width: 120px;
  height: 90px;
  border-radius: 10px;
  overflow: hidden;
  background: linear-gradient(135deg, #1e3a8a, #3b82f6);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #e2e8f0;
  font-size: 12px;
}

.q-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.q-foot {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
  padding-top: 16px;
  border-top: 1px solid var(--border-soft);
}

.class-tag {
  margin-left: auto;
  font-size: 12px;
  color: #94a3b8;
}

.comments-card h3 {
  margin: 0 0 14px;
  font-size: 16px;
  color: #1f2d3d;
  font-weight: 600;
}

.comment-form {
  display: flex;
  flex-direction: column;
  gap: 10px;
  padding: 14px;
  border-radius: 12px;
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
  gap: 18px;
  margin-top: 18px;
}

.comment-item {
  display: flex;
  gap: 12px;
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

.comment-content {
  margin: 6px 0 2px;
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
  margin-top: 10px;
  padding: 10px;
  border-radius: 10px;
  background: #f8fafc;
  border: 1px solid #eef2f7;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.replies {
  margin-top: 10px;
  padding-left: 12px;
  border-left: 2px solid #eef2f7;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.reply-item {
  font-size: 12px;
}

.reply-top {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.reply-top strong {
  color: #1f2d3d;
}

.reply-top .at {
  color: #2563eb;
}

.reply-top .time {
  margin-left: auto;
}

.reply-content {
  margin: 4px 0 0;
  color: #64748b;
  line-height: 1.6;
  word-break: break-word;
}

@media (max-width: 640px) {
  .topic-detail {
    padding: 16px 12px 32px;
  }

  .q-content {
    font-size: 14px;
  }
}
</style>
