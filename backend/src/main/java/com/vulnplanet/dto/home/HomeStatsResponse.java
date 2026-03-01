package com.vulnplanet.dto.home;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.vulnplanet.entity.SeverityLevel;
import java.util.List;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class HomeStatsResponse {
    private long totalProjects;
    private long activeProjects;
    private long totalVulnerabilities;
    private long totalSubmitters;
    private long severityCritical;
    private long severityHigh;
    private long severityMedium;
    private long severityLow;
    private List<RecentVulnerability> recentVulnerabilities;

    public long getTotalProjects() { return totalProjects; }
    public void setTotalProjects(long totalProjects) { this.totalProjects = totalProjects; }
    public long getActiveProjects() { return activeProjects; }
    public void setActiveProjects(long activeProjects) { this.activeProjects = activeProjects; }
    public long getTotalVulnerabilities() { return totalVulnerabilities; }
    public void setTotalVulnerabilities(long totalVulnerabilities) { this.totalVulnerabilities = totalVulnerabilities; }
    public long getTotalSubmitters() { return totalSubmitters; }
    public void setTotalSubmitters(long totalSubmitters) { this.totalSubmitters = totalSubmitters; }
    public long getSeverityCritical() { return severityCritical; }
    public void setSeverityCritical(long severityCritical) { this.severityCritical = severityCritical; }
    public long getSeverityHigh() { return severityHigh; }
    public void setSeverityHigh(long severityHigh) { this.severityHigh = severityHigh; }
    public long getSeverityMedium() { return severityMedium; }
    public void setSeverityMedium(long severityMedium) { this.severityMedium = severityMedium; }
    public long getSeverityLow() { return severityLow; }
    public void setSeverityLow(long severityLow) { this.severityLow = severityLow; }
    public List<RecentVulnerability> getRecentVulnerabilities() { return recentVulnerabilities; }
    public void setRecentVulnerabilities(List<RecentVulnerability> recentVulnerabilities) { this.recentVulnerabilities = recentVulnerabilities; }

    public static class RecentVulnerability {
        private Long id;
        private String title;
        private String vulnerabilityType;
        private SeverityLevel severity;
        private String submittedAt;
        private String projectName;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getVulnerabilityType() { return vulnerabilityType; }
        public void setVulnerabilityType(String vulnerabilityType) { this.vulnerabilityType = vulnerabilityType; }
        public SeverityLevel getSeverity() { return severity; }
        public void setSeverity(SeverityLevel severity) { this.severity = severity; }
        public String getSubmittedAt() { return submittedAt; }
        public void setSubmittedAt(String submittedAt) { this.submittedAt = submittedAt; }
        public String getProjectName() { return projectName; }
        public void setProjectName(String projectName) { this.projectName = projectName; }
    }
}
