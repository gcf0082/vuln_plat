package com.vulnplanet.service;

import com.vulnplanet.entity.RoleType;
import com.vulnplanet.entity.SeverityLevel;
import com.vulnplanet.entity.VulnerabilityStatus;
import com.vulnplanet.dto.home.HomeStatsResponse;
import com.vulnplanet.repository.VulnerabilityRepository;
import com.vulnplanet.repository.ProjectRepository;
import com.vulnplanet.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HomeStatsServiceTest {
    
    @Mock
    private VulnerabilityRepository vulnerabilityRepository;
    
    @Mock
    private ProjectRepository projectRepository;
    
    @Mock
    private UserRepository userRepository;
    
    @InjectMocks
    private HomeStatsService homeStatsService;
    
    @BeforeEach
    void setUp() {
        // Mock data setup
        when(vulnerabilityRepository.countByDeletedAtIsNull()).thenReturn(50L);
        when(projectRepository.count()).thenReturn(10L);
        when(projectRepository.countByActiveTrue()).thenReturn(8L);
        when(userRepository.countByRole(RoleType.USER)).thenReturn(25L);
        when(vulnerabilityRepository.countBySeverityAndDeletedAtIsNull(SeverityLevel.CRITICAL)).thenReturn(5L);
        when(vulnerabilityRepository.countBySeverityAndDeletedAtIsNull(SeverityLevel.HIGH)).thenReturn(10L);
        when(vulnerabilityRepository.countBySeverityAndDeletedAtIsNull(SeverityLevel.MEDIUM)).thenReturn(20L);
        when(vulnerabilityRepository.countBySeverityAndDeletedAtIsNull(SeverityLevel.LOW)).thenReturn(15L);
        when(vulnerabilityRepository.findByStatusAndDeletedAtIsNull(eq(VulnerabilityStatus.APPROVED), any(PageRequest.class)))
            .thenReturn(new PageImpl<>(Collections.emptyList()));
    }
    
    @Test
    void test_getHomeStats_success() {
        // when
        HomeStatsResponse result = homeStatsService.getHomeStats();
        
        // then
        assertNotNull(result);
        assertEquals(50, result.getTotalVulnerabilities());
        assertEquals(10, result.getTotalProjects());
        assertEquals(8, result.getActiveProjects());
        assertEquals(25, result.getTotalSubmitters());
        assertEquals(5, result.getSeverityCritical());
        assertEquals(10, result.getSeverityHigh());
        assertEquals(20, result.getSeverityMedium());
        assertEquals(15, result.getSeverityLow());
        
        verify(vulnerabilityRepository).countByDeletedAtIsNull();
        verify(projectRepository).count();
        verify(projectRepository).countByActiveTrue();
        verify(userRepository).countByRole(RoleType.USER);
    }
}
