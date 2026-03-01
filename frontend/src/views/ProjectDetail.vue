<template>
  <div class="project-detail-container">
    <el-card v-loading="loading">
      <template #header>
        <div class="card-header">
          <div>
            <h1>{{ project?.name }}</h1>
            <p class="project-meta">
              <el-tag :type="project?.project_type === 'public' ? 'success' : ''" size="small">
                {{ project?.project_type === 'public' ? '公开项目' : '私有项目' }}
              </el-tag>
              <el-tag :type="getStatusType(project?.status)" size="small" style="margin-left: 8px">
                {{ getStatusText(project?.status) }}
              </el-tag>
            </p>
          </div>
          <el-button @click="$router.back()">返回</el-button>
        </div>
      </template>

      <el-descriptions :column="2" border>
        <el-descriptions-item label="项目标识">{{ project?.slug }}</el-descriptions-item>
        <el-descriptions-item label="可见性">
          <el-tag size="small">{{ project?.visibility === 'global' ? '全局可见' : '私有可见' }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间" :span="2">{{ formatDate(project?.created_at) }}</el-descriptions-item>
        <el-descriptions-item label="项目描述" :span="2">
          {{ project?.description || '暂无描述' }}
        </el-descriptions-item>
      </el-descriptions>

      <el-divider />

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
.project-detail-container {
  max-width: 1200px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
}

.card-header h1 {
  font-size: 24px;
  color: #303133;
  margin: 0 0 12px 0;
}

.project-meta {
  display: flex;
  align-items: center;
  gap: 8px;
}

.policy-content {
  line-height: 1.8;
  color: #606266;
}

.policy-content pre {
  white-space: pre-wrap;
  word-wrap: break-word;
  font-family: inherit;
}
</style>
