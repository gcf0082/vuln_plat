import { defineStore } from 'pinia'
import { ref } from 'vue'
import { projectApi } from '@/api/project'
import type { Project, CreateProjectRequest, UpdateProjectRequest } from '@/types/project'

export const useProjectStore = defineStore('project', () => {
  const projects = ref<Project[]>([])
  const loading = ref(false)
  const error = ref<string | null>(null)

  async function fetchProjects(params?: any) {
    loading.value = true
    error.value = null
    try {
      const response = await projectApi.list(params)
      projects.value = response.data?.data?.content || []
      return response.data?.data
    } catch (e: any) {
      error.value = e.response?.data?.error?.message || '加载项目失败'
      throw e
    } finally {
      loading.value = false
    }
  }

  async function fetchProjectById(id: number) {
    loading.value = true
    error.value = null
    try {
      const response = await projectApi.getById(id)
      return response.data?.data
    } catch (e: any) {
      error.value = e.response?.data?.error?.message || '加载项目详情失败'
      throw e
    } finally {
      loading.value = false
    }
  }

  async function createProject(data: CreateProjectRequest) {
    error.value = null
    try {
      const response = await projectApi.create(data)
      if (response.data?.data) {
        projects.value.push(response.data.data)
      }
      return response.data?.data
    } catch (e: any) {
      error.value = e.response?.data?.error?.message || '创建项目失败'
      throw e
    }
  }

  async function updateProject(id: number, data: UpdateProjectRequest) {
    error.value = null
    try {
      const response = await projectApi.update(id, data)
      const index = projects.value.findIndex(p => p.id === id)
      if (index !== -1 && response.data?.data) {
        projects.value[index] = response.data.data
      }
      return response.data?.data
    } catch (e: any) {
      error.value = e.response?.data?.error?.message || '更新项目失败'
      throw e
    }
  }

  async function deleteProject(id: number) {
    error.value = null
    try {
      await projectApi.delete(id)
      projects.value = projects.value.filter(p => p.id !== id)
    } catch (e: any) {
      error.value = e.response?.data?.error?.message || '删除项目失败'
      throw e
    }
  }

  return {
    projects,
    loading,
    error,
    fetchProjects,
    fetchProjectById,
    createProject,
    updateProject,
    deleteProject
  }
})
