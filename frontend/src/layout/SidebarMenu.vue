<template>
  <div class="sidebar">
    <div class="brand" :class="{ mini: collapsed }">
      <div class="brand-mark">训</div>
      <div v-if="!collapsed" class="brand-text">
        <strong>企业培训</strong>
        <span>管理端</span>
      </div>
    </div>

    <el-menu
      class="side-menu"
      :default-active="activeMenu"
      :collapse="collapsed"
      :collapse-transition="false"
      background-color="transparent"
      text-color="#b8c5d6"
      active-text-color="#ffffff"
      router
    >
      <template v-for="group in menuGroups" :key="group.title">
        <div v-if="!collapsed" class="menu-group-title">{{ group.title }}</div>
        <el-menu-item v-for="item in group.items" :key="item.path" :index="item.path">
          <el-icon><component :is="item.icon" /></el-icon>
          <template #title>
            <span class="menu-title">{{ item.title }}</span>
          </template>
        </el-menu-item>
      </template>
    </el-menu>

    <div v-if="!collapsed" class="sidebar-foot">
      <span class="dot" />
      <span>系统运行中</span>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'

defineProps({
  collapsed: { type: Boolean, default: false }
})

const route = useRoute()

const activeMenu = computed(() => route.meta.activeMenu || route.path)

const menuGroups = [
  {
    title: '总览',
    items: [{ path: '/dashboard', title: '首页看板', icon: 'Odometer' }]
  },
  {
    title: '教学管理',
    items: [
      { path: '/course', title: '课程管理', icon: 'Reading' },
      { path: '/course-type', title: '课程分类', icon: 'Files' },
      { path: '/progress', title: '学习进度', icon: 'TrendCharts' },
      { path: '/practice', title: '实践管理', icon: 'Compass' }
    ]
  },
  {
    title: '组织管理',
    items: [
      { path: '/class', title: '班级管理', icon: 'OfficeBuilding' },
      { path: '/students', title: '学生管理', icon: 'User' },
      { path: '/teachers', title: '教师管理', icon: 'Avatar' }
    ]
  },
  {
    title: '内容与互动',
    items: [
      { path: '/information', title: '资讯管理', icon: 'Document' },
      { path: '/comments', title: '评论管理', icon: 'ChatLineSquare' },
      { path: '/topic', title: '话题问答', icon: 'ChatDotRound' },
      { path: '/appraise', title: '课程评价', icon: 'Star' },
      { path: '/student-order', title: '学生订单', icon: 'Tickets' },
      { path: '/violations', title: '内容风控', icon: 'WarningFilled' }
    ]
  },
  {
    title: '账号',
    items: [{ path: '/profile', title: '个人中心', icon: 'Setting' }]
  }
]
</script>

<style scoped>
.sidebar {
  height: 100%;
  display: flex;
  flex-direction: column;
  background: var(--sidebar-bg);
}

.brand {
  height: 60px;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 0 18px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
  flex: 0 0 auto;
}

.brand.mini {
  justify-content: center;
  padding: 0;
}

.brand-mark {
  width: 34px;
  height: 34px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-weight: 700;
  font-size: 16px;
  background: linear-gradient(135deg, #2563eb, #60a5fa);
  box-shadow: 0 6px 16px -8px rgba(37, 99, 235, 0.9);
  flex: 0 0 auto;
}

.brand-text {
  display: flex;
  flex-direction: column;
  line-height: 1.25;
  min-width: 0;
}

.brand-text strong {
  color: #f8fafc;
  font-size: 14px;
  letter-spacing: 0.5px;
  white-space: nowrap;
}

.brand-text span {
  color: #7f93ad;
  font-size: 11px;
  white-space: nowrap;
}

.side-menu {
  flex: 1 1 auto;
  border-right: none;
  padding: 8px 10px 16px;
  overflow-y: auto;
  overflow-x: hidden;
}

.menu-group-title {
  padding: 14px 12px 6px;
  font-size: 11px;
  letter-spacing: 1px;
  color: #64748b;
  text-transform: uppercase;
}

.menu-title {
  font-size: 13px;
}

:deep(.el-menu-item) {
  height: 42px;
  line-height: 42px;
  border-radius: 8px;
  margin: 3px 0;
  padding-left: 12px !important;
}

:deep(.el-menu-item:hover) {
  background: rgba(255, 255, 255, 0.06) !important;
}

:deep(.el-menu-item.is-active) {
  background: linear-gradient(90deg, rgba(37, 99, 235, 0.95), rgba(37, 99, 235, 0.7)) !important;
  box-shadow: 0 8px 18px -12px rgba(37, 99, 235, 0.95);
}

:deep(.el-menu--collapse .el-menu-item) {
  padding-left: 20px !important;
}

.sidebar-foot {
  flex: 0 0 auto;
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 20px 16px;
  color: #64748b;
  font-size: 11px;
  border-top: 1px solid rgba(255, 255, 255, 0.06);
}

.dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #22c55e;
  box-shadow: 0 0 0 3px rgba(34, 197, 94, 0.14);
}
</style>
