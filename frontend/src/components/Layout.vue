<template>
  <el-container class="layout-container">
    <el-aside :width="isCollapsed ? '64px' : '220px'" class="layout-aside">
      <div class="logo-wrapper" @click="$router.push('/')">
        <el-icon :size="32" color="#409eff"><Coordinate /></el-icon>
        <span v-show="!isCollapsed" class="logo-text">漏洞星球</span>
      </div>
      
      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapsed"
        :router="true"
        class="side-menu"
        background-color="#001529"
        text-color="rgba(255,255,255,0.65)"
        active-text-color="#409eff"
      >
        <el-sub-menu index="home">
          <template #title>
            <el-icon><HomeFilled /></el-icon>
            <span>首页</span>
          </template>
          <el-menu-item index="/">平台首页</el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="project">
          <template #title>
            <el-icon><Folder /></el-icon>
            <span>项目管理</span>
          </template>
          <el-menu-item index="/projects">项目列表</el-menu-item>
          <el-menu-item index="/projects/create" v-if="userStore.isAdmin">创建项目</el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="vulnerability">
          <template #title>
            <el-icon><WarningFilled /></el-icon>
            <span>漏洞管理</span>
          </template>
          <el-menu-item index="/vulnerabilities">漏洞广场</el-menu-item>
          <el-menu-item index="/vulnerabilities/create">提交漏洞</el-menu-item>
          <el-menu-item index="/my-vulnerabilities">我的漏洞</el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="review" v-if="userStore.isAdmin">
          <template #title>
            <el-icon><DocumentChecked /></el-icon>
            <span>审核管理</span>
          </template>
          <el-menu-item index="/reviews">漏洞审核</el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="user">
          <template #title>
            <el-icon><User /></el-icon>
            <span>个人中心</span>
          </template>
          <el-menu-item index="/profile">个人设置</el-menu-item>
        </el-sub-menu>
      </el-menu>
    </el-aside>

    <el-container class="main-container">
      <el-header class="layout-header">
        <div class="header-left">
          <el-icon :size="20" class="collapse-btn" @click="toggleCollapse">
            <component :is="isCollapsed ? 'Expand' : 'Fold'" />
          </el-icon>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-for="item in breadcrumbs" :key="item.path">
              {{ item.title }}
            </el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <span class="user-dropdown">
              <el-avatar :size="36" :icon="UserFilled" />
              <span class="username">{{ userStore.user?.username || '未登录' }}</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>个人中心
                </el-dropdown-item>
                <el-dropdown-item divided command="logout">
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="layout-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import {
  Coordinate,
  HomeFilled,
  Folder,
  WarningFilled,
  DocumentChecked,
  User,
  UserFilled,
  Expand,
  Fold,
  ArrowDown,
  SwitchButton
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const isCollapsed = ref(false)
const activeMenu = computed(() => route.path)

interface BreadcrumbItem {
  path: string
  title: string
}

const breadcrumbs = computed<BreadcrumbItem[]>(() => {
  const path = route.path
  if (path === '/') return []
  
  const segments = path.split('/').filter(Boolean)
  const items: BreadcrumbItem[] = []
  let currentPath = ''
  
  const titleMap: Record<string, string> = {
    'projects': '项目',
    'vulnerabilities': '漏洞',
    'reviews': '审核',
    'profile': '个人中心',
    'my-vulnerabilities': '我的漏洞',
    'create': '创建'
  }
  
  for (const segment of segments) {
    currentPath += `/${segment}`
    const title = titleMap[segment] || segment
    if (!isNaN(Number(segment))) continue
    items.push({ path: currentPath, title })
  }
  
  return items
})

const toggleCollapse = () => {
  isCollapsed.value = !isCollapsed.value
}

const handleCommand = (command: string) => {
  if (command === 'logout') {
    userStore.logout()
    ElMessage.success('已退出登录')
    router.push('/login')
  } else if (command === 'profile') {
    router.push('/profile')
  }
}

watch(() => route.path, () => {
  if (window.innerWidth < 768) {
    isCollapsed.value = true
  }
}, { immediate: true })
</script>

<style scoped>
.layout-container {
  min-height: 100vh;
}

.layout-aside {
  background: #001529;
  transition: width 0.3s;
  overflow: hidden;
}

.logo-wrapper {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  cursor: pointer;
  border-bottom: 1px solid rgba(255,255,255,0.1);
  transition: all 0.3s;
}

.logo-wrapper:hover {
  background: rgba(64,158,255,0.1);
}

.logo-text {
  font-size: 18px;
  font-weight: bold;
  color: #fff;
  white-space: nowrap;
}

.side-menu {
  border-right: none;
}

.side-menu:not(.el-menu--collapse) {
  width: 220px;
}

.main-container {
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.layout-header {
  background: #fff;
  box-shadow: 0 1px 4px rgba(0,0,0,0.08);
  padding: 0 20px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 60px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.collapse-btn {
  cursor: pointer;
  padding: 8px;
  border-radius: 4px;
  transition: background 0.3s;
}

.collapse-btn:hover {
  background: #f5f5f5;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-dropdown {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 8px 12px;
  border-radius: 4px;
  transition: background 0.3s;
}

.user-dropdown:hover {
  background: #f5f5f5;
}

.username {
  font-size: 14px;
  color: #303133;
}

.layout-main {
  background: #f0f2f5;
  padding: 16px 20px;
  overflow-y: auto;
  max-height: calc(100vh - 60px);
}

@media (max-width: 768px) {
  .layout-aside {
    position: fixed;
    z-index: 1000;
    height: 100vh;
  }
  
  .logo-text {
    display: none;
  }
}
</style>
