<template>
  <el-aside :width="isCollapsed ? '64px' : '264px'">
    <div class="brand" :class="{ 'brand-collapsed': isCollapsed }">
      <el-image class="brand-logo" :src="robotImg" alt="logo" />
      <div v-if="!isCollapsed" class="info-card">
        <h1 class="brand-title">心理健康AI助手</h1>
        <p class="brand-subtitle">管理后台</p>
      </div>
    </div>
    <el-menu
      :collapse="isCollapsed"
      :collapse-transition="false"
      :default-active="activePath"
      router
      class="sidebar-menu"
    >
      <el-menu-item
        v-for="item in menuItems"
        :key="item.path"
        :index="item.path"
      >
        <el-icon><component :is="item.meta.icon" /></el-icon>
        <template #title>
          <span>{{ item.meta.title }}</span>
        </template>
      </el-menu-item>
    </el-menu>
  </el-aside>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useAdminStore } from '@/stores/admin'

// ✅ 关键：在 setup 顶层实例化一次 store，后续复用这个实例
const adminStore = useAdminStore()
const router = useRouter()
const route = useRoute()

const robotImg = new URL('../assets/images/机器人.png', import.meta.url).href

// ✅ 直接读 adminStore.isCollapsed（store 导出的就是这个名）
const isCollapsed = computed(() => adminStore.isCollapsed)

// 找到 /back 父路由的 children（过滤掉 redirect 路由）
const menuItems = computed(() => {
  const backRoute = router.options.routes.find(r => r.path === '/back')
  return (backRoute?.children || [])
    .filter(item => !item.redirect && item.meta?.title)
    .map(item => ({
      ...item,
      path: `/back/${item.path}`,
    }))
})

// 当前激活的菜单 = 当前完整路径
const activePath = computed(() => route.path)
</script>

<style scoped>
.sidebar-menu {
  height: calc(100vh - 80px);
  border-right: none;
}
.brand {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 10px 0;
  background-color: #f9f9f9;
  border-bottom: 1px solid #fffffffd;
  min-height: 80px;
  box-sizing: border-box;
}
.brand.brand-collapsed {
  padding: 10px;
}
/* logo 默认样式 */
.brand-logo {
  width: 50px;
  height: 50px;
  margin-right: 10px;
  flex-shrink: 0;          /* 不允许被 flex 压缩 */
}
.brand-logo :deep(img),
.brand-logo :deep(.el-image__inner) {
  width: 100% !important;
  height: 100% !important;
  object-fit: contain;     /* 保持比例，不变形 */
}
/* 折叠时 logo 缩小一点，居中显示 */
.brand-collapsed .brand-logo {
  width: 36px;
  height: 36px;
  margin-right: 0;
}
.brand .info-card {
  display: flex;
  flex-direction: column;
}
.brand .brand-title {
  font-size: 20px;
  font-weight: bold;
  margin: 0 0 5px 0;
  color: #303133;
}
.brand .brand-subtitle {
  font-size: 14px;
  font-weight: normal;
  color: #303133;
  margin: 0;
}
</style>
