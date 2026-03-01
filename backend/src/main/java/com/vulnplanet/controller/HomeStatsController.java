package com.vulnplanet.controller;

import com.vulnplanet.dto.ApiResponse;
import com.vulnplanet.dto.home.HomeStatsResponse;
import com.vulnplanet.service.HomeStatsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/home")
public class HomeStatsController {
    
    private final HomeStatsService homeStatsService;
    
    public HomeStatsController(HomeStatsService homeStatsService) {
        this.homeStatsService = homeStatsService;
    }
    
    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<HomeStatsResponse>> getHomeStats() {
        HomeStatsResponse stats = homeStatsService.getHomeStats();
        return ResponseEntity.ok(ApiResponse.success(stats));
    }
}
