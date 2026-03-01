package com.vulnplanet.service;

import com.vulnplanet.entity.Vulnerability;
import com.vulnplanet.entity.VulnerabilityStatus;
import com.vulnplanet.entity.User;
import com.vulnplanet.entity.Project;
import com.vulnplanet.dto.review.ReviewResponse;
import com.vulnplanet.dto.PageResponse;
import com.vulnplanet.exception.BusinessException;
import com.vulnplanet.repository.VulnerabilityRepository;
import com.vulnplanet.repository.UserRepository;
import com.vulnplanet.repository.VulnerabilityStatusHistoryRepository;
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

import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {
    
    @Mock
    private VulnerabilityRepository vulnerabilityRepository;
    
    @Mock
    private UserRepository userRepository;
    
    @Mock
    private VulnerabilityStatusHistoryRepository statusHistoryRepository;
    
    @InjectMocks
    private ReviewService reviewService;
    
    private Vulnerability pendingVuln;
    private User reviewer;
    
    @BeforeEach
    void setUp() {
        reviewer = new User();
        reviewer.setId(1L);
        reviewer.setUsername("reviewer");
        
        Project project = new Project();
        project.setId(1L);
        project.setName("Test Project");
        
        pendingVuln = new Vulnerability();
        pendingVuln.setId(1L);
        pendingVuln.setTitle("Pending Vulnerability");
        pendingVuln.setStatus(VulnerabilityStatus.PENDING_REVIEW);
        pendingVuln.setProject(project);
        pendingVuln.setSubmitter(reviewer);
    }
    
    @Test
    void test_getPendingReviews_success() {
        // given
        PageRequest pageRequest = PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "submittedAt"));
        Page<Vulnerability> page = new PageImpl<>(Arrays.asList(pendingVuln));
        when(vulnerabilityRepository.findByStatusAndDeletedAtIsNull(
            VulnerabilityStatus.PENDING_REVIEW, 
            pageRequest
        )).thenReturn(page);
        
        // when
        PageResponse<ReviewResponse> result = reviewService.getPendingReviews(0, 10);
        
        // then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals("Pending Vulnerability", result.getContent().get(0).getTitle());
    }
    
    @Test
    void test_approveVulnerability_success() {
        // given
        when(vulnerabilityRepository.findById(1L)).thenReturn(Optional.of(pendingVuln));
        when(userRepository.findById(1L)).thenReturn(Optional.of(reviewer));
        when(vulnerabilityRepository.save(any(Vulnerability.class))).thenReturn(pendingVuln);
        
        // when
        ReviewResponse result = reviewService.approveVulnerability(1L, 1L, "Good find!");
        
        // then
        assertNotNull(result);
        assertEquals(VulnerabilityStatus.APPROVED, result.getStatus());
        verify(vulnerabilityRepository).save(pendingVuln);
    }
    
    @Test
    void test_approveVulnerability_notPending() {
        // given
        pendingVuln.setStatus(VulnerabilityStatus.APPROVED);
        when(vulnerabilityRepository.findById(1L)).thenReturn(Optional.of(pendingVuln));
        
        // when & then
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            reviewService.approveVulnerability(1L, 1L, "");
        });
        assertEquals(400, exception.getCode());
    }
    
    @Test
    void test_rejectVulnerability_success() {
        // given
        when(vulnerabilityRepository.findById(1L)).thenReturn(Optional.of(pendingVuln));
        when(userRepository.findById(1L)).thenReturn(Optional.of(reviewer));
        when(vulnerabilityRepository.save(any(Vulnerability.class))).thenReturn(pendingVuln);
        
        // when
        ReviewResponse result = reviewService.rejectVulnerability(1L, 1L, "Not a valid vulnerability");
        
        // then
        assertNotNull(result);
        assertEquals(VulnerabilityStatus.REJECTED, result.getStatus());
    }
}
