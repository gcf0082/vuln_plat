export interface HomeStats {
  total_projects: number
  active_projects: number
  total_vulnerabilities: number
  total_submitters: number
  severity_critical: number
  severity_high: number
  severity_medium: number
  severity_low: number
  recent_vulnerabilities: Array<{
    id: number
    title: string
    vulnerabilityType: string
    severity: string
    submitted_at: string
    projectName: string
  }>
}
