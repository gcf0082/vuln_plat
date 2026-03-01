<template>
  <div class="page-container">
    <div class="page-header">
      <h1>平台首页</h1>
    </div>

    <div class="stats-grid">
      <el-card class="stat-card" shadow="hover">
        <div class="stat-content">
          <div class="stat-icon" style="background: rgba(64,158,255,0.1)">
            <el-icon :size="32" color="#409eff"><Folder /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.total_projects || 0 }}</div>
            <div class="stat-label">项目总数</div>
          </div>
        </div>
      </el-card>

      <el-card class="stat-card" shadow="hover">
        <div class="stat-content">
          <div class="stat-icon" style="background: rgba(103,194,58,0.1)">
            <el-icon :size="32" color="#67c23a"><CircleCheck /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.active_projects || 0 }}</div>
            <div class="stat-label">活跃项目</div>
          </div>
        </div>
      </el-card>

      <el-card class="stat-card" shadow="hover">
        <div class="stat-content">
          <div class="stat-icon" style="background: rgba(230,162,60,0.1)">
            <el-icon :size="32" color="#e6a23c"><WarningFilled /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.total_vulnerabilities || 0 }}</div>
            <div class="stat-label">漏洞总数</div>
          </div>
        </div>
      </el-card>

      <el-card class="stat-card" shadow="hover">
        <div class="stat-content">
          <div class="stat-icon" style="background: rgba(245,108,108,0.1)">
            <el-icon :size="32" color="#f56c6c"><User /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.total_submitters || 0 }}</div>
            <div class="stat-label">安全研究员</div>
          </div>
        </div>
      </el-card>
    </div>

    <el-row :gutter="20">
      <el-col :xs="24" :sm="24" :md="16" :lg="16" :xl="16">
        <el-card class="content-card">
          <template #header>
            <div class="card-header">
              <span>最近提交的漏洞</span>
              <el-button type="primary" link @click="$router.push('/vulnerabilities')">查看全部</el-button>
            </div>
          </template>
          <el-table :data="stats.recent_vulnerabilities || []" style="width: 100%" :height="400" @row-click="handleRowClick">
            <el-table-column prop="title" label="漏洞标题" min-width="180" show-overflow-tooltip />
            <el-table-column prop="vulnerability_type" label="漏洞类型" width="120" />
            <el-table-column prop="project_name" label="所属项目" width="140" />
            <el-table-column prop="severity" label="严重程度" width="100">
              <template #default="{ row }">
                <el-tag :type="getSeverityType(row.severity)" size="small">
                  {{ getSeverityText(row.severity) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="submitted_at" label="提交时间" width="160">
              <template #default="{ row }">
                {{ formatDateTime(row.submitted_at) }}
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="24" :md="8" :lg="8" :xl="8">
        <el-card class="content-card">
          <template #header>
            <span>快速入口</span>
          </template>
          <div class="quick-links">
            <el-button @click="$router.push('/vulnerabilities/create')" type="primary" :icon="Plus" style="width: 100%; margin-bottom: 12px">
              提交漏洞
            </el-button>
            <el-button @click="$router.push('/projects')" :icon="Folder" style="width: 100%; margin-bottom: 12px">
              浏览项目
            </el-button>
            <el-button @click="$router.push('/my-vulnerabilities')" :icon="Document" style="width: 100%; margin-bottom: 12px">
              我的漏洞
            </el-button>
            <el-button @click="$router.push('/reviews')" :icon="DocumentChecked" style="width: 100%">
              漏洞审核
            </el-button>
          </div>
        </el-card>

        <el-card class="content-card">
          <template #header>
            <span>漏洞统计</span>
          </template>
          <div class="severity-stats">
            <div class="severity-item">
              <el-tag type="danger" size="small">严重</el-tag>
              <span class="severity-count">{{ stats.severity_critical || 0 }}</span>
            </div>
            <div class="severity-item">
              <el-tag type="warning" size="small">高危</el-tag>
              <span class="severity-count">{{ stats.severity_high || 0 }}</span>
            </div>
            <div class="severity-item">
              <el-tag size="small">中危</el-tag>
              <span class="severity-count">{{ stats.severity_medium || 0 }}</span>
            </div>
            <div class="severity-item">
              <el-tag type="info" size="small">低危</el-tag>
              <span class="severity-count">{{ stats.severity_low || 0 }}</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { homeApi } from '@/api/home'
import { ElMessage } from 'element-plus'
import { Folder, CircleCheck, WarningFilled, User, Plus, Document, DocumentChecked } from '@element-plus/icons-vue'

const stats = ref<any>({
  total_projects: 0,
  active_projects: 0,
  total_vulnerabilities: 0,
  total_submitters: 0,
  recent_vulnerabilities: [],
  severity_critical: 0,
  severity_high: 0,
  severity_medium: 0,
  severity_low: 0
})

const router = useRouter()

const fetchStats = async () => {
  try {
    const response = await homeApi.getStats()
    stats.value = response.data?.data || {}
  } catch (error: any) {
    ElMessage.error(error.response?.data?.error?.message || '加载数据失败')
  }
}

const getSeverityType = (severity: string) => {
  const typeMap: Record<string, any> = {
    INFO: 'info',
    LOW: '',
    MEDIUM: 'warning',
    HIGH: 'danger',
    CRITICAL: 'danger'
  }
  return typeMap[severity] || ''
}

const getSeverityText = (severity: string) => {
  const textMap: Record<string, string> = {
    INFO: '信息',
    LOW: '低危',
    MEDIUM: '中危',
    HIGH: '高危',
    CRITICAL: '严重'
  }
  return textMap[severity] || severity
}

const formatDateTime = (dateTime: string) => {
  if (!dateTime) return ''
  try {
    const date = new Date(dateTime)
    return date.toLocaleString('zh-CN', {
      year: 'numeric',
      month: '2-digit',
      day: '2-digit',
      hour: '2-digit',
      minute: '2-digit'
    })
  } catch {
    return dateTime
  }
}

const handleRowClick = (row: any) => {
  if (row.id) {
    router.push(`/vulnerability/${row.id}`)
  }
}

onMounted(() => {
  fetchStats()
})
</script>

<style scoped>
.page-header {
  margin-bottom: 24px;
}

.page-header h1 {
  font-size: 28px;
  font-weight: 600;
  color: #303133;
}

.stat-card {
  transition: transform 0.3s;
}

.stat-card:hover {
  transform: translateY(-4px);
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 16px;
}

.stat-icon {
  width: 64px;
  height: 64px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 32px;
  font-weight: bold;
  color: #303133;
  line-height: 1;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 8px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.quick-links {
  display: flex;
  flex-direction: column;
}

.severity-stats {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.severity-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 0;
  border-bottom: 1px solid #f0f0f0;
}

.severity-item:last-child {
  border-bottom: none;
}

.severity-count {
  font-size: 18px;
  font-weight: bold;
  color: #303133;
}

@media (max-width: 768px) {
  .stat-value {
    font-size: 24px;
  }
  
  .stat-icon {
    width: 48px;
    height: 48px;
  }
}
</style>
