<template>
  <div class="page">
    <PageHeader title="内容风控" description="文本/图片违规记录与处置">
      <template #actions>
        <el-button :loading="loading" @click="loadAll">刷新</el-button>
      </template>
    </PageHeader>

    <el-row :gutter="16" class="stat-row">
      <el-col :xs="12" :sm="8" :md="4">
        <div class="stat-card">
          <span class="stat-label">文本记录</span>
          <strong class="stat-value">{{ summary.contextTotal ?? 0 }}</strong>
        </div>
      </el-col>
      <el-col :xs="12" :sm="8" :md="4">
        <div class="stat-card">
          <span class="stat-label">文本违规</span>
          <strong class="stat-value danger">{{ summary.contextViolation ?? 0 }}</strong>
        </div>
      </el-col>
      <el-col :xs="12" :sm="8" :md="4">
        <div class="stat-card">
          <span class="stat-label">图片记录</span>
          <strong class="stat-value">{{ summary.imageTotal ?? 0 }}</strong>
        </div>
      </el-col>
      <el-col :xs="12" :sm="8" :md="4">
        <div class="stat-card">
          <span class="stat-label">图片违规</span>
          <strong class="stat-value danger">{{ summary.imageViolation ?? 0 }}</strong>
        </div>
      </el-col>
      <el-col :xs="12" :sm="8" :md="4">
        <div class="stat-card">
          <span class="stat-label">用户违规记录</span>
          <strong class="stat-value">{{ summary.userViolationTotal ?? 0 }}</strong>
        </div>
      </el-col>
      <el-col :xs="12" :sm="8" :md="4">
        <div class="stat-card">
          <span class="stat-label">禁言用户</span>
          <strong class="stat-value warning">{{ summary.mutedUsers ?? 0 }}</strong>
        </div>
      </el-col>
    </el-row>

    <div class="page-card panel">
      <el-tabs v-model="tab" @tab-change="handleTabChange">
        <el-tab-pane label="文本违规" name="context">
          <el-table v-loading="loading" :data="rows" size="small" empty-text="暂无记录">
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="uid" label="用户ID" width="90" />
            <el-table-column prop="role" label="内容角色" width="90" />
            <el-table-column prop="referenceId" label="业务ID" width="90" />
            <el-table-column label="判定" width="90">
              <template #default="{ row }">
                <el-tag :type="conclusionType(row.conclusionType)" size="small" effect="plain">
                  {{ conclusionText(row.conclusionType) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="msg" label="违规描述" min-width="150" show-overflow-tooltip />
            <el-table-column prop="keyword" label="关键词" width="110" show-overflow-tooltip />
            <el-table-column prop="context" label="内容片段" min-width="200" show-overflow-tooltip />
            <el-table-column label="时间" width="165">
              <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
            </el-table-column>
            <el-table-column label="操作" width="100" fixed="right">
              <template #default="{ row }">
                <el-button link type="danger" @click="handle(row)">处置</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="图片违规" name="image">
          <el-table v-loading="loading" :data="rows" size="small" empty-text="暂无记录">
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="uid" label="用户ID" width="90" />
            <el-table-column prop="role" label="图片角色" width="90" />
            <el-table-column prop="referenceId" label="业务ID" width="90" />
            <el-table-column label="判定" width="90">
              <template #default="{ row }">
                <el-tag :type="conclusionType(row.conclusionType)" size="small" effect="plain">
                  {{ conclusionText(row.conclusionType) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="msg" label="违规描述" min-width="150" show-overflow-tooltip />
            <el-table-column label="图片" width="100">
              <template #default="{ row }">
                <el-link v-if="row.imageUrl" :href="row.imageUrl" target="_blank" type="primary">
                  查看
                </el-link>
                <span v-else>-</span>
              </template>
            </el-table-column>
            <el-table-column label="时间" width="165">
              <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
            </el-table-column>
            <el-table-column label="操作" width="100" fixed="right">
              <template #default="{ row }">
                <el-button link type="danger" @click="handle(row)">处置</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>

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
  getViolationSummary,
  handleViolation,
  listContextViolations,
  listImageViolations
} from '@/api/violation'
import { formatDateTime } from '@/utils/format'

const tab = ref('context')
const loading = ref(false)
const summary = ref({})
const rows = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

function conclusionText(type) {
  return type === 1 ? '合规' : type === 2 ? '不合规' : type === 3 ? '怀疑' : '未知'
}

function conclusionType(type) {
  return type === 1 ? 'success' : type === 2 ? 'danger' : type === 3 ? 'warning' : 'info'
}

async function loadRows() {
  loading.value = true
  try {
    const page =
      tab.value === 'context'
        ? await listContextViolations({ pageNum: pageNum.value, pageSize: pageSize.value })
        : await listImageViolations({ pageNum: pageNum.value, pageSize: pageSize.value })
    rows.value = (page && page.list) || []
    total.value = (page && page.total) || 0
  } finally {
    loading.value = false
  }
}

async function loadAll() {
  summary.value = (await getViolationSummary().catch(() => ({}))) || {}
  await loadRows()
}

function handleTabChange() {
  pageNum.value = 1
  loadRows()
}

function handlePageChange(page) {
  pageNum.value = page
  loadRows()
}

function handleSizeChange(size) {
  pageSize.value = size
  pageNum.value = 1
  loadRows()
}

async function handle(row) {
  try {
    await ElMessageBox.confirm(
      `确定处置这条违规记录吗？会给用户 ${row.uid} 增加一次违规记录并发送通知。`,
      '处置违规',
      { type: 'warning', confirmButtonText: '处置', cancelButtonText: '取消' }
    )
  } catch (e) {
    return
  }
  await handleViolation(tab.value, row.id)
  ElMessage.success('已处置')
  await loadAll()
}

onMounted(loadAll)
</script>

<style scoped>
.stat-row {
  margin-bottom: 16px;
}

.stat-card {
  background: #fff;
  border: 1px solid var(--border-soft);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-card);
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 6px;
  min-height: 78px;
}

.stat-label {
  font-size: 12px;
  color: #94a3b8;
}

.stat-value {
  font-size: 22px;
  color: #1f2d3d;
}

.danger {
  color: #dc2626;
}

.warning {
  color: #d97706;
}

.panel {
  padding: 18px;
}
</style>
