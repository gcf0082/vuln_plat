<template>
  <div class="page-container">
    <div class="page-header">
      <h1>项目管理</h1>
      <el-button type="primary" @click="$router.push('/projects/create')">
        <el-icon><Plus /></el-icon>
        创建项目
      </el-button>
    </div>

    <el-card>
      <div class="filter-bar">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索项目名称或描述"
          clearable
          class="search-input"
          @clear="handleSearch"
        >
          <template #append>
            <el-button @click="handleSearch"><el-icon><Search /></el-icon></el-button>
          </template>
        </el-input>
        <el-select v-model="filterStatus" placeholder="项目状态" clearable class="filter-select" @change="handleSearch">
          <el-option label="草稿" value="draft" />
          <el-option label="进行中" value="active" />
          <el-option label="已暂停" value="paused" />
          <el-option label="已归档" value="archived" />
        </el-select>
        <el-select v-model="filterType" placeholder="项目类型" clearable class="filter-select" @change="handleSearch">
          <el-option label="公开" value="public" />
          <el-option label="私有" value="private" />
        </el-select>
      </div>

      <el-table 
        :data="projectStore.projects" 
        v-loading="projectStore.loading" 
        style="width: 100%"
        :header-cell-style="{ background: '#fafafa', color: '#303133' }"
      >
        <el-table-column prop="name" label="项目名称" min-width="200">
          <template #default="{ row }">
            <router-link :to="`/projects/${row.id}`" class="project-link">{{ row.name }}</router-link>
          </template>
        </el-table-column>
        <el-table-column prop="slug" label="标识" width="150" />
        <el-table-column prop="description" label="描述" min-width="250" show-overflow-tooltip />
        <el-table-column prop="project_type" label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="row.project_type === 'public' ? 'success' : ''" size="small">
              {{ row.project_type === 'public' ? '公开' : '私有' }}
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
        <el-table-column prop="created_at" label="创建时间" width="160" />
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="$router.push(`/projects/${row.id}`)">查看</el-button>
            <el-button type="primary" link @click="$router.push(`/projects/${row.id}/edit`)">编辑</el-button>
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
import { ref, reactive, onMounted, onActivated, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useProjectStore } from '@/stores/project'
import { Plus, Search } from '@element-plus/icons-vue'

const projectStore = useProjectStore()

const searchKeyword = ref('')
const filterStatus = ref('')
const filterType = ref('')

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

const fetchProjects = async () => {
  try {
    const params: any = {
      page: pagination.page,
      size: pagination.size
    }
    if (filterStatus.value) params.status = filterStatus.value
    if (filterType.value) params.project_type = filterType.value
    if (searchKeyword.value) params.search = searchKeyword.value

    const data = await projectStore.fetchProjects(params)
    if (data) {
      pagination.total = data.total || 0
      pagination.page = data.page || 0
      pagination.size = data.size || 20
    }
  } catch (error) {
    ElMessage.error('加载项目列表失败')
  }
}

const handleSizeChange = () => {
  pagination.page = 0
  fetchProjects()
}

const handlePageChange = (page: number) => {
  pagination.page = page - 1
  fetchProjects()
}

const handleSearch = () => {
  pagination.page = 0
  fetchProjects()
}

const handleDelete = async (row: any) => {
  try {
    await ElMessageBox.confirm('确定要删除该项目吗？', '提示', { type: 'warning' })
    await projectStore.deleteProject(row.id)
    ElMessage.success('删除成功')
    fetchProjects()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const getStatusType = (status: string) => {
  const typeMap: Record<string, any> = {
    draft: 'info',
    active: 'success',
    paused: 'warning',
    archived: 'info'
  }
  return typeMap[status] || ''
}

const getStatusText = (status: string) => {
  const textMap: Record<string, string> = {
    draft: '草稿',
    active: '进行中',
    paused: '已暂停',
    archived: '已归档'
  }
  return textMap[status] || status
}

onMounted(() => {
  fetchProjects()
})

onActivated(() => {
  fetchProjects()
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
  width: 320px;
}

.filter-select {
  width: 160px;
}

.project-link {
  color: #409eff;
  font-weight: 500;
  text-decoration: none;
}

.project-link:hover {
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
