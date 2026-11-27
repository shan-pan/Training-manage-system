<template>
  <div class="cart-page">
    <div class="page-head">
      <div>
        <h1>我的购物车</h1>
        <p>结算时按课程价格扣除积分，1 元 = 10 积分</p>
      </div>
      <el-button text type="primary" @click="router.push('/student/home')">
        继续选课
        <el-icon><ArrowRight /></el-icon>
      </el-button>
    </div>

    <div v-if="!loading && !items.length" class="empty-card">
      <el-empty description="购物车还是空的，去挑几门好课吧" :image-size="100">
        <el-button type="primary" @click="router.push('/student/home')">去选课</el-button>
      </el-empty>
    </div>

    <template v-else>
      <div class="page-card">
        <el-table
          ref="tableRef"
          v-loading="loading"
          :data="items"
          row-key="cartId"
          @selection-change="handleSelectionChange"
        >
          <el-table-column type="selection" width="48" />

          <el-table-column label="课程" min-width="300">
            <template #default="{ row }">
              <div class="course-cell">
                <CourseCover :src="row.couPic" :name="row.couName" :size="48" />
                <div class="course-copy">
                  <router-link :to="`/student/course/${row.couId}`" class="course-name">
                    {{ row.couName }}
                  </router-link>
                  <span class="course-meta">{{ row.teaName }} · {{ row.typeName }}</span>
                  <span class="course-intro ellipsis">{{ row.couIntroduction || '暂无简介' }}</span>
                </div>
              </div>
            </template>
          </el-table-column>

          <el-table-column label="单价" width="100" align="right">
            <template #default="{ row }">{{ formatPrice(row.couPrice) }}</template>
          </el-table-column>

          <el-table-column label="所需积分" width="110" align="right">
            <template #default="{ row }">
              <span class="points-text">{{ Number(row.couPrice) * 10 }}</span>
            </template>
          </el-table-column>

          <el-table-column label="加入时间" width="170">
            <template #default="{ row }">
              <span class="date-text">{{ formatDateTime(row.addTime) }}</span>
            </template>
          </el-table-column>

          <el-table-column label="操作" width="80" fixed="right">
            <template #default="{ row }">
              <el-button link type="danger" @click="handleRemove(row)">移除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <div class="cart-summary">
          <div class="summary-left">
            <span>已选 <strong>{{ selectedRows.length }}</strong> 门</span>
            <span class="divider" />
            <span>
              合计 <strong class="points-text">{{ totalPoints }}</strong> 积分
            </span>
            <span class="balance">当前积分 {{ studentPoints }}</span>
            <el-tag v-if="insufficient" type="danger" effect="plain" size="small">
              积分不足
            </el-tag>
          </div>

          <div class="summary-right">
            <el-button @click="handleClear">清空购物车</el-button>
            <el-button :disabled="!selectedRows.length" @click="handleBatchRemove">
              删除选中
            </el-button>
            <el-button
              type="primary"
              :disabled="!selectedRows.length || insufficient"
              :loading="checkingOut"
              @click="handleCheckout"
            >
              结算
            </el-button>
          </div>
        </div>
      </div>

    </template>
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import CourseCover from '@/components/CourseCover.vue'
import {
  checkoutCart,
  clearCart,
  listCart,
  removeBatchFromCart,
  removeFromCart
} from '@/api/studentCart'
import { getPurchasedCourses } from '@/api/studentOrder'
import { useStudentStore } from '@/stores/student'
import { formatDateTime, formatPrice } from '@/utils/format'

const router = useRouter()
const store = useStudentStore()

const profile = computed(() => store.state.profile)
const studentPoints = computed(() =>
  profile.value ? Number(profile.value.stuScore || 0) : 0
)

const loading = ref(false)
const items = ref([])
const selectedRows = ref([])
const tableRef = ref()
const checkingOut = ref(false)

const totalPoints = computed(() =>
  selectedRows.value.reduce(
    (sum, row) => sum + Number(row.couPrice || 0) * 10,
    0
  )
)

const insufficient = computed(
  () => totalPoints.value > 0 && totalPoints.value > studentPoints.value
)

function handleSelectionChange(rows) {
  selectedRows.value = rows
}

