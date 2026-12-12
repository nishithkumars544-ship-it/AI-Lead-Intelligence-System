package com.leadintel.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "system_settings")
public class SystemSettings {

    @Id
    private Long id = 1L;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private ModelType activeModel = ModelType.RANDOM_FOREST;

    private Double highPriorityThreshold = 0.70;
    private Double mediumPriorityThreshold = 0.40;
    private Integer dormantDaysThreshold = 14;
    private Integer unansweredFollowUpsThreshold = 2;
    private Double minDataCompletenessThreshold = 0.55;

    private Boolean llmEnabled = false;

    @Column(length = 40)
    private String llmProvider = "OPENAI_COMPATIBLE";

    @Column(length = 300)
    private String llmApiUrl = "https://api.openai.com/v1/chat/completions";

    @Column(length = 80)
    private String llmModel = "gpt-4o-mini";

    @Column(length = 300)
    private String llmApiKey = "";

    private LocalDateTime updatedAt;

    @PrePersist
    @PreUpdate
    protected void onSave() {
        updatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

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

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
