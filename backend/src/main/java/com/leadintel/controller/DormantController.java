package com.leadintel.controller;

import com.leadintel.dto.LeadResponseDto;
import com.leadintel.service.DynamicIntelligenceService;
import com.leadintel.service.LeadService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/dormant")
@Tag(name = "Dormant Customers", description = "Dormant and disengaged lead detection")
public class DormantController {

    private final LeadService leadService;
    private final DynamicIntelligenceService dynamicIntelligenceService;

    public DormantController(LeadService leadService, DynamicIntelligenceService dynamicIntelligenceService) {
        this.leadService = leadService;
        this.dynamicIntelligenceService = dynamicIntelligenceService;
    }

    @GetMapping
    @Operation(summary = "List dormant, disengaged, and cooling customer leads")
    public ResponseEntity<Page<LeadResponseDto>> listDormant(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "15") int size) {
        return ResponseEntity.ok(leadService.getDormantLeads(page, size));
    }

    @PostMapping("/detect")
    @Operation(summary = "Run dormancy detection sweep and generate reactivation campaigns for previously hot leads")
    public ResponseEntity<Map<String, Object>> detectDormant() {
        return ResponseEntity.ok(dynamicIntelligenceService.runDormancyDetectionSweep());
    }
}
