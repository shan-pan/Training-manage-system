<template>
  <div class="page">
    <PageHeader
      title="班级管理"
      description="维护培训班级，进入详情后可管理班级学生与分配课程"
    >
      <template #actions>
        <el-button type="primary" :icon="Plus" @click="openCreate">新增班级</el-button>
      </template>
    </PageHeader>

    <div class="page-card">
      <div class="toolbar">
        <el-input
          v-model="query.className"
          placeholder="班级名称"
          :prefix-icon="Search"
          clearable
          @keyup.enter="handleSearch"
          @clear="handleSearch"
        />
        <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
        <el-button :icon="RefreshLeft" @click="handleReset">重置</el-button>
        <span class="spacer" />
        <span class="text-muted">共 {{ page.total }} 个班级</span>
      </div>

      <el-table
        v-loading="loading"
        :data="page.list"
        stripe
        empty-text="暂无班级"
        style="width: 100%"
      >
        <el-table-column prop="id" label="班级ID" width="100" />
        <el-table-column label="班级名称" min-width="220">
          <template #default="{ row }">
            <div class="class-name">
              <span class="class-dot" />
              {{ row.className }}
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="classStuNum" label="学生数" width="100" align="center">
          <template #default="{ row }">
            <el-tag size="small" effect="plain">{{ row.classStuNum }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" width="180">
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <div class="table-actions">
              <el-button link type="primary" @click="toDetail(row)">详情</el-button>
              <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
              <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <AppPagination
        :page-num="query.pageNum"
        :page-size="query.pageSize"
        :total="page.total"
        @update:page-num="query.pageNum = $event"
        @update:page-size="query.pageSize = $event"
        @change="loadData"
      />
    </div>

    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑班级' : '新增班级'"
      width="480px"
      :close-on-click-modal="false"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="班级名称" prop="className">
          <el-input v-model="form.className" maxlength="20" show-word-limit placeholder="例如：软件232班" />
        </el-form-item>

        <el-form-item label="学生数" prop="classStuNum">
          <el-input-number v-model="form.classStuNum" :min="0" :step="1" />
          <div class="form-tip">
            对应 class.class_stu_num。系统会在加入/移除学生时自动维护；
            该字段由班级学生关联数量决定。
          </div>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSubmit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, RefreshLeft, Search } from '@element-plus/icons-vue'
import PageHeader from '@/components/PageHeader.vue'
import AppPagination from '@/components/AppPagination.vue'
import { deleteClass, listClasses, saveClass, updateClass } from '@/api/class'
import { formatDateTime } from '@/utils/format'

const router = useRouter()

const loading = ref(false)
const saving = ref(false)
const dialogVisible = ref(false)
const formRef = ref()

const query = reactive({
  className: '',
  pageNum: 1,
  pageSize: 10
})

const page = reactive({
  list: [],
  total: 0
})

const form = reactive({
  id: null,
  className: '',
  classStuNum: 0
})

const isEdit = computed(() => Boolean(form.id))

const rules = {
  className: [
    { required: true, message: '请输入班级名称', trigger: 'blur' },
    { max: 20, message: '班级名称不能超过 20 个字', trigger: 'blur' }
  ]
}

async function loadData() {
  loading.value = true
  try {
    const data = await listClasses({
      className: query.className || undefined,
      pageNum: query.pageNum,
      pageSize: query.pageSize
    })
    page.list = data.list
    page.total = data.total
    query.pageNum = data.pageNum
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  query.pageNum = 1
  loadData()
}

function handleReset() {
  query.className = ''
  query.pageNum = 1
  loadData()
}

function openCreate() {
  form.id = null
  form.className = ''
  form.classStuNum = 0
  dialogVisible.value = true
  if (formRef.value) formRef.value.clearValidate()
}

function openEdit(row) {
  form.id = row.id
  form.className = row.className
  form.classStuNum = Number(row.classStuNum) || 0
  dialogVisible.value = true
  if (formRef.value) formRef.value.clearValidate()
}

async function handleSubmit() {
  if (!formRef.value) return

  try {
    await formRef.value.validate()
  } catch (e) {
    return
  }

  saving.value = true
  try {
    const payload = {
      id: form.id,
      className: form.className.trim(),
      classStuNum: Number(form.classStuNum) || 0
    }

    if (isEdit.value) {
      await updateClass(payload)
      ElMessage.success('班级已更新')
    } else {
      await saveClass(payload)
      ElMessage.success('班级已创建')
    }

    dialogVisible.value = false
    await loadData()
  } catch (e) {
    // 拦截器已提示
  } finally {
    saving.value = false
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(
      `确定删除班级「${row.className}」吗？后端会同时清理该班级的学生与课程关联。`,
      '删除班级',
      { type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消' }
    )
  } catch (e) {
    return
  }

  try {
    await deleteClass(row.id)
  } catch (e) {
    return
  }

  ElMessage.success('班级已删除')
  if (page.list.length === 1 && query.pageNum > 1) query.pageNum -= 1
  loadData()
}

function toDetail(row) {
  router.push(`/class/${row.id}`)
}

onMounted(loadData)
</script>

<style scoped>
.class-name {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  font-weight: 500;
  color: #1f2d3d;
}

.class-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: linear-gradient(135deg, #2563eb, #60a5fa);
  box-shadow: 0 0 0 4px rgba(37, 99, 235, 0.1);
  flex: 0 0 auto;
}

.form-tip {
  margin-top: 6px;
  font-size: 12px;
  line-height: 1.6;
  color: #94a3b8;
}
</style>
