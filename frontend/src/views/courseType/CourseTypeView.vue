<template>
  <div class="page">
    <PageHeader
      title="课程分类"
      description="按分类查看课程、维护分类与课程"
    />

    <div class="page-card">
      <el-alert type="info" :closable="false" show-icon class="tip">
        <template #title>删除限制</template>
        <div class="tip-text">
          删除前会校验：该分类下不能有子分类，也不能有课程引用。可点击节点的「查看课程」管理该分类课程。
        </div>
      </el-alert>

      <div class="toolbar">
        <el-button type="primary" @click="openCreate(0)">
          <el-icon><Plus /></el-icon>
          新增课程分类
        </el-button>
        <el-button @click="loadData">
          <el-icon><RefreshLeft /></el-icon>
          刷新
        </el-button>
      </div>

      <div v-loading="loading" class="tree-wrap">
        <el-tree
          :data="types"
          node-key="id"
          default-expand-all
          :props="{ label: 'typeName', children: 'children' }"
          :expand-on-click-node="false"
        >
          <template #default="{ data }">
            <div class="tree-node">
              <el-icon><Folder /></el-icon>
              <span class="node-name">{{ data.typeName }}</span>
              <span class="node-meta">
                课程 {{ data.courseCount || 0 }} 门
                <template v-if="data.children && data.children.length">
                  · 子分类 {{ data.children.length }} 个
                </template>
              </span>
              <span class="tree-actions">
                <el-button link type="primary" size="small" @click.stop="viewCourses(data)">
                  查看课程
                </el-button>
                <el-button
                  class="action-slot"
                  :class="{ 'action-ghost': !!data.parentTypeId }"
                  link
                  type="primary"
                  size="small"
                  :tabindex="data.parentTypeId ? -1 : 0"
                  :aria-hidden="!!data.parentTypeId"
                  @click.stop="openCreate(data.id)"
                >
                  新增子类
                </el-button>
                <el-button link type="primary" size="small" @click.stop="openEdit(data)">
                  编辑
                </el-button>
                <el-button link type="danger" size="small" @click.stop="handleDelete(data)">
                  删除
                </el-button>
              </span>
            </div>
          </template>
        </el-tree>
        <el-empty v-if="!loading && !types.length" description="暂无课程分类" :image-size="80" />
      </div>
    </div>

    <el-dialog
      v-model="dialogVisible"
      :title="form.id ? '编辑课程分类' : '新增课程分类'"
      width="460px"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="父分类" prop="parentTypeId">
          <el-tree-select
            v-model="form.parentTypeId"
            :data="parentOptions"
            :props="{ label: 'typeName', value: 'id', children: 'children' }"
            check-strictly
            :render-after-expand="false"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="分类名称" prop="typeName">
          <el-input v-model="form.typeName" maxlength="50" show-word-limit />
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
import { Folder, Plus, RefreshLeft } from '@element-plus/icons-vue'
import PageHeader from '@/components/PageHeader.vue'
import {
  createCourseType,
  deleteCourseType,
  getCourseTypeTree,
  updateCourseType
} from '@/api/courseType'

const router = useRouter()
const loading = ref(false)
const saving = ref(false)
const dialogVisible = ref(false)
const types = ref([])
const formRef = ref()

const form = reactive({
  id: null,
  parentTypeId: 0,
  typeName: ''
})

const rules = {
  typeName: [
    { required: true, message: '请输入分类名称', trigger: 'blur' },
    { max: 50, message: '分类名称不能超过 50 个字符', trigger: 'blur' }
  ]
}

const parentOptions = computed(() => [
  { id: 0, typeName: '无（一级分类）', children: [] },
  ...types.value
])

async function loadData() {
  loading.value = true
  try {
    const tree = await getCourseTypeTree()
    types.value = (tree || []).map(normalize)
  } finally {
    loading.value = false
  }
}

function normalize(node) {
  return {
    ...node,
    children: (node.children || []).map(normalize)
  }
}

function viewCourses(data) {
  router.push({ path: '/course', query: { category: data.id } })
}

function openCreate(parentId) {
  form.id = null
  form.parentTypeId = parentId || 0
  form.typeName = ''
  dialogVisible.value = true
  if (formRef.value) formRef.value.clearValidate()
}

function openEdit(data) {
  form.id = data.id
  form.parentTypeId = data.parentTypeId || 0
  form.typeName = data.typeName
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
      parentTypeId: Number(form.parentTypeId) || 0,
      typeName: form.typeName.trim()
    }
    if (form.id) {
      await updateCourseType(form.id, payload)
      ElMessage.success('分类已更新')
    } else {
      await createCourseType(payload)
      ElMessage.success('分类已新增')
    }
    dialogVisible.value = false
    await loadData()
  } finally {
    saving.value = false
  }
}

async function handleDelete(data) {
  try {
    await ElMessageBox.confirm(
      `确定删除分类「${data.typeName}」吗？`,
      '删除课程分类',
      { type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消' }
    )
  } catch (e) {
    return
  }
  await deleteCourseType(data.id)
  ElMessage.success('分类已删除')
  await loadData()
}

onMounted(loadData)
</script>

<style scoped>
.tip {
  margin-bottom: 16px;
  border-radius: 8px;
}

.tip-text {
  margin-top: 4px;
  font-size: 12px;
  line-height: 1.7;
  color: #64748b;
}

.toolbar {
  display: flex;
  gap: 10px;
  margin-bottom: 14px;
}

.tree-wrap {
  min-height: 200px;
}

.tree-node {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 2px 0;
  width: 100%;
}

.tree-node .el-icon {
  color: #60a5fa;
}

.node-name {
  font-size: 13px;
  color: #1f2d3d;
}

.node-meta {
  font-size: 11px;
  color: #94a3b8;
}

.tree-actions {
  margin-left: auto;
  display: flex;
  align-items: center;
  gap: 2px;
}

.action-slot {
  min-width: 72px;
  justify-content: center;
}

.action-ghost {
  visibility: hidden;
  pointer-events: none;
}
</style>
