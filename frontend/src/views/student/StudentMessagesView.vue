<template>
  <div class="page">
    <PageHeader title="消息中心" description="采纳、订单、违规与系统通知">
      <template #actions>
        <el-button :loading="loading" @click="readAll">全部已读</el-button>
      </template>
    </PageHeader>

    <div class="page-card panel">
      <div class="toolbar">
        <el-radio-group v-model="statusFilter" size="small" @change="handleFilter">
          <el-radio-button label="all">全部</el-radio-button>
          <el-radio-button label="unread">未读</el-radio-button>
          <el-radio-button label="read">已读</el-radio-button>
        </el-radio-group>
        <el-select
          v-model="typeFilter"
          size="small"
          clearable
          placeholder="全部类型"
          style="width: 150px"
          @change="handleFilter"
        >
          <el-option label="系统通知" :value="1" />
          <el-option label="订单通知" :value="2" />
          <el-option label="采纳通知" :value="3" />
          <el-option label="违规通知" :value="4" />
        </el-select>
        <span class="muted">未读 {{ unread }} 条</span>
      </div>

      <div v-loading="loading" class="msg-list">
        <div
          v-for="item in list"
          :key="item.id"
          class="msg-item"
          :class="{ unread: item.status === 0 }"
        >
          <span class="msg-dot" />
          <div class="msg-body">
            <div class="msg-top">
              <strong>{{ typeText(item.role) }}</strong>
              <span>{{ formatDateTime(item.createTime) }}</span>
            </div>
            <p>{{ item.content }}</p>
          </div>
          <div class="msg-actions">
            <el-button
              v-if="item.status === 0"
              link
              type="primary"
              @click="readOne(item)"
            >
              标为已读
            </el-button>
            <el-button link type="danger" @click="remove(item)">删除</el-button>
          </div>
        </div>
        <el-empty
          v-if="!loading && !list.length"
          description="暂无消息"
          :image-size="80"
        />
      </div>

      <AppPagination
        v-if="total > 0"
        :page-num="pageNum"
        :page-size="pageSize"
        :page-sizes="[10, 20, 50]"
        :total="total"
        @update:page-num="handlePageChange"
        @update:page-size="handleSizeChange"
      />
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import PageHeader from '@/components/PageHeader.vue'
import AppPagination from '@/components/AppPagination.vue'
import {
  deleteMessage,
  getUnreadCount,
  listMessages,
  markAllMessagesRead,
  markMessageRead
} from '@/api/studentMessage'
import { formatDateTime } from '@/utils/format'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const unread = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const statusFilter = ref('all')
const typeFilter = ref(null)

function typeText(type) {
  if (type === 2) return '订单通知'
  if (type === 3) return '采纳通知'
  if (type >= 4 && type <= 11) return '违规通知'
  return '系统通知'
}

function statusParam() {
  if (statusFilter.value === 'unread') return 0
  if (statusFilter.value === 'read') return 1
  return undefined
}

async function loadUnread() {
  unread.value = Number(await getUnreadCount()) || 0
}

async function load() {
  loading.value = true
  try {
    const page = await listMessages({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      status: statusParam(),
      type: typeFilter.value || undefined
    })
    list.value = (page && page.list) || []
    total.value = (page && page.total) || 0
  } finally {
    loading.value = false
  }
  await loadUnread()
}

function handleFilter() {
  pageNum.value = 1
  load()
}

function handlePageChange(page) {
  pageNum.value = page
  load()
}

function handleSizeChange(size) {
  pageSize.value = size
  pageNum.value = 1
  load()
}

async function readOne(item) {
  await markMessageRead(item.id)
  await load()
}

async function readAll() {
  await markAllMessagesRead()
  ElMessage.success('已全部标记为已读')
  await load()
}

async function remove(item) {
  try {
    await ElMessageBox.confirm('确定删除这条消息吗？', '删除消息', {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消'
    })
  } catch (e) {
    return
  }
  await deleteMessage(item.id)
  ElMessage.success('已删除')
  await load()
}

onMounted(load)
</script>

<style scoped>
.panel {
  padding: 18px;
}

.toolbar {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
  margin-bottom: 14px;
}

.muted {
  color: #94a3b8;
  font-size: 12px;
  margin-left: auto;
}

.msg-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
  min-height: 80px;
}

.msg-item {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  padding: 14px 16px;
  border: 1px solid var(--border-soft);
  border-radius: 10px;
  background: #fff;
}

.msg-item.unread {
  background: #f8fbff;
  border-color: #bfdbfe;
}

.msg-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #cbd5e1;
  margin-top: 6px;
  flex: 0 0 auto;
}

.msg-item.unread .msg-dot {
  background: #2563eb;
}

.msg-body {
  flex: 1 1 auto;
  min-width: 0;
}

.msg-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  color: #64748b;
  font-size: 12px;
}

.msg-top strong {
  color: #1f2d3d;
  font-size: 13px;
}

.msg-body p {
  margin: 6px 0 0;
  color: #475569;
  font-size: 13px;
  line-height: 1.6;
  word-break: break-word;
}

.msg-actions {
  flex: 0 0 auto;
  display: flex;
  align-items: center;
  gap: 4px;
}
</style>
