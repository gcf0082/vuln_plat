export type ProjectStatus = 'draft' | 'active' | 'paused' | 'archived'
export type ProjectType = 'public' | 'private'
export type ProjectVisibility = 'global' | 'private'

export interface Project {
  id: number
  name: string
  slug: string
  description: string
  project_type: ProjectType
  visibility: ProjectVisibility
  status: ProjectStatus
  disclosure_policy?: string
  rules?: string
  created_by: number
  created_at: string
  updated_at?: string
}

export interface CreateProjectRequest {
  name: string
  slug: string
  description: string
  project_type: ProjectType
  visibility: ProjectVisibility
  disclosure_policy?: string
  rules?: string
}

export interface UpdateProjectRequest {
  name?: string
  description?: string
  project_type?: ProjectType
  visibility?: ProjectVisibility
  status?: ProjectStatus
  disclosure_policy?: string
  rules?: string
}
