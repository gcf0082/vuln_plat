<template>
  <div class="home-container">
    <el-card class="stats-card">
      <template #header>
        <div class="card-header">
          <span>平台概览</span>
        </div>
      </template>
      <el-row :gutter="24">
        <el-col :span="6">
          <div class="stat-item">
            <el-icon :size="32" color="#409eff"><Document /></el-icon>
            <div class="stat-content">
              <div class="stat-value">{{ stats.total_projects || 0 }}</div>
              <div class="stat-label">项目总数</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-item">
            <el-icon :size="32" color="#67c23a"><CircleCheck /></el-icon>
            <div class="stat-content">
              <div class="stat-value">{{ stats.active_projects || 0 }}</div>
              <div class="stat-label">活跃项目</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-item">
            <el-icon :size="32" color="#e6a23c"><Warning /></el-icon>
            <div class="stat-content">
              <div class="stat-value">{{ stats.total_vulnerabilities || 0 }}</div>
              <div class="stat-label">漏洞总数</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-item">
            <el-icon :size="32" color="#f56c6c"><User /></el-icon>
            <div class="stat-content">
              <div class="stat-value">{{ stats.total_submitters || 0 }}</div>
              <div class="stat-label">安全研究员</div>
            </div>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <el-card class="recent-card">
      <template #header>
        <div class="card-header">
          <span>最近提交的漏洞</span>
          <el-button type="primary" link @click="$router.push('/vulnerabilities')">查看全部</el-button>
        </div>
      </template>
      <el-table :data="stats.recent_vulnerabilities || []" style="width: 100%">
        <el-table-column prop="title" label="漏洞标题" />
        <el-table-column prop="project_name" label="所属项目" />
        <el-table-column prop="severity" label="严重程度" width="100">
          <template #default="{ row }">
            <el-tag :type="getSeverityType(row.severity)" size="small">
              {{ getSeverityText(row.severity) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="submitted_at" label="提交时间" width="180" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { homeApi } from '@/api/home'
import { ElMessage } from 'element-plus'
import { Document, CircleCheck, Warning, User } from '@element-plus/icons-vue'
const stats = ref<any>({
  total_projects: 0,
  active_projects: 0,
  total_vulnerabilities: 0,
  total_submitters: 0,
  recent_vulnerabilities: []
})
const loading = ref(false)

const fetchStats = async () => {
  loading.value = true
  try {
    const response = await homeApi.getStats()
    stats.value = response.data?.data || {}
  } catch (error: any) {
    ElMessage.error(error.response?.data?.error?.message || '加载数据失败')
  } finally {
    loading.value = false
  }
}

const getSeverityType = (severity: string) => {
  const typeMap: Record<string, any> = {
    info: 'info',
    low: '',
    medium: 'warning',
    high: 'danger',
    critical: 'danger'
  }
  return typeMap[severity] || ''
}

const getSeverityText = (severity: string) => {
  const textMap: Record<string, string> = {
    info: '信息',
    low: '低危',
    medium: '中危',
    high: '高危',
    critical: '严重'
  }
  return textMap[severity] || severity
}

onMounted(() => {
  fetchStats()
})
</script>

<style scoped>
.home-container {
  max-width: 1400px;
  margin: 0 auto;
}

.stats-card {
  margin-bottom: 24px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px 0;
}

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 4px;
}

.recent-card {
  margin-bottom: 24px;
}
</style>
