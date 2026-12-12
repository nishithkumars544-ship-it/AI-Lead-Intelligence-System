package com.leadintel.controller;

import com.leadintel.dto.*;
import com.leadintel.model.EngagementStatus;
import com.leadintel.model.EnquiryCategory;
import com.leadintel.model.LeadPriority;
import com.leadintel.model.ModelType;
import com.leadintel.service.DynamicIntelligenceService;
import com.leadintel.service.LeadService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/leads")
@Tag(name = "Leads", description = "Customer Lead CRUD, Scoring, and Dynamic Activity Intelligence")
public class LeadController {

    private final LeadService leadService;
    private final DynamicIntelligenceService dynamicIntelligenceService;

    public LeadController(LeadService leadService, DynamicIntelligenceService dynamicIntelligenceService) {
        this.leadService = leadService;
        this.dynamicIntelligenceService = dynamicIntelligenceService;
    }

    @GetMapping
    @Operation(summary = "Search, filter, sort, and paginate customer leads")
    public ResponseEntity<Page<LeadResponseDto>> listLeads(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) LeadPriority priority,
            @RequestParam(required = false) EngagementStatus engagementStatus,
            @RequestParam(required = false) EnquiryCategory enquiryCategory,
            @RequestParam(required = false) Boolean dormant,
            @RequestParam(required = false) String confidenceLevel,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "15") int size,
            @RequestParam(defaultValue = "conversionProbability") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        return ResponseEntity.ok(leadService.searchLeads(
                search, priority, engagementStatus, enquiryCategory, dormant, confidenceLevel, page, size, sortBy, sortDir));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get full lead details with AI explanation factors and safeguard flags")
    public ResponseEntity<LeadResponseDto> getLead(@PathVariable Long id) {
        return ResponseEntity.ok(leadService.getLeadById(id));
    }

    @PostMapping
    @Operation(summary = "Create a new customer lead and score immediately")
    public ResponseEntity<LeadResponseDto> createLead(@Valid @RequestBody LeadRequestDto req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(leadService.createLead(req));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a lead and recalculate conversion score")
    public ResponseEntity<LeadResponseDto> updateLead(@PathVariable Long id, @Valid @RequestBody LeadRequestDto req) {
        return ResponseEntity.ok(leadService.updateLead(id, req));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a customer lead")
    public ResponseEntity<Void> deleteLead(@PathVariable Long id) {
        leadService.deleteLead(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/score")
    @Operation(summary = "Re-score a lead using active or specified ML model")
    public ResponseEntity<LeadResponseDto> scoreLead(
            @PathVariable Long id,
            @RequestParam(required = false) ModelType modelType) {
        return ResponseEntity.ok(leadService.scoreLead(id, modelType));
    }

    @PostMapping("/score-all")
    @Operation(summary = "Batch score all customer leads")
    public ResponseEntity<Map<String, Object>> scoreAllLeads() {
        int count = leadService.scoreAllLeads();
        return ResponseEntity.ok(Map.of("scoredCount", count, "status", "COMPLETED"));
    }

    @GetMapping("/{id}/activities")
    @Operation(summary = "Get customer activity and dynamic score transition timeline")
    public ResponseEntity<List<ActivityResponseDto>> getActivities(@PathVariable Long id) {
        return ResponseEntity.ok(leadService.getLeadActivities(id));
    }

    @PostMapping("/{id}/activities")
    @Operation(summary = "Record a new customer interaction and dynamically re-evaluate priority & reactivation")
    public ResponseEntity<Map<String, Object>> addActivity(
            @PathVariable Long id,
            @Valid @RequestBody ActivityRequestDto req) {
        return ResponseEntity.ok(dynamicIntelligenceService.recordActivityAndRescore(id, req));
    }

    @PostMapping("/{id}/simulate-inactivity")
    @Operation(summary = "Simulate a high-probability lead going unresponsive to trigger dynamic re-scoring and reactivation")
    public ResponseEntity<Map<String, Object>> simulateInactivity(
            @PathVariable Long id,
            @RequestParam(defaultValue = "21") int inactiveDays,
            @RequestParam(defaultValue = "3") int unansweredFollowUps) {
        return ResponseEntity.ok(dynamicIntelligenceService.simulateInactivityDrop(id, inactiveDays, unansweredFollowUps));
    }
}
