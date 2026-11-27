<template>
  <div class="student-shell">
    <header class="s-header">
      <div class="s-header-inner">
        <router-link to="/student/home" class="s-brand">
          <div class="mark">训</div>
          <div class="brand-copy">
            <strong>企业培训</strong>
            <span>学员中心</span>
          </div>
        </router-link>

        <nav class="s-nav">
          <router-link
            v-for="item in navItems"
            :key="item.path"
            :to="item.path"
            class="nav-link"
            :class="{ active: isActive(item) }"
          >
            {{ item.label }}
          </router-link>
        </nav>

        <div class="s-actions">
          <el-badge :value="cartCount" :hidden="!cartCount" :max="99">
            <el-button text class="icon-btn" @click="router.push('/student/cart')">
              <el-icon :size="18"><ShoppingCart /></el-icon>
              <span class="icon-text">购物车</span>
            </el-button>
          </el-badge>

          <div class="points-chip">
            <el-icon><Coin /></el-icon>
            <span>{{ profile ? profile.stuScore ?? 0 : 0 }} 积分</span>
          </div>

          <el-dropdown trigger="click" @command="handleCommand">
            <div class="user-chip">
              <el-avatar :size="30" class="user-avatar" :src="profile && profile.pic ? profile.pic : undefined">
                {{ profile && profile.stuName ? profile.stuName.slice(0, 1) : '学' }}
              </el-avatar>
              <span class="user-name">{{ profile ? profile.stuName : '学员' }}</span>
              <el-icon class="arrow"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="orders">我的订单</el-dropdown-item>
                <el-dropdown-item command="messages">消息中心</el-dropdown-item>
                <el-dropdown-item command="score">积分中心</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </header>

    <main class="s-main">
      <router-view v-slot="{ Component }">
        <transition name="s-fade" mode="out-in">
          <component :is="Component" />
        </transition>
      </router-view>
    </main>

    <footer class="s-footer">
      <div class="s-footer-inner">
        <span>企业内部培训管理系统 · 学员中心</span>
        <span>Vue 3 + Element Plus</span>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { useStudentStore } from '@/stores/student'
import { getStudentToken } from '@/utils/studentAuth'

const route = useRoute()
const router = useRouter()
const store = useStudentStore()

const profile = computed(() => store.state.profile)
const cartCount = computed(() => store.state.cartCount)

const navItems = [
  { path: '/student/home', label: '课程商城', match: ['/student/home', '/student/course'] },
  { path: '/student/my-courses', label: '我的课程', match: ['/student/my-courses'] },
  { path: '/student/information', label: '资讯', match: ['/student/information'] },
  { path: '/student/topic', label: '话题社区', match: ['/student/topic'] },
  { path: '/student/orders', label: '我的订单', match: ['/student/orders'] },
  { path: '/student/messages', label: '消息', match: ['/student/messages'] },
  { path: '/student/score', label: '积分', match: ['/student/score'] },
  { path: '/student/profile', label: '个人中心', match: ['/student/profile'] }
]

function isActive(item) {
  return item.match.some((prefix) => route.path.startsWith(prefix))
}

async function handleCommand(command) {
  if (command === 'profile') {
    router.push('/student/profile')
    return
  }
  if (command === 'orders') {
    router.push('/student/orders')
    return
  }
  if (command === 'messages') {
    router.push('/student/messages')
    return
  }
  if (command === 'score') {
    router.push('/student/score')
    return
  }
  if (command === 'logout') {
    try {
      await ElMessageBox.confirm('确定退出学员中心吗？', '退出登录', {
        type: 'warning',
        confirmButtonText: '退出',
        cancelButtonText: '取消'
      })
      store.logout()
      router.replace('/student/login')
    } catch (e) {
      // 用户取消
    }
  }
}

onMounted(async () => {
  if (!getStudentToken()) {
    router.replace('/student/login')
    return
  }
  await store.init()
})
</script>

<style scoped>
.student-shell {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f5f7fa;
}

.s-header {
  position: sticky;
  top: 0;
  z-index: 30;
  background: rgba(255, 255, 255, 0.96);
  backdrop-filter: blur(10px);
  border-bottom: 1px solid var(--border-soft);
}

.s-header-inner {
  max-width: 1200px;
  margin: 0 auto;
  height: 64px;
  padding: 0 20px;
  display: flex;
  align-items: center;
  gap: 28px;
}

.s-brand {
  display: flex;
  align-items: center;
  gap: 10px;
  flex: 0 0 auto;
}

.mark {
  width: 36px;
  height: 36px;
  border-radius: 11px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-weight: 700;
  background: linear-gradient(135deg, #2563eb, #38bdf8);
  box-shadow: 0 8px 18px -10px rgba(37, 99, 235, 0.9);
}

.brand-copy {
  display: flex;
  flex-direction: column;
  line-height: 1.2;
}

.brand-copy strong {
  font-size: 14px;
  color: #1f2d3d;
  letter-spacing: 0.5px;
}

.brand-copy span {
  font-size: 11px;
  color: #94a3b8;
}

.s-nav {
  display: flex;
  align-items: center;
  gap: 4px;
  flex: 1 1 auto;
  min-width: 0;
}

.nav-link {
  padding: 8px 14px;
  border-radius: 8px;
  font-size: 13px;
  color: #64748b;
  white-space: nowrap;
  transition: background 0.16s ease, color 0.16s ease;
}

.nav-link:hover {
  background: #f1f5f9;
  color: #1f2d3d;
}

.nav-link.active {
  background: #eff6ff;
  color: #2563eb;
  font-weight: 500;
}

.s-actions {
  display: flex;
  align-items: center;
  gap: 12px;
  flex: 0 0 auto;
}

.icon-btn {
  color: #64748b;
  padding: 6px 8px;
}

.icon-text {
  margin-left: 4px;
  font-size: 13px;
}

.points-chip {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 4px 10px;
  border-radius: 999px;
  background: #fffbeb;
  border: 1px solid #fde68a;
  color: #b45309;
  font-size: 12px;
  white-space: nowrap;
}

.user-chip {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 4px 8px 4px 4px;
  border-radius: 999px;
  cursor: pointer;
  transition: background 0.16s ease;
}

.user-chip:hover {
  background: #f1f5f9;
}

.user-avatar {
  background: linear-gradient(135deg, #2563eb, #38bdf8);
  color: #fff;
  font-size: 12px;
}

.user-name {
  font-size: 13px;
  color: #1f2d3d;
  max-width: 80px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.arrow {
  font-size: 12px;
  color: #94a3b8;
}

.s-main {
  flex: 1 1 auto;
  width: 100%;
}

.s-footer {
  background: #fff;
  border-top: 1px solid var(--border-soft);
}

.s-footer-inner {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  flex-wrap: wrap;
  color: #94a3b8;
  font-size: 12px;
}

@media (max-width: 900px) {
  .s-header-inner {
    gap: 12px;
    padding: 0 12px;
  }

  .brand-copy,
  .icon-text {
    display: none;
  }

  .s-nav {
    overflow-x: auto;
  }

  .nav-link {
    padding: 8px 10px;
  }

  .points-chip {
    display: none;
  }
}
</style>

<style>
.s-fade-enter-active,
.s-fade-leave-active {
  transition: opacity 0.16s ease, transform 0.16s ease;
}

.s-fade-enter-from {
  opacity: 0;
  transform: translateY(6px);
}

.s-fade-leave-to {
  opacity: 0;
  transform: translateY(-4px);
}
</style>
