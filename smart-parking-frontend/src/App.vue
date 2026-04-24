<script setup>
import { computed } from 'vue'
import { RouterView, useRoute } from 'vue-router'

const route = useRoute()

const activeMenu = computed(() => {
  if (route.path.startsWith('/parking-space')) return '/parking-space'
  if (route.path.startsWith('/parking-record')) return '/parking-record'
  if (route.path.startsWith('/export')) return '/export'
  if (route.path.startsWith('/finance')) return '/finance'
  return '/dashboard'
})
</script>

<template>
  <el-container class="app-layout">
    <el-aside width="220px" class="app-aside">
      <div class="logo-box">
        <div class="logo-title">智慧停车平台</div>
        <div class="logo-subtitle">Smart Parking System</div>
      </div>

      <el-menu
        :default-active="activeMenu"
        router
        class="menu"
        background-color="#001529"
        text-color="#cbd5e1"
        active-text-color="#ffffff"
      >
        <el-menu-item index="/dashboard">系统首页</el-menu-item>
        <el-menu-item index="/parking-space">车位管理</el-menu-item>
        <el-menu-item index="/parking-record">停车记录</el-menu-item>
        <el-menu-item index="/export">导出表格</el-menu-item>
        <el-menu-item index="/finance">财务报表</el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="app-header">
        <div class="header-left">智慧停车管理平台</div>
      </el-header>

      <el-main class="app-main">
        <RouterView />
      </el-main>
    </el-container>
  </el-container>
</template>

<style scoped>
.app-layout {
  min-height: 100vh;
}

.app-aside {
  background: #001529;
  color: #fff;
}

.logo-box {
  padding: 20px 16px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}

.logo-title {
  font-size: 20px;
  font-weight: 700;
  color: #ffffff;
  line-height: 1.4;
}

.logo-subtitle {
  font-size: 12px;
  color: #94a3b8;
  margin-top: 4px;
}

.menu {
  border-right: none;
}

.app-header {
  height: 64px;
  background: #ffffff;
  border-bottom: 1px solid #e5e7eb;
  display: flex;
  align-items: center;
  justify-content: flex-start;
  padding: 0 24px;
}

.header-left {
  font-size: 18px;
  font-weight: 600;
  color: #111827;
}

.app-main {
  background: #f5f7fa;
  padding: 20px;
}
</style>