async function loadData() {
  if (!profile.value) return
  loading.value = true
  try {
    const [cart, purchased] = await Promise.all([
      listCart(profile.value.id),
      getPurchasedCourses(profile.value.id)
    ])
    const purchasedIds = new Set((purchased || []).map((item) => Number(item.couId)))
    items.value = (cart || []).filter(
      (item) => !purchasedIds.has(Number(item.couId))
    )
    store.setCartCount(items.value.length)
    await nextTick()
    if (tableRef.value) {
      items.value.forEach((row) => tableRef.value.toggleRowSelection(row, true))
    }
  } catch (e) {
    items.value = []
    store.setCartCount(0)
  } finally {
    loading.value = false
  }
}

async function handleRemove(row) {
  try {
    await ElMessageBox.confirm(`确定从购物车移除「${row.couName}」吗？`, '移除课程', {
      type: 'warning',
      confirmButtonText: '移除',
      cancelButtonText: '取消'
    })
  } catch (e) {
    return
  }

  await removeFromCart(profile.value.id, row.couId)
  ElMessage.success('已移除')
  await loadData()
  await store.refreshCart()
}

async function handleBatchRemove() {
  if (!selectedRows.value.length) {
    ElMessage.warning('请选择要删除的课程')
    return
  }

  try {
    await ElMessageBox.confirm(
      `确定删除选中的 ${selectedRows.value.length} 门课程吗？`,
      '删除选中',
      { type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消' }
    )
  } catch (e) {
    return
  }

  await removeBatchFromCart(
    profile.value.id,
    selectedRows.value.map((row) => row.couId)
  )
  ElMessage.success('已删除选中课程')
  await loadData()
  await store.refreshCart()
}

async function handleClear() {
  try {
    await ElMessageBox.confirm('确定清空购物车吗？', '清空购物车', {
      type: 'warning',
      confirmButtonText: '清空',
      cancelButtonText: '取消'
    })
  } catch (e) {
    return
  }

  await clearCart(profile.value.id)
  ElMessage.success('购物车已清空')
  await loadData()
  await store.refreshCart()
}

async function handleCheckout() {
  if (!selectedRows.value.length) {
    ElMessage.warning('请选择要结算的课程')
    return
  }

  try {
    await ElMessageBox.confirm(
      `将扣除 ${totalPoints.value} 积分结算 ${selectedRows.value.length} 门课程，当前积分 ${studentPoints.value}。`,
      '确认结算',
      { type: 'warning', confirmButtonText: '确认结算', cancelButtonText: '取消' }
    )
  } catch (e) {
    return
  }

  checkingOut.value = true
  try {
    const result = await checkoutCart(
      profile.value.id,
      selectedRows.value.map((row) => row.couId)
    )

    if (result && result.success) {
      store.setProfile({
        ...profile.value,
        stuScore: result.remainingPoints
      })
      await store.refreshCart()
      ElMessage.success(`结算成功，剩余 ${result.remainingPoints} 积分`)
      router.push('/student/orders')
    }
  } catch (e) {
    // 拦截器已提示
  } finally {
    checkingOut.value = false
  }
}

onMounted(async () => {
  await store.init()
  await loadData()
})
</script>

<style scoped>
.cart-page {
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

.empty-card {
  background: #fff;
  border: 1px solid var(--border-soft);
  border-radius: 16px;
  padding: 40px 20px;
}

.course-cell {
  display: flex;
  align-items: center;
  gap: 12px;
  min-width: 0;
}

.course-copy {
  display: flex;
  flex-direction: column;
  gap: 2px;
  min-width: 0;
}

.course-name {
  font-size: 13px;
  font-weight: 500;
  color: #1f2d3d;
}

.course-name:hover {
  color: #2563eb;
}

.course-meta {
  font-size: 11px;
  color: #94a3b8;
}

.course-intro {
  font-size: 11px;
  color: #cbd5e1;
  max-width: 420px;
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

.cart-summary {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  flex-wrap: wrap;
  margin-top: 18px;
  padding-top: 16px;
  border-top: 1px solid var(--border-soft);
}

.summary-left {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
  font-size: 13px;
  color: #64748b;
}

.summary-left strong {
  color: #1f2d3d;
}

.summary-left .points-text {
  font-size: 18px;
}

.divider {
  width: 1px;
  height: 14px;
  background: #e2e8f0;
}

.balance {
  font-size: 12px;
  color: #94a3b8;
}

.summary-right {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

@media (max-width: 640px) {
  .cart-page {
    padding: 16px 12px 32px;
  }

  .page-head {
    align-items: flex-start;
    flex-direction: column;
  }
}
</style>
