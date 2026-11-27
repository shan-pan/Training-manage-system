<template>
  <div class="orders-page">
    <div class="page-head">
      <div>
        <h1>我的订单</h1>
        <p>查看购买记录与课程明细</p>
      </div>
      <el-button text type="primary" @click="router.push('/student/home')">
        去课程商城
        <el-icon><ArrowRight /></el-icon>
      </el-button>
    </div>

    <div class="stat-row">
      <div class="stat-card">
        <strong>{{ orders.length }}</strong>
        <span>订单数</span>
      </div>
      <div class="stat-card">
        <strong>{{ totalPoints }}</strong>
        <span>累计积分</span>
      </div>
      <div class="stat-card">
        <strong>{{ totalCourses }}</strong>
        <span>课程数</span>
      </div>
    </div>

    <div class="page-card">
      <el-table
        v-loading="loading"
        :data="orders"
        stripe
        empty-text="暂无订单，去课程商城看看吧"
      >
        <el-table-column label="订单号" min-width="230">
          <template #default="{ row }">
            <span class="mono">{{ row.orderCode }}</span>
          </template>
        </el-table-column>

        <el-table-column label="课程" min-width="220">
          <template #default="{ row }">
            <span class="ellipsis course-names">{{ row.courseNames || '—' }}</span>
          </template>
        </el-table-column>

        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small" effect="plain">
              {{ statusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="courseCount" label="课程数" width="90" align="center" />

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

        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDetail(row)">详情</el-button>
            <el-button
              v-if="row.status === 0"
              link
              type="success"
              @click="handlePay(row)"
            >
              支付
            </el-button>
            <el-button
              v-if="row.status === 1 && row.amountUnit === 'points'"
              link
              type="danger"
              @click="handleRefund(row)"
            >
              退款
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-alert type="info" :closable="false" show-icon class="orders-tip">
      <template #title>金额单位说明</template>
      <div class="tip-text">
        订单 amount 统一按积分记录（amount_unit=points）；部分订单可能为 cent。
        本页按接口返回的金额单位展示。
      </div>
    </el-alert>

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
            <el-table-column label="课程" min-width="200">
              <template #default="{ row }">
                <div class="course-cell">
                  <CourseCover :src="row.couPic" :name="row.couName" :size="38" />
                  <div class="course-copy">
                    <strong class="ellipsis">{{ row.couName }}</strong>
                    <span>{{ row.teaName }}</span>
                  </div>
                </div>
              </template>
            </el-table-column>
            <el-table-column label="价格" width="90" align="right">
              <template #default="{ row }">{{ formatPrice(row.couPrice) }}</template>
            </el-table-column>
            <el-table-column label="购买时间" width="160">
              <template #default="{ row }">
                <span class="date-text">{{ formatDateTime(row.createTime) }}</span>
              </template>
            </el-table-column>
          </el-table>
        </template>
        <el-empty v-else description="订单不存在" :image-size="80" />
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import CourseCover from '@/components/CourseCover.vue'
import { getOrderDetail, listOrdersWithSummary, payOrder, updateOrderStatus } from '@/api/studentOrder'
import { useStudentStore } from '@/stores/student'
import { formatDateTime, formatPrice } from '@/utils/format'

const router = useRouter()
const store = useStudentStore()

const profile = computed(() => store.state.profile)
const loading = ref(false)
const orders = ref([])

const drawerVisible = ref(false)
const detailLoading = ref(false)
const detail = ref(null)

const totalPoints = computed(() =>
  orders.value
    .filter((item) => item.amountUnit !== 'cent')
    .reduce((sum, item) => sum + Number(item.orderAmount || 0), 0)
)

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

async function handlePay(row) {
  try {
    await ElMessageBox.confirm(
      `确定支付订单 ${row.orderCode} 吗？将扣除 ${formatAmount(row)}。`,
      '支付订单',
      { type: 'warning', confirmButtonText: '支付', cancelButtonText: '取消' }
    )
  } catch (e) {
    return
  }
  await payOrder(row.orderId)
  ElMessage.success('支付成功')
  await loadData()
}

async function handleRefund(row) {
  try {
    await ElMessageBox.confirm(
      `确定退款订单 ${row.orderCode} 吗？${row.orderAmount} 积分将退回账户。`,
      '申请退款',
      { type: 'warning', confirmButtonText: '退款', cancelButtonText: '取消' }
    )
  } catch (e) {
    return
  }
  await updateOrderStatus(row.orderId, 3)
  ElMessage.success('退款成功，积分已退回')
  await loadData()
}

const totalCourses = computed(() =>
  orders.value.reduce((sum, item) => sum + Number(item.courseCount || 0), 0)
)

async function loadData() {
  if (!profile.value) return
  loading.value = true
  try {
    orders.value = await listOrdersWithSummary(profile.value.id)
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

onMounted(async () => {
  await store.init()
  await loadData()
})
</script>

<style scoped>
.orders-page {
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px 20px 48px;
}

.page-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 16px;
}

.page-head h1 {
  margin: 0 0 4px;
  font-size: 22px;
  color: #1f2d3d;
  font-weight: 600;
}

.page-head p {
  margin: 0;
  font-size: 12px;
  color: #94a3b8;
}

.stat-row {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 14px;
  margin-bottom: 20px;
}

.stat-card {
  background: #fff;
  border: 1px solid var(--border-soft);
  border-radius: 14px;
  padding: 16px 20px;
  display: flex;
  align-items: baseline;
  gap: 10px;
}

.stat-card strong {
  font-size: 26px;
  color: #1f2d3d;
  font-weight: 600;
}

.stat-card span {
  font-size: 12px;
  color: #94a3b8;
}

.course-names {
  display: inline-block;
  max-width: 100%;
  font-size: 13px;
  color: #475569;
}

.points-text {
  color: #b45309;
  font-weight: 600;
}

.date-text {
  font-size: 12px;
  color: #64748b;
  white-space: nowrap;
}

.orders-tip {
  margin-top: 16px;
  border-radius: 10px;
}

.tip-text {
  margin-top: 4px;
  font-size: 12px;
  line-height: 1.7;
  color: #64748b;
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

.course-cell {
  display: flex;
  align-items: center;
  gap: 10px;
  min-width: 0;
}

.course-copy {
  display: flex;
  flex-direction: column;
  line-height: 1.35;
  min-width: 0;
}

.course-copy strong {
  font-size: 13px;
  color: #1f2d3d;
}

.course-copy span {
  font-size: 12px;
  color: #94a3b8;
}

@media (max-width: 640px) {
  .orders-page {
    padding: 16px 12px 32px;
  }

  .page-head {
    align-items: flex-start;
    flex-direction: column;
  }

  .stat-row {
    grid-template-columns: 1fr;
  }
}
</style>
