package com.leadintel.controller;

import com.leadintel.dto.ReactivationResponseDto;
import com.leadintel.exception.ResourceNotFoundException;
import com.leadintel.model.CampaignStatus;
import com.leadintel.model.CustomerLead;
import com.leadintel.repository.CustomerLeadRepository;
import com.leadintel.repository.ReactivationRecommendationRepository;
import com.leadintel.service.ReactivationAiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/campaigns")
@Tag(name = "Reactivation Campaigns", description = "AI/LLM personalized reactivation recommendations")
public class CampaignController {

    private final ReactivationRecommendationRepository repository;
    private final CustomerLeadRepository leadRepository;
    private final ReactivationAiService reactivationAiService;

    public CampaignController(ReactivationRecommendationRepository repository,
                              CustomerLeadRepository leadRepository,
                              ReactivationAiService reactivationAiService) {
        this.repository = repository;
        this.leadRepository = leadRepository;
        this.reactivationAiService = reactivationAiService;
    }

    @GetMapping
    @Operation(summary = "List reactivation campaign recommendations")
    public ResponseEntity<Page<ReactivationResponseDto>> listCampaigns(
            @RequestParam(required = false) CampaignStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        PageRequest pageable = PageRequest.of(Math.max(0, page), Math.min(100, Math.max(1, size)),
                Sort.by(Sort.Direction.DESC, "createdAt"));
        if (status != null) {
            return ResponseEntity.ok(repository.findByStatus(status, pageable).map(reactivationAiService::toDto));
        }
        return ResponseEntity.ok(repository.findAllByOrderByCreatedAtDesc(pageable).map(reactivationAiService::toDto));
    }

    @GetMapping("/lead/{leadId}")
    @Operation(summary = "Get reactivation recommendations for a specific lead")
    public ResponseEntity<List<ReactivationResponseDto>> getByLead(@PathVariable Long leadId) {
        return ResponseEntity.ok(repository.findByLeadIdOrderByCreatedAtDesc(leadId)
                .stream().map(reactivationAiService::toDto).toList());
    }

    @PostMapping("/generate/{leadId}")
    @Operation(summary = "Generate a personalized reactivation recommendation via LLM API or fallback engine")
    public ResponseEntity<ReactivationResponseDto> generateForLead(@PathVariable Long leadId) {
        CustomerLead lead = leadRepository.findById(leadId)
                .orElseThrow(() -> new ResourceNotFoundException("Lead not found: " + leadId));
        return ResponseEntity.ok(reactivationAiService.toDto(reactivationAiService.generateAndSave(lead)));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update reactivation campaign status")
    public ResponseEntity<ReactivationResponseDto> updateStatus(
            @PathVariable Long id,
            @RequestParam CampaignStatus status) {
        return ResponseEntity.ok(reactivationAiService.updateStatus(id, status));
    }
}
