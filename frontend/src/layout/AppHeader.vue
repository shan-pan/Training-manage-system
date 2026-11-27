<template>
  <div class="topbar">
    <div class="left">
      <el-button text class="icon-btn" :title="collapsed ? '展开菜单' : '收起菜单'" @click="$emit('toggle')">
        <el-icon :size="18">
          <Expand v-if="collapsed" />
          <Fold v-else />
        </el-icon>
      </el-button>

      <el-breadcrumb separator="/">
        <el-breadcrumb-item :to="{ path: '/dashboard' }">首页</el-breadcrumb-item>
        <el-breadcrumb-item v-for="(crumb, index) in crumbs" :key="index" :to="crumb.to">
          {{ crumb.title }}
        </el-breadcrumb-item>
      </el-breadcrumb>
    </div>

    <div class="right">
      <el-dropdown trigger="click" @command="handleCommand">
        <div class="user-chip">
          <el-avatar :size="30" :src="avatarSrc">{{ initial }}</el-avatar>
          <div class="user-meta">
            <strong>{{ teacherName }}</strong>
            <span>{{ teacher.username || 'teacher' }} · 管理端</span>
          </div>
          <el-icon class="arrow"><ArrowDown /></el-icon>
        </div>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="profile">个人中心</el-dropdown-item>
            <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { useTeacherStore } from '@/stores/teacher'

defineProps({
  collapsed: { type: Boolean, default: false }
})

defineEmits(['toggle'])

const route = useRoute()
const router = useRouter()
const teacherStore = useTeacherStore()

const teacher = computed(
  () =>
    teacherStore.state.profile || {
      teaName: '教师',
      username: '',
      pic: '',
      coursNum: 0
    }
)

const teacherName = computed(() => teacher.value.teaName || teacher.value.username || '教师')
const initial = computed(() => teacherName.value.slice(0, 1))

// 头像地址支持 http/blob/data/uploads，其他情况使用姓名首字
const avatarSrc = computed(() => {
  const pic = teacher.value.pic || ''
  return /^(https?:|blob:|data:|\/uploads\/)/.test(pic) ? pic : ''
})

onMounted(() => {
  teacherStore.init()
})

const crumbs = computed(() => {
  const items = []
  if (route.meta.parentTitle) {
    items.push({ title: route.meta.parentTitle, to: route.meta.activeMenu || undefined })
  }
  route.matched.forEach((record) => {
    if (record.meta && record.meta.title) {
      items.push({ title: record.meta.title })
    }
  })
  return items
})

async function handleCommand(command) {
  if (command === 'profile') {
    router.push('/profile')
    return
  }
  if (command === 'logout') {
    try {
      await ElMessageBox.confirm('确定退出当前账号吗？', '退出登录', {
        type: 'warning',
        confirmButtonText: '退出',
        cancelButtonText: '取消'
      })
      teacherStore.logout()
      router.replace('/admin/login')
    } catch (e) {
      // 用户取消
    }
  }
}
</script>

<style scoped>
.topbar {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 0 20px;
}

.left {
  display: flex;
  align-items: center;
  gap: 10px;
  min-width: 0;
}

.icon-btn {
  padding: 6px;
  color: #64748b;
}

:deep(.el-breadcrumb__inner) {
  color: #94a3b8;
  font-weight: 400;
}

:deep(.el-breadcrumb__item:last-child .el-breadcrumb__inner) {
  color: #1f2d3d;
  font-weight: 500;
}

.right {
  display: flex;
  align-items: center;
  gap: 14px;
}

.user-chip {
  display: flex;
  align-items: center;
  gap: 9px;
  padding: 4px 8px 4px 4px;
  border-radius: 999px;
  cursor: pointer;
  transition: background 0.16s ease;
}

.user-chip:hover {
  background: #f1f5f9;
}

.user-meta {
  display: flex;
  flex-direction: column;
  line-height: 1.25;
}

.user-meta strong {
  font-size: 13px;
  color: #1f2d3d;
}

.user-meta span {
  font-size: 11px;
  color: #94a3b8;
}

.arrow {
  color: #94a3b8;
  font-size: 12px;
}
</style>
