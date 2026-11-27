<template>
  <el-container class="app-shell">
    <el-aside :width="collapsed ? '68px' : '232px'" class="app-aside">
      <SidebarMenu :collapsed="collapsed" />
    </el-aside>

    <el-container class="app-body">
      <el-header class="app-header" height="60px">
        <AppHeader :collapsed="collapsed" @toggle="collapsed = !collapsed" />
      </el-header>

      <el-main class="app-main">
        <router-view v-slot="{ Component }">
          <transition name="fade-slide" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref } from 'vue'
import SidebarMenu from './SidebarMenu.vue'
import AppHeader from './AppHeader.vue'

const collapsed = ref(false)
</script>

<style scoped>
.app-shell {
  height: 100vh;
  overflow: hidden;
}

.app-aside {
  background: var(--sidebar-bg);
  color: var(--sidebar-text);
  transition: width 0.2s ease;
  overflow: hidden;
}

.app-body {
  min-width: 0;
}

.app-header {
  padding: 0;
  background: #fff;
  border-bottom: 1px solid var(--border-soft);
  z-index: 10;
}

.app-main {
  padding: 0;
  overflow: auto;
  background: var(--page-bg);
}
</style>

<style>
.fade-slide-enter-active,
.fade-slide-leave-active {
  transition: opacity 0.16s ease, transform 0.16s ease;
}

.fade-slide-enter-from {
  opacity: 0;
  transform: translateY(6px);
}

.fade-slide-leave-to {
  opacity: 0;
  transform: translateY(-4px);
}
</style>
