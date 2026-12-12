package com.leadintel.dto;

import jakarta.validation.constraints.NotBlank;

public class ActivityRequestDto {
    @NotBlank(message = "Activity type is required")
    private String activityType;

    @NotBlank(message = "Title is required")
    private String title;

    private String description;
    private Double durationSeconds;
    private Double responseTimeHours;
    private Integer daysSinceLastActivity;
    private Boolean answered;
    private Boolean markConverted;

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

    public Integer getDaysSinceLastActivity() { return daysSinceLastActivity; }
    public void setDaysSinceLastActivity(Integer daysSinceLastActivity) { this.daysSinceLastActivity = daysSinceLastActivity; }

    public Boolean getAnswered() { return answered; }
    public void setAnswered(Boolean answered) { this.answered = answered; }

    public Boolean getMarkConverted() { return markConverted; }
    public void setMarkConverted(Boolean markConverted) { this.markConverted = markConverted; }
}
