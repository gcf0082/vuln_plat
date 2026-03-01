package com.vulnplanet.controller;

import com.vulnplanet.dto.ApiResponse;
import com.vulnplanet.dto.PageResponse;
import com.vulnplanet.dto.review.ReviewResponse;
import com.vulnplanet.service.ReviewService;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/reviews")
public class ReviewController {
    
    private final ReviewService reviewService;
    
    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }
    
    @GetMapping("/pending")
    public ResponseEntity<ApiResponse<PageResponse<ReviewResponse>>> getPendingReviews(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        PageResponse<ReviewResponse> reviews = reviewService.getPendingReviews(page, size);
        return ResponseEntity.ok(ApiResponse.success(reviews));
    }
    
    @PostMapping("/{id}/approve")
    public ResponseEntity<ApiResponse<ReviewResponse>> approveVulnerability(
            @PathVariable Long id,
            @RequestParam(required = false, defaultValue = "2") Long reviewerId,
            @RequestParam(required = false) String remark) {
        
        ReviewResponse review = reviewService.approveVulnerability(id, reviewerId, remark);
        return ResponseEntity.ok(ApiResponse.success(review, "Vulnerability approved successfully"));
    }
    
    @PostMapping("/{id}/reject")
    public ResponseEntity<ApiResponse<ReviewResponse>> rejectVulnerability(
            @PathVariable Long id,
            @RequestParam(required = false, defaultValue = "2") Long reviewerId,
            @RequestParam(required = false) String remark) {
        
        ReviewResponse review = reviewService.rejectVulnerability(id, reviewerId, remark);
        return ResponseEntity.ok(ApiResponse.success(review, "Vulnerability rejected successfully"));
    }
}
