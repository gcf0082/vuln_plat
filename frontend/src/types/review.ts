export interface ReviewRequest {
  id: number
  vulnerabilityId: number
  title: string
  projectId: number
  projectName: string
  submitterId: number
  submitterName: string
  severity: string
  vulnerabilityType: string
  submittedAt: string
}

export interface ReviewDecision {
  approve: boolean
  comment?: string
  severity?: string
}
