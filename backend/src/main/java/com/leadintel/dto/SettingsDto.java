package com.leadintel.dto;

import com.leadintel.model.ModelType;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class SettingsDto {

    @NotNull
    private ModelType activeModel;

    @DecimalMin("0.50")
    @DecimalMax("0.95")
    private Double highPriorityThreshold;

    @DecimalMin("0.15")
    @DecimalMax("0.65")
    private Double mediumPriorityThreshold;

    @Min(3)
    private Integer dormantDaysThreshold;

    @Min(1)
    private Integer unansweredFollowUpsThreshold;

    @DecimalMin("0.20")
    @DecimalMax("0.90")
    private Double minDataCompletenessThreshold;

    private Boolean llmEnabled;
    private String llmProvider;
    private String llmApiUrl;
    private String llmModel;
    private String llmApiKey;
    private Boolean llmApiKeyConfigured;

    public ModelType getActiveModel() { return activeModel; }
    public void setActiveModel(ModelType activeModel) { this.activeModel = activeModel; }

    public Double getHighPriorityThreshold() { return highPriorityThreshold; }
    public void setHighPriorityThreshold(Double highPriorityThreshold) { this.highPriorityThreshold = highPriorityThreshold; }

    public Double getMediumPriorityThreshold() { return mediumPriorityThreshold; }
    public void setMediumPriorityThreshold(Double mediumPriorityThreshold) { this.mediumPriorityThreshold = mediumPriorityThreshold; }

    public Integer getDormantDaysThreshold() { return dormantDaysThreshold; }
    public void setDormantDaysThreshold(Integer dormantDaysThreshold) { this.dormantDaysThreshold = dormantDaysThreshold; }

    public Integer getUnansweredFollowUpsThreshold() { return unansweredFollowUpsThreshold; }
    public void setUnansweredFollowUpsThreshold(Integer unansweredFollowUpsThreshold) { this.unansweredFollowUpsThreshold = unansweredFollowUpsThreshold; }

    public Double getMinDataCompletenessThreshold() { return minDataCompletenessThreshold; }
    public void setMinDataCompletenessThreshold(Double minDataCompletenessThreshold) { this.minDataCompletenessThreshold = minDataCompletenessThreshold; }

    public Boolean getLlmEnabled() { return llmEnabled; }
    public void setLlmEnabled(Boolean llmEnabled) { this.llmEnabled = llmEnabled; }

    public String getLlmProvider() { return llmProvider; }
    public void setLlmProvider(String llmProvider) { this.llmProvider = llmProvider; }

    public String getLlmApiUrl() { return llmApiUrl; }
    public void setLlmApiUrl(String llmApiUrl) { this.llmApiUrl = llmApiUrl; }

    public String getLlmModel() { return llmModel; }
    public void setLlmModel(String llmModel) { this.llmModel = llmModel; }

    public String getLlmApiKey() { return llmApiKey; }
    public void setLlmApiKey(String llmApiKey) { this.llmApiKey = llmApiKey; }

    public Boolean getLlmApiKeyConfigured() { return llmApiKeyConfigured; }
    public void setLlmApiKeyConfigured(Boolean llmApiKeyConfigured) { this.llmApiKeyConfigured = llmApiKeyConfigured; }
}
