package com.leadintel.controller;

import com.leadintel.dto.SettingsDto;
import com.leadintel.service.SettingsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/settings")
@Tag(name = "Settings", description = "Scoring thresholds, dormancy rules, active model, and LLM API settings")
public class SettingsController {

    private final SettingsService settingsService;

    public SettingsController(SettingsService settingsService) {
        this.settingsService = settingsService;
    }

    @GetMapping
    @Operation(summary = "Get current AI lead intelligence settings")
    public ResponseEntity<SettingsDto> getSettings() {
        return ResponseEntity.ok(settingsService.getSettingsDto());
    }

    @PutMapping
    @Operation(summary = "Update scoring thresholds, dormancy rules, active model, or LLM settings")
    public ResponseEntity<SettingsDto> updateSettings(@Valid @RequestBody SettingsDto req) {
        return ResponseEntity.ok(settingsService.updateSettings(req));
    }
}
