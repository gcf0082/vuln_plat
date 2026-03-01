<template>
  <div class="profile-container">
    <el-card>
      <template #header>
        <h1>个人中心</h1>
      </template>

      <el-descriptions :column="1" border>
        <el-descriptions-item label="用户名">{{ user?.username }}</el-descriptions-item>
        <el-descriptions-item label="邮箱">{{ user?.email }}</el-descriptions-item>
        <el-descriptions-item label="角色">
          <el-tag :type="getRoleType(user?.role)" size="small">
            {{ getRoleText(user?.role) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="注册时间">{{ formatDate(user?.created_at) }}</el-descriptions-item>
        <el-descriptions-item label="最后登录">{{ formatDate(user?.last_login_at) }}</el-descriptions-item>
      </el-descriptions>

      <el-divider />

      <el-button type="danger" @click="handleLogout">退出登录</el-button>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()

const user = computed(() => userStore.user)

const handleLogout = () => {
  userStore.logout()
  ElMessage.success('已退出登录')
  router.push('/')
}

const formatDate = (dateStr?: string) => {
  if (!dateStr) return '-'
  return new Date(dateStr).toLocaleString('zh-CN')
}

const getRoleType = (role?: string) => {
  const typeMap: Record<string, any> = {
    super_admin: 'danger',
    admin: 'warning',
    user: ''
  }
  return typeMap[role || ''] || ''
}

const getRoleText = (role?: string) => {
  const textMap: Record<string, string> = {
    super_admin: '超级管理员',
    admin: '管理员',
    user: '普通用户'
  }
  return textMap[role || ''] || role
}
</script>

<style scoped>
.profile-container {
  max-width: 800px;
  margin: 0 auto;
}

:deep(.el-descriptions__label) {
  width: 120px;
}
</style>
