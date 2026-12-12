package com.leadintel.service;

import com.leadintel.dto.SettingsDto;
import com.leadintel.model.ModelType;
import com.leadintel.model.SystemSettings;
import com.leadintel.repository.SystemSettingsRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SettingsService {

    private final SystemSettingsRepository settingsRepository;

    @Value("${leadintel.ml.default-model:RANDOM_FOREST}")
    private ModelType defaultModel;

    @Value("${leadintel.thresholds.high-priority:0.70}")
    private double defaultHighThresh;

    @Value("${leadintel.thresholds.medium-priority:0.40}")
    private double defaultMedThresh;

    @Value("${leadintel.thresholds.dormant-days:14}")
    private int defaultDormantDays;

    @Value("${leadintel.thresholds.unanswered-followups:2}")
    private int defaultUnanswered;

    @Value("${leadintel.safeguard.min-completeness:0.55}")
    private double defaultMinCompleteness;

    @Value("${leadintel.llm.enabled:false}")
    private boolean defaultLlmEnabled;

    @Value("${leadintel.llm.provider:OPENAI_COMPATIBLE}")
    private String defaultLlmProvider;

    @Value("${leadintel.llm.api-url:https://api.openai.com/v1/chat/completions}")
    private String defaultLlmUrl;

    @Value("${leadintel.llm.model:gpt-4o-mini}")
    private String defaultLlmModel;

    @Value("${leadintel.llm.api-key:}")
    private String defaultLlmApiKey;

    public SettingsService(SystemSettingsRepository settingsRepository) {
        this.settingsRepository = settingsRepository;
    }

    @Transactional
    public SystemSettings getSettingsEntity() {
        return settingsRepository.findById(1L).orElseGet(() -> {
            SystemSettings s = new SystemSettings();
            s.setId(1L);
            s.setActiveModel(defaultModel);
            s.setHighPriorityThreshold(defaultHighThresh);
            s.setMediumPriorityThreshold(defaultMedThresh);
            s.setDormantDaysThreshold(defaultDormantDays);
            s.setUnansweredFollowUpsThreshold(defaultUnanswered);
            s.setMinDataCompletenessThreshold(defaultMinCompleteness);
            s.setLlmEnabled(defaultLlmEnabled);
            s.setLlmProvider(defaultLlmProvider);
            s.setLlmApiUrl(defaultLlmUrl);
            s.setLlmModel(defaultLlmModel);
            s.setLlmApiKey(defaultLlmApiKey != null ? defaultLlmApiKey : "");
            return settingsRepository.save(s);
        });
    }

    public SettingsDto getSettingsDto() {
        return toDto(getSettingsEntity());
    }

    @Transactional
    public SettingsDto updateSettings(SettingsDto req) {
        if (req.getMediumPriorityThreshold() >= req.getHighPriorityThreshold()) {
            throw new IllegalArgumentException("Medium priority threshold must be lower than High priority threshold.");
        }
        SystemSettings s = getSettingsEntity();
        s.setActiveModel(req.getActiveModel());
        s.setHighPriorityThreshold(req.getHighPriorityThreshold());
        s.setMediumPriorityThreshold(req.getMediumPriorityThreshold());
        s.setDormantDaysThreshold(req.getDormantDaysThreshold());
        s.setUnansweredFollowUpsThreshold(req.getUnansweredFollowUpsThreshold());
        s.setMinDataCompletenessThreshold(req.getMinDataCompletenessThreshold());
        if (req.getLlmEnabled() != null) s.setLlmEnabled(req.getLlmEnabled());
        if (req.getLlmProvider() != null && !req.getLlmProvider().isBlank()) s.setLlmProvider(req.getLlmProvider());
        if (req.getLlmApiUrl() != null && !req.getLlmApiUrl().isBlank()) s.setLlmApiUrl(req.getLlmApiUrl());
        if (req.getLlmModel() != null && !req.getLlmModel().isBlank()) s.setLlmModel(req.getLlmModel());
        if (req.getLlmApiKey() != null && !req.getLlmApiKey().isBlank() && !req.getLlmApiKey().startsWith("****")) {
            s.setLlmApiKey(req.getLlmApiKey().trim());
        }
        return toDto(settingsRepository.save(s));
    }

    private SettingsDto toDto(SystemSettings s) {
        SettingsDto dto = new SettingsDto();
        dto.setActiveModel(s.getActiveModel());
        dto.setHighPriorityThreshold(s.getHighPriorityThreshold());
        dto.setMediumPriorityThreshold(s.getMediumPriorityThreshold());
        dto.setDormantDaysThreshold(s.getDormantDaysThreshold());
        dto.setUnansweredFollowUpsThreshold(s.getUnansweredFollowUpsThreshold());
        dto.setMinDataCompletenessThreshold(s.getMinDataCompletenessThreshold());
        dto.setLlmEnabled(s.getLlmEnabled());
        dto.setLlmProvider(s.getLlmProvider());
        dto.setLlmApiUrl(s.getLlmApiUrl());
        dto.setLlmModel(s.getLlmModel());
        boolean hasKey = s.getLlmApiKey() != null && !s.getLlmApiKey().isBlank();
        dto.setLlmApiKeyConfigured(hasKey);
        dto.setLlmApiKey(hasKey ? "********" : "");
        return dto;
    }
}
