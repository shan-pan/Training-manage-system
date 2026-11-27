<template>
  <div class="page">
    <PageHeader
      title="学生订单"
      description="按学生查看购买记录与订单明细（只读）"
    />

    <div class="page-card">
      <div class="toolbar">
        <el-select
          v-model="studentId"
          placeholder="选择学生"
          filterable
          style="width: 240px"
          @change="loadOrders"
        >
          <el-option
            v-for="student in students"
            :key="student.id"
            :label="`${student.stuName}（ID ${student.id}）`"
            :value="student.id"
          />
        </el-select>
        <span class="spacer" />
        <span class="text-muted">共 {{ orders.length }} 条订单</span>
      </div>

      <el-table
        v-loading="loading"
        :data="orders"
        stripe
        empty-text="该学生暂无订单"
        style="width: 100%"
      >
        <el-table-column label="订单号" min-width="230">
          <template #default="{ row }">
            <span class="mono">{{ row.orderCode }}</span>
          </template>
        </el-table-column>
        <el-table-column label="课程" min-width="260">
          <template #default="{ row }">
            <span class="ellipsis">{{ row.courseNames || '—' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="courseCount" label="课程数" width="90" align="center" />
        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small" effect="plain">
              {{ statusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="金额" width="110" align="right">
          <template #default="{ row }">
            <span class="points-text">{{ formatAmount(row) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="下单时间" width="170">
          <template #default="{ row }">
            <span class="date-text">{{ formatDateTime(row.orderCreateTime) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="90" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDetail(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-drawer v-model="drawerVisible" title="订单详情" size="560px">
      <div v-loading="detailLoading" class="detail-body">
        <template v-if="detail && detail.order">
          <el-descriptions :column="1" border>
            <el-descriptions-item label="订单号">
              <span class="mono">{{ detail.order.code }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="订单金额">
              <span class="points-text">
                {{ detail.order.amountUnit === 'cent'
                  ? `¥${(Number(detail.order.amount || 0) / 100).toFixed(2)}`
                  : `${detail.order.amount} 积分` }}
              </span>
            </el-descriptions-item>
            <el-descriptions-item label="状态">
              <el-tag :type="statusType(detail.order.status)" size="small" effect="plain">
                {{ statusText(detail.order.status) }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="下单时间">
              {{ formatDateTime(detail.order.createTime) }}
            </el-descriptions-item>
            <el-descriptions-item label="课程数">
              {{ detail.details.length }}
            </el-descriptions-item>
          </el-descriptions>

          <div class="detail-title">课程明细</div>
          <el-table :data="detail.details" size="small" style="width: 100%">
            <el-table-column prop="couName" label="课程" min-width="180" />
            <el-table-column prop="teaName" label="教师" width="100" />
            <el-table-column label="价格" width="90" align="right">
              <template #default="{ row }">{{ row.couPrice }}</template>
            </el-table-column>
          </el-table>
        </template>
        <el-empty v-else description="订单不存在" :image-size="80" />
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import PageHeader from '@/components/PageHeader.vue'
import { getAllActiveStudents } from '@/api/student'
import { getOrderDetail, listOrdersWithSummary } from '@/api/teacherOrder'
import { formatDateTime } from '@/utils/format'

function statusText(status) {
  return status === 0 ? '待支付' : status === 2 ? '已取消' : status === 3 ? '已退款' : '已支付'
}

function statusType(status) {
  return status === 0 ? 'warning' : status === 2 ? 'info' : status === 3 ? 'danger' : 'success'
}

function formatAmount(row) {
  if (row.amountUnit === 'cent') {
    return `¥${(Number(row.orderAmount || 0) / 100).toFixed(2)}`
  }
  return `${row.orderAmount} 积分`
}

const students = ref([])
const studentId = ref(null)
const orders = ref([])
const loading = ref(false)

const drawerVisible = ref(false)
const detailLoading = ref(false)
const detail = ref(null)

async function loadOrders() {
  if (!studentId.value) {
    orders.value = []
    return
  }
  loading.value = true
  try {
    orders.value = await listOrdersWithSummary(studentId.value)
  } catch (e) {
    orders.value = []
  } finally {
    loading.value = false
  }
}

async function openDetail(row) {
  drawerVisible.value = true
  detailLoading.value = true
  detail.value = null
  try {
    detail.value = await getOrderDetail(row.orderId)
  } finally {
    detailLoading.value = false
  }
}

async function loadData() {
  try {
    students.value = (await getAllActiveStudents()) || []
    if (students.value.length) {
      studentId.value = students.value[0].id
      await loadOrders()
    }
  } catch (e) {
    students.value = []
  }
}

onMounted(loadData)
</script>

<style scoped>
.points-text {
  color: #b45309;
  font-weight: 600;
}

.detail-body {
  min-height: 200px;
}

.detail-title {
  margin: 20px 0 10px;
  font-size: 14px;
  font-weight: 600;
  color: #1f2d3d;
}
</style>
