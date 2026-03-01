package com.vulnplanet.service;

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
        when(vulnerabilityRepository.countByStatusAndDeletedAtIsNull(VulnerabilityStatus.PENDING_REVIEW)).thenReturn(5L);
        when(vulnerabilityRepository.countByStatusAndDeletedAtIsNull(VulnerabilityStatus.APPROVED)).thenReturn(30L);
        when(projectRepository.count()).thenReturn(10L);
        when(userRepository.count()).thenReturn(100L);
    }
    
    @Test
    void test_getHomeStats_success() {
        // when
        HomeStatsResponse result = homeStatsService.getHomeStats();
        
        // then
        assertNotNull(result);
        assertEquals(50, result.getTotalVulnerabilities());
        assertEquals(5, result.getPendingReviews());
        assertEquals(30, result.getApprovedVulnerabilities());
        assertEquals(10, result.getTotalProjects());
        assertEquals(100, result.getTotalUsers());
        
        verify(vulnerabilityRepository).countByDeletedAtIsNull();
        verify(vulnerabilityRepository).countByStatusAndDeletedAtIsNull(VulnerabilityStatus.PENDING_REVIEW);
        verify(vulnerabilityRepository).countByStatusAndDeletedAtIsNull(VulnerabilityStatus.APPROVED);
        verify(projectRepository).count();
        verify(userRepository).count();
    }
}
