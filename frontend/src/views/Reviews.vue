<template>
  <div class="reviews-container">
    <div class="page-header">
      <h1>漏洞审核</h1>
    </div>

    <el-card>
      <el-table :data="reviewRequests" v-loading="loading" style="width: 100%">
        <el-table-column prop="vulnerability_title" label="漏洞标题" min-width="200">
          <template #default="{ row }">
            <router-link :to="`/vulnerabilities/${row.vulnerability_id}`" class="vuln-link">
              {{ row.vulnerability_title }}
            </router-link>
          </template>
        </el-table-column>
        <el-table-column prop="project_name" label="所属项目" width="150" />
        <el-table-column prop="submitter_username" label="提交人" width="120" />
        <el-table-column prop="severity" label="严重程度" width="100">
          <template #default="{ row }">
            <el-tag :type="getSeverityType(row.severity)" size="small">
              {{ getSeverityText(row.severity) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="submitted_at" label="提交时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="success" link @click="handleApprove(row)">通过</el-button>
            <el-button type="danger" link @click="handleReject(row)">拒绝</el-button>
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
import { reviewApi } from '@/api/review'
import type { ReviewRequest } from '@/types/review'

const reviewRequests = ref<ReviewRequest[]>([])
const loading = ref(false)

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

const fetchReviews = async () => {
  loading.value = true
  try {
    const response = await reviewApi.getPendingList({
      page: pagination.page,
      size: pagination.size
    })
    const data = response.data?.data
    if (data) {
      reviewRequests.value = data.content || []
      pagination.total = data.total || 0
    }
  } catch (error: any) {
    ElMessage.error(error.response?.data?.error?.message || '加载审核列表失败')
  } finally {
    loading.value = false
  }
}

const handleSizeChange = () => {
  pagination.page = 0
  fetchReviews()
}

const handlePageChange = (page: number) => {
  pagination.page = page - 1
  fetchReviews()
}

const handleApprove = async (row: ReviewRequest) => {
  try {
    const { value } = await ElMessageBox.prompt('请输入审核意见（可选）', '通过漏洞', {
      inputPlaceholder: '审核意见',
      confirmButtonText: '确定',
      cancelButtonText: '取消'
    })
    await reviewApi.approve(row.vulnerability_id, value)
    ElMessage.success('已通过审核')
    fetchReviews()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(error.response?.data?.error?.message || '审核失败')
    }
  }
}

const handleReject = async (row: ReviewRequest) => {
  try {
    const { value } = await ElMessageBox.prompt('请输入拒绝原因', '拒绝漏洞', {
      inputPlaceholder: '拒绝原因',
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputPattern: /.+/,
      inputErrorMessage: '请输入拒绝原因'
    })
    await reviewApi.reject(row.vulnerability_id, value)
    ElMessage.success('已拒绝')
    fetchReviews()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(error.response?.data?.error?.message || '操作失败')
    }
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
  fetchReviews()
})
</script>

<style scoped>
.reviews-container {
  max-width: 1400px;
  margin: 0 auto;
}

.page-header {
  margin-bottom: 24px;
}

.page-header h1 {
  font-size: 24px;
  color: #303133;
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
