export interface ReviewRequest {
  id: number
  vulnerability_id: number
  vulnerability_title: string
  project_id: number
  project_name: string
  submitted_by: number
  submitter_username: string
  severity: string
  submitted_at: string
}

export interface ReviewDecision {
  approve: boolean
  comment?: string
  severity?: string
}
