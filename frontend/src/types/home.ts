export interface HomeStats {
  total_projects: number
  active_projects: number
  total_vulnerabilities: number
  total_submitters: number
  recent_vulnerabilities: Array<{
    id: number
    title: string
    severity: string
    submitted_at: string
    project_name: string
  }>
}
