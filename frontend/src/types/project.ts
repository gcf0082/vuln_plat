export type ProjectStatus = 'DRAFT' | 'ACTIVE' | 'PAUSED' | 'ARCHIVED'
export type ProjectType = 'PUBLIC' | 'PRIVATE'
export type ProjectVisibility = 'GLOBAL' | 'PRIVATE'

export interface Project {
  id: number
  name: string
  slug: string
  description: string
  projectType: ProjectType
  visibility: ProjectVisibility
  status: ProjectStatus
  disclosurePolicy?: string
  rules?: string
  createdBy: number
  createdAt: string
  updatedAt?: string
}

export interface CreateProjectRequest {
  name: string
  description: string
  projectType: ProjectType
  visibility: ProjectVisibility
  disclosurePolicy?: string
  rules?: string
}

export interface UpdateProjectRequest {
  name?: string
  description?: string
  projectType?: ProjectType
  visibility?: ProjectVisibility
  status?: ProjectStatus
  disclosurePolicy?: string
  rules?: string
}
