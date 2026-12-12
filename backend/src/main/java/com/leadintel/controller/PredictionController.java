package com.leadintel.controller;

import com.leadintel.dto.PredictionRequestDto;
import com.leadintel.dto.PredictionResultDto;
import com.leadintel.ml.WekaModelService;
import com.leadintel.service.LeadService;
import com.leadintel.service.SettingsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/predictions")
@Tag(name = "AI Predictions", description = "Real-time conversion probability prediction and explainability")
public class PredictionController {

    private final WekaModelService wekaModelService;
    private final SettingsService settingsService;
    private final LeadService leadService;

    public PredictionController(WekaModelService wekaModelService,
                                SettingsService settingsService,
                                LeadService leadService) {
        this.wekaModelService = wekaModelService;
        this.settingsService = settingsService;
        this.leadService = leadService;
    }

    @PostMapping("/simulate")
    @Operation(summary = "Run real-time conversion prediction & factor explanation for custom lead inputs")
    public ResponseEntity<PredictionResultDto> simulatePrediction(@RequestBody PredictionRequestDto req) {
        return ResponseEntity.ok(wekaModelService.predictFromRequest(req, settingsService.getSettingsEntity()));
    }

    @PostMapping("/batch-score")
    @Operation(summary = "Re-score entire lead database using current active model")
    public ResponseEntity<Map<String, Object>> batchScore() {
        int scored = leadService.scoreAllLeads();
        return ResponseEntity.ok(Map.of("scoredLeads", scored, "activeModel", settingsService.getSettingsEntity().getActiveModel()));
    }
}
