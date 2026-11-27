<template>
  <div class="detail-page">
    <el-page-header class="page-header" @back="router.push('/student/information')">
      <template #content><span class="header-title">资讯详情</span></template>
    </el-page-header>

    <div v-if="info" class="detail-card">
      <h1>{{ info.infoTitle }}</h1>
      <div class="meta">
        <span>{{ teachers[info.teaId] || '培训资讯' }}</span>
        <span>{{ formatDateTime(info.createTime) }}</span>
        <span>点赞 {{ info.infoLike || 0 }}</span>
        <span>收藏 {{ info.infoCollection || 0 }}</span>
        <span>评论 {{ info.infoComment || 0 }}</span>
      </div>

      <div v-if="showImage(info.infoImage)" class="cover">
        <img :src="info.infoImage" alt="" />
      </div>

      <div class="content" v-html="safeContent"></div>

      <div class="actions">
        <el-button :type="liked ? 'warning' : 'default'" @click="toggleLike">
          <el-icon><Star /></el-icon>
          {{ liked ? '已点赞' : '点赞' }} {{ info.infoLike || 0 }}
        </el-button>
        <el-button :type="collected ? 'success' : 'default'" @click="toggleCollect">
          <el-icon><Collection /></el-icon>
          {{ collected ? '已收藏' : '收藏' }} {{ info.infoCollection || 0 }}
        </el-button>
      </div>
    </div>

    <div v-else-if="!loading" class="page-card">
      <el-empty description="资讯不存在或已删除" :image-size="80" />
    </div>

    <div class="page-card comments-card">
      <h3>评论（{{ comments.length }}）</h3>

      <div class="comment-form">
        <el-input
          v-model="commentText"
          type="textarea"
          :rows="3"
          maxlength="500"
          show-word-limit
          placeholder="说说你的看法"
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

      <div v-if="comments.length" class="comment-list">
        <div v-for="comment in comments" :key="comment.id" class="comment-item">
          <el-avatar :size="34" class="avatar">
            {{ (comment.userName || '学').slice(0, 1) }}
          </el-avatar>
          <div class="comment-main">
            <div class="comment-top">
              <strong>{{ comment.userName || '匿名用户' }}</strong>
              <el-tag
                v-if="comment.parentCommentsId"
                size="small"
                type="info"
                effect="plain"
              >
                回复
              </el-tag>
              <span class="time">{{ formatDateTime(comment.createTime) }}</span>
            </div>
            <p class="comment-content">{{ comment.content }}</p>
            <div class="comment-actions">
              <el-button
                link
                size="small"
                :type="likedCommentIds.has(comment.id) ? 'warning' : 'default'"
                @click="toggleCommentLike(comment)"
              >
                赞 {{ comment.infoLikeNum || 0 }}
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
          </div>
        </div>
      </div>
      <el-empty v-else description="暂无评论" :image-size="70" />
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  checkInfoCollect,
  checkInfoCommentLike,
  checkInfoLike,
  collectInfo,
  createInfoComment,
  deleteInfoComment,
  getInformation,
  likeInfo,
  likeInfoComment,
  listInfoComments,
  uncollectInfo,
  unlikeInfo,
  unlikeInfoComment
} from '@/api/studentInformation'
import { getAllTeachers } from '@/api/studentLookup'
import { useStudentStore } from '@/stores/student'
import { formatDateTime } from '@/utils/format'

const route = useRoute()
const router = useRouter()
const store = useStudentStore()

const infoId = computed(() => Number(route.params.id))
const profile = computed(() => store.state.profile)

const loading = ref(false)
const info = ref(null)
const comments = ref([])
const teachers = ref({})
const liked = ref(false)
const collected = ref(false)
const likedCommentIds = ref(new Set())
const commentText = ref('')
const submitting = ref(false)

const safeContent = computed(() => sanitizeHtml(info.value ? info.value.infoMain : ''))

function sanitizeHtml(html) {
  return String(html || '')
    .replace(/<script[\s\S]*?<\/script>/gi, '')
    .replace(/\son\w+="[^"]*"/gi, '')
    .replace(/\son\w+='[^']*'/gi, '')
    .replace(
      /<img[^>]+src="\/uploads\/[^"]*"[^>]*>/gi,
      '<span class="img-placeholder">[图片]</span>'
    )
}

function showImage(image) {
  return !!image && /^(https?:|blob:|data:|\/uploads\/)/.test(image)
}

function isOwnComment(comment) {
  return Boolean(
    profile.value && Number(comment.userId) === Number(profile.value.userId)
  )
}

