export interface Project {
  id: number
  name: string
  slug: string
  description: string
  project_type: 'public' | 'private'
  visibility: 'global' | 'private'
  status: 'draft' | 'active' | 'paused' | 'archived'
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
  project_type: 'public' | 'private'
  visibility: 'global' | 'private'
  disclosure_policy?: string
  rules?: string
}

export interface UpdateProjectRequest {
  name?: string
  description?: string
  project_type?: 'public' | 'private'
  visibility?: 'global' | 'private'
  status?: 'draft' | 'active' | 'paused' | 'archived'
  disclosure_policy?: string
  rules?: string
}
