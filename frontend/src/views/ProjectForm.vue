<template>
  <div class="page-container">
    <div class="page-header">
      <h1>{{ isEdit ? '编辑项目' : '创建项目' }}</h1>
      <el-button @click="$router.back()">返回</el-button>
    </div>

    <el-card>
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="120px"
        class="project-form"
      >
        <el-row :gutter="20">
          <el-col :xs="24" :sm="12">
            <el-form-item label="项目名称" prop="name">
              <el-input v-model="form.name" placeholder="请输入项目名称" clearable />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12">
            <el-form-item label="项目标识" prop="slug">
              <el-input v-model="form.slug" placeholder="example-project" clearable />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="项目描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="4"
            placeholder="请详细描述项目的目的、范围和奖励机制"
            show-word-limit
            maxlength="2000"
          />
        </el-form-item>

        <el-row :gutter="20">
          <el-col :xs="24" :sm="12">
            <el-form-item label="项目类型" prop="project_type">
              <el-radio-group v-model="form.project_type">
                <el-radio value="public">
                  <div class="radio-content">
                    <div class="radio-title">公开项目</div>
                    <div class="radio-desc">所有人可见</div>
                  </div>
                </el-radio>
                <el-radio value="private">
                  <div class="radio-content">
                    <div class="radio-title">私有项目</div>
                    <div class="radio-desc">仅邀请成员可见</div>
                  </div>
                </el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12">
            <el-form-item label="可见性" prop="visibility">
              <el-radio-group v-model="form.visibility">
                <el-radio value="global">全局可见</el-radio>
                <el-radio value="private">私有可见</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider />

        <el-form-item label="披露政策" prop="disclosure_policy">
          <el-input
            v-model="form.disclosure_policy"
            type="textarea"
            :rows="4"
            placeholder="说明漏洞披露政策，如：漏洞确认后 90 天公开披露"
          />
        </el-form-item>

        <el-form-item label="项目规则" prop="rules">
          <el-input
            v-model="form.rules"
            type="textarea"
            :rows="6"
            placeholder="说明测试规则，包括允许和禁止的行为"
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="submitting" @click="handleSubmit" size="large">
            {{ isEdit ? '保存修改' : '创建项目' }}
          </el-button>
          <el-button @click="$router.back()">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import type { FormInstance, FormRules } from 'element-plus'
import { ElMessage } from 'element-plus'
import { useProjectStore } from '@/stores/project'
import type { CreateProjectRequest, UpdateProjectRequest } from '@/types/project'

const route = useRoute()
const router = useRouter()
const projectStore = useProjectStore()

const isEdit = computed(() => !!route.params.id)
const submitting = ref(false)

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
  name: [
    { required: true, message: '请输入项目名称', trigger: 'blur' },
    { min: 2, max: 50, message: '项目名称长度 2-50 个字符', trigger: 'blur' }
  ],
  slug: [
    { required: true, message: '请输入项目标识', trigger: 'blur' },
    { pattern: /^[a-z0-9-]+$/, message: '只能包含小写字母、数字和短横线', trigger: 'blur' }
  ],
  description: [
    { required: true, message: '请输入项目描述', trigger: 'blur' },
    { min: 10, message: '项目描述至少 10 个字符', trigger: 'blur' }
  ],
  project_type: [{ required: true, message: '请选择项目类型', trigger: 'change' }],
  visibility: [{ required: true, message: '请选择可见性', trigger: 'change' }]
}

const fetchProject = async () => {
  if (!route.params.id) return
  try {
    const data = await projectStore.fetchProjectById(Number(route.params.id))
    if (data) {
      form.name = data.name
      form.slug = data.slug
      form.description = data.description
      form.project_type = data.project_type
      form.visibility = data.visibility
      form.disclosure_policy = data.disclosure_policy || ''
      form.rules = data.rules || ''
    }
  } catch (error: any) {
    ElMessage.error(error.response?.data?.error?.message || '加载项目详情失败')
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    submitting.value = true
    try {
      if (isEdit.value) {
        const updateData: UpdateProjectRequest = {
          name: form.name,
          description: form.description,
          project_type: form.project_type,
          visibility: form.visibility,
          disclosure_policy: form.disclosure_policy,
          rules: form.rules
        }
        await projectStore.updateProject(Number(route.params.id), updateData)
        ElMessage.success('保存成功')
      } else {
        await projectStore.createProject(form)
        ElMessage.success('创建成功')
      }
      // 强制刷新项目列表
      await projectStore.fetchProjects({ page: 1, page_size: 20 })
      router.push('/projects')
    } catch (error: any) {
      ElMessage.error(error.response?.data?.error?.message || (isEdit.value ? '保存失败' : '创建失败'))
    } finally {
      submitting.value = false
    }
  })
}

onMounted(() => {
  if (isEdit.value) {
    fetchProject()
  }
})
</script>

<style scoped>
.page-header {
  margin-bottom: 20px;
}

.project-form {
  max-width: 900px;
}

.radio-content {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.radio-title {
  font-weight: 500;
  color: #303133;
}

.radio-desc {
  font-size: 12px;
  color: #909399;
}

:deep(.el-radio__input) {
  margin-top: 8px;
}
</style>
