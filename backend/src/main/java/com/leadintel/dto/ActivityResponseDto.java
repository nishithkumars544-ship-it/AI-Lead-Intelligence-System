package com.leadintel.dto;

import com.leadintel.model.LeadPriority;
import java.time.LocalDateTime;

public class ActivityResponseDto {
    private Long id;
    private Long leadId;
    private String leadCode;
    private String leadName;
    private String companyName;
    private String activityType;
    private String title;
    private String description;
    private Double durationSeconds;
    private Double responseTimeHours;
    private Double probabilityBefore;
    private Double probabilityAfter;
    private LeadPriority priorityBefore;
    private LeadPriority priorityAfter;
    private LocalDateTime createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getLeadId() { return leadId; }
    public void setLeadId(Long leadId) { this.leadId = leadId; }

    public String getLeadCode() { return leadCode; }
    public void setLeadCode(String leadCode) { this.leadCode = leadCode; }

    public String getLeadName() { return leadName; }
    public void setLeadName(String leadName) { this.leadName = leadName; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public String getActivityType() { return activityType; }
    public void setActivityType(String activityType) { this.activityType = activityType; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Double getDurationSeconds() { return durationSeconds; }
    public void setDurationSeconds(Double durationSeconds) { this.durationSeconds = durationSeconds; }

    public Double getResponseTimeHours() { return responseTimeHours; }
    public void setResponseTimeHours(Double responseTimeHours) { this.responseTimeHours = responseTimeHours; }

    public Double getProbabilityBefore() { return probabilityBefore; }
    public void setProbabilityBefore(Double probabilityBefore) { this.probabilityBefore = probabilityBefore; }

    public Double getProbabilityAfter() { return probabilityAfter; }
    public void setProbabilityAfter(Double probabilityAfter) { this.probabilityAfter = probabilityAfter; }

    public LeadPriority getPriorityBefore() { return priorityBefore; }
    public void setPriorityBefore(LeadPriority priorityBefore) { this.priorityBefore = priorityBefore; }

    public LeadPriority getPriorityAfter() { return priorityAfter; }
    public void setPriorityAfter(LeadPriority priorityAfter) { this.priorityAfter = priorityAfter; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
