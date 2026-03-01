<template>
  <div class="page-container">
    <div class="page-header">
      <h1>项目管理</h1>
      <el-button type="primary" @click="showCreateDialog = true" v-if="userStore.isAdmin">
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
            <el-button type="primary" link @click="handleEdit(row)" v-if="userStore.isAdmin">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row)" v-if="userStore.isAdmin">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.page_size"
          :total="pagination.total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="fetchProjects"
          @current-change="fetchProjects"
        />
      </div>
    </el-card>

    <el-dialog v-model="showCreateDialog" title="创建项目" width="700px" :close-on-click-modal="false">
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="120px"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="项目名称" prop="name">
              <el-input v-model="form.name" placeholder="请输入项目名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="项目标识" prop="slug">
              <el-input v-model="form.slug" placeholder="example-project" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="项目描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入项目描述" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="项目类型" prop="project_type">
              <el-radio-group v-model="form.project_type">
                <el-radio label="public">公开</el-radio>
                <el-radio label="private">私有</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="可见性" prop="visibility">
              <el-radio-group v-model="form.visibility">
                <el-radio label="global">全局可见</el-radio>
                <el-radio label="private">私有可见</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="披露政策" prop="disclosure_policy">
          <el-input v-model="form.disclosure_policy" type="textarea" :rows="3" placeholder="漏洞披露政策（可选）" />
        </el-form-item>
        <el-form-item label="项目规则" prop="rules">
          <el-input v-model="form.rules" type="textarea" :rows="4" placeholder="测试规则（可选）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { useProjectStore } from '@/stores/project'
import { useUserStore } from '@/stores/user'
import type { CreateProjectRequest } from '@/types/project'
import { Plus, Search } from '@element-plus/icons-vue'

const userStore = useUserStore()
const projectStore = useProjectStore()

const searchKeyword = ref('')
const filterStatus = ref('')
const filterType = ref('')
const showCreateDialog = ref(false)
const submitting = ref(false)

const pagination = reactive({
  page: 1,
  page_size: 20,
  total: 0
})

const formRef = ref<FormInstance>()
const form = reactive<CreateProjectRequest>({
  name: '',
  slug: '',
  description: '',
  project_type: 'public',
  visibility: 'global',
  disclosure_policy: '',
  rules: ''
})

const rules: FormRules = {
  name: [{ required: true, message: '请输入项目名称', trigger: 'blur' }],
  slug: [
    { required: true, message: '请输入项目标识', trigger: 'blur' },
    { pattern: /^[a-z0-9-]+$/, message: '只能包含小写字母、数字和短横线', trigger: 'blur' }
  ],
  description: [{ required: true, message: '请输入项目描述', trigger: 'blur' }]
}

const fetchProjects = async () => {
  try {
    const params: any = {
      page: pagination.page,
      page_size: pagination.page_size
    }
    if (filterStatus.value) params.status = filterStatus.value
    if (filterType.value) params.project_type = filterType.value
    if (searchKeyword.value) params.search = searchKeyword.value

    const data = await projectStore.fetchProjects(params)
    pagination.total = data?.pagination?.total || 0
  } catch (error) {
    ElMessage.error('加载项目列表失败')
  }
}

const handleSearch = () => {
  pagination.page = 1
  fetchProjects()
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    submitting.value = true
    try {
      await projectStore.createProject(form)
      ElMessage.success('创建成功')
      showCreateDialog.value = false
      fetchProjects()
      resetForm()
    } catch (error: any) {
      ElMessage.error(error.response?.data?.error?.message || '创建失败')
    } finally {
      submitting.value = false
    }
  })
}

const handleEdit = (row: any) => {
  ElMessage.info('编辑功能开发中')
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

const resetForm = () => {
  form.name = ''
  form.slug = ''
  form.description = ''
  form.project_type = 'public'
  form.visibility = 'global'
  form.disclosure_policy = ''
  form.rules = ''
  formRef.value?.resetFields()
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
