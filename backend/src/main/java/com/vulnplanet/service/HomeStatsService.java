package com.vulnplanet.service;

import com.vulnplanet.dto.home.HomeStatsResponse;
import com.vulnplanet.entity.RoleType;
import com.vulnplanet.entity.SeverityLevel;
import com.vulnplanet.entity.Vulnerability;
import com.vulnplanet.entity.VulnerabilityStatus;
import com.vulnplanet.repository.ProjectRepository;
import com.vulnplanet.repository.UserRepository;
import com.vulnplanet.repository.VulnerabilityRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class HomeStatsService {
    
    private final VulnerabilityRepository vulnerabilityRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    
    public HomeStatsService(VulnerabilityRepository vulnerabilityRepository,
                            ProjectRepository projectRepository,
                            UserRepository userRepository) {
        this.vulnerabilityRepository = vulnerabilityRepository;
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
    }
    
    public HomeStatsResponse getHomeStats() {
        HomeStatsResponse stats = new HomeStatsResponse();
        
        stats.setTotalVulnerabilities(vulnerabilityRepository.countByDeletedAtIsNull());
        stats.setTotalProjects(projectRepository.count());
        stats.setActiveProjects(projectRepository.countByActiveTrue());
        stats.setTotalSubmitters((int) userRepository.countByRole(RoleType.USER));
        
        stats.setSeverityCritical(vulnerabilityRepository.countBySeverityAndDeletedAtIsNull(SeverityLevel.CRITICAL));
        stats.setSeverityHigh(vulnerabilityRepository.countBySeverityAndDeletedAtIsNull(SeverityLevel.HIGH));
        stats.setSeverityMedium(vulnerabilityRepository.countBySeverityAndDeletedAtIsNull(SeverityLevel.MEDIUM));
        stats.setSeverityLow(vulnerabilityRepository.countBySeverityAndDeletedAtIsNull(SeverityLevel.LOW));
        
        Page<Vulnerability> recentPage = vulnerabilityRepository.findByStatusAndDeletedAtIsNull(
            VulnerabilityStatus.APPROVED,
            PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "submittedAt"))
        );
        
        List<HomeStatsResponse.RecentVulnerability> recentVulns = recentPage.stream()
            .map(this::toRecentVulnerability)
            .collect(Collectors.toList());
        
        stats.setRecentVulnerabilities(recentVulns);
        
        return stats;
    }
    
    private HomeStatsResponse.RecentVulnerability toRecentVulnerability(Vulnerability vuln) {
        HomeStatsResponse.RecentVulnerability dto = new HomeStatsResponse.RecentVulnerability();
        dto.setId(vuln.getId());
        dto.setTitle(vuln.getTitle());
        dto.setVulnerabilityType(vuln.getVulnerabilityType());
        dto.setSeverity(vuln.getSeverity());
        dto.setProjectName(vuln.getProject().getName());
        dto.setSubmittedAt(vuln.getSubmittedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        return dto;
    }
}
