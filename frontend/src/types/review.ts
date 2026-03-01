export interface ReviewRequest {
  id: number
  vulnerabilityId: number
  vulnerabilityTitle: string
  projectId: number
  projectName: string
  submitterId: number
  submitterName: string
  severity: string
  submittedAt: string
}

export interface ReviewDecision {
  approve: boolean
  comment?: string
  severity?: string
}
