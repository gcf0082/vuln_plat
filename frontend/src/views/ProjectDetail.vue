<template>
  <div class="page-container">
    <div class="page-header">
      <h1></h1>
      <el-button @click="$router.back()">返回</el-button>
    </div>

    <el-card v-loading="loading">
      <template #header>
        <div class="card-header">
          <div>
            <h2>{{ project?.name }}</h2>
            <p class="project-meta">
              <el-tag :type="project?.project_type === 'public' ? 'success' : ''" size="small">
                {{ project?.project_type === 'public' ? '公开项目' : '私有项目' }}
              </el-tag>
              <el-tag :type="getStatusType(project?.status)" size="small" style="margin-left: 8px">
                {{ getStatusText(project?.status) }}
              </el-tag>
            </p>
          </div>
        </div>
      </template>

      <el-row :gutter="20">
        <el-col :xs="24" :sm="24" :md="16" :lg="16" :xl="16">
          <el-descriptions :column="1" border>
            <el-descriptions-item label="项目标识">{{ project?.slug }}</el-descriptions-item>
            <el-descriptions-item label="可见性">
              <el-tag size="small">{{ project?.visibility === 'global' ? '全局可见' : '私有可见' }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="创建时间">{{ formatDate(project?.created_at) }}</el-descriptions-item>
            <el-descriptions-item label="项目描述">
              <div class="description-content">{{ project?.description || '暂无描述' }}</div>
            </el-descriptions-item>
          </el-descriptions>
        </el-col>

        <el-col :xs="24" :sm="24" :md="8" :lg="8" :xl="8">
          <el-card class="info-card">
            <template #header>
              <span>项目信息</span>
            </template>
            <div class="info-list">
              <div class="info-item">
                <span class="info-label">类型</span>
                <span class="info-value">{{ project?.project_type === 'public' ? '公开' : '私有' }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">状态</span>
                <el-tag :type="getStatusType(project?.status)" size="small">
                  {{ getStatusText(project?.status) }}
                </el-tag>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <el-tabs>
        <el-tab-pane label="披露政策">
          <div class="policy-content">
            {{ project?.disclosure_policy || '暂无披露政策' }}
          </div>
        </el-tab-pane>
        <el-tab-pane label="项目规则">
          <div class="policy-content">
            <pre>{{ project?.rules || '暂无规则' }}</pre>
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { projectApi } from '@/api/project'
import { ElMessage } from 'element-plus'
import type { Project } from '@/types/project'

const route = useRoute()
const project = ref<Project | null>(null)
const loading = ref(false)

const fetchProject = async () => {
  loading.value = true
  try {
    const response = await projectApi.getById(Number(route.params.id))
    project.value = response.data?.data || null
  } catch (error: any) {
    ElMessage.error(error.response?.data?.error?.message || '加载项目详情失败')
  } finally {
    loading.value = false
  }
}

const formatDate = (dateStr?: string) => {
  if (!dateStr) return '-'
  return new Date(dateStr).toLocaleString('zh-CN')
}

const getStatusType = (status?: string) => {
  const typeMap: Record<string, any> = {
    draft: 'info',
    active: 'success',
    paused: 'warning',
    archived: 'info'
  }
  return typeMap[status || ''] || ''
}

const getStatusText = (status?: string) => {
  const textMap: Record<string, string> = {
    draft: '草稿',
    active: '进行中',
    paused: '已暂停',
    archived: '已归档'
  }
  return textMap[status || ''] || ''
}

onMounted(() => {
  fetchProject()
})
</script>

<style scoped>
.page-header {
  margin-bottom: 20px;
}

.card-header h2 {
  font-size: 24px;
  color: #303133;
  margin: 0 0 12px 0;
}

.project-meta {
  display: flex;
  align-items: center;
  gap: 8px;
}

.description-content {
  line-height: 1.8;
  color: #606266;
}

.info-card {
  margin-bottom: 20px;
}

.info-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.info-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #f0f0f0;
}

.info-item:last-child {
  border-bottom: none;
}

.info-label {
  color: #909399;
  font-size: 14px;
}

.info-value {
  color: #303133;
  font-weight: 500;
}

.policy-content {
  line-height: 1.8;
  color: #606266;
  min-height: 100px;
}

.policy-content pre {
  white-space: pre-wrap;
  word-wrap: break-word;
  font-family: inherit;
  background: #fafafa;
  padding: 16px;
  border-radius: 4px;
}
</style>