async function loadCommentLikes() {
  if (!profile.value || !comments.value.length) {
    likedCommentIds.value = new Set()
    return
  }
  const statuses = await Promise.all(
    comments.value.map((comment) =>
      checkInfoCommentLike(comment.id, profile.value.id).catch(() => false)
    )
  )
  likedCommentIds.value = new Set(
    comments.value.filter((comment, index) => statuses[index]).map((comment) => comment.id)
  )
}

async function refreshInfo() {
  info.value = await getInformation(infoId.value)
}

async function loadData() {
  loading.value = true
  try {
    const [data, commentList, teacherList] = await Promise.all([
      getInformation(infoId.value),
      listInfoComments(infoId.value),
      getAllTeachers().catch(() => [])
    ])
    info.value = data
    comments.value = commentList || []
    teachers.value = Object.fromEntries(
      (teacherList || []).map((item) => [Number(item.id), item.teaName])
    )

    if (profile.value) {
      const [likeStatus, collectStatus] = await Promise.all([
        checkInfoLike(infoId.value, profile.value.id).catch(() => false),
        checkInfoCollect(infoId.value, profile.value.id).catch(() => false)
      ])
      liked.value = Boolean(likeStatus)
      collected.value = Boolean(collectStatus)
      await loadCommentLikes()
    }
  } finally {
    loading.value = false
  }
}

async function toggleLike() {
  if (!profile.value) return
  try {
    if (liked.value) await unlikeInfo(infoId.value, profile.value.id)
    else await likeInfo(infoId.value, profile.value.id)
    liked.value = !liked.value
    await refreshInfo()
  } catch (e) {
    // 拦截器已提示
  }
}

async function toggleCollect() {
  if (!profile.value) return
  try {
    if (collected.value) await uncollectInfo(infoId.value, profile.value.id)
    else await collectInfo(infoId.value, profile.value.id)
    collected.value = !collected.value
    await refreshInfo()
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
    await createInfoComment(infoId.value, {
      userId: profile.value.userId,
      content: commentText.value.trim(),
      atId: 0,
      parentCommentsId: 0
    })
    commentText.value = ''
    ElMessage.success('评论成功')
    comments.value = await listInfoComments(infoId.value)
    await Promise.all([refreshInfo(), loadCommentLikes()])
  } catch (e) {
    // 拦截器已提示
  } finally {
    submitting.value = false
  }
}

async function toggleCommentLike(comment) {
  if (!profile.value) return
  const next = new Set(likedCommentIds.value)
  try {
    if (next.has(comment.id)) {
      await unlikeInfoComment(comment.id, profile.value.id)
      next.delete(comment.id)
    } else {
      await likeInfoComment(comment.id, profile.value.id)
      next.add(comment.id)
    }
    likedCommentIds.value = next
    comments.value = await listInfoComments(infoId.value)
  } catch (e) {
    // 拦截器已提示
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

  await deleteInfoComment(comment.id)
  ElMessage.success('评论已删除')
  comments.value = await listInfoComments(infoId.value)
  await Promise.all([refreshInfo(), loadCommentLikes()])
}

onMounted(loadData)
</script>

<style scoped>
.detail-page {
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

.detail-card {
  background: #fff;
  border: 1px solid var(--border-soft);
  border-radius: 16px;
  padding: 28px 32px;
  box-shadow: 0 1px 2px rgba(15, 23, 42, 0.04);
}

.detail-card h1 {
  margin: 0 0 10px;
  font-size: 24px;
  line-height: 1.45;
  color: #1f2d3d;
  font-weight: 600;
}

.meta {
  display: flex;
  align-items: center;
  gap: 16px;
  flex-wrap: wrap;
  color: #94a3b8;
  font-size: 12px;
}

.cover {
  margin-top: 18px;
  border-radius: 12px;
  overflow: hidden;
}

.cover img {
  width: 100%;
  max-height: 380px;
  object-fit: cover;
  display: block;
}

.content {
  margin-top: 20px;
  font-size: 14px;
  line-height: 1.9;
  color: #334155;
  word-break: break-word;
}

.content :deep(img) {
  max-width: 100%;
  height: auto;
}

.content :deep(a) {
  color: #2563eb;
}

.actions {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-top: 24px;
  padding-top: 18px;
  border-top: 1px solid var(--border-soft);
}

.comments-card {
  margin-top: 18px;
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

.comment-form-foot {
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

.comment-top .time {
  margin-left: auto;
  font-size: 11px;
  color: #cbd5e1;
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

@media (max-width: 640px) {
  .detail-page {
    padding: 16px 12px 32px;
  }

  .detail-card {
    padding: 20px 18px;
  }

  .detail-card h1 {
    font-size: 20px;
  }
}
</style>
