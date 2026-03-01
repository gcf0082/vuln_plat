package com.vulnplanet.service;

import com.vulnplanet.dto.home.HomeStatsResponse;
import com.vulnplanet.entity.VulnerabilityStatus;
import com.vulnplanet.repository.ProjectRepository;
import com.vulnplanet.repository.UserRepository;
import com.vulnplanet.repository.VulnerabilityRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
        stats.setPendingReviews(vulnerabilityRepository.countByStatusAndDeletedAtIsNull(VulnerabilityStatus.PENDING_REVIEW));
        stats.setApprovedVulnerabilities(vulnerabilityRepository.countByStatusAndDeletedAtIsNull(VulnerabilityStatus.APPROVED));
        stats.setTotalProjects(projectRepository.count());
        stats.setTotalUsers(userRepository.count());
        
        return stats;
    }
}
