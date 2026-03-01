<template>
  <div class="my-vulnerabilities-container">
    <div class="page-header">
      <h1>我的漏洞</h1>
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
          style="width: 300px"
          @clear="handleSearch"
        >
          <template #append>
            <el-button @click="handleSearch"><el-icon><Search /></el-icon></el-button>
          </template>
        </el-input>
        <el-select v-model="filterStatus" placeholder="漏洞状态" clearable style="width: 150px" @change="handleSearch">
          <el-option label="草稿" value="DRAFT" />
          <el-option label="已提交" value="SUBMITTED" />
          <el-option label="审核中" value="TRIAGE" />
          <el-option label="已解决" value="RESOLVED" />
          <el-option label="已关闭" value="CLOSED" />
        </el-select>
      </div>

      <el-table :data="vulnerabilities" v-loading="loading" style="width: 100%">
        <el-table-column prop="title" label="漏洞标题" min-width="220">
          <template #default="{ row }">
            <router-link :to="`/vulnerabilities/${row.id}`" class="vuln-link">{{ row.title }}</router-link>
          </template>
        </el-table-column>
        <el-table-column prop="vulnerabilityType" label="漏洞类型" width="120" />
        <el-table-column prop="projectName" label="所属项目" width="150" />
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
        <el-table-column prop="cvssScore" label="CVSS" width="80" />
        <el-table-column prop="submittedAt" label="提交时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="$router.push(`/vulnerabilities/${row.id}`)">查看</el-button>
            <el-button type="primary" link @click="$router.push(`/vulnerabilities/${row.id}/edit`)" v-if="row.status === 'draft'">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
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
import { ElMessage, ElMessageBox } from 'element-plus'
import { vulnerabilityApi } from '@/api/vulnerability'
import { Plus, Search } from '@element-plus/icons-vue'
import type { Vulnerability } from '@/types/vulnerability'

const vulnerabilities = ref<Vulnerability[]>([])
const loading = ref(false)
const searchKeyword = ref('')
const filterStatus = ref('')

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
  loading.value = true
  try {
    const params: any = {
      page: pagination.page,
      size: pagination.size
    }
    if (filterStatus.value) params.status = filterStatus.value
    if (searchKeyword.value) params.search = searchKeyword.value

    const response = await vulnerabilityApi.getMyList(params)
    const data = response.data?.data
    if (data) {
      vulnerabilities.value = data.content || []
      pagination.total = data.total || 0
    }
  } catch (error: any) {
    ElMessage.error(error.response?.data?.error?.message || '加载漏洞列表失败')
  } finally {
    loading.value = false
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

const handleDelete = async (row: Vulnerability) => {
  try {
    await ElMessageBox.confirm('确定要删除该漏洞吗？', '提示', { type: 'warning' })
    await vulnerabilityApi.delete(row.id)
    ElMessage.success('删除成功')
    fetchVulnerabilities()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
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
.my-vulnerabilities-container {
  max-width: 1400px;
  margin: 0 auto;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.page-header h1 {
  font-size: 24px;
  color: #303133;
}

.filter-bar {
  display: flex;
  gap: 16px;
  margin-bottom: 16px;
}

.vuln-link {
  color: #409eff;
  text-decoration: none;
}

.vuln-link:hover {
  text-decoration: underline;
}

.pagination {
  margin-top: 24px;
  display: flex;
  justify-content: flex-end;
}
</style>
