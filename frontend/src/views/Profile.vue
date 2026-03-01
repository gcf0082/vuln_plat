<template>
  <div class="page-container">
    <div class="page-header">
      <h1>个人设置</h1>
    </div>

    <el-card>
      <el-descriptions :column="1" border>
        <el-descriptions-item label="用户名">
          <el-tag type="success">Admin</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="邮箱">admin@vulnplanet.com</el-descriptions-item>
        <el-descriptions-item label="角色">
          <el-tag type="danger" size="small">超级管理员</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="说明">
          Demo 模式，默认以管理员身份登录，所有功能均可访问
        </el-descriptions-item>
      </el-descriptions>

      <el-divider />

      <el-alert
        title="Demo 模式"
        description="当前为演示模式，无需登录认证，所有功能默认可用。生产环境将添加完整的认证和权限控制。"
        type="info"
        :closable="false"
        show-icon
      />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ElMessage } from 'element-plus'

ElMessage.info('Demo 模式 - 所有功能可用')
</script>

<style scoped>
.page-header {
  margin-bottom: 20px;
}
</style>
