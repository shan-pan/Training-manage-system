<template>
  <div class="page">
    <PageHeader title="评论管理" description="全站资讯评论检索与删除">
      <template #actions>
        <el-button :icon="RefreshLeft" :loading="loading" @click="loadData">刷新</el-button>
      </template>
    </PageHeader>

    <div class="page-card panel">
      <div class="toolbar">
        <el-input
          v-model="keyword"
          placeholder="搜索评论内容 / 资讯标题 / 用户"
          :prefix-icon="Search"
          clearable
          style="max-width: 320px"
          @keyup.enter="handleSearch"
          @clear="handleSearch"
        />
        <el-button type="primary" @click="handleSearch">搜索</el-button>
        <span class="muted">共 {{ total }} 条评论</span>
      </div>

      <el-table v-loading="loading" :data="list" size="small" empty-text="暂无评论">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column label="资讯" min-width="180" show-overflow-tooltip>
          <template #default="{ row }">{{ row.infoTitle || `资讯#${row.infoId}` }}</template>
        </el-table-column>
        <el-table-column label="评论人" width="140">
          <template #default="{ row }">
            <div class="user-cell">
              <el-avatar :size="24" :src="row.userAvatar || undefined">
                {{ (row.userName || '用').slice(0, 1) }}
              </el-avatar>
              <span class="ellipsis">{{ row.userName || `用户#${row.userId}` }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="content" label="评论内容" min-width="260" show-overflow-tooltip />
        <el-table-column label="回复" width="90" align="center">
          <template #default="{ row }">
            {{ row.parentCommentsId ? `#${row.parentCommentsId}` : '一级' }}
          </template>
        </el-table-column>
        <el-table-column prop="infoLikeNum" label="点赞" width="80" align="center" />
        <el-table-column label="时间" width="165">
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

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
import { RefreshLeft, Search } from '@element-plus/icons-vue'
import PageHeader from '@/components/PageHeader.vue'
import AppPagination from '@/components/AppPagination.vue'
import { deleteInfoComment, listAllComments } from '@/api/teacherInformation'
import { formatDateTime } from '@/utils/format'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const keyword = ref('')

async function loadData() {
  loading.value = true
  try {
    const page = await listAllComments({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      keyword: keyword.value.trim() || undefined
    })
    list.value = (page && page.list) || []
    total.value = (page && page.total) || 0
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

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(
      `确定删除这条评论吗？\n「${row.content}」`,
      '删除评论',
      { type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消' }
    )
  } catch (e) {
    return
  }
  await deleteInfoComment(row.id)
  ElMessage.success('评论已删除')
  await loadData()
}

onMounted(loadData)
</script>

<style scoped>
.panel {
  padding: 18px;
}

.toolbar {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
  margin-bottom: 14px;
}

.muted {
  color: #94a3b8;
  font-size: 12px;
  margin-left: auto;
}

.user-cell {
  display: flex;
  align-items: center;
  gap: 8px;
  min-width: 0;
}

.ellipsis {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>
