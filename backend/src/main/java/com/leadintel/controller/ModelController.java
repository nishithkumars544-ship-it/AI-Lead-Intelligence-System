package com.leadintel.controller;

import com.leadintel.dto.ModelEvaluationResponseDto;
import com.leadintel.service.ModelManagementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/models")
@Tag(name = "ML Models", description = "Train, compare, calibrate, and audit Weka ML models")
public class ModelController {

    private final ModelManagementService modelManagementService;

    public ModelController(ModelManagementService modelManagementService) {
        this.modelManagementService = modelManagementService;
    }

    @GetMapping("/comparison")
    @Operation(summary = "Get latest evaluation comparison between Random Forest and Logistic Regression")
    public ResponseEntity<List<ModelEvaluationResponseDto>> getComparison() {
        return ResponseEntity.ok(modelManagementService.getLatestComparison());
    }

    @GetMapping("/history")
    @Operation(summary = "Get historical training & evaluation runs")
    public ResponseEntity<List<ModelEvaluationResponseDto>> getHistory() {
        return ResponseEntity.ok(modelManagementService.getEvaluationHistory());
    }

    @PostMapping("/train")
    @Operation(summary = "Retrain Logistic Regression and Random Forest with leak-free split, balancing, and Platt calibration")
    public ResponseEntity<List<ModelEvaluationResponseDto>> trainModels(
            @RequestParam(defaultValue = "80") int trees,
            @RequestParam(defaultValue = "12") int maxDepth,
            @RequestParam(defaultValue = "true") boolean rescoreLeads) throws Exception {
        return ResponseEntity.ok(modelManagementService.retrainAndEvaluate(trees, maxDepth, rescoreLeads));
    }
}
