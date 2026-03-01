package com.vulnplanet.dto.home;

public class HomeStatsResponse {
    private long totalVulnerabilities;
    private long pendingReviews;
    private long approvedVulnerabilities;
    private long totalProjects;
    private long totalUsers;

    public long getTotalVulnerabilities() { return totalVulnerabilities; }
    public void setTotalVulnerabilities(long totalVulnerabilities) { this.totalVulnerabilities = totalVulnerabilities; }
    public long getPendingReviews() { return pendingReviews; }
    public void setPendingReviews(long pendingReviews) { this.pendingReviews = pendingReviews; }
    public long getApprovedVulnerabilities() { return approvedVulnerabilities; }
    public void setApprovedVulnerabilities(long approvedVulnerabilities) { this.approvedVulnerabilities = approvedVulnerabilities; }
    public long getTotalProjects() { return totalProjects; }
    public void setTotalProjects(long totalProjects) { this.totalProjects = totalProjects; }
    public long getTotalUsers() { return totalUsers; }
    public void setTotalUsers(long totalUsers) { this.totalUsers = totalUsers; }
}
