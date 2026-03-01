package com.vulnplanet.service;

import com.vulnplanet.dto.PageResponse;
import com.vulnplanet.dto.review.ReviewResponse;
import com.vulnplanet.entity.User;
import com.vulnplanet.entity.Vulnerability;
import com.vulnplanet.entity.VulnerabilityStatus;
import com.vulnplanet.exception.BusinessException;
import com.vulnplanet.repository.UserRepository;
import com.vulnplanet.repository.VulnerabilityRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ReviewService {
    
    private final VulnerabilityRepository vulnerabilityRepository;
    private final UserRepository userRepository;
    
    public ReviewService(VulnerabilityRepository vulnerabilityRepository,
                         UserRepository userRepository) {
        this.vulnerabilityRepository = vulnerabilityRepository;
        this.userRepository = userRepository;
    }
    
    @Transactional(readOnly = true)
    public PageResponse<ReviewResponse> getPendingReviews(int page, int size) {
        Sort sort = Sort.by(Sort.Direction.DESC, "submittedAt");
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<Vulnerability> vulnerabilityPage = vulnerabilityRepository.findByStatusAndDeletedAtIsNull(
            VulnerabilityStatus.PENDING_REVIEW, pageable);
        
        Page<ReviewResponse> responsePage = vulnerabilityPage.map(this::toReviewResponse);
        return PageResponse.of(responsePage);
    }
    
    public ReviewResponse approveVulnerability(Long id, Long reviewerId, String remark) {
        Vulnerability vulnerability = vulnerabilityRepository.findById(id)
            .orElseThrow(() -> new BusinessException(404, "Vulnerability not found"));
        
        if (vulnerability.getDeletedAt() != null) {
            throw new BusinessException(404, "Vulnerability has been deleted");
        }
        
        if (vulnerability.getStatus() != VulnerabilityStatus.PENDING_REVIEW) {
            throw new BusinessException(400, "Only pending vulnerabilities can be approved");
        }
        
        User reviewer = userRepository.findById(reviewerId)
            .orElseThrow(() -> new BusinessException(404, "Reviewer not found"));
        
        vulnerability.setStatus(VulnerabilityStatus.APPROVED);
        vulnerability.setReviewer(reviewer);
        vulnerability.setReviewedAt(LocalDateTime.now());
        
        Vulnerability updated = vulnerabilityRepository.save(vulnerability);
        return toReviewResponse(updated);
    }
    
    public ReviewResponse rejectVulnerability(Long id, Long reviewerId, String remark) {
        Vulnerability vulnerability = vulnerabilityRepository.findById(id)
            .orElseThrow(() -> new BusinessException(404, "Vulnerability not found"));
        
        if (vulnerability.getDeletedAt() != null) {
            throw new BusinessException(404, "Vulnerability has been deleted");
        }
        
        if (vulnerability.getStatus() != VulnerabilityStatus.PENDING_REVIEW) {
            throw new BusinessException(400, "Only pending vulnerabilities can be rejected");
        }
        
        User reviewer = userRepository.findById(reviewerId)
            .orElseThrow(() -> new BusinessException(404, "Reviewer not found"));
        
        vulnerability.setStatus(VulnerabilityStatus.REJECTED);
        vulnerability.setReviewer(reviewer);
        vulnerability.setReviewedAt(LocalDateTime.now());
        
        Vulnerability updated = vulnerabilityRepository.save(vulnerability);
        return toReviewResponse(updated);
    }
    
    private ReviewResponse toReviewResponse(Vulnerability vulnerability) {
        ReviewResponse response = new ReviewResponse();
        response.setId(vulnerability.getId());
        response.setTitle(vulnerability.getTitle());
        response.setDescription(vulnerability.getDescription());
        response.setVulnerabilityType(vulnerability.getVulnerabilityType());
        response.setSeverity(vulnerability.getSeverity());
        response.setCvssScore(vulnerability.getCvssScore());
        response.setStatus(vulnerability.getStatus());
        response.setProjectId(vulnerability.getProject().getId());
        response.setProjectName(vulnerability.getProject().getName());
        response.setSubmitterId(vulnerability.getSubmitter().getId());
        response.setSubmitterName(vulnerability.getSubmitter().getUsername());
        
        if (vulnerability.getReviewer() != null) {
            response.setReviewerId(vulnerability.getReviewer().getId());
            response.setReviewerName(vulnerability.getReviewer().getUsername());
        }
        
        response.setSubmittedAt(vulnerability.getSubmittedAt());
        response.setCreatedAt(vulnerability.getCreatedAt());
        
        return response;
    }
}
