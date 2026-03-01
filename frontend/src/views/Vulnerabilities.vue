<template>
  <div class="page-container">
    <div class="page-header">
      <h1>漏洞广场</h1>
      <el-button type="primary" @click="$router.push('/vulnerabilities/create')">
        <el-icon><Plus /></el-icon>
        提交漏洞
      </el-button>
    </div>

    <el-card>
      <div class="filter-bar">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索漏洞标题"
          clearable
          class="search-input"
          @clear="handleSearch"
        >
          <template #append>
            <el-button @click="handleSearch"><el-icon><Search /></el-icon></el-button>
          </template>
        </el-input>
        <el-select v-model="filterStatus" placeholder="漏洞状态" clearable class="filter-select" @change="handleSearch">
          <el-option label="草稿" value="DRAFT" />
          <el-option label="已提交" value="SUBMITTED" />
          <el-option label="审核中" value="TRIAGE" />
          <el-option label="已解决" value="RESOLVED" />
          <el-option label="已关闭" value="CLOSED" />
        </el-select>
        <el-select v-model="filterSeverity" placeholder="严重程度" clearable class="filter-select" @change="handleSearch">
          <el-option label="信息" value="INFO" />
          <el-option label="低危" value="LOW" />
          <el-option label="中危" value="MEDIUM" />
          <el-option label="高危" value="HIGH" />
          <el-option label="严重" value="CRITICAL" />
        </el-select>
      </div>

      <el-table 
        :data="vulnerabilityStore.vulnerabilities" 
        v-loading="vulnerabilityStore.loading" 
        style="width: 100%"
        :header-cell-style="{ background: '#fafafa', color: '#303133' }"
      >
        <el-table-column prop="title" label="漏洞标题" min-width="250" show-overflow-tooltip>
          <template #default="{ row }">
            <router-link :to="`/vulnerabilities/${row.id}`" class="vuln-link">{{ row.title }}</router-link>
          </template>
        </el-table-column>
        <el-table-column prop="project_name" label="所属项目" width="150" />
        <el-table-column prop="vulnerability_type" label="类型" width="140" />
        <el-table-column prop="severity" label="严重程度" width="100">
          <template #default="{ row }">
            <el-tag :type="getSeverityType(row.severity)" size="small">
              {{ getSeverityText(row.severity) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="cvss_score" label="CVSS" width="80" />
        <el-table-column prop="submitted_at" label="提交时间" width="160" />
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="$router.push(`/vulnerabilities/${row.id}`)">查看</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :total="pagination.total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { useVulnerabilityStore } from '@/stores/vulnerability'
import { Plus, Search } from '@element-plus/icons-vue'

const vulnerabilityStore = useVulnerabilityStore()

const searchKeyword = ref('')
const filterStatus = ref('')
const filterSeverity = ref('')

const pagination = reactive({
  page: 0,
  size: 20,
  total: 0
})

const currentPage = computed({
  get: () => pagination.page + 1,
  set: (val: number) => { pagination.page = val - 1 }
})

const pageSize = computed({
  get: () => pagination.size,
  set: (val: number) => { pagination.size = val }
})

const fetchVulnerabilities = async () => {
  try {
    const params: any = {
      page: pagination.page,
      size: pagination.size
    }
    if (filterStatus.value) params.status = filterStatus.value
    if (filterSeverity.value) params.severity = filterSeverity.value
    if (searchKeyword.value) params.search = searchKeyword.value

    const data = await vulnerabilityStore.fetchVulnerabilities(params)
    if (data) {
      pagination.total = data.total || 0
    }
  } catch (error) {
    ElMessage.error('加载漏洞列表失败')
  }
}

const handleSearch = () => {
  pagination.page = 0
  fetchVulnerabilities()
}

const handleSizeChange = () => {
  pagination.page = 0
  fetchVulnerabilities()
}

const handlePageChange = (page: number) => {
  pagination.page = page - 1
  fetchVulnerabilities()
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

const getStatusType = (status: string) => {
  const typeMap: Record<string, any> = {
    DRAFT: 'info',
    SUBMITTED: '',
    TRIAGE: 'warning',
    RESOLVED: 'success',
    CLOSED: 'info'
  }
  return typeMap[status] || ''
}

const getStatusText = (status: string) => {
  const textMap: Record<string, string> = {
    DRAFT: '草稿',
    SUBMITTED: '已提交',
    TRIAGE: '审核中',
    RESOLVED: '已解决',
    CLOSED: '已关闭'
  }
  return textMap[status] || status
}

onMounted(() => {
  fetchVulnerabilities()
})
</script>

<style scoped>
.page-header {
  margin-bottom: 20px;
}

.filter-bar {
  margin-bottom: 16px;
}

.search-input {
  width: 300px;
}

.filter-select {
  width: 150px;
}

.vuln-link {
  color: #409eff;
  font-weight: 500;
  text-decoration: none;
}

.vuln-link:hover {
  text-decoration: underline;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

@media (max-width: 768px) {
  .search-input {
    width: 100%;
  }
  
  .filter-select {
    width: 100%;
  }
}
</style>
