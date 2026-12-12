package com.leadintel.controller;

import com.leadintel.dto.AnalyticsResponseDto;
import com.leadintel.dto.DashboardSummaryDto;
import com.leadintel.service.AnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/analytics")
@Tag(name = "Analytics", description = "Dashboard KPIs, funnel, segmentation, and behavioral insights")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/dashboard")
    @Operation(summary = "Get executive SaaS dashboard KPIs, charts, model summary, and recent events")
    public ResponseEntity<DashboardSummaryDto> getDashboard() {
        return ResponseEntity.ok(analyticsService.getDashboardSummary());
    }

    @GetMapping("/detailed")
    @Operation(summary = "Get detailed conversion funnel, category, source, region, and behavioral bucket analytics")
    public ResponseEntity<AnalyticsResponseDto> getDetailedAnalytics() {
        return ResponseEntity.ok(analyticsService.getDetailedAnalytics());
    }
}
